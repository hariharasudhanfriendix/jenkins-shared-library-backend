def call() {
    return [
        NEXUS_URL   : params.NEXUS_URL,
        NEXUS_REPO  : params.NEXUS_REPO,
        PROJECT_KEY : params.PROJECT_KEY,
        GIT_URL     : params.GIT_URL,
        GIT_BRANCH  : params.GIT_BRANCH,
        BUILD_ARTIFACT_REPO : params.BUILD_ARTIFACT_REPO,
        DOCKER_REGISTRY : params.DOCKER_REGISTRY

        // SonarQube configs
        SONAR_SERVER : 'Sonarqube',
        SONAR_SCANNER: 'SonarQubeScanner',
        SONAR_JDK    : 'java-17'

        // credentials
        NEXUS_CREDENTIAL_ID : 'nexus31',
        DOCKER_LOGIN_CREDS  : 'docker-hub-creds',
        DOCKER_API_TOKEN    : 'Docker-hub'

    ]
}