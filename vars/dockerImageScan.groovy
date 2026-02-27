def call() {
    def cfg = config()
    def image = "${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}"
    echo "Scanning Docker Image: ${image}"

    sh """
        trivy image \
        --severity HIGH,CRITICAL \
        --format json \
        --output Trivy_Vulnerability_Report.json \
        --no-progress \
        ${image}
    """
    archiveArtifacts artifacts: 'Trivy_Vulnerability_Report.json', fingerprint: true

    sh """
        trivy image \
        --severity CRITICAL \
        --exit-code 1 \
        --no-progress \
        ${image} || true
    """
    // Generate Docker CycloneDX SBOM

    echo "Generating Docker SBOM..."
    sh """
        trivy image \
        --format cyclonedx \
        --output Docker_SBOM_Report.json \
        --no-progress \
        ${image}
    """
    archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true
}