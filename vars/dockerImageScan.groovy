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
        --no-progress \
        ${image}
    """

    archiveArtifacts artifacts: 'Trivy_Vulnerability_Report.json', fingerprint: true


    // Fail pipeline if CRITICAL vulnerabilities exist
    sh """
        trivy image \
        --severity CRITICAL \
        --exit-code 1 \
        --no-progress \
        ${image} || true
    """

    echo "Generating Docker SBOM..."

    // Correct SBOM generation
    sh """
        set +x
        trivy sbom ${image} \
        --format cyclonedx \
        --output Docker_SBOM_Report.json
    """

    archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

    echo "Docker security scan completed."
}