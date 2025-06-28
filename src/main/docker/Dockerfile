FROM gcr.io/distroless/static-debian11:debug

COPY mustache-cli /var/lib/qa/bin/mustache-cli

WORKDIR /var/lib/qa/bin

ENTRYPOINT ["/var/lib/qa/bin/mustache-cli"]
CMD ["/input", "-o", "/output"]
