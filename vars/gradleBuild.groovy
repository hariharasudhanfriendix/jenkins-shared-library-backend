def call(Map config = [:]) {

    sh 'chmod +x gradlew'

    withCredentials([usernamePassword(
        credentialsId: 'nexus31',
        usernameVariable: 'nexusUsername',
        passwordVariable: 'nexusPassword'
    )]) {

        sh """
           ./gradlew clean build \
            -PnexusURL=${config.nexusUrl} \
            -PnexusUsername=${nexusUsername} \
            -PnexusPassword=${nexusPassword} \
            --refresh-dependencies -x test
        """
    }
}