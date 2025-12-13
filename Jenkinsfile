pipeline {
  agent any

  stages {

    // 1) Checkout Code
    stage('Checkout Code') {
      steps {
        checkout scm
      }
    }

    // 2) Build & Test using Maven
    stage('Build & Test') {
      steps {
        echo 'Running Maven tests...'
        sh 'mvn clean test'
      }
    }

    // 3) Security Scan Stage (Trivy) - fail on HIGH/CRITICAL
    stage('Security Scan') {
      steps {
        echo 'Downloading Trivy and scanning...'
        sh '''
          set -e

          TRIVY_VERSION=0.50.1
          curl -L -o trivy.tar.gz https://github.com/aquasecurity/trivy/releases/download/v${TRIVY_VERSION}/trivy_${TRIVY_VERSION}_Linux-64bit.tar.gz
          tar -xzf trivy.tar.gz trivy
          chmod +x ./trivy

          # Fail pipeline if HIGH/CRITICAL vulnerabilities found
          ./trivy fs --exit-code 1 --severity HIGH,CRITICAL .
        '''
      }
    }

    // 4) Package Stage + archive artifact
    stage('Package') {
      steps {
        echo 'Packaging application...'
        sh 'mvn clean package -DskipTests'

        // Archive the artifact so it is available in Jenkins build artifacts
        archiveArtifacts artifacts: '**/target/*.jar, **/target/*.war', fingerprint: true
      }
    }

    // 5) Deploy to Application Server (only for main branch)
    stage('Deploy to Application Server') {
      when { branch 'main' }
      steps {
        echo 'Deploying to Application Server (main branch only)...'

        sshagent(['jenkins-agent']) {   // <-- your SSH credential ID
          sh '''
            set -e

            APP_USER=ubuntu
            APP_HOST=10.2.1.97

            # Pick the first built artifact (jar/war)
            ARTIFACT=$(ls -1 **/target/*.jar **/target/*.war 2>/dev/null | head -n 1)
            echo "Deploying: $ARTIFACT"

            # Copy artifact to server
            scp -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null \
              "$ARTIFACT" ${APP_USER}@${APP_HOST}:~/app.jar

            # Restart app (simple restart: kill old jar and start new)
            ssh -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null \
              ${APP_USER}@${APP_HOST} '
                pkill -f "app.jar" || true
                nohup java -jar ~/app.jar > app.log 2>&1 &
              '
          '''
        }
      }
    }
  }

  post {
    always {
      echo 'Pipeline execution complete.'
    }
  }
}
