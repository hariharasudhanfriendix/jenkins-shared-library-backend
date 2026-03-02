def call() {

    def cfg = config()

    stage('Build using Dependency Repo') {
        sh 'chmod +x gradlew'
        withCredentials([usernamePassword(
            credentialsId: 'nexus31',
            usernameVariable: 'nexusUsername',
            passwordVariable: 'nexusPassword'
        )]) {
            sh """
                ./gradlew clean build \
                    -PnexusURL=${cfg.NEXUS_URL} \
                    -PnexusUsername=\${nexusUsername} \
                    -PnexusPassword=\${nexusPassword} \
                    --refresh-dependencies -x test
            """
        }
    }
}