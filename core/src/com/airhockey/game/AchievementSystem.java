package com.airhockey.game;

import java.util.ArrayList;
import java.util.HashMap;

public class AchievementSystem {
    
    public enum Achievement {
        HAT_TRICK("Hat-Trick", "Marque 3 gols seguidos", "🎩"),
        CLEAN_SHEET("Clean Sheet", "Vença sem levar gols", "🛡️"),
        COMEBACK_KING("Comeback King", "Vire uma partida perdendo por 3+", "👑"),
        SPEED_DEMON("Speed Demon", "Marque gol com velocidade máxima", "⚡"),
        FIRST_BLOOD("First Blood", "Marque o primeiro gol da partida", "🩸"),
        SHUTOUT("Shutout 5-0", "Vença por 5 a 0", "🚫"),
        CLOSE_CALL("Close Call", "Vença por apenas 1 gol de diferença", "😅"),
        DOMINATION("Dominação Total", "Vença por 5+ gols de diferença", "💪"),
        LAST_SECOND("Last Second Winner", "Marque gol nos últimos 5 segundos", "⏰"),
        PERFECT_GAME("Perfect Game", "Vença sem que o adversário toque no puck", "✨");
        
        private String name;
        private String description;
        private String icon;
        
        Achievement(String name, String description, String icon) {
            this.name = name;
            this.description = description;
            this.icon = icon;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getIcon() { return icon; }
    }
    
    private HashMap<Achievement, Boolean> unlockedAchievements;
    private ArrayList<Achievement> justUnlocked;
    
    // Tracking stats
    private int consecutiveGoals = 0;
    private String lastScorer = "";
    private int maxDeficit = 0; // Maior desvantagem que teve
    private boolean cleanSheetActive = true;
    private float maxPuckSpeed = 0;
    private boolean firstBloodTaken = false;
    private int opponentTouches = 0;
    
    public AchievementSystem() {
        unlockedAchievements = new HashMap<>();
        justUnlocked = new ArrayList<>();
        
        // Inicializar todos como não desbloqueados
        for (Achievement achievement : Achievement.values()) {
            unlockedAchievements.put(achievement, false);
        }
    }
    
    public void resetMatchStats() {
        consecutiveGoals = 0;
        lastScorer = "";
        maxDeficit = 0;
        cleanSheetActive = true;
        maxPuckSpeed = 0;
        firstBloodTaken = false;
        opponentTouches = 0;
        justUnlocked.clear();
    }
    
    public void onGoalScored(String scorer, int player1Score, int player2Score, float puckSpeed, float timeRemaining) {
        // Tracking
        if (scorer.equals(lastScorer)) {
            consecutiveGoals++;
        } else {
            consecutiveGoals = 1;
            lastScorer = scorer;
        }
        
        if (!firstBloodTaken) {
            firstBloodTaken = true;
            unlockAchievement(Achievement.FIRST_BLOOD);
        }
        
        // Calcular déficit
        int deficit = Math.abs(player1Score - player2Score);
        if (player1Score < player2Score) {
            maxDeficit = Math.max(maxDeficit, player2Score - player1Score);
        } else if (player2Score < player1Score) {
            maxDeficit = Math.max(maxDeficit, player1Score - player2Score);
        }
        
        maxPuckSpeed = Math.max(maxPuckSpeed, puckSpeed);
        
        // Check achievements
        if (consecutiveGoals >= 3) {
            unlockAchievement(Achievement.HAT_TRICK);
        }
        
        if (puckSpeed > 600f) {
            unlockAchievement(Achievement.SPEED_DEMON);
        }
        
        if (timeRemaining <= 5f) {
            unlockAchievement(Achievement.LAST_SECOND);
        }
    }
    
    public void onOpponentGoal() {
        cleanSheetActive = false;
    }
    
    public void onOpponentTouchedPuck() {
        opponentTouches++;
    }
    
    public void onMatchEnd(int player1Score, int player2Score, boolean player1Won) {
        int scoreDiff = Math.abs(player1Score - player2Score);
        
        // Clean Sheet
        if (player1Won && player2Score == 0 && cleanSheetActive) {
            unlockAchievement(Achievement.CLEAN_SHEET);
        }
        
        // Shutout 5-0
        if (player1Won && player1Score >= 5 && player2Score == 0) {
            unlockAchievement(Achievement.SHUTOUT);
        }
        
        // Close Call
        if (scoreDiff == 1) {
            unlockAchievement(Achievement.CLOSE_CALL);
        }
        
        // Domination
        if (scoreDiff >= 5) {
            unlockAchievement(Achievement.DOMINATION);
        }
        
        // Comeback King
        if (player1Won && maxDeficit >= 3) {
            unlockAchievement(Achievement.COMEBACK_KING);
        }
        
        // Perfect Game
        if (player1Won && opponentTouches == 0) {
            unlockAchievement(Achievement.PERFECT_GAME);
        }
    }
    
    private void unlockAchievement(Achievement achievement) {
        if (!unlockedAchievements.get(achievement)) {
            unlockedAchievements.put(achievement, true);
            justUnlocked.add(achievement);
            System.out.println("🏆 CONQUISTA DESBLOQUEADA: " + achievement.getIcon() + " " + achievement.getName());
        }
    }
    
    public ArrayList<Achievement> getJustUnlocked() {
        return new ArrayList<>(justUnlocked);
    }
    
    public void clearJustUnlocked() {
        justUnlocked.clear();
    }
    
    public boolean isUnlocked(Achievement achievement) {
        return unlockedAchievements.get(achievement);
    }
    
    public int getTotalUnlocked() {
        int count = 0;
        for (Boolean unlocked : unlockedAchievements.values()) {
            if (unlocked) count++;
        }
        return count;
    }
    
    public int getTotalAchievements() {
        return Achievement.values().length;
    }
    
    public HashMap<Achievement, Boolean> getAllAchievements() {
        return new HashMap<>(unlockedAchievements);
    }
}
