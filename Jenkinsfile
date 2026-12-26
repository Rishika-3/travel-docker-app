pipeline {
    agent {
        node {
            label 'prod'
        }
    }
    tools {
        maven 'mymaven'
    }
    stages {
        stage('Code') {
            steps {
                git branch: 'main', url: 'https://github.com/Rishika-3/travel-docker-app.git'
            }
        }
        stage('CQA') {
            steps {
                withSonarQubeEnv('mysonar') {
                    sh "mvn clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar -Dsonar.projectKey=devopsproj -DskipTests"
                }
            }
        }
        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
                sh 'cp target/travel.war Docker-app/'
            }
        }
        stage('Images') {
            steps {
                sh 'docker build -t rishika148/automation:db Docker-db'
                sh 'docker build -t rishika148/automation:app Docker-app'
            }
        }
        stage('Image scan') {
            steps {
                sh 'trivy image rishika148/automation:db'
                sh 'trivy image rishika148/automation:app'
            }
        }
        stage('push') {
            steps {
                script {
                    withDockerRegistry(credentialsId: 'dockerhub') {
                        sh 'docker push rishika148/automation:db'
                        sh 'docker push rishika148/automation:app'
                    }
                }
            }
        }
        stage('Deploy') {
            steps {
                sh 'docker stack deploy -c compose.yml travel'
            }
        }
    }
}
