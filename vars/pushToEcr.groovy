
def call(String imageName, String imageTag, String awsAccountId, String awsRegion) {

    def ecrRepository = "${awsAccountId}.dkr.ecr.${awsRegion}.amazonaws.com/${imageName}"

    echo "================================="
    echo "Pushing Docker Image to Amazon ECR"
    echo "================================="

    sh """
        docker tag ${imageName}:${imageTag} ${ecrRepository}:${imageTag}

        docker push ${ecrRepository}:${imageTag}
    """

    echo "Docker Image Pushed Successfully!"
}
