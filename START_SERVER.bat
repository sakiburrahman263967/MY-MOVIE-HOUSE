@echo off
chcp 65001 >nul
title MY-MOVIE-HOUSE LAUNCHER
cd /d "%~dp0"

echo ========================================
echo   MY MOVIE HOUSE - SERVER LAUNCHER
echo ========================================
echo.

:: --- Kill any existing processes on the ports (backend 3001, frontend 5173, bdix 43003) ---
echo [CLEANUP] Killing processes on ports 3001, 5173, 43003...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":3001 "') do taskkill /f /pid %%a >nul 2>&1
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":5173 "') do taskkill /f /pid %%a >nul 2>&1
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":43003 "') do taskkill /f /pid %%a >nul 2>&1
:: also clean legacy frontend port 5174
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":5174 "') do taskkill /f /pid %%a >nul 2>&1

:: --- BDIX Stremio Addons (if present) ---
if exist "%~dp0bdix-stremio-addons\index.js" (
    echo [STARTING] BDIX Stremio Addons on http://127.0.0.1:43003
    start "BDIX Stremio Addons" /min cmd /k "cd /d %~dp0bdix-stremio-addons && node index.js"
) else (
    echo [SKIP] bdix-stremio-addons not found.
)

:: --- Backend ---
echo [STARTING] Backend on http://localhost:3001
start "Backend" cmd /k "cd /d %~dp0backend && node server.js"

:: --- Frontend ---
echo [STARTING] Frontend on http://localhost:5173
start "Frontend" cmd /k "cd /d %~dp0My-Movie-House-frontend && npm run dev"

echo.
echo ========================================
echo   Servers starting in new windows...
echo   BDIX Addons : http://127.0.0.1:43003
echo   Backend     : http://localhost:3001
echo   Frontend    : http://localhost:5173
echo   (Backend/Frontend windows stay OPEN on crash; read errors there.)
echo ========================================
echo.
pause
