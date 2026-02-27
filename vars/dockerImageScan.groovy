stage('Docker Scan') {
    steps {
        script {

            def cfg = config()
            def image = "${cfg.IMAGE_NAME}:${cfg.IMAGE_TAG}"

            echo "======================================"
            echo "Scanning Docker Image: ${image}"
            echo "======================================"

            sh """
                trivy image \
                --severity HIGH,CRITICAL \
                --format json \
                --output trivy-report.json \
                --no-progress \
                --scanners vuln \
                ${image} || true
            """

            archiveArtifacts artifacts: 'trivy-report.json', fingerprint: true

            echo "Docker scan completed. Report archived."
        }
    }
}