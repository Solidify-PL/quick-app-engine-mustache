1. download graalvm
2. make sure GRAALVM_HOME jest zdefiniowany
3. build docker image

```
docker build -t solidify-qa-docker.dspr.deploy-sphere.cloud/quick-app/mustache-cli:latest -f src/main/docker/Dockerfile target/
docker push solidify-qa-docker.dspr.deploy-sphere.cloud/quick-app/mustache-cli:latest
```
