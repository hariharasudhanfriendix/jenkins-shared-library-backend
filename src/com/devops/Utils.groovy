package com.devops

class Utils implements Serializable {

    static Map getCommitDetails(script) {
        return [
            commit  : script.sh(script: "git rev-parse --short HEAD", returnStdout: true).trim(),
            author  : script.sh(script: "git log -1 --pretty=format:%an", returnStdout: true).trim(),
            email   : script.sh(script: "git log -1 --pretty=format:%ae", returnStdout: true).trim(),
            date    : script.sh(script: "git log -1 --pretty=format:%ad --date=short", returnStdout: true).trim(),
            message : script.sh(script: "git log -1 --pretty=format:%s", returnStdout: true).trim(),
            branch  : script.env.GIT_BRANCH?.replaceAll('^origin/', '') 
                        ?: script.env.BRANCH_NAME 
                        ?: script.sh(
                            script: "git name-rev --name-only HEAD | sed 's|remotes/origin/||'",
                            returnStdout: true
                        ).trim()
        ]
    }
}