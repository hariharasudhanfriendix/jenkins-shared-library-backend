def call() {

    def cfg = config()

    def imageName = "${cfg.DOCKER_REGISTRY}/${env.ARTIFACT_NAME}:${env.ARTIFACT_VERSION}"
    def repoName  = env.ARTIFACT_NAME
    def dockerHubUser = cfg.DOCKER_REGISTRY
    def dockerHubApi = "https://hub.docker.com/v2/repositories/${dockerHubUser}/${repoName}/"

    echo "Building Docker image: ${imageName}"

    sh """
        docker build -t ${imageName} .
    """

    echo "Logging into Docker Hub..."

    withCredentials([usernamePassword(
        credentialsId: 'docker-hub-creds',
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASS'
    )]) {
        sh '''
            set +x
            echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
        '''
    }

    echo "Checking DockerHub repo..."

    withCredentials([string(credentialsId: 'Docker-hub', variable: 'DOCKER_TOKEN')]) {

        def repoExists = sh(
            script: """
                curl -s -o /dev/null -w "%{http_code}" \
                -H "Authorization: Bearer \$DOCKER_TOKEN" \
                ${dockerHubApi}
            """,
            returnStdout: true
        ).trim()

        if (repoExists == "200") {
            echo "DockerHub repo '${repoName}' already exists."
        } else {
            echo "Creating DockerHub repo '${repoName}'"

            sh """
                curl -s -X POST \
                -H "Authorization: Bearer \$DOCKER_TOKEN" \
                -H "Content-Type: application/json" \
                -d '{"name":"${repoName}","is_private":false}' \
                https://hub.docker.com/v2/repositories/${dockerHubUser}/
            """
        }
    }

    echo "Pushing Docker image..."

    sh """
        docker push ${imageName}
    """

    echo "Docker image pushed: ${imageName}"
}