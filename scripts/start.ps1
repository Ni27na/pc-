# ============================================
# Life Bookkeeper - One-Click Start Script
# ============================================

param(
    [string]$MysqlUser = "root",
    [string]$MysqlPassword = "1234",
    [string]$MysqlHost = "localhost",
    [string]$MysqlPort = "3306",
    [switch]$SkipBackup,
    [switch]$SkipFrontend,
    [switch]$Help
)

if ($Help) {
    Write-Host "Usage: .\scripts\start.ps1 [params]"
    Write-Host "  -MysqlUser <string>      MySQL user (default: root)"
    Write-Host "  -MysqlPassword <string>  MySQL password (default: 1234)"
    Write-Host "  -MysqlHost <string>      MySQL host (default: localhost)"
    Write-Host "  -MysqlPort <string>      MySQL port (default: 3306)"
    Write-Host "  -SkipBackup              Skip data backup"
    Write-Host "  -SkipFrontend            Skip frontend build"
    exit 0
}

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  Life Bookkeeper - One-Click Start" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# ============================================
# 1. Check dependencies
# ============================================
Write-Host "[1/5] Checking dependencies..." -ForegroundColor Yellow

$missing = @()

$mysqlExe = Get-Command mysql -ErrorAction SilentlyContinue
if (-not $mysqlExe) {
    Write-Host "  [!] MySQL not found, please add to PATH" -ForegroundColor Red
    $missing += "MySQL"
} else {
    Write-Host "  [OK] MySQL: $($mysqlExe.Source)" -ForegroundColor Green
}

$mvnExe = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvnExe) {
    Write-Host "  [!] Maven not found, please add to PATH" -ForegroundColor Red
    $missing += "Maven"
} else {
    Write-Host "  [OK] Maven: $($mvnExe.Source)" -ForegroundColor Green
}

$nodeExe = Get-Command node -ErrorAction SilentlyContinue
if (-not $nodeExe) {
    Write-Host "  [!] Node.js not found, please add to PATH" -ForegroundColor Red
    $missing += "Node.js"
} else {
    Write-Host "  [OK] Node.js: $($nodeExe.Source)" -ForegroundColor Green
}

$javaExe = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaExe) {
    Write-Host "  [!] Java not found, please add to PATH" -ForegroundColor Red
    $missing += "Java"
} else {
    Write-Host "  [OK] Java: $($javaExe.Source)" -ForegroundColor Green
}

if ($missing.Count -gt 0) {
    Write-Host ""
    Write-Host "Missing: $($missing -join ', ')" -ForegroundColor Red
    Write-Host "Please install missing dependencies and try again" -ForegroundColor Red
    exit 1
}

Write-Host ""

# ============================================
# 2. Backup existing data
# ============================================
if (-not $SkipBackup) {
    Write-Host "[2/5] Backing up database..." -ForegroundColor Yellow
    
    $backupDir = Join-Path $ProjectRoot "backup"
    if (-not (Test-Path $backupDir)) {
        New-Item -ItemType Directory -Path $backupDir | Out-Null
    }
    
    $timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
    $backupFile = Join-Path $backupDir "bookkeeper_backup_$timestamp.txt"
    
    $mysqldumpExe = Get-Command mysqldump -ErrorAction SilentlyContinue
    
    if ($mysqldumpExe) {
        Write-Host "  Using mysqldump..." -ForegroundColor Gray
        $env:MYSQL_PWD = $MysqlPassword
        try {
            $dumpResult = & mysqldump --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser --single-transaction --routines --triggers bookkeeper 2>&1
            $dumpResult | Out-File -FilePath $backupFile -Encoding UTF8
            if ((Get-Item $backupFile).Length -gt 0) {
                Write-Host "  [OK] Backup saved: $backupFile" -ForegroundColor Green
            } else {
                Write-Host "  [!] Backup is empty (normal for first run)" -ForegroundColor DarkGray
            }
        } catch {
            Write-Host "  [!] mysqldump failed (normal for first run)" -ForegroundColor DarkGray
        }
        Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
    } else {
        Write-Host "  mysqldump not found, using mysql export..." -ForegroundColor Gray
        try {
            $env:MYSQL_PWD = $MysqlPassword
            
            $lines = @()
            $lines += "=== Life Bookkeeper Data Backup ==="
            $lines += "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
            $lines += ""
            $lines += "=== user table ==="
            $userOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT * FROM bookkeeper.user WHERE deleted=0;" 2>&1
            if ($userOut) { $lines += $userOut } else { $lines += "(empty)" }
            $lines += ""
            $lines += "=== category table ==="
            $catOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT * FROM bookkeeper.category WHERE deleted=0;" 2>&1
            if ($catOut) { $lines += $catOut } else { $lines += "(empty)" }
            $lines += ""
            $lines += "=== record table ==="
            $recOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT * FROM bookkeeper.record WHERE deleted=0;" 2>&1
            if ($recOut) { $lines += $recOut } else { $lines += "(empty)" }
            $lines += ""
            $lines += "=== budget table ==="
            $budOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT * FROM bookkeeper.budget WHERE deleted=0;" 2>&1
            if ($budOut) { $lines += $budOut } else { $lines += "(empty)" }
            
            $lines | Out-File -FilePath $backupFile -Encoding UTF8
            Write-Host "  [OK] Data exported: $backupFile" -ForegroundColor Green
            
            Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
        } catch {
            Write-Host "  [!] Data export failed (normal for first run)" -ForegroundColor DarkGray
            Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
        }
    }
} else {
    Write-Host "[2/5] Skipping backup" -ForegroundColor DarkGray
}

Write-Host ""

# ============================================
# 3. Initialize database
# ============================================
Write-Host "[3/5] Initializing database..." -ForegroundColor Yellow

$initSql = Join-Path $ProjectRoot "scripts\init-safe.sql"

if (-not (Test-Path $initSql)) {
    Write-Host "  [!] Init script not found: $initSql" -ForegroundColor Red
    exit 1
}

$env:MYSQL_PWD = $MysqlPassword
try {
    $initResult = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -e "source $initSql" 2>&1
    Write-Host "  [OK] Database initialized" -ForegroundColor Green
} catch {
    Write-Host "  [!] Database init failed: $_" -ForegroundColor Red
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
    exit 1
}
Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue

Write-Host ""

# ============================================
# 4. Start backend
# ============================================
Write-Host "[4/5] Starting backend..." -ForegroundColor Yellow

if ($MysqlPassword -ne "1234") {
    $ymlPath = Join-Path $ProjectRoot "backend\src\main\resources\application.yml"
    $ymlContent = Get-Content $ymlPath -Raw
    $ymlContent = $ymlContent -replace "password: .+", "password: $MysqlPassword"
    Set-Content $ymlPath $ymlContent -NoNewline
    Write-Host "  Updated database password in application.yml" -ForegroundColor Gray
}

$backendDir = Join-Path $ProjectRoot "backend"

Write-Host "  Starting Spring Boot on port 8081..." -ForegroundColor Gray
Write-Host "  First run may take time to download dependencies" -ForegroundColor Gray

$backendScript = @"
cd /d "$backendDir"
echo ============================================
echo   Backend is running on port 8081
echo   Close this window to stop
echo ============================================
mvn spring-boot:run
pause
"@

$backendBat = Join-Path $env:TEMP "start_backend.bat"
Set-Content $backendBat $backendScript -Encoding ASCII

Start-Process cmd -ArgumentList "/c `"$backendBat`"" -WindowStyle Normal

Write-Host "  Waiting for backend to start..." -ForegroundColor Gray
$maxWait = 120
$waited = 0
$backendReady = $false

while ($waited -lt $maxWait) {
    Start-Sleep -Seconds 2
    $waited += 2
    try {
        $null = Invoke-WebRequest -Uri "http://localhost:8081/api/category/list?type=1" -TimeoutSec 3 -ErrorAction Stop
        $backendReady = $true
        break
    } catch {
        # continue waiting
    }
    Write-Host "." -NoNewline -ForegroundColor Gray
}

Write-Host ""

if ($backendReady) {
    Write-Host "  [OK] Backend started (http://localhost:8081)" -ForegroundColor Green
} else {
    Write-Host "  [!] Backend startup timeout (may still be starting)" -ForegroundColor Yellow
}

Write-Host ""

# ============================================
# 5. Build frontend
# ============================================
if (-not $SkipFrontend) {
    Write-Host "[5/5] Building frontend (WeChat Mini Program)..." -ForegroundColor Yellow
    
    $frontendDir = Join-Path $ProjectRoot "frontend"
    
    if (-not (Test-Path (Join-Path $frontendDir "node_modules"))) {
        Write-Host "  Installing frontend dependencies..." -ForegroundColor Gray
        Push-Location $frontendDir
        npm install 2>&1 | Out-Null
        Pop-Location
        Write-Host "  [OK] Dependencies installed" -ForegroundColor Green
    }
    
    Write-Host "  Building WeChat Mini Program..." -ForegroundColor Gray
    Push-Location $frontendDir
    npm run build:mp-weixin 2>&1 | Out-Null
    Pop-Location
    
    $buildDir = Join-Path $frontendDir "dist\build\mp-weixin"
    if (Test-Path $buildDir) {
        Write-Host "  [OK] Frontend built: $buildDir" -ForegroundColor Green
    } else {
        Write-Host "  [!] Frontend build may have failed" -ForegroundColor Red
    }
} else {
    Write-Host "[5/5] Skipping frontend build" -ForegroundColor DarkGray
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  Start Complete!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Backend:  http://localhost:8081" -ForegroundColor White
Write-Host "  Frontend: frontend\dist\build\mp-weixin\" -ForegroundColor White
Write-Host ""
Write-Host "  Next: Open project in WeChat DevTools" -ForegroundColor Yellow
Write-Host "  Path:  $ProjectRoot" -ForegroundColor Yellow
Write-Host ""
Write-Host "  Remember: Check 'Do not verify domain' in DevTools" -ForegroundColor Yellow
Write-Host "  Details > Local Settings > Skip domain check" -ForegroundColor Yellow
Write-Host ""