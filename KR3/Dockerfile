FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -B clean verify
# Allows docker build --target test and docker run ... to run JUnit again.
FROM build AS test
ENTRYPOINT ["mvn", "-B", "test"]
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=build /src/target/sort-visualizer-1.0.0.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
CMD ["--demo"]
