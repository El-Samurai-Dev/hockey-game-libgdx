# 🚀 Como Enviar o Projeto para o GitHub

## Passos a Seguir:

### 1️⃣ Criar Repositório no GitHub (faça isso PRIMEIRO)

1. Acesse: https://github.com
2. Faça login na sua conta
3. Clique no **"+"** no canto superior direito
4. Selecione **"New repository"**
5. Preencha:
   - **Repository name**: `hockey-game-libgdx` (ou outro nome que preferir)
   - **Description**: `Jogo de Air Hockey com LibGDX - Trabalho da Faculdade`
   - Marque **Public** (ou Private se quiser privado)
   - **NÃO** marque "Initialize this repository with a README"
6. Clique em **"Create repository"**
7. **COPIE a URL** que aparece (exemplo: `https://github.com/SEU_USUARIO/hockey-game-libgdx.git`)

---

### 2️⃣ Abrir Git Bash

1. Procure "Git Bash" no menu Iniciar do Windows
2. Abra o programa

---

### 3️⃣ Comandos para Executar no Git Bash

Copie e cole estes comandos um por um no Git Bash:

```bash
# Navegar para a pasta do projeto
cd /c/Users/Neves/Downloads/hockey-game-libgdx-fixed2

# Configurar seu nome e email (só precisa fazer UMA VEZ)
git config --global user.name "Seu Nome Completo"
git config --global user.email "seu.email@exemplo.com"

# Inicializar o repositório Git
git init

# Adicionar todos os arquivos do projeto
git add .

# Criar o primeiro commit
git commit -m "Initial commit: Air Hockey Game - Trabalho Faculdade"

# Conectar ao repositório do GitHub (SUBSTITUA pela URL que você copiou)
git remote add origin https://github.com/SEU_USUARIO/NOME_DO_REPOSITORIO.git

# Renomear branch para main
git branch -M main

# Enviar para o GitHub
git push -u origin main
```

---

### 4️⃣ Autenticação

Quando executar `git push`, o GitHub vai pedir:
- **Username**: seu nome de usuário do GitHub
- **Password**: use um **Personal Access Token** (não sua senha comum)

#### Como criar Personal Access Token:
1. GitHub → Seu perfil (canto superior direito)
2. Settings → Developer settings (no final do menu)
3. Personal access tokens → Tokens (classic)
4. Generate new token (classic)
5. Dê um nome: "Hockey Game Upload"
6. Marque: **repo** (full control of private repositories)
7. Clique em "Generate token"
8. **COPIE O TOKEN** (você não verá ele novamente!)
9. Use este token como senha quando o Git Bash pedir

---

### ✅ Pronto!

Depois disso, seu projeto estará completo no GitHub com:
- ✅ Todo o código-fonte (14 classes Java)
- ✅ Documentação completa (7 arquivos .md)
- ✅ Assets (sons, sprites)
- ✅ Scripts de build (Gradle)
- ✅ README profissional

---

## 📝 Exemplo Completo

Se seu usuário do GitHub for `joaosilva` e o repositório `hockey-game`:

```bash
cd /c/Users/Neves/Downloads/hockey-game-libgdx-fixed2
git config --global user.name "João Silva"
git config --global user.email "joao.silva@email.com"
git init
git add .
git commit -m "Initial commit: Air Hockey Game - Trabalho Faculdade"
git remote add origin https://github.com/joaosilva/hockey-game.git
git branch -M main
git push -u origin main
```

---

## 🆘 Problemas Comuns

### Erro: "remote origin already exists"
```bash
git remote remove origin
git remote add origin SUA_URL_AQUI.git
```

### Erro: "Authentication failed"
- Use Personal Access Token, não sua senha
- Veja instruções acima para criar o token

### Erro: "Permission denied"
- Verifique se a URL do repositório está correta
- Certifique-se de que você criou o repositório no GitHub

---

## 📚 Arquivos que Serão Enviados

- **Código**: AI.java, GameScreen.java, Puck.java, Paddle.java, etc.
- **Documentação**: DOCUMENTACAO.md, README.md, GUIA_APRESENTACAO.md, etc.
- **Melhorias**: MELHORIAS_FINAIS.md, CHANGELOG_POWER_UPS_E_IA.md, etc.
- **Assets**: Sons, imagens, sprites
- **Build**: build.gradle, settings.gradle, gradlew, etc.

**Total**: ~3,500+ linhas de código + documentação completa!
