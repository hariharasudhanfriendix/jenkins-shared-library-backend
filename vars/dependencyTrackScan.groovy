def call() {

    def pkg = getPackageInfo()

    withCredentials([string(credentialsId: 'dep', variable: "DEP_API_KEY")]) {

        dependencyTrackPublisher(
            artifact: 'bom.json',
            projectName: pkg.NAME,
            projectVersion: pkg.VERSION,
            synchronous: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: pkg.GROUP,
                tags: ['frontend']
            ]
        )
    }
}