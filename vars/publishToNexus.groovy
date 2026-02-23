def call() {

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {

        sh '''
        curl -u $NEXUS_USER:$NEXUS_PASS \
          --upload-file dist.zip \
          http://192.168.1.162:8081/repository/hps-ui/hps-ui-2.0.0.zip
        '''
    }
}