def call() {
    def cfg = config()
    def image = "${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}"
    echo "Scanning Docker Image: ${image}"
    sh """
        trivy image \
        --severity HIGH,CRITICAL \
        --format json \
        --output trivy-report.json \
        --no-progress \
        ${image}
    """
    archiveArtifacts artifacts: 'trivy-report.json', fingerprint: true
    sh """
        trivy image \
        --severity CRITICAL \
        --exit-code 1 \
        --no-progress \
        ${image} || true
    """
}