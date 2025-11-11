@echo off
echo ========================================
echo    Enviando Projeto para o GitHub
echo ========================================
echo.

cd /d "C:\Users\Neves\Downloads\hockey-game-libgdx-fixed2"

echo [1/6] Inicializando repositorio Git...
"C:\Program Files\Git\cmd\git.exe" init
if errorlevel 1 goto :error

echo [2/6] Adicionando arquivos...
"C:\Program Files\Git\cmd\git.exe" add .
if errorlevel 1 goto :error

echo [3/6] Criando commit...
"C:\Program Files\Git\cmd\git.exe" commit -m "Initial commit: Air Hockey Game - Trabalho Faculdade"
if errorlevel 1 goto :error

echo.
echo ========================================
echo ATENCAO: Agora voce precisa:
echo 1. Criar repositorio no GitHub
echo 2. Copiar a URL do repositorio
echo 3. Executar estes comandos:
echo.
echo git remote add origin SUA_URL_AQUI
echo git branch -M main
echo git push -u origin main
echo ========================================
pause
goto :end

:error
echo.
echo [ERRO] Algo deu errado!
echo Tente usar o Git Bash manualmente.
pause

:end
