def call() {

    def scannerHome = tool 'SonarQubeScanner'
    def javaHome = tool name: 'java-17', type: 'jdk'

    withSonarQubeEnv('sonar_1') {
        sh """
            export JAVA_HOME=${javaHome}
            export PATH=\$JAVA_HOME/bin:\$PATH

            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${env.ARTIFACT_NAME} \
            -Dsonar.sources=src \
            -Dsonar.java.binaries=.
        """
    }
}