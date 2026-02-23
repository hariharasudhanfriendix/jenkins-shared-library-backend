def call() {

    def scannerHome = tool 'SonarQubeScanner'

    def cfg = config()

    withSonarQubeEnv('sonar_1') {
        sh """
            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${cfg.PROJECT_KEY} \
            -Dsonar.sources=src \
            -Dsonar.java.binaries=.
        """
    }
}