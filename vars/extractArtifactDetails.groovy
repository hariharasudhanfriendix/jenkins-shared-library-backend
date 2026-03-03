def call() {

    // Get group silently
    env.ARTIFACT_GROUP = sh(
        script: '''
            set +x
            ./gradlew properties -q | grep '^group:' | awk '{print $2}'
        ''',
        returnStdout: true
    ).trim()

    // Get real jar file silently
    def jarFile = sh(
        script: '''
            set +x
            ls build/libs/*.jar | grep -v plain | head -1 | xargs -n1 basename
        ''',
        returnStdout: true
    ).trim()

    // Remove .jar
    jarFile = jarFile.replace(".jar", "")

    // Remove -SNAPSHOT
    jarFile = jarFile.replace("-SNAPSHOT", "")

    def lastDash = jarFile.lastIndexOf("-")

    env.ARTIFACT_NAME = jarFile.substring(0, lastDash)
    env.ARTIFACT_VERSION = jarFile.substring(lastDash + 1)

    env.GROUP_PATH = env.ARTIFACT_GROUP.replace(".", "/")
    env.MAVEN_ARTIFACT_PATH =
        "${env.GROUP_PATH}/${env.ARTIFACT_NAME}/${env.ARTIFACT_VERSION}"

    echo "Name       : ${env.ARTIFACT_NAME}"
    echo "Group      : ${env.ARTIFACT_GROUP}"
    echo "Version    : ${env.ARTIFACT_VERSION}"
    echo "Maven Path : ${env.MAVEN_ARTIFACT_PATH}"
}