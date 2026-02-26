def call(p) {
    return [
        IMAGE_NAME  : p.IMAGE_NAME,
        IMAGE_TAG   : p.IMAGE_TAG,
        NEXUS_URL   : p.NEXUS_URL,
        NEXUS_REPO  : p.NEXUS_REPO,
        PROJECT_KEY : p.PROJECT_KEY,
        GIT_URL     : p.GIT_URL,
        GIT_BRANCH  : p.GIT_BRANCH
    ]
}