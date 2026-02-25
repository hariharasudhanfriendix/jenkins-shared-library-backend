def call() {

    echo "Cleaning workspace..."
    sh 'rm -rf node_modules'
    sh 'npm install --save-dev @cyclonedx/cyclonedx-npm --legacy-peer-deps'

    echo "Installing dependencies (deterministic)..."
    sh 'npm install --legacy-peer-deps'
    


    echo "Generating SBOM..."
    sh 'npm run sbom'

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}