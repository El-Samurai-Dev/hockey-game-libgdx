package com.airhockey.game;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class Paddle {
    
    // Constantes
    private static final float RADIUS = 25f;
    private static final float SPEED = 800f; // pixels por segundo (aumentado para mobilidade rápida)
    private static final float FRICTION = 0.92f; // Mais responsivo
    private static final float ACCELERATION = 6f; // Nova aceleração para mais impacto
    
    // Posição e movimento
    private Vector2 position;
    private Vector2 velocity;
    private Vector2 target;
    
    // Propriedades
    private Color color;
    private boolean isPlayer1;
    private boolean controlledByAI = false;
    
    // Power-ups
    private float radiusMultiplier = 1.0f;
    private float freezeTime = 0f;
    
    // Limites de movimento
    private float leftBound, rightBound;
    private float topBound, bottomBound;
    
    public Paddle(float x, float y, boolean isPlayer1) {
        this.position = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
        this.target = new Vector2(x, y);
        this.isPlayer1 = isPlayer1;
        this.color = isPlayer1 ? Color.BLUE : Color.RED; // Cor padrão
        
        // Jogador 2 (direita) é controlado por IA no single player
        this.controlledByAI = !isPlayer1;
        
        setupBounds();
    }
    
    public void setColor(Color color) {
        this.color = color;
    }
    
    private void setupBounds() {
        // Limites gerais da tela
        topBound = AirHockeyGame.WORLD_HEIGHT - RADIUS - 10;
        bottomBound = RADIUS + 10;
        
        // Limites horizontais específicos para cada jogador
        if (isPlayer1) {
            leftBound = RADIUS + 10;
            rightBound = AirHockeyGame.WORLD_WIDTH/2 - RADIUS; // Meio da tela
        } else {
            leftBound = AirHockeyGame.WORLD_WIDTH/2 + RADIUS; // Meio da tela
            rightBound = AirHockeyGame.WORLD_WIDTH - RADIUS - 10;
        }
    }
    
    public void update(float deltaTime, boolean[] keys) {
        // Atualizar tempo de congelamento
        updateFreezeTime(deltaTime);
        
        // SE ESTÁ CONGELADO, NÃO PODE SE MOVER!
        if (isFrozen()) {
            return;
        }
        
        // SE É IA, NÃO MEXER NA POSIÇÃO!
        if (controlledByAI) {
            return;
        }
        
        boolean isMoving = false;
        
        // Movimento por teclado - MUITO MAIS RESPONSIVO
        if (isPlayer1) {
            // Jogador 1 usa WASD
            if (keys[Input.Keys.W]) {
                velocity.y += SPEED * deltaTime * ACCELERATION; // Aceleração mais forte
                isMoving = true;
            }
            if (keys[Input.Keys.S]) {
                velocity.y -= SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
            if (keys[Input.Keys.A]) {
                velocity.x -= SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
            if (keys[Input.Keys.D]) {
                velocity.x += SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
        } else {
            // Jogador 2 usa setas
            if (keys[Input.Keys.UP]) {
                velocity.y += SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
            if (keys[Input.Keys.DOWN]) {
                velocity.y -= SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
            if (keys[Input.Keys.LEFT]) {
                velocity.x -= SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
            if (keys[Input.Keys.RIGHT]) {
                velocity.x += SPEED * deltaTime * ACCELERATION;
                isMoving = true;
            }
        }
        
        // Aplicar atrito apenas se não estiver sendo movimentado
        if (!isMoving) {
            velocity.scl(FRICTION);
            
            // Parar movimento muito lento
            if (velocity.len() < 10f) {
                velocity.setZero();
            }
        }
        
        // Limitar velocidade máxima
        if (velocity.len() > SPEED) {
            velocity.nor().scl(SPEED);
        }
        
        // Atualizar posição
        position.add(velocity.x * deltaTime, velocity.y * deltaTime);
        
        // Verificar limites
        checkBounds();
    }
    
    public void setTarget(float x, float y) {
        // Para controle por touch
        target.set(x, y);
        
        // Movimento suave em direção ao target
        Vector2 direction = target.cpy().sub(position);
        if (direction.len() > 5f) {
            direction.nor().scl(SPEED * 0.5f);
            velocity.add(direction.x * 0.1f, direction.y * 0.1f);
        }
    }
    
    private void checkBounds() {
        // Limites horizontais
        if (position.x < leftBound) {
            position.x = leftBound;
            velocity.x = 0;
        } else if (position.x > rightBound) {
            position.x = rightBound;
            velocity.x = 0;
        }
        
        // Limites verticais
        if (position.y < bottomBound) {
            position.y = bottomBound;
            velocity.y = 0;
        } else if (position.y > topBound) {
            position.y = topBound;
            velocity.y = 0;
        }
    }
    
    public void moveToAI(float newX, float newY) {
        // MOVIMENTO SUAVE PARA IA
        Vector2 target = new Vector2(newX, newY);
        Vector2 direction = target.sub(position);
        
        if (direction.len() > 1f) {
            // Movimento suave - move 20% da distância por frame
            position.add(direction.scl(0.2f));
        }
        
        checkBounds();
    }
    
    public void reset(float x, float y) {
        position.set(x, y);
        velocity.setZero();
        target.set(x, y);
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Sombra
        shapeRenderer.setColor(0, 0, 0, 0.3f);
        shapeRenderer.circle(position.x + 2, position.y - 2, RADIUS);
        
        // Paddle principal
        shapeRenderer.setColor(color);
        shapeRenderer.circle(position.x, position.y, RADIUS);
        
        // Borda
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(color.r * 1.5f, color.g * 1.5f, color.b * 1.5f, 1);
        shapeRenderer.circle(position.x, position.y, RADIUS);
        
        // Ponto central
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(position.x, position.y, 3);
        
        shapeRenderer.end();
    }
    
    // Getters
    public float getX() { return position.x; }
    public float getY() { return position.y; }
    public float getRadius() { return RADIUS * radiusMultiplier; }
    public Vector2 getVelocity() { return velocity; }
    public boolean isPlayer1() { return isPlayer1; }
    
    // Setters para IA
    public void setControlledByAI(boolean controlled) {
        this.controlledByAI = controlled;
    }
    
    public boolean isControlledByAI() {
        return controlledByAI;
    }
    
    // Power-up methods
    public void setRadiusMultiplier(float multiplier) {
        this.radiusMultiplier = multiplier;
    }
    
    public void freeze(float duration) {
        this.freezeTime = duration;
    }
    
    public boolean isFrozen() {
        return freezeTime > 0;
    }
    
    public void updateFreezeTime(float deltaTime) {
        if (freezeTime > 0) {
            freezeTime -= deltaTime;
            if (freezeTime < 0) freezeTime = 0;
        }
    }
}