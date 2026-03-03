def call() {

    def cfg = config()

        sh 'chmod +x gradlew'
        withCredentials([usernamePassword(
            credentialsId: 'nexus31',
            usernameVariable: 'NEXUS_USER',
            passwordVariable: 'NEXUS_PASS'
        )]) {
            withEnv([
                "NEXUS_URL=${cfg.NEXUS_URL}",
                "NEXUS_REPO=${cfg.NEXUS_REPO}",
                "NEXUS_USER=${NEXUS_USER}",         
                "NEXUS_PASSWORD=${NEXUS_PASS}"      
            ]) {
                sh """
                    ./gradlew clean build \
                        --refresh-dependencies -x test
                """
            }
        }
}