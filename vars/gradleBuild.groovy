def call() {

    def cfg = config()

    sh 'chmod +x gradlew'

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {

        sh """
            ./gradlew clean build \
                -PnexusURL=${cfg.NEXUS_URL} \
                -PnexusRepo=${cfg.NEXUS_REPO} \
                -PnexusUsername=\$NEXUS_USER \
                -PnexusPassword=\$NEXUS_PASS \
                --refresh-dependencies -x test
        """
    }
}