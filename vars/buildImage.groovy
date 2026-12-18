def call(String imageName, String imageTag) {

    echo "================================="
    echo "Building Docker Image"
    echo "================================="

    sh """
        docker build -t ${imageName}:${imageTag} .
    """

    echo "Docker Image Build Completed Successfully!"
}
