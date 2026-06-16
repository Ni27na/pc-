@echo off
chcp 65001 >nul 2>&1
title 生活记账本 - 数据备份

echo.
echo ============================================
echo   生活记账本 - 数据备份
echo ============================================
echo.

powershell -ExecutionPolicy Bypass -File "%~dp0scripts\backup.ps1" %*

echo.
pause