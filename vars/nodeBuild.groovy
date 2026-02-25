def call() {

    echo "Cleaning workspace..."
    sh 'rm -rf node_modules package-lock.json'

    echo "Installing dependencies cleanly..."
    sh 'npm cache clean --force'
    sh 'npm install --legacy-peer-deps'

    echo "Verifying dependency tree..."
    sh 'npm ls || true'

    echo "Generating CycloneDX SBOM..."
    sh 'npx @cyclonedx/cyclonedx-npm --ignore-npm-errors --package-lock-only --output-file bom.json'

    echo "Building Angular project..."
    sh 'npm run build'

    echo "Packaging..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build completed successfully."
}