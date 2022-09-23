FROM openjdk:11.0.3-jdk

ADD src/main/scripts/qa-engine.sh /var/lib/qa/bin/qa-engine.sh
RUN chmod +x /var/lib/qa/bin/qa-engine.sh


CMD 'qa-engine.sh'