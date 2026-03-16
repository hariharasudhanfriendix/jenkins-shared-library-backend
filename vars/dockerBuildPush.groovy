def call() {

    def cfg = config()

    def imageName = "${cfg.DOCKER_REGISTRY}/${env.ARTIFACT_NAME}:${env.ARTIFACT_VERSION}"
    def repoName  = env.ARTIFACT_NAME

    echo "Building Docker image: ${imageName}"

    sh """
        docker build -t ${imageName} .
    """

    echo "Logging into Docker Hub..."

    withCredentials([usernamePassword(
        credentialsId: cfg.DOCKER_LOGIN_CREDS,
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASS'
    )]) {

        sh '''
            set +x
            echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
        '''

        echo "Checking DockerHub repository..."

        def repoExists = sh(
            script: """
                curl -s -o /dev/null -w "%{http_code}" \
                -u \$DOCKER_USER:\$DOCKER_PASS \
                https://hub.docker.com/v2/repositories/\$DOCKER_USER/${repoName}/
            """,
            returnStdout: true
        ).trim()

        if (repoExists == "200") {
            echo "DockerHub repo '${repoName}' already exists."
        } else {

            echo "Creating DockerHub repo '${repoName}'"

            sh """
                curl -s -X POST \
                -u \$DOCKER_USER:\$DOCKER_PASS \
                -H "Content-Type: application/json" \
                -d '{"name":"${repoName}","is_private":false}' \
                https://hub.docker.com/v2/repositories/\$DOCKER_USER/
            """
        }

        echo "Pushing Docker image..."

        sh """
            docker push ${imageName}
        """

        echo "Docker image pushed successfully: ${imageName}"
    }
}