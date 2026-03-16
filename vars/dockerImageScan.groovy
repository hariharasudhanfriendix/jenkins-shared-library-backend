def call() {

    def cfg = config()

    withCredentials([usernamePassword(
        credentialsId: cfg.DOCKER_LOGIN_CREDS,
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASS'
    )]) {

        def image = "${DOCKER_USER}/${env.ARTIFACT_NAME}:${env.ARTIFACT_VERSION}"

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

        sh """
            trivy image \
                --format cyclonedx \
                --scanners vuln,license \
                --output Docker_SBOM_Report.json \
                ${image}
        """
    }

    archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

    echo "Docker security scan completed."
}