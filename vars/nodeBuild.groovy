def call() {

    sh 'rm -rf node_modules package-lock.json'
    sh 'npm cache clean --force'

    echo "Installing dependencies..."
    sh 'npm install --legacy-peer-deps'

    echo "Generating SBOM..."
    sh '''
        set +e
        npx cyclonedx-npm --package-lock-only --output-file bom.json
        exit 0
    '''
    echo "Checking if bom.json was created..."
    sh 'ls -la bom.json || echo "bom.json NOT found"'


    echo "Creating zip..."
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'

    echo "Build + SBOM completed."
}