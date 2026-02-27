def call() {

    def pkg = getPackageInfo()
   
    echo "Uploading SBOM to Dependency-Track..."

    withCredentials([string(credentialsId: 'dep', variable: "DEP_API_KEY")]) {

        dependencyTrackPublisher(
            artifact: 'app-sbom.json',
            projectName: pkg.NAME,
            projectVersion: pkg.VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: pkg.GROUP,
                tags: ['frontend']
            ]
        )
    }

    echo "Dependency-Track scan completed."
}