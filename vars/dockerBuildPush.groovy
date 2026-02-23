def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: 'Docker',
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASSWORD'
    )]) {

        sh """
            echo "\$DOCKER_PASSWORD" | docker login --username "\$DOCKER_USER" --password-stdin
            docker build -t ${cfg.DOCKER_USER}/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG} .
            docker push ${cfg.DOCKER_USER}/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}
        """
    }
}