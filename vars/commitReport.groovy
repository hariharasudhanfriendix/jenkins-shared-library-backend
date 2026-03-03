import com.devops.Utils
import groovy.json.JsonOutput

def call() {

    def commitInfo = Utils.getCommitDetails(this)

    def report = """
========================================
Application Commit Report
========================================
Application : ${env.ARTIFACT_NAME}
Version     : ${env.ARTIFACT_VERSION}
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
        application : env.ARTIFACT_NAME,
        version     : env.ARTIFACT_VERSION,
        branch      : commitInfo.branch,
        commit      : commitInfo.commit,
        author      : commitInfo.author,
        email       : commitInfo.email,
        date        : commitInfo.date,
        message     : commitInfo.message
    ]

    // Write JSON file
    writeFile(
        file: 'CommitDetails.json',
        text: JsonOutput.prettyPrint(JsonOutput.toJson(commitDetail))
    )

    // Archive file
    archiveArtifacts artifacts: 'CommitDetails.json', followSymlinks: false
}