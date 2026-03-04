def call() {

    def pkg = getPackageInfo()

    echo "Uploading SBOMs to Dependency-Track..."

    withCredentials([string(credentialsId: 'dep', variable: "DEP_API_KEY")]) {

        //  Upload Application SBOM
        dependencyTrackPublisher(
            artifact: "${env.WORKSPACE}/build/reports/bom.xml",
            projectName: pkg.NAME,
            projectVersion: pkg.VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: pkg.GROUP,
                tags: ['frontend', 'application']
            ]
        )

        // Upload Docker Image SBOM
        dependencyTrackPublisher(
            artifact: "${env.WORKSPACE}/Docker_SBOM_Report.json",
            projectName: "${pkg.NAME}-image",
            projectVersion: pkg.VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: pkg.GROUP,
                tags: ['frontend', 'docker']
            ]
        )
    }

    echo "Dependency-Track SBOM upload completed."
}