def call() {

    echo "Cleaning workspace..."
    sh 'rm -rf node_modules'

    echo "Installing dependencies (deterministic)..."
    sh 'npm ci --legacy-peer-deps'

    echo "Installing CycloneDX tool..."
    sh 'npm install -g @cyclonedx/cyclonedx-npm'

    echo "Generating SBOM..."
    sh 'npm run sbom'

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}