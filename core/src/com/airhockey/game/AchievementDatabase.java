package com.airhockey.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.HashMap;

public class AchievementDatabase {
    
    private static final String DATABASE_FILE = "achievements.csv";
    private HashMap<String, PlayerAchievements> playersData;
    
    public static class PlayerAchievements {
        private String playerName;
        private HashMap<AchievementSystem.Achievement, Boolean> achievements;
        private int totalMatches;
        private int totalWins;
        private int totalGoals;
        private long lastPlayDate;
        
        public PlayerAchievements(String playerName) {
            this.playerName = playerName;
            this.achievements = new HashMap<>();
            this.totalMatches = 0;
            this.totalWins = 0;
            this.totalGoals = 0;
            this.lastPlayDate = System.currentTimeMillis();
            
            // Inicializar todas as conquistas como não desbloqueadas
            for (AchievementSystem.Achievement achievement : AchievementSystem.Achievement.values()) {
                achievements.put(achievement, false);
            }
        }
        
        // Getters e Setters
        public String getPlayerName() { return playerName; }
        public HashMap<AchievementSystem.Achievement, Boolean> getAchievements() { return achievements; }
        public int getTotalMatches() { return totalMatches; }
        public int getTotalWins() { return totalWins; }
        public int getTotalGoals() { return totalGoals; }
        public long getLastPlayDate() { return lastPlayDate; }
        
        public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }
        public void setTotalWins(int totalWins) { this.totalWins = totalWins; }
        public void setTotalGoals(int totalGoals) { this.totalGoals = totalGoals; }
        public void setLastPlayDate(long lastPlayDate) { this.lastPlayDate = lastPlayDate; }
        
        public void unlockAchievement(AchievementSystem.Achievement achievement) {
            achievements.put(achievement, true);
        }
        
        public boolean isAchievementUnlocked(AchievementSystem.Achievement achievement) {
            return achievements.getOrDefault(achievement, false);
        }
        
        public int getUnlockedCount() {
            int count = 0;
            for (Boolean unlocked : achievements.values()) {
                if (unlocked) count++;
            }
            return count;
        }
        
        public float getCompletionPercentage() {
            return (float) getUnlockedCount() / AchievementSystem.Achievement.values().length * 100f;
        }
    }
    
    public AchievementDatabase() {
        playersData = new HashMap<>();
        loadDatabase();
    }
    
    public void loadDatabase() {
        try {
            FileHandle file = Gdx.files.local(DATABASE_FILE);
            
            if (!file.exists()) {
                System.out.println("🗃️ Banco de dados de conquistas não encontrado. Criando novo...");
                return;
            }
            
            String content = file.readString("UTF-8");
            String[] lines = content.split("\n");
            
            if (lines.length <= 1) {
                System.out.println("🗃️ Banco de dados vazio.");
                return;
            }
            
            // Primeira linha é o cabeçalho, pular
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                
                try {
                    String[] parts = line.split(",");
                    if (parts.length < 6) continue; // Dados mínimos necessários
                    
                    String playerName = parts[0].replace("\"", ""); // Remover aspas
                    int totalMatches = Integer.parseInt(parts[1]);
                    int totalWins = Integer.parseInt(parts[2]);
                    int totalGoals = Integer.parseInt(parts[3]);
                    long lastPlayDate = Long.parseLong(parts[4]);
                    
                    PlayerAchievements playerData = new PlayerAchievements(playerName);
                    playerData.setTotalMatches(totalMatches);
                    playerData.setTotalWins(totalWins);
                    playerData.setTotalGoals(totalGoals);
                    playerData.setLastPlayDate(lastPlayDate);
                    
                    // Carregar conquistas (apartir da posição 5)
                    int achievementIndex = 0;
                    for (int j = 5; j < parts.length && achievementIndex < AchievementSystem.Achievement.values().length; j++) {
                        boolean unlocked = parts[j].equals("1");
                        AchievementSystem.Achievement achievement = AchievementSystem.Achievement.values()[achievementIndex];
                        playerData.getAchievements().put(achievement, unlocked);
                        achievementIndex++;
                    }
                    
                    playersData.put(playerName, playerData);
                    System.out.println("📊 Carregado perfil: " + playerName + " (" + playerData.getUnlockedCount() + 
                                     "/" + AchievementSystem.Achievement.values().length + " conquistas)");
                    
                } catch (Exception e) {
                    System.out.println("⚠️ Erro ao processar linha do banco: " + line);
                }
            }
            
            System.out.println("✅ Banco de dados carregado com sucesso! " + playersData.size() + " jogadores encontrados.");
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao carregar banco de dados: " + e.getMessage());
        }
    }
    
    public void saveDatabase() {
        try {
            FileHandle file = Gdx.files.local(DATABASE_FILE);
            StringBuilder csv = new StringBuilder();
            
            // Cabeçalho do CSV
            csv.append("PlayerName,TotalMatches,TotalWins,TotalGoals,LastPlayDate");
            for (AchievementSystem.Achievement achievement : AchievementSystem.Achievement.values()) {
                csv.append(",").append(achievement.name());
            }
            csv.append("\n");
            
            // Dados dos jogadores
            for (PlayerAchievements playerData : playersData.values()) {
                csv.append("\"").append(playerData.getPlayerName()).append("\",");
                csv.append(playerData.getTotalMatches()).append(",");
                csv.append(playerData.getTotalWins()).append(",");
                csv.append(playerData.getTotalGoals()).append(",");
                csv.append(playerData.getLastPlayDate());
                
                // Conquistas (1 = desbloqueada, 0 = bloqueada)
                for (AchievementSystem.Achievement achievement : AchievementSystem.Achievement.values()) {
                    csv.append(",").append(playerData.isAchievementUnlocked(achievement) ? "1" : "0");
                }
                csv.append("\n");
            }
            
            file.writeString(csv.toString(), false, "UTF-8");
            System.out.println("💾 Banco de dados salvo com sucesso!");
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao salvar banco de dados: " + e.getMessage());
        }
    }
    
    public PlayerAchievements getPlayerData(String playerName) {
        PlayerAchievements data = playersData.get(playerName);
        if (data == null) {
            data = new PlayerAchievements(playerName);
            playersData.put(playerName, data);
            System.out.println("👤 Novo perfil criado para: " + playerName);
        }
        return data;
    }
    
    public void updatePlayerStats(String playerName, boolean won, int goalsScoredByPlayer) {
        PlayerAchievements data = getPlayerData(playerName);
        data.setTotalMatches(data.getTotalMatches() + 1);
        if (won) {
            data.setTotalWins(data.getTotalWins() + 1);
        }
        data.setTotalGoals(data.getTotalGoals() + goalsScoredByPlayer);
        data.setLastPlayDate(System.currentTimeMillis());
        
        System.out.println("📈 Stats atualizadas para " + playerName + 
                         " - Partidas: " + data.getTotalMatches() + 
                         ", Vitórias: " + data.getTotalWins() + 
                         ", Gols: " + data.getTotalGoals());
    }
    
    public void unlockAchievementForPlayer(String playerName, AchievementSystem.Achievement achievement) {
        PlayerAchievements data = getPlayerData(playerName);
        if (!data.isAchievementUnlocked(achievement)) {
            data.unlockAchievement(achievement);
            System.out.println("🏆 " + playerName + " desbloqueou: " + achievement.getName() + "!");
            saveDatabase(); // Salvar imediatamente quando uma conquista é desbloqueada
        }
    }
    
    public HashMap<String, PlayerAchievements> getAllPlayers() {
        return new HashMap<>(playersData);
    }
    
    public void printPlayerProfile(String playerName) {
        PlayerAchievements data = getPlayerData(playerName);
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("👤 PERFIL: " + playerName.toUpperCase());
        System.out.println("=".repeat(50));
        System.out.println("🎮 Partidas Jogadas: " + data.getTotalMatches());
        System.out.println("🏆 Vitórias: " + data.getTotalWins());
        System.out.println("⚽ Gols Marcados: " + data.getTotalGoals());
        System.out.println("🎯 Taxa de Vitória: " + String.format("%.1f%%", 
                         data.getTotalMatches() > 0 ? (float) data.getTotalWins() / data.getTotalMatches() * 100 : 0));
        System.out.println("🏅 Conquistas: " + data.getUnlockedCount() + "/" + AchievementSystem.Achievement.values().length + 
                         " (" + String.format("%.1f%%", data.getCompletionPercentage()) + ")");
        
        System.out.println("\n🏆 CONQUISTAS DESBLOQUEADAS:");
        for (AchievementSystem.Achievement achievement : AchievementSystem.Achievement.values()) {
            if (data.isAchievementUnlocked(achievement)) {
                System.out.println("✅ " + achievement.getIcon() + " " + achievement.getName() + " - " + achievement.getDescription());
            }
        }
        
        System.out.println("\n🔒 CONQUISTAS PENDENTES:");
        for (AchievementSystem.Achievement achievement : AchievementSystem.Achievement.values()) {
            if (!data.isAchievementUnlocked(achievement)) {
                System.out.println("❌ " + achievement.getIcon() + " " + achievement.getName() + " - " + achievement.getDescription());
            }
        }
        System.out.println("=".repeat(50) + "\n");
    }
    
    public void printLeaderboard() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🏆 RANKING DE JOGADORES");
        System.out.println("=".repeat(60));
        
        // Ordenar por número de conquistas desbloqueadas
        playersData.values().stream()
            .sorted((a, b) -> Integer.compare(b.getUnlockedCount(), a.getUnlockedCount()))
            .forEach(player -> {
                System.out.printf("👤 %-15s | 🏅 %2d/%2d | 🎮 %3d | 🏆 %3d | ⚽ %4d%n",
                    player.getPlayerName(),
                    player.getUnlockedCount(), AchievementSystem.Achievement.values().length,
                    player.getTotalMatches(),
                    player.getTotalWins(),
                    player.getTotalGoals()
                );
            });
        
        System.out.println("=".repeat(60) + "\n");
    }
}