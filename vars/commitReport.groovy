import com.logicfocus.devops.Utils

def call() {

    def pkg = readJSON file: 'package.json'
    def commitInfo = Utils.getCommitDetails(this)

    def report = """
========================================
Application Commit Report
========================================
Application : ${pkg.name}
Version     : ${pkg.version}
Branch      : ${env.BRANCH_NAME}
Commit ID   : ${commitInfo.commit}
Author      : ${commitInfo.author}
Email       : ${commitInfo.email}
Date        : ${commitInfo.date}
Message     : ${commitInfo.message}
========================================
"""

    echo report

    // Write file
    writeFile file: 'commit-report.txt', text: report

    // Archive file
    archiveArtifacts artifacts: 'commit-report.txt', fingerprint: true
}