ARG RUNTIME_IMAGE=eclipse-temurin:24-jre

FROM ${RUNTIME_IMAGE}

WORKDIR /app

COPY target/hw3-logs-1.0.jar ./app.jar
COPY src/test/resources/testdata ./testdata

RUN echo "=== FILE SYSTEM DIAGNOSTICS ==="
RUN pwd
RUN ls -la
RUN ls -la testdata/
RUN find /app -type f -name "*.log" -o -name "*.txt"
RUN echo "=== JAVA DIAGNOSTICS ==="
RUN java -version

RUN echo '#!/bin/bash
echo "=== TESTING FILE ACCESS ==="
java -jar app.jar --path /app/testdata/access.log --format json --output /tmp/test.json --help
echo "Exit code: $?"
' > /app/test.sh && chmod +x /app/test.sh

ENTRYPOINT ["/app/test.sh"]
