def call() {

    def cfg = config()

    checkout scmGit(
        branches: [[name: cfg.GIT_BRANCH]],
        extensions: [],
        userRemoteConfigs: [[
            credentialsId: 'app',
            url: cfg.GIT_URL
        ]]
    )
}