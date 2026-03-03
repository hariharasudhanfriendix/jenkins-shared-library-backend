def call() {

    // Ensure JDK tool is available
    def scannerHome = tool 'SonarQubeScanner'

    withSonarQubeEnv('Sonarqube') {
        sh """
            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${env.ARTIFACT_NAME} \
            -Dsonar.sources=src \
            -Dsonar.java.binaries=.
        """
    }
}