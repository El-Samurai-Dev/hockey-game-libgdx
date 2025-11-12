@echo off
title Air Hockey Game - Executavel JAR
cls
echo =========================================
echo      AIR HOCKEY GAME - LIBGDX
echo      Versao Executavel (JAR)
echo =========================================
echo.
echo Iniciando o jogo...
echo.

cd /d "%~dp0"

if not exist "AirHockeyGame.jar" (
    echo [ERRO] Arquivo AirHockeyGame.jar nao encontrado!
    echo.
    echo Execute primeiro: gerar-executavel.bat
    pause
    exit /b 1
)

java -jar AirHockeyGame.jar

if errorlevel 1 (
    echo.
    echo =========================================
    echo   ERRO ao iniciar o jogo!
    echo =========================================
    echo.
    echo Certifique-se de que o Java esta instalado:
    echo   https://www.java.com/
    echo.
    pause
)
