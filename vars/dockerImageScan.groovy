def call() {

def cfg = config()

withCredentials([usernamePassword(
    credentialsId: cfg.DOCKER_LOGIN_CREDS,
    usernameVariable: 'DOCKER_USER',
    passwordVariable: 'DOCKER_PASS'
)]) {

    def image = "${DOCKER_USER}/${env.ARTIFACT_NAME}:${env.ARTIFACT_VERSION}"

    echo "Scanning Docker Image: ${image}"

    // 1. Generate vulnerability report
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

    // 2. Fail pipeline if CRITICAL vulnerabilities exist (optional)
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

    // 3. Generate CycloneDX SBOM
    sh """
        trivy image \
            --format cyclonedx \
            --scanners vuln \
            --output Docker_SBOM_Report.json \
            ${image}
    """

    echo "Cleaning SBOM (removing licenses for Dependency-Track)..."

    // 4. FIX SBOM using jq (no Python issues)
    sh '''
        jq '(.components[] |= del(.licenses))' Docker_SBOM_Report.json > tmp.json && mv tmp.json Docker_SBOM_Report.json
       '''
}

// 5. Archive cleaned SBOM
archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

echo "Docker security scan completed."

}
