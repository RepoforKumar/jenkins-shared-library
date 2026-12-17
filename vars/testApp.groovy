
def call() {
    echo "================================="
    echo "Starting Unit Tests"
    echo "================================="

    sh 'mvn test'

    echo "Unit Tests Completed Successfully!"
}
