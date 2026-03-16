def call(config) {
    
    def cfg = config()
    def scannerHome = tool config.SONAR_SCANNER
    def javaHome = tool name: config.SONAR_JDK, type: 'jdk'

    withSonarQubeEnv(config.SONAR_SERVER) {
        sh """
            export JAVA_HOME=${javaHome}
            export PATH=\$JAVA_HOME/bin:\$PATH

            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${config.PROJECT_KEY} \
            -Dsonar.sources=src \
            -Dsonar.java.binaries=.
        """
    }
}