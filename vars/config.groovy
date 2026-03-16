def call() {
    return [
        NEXUS_URL   : params.NEXUS_URL,
        NEXUS_REPO  : params.NEXUS_REPO,
        GIT_URL     : params.GIT_URL,
        GIT_BRANCH  : params.GIT_BRANCH,
        BUILD_ARTIFACT_REPO : params.BUILD_ARTIFACT_REPO,

        // SonarQube configs
        SONAR_SERVER : 'Sonarqube',
        SONAR_SCANNER: 'SonarQubeScanner',
        SONAR_JDK    : 'java-17',

        // credentials
        NEXUS_CREDENTIAL_ID : 'nexus31',
        DOCKER_LOGIN_CREDS  : 'docker-hub-creds',
        DEPENDENCY_TRACK_API_KEY : 'dep'
    ]
}