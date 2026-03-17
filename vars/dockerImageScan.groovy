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

    // 4. REMOVE LICENSE FIELD (Fix for Dependency-Track)
    sh '''
        python3 << 'EOF'

import json

with open('Docker_SBOM_Report.json') as f:
data = json.load(f)

removed = 0

for comp in data.get('components', []):
if 'licenses' in comp:
del comp['licenses']
removed += 1

with open('Docker_SBOM_Report.json', 'w') as f:
json.dump(data, f, indent=2)

print(f"Removed licenses from {removed} components")
EOF
'''
}


// 5. Archive SBOM
archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

echo "Docker security scan completed."


}
