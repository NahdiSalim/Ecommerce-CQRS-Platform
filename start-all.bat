@echo off
echo ========================================
echo  E-Commerce CQRS Platform Startup
echo ========================================
echo.

echo [1/6] Starting Docker infrastructure...
cd infrastructure
docker-compose up -d
echo Waiting for containers to be healthy (30 seconds)...
timeout /t 30 /nobreak > nul
echo.

echo [2/6] Starting Config Server...
start cmd /k "cd config-server && mvn spring-boot:run"
timeout /t 15 /nobreak > nul
echo.

echo [3/6] Starting Eureka Server...
start cmd /k "cd eureka-server && mvn spring-boot:run"
timeout /t 15 /nobreak > nul
echo.

echo [4/6] Starting API Gateway...
start cmd /k "cd api-gateway && mvn spring-boot:run"
timeout /t 15 /nobreak > nul
echo.

cd ../services

echo [5/6] Starting Products Service...
start cmd /k "cd products-service && mvn spring-boot:run"
timeout /t 5 /nobreak > nul

echo [5/6] Starting Orders Service...
start cmd /k "cd orders-service && mvn spring-boot:run"
timeout /t 5 /nobreak > nul

echo [5/6] Starting Payments Service...
start cmd /k "cd payments-service && mvn spring-boot:run"
echo.

cd ..

echo ========================================
echo  Startup Complete!
echo ========================================
echo.
echo Services will be available shortly at:
echo   - API Gateway:      http://localhost:8080
echo   - Eureka Dashboard: http://localhost:8761
echo   - Axon Dashboard:   http://localhost:8024
echo   - Products Swagger: http://localhost:8081/swagger-ui.html
echo   - Orders Swagger:   http://localhost:8082/swagger-ui.html
echo   - Payments Swagger: http://localhost:8083/swagger-ui.html
echo   - Grafana:          http://localhost:3000
echo   - Prometheus:       http://localhost:9090
echo.
echo Please wait 2-3 minutes for all services to start completely.
echo.
pause
