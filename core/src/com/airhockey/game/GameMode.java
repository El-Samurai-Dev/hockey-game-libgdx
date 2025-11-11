package com.airhockey.game;

public class GameMode {
    
    public enum Mode {
        NORMAL("Partida Normal", "2 minutos, ganha quem fizer mais gols", 120f, false, false),
        BEST_OF_3("Melhor de 3", "Vence quem ganhar 2 partidas", 120f, true, false),
        BEST_OF_5("Melhor de 5", "Vence quem ganhar 3 partidas", 120f, true, false),
        SUDDEN_DEATH("Morte Súbita", "Primeiro gol vence!", 0f, false, true),
        TIME_ATTACK("Time Attack", "Máximo de gols em 1 minuto", 60f, false, false),
        SURVIVAL("Survival", "Velocidade aumenta gradualmente", 180f, false, false),
        GOLDEN_GOAL("Golden Goal", "Empate? Próximo gol decide!", 120f, false, false);
        
        private String name;
        private String description;
        private float matchDuration;
        private boolean isSeries; // É uma série de partidas
        private boolean instantWin; // Gol instantâneo vence
        
        Mode(String name, String description, float duration, boolean isSeries, boolean instantWin) {
            this.name = name;
            this.description = description;
            this.matchDuration = duration;
            this.isSeries = isSeries;
            this.instantWin = instantWin;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public float getMatchDuration() { return matchDuration; }
        public boolean isSeries() { return isSeries; }
        public boolean isInstantWin() { return instantWin; }
    }
    
    private Mode currentMode = Mode.NORMAL;
    private int player1Wins = 0;
    private int player2Wins = 0;
    private int matchesPlayed = 0;
    private float survivalSpeedIncrease = 0f;
    
    public GameMode() {
    }
    
    public void setMode(Mode mode) {
        this.currentMode = mode;
        resetSeries();
    }
    
    public void resetSeries() {
        player1Wins = 0;
        player2Wins = 0;
        matchesPlayed = 0;
        survivalSpeedIncrease = 0f;
    }
    
    public void onMatchEnd(boolean player1Won) {
        if (player1Won) {
            player1Wins++;
        } else {
            player2Wins++;
        }
        matchesPlayed++;
    }
    
    public boolean isSeriesComplete() {
        if (!currentMode.isSeries()) return false;
        
        switch (currentMode) {
            case BEST_OF_3:
                return player1Wins >= 2 || player2Wins >= 2;
            case BEST_OF_5:
                return player1Wins >= 3 || player2Wins >= 3;
            default:
                return false;
        }
    }
    
    public String getSeriesWinner() {
        if (player1Wins > player2Wins) {
            return "Jogador 1";
        } else if (player2Wins > player1Wins) {
            return "Jogador 2";
        }
        return "Empate";
    }
    
    public int getPlayer1Wins() {
        return player1Wins;
    }
    
    public int getPlayer2Wins() {
        return player2Wins;
    }
    
    public Mode getCurrentMode() {
        return currentMode;
    }
    
    public void updateSurvivalSpeed(float deltaTime) {
        if (currentMode == Mode.SURVIVAL) {
            survivalSpeedIncrease += deltaTime * 0.05f; // Aumenta 5% por segundo
        }
    }
    
    public float getSurvivalSpeedMultiplier() {
        return 1.0f + survivalSpeedIncrease;
    }
    
    public String getSeriesScore() {
        return player1Wins + " - " + player2Wins;
    }
}
