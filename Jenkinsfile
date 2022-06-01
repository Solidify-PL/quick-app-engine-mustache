@Library('CIDD') _

genericBuildPipeline() {

    useTemplate('rzm-jenkins-agent') {
        properties {
            imageName = 'qa/qa-engine-mustache'
            registry = 'docker-releases.internal.solidify.pl'
            contextDir = '.'
            dockerfileLocation = 'src/main/docker/Dockerfile'
        }
        features {
            disable {
                ds {}
            }
        }
    }
}
