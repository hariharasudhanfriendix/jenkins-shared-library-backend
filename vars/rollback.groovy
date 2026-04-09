def call() {

    def cfg = config()
    def artifactId   = env.ARTIFACT_NAME

    if (!params.ROLLBACK_BUILD?.trim()) {
        error "ROLLBACK_BUILD is empty. Please enter the build number to rollback to."
    }
    if (!(params.ROLLBACK_BUILD.trim() ==~ /\d+/)) {
        error "ROLLBACK_BUILD must be a numeric build number (e.g. 30). Got: '${params.ROLLBACK_BUILD}'"
    }

    withCredentials([usernamePassword(
        credentialsId: cfg.DOCKER_LOGIN_CREDS,
        usernameVariable: 'DOCKER_USER',
        passwordVariable: 'DOCKER_PASS'
    )]) {

        def rollbackTag   = params.ROLLBACK_BUILD.trim()
        def rollbackImage = "${DOCKER_USER}/${artifactId}:${rollbackTag}" 
        def namespace     = cfg.K8S_NAMESPACE

        withCredentials([file(credentialsId: cfg.KUBECONFIG_FILE, variable: 'KUBECONFIG_FILE')]) {

            // ── Show current running image ────────────────────────────────
            def currentImage = sh(
                script: """
                    kubectl get deployment ${artifactId} \
                        -n ${namespace} \
                        --kubeconfig=\$KUBECONFIG_FILE \
                        -o jsonpath='{.spec.template.spec.containers[0].image}'
                """,
                returnStdout: true
            ).trim()

            echo "=== Rollback Details ==="
            echo "Deployment   : ${artifactId}"
            echo "Current image: ${currentImage}"
            echo "Rollback to  : ${rollbackImage}"

            // ── Verify tag exists on Docker Hub ──────────────────────────
            def tagCheck = sh(
                script: """
                    set +x
                    curl -s -o /dev/null -w "%{http_code}" \
                        "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/${artifactId}/tags/${rollbackTag}/"
                """,
                returnStdout: true
            ).trim()

            if (tagCheck != '200') {
                def availTags = sh(
                    script: """
                        set +x
                        curl -s \
                            "https://hub.docker.com/v2/repositories/\${DOCKER_USER}/${artifactId}/tags/?page_size=10&ordering=last_updated" \
                        | grep -o '"name":"[^"]*"' | grep -o '[0-9]*' | head -5
                    """,
                    returnStdout: true
                ).trim()
                error "Tag '${rollbackTag}' not found on Docker Hub.\nAvailable last 5 tags: ${availTags}\nOnly the last ${cfg.MAX_IMAGES_TO_KEEP} builds are kept."
            }

            echo "Tag '${rollbackTag}' verified on Docker Hub ✓"

            // ── kubectl set image ─────────────────────────────────────────
            sh """
                kubectl set image deployment/${artifactId} \
                    ${artifactId}=${rollbackImage} \
                    -n ${namespace} \
                    --kubeconfig=\$KUBECONFIG_FILE
            """

            // ── Wait for rollout ──────────────────────────────────────────
            sh """
                kubectl rollout status deployment/${artifactId} \
                    -n ${namespace} \
                    --kubeconfig=\$KUBECONFIG_FILE \
                    --timeout=180s
            """
            echo "Rollback complete ✓"

            // ── Show pods ─────────────────────────────────────────────────
            sh """
                kubectl get pods \
                    -n ${namespace} \
                    -l app=${artifactId} \
                    --kubeconfig=\$KUBECONFIG_FILE
            """
        }   
    }      
}