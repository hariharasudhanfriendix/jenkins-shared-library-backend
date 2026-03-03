def call() {

    //  Get group safely from Gradle
    env.ARTIFACT_GROUP = sh(
        script: "./gradlew properties -q | grep '^group:' | awk '{print \$2}'",
        returnStdout: true
    ).trim()

    //  Get actual generated jar file (ignore -plain)
    def jarFile = sh(
        script: "ls build/libs/*.jar | grep -v plain | head -1 | xargs -n1 basename",
        returnStdout: true
    ).trim()

    // Remove .jar extension
    jarFile = jarFile.replace(".jar", "")

    //  Split name and version from file
    def lastDash = jarFile.lastIndexOf("-")

    env.ARTIFACT_NAME = jarFile.substring(0, lastDash)
    env.ARTIFACT_VERSION_FULL = jarFile.substring(lastDash + 1)

    // Remove -SNAPSHOT if present
    env.ARTIFACT_VERSION = env.ARTIFACT_VERSION_FULL.replace("-SNAPSHOT", "")

    echo "Name     : ${env.ARTIFACT_NAME}"
    echo "Group    : ${env.ARTIFACT_GROUP}"
    echo "Version  : ${env.ARTIFACT_VERSION}"
}