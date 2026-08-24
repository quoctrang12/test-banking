# Expects the jar to be built first: `mvn -q clean package` at the repo root.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/discovery-service-1.0.0.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
