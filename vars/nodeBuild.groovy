def call() {

    echo "Installing dependencies..."
    sh 'npm ci --legacy-peer-deps'

    echo "Generating CycloneDX SBOM..."
    sh 'npx @cyclonedx/cyclonedx-npm --package-lock-only --output-file bom.json'

    echo "Creating ZIP artifact..."
    sh 'npm run build:zip'

    echo "Packaging dist folder..."
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM generation completed successfully."
}