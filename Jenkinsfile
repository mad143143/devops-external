pipeline {
  agent any
  environment {
    JAVA_HOME = 'D:\\JenkinsData\\Java'
    PATH = "D:\\JenkinsData\\Maven\\apache-maven-3.9.16\\bin;D:\\JenkinsData\\Java\\bin;${env.PATH}"
    TAG = "${env.BUILD_NUMBER}"
  }
  stages {
    stage('Checkout') {
      steps { checkout scm }
    }
    stage('Build') {
      steps { dir('backend') { bat 'mvn -B clean compile' } }
    }
    stage('Test') {
      steps { dir('backend') { bat 'mvn -B test' } }
      post { always { junit 'backend/target/surefire-reports/*.xml' } }
    }
    stage('Package') {
      steps {
        dir('backend') { bat 'mvn -B package -DskipTests' }
        archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
      }
    }
    stage('Docker Build') {
      steps {
        bat 'wsl -d Ubuntu --cd "%WORKSPACE%" -- docker build -t pulseops-backend:%TAG% ./backend'
        bat 'wsl -d Ubuntu --cd "%WORKSPACE%" -- docker build -t pulseops-frontend:%TAG% ./frontend'
      }
    }
    stage('Deploy to Kubernetes') {
      steps {
        bat 'wsl -d Ubuntu -- minikube image load pulseops-backend:%TAG%'
        bat 'wsl -d Ubuntu -- minikube image load pulseops-frontend:%TAG%'
        bat 'wsl -d Ubuntu -- kubectl set image deployment/backend backend=pulseops-backend:%TAG%'
        bat 'wsl -d Ubuntu -- kubectl set image deployment/frontend frontend=pulseops-frontend:%TAG%'
        bat 'wsl -d Ubuntu -- kubectl rollout status deployment/backend --timeout=300s'
        bat 'wsl -d Ubuntu -- kubectl rollout status deployment/frontend --timeout=120s'
      }
    }
  }
}
