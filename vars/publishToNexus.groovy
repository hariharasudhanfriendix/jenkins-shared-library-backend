def call() {

    def cfg = config()

    echo "Nexus URL: ${cfg.NEXUS.URL}"

    def uploadUrl =
        "${cfg.NEXUS.URL}/repository/${cfg.NEXUS.REPO}/${env.MAVEN_ARTIFACT_PATH}/${env.JAR_FILE_NAME}"

    def jarFile =
        "build/libs/${env.JAR_FILE_NAME}"

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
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