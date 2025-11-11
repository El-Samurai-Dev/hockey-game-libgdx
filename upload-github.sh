#!/bin/bash
# Script para enviar o projeto para o GitHub

echo "========================================="
echo "   Enviando Hockey Game para GitHub"
echo "========================================="
echo ""

# Navegar para a pasta do projeto
cd /c/Users/Neves/Downloads/hockey-game-libgdx-fixed2

# Configurar Git (só precisa uma vez)
echo "[1/7] Configurando Git..."
git config --global user.name "El-Samurai-Dev"
git config --global user.email "seu.email@exemplo.com"

# Inicializar repositório
echo "[2/7] Inicializando repositório Git..."
git init

# Adicionar todos os arquivos
echo "[3/7] Adicionando arquivos..."
git add .

# Criar primeiro commit
echo "[4/7] Criando commit..."
git commit -m "Initial commit: Air Hockey Game - Trabalho Faculdade"

# Adicionar repositório remoto
echo "[5/7] Conectando ao GitHub..."
git remote add origin https://github.com/El-Samurai-Dev/hockey-game-libgdx.git

# Renomear branch para main
echo "[6/7] Configurando branch main..."
git branch -M main

# Enviar para o GitHub
echo "[7/7] Enviando para o GitHub..."
echo "ATENÇÃO: Vai pedir seu usuário e senha (use Personal Access Token como senha)"
git push -u origin main

echo ""
echo "========================================="
echo "   ✅ CONCLUÍDO!"
echo "========================================="
echo "Acesse: https://github.com/El-Samurai-Dev/hockey-game-libgdx"
