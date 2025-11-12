# 🎮 Como Gerar um Executável do Air Hockey Game

## Método 1: Gerar JAR (Mais Simples)

### Passos:

1. **Execute o arquivo**: `gerar-executavel.bat`
2. Aguarde a compilação (pode demorar alguns minutos)
3. O arquivo JAR será criado em: `distribuicao\AirHockeyGame.jar`

### Como Jogar o JAR:

- **Opção A**: Duplo clique em `distribuicao\JOGAR-JAR.bat`
- **Opção B**: Execute no terminal: `java -jar AirHockeyGame.jar`

### Para Distribuir:

Envie para seus amigos:
- ✅ `AirHockeyGame.jar`
- ✅ `JOGAR-JAR.bat`
- ⚠️ Eles precisam ter Java instalado

---

## Método 2: Gerar .EXE (Mais Profissional)

### Requisitos:

1. **Launch4j**: https://launch4j.sourceforge.net/
2. Ter gerado o JAR primeiro (Método 1)

### Passos com Launch4j:

1. **Baixe e instale o Launch4j**
2. Abra o Launch4j
3. Configure:
   - **Output file**: `AirHockeyGame.exe`
   - **Jar**: `distribuicao/AirHockeyGame.jar`
   - **Icon** (opcional): Adicione um ícone .ico
   - **Min JRE version**: `1.8.0` ou superior
4. Clique em **Build wrapper**
5. Pronto! Agora você tem `AirHockeyGame.exe`

### Vantagens do .EXE:

- ✅ Parece mais profissional
- ✅ Duplo clique para jogar
- ✅ Pode adicionar ícone personalizado
- ✅ Verifica se Java está instalado

---

## Método 3: Gerar .EXE com JRE Embutido (Melhor)

### Usando jpackage (Java 14+):

```bash
jpackage --input distribuicao \
         --name "AirHockeyGame" \
         --main-jar AirHockeyGame.jar \
         --main-class com.airhockey.game.DesktopLauncher \
         --type exe \
         --win-console \
         --win-shortcut
```

### Vantagens:

- ✅ Não precisa Java instalado
- ✅ Inclui JRE no executável
- ✅ Cria atalho no menu iniciar
- ⚠️ Arquivo maior (~50-100 MB)

---

## 📦 O que Distribuir:

### Opção 1 - JAR (Simples):
```
📁 AirHockeyGame/
  ├── AirHockeyGame.jar
  ├── JOGAR-JAR.bat
  └── README.txt (instruções)
```

### Opção 2 - EXE (Profissional):
```
📁 AirHockeyGame/
  ├── AirHockeyGame.exe
  └── README.txt (opcional)
```

### Opção 3 - EXE com JRE (Completo):
```
📁 AirHockeyGame/
  ├── AirHockeyGame.exe
  └── (JRE embutido automaticamente)
```

---

## 🚀 Início Rápido:

1. **Execute**: `gerar-executavel.bat`
2. **Teste**: `distribuicao\JOGAR-JAR.bat`
3. **Distribua**: Envie a pasta `distribuicao\` completa

---

## ⚠️ Troubleshooting:

### "Java não encontrado"
- Instale Java: https://www.java.com/

### "Arquivo JAR não encontrado"
- Execute `gerar-executavel.bat` primeiro

### "Erro ao compilar"
- Execute `gradlew.bat clean` e tente novamente

---

## 📝 Notas:

- O JAR gerado contém TUDO (código + assets)
- Tamanho aproximado: ~15-20 MB
- Funciona em qualquer SO com Java (Windows, Mac, Linux)
