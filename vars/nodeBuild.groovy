def call() {

    echo "Cleaning workspace..."
    sh 'rm -rf node_modules'

    echo "Installing CycloneDX..."
    sh 'npm install --save-dev @cyclonedx/cyclonedx-npm --legacy-peer-deps'

    echo "Installing dependencies..."
    sh 'npm install --legacy-peer-deps'

    echo "Generating SBOM..."
    sh 'npx cyclonedx-npm --package-lock-only --ignore-npm-errors --output-file bom.json'

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}