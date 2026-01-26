# E-Commerce Dashboard Launcher
Write-Host "🛍️  E-Commerce CQRS Platform Dashboard" -ForegroundColor Cyan
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host ""

# Check if API Gateway is running
Write-Host "🔍 Checking API Gateway..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/products" -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
    Write-Host "✅ API Gateway is running!" -ForegroundColor Green
} catch {
    Write-Host "⚠️  WARNING: API Gateway might not be running!" -ForegroundColor Red
    Write-Host "   Make sure Docker containers are up: docker-compose up -d" -ForegroundColor Yellow
    Write-Host ""
}

Write-Host ""
Write-Host "🚀 Starting Dashboard Server..." -ForegroundColor Yellow
Write-Host "📍 URL: http://localhost:3000" -ForegroundColor Cyan
Write-Host ""
Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Gray
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host ""

# Try Python server
if (Get-Command python -ErrorAction SilentlyContinue) {
    python -m http.server 3000
} elseif (Get-Command py -ErrorAction SilentlyContinue) {
    py -m http.server 3000
} else {
    Write-Host "❌ Python not found. Opening index.html directly..." -ForegroundColor Yellow
    Start-Process "index.html"
}
