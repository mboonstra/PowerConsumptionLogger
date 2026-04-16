# Build stage
FROM docker.io/library/maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# Copy parent POM and module POMs first for dependency caching
COPY pom.xml .
COPY common-models/pom.xml ./common-models/
COPY energy-metrics-service/pom.xml ./energy-metrics-service/

# Download dependencies (this layer will be cached)
RUN mvn dependency:go-offline -B -pl energy-metrics-service -am

# Copy source code
COPY common-models/src ./common-models/src
COPY energy-metrics-service/src ./energy-metrics-service/src

# Build energy-metrics-service and its dependencies
RUN mvn package -DskipTests -B -pl energy-metrics-service -am

# Runtime stage
FROM docker.io/library/eclipse-temurin:25-jre-alpine
WORKDIR /app

# Create non-root user
RUN adduser -D -u 1000 appuser
USER appuser

COPY --from=build /app/energy-metrics-service/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
