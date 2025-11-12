@echo off
title Air Hockey Game - El Samurai Dev
cls
echo ========================================
echo      AIR HOCKEY GAME - LIBGDX
echo ========================================
echo.
echo Iniciando o jogo...
echo.

cd /d "%~dp0"
gradlew.bat desktop:run

if errorlevel 1 (
    echo.
    echo ========================================
    echo   ERRO ao iniciar o jogo!
    echo ========================================
    pause
)
