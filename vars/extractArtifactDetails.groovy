def call() {

    // 1️⃣ Get group
    env.ARTIFACT_GROUP = sh(
        script: '''
            set +x
            ./gradlew properties -q | grep '^group:' | awk '{print $2}'
        ''',
        returnStdout: true
    ).trim()

    // 2️⃣ Detect actual JAR file (ignore -plain)
    def jarFiles = sh(
        script: '''
            set +x
            ls build/libs/*.jar | grep -v plain
        ''',
        returnStdout: true
    ).trim().split("\n")

    env.JAR_FILE = jarFiles[0].trim()
    env.JAR_FILE_NAME = env.JAR_FILE.tokenize('/').last()

    // Remove .jar
    def jarBase = env.JAR_FILE_NAME.replace(".jar", "")

    // Remove -SNAPSHOT
    jarBase = jarBase.replace("-SNAPSHOT", "")

    def lastDash = jarBase.lastIndexOf("-")

    env.ARTIFACT_NAME = jarBase.substring(0, lastDash)
    env.ARTIFACT_VERSION = jarBase.substring(lastDash + 1)

    env.GROUP_PATH = env.ARTIFACT_GROUP.replace(".", "/")
    env.MAVEN_ARTIFACT_PATH =
        "${env.GROUP_PATH}/${env.ARTIFACT_NAME}/${env.ARTIFACT_VERSION}"

    
    echo "Name         : ${env.ARTIFACT_NAME}"
    echo "Group        : ${env.ARTIFACT_GROUP}"
    echo "Version      : ${env.ARTIFACT_VERSION}"
    echo "Maven Path   : ${env.MAVEN_ARTIFACT_PATH}"
    echo "JAR file     : ${env.JAR_FILE_NAME}"
}