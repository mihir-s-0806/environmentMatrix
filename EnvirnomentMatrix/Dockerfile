# Multi-stage build for Java 17 Maven application

# Stage 1: Build stage
FROM artifactory.aexp.com/docker-byoi-base/eclipse-temurin-17-mvn:v13 AS builder

# Set working directory
WORKDIR /app

# Copy Maven files for dependency caching
COPY pom.xml .
COPY .mvn/ .mvn/
COPY settings.xml .
# Download dependencies (this layer will be cached if pom.xml doesn’t change)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean install -DskipTests -B



# Stage 2: Runtime stage
FROM artifactory.aexp.com/paas-registry-base/hydra-jdk17:latest

# Set working directory
WORKDIR /usr/src/app


# Copy the built JAR from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Copy entrypoint script
COPY --chown=root:root entrypoint.sh /usr/src/app/entrypoint.sh
RUN chmod +x /usr/src/app/entrypoint.sh

# Expose application port (adjust as needed)
EXPOSE 8080

# Change ownership only after build steps
RUN chown -R 1001:0 /usr/src/app

USER 1001

# Run the application
ENTRYPOINT ["/usr/src/app/entrypoint.sh"]