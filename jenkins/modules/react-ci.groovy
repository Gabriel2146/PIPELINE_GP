def logBranchInfo(String branchName) {
  echo "Running CI for branch: ${branchName}"
  if (branchName?.startsWith('feature/')) {
    echo 'Feature branch: fast checks (lint + tests + build).'
  } else {
    echo 'Long-lived branch: full checks including quality scan and optional E2E.'
  }
}

def installDependencies() {
  sh 'node --version || true'
  sh 'npm --version'
  sh 'npm ci'
}

def runLint() {
  sh 'npm run lint'
}

def runUnitTests() {
  sh 'mkdir -p reports/junit'
  sh 'CI=true npm run test:ci'
}

def runCodeQualityScan(String branchName) {
  if (fileExists('sonar-project.properties')) {
    sh 'sonar-scanner'
  } else {
    echo "sonar-project.properties not found. Skipping Sonar scan for ${branchName}."
  }
}

def buildApp() {
  sh 'npm run build'
}

def runOptionalE2E() {
  if (fileExists('cypress.config.js') || fileExists('cypress.config.ts')) {
    sh 'npx cypress run'
    return
  }

  if (fileExists('selenium')) {
    echo 'Selenium directory detected; add your Selenium command here.'
    return
  }

  echo 'No Cypress/Selenium configuration found. Skipping optional E2E stage.'
}

return this
