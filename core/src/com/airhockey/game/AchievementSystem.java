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
        PERFECT_GAME("Perfect Game", "Vença sem que o adversário toque no puck", "✨"),
        // Novas conquistas baseadas em estatísticas
        VETERAN("Veterano", "Jogue 50 partidas", "🎖️"),
        MASTER("Mestre", "Vença 100 partidas", "🥇"),
        SHARPSHOOTER("Atirador", "Marque 500 gols", "🎯"),
        UNSTOPPABLE("Imparável", "Ganhe 10 partidas seguidas", "🔥"),
        COLLECTOR("Colecionador", "Desbloqueie 75% das conquistas", "📦");
        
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
    private AchievementDatabase database;
    private String player1Name;
    private String player2Name;
    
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
        database = new AchievementDatabase();
        
        // Inicializar todos como não desbloqueados
        for (Achievement achievement : Achievement.values()) {
            unlockedAchievements.put(achievement, false);
        }
    }
    
    public void setPlayerNames(String player1Name, String player2Name) {
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        
        // Carregar conquistas já desbloqueadas do banco de dados
        loadPlayerAchievements(player1Name);
        loadPlayerAchievements(player2Name);
    }
    
    private void loadPlayerAchievements(String playerName) {
        if (playerName == null || playerName.isEmpty()) return;
        
        AchievementDatabase.PlayerAchievements playerData = database.getPlayerData(playerName);
        
        // Verificar conquistas baseadas em estatísticas
        checkStatisticsAchievements(playerData);
    }
    
    private void checkStatisticsAchievements(AchievementDatabase.PlayerAchievements playerData) {
        // Veterano - 50 partidas
        if (playerData.getTotalMatches() >= 50) {
            playerData.unlockAchievement(Achievement.VETERAN);
        }
        
        // Mestre - 100 vitórias
        if (playerData.getTotalWins() >= 100) {
            playerData.unlockAchievement(Achievement.MASTER);
        }
        
        // Atirador - 500 gols
        if (playerData.getTotalGoals() >= 500) {
            playerData.unlockAchievement(Achievement.SHARPSHOOTER);
        }
        
        // Colecionador - 75% das conquistas
        if (playerData.getCompletionPercentage() >= 75f) {
            playerData.unlockAchievement(Achievement.COLLECTOR);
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
            unlockAchievementForPlayer(scorer, Achievement.FIRST_BLOOD);
        }
        
        // Calcular déficit
        if (player1Score < player2Score) {
            maxDeficit = Math.max(maxDeficit, player2Score - player1Score);
        } else if (player2Score < player1Score) {
            maxDeficit = Math.max(maxDeficit, player1Score - player2Score);
        }
        
        maxPuckSpeed = Math.max(maxPuckSpeed, puckSpeed);
        
        // Check achievements
        if (consecutiveGoals >= 3) {
            unlockAchievementForPlayer(scorer, Achievement.HAT_TRICK);
        }
        
        if (puckSpeed > 600f) {
            unlockAchievementForPlayer(scorer, Achievement.SPEED_DEMON);
        }
        
        if (timeRemaining <= 5f) {
            unlockAchievementForPlayer(scorer, Achievement.LAST_SECOND);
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
        String winnerName = player1Won ? player1Name : player2Name;
        
        // Clean Sheet
        if (player1Won && player2Score == 0 && cleanSheetActive) {
            unlockAchievementForPlayer(player1Name, Achievement.CLEAN_SHEET);
        }
        
        // Shutout 5-0
        if (player1Won && player1Score >= 5 && player2Score == 0) {
            unlockAchievementForPlayer(player1Name, Achievement.SHUTOUT);
        }
        
        // Close Call
        if (scoreDiff == 1) {
            unlockAchievementForPlayer(winnerName, Achievement.CLOSE_CALL);
        }
        
        // Domination
        if (scoreDiff >= 5) {
            unlockAchievementForPlayer(winnerName, Achievement.DOMINATION);
        }
        
        // Comeback King
        if (player1Won && maxDeficit >= 3) {
            unlockAchievementForPlayer(player1Name, Achievement.COMEBACK_KING);
        }
        
        // Perfect Game
        if (player1Won && opponentTouches == 0) {
            unlockAchievementForPlayer(player1Name, Achievement.PERFECT_GAME);
        }
        
        // Atualizar estatísticas no banco de dados
        if (database != null) {
            database.updatePlayerStats(player1Name, player1Won, player1Score);
            database.updatePlayerStats(player2Name, !player1Won, player2Score);
            
            // Verificar conquistas baseadas em estatísticas após atualização
            checkStatisticsAchievements(database.getPlayerData(player1Name));
            checkStatisticsAchievements(database.getPlayerData(player2Name));
            
            // Salvar banco de dados
            database.saveDatabase();
            
            // Imprimir perfis dos jogadores (apenas no console)
            System.out.println("\n📊 PERFIS DOS JOGADORES APÓS PARTIDA:");
            database.printPlayerProfile(player1Name);
            database.printPlayerProfile(player2Name);
        }
    }
    
    private void unlockAchievement(Achievement achievement) {
        if (!unlockedAchievements.get(achievement)) {
            unlockedAchievements.put(achievement, true);
            justUnlocked.add(achievement);
            System.out.println("🏆 CONQUISTA DESBLOQUEADA: " + achievement.getIcon() + " " + achievement.getName());
        }
    }
    
    private void unlockAchievementForPlayer(String playerName, Achievement achievement) {
        if (playerName == null || playerName.isEmpty()) return;
        
        // Desbloquear na sessão atual
        if (!unlockedAchievements.get(achievement)) {
            unlockedAchievements.put(achievement, true);
            justUnlocked.add(achievement);
        }
        
        // Salvar no banco de dados
        if (database != null) {
            database.unlockAchievementForPlayer(playerName, achievement);
        }
    }
    
    public void printLeaderboard() {
        if (database != null) {
            database.printLeaderboard();
        }
    }
    
    public HashMap<String, AchievementDatabase.PlayerAchievements> getAllPlayersData() {
        if (database != null) {
            return database.getAllPlayers();
        }
        return new HashMap<>();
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
