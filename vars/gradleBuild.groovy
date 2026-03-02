def call() {

    def cfg = config()

    sh 'chmod +x gradlew'
    withCredentials([usernamePassword(credentialsId: 'nexus31', usernameVariable: 'nexusUsername', passwordVariable: 'nexusPassword')]) {
    sh """
        ./gradlew clean build \
        -PnexusURL=${NEXUS_URL} \
        -PnexusUsername=${nexusUsername} \
        -PnexusPassword=${nexusPassword} \
        --refresh-dependencies -x test 
    """
    }
}