def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: 'Docker',
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASSWORD'
    )]) {

        sh """
            echo "\$DOCKER_PASSWORD" | docker login --username "\$DOCKER_USER" --password-stdin
            
            docker build -t ${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG} .
            
            docker tag ${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG} \$DOCKER_USER/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}
            
            docker push \$DOCKER_USER/${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}
        """
    }
}