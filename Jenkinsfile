pipeline {
    agent { label 'prod' }
    tools { maven 'mymaven' }
    environment {
        APP_IMAGE = 'rishika148/automation:app'
        DB_IMAGE  = 'rishika148/automation:db'
    }
    stages {
        stage('Code') {
            steps { git branch: 'main', url: 'https://github.com/YOUR_GITHUB_USER/travel-docker-app.git' }
        }
        stage('CQA') {
            steps {
                withSonarQubeEnv('mysonar') {
                    sh 'mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar -Dsonar.projectKey=devopsproj'
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: true }
            }
        }
        stage('Build') {
            steps {
                sh 'mvn clean package'
                sh 'cp target/travel.war Docker-app/'
            }
        }
        stage('Images') {
            steps {
                sh 'docker build -t $DB_IMAGE Docker-db'
                sh 'docker build -t $APP_IMAGE Docker-app'
            }
        }
        stage('Image scan') {
            steps {
                // db: report only (official base image). app: fail on fixable CRITICALs
                sh 'trivy image --severity HIGH,CRITICAL $DB_IMAGE'
                sh 'trivy image --severity HIGH,CRITICAL $APP_IMAGE'
                sh 'trivy image --severity CRITICAL --ignore-unfixed --exit-code 1 $APP_IMAGE'
            }
        }
        stage('Push') {
            steps {
                script {
                    withDockerRegistry(credentialsId: 'dockerhub') {
                        sh 'docker push $DB_IMAGE'
                        sh 'docker push $APP_IMAGE'
                    }
                }
            }
        }
        stage('Deploy') {
            steps {
                script {
                    withDockerRegistry(credentialsId: 'dockerhub') {
                        sh 'docker stack deploy --with-registry-auth -c compose.yml travel'
                    }
                }
            }
        }
    }
    post {
        always {
            mail to: 'YOUR_EMAIL@example.com',
                 subject: "${env.JOB_NAME} #${env.BUILD_NUMBER}: ${currentBuild.currentResult}",
                 body: "Details: ${env.BUILD_URL}"
        }
    }
}
