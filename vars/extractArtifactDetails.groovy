def call() {

    env.ARTIFACT_GROUP = sh(
        script: "./gradlew properties -q | grep '^group:' | awk '{print \$2}'",
        returnStdout: true
    ).trim()

    env.ARTIFACT_VERSION = sh(
        script: "./gradlew properties -q | grep '^version:' | awk '{print \$2}'",
        returnStdout: true
    ).trim()

    env.ARTIFACT_FILE = sh(
        script: "ls build/libs/*.jar | grep -v plain | head -1 | xargs -n1 basename",
        returnStdout: true
    ).trim()

    echo "Group    : ${env.ARTIFACT_GROUP}"
    echo "Version  : ${env.ARTIFACT_VERSION}"
    echo "File     : ${env.ARTIFACT_FILE}"
}