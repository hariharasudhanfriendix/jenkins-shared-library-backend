package com.devops

class Utils implements Serializable {

    static Map getCommitDetails(script) {
        return [
            commit  : script.sh(script: "set +x && git rev-parse --short HEAD", returnStdout: true).trim(),
            author  : script.sh(script: "set +x && git log -1 --pretty=format:%an", returnStdout: true).trim(),
            email   : script.sh(script: "set +x && git log -1 --pretty=format:%ae", returnStdout: true).trim(),
            date    : script.sh(script: "set +x && git log -1 --pretty=format:%ad --date=short", returnStdout: true).trim(),
            message : script.sh(script: "set +x && git log -1 --pretty=format:%s", returnStdout: true).trim(),
            branch  : script.sh(
                script: '''
                    set +x
                    branch=$(git symbolic-ref --short HEAD 2>/dev/null || git describe --all --exact-match HEAD 2>/dev/null || echo "unknown")
                    branch=$(echo "$branch" | sed 's|remotes/origin/||')
                    echo "$branch"
                ''',
                returnStdout: true
            ).trim()
        ]
    }
}