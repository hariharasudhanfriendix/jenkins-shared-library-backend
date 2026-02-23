def call() {

    def scannerHome = tool 'SonarQubeScanner'

    withSonarQubeEnv('sonar_1') {
        sh """
            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=hps-ui \
            -Dsonar.sources=src \
            -Dsonar.java.binaries=.
        """
    }
}