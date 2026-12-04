FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /src
# Maven Wrapper's pinned checksum is for the ZIP distribution.
RUN apt-get update \
    && apt-get install -y --no-install-recommends unzip \
    && rm -rf /var/lib/apt/lists/*
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/main/ src/main/
RUN ./mvnw -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build --chown=10001:10001 /src/target/queuenexus-0.1.0-SNAPSHOT.jar /app/queuenexus.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/queuenexus.jar"]
