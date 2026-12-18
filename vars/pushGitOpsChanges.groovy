def call(String credentialsId, String repoUrl, String commitMessage) {

    echo "================================="
    echo "Pushing GitOps Changes"
    echo "================================="

    dir('gitops') {
        withCredentials([gitUsernamePassword(
            credentialsId: credentialsId,
            gitToolName: 'Default'
        )]) {
            withEnv([
                "GITOPS_REPO=${repoUrl}",
                "GITOPS_COMMIT_MESSAGE=${commitMessage}"
            ]) {
                sh '''
                    git config user.name "Jenkins"
                    git config user.email "jenkins@localhost"

                    git add kubernetes/deployment.yaml

                    if git diff --cached --quiet; then
                        echo "No GitOps changes to commit."
                    else
                        git commit -m "$GITOPS_COMMIT_MESSAGE"
                        git push "$GITOPS_REPO" HEAD:main
                    fi
                '''
            }
        }
    }

    echo "GitOps push step completed!"
}
