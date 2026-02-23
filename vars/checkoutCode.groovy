def call() {
    checkout scmGit(
        branches: [[name: 'main']],
        extensions: [],
        userRemoteConfigs: [[
            credentialsId: 'app',
            url: 'https://logicfocus.devops@bitbucket.org/logicfocus/hps-ui.git'
        ]]
    )
}