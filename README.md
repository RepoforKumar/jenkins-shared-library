# Jenkins Shared Library — Reusable CI/CD Pipeline Steps

A Jenkins Shared Library containing reusable Groovy pipeline steps for building and testing an application, creating a Docker image, publishing it to Amazon ECR, and updating a GitOps repository.

This library is used by the [Spring PetClinic CI/CD project](https://github.com/RepoforKumar/spring-petclinic-devops).

## Why a Shared Library?

Instead of keeping every shell command and integration detail inside an application's Jenkinsfile, common pipeline operations are implemented once as reusable functions. The application Jenkinsfile becomes shorter and easier to read, while the same functions can be reused by other Jenkins pipelines.

## Architecture and usage flow

```mermaid
flowchart TD
    A[Application Jenkinsfile] --> B[Global Pipeline Library: devops-shared-library]
    B --> C[buildApp]
    B --> D[testApp]
    B --> E[buildImage]
    B --> F[ecrLogin]
    B --> G[pushToEcr]
    B --> H[checkoutGitOps]
    B --> I[updateGitOpsImage]
    B --> J[pushGitOpsChanges]
    C --> K[Maven]
    D --> K
    E --> L[Docker]
    F --> M[Amazon ECR]
    G --> M
    H --> N[GitOps repository]
    I --> N
    J --> N
```

## Available steps

| Global variable | Purpose |
|---|---|
| `buildApp()` | Runs `mvn clean package -DskipTests` |
| `testApp()` | Runs `mvn test` |
| `buildImage(imageName, imageTag)` | Builds a Docker image using the supplied name and tag |
| `ecrLogin(awsAccountId, awsRegion)` | Authenticates Docker to the regional Amazon ECR registry using AWS CLI |
| `pushToEcr(imageName, imageTag, awsAccountId, awsRegion)` | Tags and pushes the image to ECR |
| `checkoutGitOps(repoUrl, credentialsId)` | Checks out the GitOps repository into the `gitops/` workspace directory |
| `updateGitOpsImage(imageName, imageTag)` | Updates the image tag in `gitops/kubernetes/deployment.yaml` |
| `pushGitOpsChanges(credentialsId, repoUrl, commitMessage)` | Commits and pushes the updated deployment manifest |

The functions are implemented under `vars/`. Jenkins exposes each file as a pipeline step named after the file, without the `.groovy` extension.

## Repository structure

```text
.
└── vars/
    ├── buildApp.groovy
    ├── testApp.groovy
    ├── buildImage.groovy
    ├── ecrLogin.groovy
    ├── pushToEcr.groovy
    ├── checkoutGitOps.groovy
    ├── updateGitOpsImage.groovy
    └── pushGitOpsChanges.groovy
```

## Configure the library in Jenkins

1. Open **Manage Jenkins → System → Global Pipeline Libraries**.
2. Add a library:
   - Name: `devops-shared-library`
   - Default version: `main`
   - Retrieval method: Modern SCM
   - SCM: Git
   - Project repository: `https://github.com/RepoforKumar/jenkins-shared-library.git`
3. Save the configuration.

The application Jenkinsfile imports the library with:

```groovy
@Library('devops-shared-library') _
```

## Example Jenkinsfile usage

```groovy
@Library('devops-shared-library') _

pipeline {
    agent any

    parameters {
        string(name: 'AWS_ACCOUNT_ID', defaultValue: '')
        string(name: 'AWS_REGION', defaultValue: 'us-west-2')
    }

    environment {
        IMAGE_NAME = 'spring-petclinic'
        GITOPS_REPO = 'https://github.com/RepoforKumar/spring-petclinic-gitops.git'
    }

    stages {
        stage('Build') {
            steps { buildApp() }
        }
        stage('Test') {
            steps { testApp() }
        }
        stage('Build Image') {
            steps { buildImage(IMAGE_NAME, "${BUILD_NUMBER}") }
        }
        stage('ECR Login') {
            steps { ecrLogin(params.AWS_ACCOUNT_ID, params.AWS_REGION) }
        }
        stage('Push Image') {
            steps {
                pushToEcr(IMAGE_NAME, "${BUILD_NUMBER}",
                          params.AWS_ACCOUNT_ID, params.AWS_REGION)
            }
        }
        stage('Checkout GitOps') {
            steps {
                checkoutGitOps(GITOPS_REPO, 'github-gitops-credentials')
            }
        }
        stage('Update Image') {
            steps { updateGitOpsImage(IMAGE_NAME, "${BUILD_NUMBER}") }
        }
        stage('Push GitOps') {
            steps {
                pushGitOpsChanges(
                    'github-gitops-credentials',
                    GITOPS_REPO,
                    "Update Spring PetClinic image to build ${BUILD_NUMBER}"
                )
            }
        }
    }
}
```

This is an illustrative usage example aligned with the Spring PetClinic pipeline. The full working Jenkinsfile is maintained in the application repository.

## Prerequisites and credentials

The Jenkins agent executing the pipeline needs:

- Maven and a compatible Java 17 build environment.
- Docker CLI and access to a Docker daemon.
- AWS CLI and an AWS identity authorized to authenticate and push to the target ECR repository.
- Git installed and configured as a Jenkins Git tool named `Default` for the Git username/password binding used by the GitOps push step.
- The GitHub Jenkins credential ID `github-gitops-credentials`, configured as **Username with password**. Its token must have the required repository contents read/write access to the GitOps repository.

The library does not contain credentials. It receives credential IDs and uses Jenkins credential binding for authenticated Git operations. Never commit tokens, passwords or AWS access keys.

## Important implementation details

- Image tags are supplied by the calling pipeline; this project uses the Jenkins build number.
- GitOps checkout occurs in a dedicated `gitops/` subdirectory so the application workspace and deployment repository remain separate.
- The push step stages only `kubernetes/deployment.yaml` and skips the commit if there is no staged change.
- The GitOps push uses Jenkins' `gitUsernamePassword` binding rather than embedding a token in the repository URL.
- The current image update helper expects a numeric image tag in the deployment manifest.

## Limitations

This is a focused learning library, not a fully generalized or production-hardened pipeline framework. The current helpers assume Maven, Docker, Amazon ECR and the documented GitOps repository layout. Before using it for other applications, review and adapt the commands, paths, validation, error handling and permissions.

## Related repositories

- [Spring PetClinic application and Jenkins pipeline](https://github.com/RepoforKumar/spring-petclinic-devops)
- [Spring PetClinic GitOps manifests](https://github.com/RepoforKumar/spring-petclinic-gitops)
