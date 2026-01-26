FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copy parent POM
COPY pom.xml .

# Copy all module POMs (needed for multi-module build resolution)
COPY shared/common-events/pom.xml shared/common-events/pom.xml
COPY infrastructure/config-server/pom.xml infrastructure/config-server/pom.xml
COPY infrastructure/eureka-server/pom.xml infrastructure/eureka-server/pom.xml
COPY infrastructure/api-gateway/pom.xml infrastructure/api-gateway/pom.xml
COPY services/products-service/pom.xml services/products-service/pom.xml
COPY services/orders-service/pom.xml services/orders-service/pom.xml
COPY services/payments-service/pom.xml services/payments-service/pom.xml
COPY services/notifications-service/pom.xml services/notifications-service/pom.xml

# Copy shared module source
COPY shared/common-events/src shared/common-events/src

# Copy notifications service source
COPY services/notifications-service/src services/notifications-service/src

# Build with Maven (only notifications-service and its dependencies)
RUN mvn clean package -pl services/notifications-service -am -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the built jar
COPY --from=build /app/services/notifications-service/target/*.jar app.jar

# Expose port
EXPOSE 8084

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
