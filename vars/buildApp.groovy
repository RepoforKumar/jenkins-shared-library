def call() {
    echo "================================="
    echo "Starting Maven Build"
    echo "================================="

    sh 'mvn clean package -DskipTests'

    echo "Maven Build Completed Successfully!"
}