package com.airhockey.game;

import java.util.ArrayList;

public class Statistics {
    
    // Estatísticas da partida atual
    private float maxPuckSpeed = 0f;
    private int totalCollisions = 0;
    private int player1Touches = 0;
    private int player2Touches = 0;
    private float player1PossessionTime = 0f;
    private float player2PossessionTime = 0f;
    private float matchDuration = 0f;
    
    // Histórico de partidas
    private ArrayList<MatchHistory> matchHistory;
    
    public Statistics() {
        matchHistory = new ArrayList<>();
    }
    
    public void resetMatchStats() {
        maxPuckSpeed = 0f;
        totalCollisions = 0;
        player1Touches = 0;
        player2Touches = 0;
        player1PossessionTime = 0f;
        player2PossessionTime = 0f;
        matchDuration = 0f;
    }
    
    public void updatePuckSpeed(float speed) {
        if (speed > maxPuckSpeed) {
            maxPuckSpeed = speed;
        }
    }
    
    public void onCollision() {
        totalCollisions++;
    }
    
    public void onPuckTouch(boolean isPlayer1) {
        if (isPlayer1) {
            player1Touches++;
        } else {
            player2Touches++;
        }
    }
    
    public void updatePossession(float deltaTime, float puckX, float worldWidth) {
        matchDuration += deltaTime;
        
        // Determinar quem tem "posse" baseado na posição do puck
        if (puckX < worldWidth / 2) {
            player1PossessionTime += deltaTime;
        } else {
            player2PossessionTime += deltaTime;
        }
    }
    
    public void saveMatchHistory(int player1Score, int player2Score, String winner, String player1Name, String player2Name) {
        MatchHistory history = new MatchHistory(
            player1Score, player2Score, winner,
            player1Name, player2Name,
            maxPuckSpeed, totalCollisions,
            player1Touches, player2Touches,
            player1PossessionTime, player2PossessionTime,
            matchDuration
        );
        matchHistory.add(history);
        
        // Limitar histórico a últimas 20 partidas
        if (matchHistory.size() > 20) {
            matchHistory.remove(0);
        }
    }
    
    // Getters
    public float getMaxPuckSpeed() { return maxPuckSpeed; }
    public int getTotalCollisions() { return totalCollisions; }
    public int getPlayer1Touches() { return player1Touches; }
    public int getPlayer2Touches() { return player2Touches; }
    public float getPlayer1PossessionTime() { return player1PossessionTime; }
    public float getPlayer2PossessionTime() { return player2PossessionTime; }
    public float getMatchDuration() { return matchDuration; }
    
    public float getPlayer1PossessionPercent() {
        float total = player1PossessionTime + player2PossessionTime;
        return total > 0 ? (player1PossessionTime / total) * 100f : 50f;
    }
    
    public float getPlayer2PossessionPercent() {
        float total = player1PossessionTime + player2PossessionTime;
        return total > 0 ? (player2PossessionTime / total) * 100f : 50f;
    }
    
    public ArrayList<MatchHistory> getMatchHistory() {
        return new ArrayList<>(matchHistory);
    }
    
    public int getTotalMatchesPlayed() {
        return matchHistory.size();
    }
    
    // Classe interna para histórico de partida
    public static class MatchHistory {
        public int player1Score;
        public int player2Score;
        public String winner;
        public String player1Name;
        public String player2Name;
        public float maxSpeed;
        public int collisions;
        public int player1Touches;
        public int player2Touches;
        public float player1Possession;
        public float player2Possession;
        public float duration;
        public long timestamp;
        
        public MatchHistory(int p1Score, int p2Score, String winner, 
                          String p1Name, String p2Name,
                          float maxSpeed, int collisions,
                          int p1Touches, int p2Touches,
                          float p1Possession, float p2Possession,
                          float duration) {
            this.player1Score = p1Score;
            this.player2Score = p2Score;
            this.winner = winner;
            this.player1Name = p1Name;
            this.player2Name = p2Name;
            this.maxSpeed = maxSpeed;
            this.collisions = collisions;
            this.player1Touches = p1Touches;
            this.player2Touches = p2Touches;
            this.player1Possession = p1Possession;
            this.player2Possession = p2Possession;
            this.duration = duration;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getScoreLine() {
            return player1Name + " " + player1Score + " x " + player2Score + " " + player2Name;
        }
    }
}
