def call() {

    def pkg = getPackageInfo()
   
    echo "Uploading SBOM to Dependency-Track..."

    withCredentials([string(credentialsId: 'dep', variable: "DEP_API_KEY")]) {

        dependencyTrackPublisher(
            artifact: 'bom.json',
            projectName: pkg.NAME,
            projectVersion: pkg.VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: pkg.GROUP,
                tags: ['frontend']
            ],
            failOnPolicyViolation: true,
            failOnViolationFail: true,
            thresholdAnalysisExploitable: 1,
            thresholdAnalysisCritical: 1
        )
    }

    echo "Dependency-Track scan completed."
}