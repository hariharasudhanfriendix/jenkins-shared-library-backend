def call() {

    def cfg = config()

    checkout([
        $class: 'GitSCM',
        branches: [[name: "*/${cfg.GIT_BRANCH}"]],
        userRemoteConfigs: [[
            credentialsId: 'app',
            url: cfg.GIT_URL
        ]],
        extensions: []
    ])
}