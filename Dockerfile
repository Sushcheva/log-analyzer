ARG RUNTIME_IMAGE=eclipse-temurin:24-jre

FROM ${RUNTIME_IMAGE}

WORKDIR /app

COPY target/hw3-logs-1.0.jar ./app.jar
COPY src/test/resources/testdata ./testdata

USER 1000

ENTRYPOINT ["java", "-jar", "app.jar"]
