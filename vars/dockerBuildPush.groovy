def call() {

    def cfg = config()

    withCredentials([string(
        credentialsId: 'Docker',
        variable: 'DOCKER_PAT'
    )]) {

        sh """
            echo "\$DOCKER_PAT" | docker login --username ${cfg.DOCKER_USER} --password-stdin
            docker build -t ${cfg.DOCKER_USER}/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG} .
            docker push ${cfg.DOCKER_USER}/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}
        """
    }
}