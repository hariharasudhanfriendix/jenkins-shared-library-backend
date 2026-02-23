def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {

        ssh """
        curl -u $NEXUS_USER:$NEXUS_PASS \
          --upload-file dist.zip \
          http://${cfg.NEXUS_URL}/repository/${cfg.NEXUS_REPO}/hps-ui-2.0.0.zip
        """
    }
}