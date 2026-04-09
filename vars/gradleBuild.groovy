def call() {

    def cfg = config()

        sh 'chmod +x gradlew'
        withCredentials([usernamePassword(
            credentialsId: 'Nexus',
            usernameVariable: 'NEXUS_USER',
            passwordVariable: 'NEXUS_PASSWORD'
        )]) {
            withEnv([
                "NEXUS_URL=${cfg.NEXUS_URL}",
                "NEXUS_REPO=${cfg.BUILD_ARTIFACT_REPO}"    
            ]) {
                sh """
                    ./gradlew clean build --refresh-dependencies -x test
                    ./gradlew cyclonedxBom
                """
            }
        }
        echo "Archiving artifact..."
        archiveArtifacts artifacts: 'build/libs/*.jar', fingerprint: true
}