package com.airhockey.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.Iterator;

public class ParticleSystem {
    
    private ArrayList<Particle> particles;
    private ArrayList<TrailSegment> puckTrail;
    private int maxTrailSegments = 15;
    
    public ParticleSystem() {
        particles = new ArrayList<>();
        puckTrail = new ArrayList<>();
    }
    
    // Explosão de partículas ao marcar gol
    public void createGoalExplosion(float x, float y, Color color) {
        int particleCount = 50;
        for (int i = 0; i < particleCount; i++) {
            float angle = MathUtils.random(0f, 360f);
            float speed = MathUtils.random(100f, 300f);
            float vx = MathUtils.cosDeg(angle) * speed;
            float vy = MathUtils.sinDeg(angle) * speed;
            
            // Variar cor levemente
            Color particleColor = new Color(
                Math.min(color.r + MathUtils.random(-0.2f, 0.2f), 1f),
                Math.min(color.g + MathUtils.random(-0.2f, 0.2f), 1f),
                Math.min(color.b + MathUtils.random(-0.2f, 0.2f), 1f),
                1f
            );
            
            float size = MathUtils.random(3f, 8f);
            float lifetime = MathUtils.random(0.5f, 1.5f);
            
            particles.add(new Particle(x, y, vx, vy, size, particleColor, lifetime));
        }
    }
    
    // Adicionar segmento ao rastro do puck
    public void addPuckTrail(float x, float y, float speed, Color color) {
        // Só adiciona trail se velocidade for significativa
        if (speed > 150f) {
            float alpha = Math.min(speed / 500f, 1f) * 0.6f;
            Color trailColor = new Color(color.r, color.g, color.b, alpha);
            puckTrail.add(new TrailSegment(x, y, trailColor, 0.3f));
            
            // Limitar tamanho do trail
            while (puckTrail.size() > maxTrailSegments) {
                puckTrail.remove(0);
            }
        }
    }
    
    public void update(float deltaTime) {
        // Atualizar partículas
        Iterator<Particle> particleIter = particles.iterator();
        while (particleIter.hasNext()) {
            Particle p = particleIter.next();
            p.update(deltaTime);
            if (p.isDead()) {
                particleIter.remove();
            }
        }
        
        // Atualizar trail
        Iterator<TrailSegment> trailIter = puckTrail.iterator();
        while (trailIter.hasNext()) {
            TrailSegment t = trailIter.next();
            t.update(deltaTime);
            if (t.isDead()) {
                trailIter.remove();
            }
        }
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Renderizar trail do puck primeiro (atrás)
        for (TrailSegment trail : puckTrail) {
            trail.render(shapeRenderer);
        }
        
        // Renderizar partículas
        for (Particle particle : particles) {
            particle.render(shapeRenderer);
        }
        
        shapeRenderer.end();
    }
    
    public void clearAll() {
        particles.clear();
        puckTrail.clear();
    }
    
    // Classe interna para partícula individual
    private class Particle {
        Vector2 position;
        Vector2 velocity;
        float size;
        Color color;
        float lifetime;
        float maxLifetime;
        float gravity = -300f;
        
        public Particle(float x, float y, float vx, float vy, float size, Color color, float lifetime) {
            this.position = new Vector2(x, y);
            this.velocity = new Vector2(vx, vy);
            this.size = size;
            this.color = color.cpy();
            this.lifetime = lifetime;
            this.maxLifetime = lifetime;
        }
        
        public void update(float deltaTime) {
            position.x += velocity.x * deltaTime;
            position.y += velocity.y * deltaTime;
            
            velocity.y += gravity * deltaTime; // Gravidade
            velocity.scl(0.98f); // Fricção
            
            lifetime -= deltaTime;
            
            // Fade out
            float alpha = lifetime / maxLifetime;
            color.a = alpha;
        }
        
        public void render(ShapeRenderer shapeRenderer) {
            shapeRenderer.setColor(color);
            shapeRenderer.circle(position.x, position.y, size);
        }
        
        public boolean isDead() {
            return lifetime <= 0;
        }
    }
    
    // Classe interna para segmento do trail
    private class TrailSegment {
        Vector2 position;
        Color color;
        float lifetime;
        float maxLifetime;
        float size = 10f;
        
        public TrailSegment(float x, float y, Color color, float lifetime) {
            this.position = new Vector2(x, y);
            this.color = color.cpy();
            this.lifetime = lifetime;
            this.maxLifetime = lifetime;
        }
        
        public void update(float deltaTime) {
            lifetime -= deltaTime;
            
            // Fade out
            float alpha = (lifetime / maxLifetime) * color.a;
            color.a = alpha;
            size = (lifetime / maxLifetime) * 10f;
        }
        
        public void render(ShapeRenderer shapeRenderer) {
            shapeRenderer.setColor(color);
            shapeRenderer.circle(position.x, position.y, size);
        }
        
        public boolean isDead() {
            return lifetime <= 0;
        }
    }
}
