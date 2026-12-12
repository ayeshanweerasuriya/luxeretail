# ---- Stage 1: build the jar with Maven (tests run in the CI pipeline, not here) ----
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# Copy the build files first so dependency downloads are cached between builds
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---- Stage 2: small runtime image (JRE only, no build tools or source code) ----
FROM eclipse-temurin:21-jre-alpine

# Run as a non-root user: a compromised app can't take over the container
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /workspace/target/payment-service-*.jar app.jar
USER app

EXPOSE 8084

# Let the JVM size its heap from the container's memory limit
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8084/actuator/health/liveness || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
