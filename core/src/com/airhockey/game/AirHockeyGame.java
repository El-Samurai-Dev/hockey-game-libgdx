package com.airhockey.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.ArrayList;
import java.util.Iterator;

public class AirHockeyGame extends ApplicationAdapter {
    
    // Constantes do jogo
    public static final float WORLD_WIDTH = 800f;
    public static final float WORLD_HEIGHT = 600f;
    
    // Estados do jogo
    public enum GameState {
        MENU_PRINCIPAL,
        MENU_MODOS_JOGO,
        MENU_CONFIGURACOES,
        MENU_NOMES,
        MENU_CORES,
        MENU_RANKING,
        SINGLE_PLAYER,
        MULTIPLAYER,
        CONFIGURACOES,
        PAUSADO,
        GAME_OVER
    }
    
    // Componentes de renderização
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;
    private BitmapFont font;
    private BitmapFont bigFont;
    private GlyphLayout glyphLayout;
    
    // Estados do jogo
    private GameState currentState;
    private boolean gameStarted;
    
    // Componentes do jogo
    private Paddle player1;
    private Paddle player2;
    private Puck puck;
    private Score score;
    private AI artificialIntelligence;
    
    // Novos sistemas
    private SoundManager soundManager;
    private ParticleSystem particleSystem;
    private ScreenShake screenShake;
    private AchievementSystem achievementSystem;
    private AchievementNotificationRenderer achievementRenderer;
    private GameMode gameMode;
    private Statistics statistics;
    private ArrayList<PowerUp> activePowerUps;
    
    // Configurações
    private DifficultyLevel difficulty;
    private boolean singlePlayerMode;
    private boolean soundEnabled = true;
    private String player1Name = "Jogador 1";
    private String player2Name = "Jogador 2";
    private String aiName = ""; // Nome aleatório da IA
    private float puckSpeed = 1.0f; // Multiplicador de velocidade (0.5x a 2.0x)
    
    // Configurações de Cores
    private int selectedFieldColor = 0; // 0=Verde, 1=Azul, 2=Roxo, 3=Laranja, 4=Cinza, 5=Branco, 6=Preto
    private int selectedPaddle1Color = 0; // 0=Vermelho, 1=Azul, 2=Verde, 3=Amarelo, 4=Rosa, 5=Roxo, 6=Laranja, 7=Ciano, 8=Branco, 9=Preto
    private int selectedPaddle2Color = 1; // 0=Vermelho, 1=Azul, 2=Verde, 3=Amarelo, 4=Rosa, 5=Roxo, 6=Laranja, 7=Ciano, 8=Branco, 9=Preto
    private int selectedPuckColor = 0; // 0=Amarelo, 1=Branco, 2=Vermelho, 3=Verde, 4=Ciano
    
    // Recordes - Formato: "10 a 3" ao invés de diferença
    private int biggestWinScore = 0; // Pontos do vencedor
    private int biggestLoseScore = 0; // Pontos do perdedor
    private String biggestWinPlayer = ""; // Quem fez a maior goleada
    
    // Estados dos menus de configuração
    private int selectedDifficulty = 1; // 0=Fácil, 1=Médio, 2=Difícil, 3=Expert, 4=Impossível, 5=Deus
    private int selectedSpeed = 1; // 0=Lento, 1=Normal, 2=Rápido
    private boolean editingPlayer1Name = false;
    private boolean editingPlayer2Name = false;
    private String tempName = "";
    
    // Sistema de tempo
    private float gameTime = 0f;
    private boolean timerActive = false;
    
    // Golden Goal mode
    private boolean goldenGoalActive = false;
    
    // Sistema de reset automático do disco
    private float stuckPuckTimer = 0f;
    private static final float STUCK_PUCK_THRESHOLD = 3.0f; // 3 segundos parado
    private Vector2 lastPuckPosition = new Vector2();
    
    // Efeitos visuais
    private float goalFlashTime = 0f;
    private float goalTextTime = 0f;
    private String goalScorer = "";
    
    // Input handling
    private Vector3 touchPos = new Vector3();
    private boolean[] keysPressed = new boolean[256];
    
    @Override
    public void create() {
        System.out.println("Iniciando criação do jogo...");
        
        // Inicializar componentes de renderização
        System.out.println("Criando SpriteBatch...");
        batch = new SpriteBatch();
        
        System.out.println("Criando ShapeRenderer...");
        shapeRenderer = new ShapeRenderer();
        
        System.out.println("Criando fontes...");
        font = new BitmapFont(); // Fonte padrão do LibGDX
        font.getData().setScale(2f); // Aumenta o tamanho da fonte
        font.setColor(Color.WHITE);
        
        bigFont = new BitmapFont(); // Fonte grande para "GOL"
        bigFont.getData().setScale(8f); // Muito maior para o efeito GOL
        bigFont.setColor(Color.RED);
        
        glyphLayout = new GlyphLayout();
        
        System.out.println("Criando câmera...");
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        
        System.out.println("Inicializando jogo...");
        // Inicializar jogo
        initializeGame();
        
        System.out.println("Jogo criado com sucesso!");
    }
    
    private void initializeGame() {
        System.out.println("Configurando estado inicial...");
        currentState = GameState.MENU_PRINCIPAL;
        gameStarted = false;
        difficulty = DifficultyLevel.MEDIO;
        singlePlayerMode = true;
        
        // Gerar nome aleatório para a IA
        String[] aiNames = {
            "Robocop", "Terminator", "HAL 9000", "Skynet", "Data",
            "R2-D2", "C-3PO", "Wall-E", "GLaDOS", "Cortana",
            "Jarvis", "Friday", "Vision", "Ultron", "Baymax",
            "Optimus", "Bumblebee", "Megatron", "Johnny 5", "Chappie"
        };
        aiName = aiNames[(int)(Math.random() * aiNames.length)];
        player2Name = aiName;
        
        System.out.println("Criando objetos do jogo...");
        // Inicializar componentes do jogo
        player1 = new Paddle(100, WORLD_HEIGHT/2, true);
        player2 = new Paddle(WORLD_WIDTH-100, WORLD_HEIGHT/2, false);
        puck = new Puck(WORLD_WIDTH/2, WORLD_HEIGHT/2);
        score = new Score();
        score.setPlayerNames(player1Name, player2Name);
        artificialIntelligence = new AI();
        
        // Inicializar novos sistemas
        soundManager = new SoundManager();
        particleSystem = new ParticleSystem();
        screenShake = new ScreenShake();
        achievementSystem = new AchievementSystem();
        achievementRenderer = new AchievementNotificationRenderer();
        gameMode = new GameMode();
        statistics = new Statistics();
        activePowerUps = new ArrayList<PowerUp>();
        
        // Aplicar cores configuráveis
        applyColors();
        
        gameTime = 0f;
        timerActive = false;
        
        System.out.println("Inicialização concluída!");
    }
    
    private void applyColors() {
        // Aplicar cores aos paddles
        Color[] paddleColors = getPaddleColors();
        if (player1 != null) player1.setColor(paddleColors[0]);
        if (player2 != null) player2.setColor(paddleColors[1]);
        
        // Aplicar cor ao puck
        if (puck != null) puck.setColor(getPuckColor());
    }
    
    @Override
    public void render() {
        // Atualizar efeitos de gol
        if (goalFlashTime > 0) {
            goalFlashTime -= Gdx.graphics.getDeltaTime();
        }
        if (goalTextTime > 0) {
            goalTextTime -= Gdx.graphics.getDeltaTime();
        }
        
        // Cor de fundo - branca se flash de gol, senão preta
        if (goalFlashTime > 0) {
            float intensity = goalFlashTime * 2f; // Flash mais intenso
            Gdx.gl.glClearColor(intensity, intensity, intensity, 1);
        } else {
            Gdx.gl.glClearColor(0, 0, 0, 1);
        }
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        // Atualizar câmera
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);
        
        // Processar input
        handleInput();
        
        // Atualizar jogo
        update(Gdx.graphics.getDeltaTime());
        
        // Renderizar baseado no estado
        switch (currentState) {
            case MENU_PRINCIPAL:
                renderMainMenu();
                break;
            case MENU_MODOS_JOGO:
                renderGameModeMenu();
                break;
            case MENU_CONFIGURACOES:
                renderConfigMenu();
                break;
            case MENU_NOMES:
                renderNameMenu();
                break;
            case MENU_CORES:
                renderColorMenu();
                break;
            case MENU_RANKING:
                renderRankingMenu();
                break;
            case SINGLE_PLAYER:
            case MULTIPLAYER:
                renderGame();
                break;
            case PAUSADO:
                renderGame();
                renderPauseOverlay();
                break;
            case CONFIGURACOES:
                renderGame();
                renderConfigMenu();
                break;
            case GAME_OVER:
                renderGame();
                renderGameOver();
                break;
        }
        
        // Renderizar efeito "GOL" por cima de tudo
        if (goalTextTime > 0) {
            renderGoalEffect();
        }
    }
    
    private void handleInput() {
        // Teclado para desktop - movimento dos jogadores
        if (keysPressed != null) {
            // Jogador 1 - WASD
            keysPressed[Input.Keys.W] = Gdx.input.isKeyPressed(Input.Keys.W);
            keysPressed[Input.Keys.S] = Gdx.input.isKeyPressed(Input.Keys.S);
            keysPressed[Input.Keys.A] = Gdx.input.isKeyPressed(Input.Keys.A);
            keysPressed[Input.Keys.D] = Gdx.input.isKeyPressed(Input.Keys.D);
            
            // Jogador 2 - Setas (apenas no multiplayer)
            if (currentState == GameState.MULTIPLAYER) {
                keysPressed[Input.Keys.UP] = Gdx.input.isKeyPressed(Input.Keys.UP);
                keysPressed[Input.Keys.DOWN] = Gdx.input.isKeyPressed(Input.Keys.DOWN);
                keysPressed[Input.Keys.LEFT] = Gdx.input.isKeyPressed(Input.Keys.LEFT);
                keysPressed[Input.Keys.RIGHT] = Gdx.input.isKeyPressed(Input.Keys.RIGHT);
            }
        }
        
        // Touch/Mouse para controle
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);
            
            if (currentState == GameState.MULTIPLAYER) {
                // Multiplayer: lado esquerdo controla P1, lado direito controla P2
                if (touchPos.x < WORLD_WIDTH / 2 && player1 != null) {
                    player1.setTarget(touchPos.x, touchPos.y);
                } else if (touchPos.x >= WORLD_WIDTH / 2 && player2 != null) {
                    player2.setTarget(touchPos.x, touchPos.y);
                }
            } else {
                // Single player: apenas lado esquerdo para P1
                if (touchPos.x < WORLD_WIDTH / 2 && player1 != null) {
                    player1.setTarget(touchPos.x, touchPos.y);
                }
            }
        }
        
        // Teclas de controle dos menus
        handleMenuInput();
        
        // Tecla R para reiniciar o jogo
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            if (currentState == GameState.SINGLE_PLAYER || currentState == GameState.MULTIPLAYER || currentState == GameState.GAME_OVER) {
                restartGame();
            }
        }
        
        // Tecla P para pausar/despausar
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            if (currentState == GameState.SINGLE_PLAYER || currentState == GameState.MULTIPLAYER) {
                currentState = GameState.PAUSADO;
                timerActive = false;
            } else if (currentState == GameState.PAUSADO) {
                currentState = singlePlayerMode ? GameState.SINGLE_PLAYER : GameState.MULTIPLAYER;
                timerActive = true;
            }
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (currentState == GameState.SINGLE_PLAYER || currentState == GameState.MULTIPLAYER || currentState == GameState.PAUSADO) {
                backToMainMenu();
            } else if (currentState == GameState.MENU_CONFIGURACOES || currentState == GameState.MENU_NOMES || 
                      currentState == GameState.MENU_CORES || currentState == GameState.MENU_RANKING) {
                currentState = GameState.MENU_PRINCIPAL;
                editingPlayer1Name = false;
                editingPlayer2Name = false;
                tempName = "";
            } else if (currentState == GameState.GAME_OVER) {
                backToMainMenu();
            }
        }
    }
    
    private void update(float deltaTime) {
        if (currentState == GameState.SINGLE_PLAYER || currentState == GameState.MULTIPLAYER) {
            updateGame(deltaTime);
        }
    }
    
    private void updateGame(float deltaTime) {
        // Atualizar novos sistemas
        if (particleSystem != null) {
            particleSystem.update(deltaTime);
        }
        if (screenShake != null) {
            screenShake.update(deltaTime, camera);
        }
        if (statistics != null) {
            statistics.updatePossession(deltaTime, puck.getX(), WORLD_WIDTH);
            statistics.updatePuckSpeed(puck.getSpeed());
        }
        if (gameMode != null) {
            gameMode.updateSurvivalSpeed(deltaTime);
            
            // Aplicar multiplicador de velocidade do modo SURVIVAL
            if (gameMode.getCurrentMode() == GameMode.Mode.SURVIVAL && puck != null) {
                float survivalMultiplier = gameMode.getSurvivalSpeedMultiplier();
                puck.setSpeedMultiplier(puckSpeed * survivalMultiplier);
            }
        }
        
        // Atualizar renderer de conquistas
        if (achievementRenderer != null) {
            achievementRenderer.update(deltaTime);
            
            // Verificar novas conquistas para exibir
            if (achievementSystem != null) {
                ArrayList<AchievementSystem.Achievement> newAchievements = achievementSystem.getJustUnlocked();
                for (AchievementSystem.Achievement achievement : newAchievements) {
                    achievementRenderer.addNotification(achievement);
                }
                if (!newAchievements.isEmpty()) {
                    achievementSystem.clearJustUnlocked();
                }
            }
        }
        
        // Atualizar cronômetro
        if (timerActive) {
            gameTime += deltaTime;
        }
        
        // Atualizar paddles de forma segura
        if (player1 != null && keysPressed != null) {
            player1.update(deltaTime, keysPressed);
            player1.updateFreezeTime(deltaTime);
        }
        if (player2 != null && keysPressed != null) {
            player2.update(deltaTime, keysPressed);
            player2.updateFreezeTime(deltaTime);
        }
        
        // Atualizar puck
        if (puck != null) {
            puck.update(deltaTime, WORLD_WIDTH, WORLD_HEIGHT);
            
            // Adicionar trail do puck
            if (particleSystem != null) {
                particleSystem.addPuckTrail(puck.getX(), puck.getY(), puck.getSpeed(), getPuckColor());
            }
            
            // Sistema anti-travamento: Detectar disco parado no campo da IA
            float puckSpeed = puck.getSpeed();
            float puckX = puck.getX();
            boolean puckInAIField = puckX > (WORLD_WIDTH / 2);
            boolean puckIsStopped = puckSpeed < 50f; // Threshold baixo para detectar velocidade mínima
            
            if (puckInAIField && puckIsStopped) {
                // Verificar se o disco realmente não está se movendo
                float distMoved = lastPuckPosition.dst(puck.getX(), puck.getY());
                
                if (distMoved < 5f) { // Menos de 5 pixels de movimento
                    stuckPuckTimer += deltaTime;
                    
                    if (stuckPuckTimer >= STUCK_PUCK_THRESHOLD) {
                        // Reset do disco para o centro
                        puck.reset(WORLD_WIDTH / 2, WORLD_HEIGHT / 2);
                        System.out.println("🔄 Disco preso no campo da IA - resetado para o centro!");
                        stuckPuckTimer = 0f;
                    }
                } else {
                    stuckPuckTimer = 0f; // Reset timer se houve movimento
                }
            } else {
                stuckPuckTimer = 0f; // Reset timer se condições não satisfeitas
            }
            
            // Atualizar última posição
            lastPuckPosition.set(puck.getX(), puck.getY());
            
            // Colisões
            if (player1 != null) {
                boolean collided = puck.checkCollisionWithPaddle(player1);
                if (collided && statistics != null) {
                    statistics.onCollision();
                    statistics.onPuckTouch(true);
                }
            }
            if (player2 != null) {
                boolean collided = puck.checkCollisionWithPaddle(player2);
                if (collided && statistics != null) {
                    statistics.onCollision();
                    statistics.onPuckTouch(false);
                }
            }
        }
        
        // IA
        if (singlePlayerMode && artificialIntelligence != null && player2 != null && puck != null) {
            artificialIntelligence.update(player2, puck, difficulty, deltaTime);
        }
        
        // Atualizar Power-ups
        updatePowerUps(deltaTime);
        
        // Verificar gols
        checkGoals();
        
        // Atualizar tempo da partida
        if (score != null && timerActive) {
            score.updateTime(deltaTime);
        }
        
        // Verificar fim de jogo
        if (score != null && score.isGameFinished()) {
            // Verificar Golden Goal (empate + modo Golden Goal)
            if (gameMode != null && gameMode.getCurrentMode() == GameMode.Mode.GOLDEN_GOAL) {
                int p1Score = score.getPlayer1Points();
                int p2Score = score.getPlayer2Points();
                
                if (p1Score == p2Score && !goldenGoalActive) {
                    // Empate! Ativar Golden Goal
                    goldenGoalActive = true;
                    timerActive = true; // Continua o jogo sem limite de tempo
                    System.out.println("⚡ GOLDEN GOAL ATIVADO! Próximo gol decide!");
                    System.out.println("⏰ Sem limite de tempo - o jogo continua!");
                    // Não termina o jogo, continua jogando
                    return;
                } else if (!goldenGoalActive) {
                    // Terminou sem empate
                    currentState = GameState.GAME_OVER;
                    timerActive = false;
                }
            }
            // Para modos de série (Melhor de 3/5), verificar se a série está completa
            else if (gameMode != null && gameMode.getCurrentMode().isSeries()) {
                // Determinar vencedor da partida
                boolean player1Won = score.getPlayer1Points() > score.getPlayer2Points();
                gameMode.onMatchEnd(player1Won);
                
                if (gameMode.isSeriesComplete()) {
                    // Série completa - mostrar vencedor da série
                    currentState = GameState.GAME_OVER;
                    timerActive = false;
                    System.out.println("🏆 SÉRIE COMPLETA! Vencedor: " + gameMode.getSeriesWinner());
                    System.out.println("📊 Placar da série: " + gameMode.getSeriesScore());
                } else {
                    // Próxima partida da série
                    System.out.println("📊 Placar da série: " + gameMode.getSeriesScore());
                    System.out.println("🔄 Próxima partida começando...");
                    // Reiniciar partida mas manter placar da série
                    resetPositions();
                    score.reset();
                    gameTime = 0f;
                    timerActive = true;
                }
            } else {
                // Modo normal ou fim de série
                currentState = GameState.GAME_OVER;
                timerActive = false;
            }
            
            // Verificar e atualizar recorde de maior goleada (formato: "10 a 3")
            int p1Points = score.getPlayer1Points();
            int p2Points = score.getPlayer2Points();
            
            // Só atualiza se não for empate
            if (p1Points != p2Points) {
                int winnerScore = Math.max(p1Points, p2Points);
                int loserScore = Math.min(p1Points, p2Points);
                
                // Verifica se é o maior placar do vencedor OU maior diferença
                if (winnerScore > biggestWinScore || 
                    (winnerScore == biggestWinScore && (winnerScore - loserScore) > (biggestWinScore - biggestLoseScore))) {
                    biggestWinScore = winnerScore;
                    biggestLoseScore = loserScore;
                    biggestWinPlayer = score.getWinner();
                }
            }
            
            // Processar conquistas da partida
            if (achievementSystem != null) {
                boolean player1Won = p1Points > p2Points;
                achievementSystem.onMatchEnd(p1Points, p2Points, player1Won);
            }
        }
    }
    
    private void checkGoals() {
        // Gol esquerdo (jogador 2 marca)  
        if (puck.getX() - puck.getRadius() <= 10 && 
            puck.getY() >= WORLD_HEIGHT/2 - 60 && 
            puck.getY() <= WORLD_HEIGHT/2 + 60) {
            
            score.addPointPlayer2();
            onGoalScored(player2Name, false, puck.getX(), puck.getY());
            resetPositions();
        }
        // Gol direito (jogador 1 marca)
        else if (puck.getX() + puck.getRadius() >= WORLD_WIDTH - 10 && 
                 puck.getY() >= WORLD_HEIGHT/2 - 60 && 
                 puck.getY() <= WORLD_HEIGHT/2 + 60) {
            
            score.addPointPlayer1();
            onGoalScored(player1Name, true, puck.getX(), puck.getY());
            resetPositions();
        }
    }
    
    private void onGoalScored(String scorerName, boolean isPlayer1, float x, float y) {
        // Som
        if (soundManager != null) {
            soundManager.playGoalSound();
        }
        
        // Efeitos visuais
        playGoalSound(); // Mantém flash e vibração
        
        // Partículas
        if (particleSystem != null) {
            Color[] paddleColors = getPaddleColors();
            Color goalColor = isPlayer1 ? paddleColors[0] : paddleColors[1];
            particleSystem.createGoalExplosion(x, y, goalColor);
        }
        
        // Screen shake
        if (screenShake != null) {
            screenShake.shake(20f, 0.5f);
        }
        
        // Conquistas
        if (achievementSystem != null && score != null) {
            achievementSystem.onGoalScored(
                scorerName,
                score.getPlayer1Points(),
                score.getPlayer2Points(),
                puck.getSpeed(),
                score.getTimeRemaining()
            );
            
            if (!isPlayer1) {
                achievementSystem.onOpponentGoal();
            }
        }
        
        // Verificar modo SUDDEN DEATH
        if (gameMode != null && gameMode.getCurrentMode() == GameMode.Mode.SUDDEN_DEATH) {
            System.out.println("💀 SUDDEN DEATH - Primeiro gol vence!");
            currentState = GameState.GAME_OVER;
        }
        
        // Verificar Golden Goal ativo (durante morte súbita após empate)
        if (goldenGoalActive) {
            System.out.println("⚡⭐ GOLDEN GOAL! " + scorerName + " vence!");
            currentState = GameState.GAME_OVER;
            timerActive = false;
            goldenGoalActive = false;
        }
    }
    
    private void playGoalSound() {
        // Efeito visual de gol - flash na tela ÉPICO
        goalFlashTime = 1.2f; // Flash ainda mais longo
        goalTextTime = 3.0f;  // Texto "GOL" por 3 segundos
        
        if (soundEnabled) {
            // Vibração para Android - mais intensa
            if (Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Android) {
                Gdx.input.vibrate(800);
            }
            
            // Som simulado - sequência épica de beeps
            playEpicGoalSequence();
        }
        
        // Celebração ÉPICA no console
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🔥🎉🏒 GOOOOOOOOOOOOOOOOL! 🏒�🔥");
        System.out.println("⚡ WHAT A SHOT! INCREDIBLE! ⚡");
        System.out.println("🎊 THE CROWD GOES WILD! 🎊");
        System.out.println("=".repeat(60) + "\n");
    }
    
    private void playEpicGoalSequence() {
        // Sequência ÉPICA de celebração
        new Thread(() -> {
            try {
                // Primeira sequência - beeps rápidos
                for (int i = 0; i < 5; i++) {
                    System.out.print("\007"); // Caractere de beep
                    Thread.sleep(150);
                }
                
                Thread.sleep(300); // Pausa dramática
                
                // Segunda sequência - beeps mais lentos e intensos
                for (int i = 0; i < 3; i++) {
                    System.out.print("\007\007"); // Beep duplo
                    Thread.sleep(400);
                }
                
                // Finalização épica
                System.out.println("🎵 *MÚSICA DE CELEBRAÇÃO* 🎵");
                
            } catch (InterruptedException e) {
                // Ignorar
            }
        }).start();
    }
    
    private void resetPositions() {
        player1.reset(100, WORLD_HEIGHT/2);
        player2.reset(WORLD_WIDTH-100, WORLD_HEIGHT/2);
        puck.reset(WORLD_WIDTH/2, WORLD_HEIGHT/2);
    }
    
    private void startGame(boolean singlePlayer) {
        singlePlayerMode = singlePlayer;
        currentState = singlePlayer ? GameState.SINGLE_PLAYER : GameState.MULTIPLAYER;
        
        // Aplicar configurações
        updateDifficulty();
        updatePuckSpeed();
        
        // Aplicar configurações do modo de jogo
        if (gameMode != null) {
            GameMode.Mode mode = gameMode.getCurrentMode();
            
            // Ajustar velocidade baseado no modo
            if (mode == GameMode.Mode.SURVIVAL) {
                puckSpeed = 1.0f; // Começa normal, aumenta com o tempo
            } else if (mode == GameMode.Mode.TIME_ATTACK) {
                puckSpeed = 1.3f; // Mais rápido para time attack
            }
            
            // Log do modo selecionado
            System.out.println("🎮 Modo de jogo: " + mode.getName());
            System.out.println("📝 " + mode.getDescription());
        }
        
        // Configurar controles dos paddles
        if (player1 != null) {
            player1.setControlledByAI(false); // Jogador 1 sempre controlado pelo usuário
        }
        if (player2 != null) {
            player2.setControlledByAI(singlePlayer); // Jogador 2: IA se single, usuário se multi
        }
        
        // Aplicar velocidade do disco
        if (puck != null) {
            puck.setSpeedMultiplier(puckSpeed);
        }
        
        // Resetar jogo
        if (score != null) {
            score.reset();
            score.setPlayerNames(player1Name, player2Name);
        }
        
        // Configurar nomes no sistema de conquistas
        if (achievementSystem != null) {
            achievementSystem.setPlayerNames(player1Name, player2Name);
        }
        resetPositions();
        gameTime = 0f;
        timerActive = true;
        gameStarted = true;
        goldenGoalActive = false; // Resetar Golden Goal
        stuckPuckTimer = 0f; // Resetar timer de disco preso
        if (puck != null) {
            lastPuckPosition.set(puck.getX(), puck.getY());
        }
        
        // Resetar novos sistemas
        if (particleSystem != null) {
            particleSystem.clearAll();
        }
        if (achievementSystem != null) {
            achievementSystem.resetMatchStats();
        }
        if (statistics != null) {
            statistics.resetMatchStats();
        }
        if (activePowerUps != null) {
            activePowerUps.clear();
        }
        
        // Resetar série de partidas (importante para Melhor de 3/5)
        if (gameMode != null) {
            gameMode.resetSeries();
        }
        
        // Iniciar música do jogo
        if (soundManager != null) {
            soundManager.startGameMusic();
        }
        
        if (singlePlayerMode && artificialIntelligence != null) {
            artificialIntelligence.reset();
        }
    }
    
    private void backToMainMenu() {
        currentState = GameState.MENU_PRINCIPAL;
        timerActive = false;
        gameTime = 0f;
        gameStarted = false;
        
        // Limpar efeitos visuais
        goalFlashTime = 0f;
        goalTextTime = 0f;
    }
    
    private void restartGame() {
        // Manter o mesmo modo de jogo atual
        boolean wasSinglePlayer = (currentState == GameState.SINGLE_PLAYER || 
                                  (currentState == GameState.GAME_OVER && singlePlayerMode));
        
        // Reiniciar com as mesmas configurações
        startGame(wasSinglePlayer);
        
        System.out.println("🔄 Jogo reiniciado!");
    }
    
    // Timer para spawn de power-ups
    private float powerUpSpawnTimer = 0f;
    private static final float POWER_UP_SPAWN_INTERVAL = 20f; // A cada 20 segundos
    
    private void updatePowerUps(float deltaTime) {
        if (activePowerUps == null) return;
        
        // Atualizar power-ups existentes
        Iterator<PowerUp> iterator = activePowerUps.iterator();
        while (iterator.hasNext()) {
            PowerUp powerUp = iterator.next();
            powerUp.update(deltaTime);
            
            // Remover se expirou
            if (powerUp.isExpired()) {
                iterator.remove();
                continue;
            }
            
            // Checar colisão com paddles
            if (!powerUp.isCollected()) {
                if (player1 != null && powerUp.checkCollision(player1.getX(), player1.getY(), player1.getRadius())) {
                    powerUp.collect();
                    powerUp.applyEffect(puck, player1, player2, true);
                    
                    // Feedback visual e sonoro
                    if (soundManager != null) {
                        soundManager.playPowerUpSound();
                    }
                    if (particleSystem != null) {
                        particleSystem.createGoalExplosion(powerUp.getPosition().x, powerUp.getPosition().y, 
                                                          powerUp.getType().getColor());
                    }
                    if (screenShake != null) {
                        screenShake.shake(10f, 0.2f);
                    }
                    
                    System.out.println("✨ " + player1Name + " coletou: " + powerUp.getType().getName());
                    
                } else if (player2 != null && powerUp.checkCollision(player2.getX(), player2.getY(), player2.getRadius())) {
                    powerUp.collect();
                    powerUp.applyEffect(puck, player1, player2, false);
                    
                    // Feedback visual e sonoro
                    if (soundManager != null) {
                        soundManager.playPowerUpSound();
                    }
                    if (particleSystem != null) {
                        particleSystem.createGoalExplosion(powerUp.getPosition().x, powerUp.getPosition().y, 
                                                          powerUp.getType().getColor());
                    }
                    if (screenShake != null) {
                        screenShake.shake(10f, 0.2f);
                    }
                    
                    System.out.println("✨ " + player2Name + " coletou: " + powerUp.getType().getName());
                }
            }
            
            // Remover efeito se acabou
            if (powerUp.isCollected() && !powerUp.isEffectActive()) {
                powerUp.removeEffect(puck, player1, player2);
                iterator.remove();
            }
        }
        
        // Spawn de novos power-ups
        powerUpSpawnTimer += deltaTime;
        if (powerUpSpawnTimer >= POWER_UP_SPAWN_INTERVAL && activePowerUps.size() < 2) {
            PowerUp newPowerUp = PowerUp.createRandom(WORLD_WIDTH, WORLD_HEIGHT);
            activePowerUps.add(newPowerUp);
            powerUpSpawnTimer = 0f;
        }
    }
    
    private void renderMainMenu() {
        // Menu principal com fontes reais
        batch.begin();
        
        // Título "AIR HOCKEY"
        font.setColor(Color.WHITE);
        drawCenteredText("AIR HOCKEY", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 150);
        
        // "1 - SINGLE PLAYER"
        font.setColor(Color.GREEN);
        drawCenteredText("1 - SINGLE PLAYER (Escolher Modo)", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 60);
        
        // "2 - MULTIPLAYER"
        font.setColor(Color.CYAN);
        drawCenteredText("2 - MULTIPLAYER", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 20);
        
        // "3 - CONFIGURACOES"
        font.setColor(Color.ORANGE);
        drawCenteredText("3 - CONFIGURACOES", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 20);
        
        // "4 - NOMES DOS JOGADORES"
        font.setColor(Color.MAGENTA);
        drawCenteredText("4 - NOMES DOS JOGADORES", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 60);
        
        // "5 - CORES DO JOGO"
        font.setColor(Color.YELLOW);
        drawCenteredText("5 - CORES DO JOGO", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 100);
        
        // "6 - RANKING DE JOGADORES"
        font.setColor(Color.GOLD);
        drawCenteredText("6 - RANKING DE JOGADORES", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 140);
        
        // Informações atuais
        font.setColor(Color.GRAY);
        drawCenteredText("Dificuldade: " + getDifficultyName() + " | Velocidade: " + getSpeedName(), 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 - 180);
        drawCenteredText(player1Name + " vs " + player2Name, WORLD_WIDTH/2, WORLD_HEIGHT/2 - 210);
        
        batch.end();
    }
    
    private void renderGameModeMenu() {
        // Menu de seleção de modo de jogo
        batch.begin();
        
        // Título
        font.setColor(Color.WHITE);
        drawCenteredText("=== ESCOLHA O MODO DE JOGO ===", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 220);
        
        // Modos disponíveis
        font.setColor(Color.GREEN);
        drawCenteredText("1 - NORMAL", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 150);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("2 minutos, ganha quem fizer mais gols", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 130);
        
        font.setColor(Color.CYAN);
        drawCenteredText("2 - TIME ATTACK", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 90);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Maximo de gols em 1 minuto", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 70);
        
        font.setColor(Color.ORANGE);
        drawCenteredText("3 - SURVIVAL", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 30);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Velocidade aumenta gradualmente", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 10);
        
        font.setColor(Color.RED);
        drawCenteredText("4 - SUDDEN DEATH", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 30);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Primeiro gol vence!", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 50);
        
        font.setColor(Color.MAGENTA);
        drawCenteredText("5 - MELHOR DE 3", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 90);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Vence quem ganhar 2 partidas", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 110);
        
        font.setColor(Color.YELLOW);
        drawCenteredText("6 - MELHOR DE 5", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 150);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Vence quem ganhar 3 partidas", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 170);
        
        font.setColor(Color.GOLD);
        drawCenteredText("7 - GOLDEN GOAL", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 210);
        font.setColor(Color.LIGHT_GRAY);
        drawCenteredText("Empate? Proximo gol decide!", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 230);
        
        // Instruções
        font.setColor(Color.WHITE);
        drawCenteredText("ESC - Voltar ao Menu Principal", WORLD_WIDTH/2, 50);
        
        batch.end();
    }
    
    private void drawCenteredText(String text, float centerX, float centerY) {
        glyphLayout.setText(font, text);
        float textWidth = glyphLayout.width;
        float textHeight = glyphLayout.height;
        font.draw(batch, text, centerX - textWidth/2, centerY + textHeight/2);
    }
    
    private void drawCenteredBigText(String text, float centerX, float centerY) {
        glyphLayout.setText(bigFont, text);
        float textWidth = glyphLayout.width;
        float textHeight = glyphLayout.height;
        bigFont.draw(batch, text, centerX - textWidth/2, centerY + textHeight/2);
    }
    
    private void renderGame() {
        // Renderizar campo
        renderField();
        
        // Renderizar partículas (atrás dos objetos)
        if (particleSystem != null) {
            particleSystem.render(shapeRenderer);
        }
        
        // Renderizar power-ups
        if (activePowerUps != null) {
            for (PowerUp powerUp : activePowerUps) {
                if (!powerUp.isCollected()) {
                    powerUp.render(shapeRenderer);
                }
            }
        }
        
        // Renderizar componentes do jogo
        if (player1 != null) {
            player1.render(shapeRenderer);
        }
        if (player2 != null) {
            player2.render(shapeRenderer);
        }
        if (puck != null) {
            puck.render(shapeRenderer);
        }
        
        // Renderizar placar simples
        renderSimpleScore();
        
        // Renderizar power-ups ativos (UI)
        renderActivePowerUpsUI();
        
        // Renderizar conquistas desbloqueadas
        renderAchievementNotifications();
        
        // Renderizar cronômetro e controles
        renderTimer();
        renderGameControls();
    }
    
    // Métodos para obter cores configuráveis
    private Color getFieldColor() {
        switch (selectedFieldColor) {
            case 0: return new Color(0.1f, 0.5f, 0.2f, 1f); // Verde escuro
            case 1: return new Color(0.1f, 0.2f, 0.6f, 1f); // Azul escuro
            case 2: return new Color(0.4f, 0.1f, 0.5f, 1f); // Roxo
            case 3: return new Color(0.6f, 0.3f, 0.1f, 1f); // Laranja escuro
            case 4: return new Color(0.3f, 0.3f, 0.3f, 1f); // Cinza escuro
            case 5: return new Color(0.9f, 0.9f, 0.9f, 1f); // Branco
            case 6: return new Color(0.05f, 0.05f, 0.05f, 1f); // Preto
            default: return new Color(0.1f, 0.5f, 0.2f, 1f);
        }
    }
    
    private Color getPaddleColor(int paddleColorIndex) {
        switch (paddleColorIndex) {
            case 0: return new Color(1f, 0f, 0f, 1f); // Vermelho
            case 1: return new Color(0f, 0f, 1f, 1f); // Azul
            case 2: return new Color(0f, 1f, 0f, 1f); // Verde
            case 3: return new Color(1f, 1f, 0f, 1f); // Amarelo
            case 4: return new Color(1f, 0.4f, 0.7f, 1f); // Rosa
            case 5: return new Color(0.6f, 0f, 0.8f, 1f); // Roxo
            case 6: return new Color(1f, 0.5f, 0f, 1f); // Laranja
            case 7: return new Color(0f, 1f, 1f, 1f); // Ciano
            case 8: return new Color(1f, 1f, 1f, 1f); // Branco
            case 9: return new Color(0.2f, 0.2f, 0.2f, 1f); // Preto
            default: return new Color(1f, 0f, 0f, 1f);
        }
    }
    
    private Color[] getPaddleColors() {
        return new Color[]{getPaddleColor(selectedPaddle1Color), getPaddleColor(selectedPaddle2Color)};
    }
    
    private Color getPuckColor() {
        switch (selectedPuckColor) {
            case 0: return new Color(1f, 1f, 0f, 1f); // Amarelo
            case 1: return new Color(1f, 1f, 1f, 1f); // Branco
            case 2: return new Color(1f, 0f, 0f, 1f); // Vermelho
            case 3: return new Color(0f, 1f, 0f, 1f); // Verde
            case 4: return new Color(0f, 1f, 1f, 1f); // Ciano
            default: return new Color(1f, 1f, 0f, 1f);
        }
    }
    
    private void renderField() {
        // Fundo do campo com cor configurável
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        Color fieldColor = getFieldColor();
        shapeRenderer.setColor(fieldColor);
        shapeRenderer.rect(10, 10, WORLD_WIDTH-20, WORLD_HEIGHT-20);
        shapeRenderer.end();
        
        // Linhas do campo
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1, 1, 1, 1);
        
        // Bordas
        shapeRenderer.rect(10, 10, WORLD_WIDTH-20, WORLD_HEIGHT-20);
        
        // Linha central
        shapeRenderer.line(WORLD_WIDTH/2, 10, WORLD_WIDTH/2, WORLD_HEIGHT-10);
        
        // Círculo central
        shapeRenderer.circle(WORLD_WIDTH/2, WORLD_HEIGHT/2, 50);
        
        // Gols
        shapeRenderer.setColor(0, 1, 0, 1);
        shapeRenderer.line(10, WORLD_HEIGHT/2 - 60, 10, WORLD_HEIGHT/2 + 60);
        shapeRenderer.line(WORLD_WIDTH-10, WORLD_HEIGHT/2 - 60, WORLD_WIDTH-10, WORLD_HEIGHT/2 + 60);
        
        shapeRenderer.end();
    }
    
    private void renderSimpleScore() {
        if (score == null) return;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Placar do jogador 1 (esquerda)
        shapeRenderer.setColor(0, 0, 1, 1);
        for (int i = 0; i < score.getPlayer1Points(); i++) {
            shapeRenderer.circle(50 + i * 30, WORLD_HEIGHT - 50, 10);
        }
        
        // Placar do jogador 2 (direita)
        shapeRenderer.setColor(1, 0, 0, 1);
        for (int i = 0; i < score.getPlayer2Points(); i++) {
            shapeRenderer.circle(WORLD_WIDTH - 50 - i * 30, WORLD_HEIGHT - 50, 10);
        }
        
        shapeRenderer.end();
    }
    
    private void renderTimer() {
        // Mostrar tempo RESTANTE da partida
        if (timerActive && score != null) {
            batch.begin();
            
            int minutes = score.getMinutesRemaining();
            int seconds = score.getSecondsRemaining();
            float timeRemaining = score.getTimeRemaining();
            
            // Determinar se deve mostrar o timer (piscar quando <= 10 segundos)
            boolean showTimer = true;
            if (timeRemaining <= 10f) {
                // Piscar a cada segundo (baseado na parte decimal do tempo)
                float decimalPart = timeRemaining - (int)timeRemaining;
                showTimer = decimalPart < 0.5f; // Mostra na primeira metade do segundo, esconde na segunda
            }
            
            if (showTimer) {
                // Cor vermelha se tempo está acabando (menos de 30 segundos)
                if (timeRemaining < 30f) {
                    font.setColor(Color.RED);
                } else {
                    font.setColor(Color.WHITE);
                }
                
                String timeText = String.format("TEMPO: %02d:%02d", minutes, seconds);
                font.getData().setScale(2.5f); // Fonte maior para o tempo
                glyphLayout.setText(font, timeText);
                font.draw(batch, timeText, (WORLD_WIDTH - glyphLayout.width) / 2, WORLD_HEIGHT - 30);
                font.getData().setScale(2f); // Restaurar tamanho
            }
            
            // Mostrar nome do modo de jogo
            if (gameMode != null) {
                font.setColor(Color.YELLOW);
                font.getData().setScale(1.5f);
                String modeText = "MODO: " + gameMode.getCurrentMode().getName();
                glyphLayout.setText(font, modeText);
                font.draw(batch, modeText, (WORLD_WIDTH - glyphLayout.width) / 2, WORLD_HEIGHT - 60);
                font.getData().setScale(2f);
                
                // Indicador especial para SURVIVAL (mostrar multiplicador de velocidade)
                if (gameMode.getCurrentMode() == GameMode.Mode.SURVIVAL) {
                    font.setColor(Color.ORANGE);
                    font.getData().setScale(1.2f);
                    String speedText = String.format("Velocidade: %.1fx", gameMode.getSurvivalSpeedMultiplier());
                    glyphLayout.setText(font, speedText);
                    font.draw(batch, speedText, (WORLD_WIDTH - glyphLayout.width) / 2, WORLD_HEIGHT - 85);
                    font.getData().setScale(2f);
                }
                
                // Mostrar placar da série para modos Melhor de 3/5
                if (gameMode.getCurrentMode().isSeries()) {
                    font.setColor(Color.CYAN);
                    font.getData().setScale(1.8f);
                    String seriesText = "SERIE: " + gameMode.getSeriesScore();
                    glyphLayout.setText(font, seriesText);
                    font.draw(batch, seriesText, (WORLD_WIDTH - glyphLayout.width) / 2, WORLD_HEIGHT - 90);
                    font.getData().setScale(2f);
                }
            }
            
            // Indicador GOLDEN GOAL ativo (pisca)
            if (goldenGoalActive) {
                // Piscar efeito
                float blinkTime = (System.currentTimeMillis() / 300) % 2;
                if (blinkTime == 0) {
                    font.setColor(Color.GOLD);
                    font.getData().setScale(2.5f);
                    String goldenText = "⚡ GOLDEN GOAL ⚡";
                    glyphLayout.setText(font, goldenText);
                    font.draw(batch, goldenText, (WORLD_WIDTH - glyphLayout.width) / 2, WORLD_HEIGHT / 2);
                    font.getData().setScale(2f);
                }
            }
            
            batch.end();
        }
    }
    
    private void renderGameControls() {
        batch.begin();
        
        // Controles no canto inferior direito
        font.setColor(Color.GRAY);
        font.getData().setScale(1.2f); // Fonte menor para controles
        
        String controls = "P - Pausar | R - Reiniciar | ESC - Menu";
        glyphLayout.setText(font, controls);
        font.draw(batch, controls, WORLD_WIDTH - glyphLayout.width - 20, 30);
        
        // Mostrar controles dos jogadores
        if (currentState == GameState.MULTIPLAYER) {
            font.setColor(Color.CYAN);
            font.draw(batch, "P1: WASD ou Mouse (esquerda)", 20, 60);
            font.setColor(Color.RED);
            font.draw(batch, "P2: Setas ou Mouse (direita)", 20, 30);
        } else {
            font.setColor(Color.CYAN);
            font.draw(batch, "WASD ou Mouse para mover", 20, 60);
            font.setColor(Color.GRAY);
            font.draw(batch, "Dificuldade: " + getDifficultyName(), 20, 30);
        }
        
        font.getData().setScale(2f); // Voltar ao tamanho normal
        batch.end();
    }
    
    private void renderActivePowerUpsUI() {
        if (activePowerUps == null || activePowerUps.isEmpty()) return;
        
        batch.begin();
        font.getData().setScale(1.5f);
        
        float yOffset = WORLD_HEIGHT - 80;
        for (PowerUp powerUp : activePowerUps) {
            if (powerUp.isEffectActive()) {
                font.setColor(powerUp.getType().getColor());
                String text = powerUp.getType().getIcon() + " " + powerUp.getType().getName() + 
                            " (" + (int)powerUp.getEffectTimeRemaining() + "s)";
                font.draw(batch, text, 20, yOffset);
                yOffset -= 30;
            }
        }
        
        font.getData().setScale(2f);
        batch.end();
    }
    
    private void renderAchievementNotifications() {
        if (achievementRenderer != null) {
            achievementRenderer.render(batch, shapeRenderer, font, WORLD_WIDTH, WORLD_HEIGHT);
        }
    }
    
    private void renderPauseOverlay() {
        // Overlay semi-transparente
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.6f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        shapeRenderer.end();
        
        // Menu de pausa
        batch.begin();
        
        bigFont.setColor(Color.WHITE);
        drawCenteredBigText("PAUSADO", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 80);
        
        font.setColor(Color.GREEN);
        drawCenteredText("P - CONTINUAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 20);
        
        font.setColor(Color.YELLOW);
        drawCenteredText("R - REINICIAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 20);
        
        font.setColor(Color.RED);
        drawCenteredText("ESC - MENU PRINCIPAL", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 60);
        
        batch.end();
    }
    
    private String getDifficultyName() {
        switch(selectedDifficulty) {
            case 0: return "FACIL";
            case 1: return "MEDIO";
            case 2: return "DIFICIL";
            case 3: return "EXPERT";
            case 4: return "IMPOSSIVEL";
            case 5: return "DEUS";
            default: return "MEDIO";
        }
    }
    
    private String getSpeedName() {
        switch(selectedSpeed) {
            case 0: return "LENTO";
            case 1: return "NORMAL";
            case 2: return "RAPIDO";
            default: return "NORMAL";
        }
    }
    
    private void renderConfigMenu() {
        batch.begin();
        
        font.setColor(Color.WHITE);
        drawCenteredText("CONFIGURACOES", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 120);
        
        // Dificuldade - cores especiais para níveis extremos
        Color diffColor = Color.WHITE;
        switch(selectedDifficulty) {
            case 0: diffColor = Color.GREEN; break;   // Fácil - Verde
            case 1: diffColor = Color.YELLOW; break;  // Médio - Amarelo
            case 2: diffColor = Color.ORANGE; break;  // Difícil - Laranja
            case 3: diffColor = Color.RED; break;     // Expert - Vermelho
            case 4: diffColor = Color.MAGENTA; break; // Impossível - Magenta
            case 5: diffColor = Color.GOLD; break;    // Deus - Dourado
        }
        font.setColor(diffColor);
        String diffText = selectedDifficulty >= 5 ? "🔥 DIFICULDADE: " + getDifficultyName() + " 🔥" : 
                         selectedDifficulty >= 4 ? "⚡ DIFICULDADE: " + getDifficultyName() + " ⚡" :
                         selectedDifficulty >= 3 ? "💀 DIFICULDADE: " + getDifficultyName() + " 💀" :
                         "Q - DIFICULDADE: " + getDifficultyName();
        drawCenteredText(diffText, WORLD_WIDTH/2, WORLD_HEIGHT/2 + 40);
        
        // Velocidade do disco
        font.setColor(selectedSpeed == 0 ? Color.RED : selectedSpeed == 1 ? Color.YELLOW : Color.GREEN);
        drawCenteredText("W - VELOCIDADE: " + getSpeedName(), WORLD_WIDTH/2, WORLD_HEIGHT/2);
        
        // Som
        font.setColor(soundEnabled ? Color.GREEN : Color.RED);
        drawCenteredText("E - SOM: " + (soundEnabled ? "LIGADO" : "DESLIGADO"), WORLD_WIDTH/2, WORLD_HEIGHT/2 - 40);
        
        font.setColor(Color.GRAY);
        drawCenteredText("ESC - VOLTAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 100);
        
        batch.end();
    }
    
    private void renderNameMenu() {
        batch.begin();
        
        font.setColor(Color.WHITE);
        drawCenteredText("NOMES DOS JOGADORES", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 120);
        
        // Nome do Jogador 1
        font.setColor(editingPlayer1Name ? Color.YELLOW : Color.CYAN);
        drawCenteredText("1 - JOGADOR 1: " + (editingPlayer1Name ? tempName + "_" : player1Name), 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 + 40);
        
        // Nome do Jogador 2
        font.setColor(editingPlayer2Name ? Color.YELLOW : Color.MAGENTA);
        drawCenteredText("2 - JOGADOR 2: " + (editingPlayer2Name ? tempName + "_" : player2Name), 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2);
        
        font.setColor(Color.GRAY);
        if (editingPlayer1Name || editingPlayer2Name) {
            drawCenteredText("DIGITE O NOME E PRESSIONE ENTER", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 40);
        }
        drawCenteredText("ESC - VOLTAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 80);
        
        batch.end();
    }
    
    private void renderColorMenu() {
        // Renderizar campo com preview das cores
        renderField();
        
        // Renderizar paddles e puck com as cores atuais
        if (player1 != null && player2 != null && puck != null) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            
            // Preview dos paddles
            Color[] paddleColors = getPaddleColors();
            shapeRenderer.setColor(paddleColors[0]);
            shapeRenderer.circle(WORLD_WIDTH/4, WORLD_HEIGHT/2, 25);
            shapeRenderer.setColor(paddleColors[1]);
            shapeRenderer.circle(WORLD_WIDTH*3/4, WORLD_HEIGHT/2, 25);
            
            // Preview do puck
            Color puckColor = getPuckColor();
            shapeRenderer.setColor(puckColor);
            shapeRenderer.circle(WORLD_WIDTH/2, WORLD_HEIGHT/2, 12);
            
            shapeRenderer.end();
        }
        
        batch.begin();
        
        font.setColor(Color.WHITE);
        drawCenteredText("CONFIGURACAO DE CORES", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 200);
        
        // Cor do Campo
        font.setColor(Color.GREEN);
        String[] fieldColorNames = {"Verde", "Azul", "Roxo", "Laranja", "Cinza", "Branco", "Preto"};
        drawCenteredText("Q - COR DO CAMPO: " + fieldColorNames[selectedFieldColor], 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 + 140);
        
        // Cor do Paddle 1
        font.setColor(Color.RED);
        String[] paddleColorNames = {"Vermelho", "Azul", "Verde", "Amarelo", "Rosa", "Roxo", "Laranja", "Ciano", "Branco", "Preto"};
        drawCenteredText("W - COR PADDLE 1: " + paddleColorNames[selectedPaddle1Color], 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 + 100);
        
        // Cor do Paddle 2
        font.setColor(Color.BLUE);
        drawCenteredText("E - COR PADDLE 2: " + paddleColorNames[selectedPaddle2Color], 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 + 60);
        
        // Cor do Puck
        font.setColor(Color.YELLOW);
        String[] puckColorNames = {"Amarelo", "Branco", "Vermelho", "Verde", "Ciano"};
        drawCenteredText("R - COR DO PUCK: " + puckColorNames[selectedPuckColor], 
                        WORLD_WIDTH/2, WORLD_HEIGHT/2 + 20);
        
        // Instruções
        font.setColor(Color.GRAY);
        drawCenteredText("Pressione Q, W, E ou R para mudar as cores", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 80);
        drawCenteredText("ESC - VOLTAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 120);
        
        batch.end();
    }
    
    private void handleMenuInput() {
        if (currentState == GameState.MENU_PRINCIPAL) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
                currentState = GameState.MENU_MODOS_JOGO; // Vai para seleção de modo
                singlePlayerMode = true; // Define single player por padrão
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                startGame(false); // Multiplayer direto
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
                currentState = GameState.MENU_CONFIGURACOES;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
                currentState = GameState.MENU_NOMES;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
                currentState = GameState.MENU_CORES;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
                currentState = GameState.MENU_RANKING;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                currentState = GameState.MENU_MODOS_JOGO; // Atalho para seleção de modo
                singlePlayerMode = true;
            }
        } else if (currentState == GameState.MENU_MODOS_JOGO) {
            // Menu de seleção de modo de jogo
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
                gameMode.setMode(GameMode.Mode.NORMAL);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                gameMode.setMode(GameMode.Mode.TIME_ATTACK);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
                gameMode.setMode(GameMode.Mode.SURVIVAL);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
                gameMode.setMode(GameMode.Mode.SUDDEN_DEATH);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
                gameMode.setMode(GameMode.Mode.BEST_OF_3);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
                gameMode.setMode(GameMode.Mode.BEST_OF_5);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) {
                gameMode.setMode(GameMode.Mode.GOLDEN_GOAL);
                startGame(true);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                currentState = GameState.MENU_PRINCIPAL; // Volta ao menu principal
            }
        } else if (currentState == GameState.MENU_CORES) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                selectedFieldColor = (selectedFieldColor + 1) % 7; // Cicla entre 7 cores
                applyColors(); // Atualiza cores imediatamente
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                selectedPaddle1Color = (selectedPaddle1Color + 1) % 10; // 10 cores para paddle 1
                applyColors();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                selectedPaddle2Color = (selectedPaddle2Color + 1) % 10; // 10 cores para paddle 2
                applyColors();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                selectedPuckColor = (selectedPuckColor + 1) % 5; // 5 cores para puck
                applyColors();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                currentState = GameState.MENU_PRINCIPAL; // Volta ao menu principal
            }
        } else if (currentState == GameState.MENU_CONFIGURACOES) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                selectedDifficulty = (selectedDifficulty + 1) % 6; // Agora temos 6 níveis: Fácil até Deus
                updateDifficulty();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                selectedSpeed = (selectedSpeed + 1) % 3;
                updatePuckSpeed();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                soundEnabled = !soundEnabled;
            }
        } else if (currentState == GameState.MENU_NOMES) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) && !editingPlayer2Name) {
                editingPlayer1Name = true;
                tempName = "";
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) && !editingPlayer1Name) {
                editingPlayer2Name = true;
                tempName = "";
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                if (editingPlayer1Name) {
                    player1Name = tempName.isEmpty() ? "Jogador 1" : tempName;
                    editingPlayer1Name = false;
                } else if (editingPlayer2Name) {
                    player2Name = tempName.isEmpty() ? "Jogador 2" : tempName;
                    editingPlayer2Name = false;
                }
                tempName = "";
            }
            
            // Captura entrada de texto (simplificada)
            if (editingPlayer1Name || editingPlayer2Name) {
                handleTextInput();
            }
        }
    }
    
    private void handleTextInput() {
        // Implementação básica de entrada de texto
        for (int i = Input.Keys.A; i <= Input.Keys.Z; i++) {
            if (Gdx.input.isKeyJustPressed(i) && tempName.length() < 12) {
                tempName += (char)('A' + (i - Input.Keys.A));
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && tempName.length() < 12) {
            tempName += " ";
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && tempName.length() > 0) {
            tempName = tempName.substring(0, tempName.length() - 1);
        }
    }
    
    private void updateDifficulty() {
        switch(selectedDifficulty) {
            case 0: difficulty = DifficultyLevel.FACIL; break;
            case 1: difficulty = DifficultyLevel.MEDIO; break;
            case 2: difficulty = DifficultyLevel.DIFICIL; break;
            case 3: difficulty = DifficultyLevel.EXPERT; break;
            case 4: difficulty = DifficultyLevel.IMPOSSIVEL; break;
            case 5: difficulty = DifficultyLevel.DEUS; break;
            default: difficulty = DifficultyLevel.MEDIO; break;
        }
    }
    
    private void updatePuckSpeed() {
        switch(selectedSpeed) {
            case 0: puckSpeed = 0.7f; break;  // Lento
            case 1: puckSpeed = 1.0f; break;  // Normal
            case 2: puckSpeed = 1.5f; break;  // Rápido
        }
    }
    
    private void renderGoalEffect() {
        // Efeito piscante - mais rápido no início
        float blinkSpeed = 8f; // pisca 8 vezes por segundo
        float alpha = (float) Math.abs(Math.sin(goalTextTime * blinkSpeed));
        
        batch.begin();
        
        // Cor que muda: vermelho -> amarelo -> verde
        float r = 1f;
        float g = alpha;
        float b = 0f;
        
        bigFont.setColor(r, g, b, alpha);
        
        // "GOL" bem grande no centro da tela
        drawCenteredBigText("GOOOOL", WORLD_WIDTH/2, WORLD_HEIGHT/2);
        
        batch.end();
    }
    

    
    private void renderRankingMenu() {
        // Renderizar fundo do campo como base
        renderField();
        
        // Overlay semi-transparente para dar destaque ao texto
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.8f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        shapeRenderer.end();
        
        batch.begin();
        
        // Título principal
        font.setColor(Color.GOLD);
        font.getData().setScale(3.0f);
        drawCenteredText("🏆 RANKING DE JOGADORES 🏆", WORLD_WIDTH/2, WORLD_HEIGHT - 50);
        font.getData().setScale(2f);
        
        if (achievementSystem != null) {
            java.util.HashMap<String, AchievementDatabase.PlayerAchievements> players = 
                achievementSystem.getAllPlayersData();
            
            if (players.isEmpty()) {
                // Fundo para a mensagem
                batch.end();
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 0.8f);
                shapeRenderer.rect(WORLD_WIDTH/2 - 300, WORLD_HEIGHT/2 - 80, 600, 160);
                shapeRenderer.end();
                
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.GOLD);
                shapeRenderer.rect(WORLD_WIDTH/2 - 300, WORLD_HEIGHT/2 - 80, 600, 160);
                shapeRenderer.end();
                batch.begin();
                
                // Nenhum jogador encontrado
                font.setColor(Color.GOLD);
                font.getData().setScale(2.0f);
                drawCenteredText("RANKING VAZIO", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 40);
                
                font.setColor(Color.WHITE);
                font.getData().setScale(1.5f);
                drawCenteredText("Jogue algumas partidas para aparecer aqui!", WORLD_WIDTH/2, WORLD_HEIGHT/2);
                
                font.setColor(Color.CYAN);
                font.getData().setScale(1.3f);
                drawCenteredText("Desbloqueie conquistas e compete com outros jogadores!", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 30);
                
                font.getData().setScale(2f);
            } else {
                // Fundo da tabela MUITO MAIOR para melhor legibilidade
                batch.end();
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 0.8f);
                shapeRenderer.rect(30, WORLD_HEIGHT - 500, WORLD_WIDTH - 60, 380);
                shapeRenderer.end();
                
                // Borda da tabela
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.GOLD);
                shapeRenderer.rect(30, WORLD_HEIGHT - 500, WORLD_WIDTH - 60, 380);
                shapeRenderer.rect(32, WORLD_HEIGHT - 498, WORLD_WIDTH - 64, 376);
                shapeRenderer.end();
                
                batch.begin();
                
                // Cabeçalho da tabela
                font.setColor(Color.GOLD);
                font.getData().setScale(1.8f);
                drawCenteredText("CLASSIFICACAO GERAL", WORLD_WIDTH/2, WORLD_HEIGHT - 100);
                
                font.setColor(Color.CYAN);
                font.getData().setScale(1.1f);
                // Cabeçalho com posições bem espaçadas
                font.draw(batch, "POS", 60, WORLD_HEIGHT - 130);
                font.draw(batch, "JOGADOR", 130, WORLD_HEIGHT - 130);
                font.draw(batch, "CONQUISTAS", 280, WORLD_HEIGHT - 130);
                font.draw(batch, "PARTIDAS", 420, WORLD_HEIGHT - 130);
                font.draw(batch, "VITORIAS", 520, WORLD_HEIGHT - 130);
                font.draw(batch, "GOLS", 620, WORLD_HEIGHT - 130);
                font.draw(batch, "TAXA", 700, WORLD_HEIGHT - 130);
                
                // Linha separadora abaixo dos cabeçalhos
                font.setColor(Color.YELLOW);
                font.getData().setScale(0.8f);
                String separator = "=".repeat(90);
                font.draw(batch, separator, 60, WORLD_HEIGHT - 155);
                
                // Ordenar jogadores por número de conquistas (decrescente)
                java.util.List<AchievementDatabase.PlayerAchievements> sortedPlayers = 
                    new java.util.ArrayList<>(players.values());
                sortedPlayers.sort((a, b) -> Integer.compare(b.getUnlockedCount(), a.getUnlockedCount()));
                
                // Exibir top 8 jogadores
                int maxPlayers = Math.min(8, sortedPlayers.size());
                float startY = WORLD_HEIGHT - 180;
                
                for (int i = 0; i < maxPlayers; i++) {
                    AchievementDatabase.PlayerAchievements player = sortedPlayers.get(i);
                    float yPos = startY - (i * 35);
                    
                    // Alternar cores para melhor legibilidade
                    if (i % 2 == 0) {
                        font.setColor(Color.WHITE);
                    } else {
                        font.setColor(Color.LIGHT_GRAY);
                    }
                    
                    font.getData().setScale(1.2f);
                    
                    // Posição com medalhas para top 3 (sem emojis problemáticos)
                    String position;
                    if (i == 0) {
                        font.setColor(Color.GOLD);        // 1º lugar - Ouro
                        position = "1°";
                    } else if (i == 1) {
                        font.setColor(Color.LIGHT_GRAY);  // 2º lugar - Prata  
                        position = "2°";
                    } else if (i == 2) {
                        font.setColor(Color.ORANGE);      // 3º lugar - Bronze
                        position = "3°";
                    } else {
                        position = String.format("%d°", i + 1);
                    }
                    
                    // Nome do jogador (limitado a 14 caracteres)
                    String playerName = player.getPlayerName();
                    if (playerName.length() > 14) {
                        playerName = playerName.substring(0, 11) + "...";
                    }
                    
                    // Conquistas sem ícones problemáticos
                    String achievements = String.format("%d/%d", 
                        player.getUnlockedCount(), AchievementSystem.Achievement.values().length);
                    
                    // Taxa de vitória
                    float winRate = player.getTotalMatches() > 0 ? 
                        (float) player.getTotalWins() / player.getTotalMatches() * 100 : 0;
                    String winRateStr = String.format("%.1f%%", winRate);
                    
                    // Desenhar cada coluna na posição exata do cabeçalho
                    font.draw(batch, position, 60, yPos);
                    font.draw(batch, playerName, 130, yPos);
                    font.draw(batch, achievements, 280, yPos);
                    font.draw(batch, String.valueOf(player.getTotalMatches()), 420, yPos);
                    font.draw(batch, String.valueOf(player.getTotalWins()), 520, yPos);
                    font.draw(batch, String.valueOf(player.getTotalGoals()), 620, yPos);
                    font.draw(batch, winRateStr, 700, yPos);
                }
                
                font.getData().setScale(2f);
                
                // Mostrar estatísticas gerais
                float statsY = startY - (maxPlayers * 35) - 30;
                
                if (sortedPlayers.size() > maxPlayers) {
                    font.setColor(Color.GRAY);
                    font.getData().setScale(1.2f);
                    drawCenteredText("... e mais " + (sortedPlayers.size() - maxPlayers) + " jogadores cadastrados", 
                                    WORLD_WIDTH/2, statsY);
                    statsY -= 25;
                }
                
                // Estatísticas globais
                font.setColor(Color.CYAN);
                font.getData().setScale(1.4f);
                int totalPlayers = sortedPlayers.size();
                int totalMatches = sortedPlayers.stream().mapToInt(p -> p.getTotalMatches()).sum();
                int totalGoals = sortedPlayers.stream().mapToInt(p -> p.getTotalGoals()).sum();
                
                drawCenteredText("ESTATISTICAS GLOBAIS:", WORLD_WIDTH/2, statsY - 15);
                font.getData().setScale(1.2f);
                font.setColor(Color.WHITE);
                drawCenteredText(String.format("%d Jogadores | %d Partidas | %d Gols Total", 
                                totalPlayers, totalMatches, totalGoals), WORLD_WIDTH/2, statsY - 35);
                
                font.getData().setScale(2f);
            }
        } else {
            // Sistema de conquistas não disponível
            font.setColor(Color.RED);
            font.getData().setScale(2.0f);
            drawCenteredText("❌ Sistema de ranking indisponível", WORLD_WIDTH/2, WORLD_HEIGHT/2);
            font.getData().setScale(2f);
        }
        
        // Instruções na parte inferior
        font.setColor(Color.YELLOW);
        font.getData().setScale(1.5f);
        drawCenteredText("ESC - Voltar ao Menu Principal", WORLD_WIDTH/2, 40);
        font.getData().setScale(2f);
        
        batch.end();
    }
    
    private void renderGameOver() {
        // Overlay escuro
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        shapeRenderer.end();
        
        // Texto de game over
        batch.begin();
        
        font.setColor(Color.YELLOW);
        drawCenteredText("PARTIDA ENCERRADA", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 100);
        
        // Se for modo de série, mostrar vencedor da série
        if (gameMode != null && gameMode.getCurrentMode().isSeries()) {
            font.setColor(Color.GOLD);
            font.getData().setScale(2.5f);
            drawCenteredText("🏆 VENCEDOR DA SERIE 🏆", WORLD_WIDTH/2, WORLD_HEIGHT/2 + 50);
            font.getData().setScale(2f);
            
            font.setColor(Color.WHITE);
            font.getData().setScale(2.2f);
            drawCenteredText(gameMode.getSeriesWinner(), WORLD_WIDTH/2, WORLD_HEIGHT/2);
            font.getData().setScale(2f);
            
            font.setColor(Color.CYAN);
            drawCenteredText("Placar da Serie: " + gameMode.getSeriesScore(), WORLD_WIDTH/2, WORLD_HEIGHT/2 - 50);
        } else if (score != null) {
            font.setColor(Color.WHITE);
            drawCenteredText("VENCEDOR: " + score.getWinner(), WORLD_WIDTH/2, WORLD_HEIGHT/2 + 40);
        }
        
        // Mostrar recorde de maior goleada (formato: "10 a 3")
        if (biggestWinScore > 0) {
            font.setColor(Color.GOLD);
            drawCenteredText("MAIOR GOLEADA: " + biggestWinScore + " a " + biggestLoseScore, WORLD_WIDTH/2, WORLD_HEIGHT/2 - 100);
            font.setColor(Color.CYAN);
            drawCenteredText("Realizada por: " + biggestWinPlayer, WORLD_WIDTH/2, WORLD_HEIGHT/2 - 140);
        }
        
        font.setColor(Color.GREEN);
        drawCenteredText("R - REINICIAR", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 180);
        
        font.setColor(Color.YELLOW);
        drawCenteredText("ESC - MENU PRINCIPAL", WORLD_WIDTH/2, WORLD_HEIGHT/2 - 220);
        
        batch.end();
    }
    
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }
    
    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        if (font != null) font.dispose();
        if (bigFont != null) bigFont.dispose();
    }
}