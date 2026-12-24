FROM eclipse-temurin:21-jdk-jammy@sha256:d8f38a1b0dd10ea48bfdd161614157d29ef6154ca86371446dcd54cadcda8faf AS build
WORKDIR /src

# The Maven Wrapper pins the Maven distribution checksum. Maven strict mode
# requires checksums for resolved dependencies and plugins.
RUN apt-get update \
    && apt-get install -y --no-install-recommends unzip \
    && rm -rf /var/lib/apt/lists/*

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/main/ src/main/
RUN ./mvnw -C -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre-jammy@sha256:48841ca9a17ccf207f8dcdb68fb35032e1994620c3a2458868ffbcd5afe9c3ba
WORKDIR /app
COPY --from=build --chown=10001:10001 /src/target/queuenexus-0.1.0-SNAPSHOT.jar /app/queuenexus.jar

ENV HOME=/tmp
LABEL org.opencontainers.image.title="QueueNexus" \
      org.opencontainers.image.version="0.1.0-SNAPSHOT"
EXPOSE 8080
USER 10001:10001
STOPSIGNAL SIGTERM
HEALTHCHECK --interval=10s --timeout=5s --start-period=90s --retries=6 \
    CMD ["curl", "--fail", "--silent", "--output", "/dev/null", "--max-time", "3", "http://127.0.0.1:8080/actuator/health/readiness"]
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65.0", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/queuenexus.jar"]
