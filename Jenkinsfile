pipeline {
    agent any

    environment {
        CI = 'true'
    }

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['compile-only', 'ui', 'api', 'db', 'performance', 'load', 'all'],
            description: 'Compile safely or explicitly run a configured TestNG suite.'
        )
    }

    options {
        timestamps()
    }

    stages {
        stage('Compile') {
            steps {
                bat 'mvn -B -DskipTests package'
            }
        }

        stage('Test') {
            when {
                expression { params.TEST_SUITE != 'compile-only' }
            }
            steps {
                script {
                    def profiles = [
                        ui: 'test',
                        api: '-Papi-tests test',
                        db: '-Pdb-tests test',
                        performance: '-Pperformance-tests test',
                        load: '-Pload-tests test',
                        all: '-Pall-tests test'
                    ]
                    bat "mvn -B ${profiles[params.TEST_SUITE]}"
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