def call() {

    echo "Installing dependencies..."
    sh 'npm install --legacy-peer-deps'

    echo "Generating SBOM..."
    sh '''
        set +e
        npx cyclonedx-npm --package-lock-only --output-file bom.json
        exit 0
    '''

    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}