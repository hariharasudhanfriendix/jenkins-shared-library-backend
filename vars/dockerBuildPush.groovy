def call() {

    withCredentials([string(credentialsId: 'docker-pat', variable: 'DOCKER_PASSWORD')]) {

        sh '''
            echo "$DOCKER_PASSWORD" | docker login --username logicfocushub --password-stdin
            docker build -t hps-ui:1.0 .
            docker tag hps-ui:1.0 logicfocushub/hps-ui:1.0
            docker push logicfocushub/hps-ui:1.0
        '''
    }
}