def call() {

    echo "Uploading SBOMs to Dependency-Track..."

    withCredentials([string(credentialsId: 'dep', variable: "DEP_API_KEY")]) {

        // Upload Application SBOM
        dependencyTrackPublisher(
            artifact: "build/reports/bom.xml",
            projectName: env.ARTIFACT_NAME,
            projectVersion: env.ARTIFACT_VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: env.ARTIFACT_GROUP,
                tags: ['backend', env.ARTIFACT_NAME, 'application']
            ]
        )

        // Upload Docker SBOM
        dependencyTrackPublisher(
            artifact: "Docker_SBOM_Report.json",
            projectName: "${env.ARTIFACT_NAME}-image",
            projectVersion: env.ARTIFACT_VERSION,
            synchronous: true,
            autoCreateProjects: true,
            dependencyTrackApiKey: DEP_API_KEY,
            projectProperties: [
                group: env.ARTIFACT_GROUP,
                tags: ['backend', env.ARTIFACT_NAME, 'docker']
            ]
        )
    }

    echo "Dependency-Track SBOM upload completed."
}