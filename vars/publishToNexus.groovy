def call() {

    def cfg = config()
    def pkg = getPackageInfo()

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {

        sh """
            curl -u \$NEXUS_USER:\$NEXUS_PASS \
            --upload-file dist.zip \
            http://${cfg.NEXUS_URL}/repository/${cfg.NEXUS_REPO}/${pkg.NAME}-${pkg.VERSION}.zip
        """
    }
}