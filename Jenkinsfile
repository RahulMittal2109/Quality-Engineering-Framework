pipeline {
    agent any

    environment {
        CI = 'true'
    }

    options {
        timestamps()
    }

    stages {
        stage('Build and Test') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'eventhub-test-credentials',
                    usernameVariable: 'USERNAME',
                    passwordVariable: 'PASSWORD'
                )]) {
                    bat 'mvn -B clean test'
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }
    }
}