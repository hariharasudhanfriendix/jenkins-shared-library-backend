def call() {

    echo "Installing dependencies..."
    sh 'npm install --legacy-peer-deps'

    echo "Installing CycloneDX..."
    sh 'npm install --save-dev @cyclonedx/cyclonedx-npm --legacy-peer-deps'

    echo "Generating SBOM..."
    sh 'npm run sbom'

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}