pipeline {

    agent any

    environment {
        IMAGE_NAME = 'whoistimothyshandy/onlinebookstore'
        IMAGE_TAG  = "${BUILD_NUMBER}"
        DOCKER_REPO = 'whoistimothyshandy/onlinebookstore'
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/timothyshandy/onlinebookstore.git'
            }
        }


        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.9.1.2184:sonar \
                          -Dsonar.projectKey=OnlineBookstore \
                          -Dsonar.host.url=$SONAR_HOST_URL \
                          -Dsonar.token=$SONAR_AUTH_TOKEN \
                          -B
                    '''
                }
            }
        }


        stage('Build Docker Image') {
            steps {
                sh '''
                docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .
                '''
            }
        }


        stage('Docker Login') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    sh '''
                    echo $DOCKER_PASSWORD | docker login \
                    -u $DOCKER_USERNAME \
                    --password-stdin
                    '''
                }
            }
        }


        stage('Push Docker Image') {
            steps {
                sh '''
                docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${DOCKER_REPO}:${IMAGE_TAG}
                docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${DOCKER_REPO}:latest

                docker push ${DOCKER_REPO}:${IMAGE_TAG}
                docker push ${DOCKER_REPO}:latest
                '''
            }
        }


        stage('Deploy to EKS') {

            steps {

               withCredentials([
[
$class: 'AmazonWebServicesCredentialsBinding',
credentialsId: 'aws-creds'
]
]){

                    sh '''

set -e

aws eks update-kubeconfig \
--region ap-south-1 \
--name onlinebookstore-cluster


kubectl apply -f deploymentfiles/namespace.yaml
kubectl apply -f deploymentfiles/secret.yaml
kubectl apply -f deploymentfiles/mysql-init-configmap.yaml
kubectl apply -f deploymentfiles/mysql-deployment.yaml
kubectl apply -f deploymentfiles/mysql-service.yaml
kubectl apply -f deploymentfiles/app.deployment.yaml
kubectl apply -f deploymentfiles/app-service.yaml


kubectl set image deployment/onlinebookstore \
onlinebookstore=${DOCKER_REPO}:${IMAGE_TAG} \
-n bookstore


kubectl rollout status deployment/onlinebookstore \
-n bookstore \
--timeout=300s

'''
                }
            }
        }
    }


    post {

        success {
            echo "Deployment successful: ${DOCKER_REPO}:${IMAGE_TAG}"
        }

        failure {
            echo "Pipeline failed. Check logs."
        }

    }
}
