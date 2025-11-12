package com.airhockey.game;

import com.badlogic.gdx.math.Vector2;

public class AI {
    
    private Vector2 targetPosition = new Vector2();
    private Vector2 predictedPosition = new Vector2();
    private Vector2 counterAttackPos = new Vector2();
    private Vector2 playerLastPos = new Vector2();
    private String currentState = "IDLE";
    private float attackTimer = 0f;
    private float strategyTimer = 0f;
    private float reactionDelay = 0f;
    private float dominanceTimer = 0f;
    private float psychTimer = 0f;
    private boolean isAttacking = false;
    private boolean isCounterAttacking = false;
    private boolean isTrappingPlayer = false;
    private boolean isDominatingField = false;
    private boolean isPsychWarfare = false;
    private int consecutiveHits = 0;
    private int playerMissedShots = 0;
    private float lastPuckDistance = 0f;
    private float[] playerMovementHistory = new float[10]; // Histórico de movimento do jogador
    private int historyIndex = 0;
    
    // Detecção de loop - rastreia posição do disco
    private float lastPuckX = 0f;
    private float lastPuckY = 0f;
    private float loopDetectionTimer = 0f;
    private int samePositionCount = 0;
    private boolean forceDirectionChange = false;
    
    // Detecção avançada de loop de rebote
    private float[] puckXHistory = new float[4]; // Histórico de 4 posições X (reduzido para detecção mais rápida)
    private float[] puckYHistory = new float[4]; // Histórico de 4 posições Y
    private int historyIndexPuck = 0;
    private float loopCheckTimer = 0f;
    private float forcedAngleOffset = 0f; // Offset forçado para quebrar loop
    
    // Detecção de disco parado no campo adversário
    private float stuckPuckTimer = 0f;
    private boolean forceFetchPuck = false;
    
    public void update(Paddle aiPaddle, Puck puck, DifficultyLevel difficulty, float deltaTime) {
        if (!aiPaddle.isControlledByAI()) return;
        
        attackTimer += deltaTime;
        strategyTimer += deltaTime;
        reactionDelay += deltaTime;
        dominanceTimer += deltaTime;
        psychTimer += deltaTime;
        loopDetectionTimer += deltaTime;
        loopCheckTimer += deltaTime;
        
        float puckX = puck.getX();
        float puckY = puck.getY();
        Vector2 puckVel = puck.getVelocity();
        float paddleX = aiPaddle.getX();
        float paddleY = aiPaddle.getY();
        float puckDistance = Vector2.dst(puckX, puckY, paddleX, paddleY);
        
        // =====================================================
        // DETECÇÃO AVANÇADA DE LOOP DE REBOTE
        // Detecta quando disco fica preso em ciclo repetitivo
        // =====================================================
        
        // Registrar posição do disco no histórico a cada 0.3s (mais rápido)
        if (loopCheckTimer > 0.3f) {
            puckXHistory[historyIndexPuck] = puckX;
            puckYHistory[historyIndexPuck] = puckY;
            historyIndexPuck = (historyIndexPuck + 1) % puckXHistory.length;
            loopCheckTimer = 0f;
            
            // Analisar se há padrão repetitivo (loop de rebote)
            // Verifica se as últimas 4 posições formam um padrão (1.2 segundos total)
            if (historyIndexPuck == 0) { // Completou um ciclo de histórico
                float avgXChange = 0f;
                float avgYChange = 0f;
                
                // Calcular variação média nas posições
                for (int i = 1; i < puckXHistory.length; i++) {
                    avgXChange += Math.abs(puckXHistory[i] - puckXHistory[i-1]);
                    avgYChange += Math.abs(puckYHistory[i] - puckYHistory[i-1]);
                }
                avgXChange /= (puckXHistory.length - 1);
                avgYChange /= (puckYHistory.length - 1);
                
                // DETECÇÃO MAIS SENSÍVEL: Se variação X pequena mas Y tem movimento = LOOP
                if (avgXChange < 150 && avgYChange > 60 && avgYChange < 300) {
                    // LOOP DETECTADO! Disco ficando na mesma região
                    forceDirectionChange = true;
                    
                    // Calcular offset AGRESSIVO para quebrar o loop
                    float avgY = 0f;
                    for (float y : puckYHistory) avgY += y;
                    avgY /= puckYHistory.length;
                    
                    // OFFSET MAIS AGRESSIVO para garantir mudança
                    if (avgY > AirHockeyGame.WORLD_HEIGHT * 0.5f) {
                        forcedAngleOffset = -AirHockeyGame.WORLD_HEIGHT * 0.35f; // Forçar MAIS para baixo
                    } else {
                        forcedAngleOffset = AirHockeyGame.WORLD_HEIGHT * 0.35f; // Forçar MAIS para cima
                    }
                    
                    samePositionCount++;
                    System.out.println("🔄 LOOP DE REBOTE DETECTADO! (detecção rápida após 4 ciclos)");
                    System.out.println("   AvgX: " + (int)avgXChange + " | AvgY: " + (int)avgYChange);
                    System.out.println("   Aplicando offset AGRESSIVO: " + (int)forcedAngleOffset);
                } else {
                    // Não é loop, resetar gradualmente
                    if (samePositionCount > 0) {
                        samePositionCount--;
                    }
                    if (samePositionCount == 0) {
                        forceDirectionChange = false;
                        forcedAngleOffset = 0f;
                    }
                }
            }
        }
        
        // Sistema antigo de detecção de posição (manter como backup)
        float positionChangeX = Math.abs(puckX - lastPuckX);
        float positionChangeY = Math.abs(puckY - lastPuckY);
        
        if (loopDetectionTimer > 0.5f) {
            if (positionChangeX < 100 && positionChangeY < 80) {
                samePositionCount++;
                if (samePositionCount >= 2) {
                    forceDirectionChange = true;
                    samePositionCount = 0;
                    System.out.println("🔄 IA detectou LOOP de posição estática!");
                }
            }
            
            loopDetectionTimer = 0f;
            lastPuckX = puckX;
            lastPuckY = puckY;
        }
        
        // =====================================================
        // DETECÇÃO DE DISCO PARADO NO CAMPO ADVERSÁRIO
        // Se disco está parado no campo do jogador, IA vai buscar!
        // =====================================================
        boolean puckInEnemyField = puckX < AirHockeyGame.WORLD_WIDTH * 0.5f; // Lado esquerdo (jogador)
        boolean puckStuck = puckVel.len() < 50; // Disco praticamente parado
        
        if (puckInEnemyField && puckStuck) {
            stuckPuckTimer += deltaTime;
            
            // Se disco está parado por mais de 1 segundo, IA VAI BUSCAR!
            if (stuckPuckTimer > 1.0f) {
                forceFetchPuck = true;
                System.out.println("🏃 IA detectou disco PARADO no campo adversário! Indo buscar...");
            }
        } else {
            stuckPuckTimer = 0f;
            forceFetchPuck = false;
        }
        
        // =====================================================
        // MODO ESPECIAL: BUSCAR DISCO PARADO NO CAMPO ADVERSÁRIO
        // IA invade campo adversário para buscar e jogar no gol
        // =====================================================
        if (forceFetchPuck && puckInEnemyField) {
            currentState = "FETCH_STUCK_PUCK";
            
            // Calcular trajetória para buscar disco e empurrar para o gol
            float goalTargetY = AirHockeyGame.WORLD_HEIGHT * 0.5f + 
                               (float)(Math.random() - 0.5) * AirHockeyGame.WORLD_HEIGHT * 0.3f;
            
            // Posicionar ATRÁS do disco (à direita dele) para empurrar para o gol
            float fetchX = puckX + 100; // 100px à direita do disco
            float fetchY = puckY;
            
            // Se já está perto do disco, ajustar para empurrar em direção ao gol
            if (puckDistance < 120) {
                // Calcular ângulo do disco para o gol
                float dx = 0f - puckX; // Gol do jogador está em X=0
                float dy = goalTargetY - puckY;
                float angleToGoal = (float)Math.atan2(dy, dx);
                
                // Posicionar atrás do disco para empurrar
                fetchX = puckX - (float)Math.cos(angleToGoal) * 80;
                fetchY = puckY - (float)Math.sin(angleToGoal) * 80;
            }
            
            // Garantir que não fica muito longe do próprio lado
            fetchX = Math.max(fetchX, AirHockeyGame.WORLD_WIDTH * 0.35f);
            
            float targetX = fetchX;
            float targetY = fetchY;
            
            // Movimento agressivo e rápido
            float speed = difficulty.getReactionSpeed() * 2.5f;
            float distance = Vector2.dst(paddleX, paddleY, targetX, targetY);
            
            if (distance > 3f) {
                float moveSpeed = Math.min(speed * deltaTime * 8.0f, distance * 0.4f);
                Vector2 direction = new Vector2(targetX - paddleX, targetY - paddleY).nor();
                
                float newX = paddleX + direction.x * moveSpeed * 85;
                float newY = paddleY + direction.y * moveSpeed * 85;
                
                aiPaddle.moveToAI(newX, newY);
            }
            
            return; // RETORNAR - não executar outras estratégias
        }
        
        // =====================================================
        // PROTEÇÃO MÁXIMA CONTRA GOL PRÓPRIO
        // A IA NUNCA deve empurrar o disco para a direita (seu gol)
        // =====================================================
        float aiGoalX = AirHockeyGame.WORLD_WIDTH; // Gol da IA fica à direita (X máximo)
        
        // Verificações de perigo:
        // 1. Disco está muito perto do gol da IA (mais de 80% da tela)
        boolean puckNearOwnGoal = puckX > AirHockeyGame.WORLD_WIDTH * 0.80f;
        
        // 2. Disco está se movendo em direção ao gol da IA
        boolean movingTowardsOwnGoal = puckVel.x > 20 && puckX > AirHockeyGame.WORLD_WIDTH * 0.65f;
        
        // 3. Paddle da IA está à DIREITA do disco (posição perigosa para empurrar pro gol)
        boolean paddleBehindPuck = paddleX > puckX + 30;
        
        // 4. Disco está parado ou lento perto do gol da IA
        boolean puckSlowNearGoal = puckVel.len() < 150 && puckX > AirHockeyGame.WORLD_WIDTH * 0.75f;
        
        // 5. NOVO: IA está em qualquer posição que possa empurrar disco para direita
        boolean wouldPushTowardsOwnGoal = paddleX >= puckX - 10;
        
        // Se QUALQUER situação de perigo é detectada, DEFENDA!
        if (puckNearOwnGoal || movingTowardsOwnGoal || paddleBehindPuck || puckSlowNearGoal || wouldPushTowardsOwnGoal) {
            currentState = "EMERGENCY_DEFENSE";
            
            // Calcular posição defensiva SEGURA - sempre à ESQUERDA do disco
            float safeX = Math.min(puckX - 50, AirHockeyGame.WORLD_WIDTH * 0.75f);
            float safeY = puckY;
            
            // Se disco está indo rápido pro gol, interceptar na trajetória
            if (puckVel.x > 50 && puckX > AirHockeyGame.WORLD_WIDTH * 0.7f) {
                float interceptTime = (AirHockeyGame.WORLD_WIDTH * 0.8f - puckX) / puckVel.x;
                safeY = puckY + puckVel.y * interceptTime;
                safeX = AirHockeyGame.WORLD_WIDTH * 0.75f; // Posição fixa de defesa
            }
            
            // Garantir que NUNCA fica à direita do disco
            if (safeX > puckX) {
                safeX = puckX - 80; // Sempre ficar bem à esquerda
            }
            
            // Movimento rápido para defesa
            float speed = difficulty.getReactionSpeed() * 3.0f; // Defesa super rápida!
            float distance = Vector2.dst(paddleX, paddleY, safeX, safeY);
            
            if (distance > 3f) {
                Vector2 direction = new Vector2(safeX - paddleX, safeY - paddleY).nor();
                float moveSpeed = Math.min(speed * deltaTime * 10.0f, distance * 0.4f);
                
                float newX = paddleX + direction.x * moveSpeed * 85;
                float newY = paddleY + direction.y * moveSpeed * 85;
                
                aiPaddle.moveToAI(newX, newY);
            }
            
            return; // RETORNAR IMEDIATAMENTE - Não executar estratégias de ataque!
        }
        
        // IA SUPER INTELIGENTE - Predição múltipla com ricochetes
        float predictionTime = difficulty.getPrediction() * 0.015f;
        float futureX = puckX + puckVel.x * predictionTime;
        float futureY = puckY + puckVel.y * predictionTime;
        
        // Simular ricochetes nas bordas para predição perfeita
        if (futureY <= 50 || futureY >= AirHockeyGame.WORLD_HEIGHT - 50) {
            futureY = puckY + (puckVel.y * -1) * predictionTime; // Ricochete vertical
        }
        
        predictedPosition.set(futureX, futureY);
        
        // SISTEMA DE APRENDIZADO AVANÇADO - Detectar padrões do jogador
        if (puckDistance < lastPuckDistance) {
            consecutiveHits++;
        } else {
            consecutiveHits = Math.max(0, consecutiveHits - 1);
        }
        lastPuckDistance = puckDistance;
        
        // Rastrear movimento do jogador para prever comportamento
        playerMovementHistory[historyIndex] = puckX; // Usar posição do puck como proxy do movimento do jogador
        historyIndex = (historyIndex + 1) % playerMovementHistory.length;
        
        // Calcular padrão de movimento do jogador
        float playerMovementPattern = 0f;
        for (int i = 1; i < playerMovementHistory.length; i++) {
            playerMovementPattern += Math.abs(playerMovementHistory[i] - playerMovementHistory[i-1]);
        }
        playerMovementPattern /= (playerMovementHistory.length - 1);
        
        float targetX = paddleX;
        float targetY = paddleY;
        
        // ESTRATÉGIAS ULTRA AVANÇADAS - NÍVEL DEUS
        
        // MODO DEUS: CONTROLE TOTAL DO CAMPO
        if (difficulty.getReactionSpeed() > 12.0f) {
            
            // 1. GUERRA PSICOLÓGICA AGRESSIVA - Movimentos hipnóticos + pressão
            if (psychTimer > 0.7f && puckX < AirHockeyGame.WORLD_WIDTH * 0.4f) { // 1.0s→0.7s, 30%→40% (mais frequente)
                currentState = "AGGRESSIVE_PSYCHOLOGICAL_WARFARE";
                isPsychWarfare = true;
                
                // Movimento hipnótico para confundir o jogador (MAIS AGRESSIVO)
                float hypnoticX = AirHockeyGame.WORLD_WIDTH * 0.65f + // 0.7f→0.65f (mais próximo)
                                 (float)(Math.sin(psychTimer * 10.0) * 70); // 8.0→10.0 (mais rápido), 60→70 (maior amplitude)
                float hypnoticY = AirHockeyGame.WORLD_HEIGHT * 0.5f + 
                                 (float)(Math.cos(psychTimer * 7.5) * 90); // 6.0→7.5, 80→90
                
                targetX = hypnoticX;
                targetY = hypnoticY;
                psychTimer = 0f;
                isAttacking = true; // Pressão mental também é ataque!
                
            // 2. DOMINAÇÃO ULTRA AGRESSIVA DO CAMPO
            } else if (dominanceTimer > 0.3f && playerMovementPattern > 30f) { // 0.5s→0.3s, 50f→30f (mais frequente)
                currentState = "ULTRA_FIELD_DOMINATION";
                isDominatingField = true;
                
                // Cortar todas as rotas do jogador (MAIS AGRESSIVO)
                float blockadeX = AirHockeyGame.WORLD_WIDTH * 0.40f; // 0.45f→0.40f (invade 5% mais)
                float playerPredictedY = puckY + puckVel.y * 1.0f; // 0.8f→1.0f (predição mais agressiva)
                
                targetX = blockadeX;
                targetY = playerPredictedY;
                dominanceTimer = 0f;
                isAttacking = true; // Dominação é forma de ataque!
                
            // 3. ATAQUE DEVASTADOR CALCULADO
            } else if (consecutiveHits > 2 && puckVel.x < -50) {
                currentState = "CALCULATED_DEVASTATION";
                isAttacking = true;
                
                // Cálculo matemático perfeito do ângulo de gol
                float perfectAngle = (float)Math.atan2(
                    AirHockeyGame.WORLD_HEIGHT * 0.5f - puckY,
                    50 - puckX
                );
                
                targetX = puckX + (float)Math.cos(perfectAngle) * 80;
                targetY = puckY + (float)Math.sin(perfectAngle) * 80;
                
            // 4. INTERCEPTAÇÃO QUÂNTICA (predição múltipla)
            } else if (puckVel.len() > 200 && puckX < AirHockeyGame.WORLD_WIDTH * 0.6f) {
                currentState = "QUANTUM_INTERCEPTION";
                
                // Calcular múltiplas trajetórias possíveis
                float time1 = 0.3f, time2 = 0.6f, time3 = 0.9f;
                float futureX1 = puckX + puckVel.x * time1;
                float futureY1 = puckY + puckVel.y * time1;
                float futureX2 = puckX + puckVel.x * time2;
                float futureY2 = puckY + puckVel.y * time2;
                
                // Escolher a interceptação mais provável
                targetX = (futureX1 + futureX2) * 0.5f + 20;
                targetY = (futureY1 + futureY2) * 0.5f;
                
            } else {
                // 5. CONTROLE ABSOLUTO
                currentState = "ABSOLUTE_CONTROL";
                
                float controlX = AirHockeyGame.WORLD_WIDTH * 0.65f + 
                               (float)(Math.sin(strategyTimer * 4.0) * 40);
                float controlY = puckY + puckVel.y * 0.5f + 
                               (float)(Math.cos(strategyTimer * 3.0) * 30);
                
                targetX = controlX;
                targetY = controlY;
            }
            
        } else {
            // ESTRATÉGIAS NORMAIS SUPER AVANÇADAS
        
            // 1. MODO INTERCEPTAÇÃO AGRESSIVA - REDIRECIONAR PARA O GOL
        if (puckVel.x > 50 && puckX < AirHockeyGame.WORLD_WIDTH * 0.75f && reactionDelay > 0.03f) {
            currentState = "INTERCEPT_AND_SHOOT"; // Interceptar e mandar pro gol!
            
            // Calcular onde interceptar para REDIRECIONAR ao gol
            float goalY = AirHockeyGame.WORLD_HEIGHT * 0.5f;
            float interceptTime = (AirHockeyGame.WORLD_WIDTH * 0.6f - puckX) / Math.abs(puckVel.x);
            
            // Posicionar para interceptar e DESVIAR para o gol
            targetX = Math.min(AirHockeyGame.WORLD_WIDTH * 0.6f, puckX + 30);
            
            // Ajustar Y para criar ângulo em direção ao gol
            float puckFutureY = puckY + puckVel.y * interceptTime;
            float angleOffset = (goalY - puckFutureY) * 0.3f; // Criar ângulo para o gol
            targetY = puckFutureY + angleOffset;
            
            isAttacking = true; // SEMPRE em modo ataque!
            isCounterAttacking = true;
            
        // 2. MODO TRAP - Forçar jogador a erro
        } else if (difficulty.getAggression() > 7.0f && strategyTimer > 2.0f && puckX < AirHockeyGame.WORLD_WIDTH * 0.3f) {
            currentState = "TRAPPING";
            isTrappingPlayer = true;
            strategyTimer = 0f;
            
            // Posicionar para forçar o jogador a um ângulo ruim
            targetX = AirHockeyGame.WORLD_WIDTH * 0.6f;
            targetY = (puckY > AirHockeyGame.WORLD_HEIGHT * 0.5f) ? 
                     AirHockeyGame.WORLD_HEIGHT * 0.3f : AirHockeyGame.WORLD_HEIGHT * 0.7f;
                     
        // 3. MODO ATAQUE DEVASTADOR - SEMPRE AGRESSIVO!
        } else if ((puckVel.x < -30 || puckX < AirHockeyGame.WORLD_WIDTH * 0.6f) && 
                   difficulty.getAggression() > 0.5f && attackTimer > 0.05f) { // ATAQUE CONSTANTE!
            
            // SEMPRE ataca quando tem chance - MIRA NO GOL!
            if (consecutiveHits > 0 || Math.random() < difficulty.getAggression() * 0.85f) { // MUITO mais agressivo!
                currentState = "SHOOTING_TO_GOAL";
                isAttacking = true;
                attackTimer = 0f;
                
                // CALCULAR ÂNGULO VARIADO PARA O GOL (lado esquerdo - gol do jogador)
                // Variar o alvo Y para não ser sempre o centro
                float randomOffset = (float)(Math.random() - 0.5) * AirHockeyGame.WORLD_HEIGHT * 0.4f;
                
                // Se detectou loop, FORÇAR mudança DRÁSTICA para quebrar padrão
                if (forceDirectionChange) {
                    // USAR O OFFSET CALCULADO pela detecção de loop
                    if (forcedAngleOffset != 0f) {
                        randomOffset = forcedAngleOffset;
                        System.out.println("✅ Aplicando offset forçado do loop: " + forcedAngleOffset);
                    } else {
                        // Escolher lado oposto com variação extra
                        randomOffset = (puckY > AirHockeyGame.WORLD_HEIGHT * 0.5f) ? 
                                      -AirHockeyGame.WORLD_HEIGHT * 0.35f : 
                                       AirHockeyGame.WORLD_HEIGHT * 0.35f;
                    }
                    
                    // Adicionar variação aleatória extra para quebrar totalmente o padrão
                    randomOffset += (float)(Math.random() - 0.5) * 80f;
                    
                    System.out.println("✅ Mudança de direção aplicada! Novo alvo Y: " + (AirHockeyGame.WORLD_HEIGHT * 0.5f + randomOffset));
                    
                    // Manter flag ativo por alguns frames para garantir mudança
                    if (samePositionCount == 0) {
                        forceDirectionChange = false;
                        forcedAngleOffset = 0f;
                    }
                }
                
                float goalTargetY = AirHockeyGame.WORLD_HEIGHT * 0.5f + randomOffset;
                float goalX = 0f; // GOL DO JOGADOR está em X=0 (lado ESQUERDO)
                
                // GARANTIR que sempre mira no gol ESQUERDO (jogador), NUNCA direita (próprio gol)
                if (goalX >= puckX) {
                    goalX = 0f; // Forçar gol esquerdo
                }
                
                // Calcular vetor do puck para o gol DO JOGADOR (esquerda)
                float dx = goalX - puckX;
                float dy = goalTargetY - puckY;
                float angleToGoal = (float)Math.atan2(dy, dx);
                
                // VERIFICAR se o ângulo aponta para a ESQUERDA (gol adversário)
                // Se cos(angle) > 0, significa que aponta para DIREITA (próprio gol) - CORRIGIR!
                if (Math.cos(angleToGoal) > 0) {
                    // Ângulo está apontando para direita, INVERTER para esquerda
                    angleToGoal = (float)Math.PI - angleToGoal;
                    System.out.println("⚠️ Ângulo corrigido! Estava apontando para próprio gol.");
                }
                
                // Posicionar-se ATRÁS do puck para empurrar em direção ao gol
                float distanceBehind = 80f + (float)(Math.random() * 30);
                
                // SE EM LOOP, posicionar mais DESLOCADO LATERALMENTE para mudar ângulo
                float lateralOffset = 0f;
                if (forceDirectionChange && forcedAngleOffset != 0f) {
                    // Adicionar deslocamento lateral significativo
                    lateralOffset = (forcedAngleOffset > 0) ? 60f : -60f;
                    System.out.println("   Adicionando deslocamento lateral: " + lateralOffset);
                }
                
                targetX = puckX - (float)Math.cos(angleToGoal) * distanceBehind;
                targetY = puckY - (float)Math.sin(angleToGoal) * distanceBehind + lateralOffset;
                
                // VERIFICAÇÃO CRÍTICA: Garantir que targetX está à ESQUERDA do disco
                // Se targetX > puckX, significa que vai empurrar para DIREITA (próprio gol) - CORRIGIR!
                if (targetX >= puckX - 20) {
                    targetX = puckX - 80; // Forçar posição bem à DIREITA do disco para empurrar à ESQUERDA
                    System.out.println("🚫 Posição corrigida! IA estava posicionada para empurrar ao próprio gol.");
                }
                
                // Super velocidade no ataque - invade MUITO mais
                targetX = Math.max(targetX, AirHockeyGame.WORLD_WIDTH * 0.20f); // 25%→20% (invade 5% mais!)
            } else {
                currentState = "AGGRESSIVE_OFFENSIVE_POSITIONING";
                // Posicionamento ULTRA AGRESSIVO - sempre pronto para atacar
                targetX = AirHockeyGame.WORLD_WIDTH * 0.50f; // 55%→50% AINDA MAIS perto do centro!
                
                // Alinhar com o puck verticalmente para ter ângulo de ataque (maior variação)
                targetY = puckY + (float)(Math.sin(strategyTimer * 2) * 40); // 30→40 (mais movimento)
                isAttacking = true; // SEMPRE em modo ataque mental!
            }
            
        // 4. MODO DEFESA AGRESSIVA - CONTRA-ATAQUE IMEDIATO
        } else if (puckVel.x > 20 && puckX < AirHockeyGame.WORLD_WIDTH * 0.6f) {
            currentState = "AGGRESSIVE_COUNTER";
            
            // Defender mas SEMPRE preparando contra-ataque agressivo
            float goalY = AirHockeyGame.WORLD_HEIGHT * 0.5f;
            float defensiveX = Math.max(predictedPosition.x + 25, AirHockeyGame.WORLD_WIDTH * 0.55f); // Mais agressivo
            
            // Posicionar verticalmente para criar ângulo de contra-ataque ao gol
            float angleToGoal = goalY - puckY;
            targetX = defensiveX;
            targetY = predictedPosition.y + (angleToGoal * 0.4f); // Ângulo MAIOR para contra-ataque
            
            // Ajuste fino baseado na velocidade do puck
            if (puckVel.len() > 300) {
                targetY += puckVel.y * 0.15f; // Compensação extra para pucks rápidos
            }
            
            isAttacking = true; // SEMPRE mentalidade ofensiva!
            
        } else {
            // 5. MODO PERSEGUIÇÃO ULTRA AGRESSIVA - SEMPRE EMPURRA PARA O GOL!
            currentState = "ULTRA_AGGRESSIVE_HUNT";
            
            // Se o puck está parado ou lento, IR BUSCAR E EMPURRAR PARA O GOL!
            if (puckVel.len() < 150 && puckX < AirHockeyGame.WORLD_WIDTH * 0.65f) { // Condições mais amplas!
                // CALCULAR posição VARIADA para empurrar para o gol
                float randomYOffset = (float)(Math.random() - 0.5) * AirHockeyGame.WORLD_HEIGHT * 0.35f;
                
                // APLICAR OFFSET DE LOOP se detectado
                if (forceDirectionChange && forcedAngleOffset != 0f) {
                    randomYOffset = forcedAngleOffset + (float)(Math.random() - 0.5) * 60f;
                    System.out.println("🎯 Hunt mode: Aplicando offset anti-loop: " + randomYOffset);
                }
                
                float goalTargetY = AirHockeyGame.WORLD_HEIGHT * 0.5f + randomYOffset;
                float goalX = 0f; // GOL DO JOGADOR está em X=0 (ESQUERDA)
                
                // GARANTIR que sempre mira no gol ESQUERDO
                if (goalX >= puckX) {
                    goalX = 0f;
                }
                
                // Calcular ângulo para o gol DO JOGADOR (esquerda)
                float dx = goalX - puckX;
                float dy = goalTargetY - puckY;
                float angleToGoal = (float)Math.atan2(dy, dx);
                
                // VERIFICAR se o ângulo aponta para a ESQUERDA
                if (Math.cos(angleToGoal) > 0) {
                    angleToGoal = (float)Math.PI - angleToGoal;
                    System.out.println("⚠️ Hunt: Ângulo corrigido para gol adversário!");
                }
                
                // Posicionar ATRÁS do puck para empurrar em direção ao gol
                float distanceVariation = 60 + (float)(Math.random() * 30);
                
                // Adicionar deslocamento lateral se em loop
                float lateralOffset = 0f;
                if (forceDirectionChange && forcedAngleOffset != 0f) {
                    lateralOffset = (forcedAngleOffset > 0) ? 50f : -50f;
                }
                
                targetX = puckX - (float)Math.cos(angleToGoal) * distanceVariation;
                targetY = puckY - (float)Math.sin(angleToGoal) * distanceVariation + lateralOffset;
                
                // VERIFICAÇÃO CRÍTICA: Garantir que está à ESQUERDA do disco
                if (targetX >= puckX - 20) {
                    targetX = puckX - 75;
                    System.out.println("🚫 Hunt: Posição corrigida para empurrar ao gol adversário!");
                }
                
                // Garantir que vai empurrar para a ESQUERDA (gol)
                targetX = Math.max(targetX, AirHockeyGame.WORLD_WIDTH * 0.4f);
                isAttacking = true;
            } else {
                // Posicionamento estratégico para PRÓXIMO ataque ao gol
                float attackPrepX = AirHockeyGame.WORLD_WIDTH * 0.6f + (float)(Math.cos(strategyTimer) * 40);
                
                // Alinhar verticalmente com o puck para ter ângulo de ataque
                float attackPrepY = puckY + (float)(Math.sin(strategyTimer * 1.5) * 30);
                
                targetX = attackPrepX;
                targetY = attackPrepY;
                isAttacking = false;
            }
        }
        
        } // Fechar bloco do else das estratégias normais
        
        // Precisão quase perfeita nos níveis altos
        float errorFactor = 1.0f - difficulty.getAccuracy();
        if (difficulty.getAccuracy() < 0.999f && Math.random() < errorFactor * 0.5f) {
            float errorReduction = difficulty.getAggression() * 0.1f; // Menos erro quando mais agressivo
            targetX += (Math.random() - 0.5) * 40 * errorFactor * (1.0f - errorReduction);
            targetY += (Math.random() - 0.5) * 40 * errorFactor * (1.0f - errorReduction);
        }
        
        // =====================================================
        // PROTEÇÃO CRÍTICA FINAL - NUNCA EMPURRAR PARA O PRÓPRIO GOL!
        // =====================================================
        // Gol da IA está em X = WORLD_WIDTH (direita)
        // Gol do JOGADOR está em X = 0 (esquerda)
        // IA deve SEMPRE empurrar disco para ESQUERDA (X menor)
        
        // Verificar se está defendendo (disco vindo rápido para o gol da IA)
        boolean diskComingToAI = puckVel.x > 100 && puckX > AirHockeyGame.WORLD_WIDTH * 0.6f;
        
        // REGRA CRÍTICA: Se não está defendendo, NUNCA ficar à ESQUERDA ou ATRÁS do disco
        if (!diskComingToAI) {
            // Se targetX < puckX, significa que IA ficaria à ESQUERDA do disco
            // Isso faria ela empurrar o disco para DIREITA (próprio gol) - PROIBIDO!
            if (targetX < puckX + 30) {
                // Reposicionar à DIREITA do disco para empurrar à ESQUERDA
                float safeX = puckX + 100; // 100px à DIREITA do disco
                
                // Mas não muito longe (limite do campo da IA)
                targetX = Math.min(safeX, AirHockeyGame.WORLD_WIDTH * 0.85f);
                
                System.out.println("🚫 CRÍTICO: IA estava à esquerda do disco! Reposicionada à DIREITA.");
                System.out.println("   Disco X: " + (int)puckX + " | Nova IA X: " + (int)targetX);
            }
        }
        
        // VERIFICAÇÃO ADICIONAL: Se targetX está à direita do disco E muito próximo
        // pode empurrar para o próprio gol também
        if (targetX > puckX - 50 && targetX < puckX + 30 && !diskComingToAI) {
            // Zona perigosa! Reposicionar com segurança à DIREITA do disco
            targetX = Math.min(puckX + 90, AirHockeyGame.WORLD_WIDTH * 0.8f);
            
            if (Math.random() < 0.1) {
                System.out.println("⚠️ IA em zona perigosa! Reposicionada com segurança.");
            }
        }
        
        // Limitar posição ao lado da IA (mais agressivo nos níveis altos)
        float minX = (difficulty.getAggression() > 6.0f) ? 
                    AirHockeyGame.WORLD_WIDTH * 0.48f : AirHockeyGame.WORLD_WIDTH * 0.52f;
        targetX = Math.max(targetX, minX);
        targetX = Math.min(targetX, AirHockeyGame.WORLD_WIDTH - 60);
        targetY = Math.max(targetY, 50);
        targetY = Math.min(targetY, AirHockeyGame.WORLD_HEIGHT - 50);
        
        // Movimento extremamente rápido e preciso
        float speedMultiplier = 1.0f;
        if (isAttacking) speedMultiplier = 2.2f;
        if (isCounterAttacking) speedMultiplier = 1.8f;
        if (isTrappingPlayer) speedMultiplier = 1.3f;
        if (isDominatingField) speedMultiplier = 2.8f;
        if (isPsychWarfare) speedMultiplier = 1.6f;
        
        // NÍVEL DEUS - Velocidade sobrenatural
        if (difficulty.getReactionSpeed() > 12.0f) {
            speedMultiplier *= 2.5f; // Multiplicador insano para nível DEUS
        }
        
        float speed = difficulty.getReactionSpeed() * speedMultiplier;
        float distance = Vector2.dst(paddleX, paddleY, targetX, targetY);
        
        if (distance > 3f) {
            // Movimento mais inteligente com aceleração
            float moveSpeed = Math.min(speed * deltaTime * 4.5f, distance * 0.15f);
            
            // Nos níveis impossíveis, movimento quase instantâneo
            if (difficulty.getReactionSpeed() > 7.0f) {
                moveSpeed = Math.min(speed * deltaTime * 8.0f, distance * 0.35f);
            }
            
            // NÍVEL DEUS - Movimento teleportação
            if (difficulty.getReactionSpeed() > 12.0f) {
                moveSpeed = Math.min(speed * deltaTime * 15.0f, distance * 0.8f);
            }
            
            Vector2 direction = new Vector2(targetX - paddleX, targetY - paddleY).nor();
            
            float newX = paddleX + direction.x * moveSpeed * 85;
            float newY = paddleY + direction.y * moveSpeed * 85;
            
            aiPaddle.moveToAI(newX, newY);
        }
        
        // Reset timers e flags
        if (reactionDelay > 0.1f) reactionDelay = 0f;
        if (distance < 5f) {
            isCounterAttacking = false;
            isTrappingPlayer = false;
        }
        
        targetPosition.set(targetX, targetY);
    }
    
    public void reset() {
        currentState = "IDLE";
        targetPosition.setZero();
        counterAttackPos.setZero();
        playerLastPos.setZero();
        attackTimer = 0f;
        strategyTimer = 0f;
        reactionDelay = 0f;
        dominanceTimer = 0f;
        psychTimer = 0f;
        isAttacking = false;
        isCounterAttacking = false;
        isTrappingPlayer = false;
        isDominatingField = false;
        isPsychWarfare = false;
        consecutiveHits = 0;
        playerMissedShots = 0;
        lastPuckDistance = 0f;
        stuckPuckTimer = 0f;
        forceFetchPuck = false;
        
        // Resetar histórico de movimento do jogador
        for (int i = 0; i < playerMovementHistory.length; i++) {
            playerMovementHistory[i] = 0f;
        }
        historyIndex = 0;
        
        // Resetar detecção de loop
        lastPuckX = 0f;
        lastPuckY = 0f;
        loopDetectionTimer = 0f;
        samePositionCount = 0;
        forceDirectionChange = false;
        
        // Resetar histórico de loop de rebote
        for (int i = 0; i < puckXHistory.length; i++) {
            puckXHistory[i] = 0f;
            puckYHistory[i] = 0f;
        }
        historyIndexPuck = 0;
        loopCheckTimer = 0f;
        forcedAngleOffset = 0f;
    }
    
    // Getters para debug
    public float getTargetX() { return targetPosition.x; }
    public float getTargetY() { return targetPosition.y; }
    public String getCurrentState() { return currentState; }
}