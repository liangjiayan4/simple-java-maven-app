pipeline {
    agent {
        docker {
            image 'maven:3.9-eclipse-temurin-21-alpine'
            args '-v jenkins-maven-cache:/root/.m2'
        }
    }
    stages {
        stage('Build') {
            steps {
                sh 'mvn -B -DskipTests clean package'
            }
        }
        stage('Test') {
            steps {
                script {
                    if (params.level == 'full') {
                        sh 'mvn test'
                    } else {
                        sh 'mvn test -Dgroups=${level}'
                    }
                }
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Deliver') { 
            steps {
                sh './jenkins/scripts/deliver.sh' 
            }
        }
    }

    post {
        always {
            allure includeProperties: false,
                  jdk: '',
                  commandline: 'Allure',
                  results: [[path: 'target/allure-results']]
        }
    }
}
