# 📊 Grafana & Prometheus Demo Guide

## 🎯 Quick Access

### Prometheus
- **URL**: http://localhost:9090
- **Targets**: http://localhost:9090/targets (Show all monitored services)
- **Graph**: http://localhost:9090/graph (Query metrics directly)

### Grafana
- **URL**: http://localhost:3000
- **Username**: `admin`
- **Password**: `admin`
- **Dashboard**: Dashboards → E-Commerce Microservices → Spring Boot Microservices - CQRS Platform

---

## 🎓 Demo Flow for Teacher Presentation

### 1️⃣ Show Prometheus Monitoring (2 minutes)
1. Open http://localhost:9090/targets
2. **Explain**: "Prometheus is scraping metrics from all our microservices"
3. **Show**: Green "UP" status for:
   - products-service
   - orders-service
   - payments-service
   - api-gateway
   - config-server (if available)
   - eureka-server (if available)

### 2️⃣ Show Grafana Dashboard (3 minutes)
1. Open http://localhost:3000
2. Login with admin/admin (skip password change)
3. Navigate: Dashboards → E-Commerce Microservices → Spring Boot Microservices - CQRS Platform
4. **Explain**: "Grafana visualizes the metrics collected by Prometheus"
5. **Point out key panels**:
   - **Services UP gauge**: Shows how many services are healthy
   - **HTTP Request Rate**: Real-time requests per second
   - **Response Time**: How fast our services respond
   - **Memory Usage**: JVM memory consumption
   - **CPU Usage**: System resource usage

### 3️⃣ Generate Live Activity (2 minutes)
1. Open PowerShell in project directory
2. Run: `.\test-grafana-metrics.ps1`
3. **While script runs, show**:
   - Grafana dashboard updating in real-time
   - Request rates spiking
   - Total requests counter increasing
4. **Explain**: "The dashboard auto-refreshes every 5 seconds to show real-time metrics"

### 4️⃣ Explain the Architecture (2 minutes)
```
┌──────────────┐
│ Microservices│ → Expose /actuator/prometheus endpoint
└──────┬───────┘
       │
       ↓
┌──────────────┐
│  Prometheus  │ → Scrapes metrics every 10-15 seconds
└──────┬───────┘
       │
       ↓
┌──────────────┐
│   Grafana    │ → Visualizes metrics with dashboards
└──────────────┘
```

**Key Points**:
- Each microservice exposes Prometheus metrics
- Prometheus scrapes (collects) these metrics automatically
- Grafana queries Prometheus to create visualizations
- All configured with Infrastructure as Code (YAML files)

---

## 📊 Dashboard Panels Explained

### Panel 1: HTTP Request Rate
- **What**: Requests per second for each service
- **Why**: Monitor traffic and load distribution

### Panel 2: Services UP
- **What**: Count of healthy services
- **Why**: Quick health check - should show 4-6 services

### Panel 3: Total Requests (5min)
- **What**: Sum of all requests in last 5 minutes
- **Why**: Shows overall system activity

### Panel 4: Average Response Time
- **What**: How long requests take to complete
- **Why**: Performance monitoring - lower is better

### Panel 5: JVM Memory Usage
- **What**: Memory used by each Java service
- **Why**: Detect memory leaks or resource issues

### Panel 6: JVM Threads
- **What**: Active threads in each service
- **Why**: Monitor concurrency and thread pool usage

### Panel 7: CPU Usage
- **What**: System and process CPU percentage
- **Why**: Identify performance bottlenecks

### Panel 8: Request Details by Endpoint
- **What**: Breakdown by HTTP method, URI, and status code
- **Why**: See exactly which endpoints are being called

---

## 🎯 Teacher Questions & Answers

### Q: Why use Prometheus and Grafana?
**A**: Industry-standard monitoring stack. Prometheus is excellent for time-series metrics, Grafana provides beautiful, customizable dashboards. Used by companies like SoundCloud, DigitalOcean, and Uber.

### Q: How often are metrics collected?
**A**: Prometheus scrapes every 10-15 seconds. Grafana refreshes every 5 seconds by default.

### Q: Can you add alerts?
**A**: Yes! Prometheus supports alerting rules. For example, alert if a service is down or response time exceeds a threshold.

### Q: What metrics are available?
**A**: Spring Boot Actuator provides 100+ metrics:
- HTTP request metrics (count, duration, status codes)
- JVM metrics (memory, threads, GC)
- System metrics (CPU, disk, network)
- Custom business metrics (can be added)

### Q: Is this production-ready?
**A**: Yes! This setup follows best practices:
- Dockerized for easy deployment
- Auto-discovery of services
- Persistent storage for Grafana (configured in docker-compose)
- Prometheus for high-performance metric storage

---

## 🚀 Quick Commands

### Generate Test Traffic
```powershell
.\test-grafana-metrics.ps1
```

### Check All Services Status
```powershell
docker ps --format "table {{.Names}}\t{{.Status}}"
```

### Restart Monitoring Stack
```powershell
docker restart prometheus grafana
```

### View Prometheus Logs
```powershell
docker logs prometheus
```

### View Grafana Logs
```powershell
docker logs grafana
```

---

## 📁 Configuration Files

### Prometheus Config
- **Location**: `infrastructure/prometheus/prometheus.yml`
- **Purpose**: Defines which services to monitor and scrape intervals

### Grafana Datasource
- **Location**: `infrastructure/grafana/provisioning/datasources/prometheus.yml`
- **Purpose**: Auto-configures Prometheus as data source

### Grafana Dashboard
- **Location**: `infrastructure/grafana/provisioning/dashboards/spring-boot-microservices.json`
- **Purpose**: Dashboard definition (panels, queries, layout)

---

## ✅ Pre-Demo Checklist

- [ ] All services are running (`docker ps`)
- [ ] Prometheus targets are UP (http://localhost:9090/targets)
- [ ] Grafana is accessible (http://localhost:3000)
- [ ] Dashboard is visible in Grafana
- [ ] Test script is ready (`test-grafana-metrics.ps1`)
- [ ] Browser tabs are prepared:
  - Tab 1: Grafana dashboard
  - Tab 2: Prometheus targets
  - Tab 3: React frontend (http://localhost:3030)

---

## 🎬 One-Minute Quick Demo

1. Show Prometheus targets page → All services UP ✅
2. Show Grafana dashboard → Real-time metrics 📊
3. Run test script → Watch graphs update live 📈
4. Explain: "This is production-grade monitoring for our CQRS microservices platform"

---

**Good luck with your presentation! 🚀**
