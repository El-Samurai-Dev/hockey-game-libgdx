package com.airhockey.game;

public enum DifficultyLevel {
    FACIL(0.6f, 200f, 0.8f, 0.5f, 70f),
    MEDIO(1.0f, 350f, 0.92f, 0.75f, 100f),
    DIFICIL(2.6f, 850f, 0.995f, 3.95f, 350f),
    EXPERT(4.5f, 1200f, 0.999f, 6.8f, 500f),
    IMPOSSIVEL(8.0f, 1800f, 0.9999f, 9.5f, 800f),
    DEUS(11.0f, 2300f, 0.99999f, 13.0f, 1100f);

    
    private final float reactionSpeed;
    private final float maxSpeed;
    private final float accuracy;
    private final float aggression; // Quão agressiva a IA é
    private final float prediction; // Capacidade de prever movimento do puck
    
    DifficultyLevel(float reactionSpeed, float maxSpeed, float accuracy, float aggression, float prediction) {
        this.reactionSpeed = reactionSpeed;
        this.maxSpeed = maxSpeed;
        this.accuracy = accuracy;
        this.aggression = aggression;
        this.prediction = prediction;
    }
    
    public float getReactionSpeed() { return reactionSpeed; }
    public float getMaxSpeed() { return maxSpeed; }
    public float getAccuracy() { return accuracy; }
    public float getAggression() { return aggression; }
    public float getPrediction() { return prediction; }
}