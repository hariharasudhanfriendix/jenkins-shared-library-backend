import com.devops.Utils

def call() {

    def pkg = readJSON file: 'package.json'
    def commitInfo = Utils.getCommitDetails(this)

    def report = """
========================================
Application Commit Report
========================================
Application : ${pkg.name}
Version     : ${pkg.version}
Branch      : ${commitInfo.branch}
Commit ID   : ${commitInfo.commit}
Author      : ${commitInfo.author}
Email       : ${commitInfo.email}
Date        : ${commitInfo.date}
Message     : ${commitInfo.message}
========================================
"""

    echo report

    def commitDetail = [
        application : pkg.name,
        version     : pkg.version,
        branch      : commitInfo.branch,
        commit      : commitInfo.commit,
        author      : commitInfo.author,
        email       : commitInfo.email,
        date        : commitInfo.date,
        message     : commitInfo.message
    ]

    // Write file
    writeFile file: 'CommitDetails.json', text: groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(commitDetail))

    // Archive file
    archiveArtifacts artifacts: 'CommitDetails.json', followSymlinks: false
}