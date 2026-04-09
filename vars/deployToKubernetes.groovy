def call() {

    def cfg = config()

    def namespace    = cfg.K8S_NAMESPACE
    def image = env.DOCKER_IMAGE
    def artifactId   = env.ARTIFACT_NAME
    def manifestFile = "${env.WORKSPACE}/${artifactId}.yml"

    echo "Manifest : ${manifestFile}"
    echo "Image    : ${image}"
    echo "Namespace: ${namespace}"

    withCredentials([file(credentialsId: cfg.KUBECONFIG_FILE, variable: 'KUBECONFIG_FILE')]) {

        // ── Step 1: Verify manifest exists in repo root ───────────────────
        def exists = sh(
            script: "test -f '${manifestFile}' && echo yes || echo no",
            returnStdout: true
        ).trim()

        if (exists != 'yes') {
            error "${artifactId}.yml not found in repo root.\nMake sure '${artifactId}.yml' is committed to the repository."
        }

        // ── Step 2: Show current image line before update ─────────────────
        echo "Before update:"
        sh "grep 'image:' '${manifestFile}'"

        // ── Step 3: Update image tag in YML with BUILD_NUMBER ────────────
        sh """
            sed -i "s|image:.*|image: ${image}|g" '${manifestFile}'
        """

        // ── Step 4: Show updated image line ───────────────────────────────
        echo "After update:"
        sh "grep 'image:' '${manifestFile}'"

        // ── Step 5: kubectl apply from workspace ──────────────────────────
        sh """
            kubectl apply -f '${manifestFile}' \
                -n ${namespace} \
                --kubeconfig=\$KUBECONFIG_FILE
        """
        echo "Applied: ${artifactId} → ${image}"

        // ── Step 6: Wait for rollout ──────────────────────────────────────
        sh """
            kubectl rollout status deployment/${artifactId} \
                -n ${namespace} \
                --kubeconfig=\$KUBECONFIG_FILE \
                --timeout=180s
        """
        echo "Rollout complete ✓"

        // ── Step 7: Show running pods ─────────────────────────────────────
        sh """
            kubectl get pods \
                -n ${namespace} \
                -l app=${artifactId} \
                --kubeconfig=\$KUBECONFIG_FILE
        """
    }
}