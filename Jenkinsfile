def ci

pipeline {
  agent any

  options {
    timestamps()
    ansiColor('xterm')
    disableConcurrentBuilds()
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  environment {
    NODE_VERSION = '20'
    DOCKER_BUILDKIT = '1'
    COMPOSE_DOCKER_CLI_BUILD = '1'
  }

  triggers {
    // Polling fallback if webhooks are not configured yet.
    pollSCM('H/15 * * * *')
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
        script {
          ci = load 'jenkins/modules/react-ci.groovy'
          ci.logBranchInfo(env.BRANCH_NAME)
        }
      }
    }

    stage('Install Dependencies') {
      steps {
        script {
          ci.installDependencies()
        }
      }
    }

    stage('Parallel Quality Gates') {
      parallel {
        stage('Lint') {
          steps {
            script {
              ci.runLint()
            }
          }
        }

        stage('Unit Tests') {
          steps {
            script {
              ci.runUnitTests()
            }
          }
          post {
            always {
              junit allowEmptyResults: true, testResults: 'reports/junit/**/*.xml'
            }
          }
        }

        stage('SAST/Sonar') {
          when {
            anyOf {
              branch 'main'
              branch 'develop'
              expression { return env.BRANCH_NAME?.startsWith('release/') }
            }
          }
          steps {
            script {
              ci.runCodeQualityScan(env.BRANCH_NAME)
            }
          }
        }
      }
    }

    stage('Build') {
      steps {
        script {
          ci.buildApp()
        }
      }
    }

    stage('E2E (Cypress/Selenium Optional)') {
      when {
        anyOf {
          branch 'main'
          branch 'develop'
          expression { return env.BRANCH_NAME?.startsWith('release/') }
        }
      }
      steps {
        script {
          ci.runOptionalE2E()
        }
      }
    }

    stage('Package Docker Image') {
      when {
        anyOf {
          branch 'main'
          branch 'develop'
          expression { return env.BRANCH_NAME?.startsWith('release/') }
        }
      }
      steps {
        sh 'docker build -t supabasecrud:${BUILD_NUMBER} .'
      }
    }
  }

  post {
    success {
      echo "Pipeline OK for branch: ${env.BRANCH_NAME}"
    }
    failure {
      echo "Pipeline FAILED for branch: ${env.BRANCH_NAME}"
    }
    always {
      archiveArtifacts artifacts: 'build/**', allowEmptyArchive: true
      cleanWs(deleteDirs: true, disableDeferredWipeout: true)
    }
  }
}
