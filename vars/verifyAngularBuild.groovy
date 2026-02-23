def call() {
    sh '''
        echo "Checking Angular build..."
        ls -l dist/homeplus/browser || exit 1
    '''
}