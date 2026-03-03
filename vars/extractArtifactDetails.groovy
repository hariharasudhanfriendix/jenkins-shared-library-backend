def call() {

    def props = sh(
        script: "./gradlew properties -q",
        returnStdout: true
    ).trim()

    def groupMatch   = props =~ /group:\s*(.+)/
    def versionMatch = props =~ /version:\s*(.+)/

    env.ARTIFACT_GROUP   = groupMatch ? groupMatch[0][1].trim() : ""
    env.ARTIFACT_VERSION = versionMatch ? versionMatch[0][1].trim() : ""

    // Get project folder name
    env.ARTIFACT_NAME = sh(
        script: "basename `pwd`",
        returnStdout: true
    ).trim()

    env.ARTIFACT_FILE = "${env.ARTIFACT_NAME}-${env.ARTIFACT_VERSION}.jar"

    echo "Group    : ${env.ARTIFACT_GROUP}"
    echo "Name     : ${env.ARTIFACT_NAME}"
    echo "Version  : ${env.ARTIFACT_VERSION}"
    echo "File     : ${env.ARTIFACT_FILE}"
}