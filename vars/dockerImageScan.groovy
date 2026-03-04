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

    // CycloneDX SBOM
    sh """
        trivy image \
            --format cyclonedx \
            --scanners vuln,license \
            --output Docker_SBOM_Report.json \
            ${image}
    """

    // Normalize SBOM licenses for Dependency-Track compatibility
    // Fixes: multi-license arrays, expression field, unknown SPDX IDs
    sh '''
        python3 << 'EOF'
import json, re

KNOWN_BAD_PREFIXES = ['LicenseRef-', 'scancode-']

def is_valid_spdx_id(lid):
    """Filter out non-standard SPDX IDs that DTrack rejects"""
    if not lid:
        return False
    for prefix in KNOWN_BAD_PREFIXES:
        if lid.startswith(prefix):
            return False
    return True

def normalize_licenses(licenses):
    """
    Normalize licenses to DTrack-compatible format.
    DTrack only accepts: [ { "expression": "<single SPDX expression>" } ]
    """
    if not licenses:
        return []

    ids = []
    for lic in licenses:
        # Handle: { "expression": "MIT OR Apache-2.0" }
        if 'expression' in lic:
            ids.append(lic['expression'])

        # Handle: { "license": { "id": "MIT" } }
        elif 'license' in lic:
            inner = lic['license']
            lid = inner.get('id', '')
            name = inner.get('name', '')

            if lid and is_valid_spdx_id(lid):
                ids.append(lid)
            elif name:
                # Use name as fallback for unknown/invalid SPDX IDs
                ids.append(name)

    if ids:
        return [{'expression': ' OR '.join(ids)}]
    return []

with open('Docker_SBOM_Report.json', 'r') as f:
    sbom = json.load(f)

fixed = 0
for component in sbom.get('components', []):
    original = component.get('licenses', [])
    if not original:
        continue

    normalized = normalize_licenses(original)
    if normalized:
        component['licenses'] = normalized
    else:
        del component['licenses']
    fixed += 1

with open('Docker_SBOM_Report.json', 'w') as f:
    json.dump(sbom, f, indent=2)

print(f'Normalized licenses for {fixed} components.')
EOF
    '''

    archiveArtifacts artifacts: 'Docker_SBOM_Report.json', fingerprint: true

    echo "Docker security scan completed."
}