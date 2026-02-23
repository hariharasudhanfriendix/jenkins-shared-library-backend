def call() {
    return [
        DOCKER_USER : "logicfocushub",
        IMAGE_NAME  : "hps-ui",
        IMAGE_TAG   : "1.0",
        NEXUS_URL   : "192.168.1.162:8081",
        NEXUS_REPO  : "hps-ui"
    ]
}