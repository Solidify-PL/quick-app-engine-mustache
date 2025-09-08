FROM ubuntu:latest

COPY mustache-cli /var/lib/qa/bin/mustache-cli

WORKDIR /var/lib/qa/bin

ENTRYPOINT ["/var/lib/qa/bin/mustache-cli"]
CMD ["/input", "-o", "/output"]
