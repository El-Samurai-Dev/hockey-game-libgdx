package com.airhockey.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class PowerUp {
    
    public enum PowerUpType {
        SPEED_BOOST("Speed Boost", Color.YELLOW, "⚡"),
        SLOW_MOTION("Slow Motion", Color.CYAN, "🐌"),
        BIG_PADDLE("Big Paddle", Color.GREEN, "⬆️"),
        SMALL_PADDLE("Small Paddle", Color.ORANGE, "⬇️"),
        BIG_PUCK("Big Puck", Color.MAGENTA, "🔴"),
        SMALL_PUCK("Small Puck", Color.PINK, "⚪"),
        FREEZE("Freeze", Color.SKY, "❄️"),
        GOLDEN_GOAL("Golden Goal", Color.GOLD, "⭐");
        
        private String name;
        private Color color;
        private String icon;
        
        PowerUpType(String name, Color color, String icon) {
            this.name = name;
            this.color = color;
            this.icon = icon;
        }
        
        public String getName() { return name; }
        public Color getColor() { return color; }
        public String getIcon() { return icon; }
    }
    
    private PowerUpType type;
    private Vector2 position;
    private float radius = 15f;
    private float lifetime = 15f; // Tempo que fica no campo
    private float maxLifetime = 15f;
    private float rotationAngle = 0f;
    private boolean collected = false;
    
    // Efeito ativo
    private float effectDuration = 0f;
    private float maxEffectDuration = 10f; // Duração aumentada para 10 segundos
    private boolean effectActive = false;
    
    public PowerUp(PowerUpType type, float x, float y) {
        this.type = type;
        this.position = new Vector2(x, y);
    }
    
    // Variável estática para alternar spawns justos
    private static int lastSpawnSide = 0; // 0 = centro, 1 = esquerda, 2 = direita
    
    public static PowerUp createRandom(float worldWidth, float worldHeight) {
        PowerUpType[] types = PowerUpType.values();
        PowerUpType randomType = types[MathUtils.random(types.length - 1)];
        
        // Distribuição alternada e justa pelo campo
        // Alterna entre centro, lado esquerdo e lado direito
        float x, y;
        
        lastSpawnSide = (lastSpawnSide + 1) % 3;
        
        switch (lastSpawnSide) {
            case 0:
                // Centro do campo (33% chance)
                x = MathUtils.random(worldWidth * 0.42f, worldWidth * 0.58f);
                System.out.println("🎁 Power-up " + randomType.getIcon() + " spawn no CENTRO");
                break;
            case 1:
                // Lado esquerdo - Jogador 1 (33% chance)
                x = MathUtils.random(worldWidth * 0.15f, worldWidth * 0.42f);
                System.out.println("🎁 Power-up " + randomType.getIcon() + " spawn no lado do JOGADOR 1");
                break;
            case 2:
            default:
                // Lado direito - Jogador 2 (33% chance)
                x = MathUtils.random(worldWidth * 0.58f, worldWidth * 0.85f);
                System.out.println("🎁 Power-up " + randomType.getIcon() + " spawn no lado do JOGADOR 2");
                break;
        }
        
        // Y sempre bem distribuído
        y = MathUtils.random(worldHeight * 0.2f, worldHeight * 0.8f);
        
        return new PowerUp(randomType, x, y);
    }
    
    public void update(float deltaTime) {
        if (!collected) {
            lifetime -= deltaTime;
            rotationAngle += 180f * deltaTime; // Rotação visual
            
            // Pulsar efeito
            float pulse = (float) Math.sin(lifetime * 5) * 0.2f + 0.8f;
            radius = 15f * pulse;
        } else if (effectActive) {
            effectDuration -= deltaTime;
            if (effectDuration <= 0) {
                effectActive = false;
            }
        }
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        if (!collected) {
            // Renderizar power-up no campo
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            
            // Círculo externo pulsante
            Color outerColor = type.getColor().cpy();
            outerColor.a = 0.3f;
            shapeRenderer.setColor(outerColor);
            shapeRenderer.circle(position.x, position.y, radius * 1.5f);
            
            // Círculo principal
            shapeRenderer.setColor(type.getColor());
            shapeRenderer.circle(position.x, position.y, radius);
            
            // Núcleo branco
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.circle(position.x, position.y, radius * 0.5f);
            
            shapeRenderer.end();
        }
    }
    
    public boolean checkCollision(float x, float y, float collisionRadius) {
        if (collected) return false;
        
        float distance = Vector2.dst(position.x, position.y, x, y);
        return distance < (radius + collisionRadius);
    }
    
    public void collect() {
        collected = true;
        effectActive = true;
        
        // Duração específica por tipo
        if (type == PowerUpType.SLOW_MOTION) {
            effectDuration = 8f; // Slow Motion dura 8 segundos
        } else {
            effectDuration = maxEffectDuration; // Outros duram 10 segundos
        }
        
        System.out.println("⚡ Power-up coletado: " + type.getIcon() + " " + type.getName());
    }
    
    public boolean isExpired() {
        return !collected && lifetime <= 0;
    }
    
    public boolean isEffectActive() {
        return effectActive;
    }
    
    public float getEffectTimeRemaining() {
        return effectDuration;
    }
    
    public PowerUpType getType() {
        return type;
    }
    
    public Vector2 getPosition() {
        return position;
    }
    
    public boolean isCollected() {
        return collected;
    }
    
    // Aplicar efeito do power-up
    public void applyEffect(Puck puck, Paddle paddle1, Paddle paddle2, boolean toPlayer1) {
        System.out.println("🎯 Aplicando efeito: " + type.getName() + " para " + (toPlayer1 ? "Jogador 1" : "Jogador 2"));
        
        switch (type) {
            case SPEED_BOOST:
                // Aumenta velocidade do disco gradualmente
                Vector2 vel = puck.getVelocity();
                float currentSpeed = vel.len();
                if (currentSpeed > 50) { // Só aumenta se disco estiver em movimento
                    vel.nor().scl(currentSpeed * 1.8f); // 80% mais rápido
                    System.out.println("⚡ Speed Boost ativado! Velocidade aumentada 80%");
                } else {
                    // Se disco está parado, dá um impulso aleatório
                    float angle = (float)(Math.random() * Math.PI * 2);
                    vel.set((float)Math.cos(angle) * 300f, (float)Math.sin(angle) * 300f);
                    System.out.println("⚡ Speed Boost ativado! Disco impulsionado!");
                }
                break;
                
            case SLOW_MOTION:
                // Diminui velocidade do disco
                Vector2 velSlow = puck.getVelocity();
                velSlow.scl(0.4f); // 60% mais lento
                System.out.println("🐌 Slow Motion ativado! Velocidade reduzida 60%");
                break;
                
            case BIG_PADDLE:
                if (toPlayer1) {
                    paddle1.setRadiusMultiplier(4.0f); // DRASTICAMENTE MAIOR (400%)
                    System.out.println("⬆️ Jogador 1 ficou GIGANTE! (4x)");
                } else {
                    paddle2.setRadiusMultiplier(4.0f);
                    System.out.println("⬆️ Jogador 2 ficou GIGANTE! (4x)");
                }
                break;
                
            case SMALL_PADDLE:
                // Aplicar ao adversário
                if (toPlayer1) {
                    paddle2.setRadiusMultiplier(0.15f); // DRASTICAMENTE MENOR (15% do tamanho)
                    System.out.println("⬇️ Jogador 2 ficou MINÚSCULO! (0.15x)");
                } else {
                    paddle1.setRadiusMultiplier(0.15f);
                    System.out.println("⬇️ Jogador 1 ficou MINÚSCULO! (0.15x)");
                }
                break;
                
            case BIG_PUCK:
                puck.setRadiusMultiplier(3.5f); // DRASTICAMENTE GRANDE (350%)
                System.out.println("🔴 Disco ficou GIGANTE! (3.5x)");
                break;
                
            case SMALL_PUCK:
                puck.setRadiusMultiplier(0.2f); // DRASTICAMENTE PEQUENO (20%)
                System.out.println("⚪ Disco ficou MICROSCÓPICO! (0.2x)");
                break;
                
            case FREEZE:
                // Congelar adversário temporariamente
                if (toPlayer1) {
                    paddle2.freeze(8f); // Aumentado para 8 segundos
                    System.out.println("❄️ Jogador 2 CONGELADO por 8 segundos!");
                } else {
                    paddle1.freeze(8f);
                    System.out.println("❄️ Jogador 1 CONGELADO por 8 segundos!");
                }
                break;
                
            case GOLDEN_GOAL:
                // Próximo gol vale 2x (implementar na lógica de pontuação)
                System.out.println("⭐ GOLDEN GOAL ativado! Próximo gol vale DOBRO!");
                break;
        }
    }
    
    // Remover efeito do power-up
    public void removeEffect(Puck puck, Paddle paddle1, Paddle paddle2) {
        System.out.println("🔄 Removendo efeito: " + type.getName());
        
        switch (type) {
            case SPEED_BOOST:
                // Efeito já foi aplicado instantaneamente, não precisa remover
                System.out.println("✅ Speed Boost expirado");
                break;
                
            case SLOW_MOTION:
                // Normalizar velocidade do disco
                Vector2 vel = puck.getVelocity();
                if (vel.len() > 0) {
                    vel.nor().scl(vel.len() / 0.4f); // Reverter o multiplicador de 0.4
                }
                System.out.println("✅ Slow Motion expirado - velocidade normalizada");
                break;
                
            case BIG_PADDLE:
            case SMALL_PADDLE:
                paddle1.setRadiusMultiplier(1.0f);
                paddle2.setRadiusMultiplier(1.0f);
                System.out.println("✅ Tamanho dos paddles normalizado");
                break;
                
            case BIG_PUCK:
            case SMALL_PUCK:
                puck.setRadiusMultiplier(1.0f);
                System.out.println("✅ Tamanho do disco normalizado");
                break;
                
            case FREEZE:
                // Descongelar é feito automaticamente pelo timer do Paddle
                System.out.println("✅ Freeze expirado");
                break;
                
            case GOLDEN_GOAL:
                // Efeito de golden goal expira automaticamente
                System.out.println("✅ Golden Goal expirado");
                break;
        }
    }
}
