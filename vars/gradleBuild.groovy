def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {
        sh """
            chmod +x gradlew
            ./gradlew clean build \
                -PnexusURL=${cfg.NEXUS_URL} \
                -PnexusUsername=${NEXUS_USER} \
                -PnexusPassword=${NEXUS_PASS} \
                --refresh-dependencies -x test
        """
    }
}