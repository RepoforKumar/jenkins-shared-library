def call(String imageName, String imageTag) {

    echo "================================="
    echo "Updating GitOps Image Tag"
    echo "================================="

    dir('gitops') {
        sh """
            sed -i 's|${imageName}:[0-9]*|${imageName}:${imageTag}|' kubernetes/deployment.yaml

            echo "Updated Docker image:"
            grep 'image:' kubernetes/deployment.yaml
        """
    }

    echo "GitOps Image Update Completed!"
}
