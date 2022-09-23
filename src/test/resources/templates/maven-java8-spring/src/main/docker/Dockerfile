FROM openjdk:11.0.3-jdk

ADD {{service-name}}-1.0-SNAPSHOT.jar /opt/deploysphere/{{service-name}}.jar

WORKDIR /opt/deploysphere

CMD java -XX:MaxRAMPercentage=50.0 -XX:MinRAMPercentage=50.0 -XshowSettings:vm -Dspring.profiles.active=$KUBERNETES -jar ./{{service-name}}.jar
