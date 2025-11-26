ARG RUNTIME_IMAGE=eclipse-temurin:24-jre

FROM ${RUNTIME_IMAGE}

WORKDIR /app
USER nobody

COPY target/hw3-logs-1.0.jar ./app.jar

COPY src/test/resources/testdata ./testdata

ENTRYPOINT ["java", "-jar", "app.jar"]
