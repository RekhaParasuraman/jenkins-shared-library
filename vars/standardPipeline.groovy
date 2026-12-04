
def call(Map config = [:]) {

    def serviceName = config.get('serviceName', 'payment-service')
    def imageName = config.get('imageName', 'payment-service')
    def dockerTag = config.get('dockerTag', 'latest')

    pipeline {
        agent any

        options {
            timestamps()
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                }
            }

            stage('Compile') {
                steps {
                    sh 'mvn clean compile'
                }
            }

            stage('Test') {
                steps {
                    sh 'mvn test'
                }
            }

            stage('Package') {
                steps {
                    sh 'mvn package'
                }
            }

            stage('SonarQube Analysis') {
                steps {
                    withCredentials([
                        string(
                            credentialsId: 'sonarqube-cloud-token',
                            variable: 'SONAR_TOKEN'
                        )
                    ]) {
                        sh '''
                            mvn -DskipTests install \
                              org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                              -Dsonar.projectKey=RekhaParasuraman_enterprise-maven-app \
                              -Dsonar.organization=rekhaparasuraman \
                              -Dsonar.host.url=https://sonarcloud.io \
                              -Dsonar.qualitygate.wait=true \
                              -Dsonar.qualitygate.timeout=300
                        '''
                    }
                }
            }

            stage('Docker Build') {
                steps {
                    sh "docker build -t ${imageName}:${dockerTag} ."
                }
            }
        }

        post {
            always {
                junit testResults: '**/target/surefire-reports/*.xml',
                      allowEmptyResults: true

                archiveArtifacts artifacts: '**/target/*.jar',
                                 allowEmptyArchive: true

                echo "Pipeline completed for ${serviceName}"
            }

            success {
                echo "SUCCESS: ${serviceName} pipeline completed!"
            }

            failure {
                echo "FAILURE: ${serviceName} pipeline failed!"
            }
        }
    }
}
