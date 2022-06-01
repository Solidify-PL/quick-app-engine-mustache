FROM gradle:7.4.2-jdk11-alpine

WORKDIR /var/lib/qa

ADD src/ src/
ADD gradle/ gradle/
ADD build.gradle build.gradle
ADD gradlew gradlew
ADD gradlew.bat gradlew.bat
ADD settings.gradle .settings.gradle

RUN gradle build --info

ARG JAR_FILE=./build/libs/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-jar","/app.jar"]