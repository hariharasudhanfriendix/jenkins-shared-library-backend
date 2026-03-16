def call() {

    def cfg = config()

    def uploadUrl =
        "${cfg.NEXUS_URL}/repository/${cfg.NEXUS_REPO}/${env.MAVEN_ARTIFACT_PATH}/${env.JAR_FILE_NAME}"

    def jarFile =
        "build/libs/${env.JAR_FILE_NAME}"    

    withCredentials([usernamePassword(
        credentialsId: cfg.NEXUS_CREDENTIAL_ID,
        usernameVariable: 'NEXUS_USER',
        passwordVariable: 'NEXUS_PASS'
    )]) {

        sh """
            set +x
            curl --fail -u \$NEXUS_USER:\$NEXUS_PASS \
                 --upload-file ${jarFile} \
                 ${uploadUrl}
        """
    }

    echo "Uploaded successfully to: ${uploadUrl}"
}