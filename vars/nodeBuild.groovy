def call() {

    sh 'rm -rf node_modules package-lock.json'

    echo "Installing dependencies..."
    sh 'npm install --legacy-peer-deps'

    echo "Generating SBOM..."
    sh 'npx cyclonedx-npm --package-lock-only --output-file app-sbom.json'

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}