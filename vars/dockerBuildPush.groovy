def call() {

    def cfg      = config()
    def repoName = env.ARTIFACT_NAME
    def imageTag = env.BUILD_NUMBER

    withCredentials([usernamePassword(
        credentialsId: cfg.DOCKER_LOGIN_CREDS,
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASS'
    )]) {

        // ── 1. Login ──────────────────────────────────────────────────────
        sh '''
            set +x
            echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
        '''

        def image = "${DOCKER_USER}/${repoName}:${imageTag}"
        env.DOCKER_IMAGE = "${image}"


        // ── 2. Build ──────────────────────────────────────────────────────
        
        echo "Building Docker image: ${image}"
        sh "docker build -t ${image} ."

        // ── 3. Get JWT token ──────────────────────────────────────────────
        def loginResp = sh(
            script: '''
                set +x
                curl -s -X POST \
                    -H "Content-Type: application/json" \
                    -d "{\\"username\\": \\"$DOCKER_USER\\", \\"password\\": \\"$DOCKER_PASS\\"}" \
                    https://hub.docker.com/v2/users/login
            ''',
            returnStdout: true
        ).trim()

        def jwtToken = readJSON(text: loginResp).token
        if (!jwtToken) {
            error "Docker Hub JWT login failed. Response: ${loginResp}"
        }
        env.DHUB_JWT = jwtToken
        echo "Docker Hub JWT token obtained successfully."

        // ── 4. Create repo if not exists ──────────────────────────────────
        def repoStatus = sh(
            script: """
                set +x
                curl -s -o /dev/null -w "%{http_code}" \\
                    -H "Authorization: Bearer \${DHUB_JWT}" \\
                    "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/${repoName}/"
            """,
            returnStdout: true
        ).trim()

        if (repoStatus == '200') {
            echo "DockerHub repo '${repoName}' already exists."
        } else {
            echo "Creating DockerHub repo: ${repoName}..."
            sh """
                set +x
                curl -s -X POST \\
                    -H "Authorization: Bearer \${DHUB_JWT}" \\
                    -H "Content-Type: application/json" \\
                    -d '{"name": "${repoName}", "is_private": false}' \\
                    "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/"
            """
            echo "DockerHub repo '${repoName}' created."
        }

        // ── 5. Push ───────────────────────────────────────────────────────
        echo "Pushing Docker image: ${image}"
        sh "docker push ${image}"
        echo "Docker image pushed successfully: ${image}"

        // ── 6. Fetch all numeric tags ─────────────────────────────────────
        echo "Fetching tags for '${repoName}' from Docker Hub..."
        def tagsJson = sh(
            script: """
                set +x
                curl -s \\
                    -H "Authorization: Bearer \${DHUB_JWT}" \\
                    "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/${repoName}/tags/?page_size=100&ordering=last_updated"
            """,
            returnStdout: true
        ).trim()

        def allNumericTags = readJSON(text: tagsJson).results
            .collect  { it.name }
            .findAll  { it ==~ /\d+/ }
            .collect  { it.toInteger() }
            .sort()   // ascending = oldest first

        echo "All numeric tags (oldest→newest): ${allNumericTags}"

        // ── 7. Cleanup old tags beyond MAX_IMAGES_TO_KEEP ─────────────────
        int maxKeep      = cfg.MAX_IMAGES_TO_KEEP ? cfg.MAX_IMAGES_TO_KEEP.toInteger() : 5
        def tagsToDelete = allNumericTags.size() > maxKeep
            ? allNumericTags[0..(allNumericTags.size() - maxKeep - 1)]
            : []

        if (tagsToDelete) {
            echo "Keeping newest ${maxKeep} tags. Deleting: ${tagsToDelete}"
            tagsToDelete.each { oldTag ->
                def delStatus = sh(
                    script: """
                        set +x
                        curl -s -o /dev/null -w "%{http_code}" -X DELETE \\
                            -H "Authorization: Bearer \${DHUB_JWT}" \\
                            "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/${repoName}/tags/${oldTag}/"
                    """,
                    returnStdout: true
                ).trim()
                echo "  → Deleted remote tag :${oldTag} (HTTP ${delStatus})"
                sh "docker rmi \${DOCKER_USER}/${repoName}:${oldTag} 2>/dev/null || true"
            }
        } else {
            echo "No cleanup needed — ${allNumericTags.size()} tag(s) present, keeping ${maxKeep}."
        }

        // Clear JWT — image NOT removed yet (Trivy needs it)
        env.DHUB_JWT = ''
    }
}