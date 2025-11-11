package com.airhockey.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class Puck {
    
    // Constantes físicas
    private static final float RADIUS = 12f;
    private static final float MAX_SPEED = 2800f;  // MUITO MAIS RÁPIDO - velocidade extrema!
    private static final float FRICTION = 0.9985f; // Menos atrito para manter velocidade alta
    private static final float WALL_ELASTICITY = 0.95f; // Mais energia nos ricochetes
    private static final float PADDLE_ELASTICITY = 1.8f; // MUITO MAIS IMPACTO nos golpes!
    private static final float MIN_SPEED = 20f;   // Mantém movimento por mais tempo
    
    // Posição e movimento
    private Vector2 position;
    private Vector2 velocity;
    private Vector2 initialPosition;
    
    // Estados
    private boolean waitingForFirstTouch = true;
    private float pulseTime = 0f;
    private float speedMultiplier = 1.0f;
    
    // Efeitos visuais
    private Color color = Color.WHITE; // Cor padrão
    
    // Power-ups
    private float radiusMultiplier = 1.0f;
    
    public Puck(float x, float y) {
        this.position = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
        this.initialPosition = new Vector2(x, y);
    }
    
    public void setColor(Color color) {
        this.color = color;
    }
    
    public void update(float deltaTime, float worldWidth, float worldHeight) {
        // Atualizar efeito de pulso quando aguardando
        pulseTime += deltaTime * 3f;
        
        // Se estiver aguardando primeiro toque, não mover
        if (waitingForFirstTouch) {
            return;
        }
        
        // Aplicar atrito
        velocity.scl(FRICTION);
        
        // Parar se muito lento
        if (velocity.len() < MIN_SPEED) {
            velocity.setZero();
        }
        
        // Limitar velocidade máxima (aplicando multiplicador)
        float maxSpeedWithMultiplier = MAX_SPEED * speedMultiplier;
        if (velocity.len() > maxSpeedWithMultiplier) {
            velocity.nor().scl(maxSpeedWithMultiplier);
        }
        
        // Atualizar posição
        position.add(velocity.x * deltaTime, velocity.y * deltaTime);
        
        // Verificar colisões com paredes
        checkWallCollisions(worldWidth, worldHeight);
    }
    
    private void checkWallCollisions(float worldWidth, float worldHeight) {
        boolean collided = false;
        
        // Parede esquerda e direita (gols são tratados no jogo principal)
        if (position.x - RADIUS <= 10) {
            position.x = 10 + RADIUS;
            velocity.x = Math.abs(velocity.x) * WALL_ELASTICITY;
            collided = true;
        } else if (position.x + RADIUS >= worldWidth - 10) {
            position.x = worldWidth - 10 - RADIUS;
            velocity.x = -Math.abs(velocity.x) * WALL_ELASTICITY;
            collided = true;
        }
        
        // Parede superior e inferior
        if (position.y - RADIUS <= 10) {
            position.y = 10 + RADIUS;
            velocity.y = Math.abs(velocity.y) * WALL_ELASTICITY;
            collided = true;
        } else if (position.y + RADIUS >= worldHeight - 10) {
            position.y = worldHeight - 10 - RADIUS;
            velocity.y = -Math.abs(velocity.y) * WALL_ELASTICITY;
            collided = true;
        }
    }
    
    public boolean checkCollisionWithPaddle(Paddle paddle) {
        float distance = position.dst(paddle.getX(), paddle.getY());
        float minDistance = RADIUS + paddle.getRadius();
        
        if (distance < minDistance && distance > 0) {
            // Se estava aguardando primeiro toque, ativar movimento
            if (waitingForFirstTouch) {
                waitingForFirstTouch = false;
            }
            
            // Calcular direção da colisão
            Vector2 direction = new Vector2(position.x - paddle.getX(), position.y - paddle.getY());
            direction.nor();
            
            // Afastar o disco do paddle
            float separation = minDistance - distance + 2;
            position.set(paddle.getX() + direction.x * (paddle.getRadius() + RADIUS + 2),
                        paddle.getY() + direction.y * (paddle.getRadius() + RADIUS + 2));
            
            // Calcular velocidade de rebote - MUITO MAIS IMPACTO!
            Vector2 paddleVel = paddle.getVelocity();
            float relativeSpeed = Math.max(paddleVel.len() * 1.5f, 150f); // Mais transferência de velocidade
            
            // Aplicar nova velocidade na direção da colisão
            velocity.set(direction.x * relativeSpeed * PADDLE_ELASTICITY,
                        direction.y * relativeSpeed * PADDLE_ELASTICITY);
            
            // Adicionar MUITO mais da velocidade do paddle para impactos poderosos
            velocity.add(paddleVel.x * 0.8f, paddleVel.y * 0.8f);
            
            // Limitar velocidade
            if (velocity.len() > MAX_SPEED) {
                velocity.nor().scl(MAX_SPEED);
            }
            return true;
        }
        return false;
    }
    
    public void reset(float x, float y) {
        position.set(x, y);
        velocity.setZero();
        waitingForFirstTouch = true;
        pulseTime = 0f;
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Sombra
        shapeRenderer.setColor(0, 0, 0, 0.3f);
        shapeRenderer.circle(position.x + 1, position.y - 1, RADIUS);
        
        // Disco principal
        if (waitingForFirstTouch) {
            // Efeito de pulso quando aguardando
            float pulse = (float)(Math.sin(pulseTime) * 0.3f + 0.7f);
            shapeRenderer.setColor(color.r * pulse, color.g * pulse, 1f, 1);
        } else {
            shapeRenderer.setColor(color);
        }
        shapeRenderer.circle(position.x, position.y, RADIUS);
        
        // Borda
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.LIGHT_GRAY);
        shapeRenderer.circle(position.x, position.y, RADIUS);
        
        // Centro
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.circle(position.x, position.y, 3);
        
        shapeRenderer.end();
    }
    
    // Getters
    public float getX() { return position.x; }
    public float getY() { return position.y; }
    public float getRadius() { return RADIUS * radiusMultiplier; }
    public Vector2 getVelocity() { return velocity; }
    public boolean isWaiting() { return waitingForFirstTouch; }
    public float getSpeed() { return velocity.len(); }
    
    // Setter para velocidade
    public void setSpeedMultiplier(float multiplier) {
        this.speedMultiplier = multiplier;
    }
    
    // Power-up methods
    public void setRadiusMultiplier(float multiplier) {
        this.radiusMultiplier = multiplier;
    }
    
    public void multiplySpeed(float factor) {
        velocity.scl(factor);
    }
}