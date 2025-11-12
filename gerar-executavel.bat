@echo off
title Gerando Executavel do Air Hockey Game
cls
echo =========================================
echo   GERADOR DE EXECUTAVEL - AIR HOCKEY
echo =========================================
echo.
echo Este script vai:
echo 1. Compilar o jogo
echo 2. Gerar o arquivo JAR
echo 3. Criar um executavel .exe
echo.
echo Aguarde...
echo.

cd /d "%~dp0"

echo [1/4] Limpando builds anteriores...
call gradlew.bat clean

echo.
echo [2/4] Compilando modulo core...
call gradlew.bat core:jar -x test

echo.
echo [3/4] Gerando JAR executavel...
call gradlew.bat desktop:dist -x test

if not exist "desktop\build\libs\AirHockeyGame.jar" (
    echo.
    echo [ERRO] Falha ao gerar o JAR!
    echo Verifique se o build.gradle esta correto.
    pause
    exit /b 1
)

echo.
echo [4/4] Copiando JAR para pasta de distribuicao...
if not exist "distribuicao" mkdir distribuicao
copy "desktop\build\libs\AirHockeyGame.jar" "distribuicao\AirHockeyGame.jar"

echo.
echo =========================================
echo   JAR GERADO COM SUCESSO!
echo =========================================
echo.
echo Arquivo: distribuicao\AirHockeyGame.jar
echo.
echo Para jogar, execute:
echo   java -jar AirHockeyGame.jar
echo.
echo Para criar um .exe, baixe o Launch4j:
echo   https://launch4j.sourceforge.net/
echo.
pause
