def call(String repoUrl, String credentialsId) {

    echo "================================="
    echo "Checking Out GitOps Repository"
    echo "================================="

    dir('gitops') {
        git branch: 'main',
            credentialsId: credentialsId,
            url: repoUrl
    }

    echo "GitOps Repository Checkout Completed!"
}
