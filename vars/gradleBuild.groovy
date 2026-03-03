def call() {

    def cfg = config()

    sh 'chmod +x gradlew'
    sh """
        ./gradlew clean build \
        --refresh-dependencies -x test 
    """
    }
}