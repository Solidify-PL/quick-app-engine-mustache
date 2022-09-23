@Library('CIDD') _


genericBuildPipeline {

    useTemplate('rzm-lib-mvnw') {
        properties {
            defaultAgentImage = 'ghcr.io/graalvm/native-image:ol8-java11-22.2.0'
            validate = [
                checkstyle: [
                    enabled: true
                ]
            ]
        }
    }
}
