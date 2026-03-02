def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'nexusUsername',
        passwordVariable: 'nexusPassword'
    )]) {
        sh """
            chmod +x gradlew
            ./gradlew clean build \
                -PnexusURL=${cfg.NEXUS_URL} \
                -PnexusUsername=\${nexusUsername} \
                -PnexusPassword=\${nexusPassword} \
                --refresh-dependencies -x test
        """
    }
}