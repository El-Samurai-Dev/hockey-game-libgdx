@echo off
echo ===============================================
echo    Air Hockey - Desktop (Java 21)
echo ===============================================
echo.

REM Configurar Java 21
set JAVA_HOME=C:\Program Files\Java\jdk-21
set GRADLE_USER_HOME=%TEMP%\gradle_temp

echo Configurando Java 21...
echo JAVA_HOME: %JAVA_HOME%
echo.

REM Verificar se o Java 21 existe
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERRO: Java 21 nao encontrado em %JAVA_HOME%
    echo Verifique se o Java 21 esta instalado corretamente.
    pause
    exit /b 1
)

echo Verificando versao do Java...
"%JAVA_HOME%\bin\java" -version
echo.

echo Iniciando o jogo Air Hockey...
echo Pressione Ctrl+C para parar o jogo quando terminar.
echo.

REM Executar o jogo
gradlew.bat :desktop:run

echo.
echo ===============================================
echo Jogo finalizado!
echo ===============================================
pause