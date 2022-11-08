@Library('CIDD') _


genericBuildPipeline {

    useTemplate('rzm-lib-mvnw') {
        properties {
            defaultAgentImage = 'ghcr.io/graalvm/native-image:ol8-java11-22.2.0'
            sca = [
                sonar: [
                    agentImage: 'ghcr.io/graalvm/native-image:ol8-java11-22.2.0'
                ]
            ]
            validate = [
                checkstyle: [
                    enabled: true
                ]
            ]
        }
    }

    stages {
        _package {
            dockerBuild {
                imageName 'qa/qa-engine-mustache'
                dockerfileLocation './src/main/docker/Dockerfile'
                contextDir './target'
            }
        }

        install {
            dockerPush {
                imageName 'qa/qa-engine-mustache'
                registry 'docker-releases.internal.solidify.pl'
            }
        }

    }
}
