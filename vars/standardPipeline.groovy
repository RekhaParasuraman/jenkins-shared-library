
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
