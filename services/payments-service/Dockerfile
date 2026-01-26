# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /build

# Copy parent pom first
COPY pom.xml ./

# Install parent POM
RUN mvn install -N

# Copy and build common-events
COPY shared/common-events ./shared/common-events
WORKDIR /build/shared/common-events
RUN mvn clean install -DskipTests

# Copy and build the service
COPY services/payments-service /build/services/payments-service
WORKDIR /build/services/payments-service
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the built jar
COPY --from=build /build/services/payments-service/target/*.jar app.jar

# Expose the service port
EXPOSE 8083

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=90s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8083/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
