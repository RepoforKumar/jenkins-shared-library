
def call() {
    echo "================================="
    echo "Starting Maven Build"
    echo "================================="

    sh 'mvn clean package'

    echo "Maven Build Completed Successfully!"
}
