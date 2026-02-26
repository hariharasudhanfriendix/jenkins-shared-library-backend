def call() {
    return [
        IMAGE_NAME  : "hps-ui",
        IMAGE_TAG   : "1.1",
        NEXUS_URL   : "192.168.1.162:8081",
        NEXUS_REPO  : "hps-ui",
        PROJECT_KEY : "hps-ui",
        GIT_URL     : "https://logicfocus.devops@bitbucket.org/logicfocus/hps-ui.git",
        GIT_BRANCH  : "master"
    ]
}
