import com.devops.Utils

def call() {

    def cfg = config()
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

Git Branch    : ${cfg.GIT_BRANCH}
Git Commit    : ${commitInfo.commit}

Build Time    : ${new Date()}
========================================
"""

    echo report

    def fileName = "build-report-${env.BUILD_NUMBER}.txt"

    writeFile file: fileName, text: report
    archiveArtifacts artifacts: fileName, fingerprint: true
}