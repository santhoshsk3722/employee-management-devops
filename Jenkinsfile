
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'sandy3722/employee-management'
        APP_CONTAINER = 'employee-management'
        DOCKER_NETWORK = 'employee-management_default'
        APP_PORT = '8083'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                sh 'chmod +x mvnw'
                sh './mvnw clean verify'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                      -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                      -t ${DOCKER_IMAGE}:latest .
                '''
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    sh '''
                        echo "$DOCKER_PASSWORD" | docker login \
                          -u "$DOCKER_USER" --password-stdin

                        docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}
                        docker push ${DOCKER_IMAGE}:latest

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy Application') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'employee-db-password',
                        variable: 'DB_PASSWORD'
                    )
                ]) {
                    sh '''
                        set -eu

                        IMAGE="${DOCKER_IMAGE}:${BUILD_NUMBER}"

                        PREVIOUS_IMAGE=$(docker inspect \
                          --format='{{.Image}}' ${APP_CONTAINER} \
                          2>/dev/null || true)

                        rollback() {
                            echo "Restoring previous application image..."

                            docker rm -f ${APP_CONTAINER} \
                              >/dev/null 2>&1 || true

                            if [ -n "$PREVIOUS_IMAGE" ]; then
                                docker run -d \
                                  --restart unless-stopped \
                                  --name ${APP_CONTAINER} \
                                  --network ${DOCKER_NETWORK} \
                                  -p ${APP_PORT}:8080 \
                                  -e DB_URL="jdbc:postgresql://db:5432/employee_db" \
                                  -e DB_USERNAME="employee_user" \
                                  -e DB_PASSWORD="$DB_PASSWORD" \
                                  "$PREVIOUS_IMAGE"
                            fi
                        }

                        echo "Removing old application container..."

                        docker rm -f ${APP_CONTAINER} \
                          >/dev/null 2>&1 || true

                        echo "Starting new application image: $IMAGE"

                        if ! docker run -d \
                          --restart unless-stopped \
                          --name ${APP_CONTAINER} \
                          --network ${DOCKER_NETWORK} \
                          -p ${APP_PORT}:8080 \
                          -e DB_URL="jdbc:postgresql://db:5432/employee_db" \
                          -e DB_USERNAME="employee_user" \
                          -e DB_PASSWORD="$DB_PASSWORD" \
                          "$IMAGE"; then

                            echo "Container startup failed!"
                            rollback
                            exit 1
                        fi

                        echo "Waiting for application health..."

                        HEALTHY=false

                        for attempt in $(seq 1 30); do

                            if curl -fsS \
                              http://host.docker.internal:${APP_PORT}/actuator/health \
                              | grep -q '"status":"UP"'; then

                                HEALTHY=true
                                break
                            fi

                            echo "Health check attempt $attempt/30..."
                            sleep 5
                        done

                        if [ "$HEALTHY" != "true" ]; then

                            echo "Application health check failed!"

                            docker logs --tail 80 ${APP_CONTAINER} || true

                            rollback
                            exit 1
                        fi

                        echo "APPLICATION DEPLOYED SUCCESSFULLY!"
                        echo "Image: $IMAGE"
                        echo "URL: http://localhost:${APP_PORT}"
                    '''
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'

            archiveArtifacts allowEmptyArchive: true,
                             artifacts: 'target/*.jar',
                             fingerprint: true
        }

        success {
            echo 'CI/CD PIPELINE SUCCESSFUL!'
            echo 'Application deployed and health check passed!'
        }

        failure {
            echo 'PIPELINE FAILED! Check the console output.'
        }
    }
}
