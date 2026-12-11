pipeline {
    agent any

    tools {
        jdk 'JDK-25'
    }

    environment {
        MAVEN_OPTS = "-Dmaven.repo.local=${MAVEN_LOCAL_REPO}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                sh './mvnw -B clean verify -Pproduction'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    jacoco(
                        execPattern: 'target/jacoco.exec',
                        classPattern: 'target/classes',
                        sourcePattern: 'src/main/java',
                        exclusionPattern: '**/framework/view/**,**/framework/auth/**'
                    )
                }
            }
        }

        stage('Trivy') {
            steps {
                sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'sonar-scanner'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                sh '''
                    mkdir -p dist
                    cp target/*.jar dist/app.jar
                    cd dist && zip -r ../latest-app.zip app.jar
                '''
            }
        }

        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip,dist/app.jar', fingerprint: true
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    curl -f -X POST "${URL_REDEPLOY}" \
                      -H "Authorization: Bearer ${DEPLOY_TOKEN}" \
                      -H "Content-Type: application/json" \
                      -d "{\"websiteId\":\"${WEBSITE_ID}\",\"artifactUrl\":\"${ARTIFACT_URL}\"}"
                    for i in $(seq 1 30); do
                      STATUS=$(curl -s -H "Authorization: Bearer ${DEPLOY_TOKEN}" "${URL_PROGRESS}")
                      echo "Deploy status: $STATUS"
                      echo "$STATUS" | grep -q "SUCCESS" && exit 0
                      sleep 5
                    done
                    exit 1
                '''
            }
        }
    }
}
