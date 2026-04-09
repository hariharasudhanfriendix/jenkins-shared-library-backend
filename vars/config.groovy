def call() {
    return [

        // ── Bitbucket  ─────────────────────────────────────────────────────────────
        GIT_URL     : params.GIT_URL,
        GIT_BRANCH  : params.GIT_BRANCH,

        // ── Nexus  ─────────────────────────────────────────────────────────────
        NEXUS_URL   : params.NEXUS_URL,
        NEXUS_REPO  : params.NEXUS_REPO,        
        BUILD_ARTIFACT_REPO : params.BUILD_ARTIFACT_REPO,


        // ── SonarQube configs  ─────────────────────────────────────────────────────────────
        SONAR_SERVER : 'Sonarqube',
        SONAR_SCANNER: 'SonarQubeScanner',
        SONAR_JDK    : 'java-17',

        // ── credentials  ─────────────────────────────────────────────────────────────
        NEXUS_CREDENTIAL_ID : 'Nexus',
        DOCKER_LOGIN_CREDS  : 'Docker',
        DEPENDENCY_TRACK_API_KEY : 'dep',
        KUBECONFIG_FILE : 'kubeconfig',

        // ── Docker ─────────────────────────────────────────────────────────────
        MAX_IMAGES_TO_KEEP : params.MAX_IMAGES_TO_KEEP,


        // ── Kubernetes ─────────────────────────────────────────────────────────
        K8S_NAMESPACE : params.K8S_NAMESPACE,
        
    ]
}