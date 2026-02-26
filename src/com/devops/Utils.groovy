package com.devops

class Utils implements Serializable {

    static Map getCommitDetails(script) {

        def branchName = script.env.BRANCH_NAME ?:
                         script.sh(
                             script: 'git symbolic-ref --short HEAD 2>/dev/null || git rev-parse --abbrev-ref HEAD',
                             returnStdout: true
                         ).trim()

        return [
            commit  : script.sh(script: "git rev-parse --short HEAD", returnStdout: true).trim(),
            author  : script.sh(script: "git log -1 --pretty=format:%an", returnStdout: true).trim(),
            email   : script.sh(script: "git log -1 --pretty=format:%ae", returnStdout: true).trim(),
            date    : script.sh(script: "git log -1 --pretty=format:%ad --date=short", returnStdout: true).trim(),
            message : script.sh(script: "git log -1 --pretty=format:%s", returnStdout: true).trim(),
            branch  : branchName
        ]
    }
}