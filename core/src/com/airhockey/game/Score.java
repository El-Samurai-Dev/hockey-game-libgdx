package com.airhockey.game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Score {
    
    private float matchDuration = 120f; // 2 minutos em segundos
    private float timeRemaining = 120f;
    private int player1Points = 0;
    private int player2Points = 0;
    private boolean gameFinished = false;
    private String winner = "";
    private String player1Name = "Jogador 1";
    private String player2Name = "Jogador 2";
    
    public void setPlayerNames(String p1Name, String p2Name) {
        this.player1Name = p1Name;
        this.player2Name = p2Name;
    }
    
    public void updateTime(float deltaTime) {
        if (!gameFinished && timeRemaining > 0) {
            timeRemaining -= deltaTime;
            if (timeRemaining <= 0) {
                timeRemaining = 0;
                checkGameEnd();
            }
        }
    }
    
    public void addPointPlayer1() {
        player1Points++;
    }
    
    public void addPointPlayer2() {
        player2Points++;
    }
    
    private void checkGameEnd() {
        gameFinished = true;
        if (player1Points > player2Points) {
            winner = player1Name;
        } else if (player2Points > player1Points) {
            winner = player2Name;
        } else {
            winner = "EMPATE";
        }
    }
    
    public void reset() {
        player1Points = 0;
        player2Points = 0;
        gameFinished = false;
        winner = "";
        timeRemaining = matchDuration;
    }
    
    public void render(SpriteBatch batch, float worldWidth, float worldHeight) {
        // Renderização será implementada posteriormente com BitmapFont
        // Por enquanto, apenas a lógica dos pontos
    }
    
    // Getters
    public int getPlayer1Points() { return player1Points; }
    public int getPlayer2Points() { return player2Points; }
    public boolean isGameFinished() { return gameFinished; }
    public String getWinner() { return winner; }
    public float getTimeRemaining() { return timeRemaining; }
    public int getMinutesRemaining() { return (int)(timeRemaining / 60); }
    public int getSecondsRemaining() { return (int)(timeRemaining % 60); }
    public int getScoreDifference() { 
        return Math.abs(player1Points - player2Points); 
    }
    
    // Setters
    public void setMatchDuration(float seconds) { 
        this.matchDuration = Math.max(30f, Math.min(600f, seconds)); 
        this.timeRemaining = this.matchDuration;
    }
}