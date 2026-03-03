def call() {
    return [
        IMAGE_NAME  : params.IMAGE_NAME,
        IMAGE_TAG   : params.IMAGE_TAG,
        NEXUS_URL   : params.NEXUS_URL,
        NEXUS_REPO  : params.NEXUS_REPO,
        PROJECT_KEY : params.PROJECT_KEY,
        GIT_URL     : params.GIT_URL,
        GIT_BRANCH  : params.GIT_BRANCH,
        BUILD_ARTIFACT_REPO : params.BUILD_ARTIFACT_REPO

    ]
}