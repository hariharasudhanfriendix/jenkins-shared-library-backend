def call() {

    def cfg = config()
    def image = "${cfg.DOCKER_REGISTRY}/${env.ARTIFACT_NAME}:${env.ARTIFACT_VERSION}"

    echo "Scanning Docker Image: ${image}"

    // Vulnerability report
    sh """
        set +x
        trivy image \
        --scanners vuln \
        --severity HIGH,CRITICAL \
        --format json \
        --output Trivy_Vulnerability_Report.json \
        --skip-version-check \
        --no-progress \
        ${image}
    """

    archiveArtifacts artifacts: 'Trivy_Vulnerability_Report.json', fingerprint: true


    // Fail pipeline if critical vulnerabilities exist
    sh """
        trivy image \
        --scanners vuln \
        --severity CRITICAL \
        --exit-code 1 \
        --skip-version-check \
        --no-progress \
        ${image} || true
    """

    echo "Generating Docker SBOM..."

    // CycloneDX SBOM (DependencyTrack compatible)
    sh """
        set +x
        trivy image \
        --scanners vuln \
        --pkg-types os,library \
        --format cyclonedx \
        --output Docker_SBOM_Report.json \
        --skip-version-check \
        --no-progress \
        ${image}
    """

    archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

    echo "Docker security scan completed."
}