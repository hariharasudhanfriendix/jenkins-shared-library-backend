def call() {

    def cfg = config()

        sh 'chmod +x gradlew'
        withCredentials([usernamePassword(
            credentialsId: 'nexus31',
            usernameVariable: 'NEXUS_USER',
            passwordVariable: 'NEXUS_PASSWORD'
        )]) {
            withEnv([
                "NEXUS_URL=${cfg.NEXUS_URL}",
                "NEXUS_REPO=${cfg.NEXUS_REPO}"    
            ]) {
                sh """
                    ./gradlew clean build --refresh-dependencies -x test
                """
            }
        }
}