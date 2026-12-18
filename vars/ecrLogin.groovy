
def call(String awsAccountId, String awsRegion) {

    echo "================================="
    echo "Authenticating with Amazon ECR"
    echo "================================="

    sh """
        aws ecr get-login-password --region ${awsRegion} |
        docker login --username AWS --password-stdin \
        ${awsAccountId}.dkr.ecr.${awsRegion}.amazonaws.com
    """

    echo "ECR Authentication Successful!"
}
