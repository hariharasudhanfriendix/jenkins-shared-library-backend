def call() {
    sh 'npm install --legacy-peer-deps'
    sh 'npm run sbom'
    sh 'npm run build:zip'
    sh 'zip -r dist.zip dist/'
}