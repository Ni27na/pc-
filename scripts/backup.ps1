# ============================================
# Life Bookkeeper - Database Backup Script
# ============================================

param(
    [string]$MysqlUser = "root",
    [string]$MysqlPassword = "1234",
    [string]$MysqlHost = "localhost",
    [string]$MysqlPort = "3306"
)

$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  Life Bookkeeper - Data Backup" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Create backup directory
$backupDir = Join-Path $ProjectRoot "backup"
if (-not (Test-Path $backupDir)) {
    New-Item -ItemType Directory -Path $backupDir | Out-Null
}

$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"

# ============================================
# Method 1: mysqldump full backup (SQL format)
# ============================================
$mysqldumpExe = Get-Command mysqldump -ErrorAction SilentlyContinue

if ($mysqldumpExe) {
    $sqlBackupFile = Join-Path $backupDir "bookkeeper_full_$timestamp.sql"
    Write-Host "Using mysqldump for full backup..." -ForegroundColor Yellow
    
    $env:MYSQL_PWD = $MysqlPassword
    try {
        $dumpResult = & mysqldump --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser --single-transaction --routines --triggers bookkeeper 2>&1
        $dumpResult | Out-File -FilePath $sqlBackupFile -Encoding UTF8
        if ((Get-Item $sqlBackupFile).Length -gt 0) {
            Write-Host "[OK] SQL backup: $sqlBackupFile" -ForegroundColor Green
        } else {
            Write-Host "[!] SQL backup is empty" -ForegroundColor Yellow
        }
    } catch {
        Write-Host "[!] mysqldump failed: $_" -ForegroundColor Red
    }
    Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
} else {
    Write-Host "[!] mysqldump not found, skipping SQL backup" -ForegroundColor Yellow
}

# ============================================
# Method 2: Export data to TXT file
# ============================================
$txtBackupFile = Join-Path $backupDir "bookkeeper_data_$timestamp.txt"
Write-Host "Exporting data to TXT file..." -ForegroundColor Yellow

$mysqlExe = Get-Command mysql -ErrorAction SilentlyContinue
if (-not $mysqlExe) {
    Write-Host "[!] mysql command not found" -ForegroundColor Red
    exit 1
}

$env:MYSQL_PWD = $MysqlPassword
try {
    $lines = @()
    $lines += "=========================================="
    $lines += "  Life Bookkeeper - Data Backup File"
    $lines += "=========================================="
    $lines += ""
    $lines += "Backup time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
    $lines += "Database:    bookkeeper"
    $lines += "Server:      ${MysqlHost}:${MysqlPort}"
    $lines += ""
    $lines += "=========================================="
    $lines += ""
    
    # --- user table ---
    $lines += "--- user table ---"
    $lines += ""
    $userOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT id, username, nickname, avatar, create_time, update_time FROM bookkeeper.user WHERE deleted=0;" 2>&1
    if ($userOut) { $lines += $userOut } else { $lines += "(empty)" }
    $lines += ""
    $lines += "=========================================="
    $lines += ""
    
    # --- category table ---
    $lines += "--- category table ---"
    $lines += ""
    $catOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT id, name, icon, type, user_id, sort_order FROM bookkeeper.category WHERE deleted=0 ORDER BY type, sort_order;" 2>&1
    if ($catOut) { $lines += $catOut } else { $lines += "(empty)" }
    $lines += ""
    $lines += "=========================================="
    $lines += ""
    
    # --- record table ---
    $lines += "--- record table ---"
    $lines += ""
    $recOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT id, user_id, category_id, type, amount, record_date, remark, create_time FROM bookkeeper.record WHERE deleted=0 ORDER BY record_date DESC, id DESC;" 2>&1
    if ($recOut) { $lines += $recOut } else { $lines += "(empty)" }
    $lines += ""
    $lines += "=========================================="
    $lines += ""
    
    # --- budget table ---
    $lines += "--- budget table ---"
    $lines += ""
    $budOut = & mysql --host=$MysqlHost --port=$MysqlPort --user=$MysqlUser -N -e "SELECT id, user_id, month, amount, create_time FROM bookkeeper.budget WHERE deleted=0 ORDER BY month DESC;" 2>&1
    if ($budOut) { $lines += $budOut } else { $lines += "(empty)" }
    $lines += ""
    $lines += "=========================================="
    $lines += "Backup complete"
    
    $lines | Out-File -FilePath $txtBackupFile -Encoding UTF8
    Write-Host "[OK] TXT backup: $txtBackupFile" -ForegroundColor Green
    
} catch {
    Write-Host "[!] Data export failed: $_" -ForegroundColor Red
}
Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue

# ============================================
# Cleanup old backups (keep latest 10)
# ============================================
$backups = Get-ChildItem (Join-Path $backupDir "bookkeeper_*") -ErrorAction SilentlyContinue | Sort-Object Name -Descending
if ($backups -and $backups.Count -gt 20) {
    $toDelete = $backups | Select-Object -Skip 20
    foreach ($f in $toDelete) {
        Remove-Item $f.FullName -Force
    }
    Write-Host "Cleaned up $($toDelete.Count) old backup files" -ForegroundColor DarkGray
}

Write-Host ""
Write-Host "Backup complete! Files saved to: $backupDir" -ForegroundColor Green
Write-Host ""