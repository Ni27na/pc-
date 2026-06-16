@echo off
chcp 65001 >nul 2>&1
title 生活记账本 - 一键启动

echo.
echo ============================================
echo   生活记账本 - 一键启动
echo ============================================
echo.
echo 正在启动，请稍候...
echo.

:: 以执行策略绕过方式运行 PowerShell 脚本
powershell -ExecutionPolicy Bypass -File "%~dp0scripts\start.ps1" %*

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo 启动失败，请检查上方错误信息
    echo.
    pause
)