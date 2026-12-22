pipeline {
    agent any

    triggers { pollSCM('H/2 * * * *') }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        APP    = 'shopcalc-169'
        PORT   = '8169'
        REG_NO = 'FA23-BSE-169'
    }

    stages {
        stage('Build') {
            steps { sh 'mvn -B clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post {
                always { junit 'target/surefire-reports/*.xml' }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker Image') {
            steps { sh 'docker build -t $APP:$BUILD_NUMBER .' }
        }
        stage('Approve') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $APP || true
                    docker run -d --name $APP --restart unless-stopped \
                        -p $PORT:8080 -e REG_NO=$REG_NO $APP:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke Test') {
            steps {
                sh '''
                    curl -fsS --retry 10 --retry-delay 2 --retry-all-errors http://localhost:$PORT/health
                    r1=$(curl -fsS "http://localhost:$PORT/score?x=5")
                    r2=$(curl -fsS "http://localhost:$PORT/score?x=12")
                    echo "score(5)=$r1 score(12)=$r2"
                    test "$r1" = "45"
                    test "$r2" = "108"
                '''
            }
        }
    }

    post {
        success { echo "SUCCESS: build ${env.BUILD_NUMBER} is live on port ${env.PORT}" }
        failure { echo "FAILURE: build ${env.BUILD_NUMBER} failed, check the red stage" }
        always {
            sh '''
                docker images $APP --format '{{.Repository}}:{{.Tag}}' | xargs -r docker rmi 2>/dev/null || true
                docker image prune -f
            '''
        }
    }
}
