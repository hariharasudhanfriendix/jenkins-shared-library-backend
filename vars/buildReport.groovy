import com.devops.Utils

def call() {

    def commitInfo = Utils.getCommitDetails(this)

    def buildDuration = currentBuild.duration
    def buildStatus   = currentBuild.currentResult

    def triggeredBy = currentBuild.rawBuild.getCauses()
        .collect { it.shortDescription }
        .join(", ")

    def report = """
========================================
Jenkins Build Report
========================================
Job Name      : ${env.JOB_NAME}
Build Number  : ${env.BUILD_NUMBER}
Build Status  : ${buildStatus}
Build URL     : ${env.BUILD_URL}
Build Duration: ${buildDuration} ms
Triggered By  : ${triggeredBy}

Node          : ${env.NODE_NAME}
Workspace     : ${env.WORKSPACE}

Git Branch    : ${commitInfo.branch}
Git Commit    : ${commitInfo.commit}

Build Time    : ${new Date()}
========================================
"""

    echo report

    def buildDetail = [
        jobName      : env.JOB_NAME,
        buildNumber  : env.BUILD_NUMBER,
        buildStatus  : buildStatus,
        buildUrl     : env.BUILD_URL,
        buildDuration: "${buildDuration} ms",
        triggeredBy  : triggeredBy,
        node         : env.NODE_NAME,
        workspace    : env.WORKSPACE,
        gitBranch    : commitInfo.branch,
        gitCommit    : commitInfo.commit,
        buildTime    : "${new Date()}"
    ]

    // Write JSON file
    writeFile file: 'BuildDetails.json', text: groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(buildDetail))

    // Archive both files
    def txtFile = "build-report-${env.BUILD_NUMBER}.txt"
    writeFile file: txtFile, text: report
    archiveArtifacts artifacts: "BuildDetails.json, ${txtFile}", fingerprint: true
}