package com.airhockey.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;

public class SoundManager {
    
    // Sons de efeito
    private Sound goalSound;
    private Sound paddleHitSound;
    private Sound wallHitSound;
    private Sound powerUpSound;
    private Sound achievementSound;
    
    // Músicas
    private Music menuMusic;
    private Music gameMusic;
    
    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private float soundVolume = 0.7f;
    private float musicVolume = 0.5f;
    
    public SoundManager() {
        loadSounds();
    }
    
    private void loadSounds() {
        try {
            // Nota: Sons devem estar na pasta assets/sounds/
            // Por enquanto, vamos criar sons sintéticos ou usar sons básicos do sistema
            System.out.println("SoundManager: Inicializando sons...");
            
            // TODO: Adicionar arquivos de som reais quando disponíveis
            // goalSound = Gdx.audio.newSound(Gdx.files.internal("sounds/goal.wav"));
            // paddleHitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/paddle_hit.wav"));
            // wallHitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/wall_hit.wav"));
            // powerUpSound = Gdx.audio.newSound(Gdx.files.internal("sounds/powerup.wav"));
            // achievementSound = Gdx.audio.newSound(Gdx.files.internal("sounds/achievement.wav"));
            
            // menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/menu.mp3"));
            // gameMusic = Gdx.audio.newMusic(Gdx.files.internal("music/game.mp3"));
            
            System.out.println("SoundManager: Sons carregados (modo silencioso - adicionar arquivos de áudio)");
        } catch (Exception e) {
            System.err.println("Erro ao carregar sons: " + e.getMessage());
        }
    }
    
    public void playGoalSound() {
        if (!soundEnabled) return;
        
        if (goalSound != null) {
            goalSound.play(soundVolume);
            System.out.println("🔊 GOL! (som tocado)");
        } else {
            // Som procedural de gol ÉPICO (múltiplas frequências graves)
            playEpicGoalSound();
            System.out.println("🔊 GOOOOOOL! (som épico procedural)");
        }
    }
    
    // Som de gol épico com múltiplas frequências
    private void playEpicGoalSound() {
        try {
            new Thread(() -> {
                try {
                    javax.sound.sampled.AudioFormat af = new javax.sound.sampled.AudioFormat(
                        44100, 8, 1, true, false);
                    javax.sound.sampled.SourceDataLine sdl = 
                        javax.sound.sampled.AudioSystem.getSourceDataLine(af);
                    sdl.open(af);
                    sdl.start();
                    
                    int duration = 500; // Meio segundo de som épico
                    byte[] buffer = new byte[duration * 44100 / 1000];
                    
                    for (int i = 0; i < buffer.length; i++) {
                        float t = i / 44100.0f;
                        
                        // Combinar múltiplas frequências para som mais rico
                        double freq1 = 130.81; // C3 (grave)
                        double freq2 = 164.81; // E3 (terça maior)
                        double freq3 = 196.00; // G3 (quinta)
                        
                        // Envelope de amplitude (começa alto, diminui)
                        double envelope = Math.max(0, 1.0 - t / 0.5);
                        
                        // Misturar as três frequências
                        double angle1 = i / (44100.0 / freq1) * 2.0 * Math.PI;
                        double angle2 = i / (44100.0 / freq2) * 2.0 * Math.PI;
                        double angle3 = i / (44100.0 / freq3) * 2.0 * Math.PI;
                        
                        double wave = (Math.sin(angle1) * 0.5 + 
                                      Math.sin(angle2) * 0.3 + 
                                      Math.sin(angle3) * 0.2) * envelope;
                        
                        buffer[i] = (byte)(wave * 127.0 * soundVolume);
                    }
                    
                    sdl.write(buffer, 0, buffer.length);
                    sdl.drain();
                    sdl.stop();
                    sdl.close();
                } catch (Exception e) {
                    // Silenciar erros
                }
            }).start();
        } catch (Exception e) {
            // Fallback para beep simples
            playBeep(220, 200);
        }
    }
    
    // Gera um bipe simples para feedback
    private void playBeep(int frequency, int duration) {
        try {
            // Criar thread para não bloquear o jogo
            new Thread(() -> {
                try {
                    javax.sound.sampled.AudioFormat af = new javax.sound.sampled.AudioFormat(
                        44100, 8, 1, true, false);
                    javax.sound.sampled.SourceDataLine sdl = 
                        javax.sound.sampled.AudioSystem.getSourceDataLine(af);
                    sdl.open(af);
                    sdl.start();
                    
                    byte[] buffer = new byte[duration * 44100 / 1000];
                    for (int i = 0; i < buffer.length; i++) {
                        double angle = i / (44100.0 / frequency) * 2.0 * Math.PI;
                        buffer[i] = (byte)(Math.sin(angle) * 127.0 * soundVolume);
                    }
                    
                    sdl.write(buffer, 0, buffer.length);
                    sdl.drain();
                    sdl.stop();
                    sdl.close();
                } catch (Exception e) {
                    // Silenciar erros de áudio
                }
            }).start();
        } catch (Exception e) {
            // Silenciar se não conseguir gerar som
        }
    }
    
    public void playPaddleHitSound(float intensity) {
        if (soundEnabled && paddleHitSound != null) {
            float volume = Math.min(soundVolume * intensity, 1.0f);
            paddleHitSound.play(volume);
        }
    }
    
    public void playWallHitSound(float intensity) {
        if (soundEnabled && wallHitSound != null) {
            float volume = Math.min(soundVolume * intensity * 0.5f, 1.0f);
            wallHitSound.play(volume);
        }
    }
    
    public void playPowerUpSound() {
        if (!soundEnabled) return;
        
        if (powerUpSound != null) {
            powerUpSound.play(soundVolume);
        } else {
            // Som procedural de power-up (bipe agudo ascendente)
            playBeep(440, 100);
        }
        System.out.println("⚡ Power-up! (som procedural)");
    }
    
    public void playAchievementSound() {
        if (!soundEnabled) return;
        
        if (achievementSound != null) {
            achievementSound.play(soundVolume);
        } else {
            // Som procedural de conquista (bipe médio)
            playBeep(330, 150);
        }
        System.out.println("🏆 Conquista! (som procedural)");
    }
    
    public void startMenuMusic() {
        if (musicEnabled && menuMusic != null) {
            stopAllMusic();
            menuMusic.setLooping(true);
            menuMusic.setVolume(musicVolume);
            menuMusic.play();
        }
    }
    
    public void startGameMusic() {
        if (musicEnabled && gameMusic != null) {
            stopAllMusic();
            gameMusic.setLooping(true);
            gameMusic.setVolume(musicVolume);
            gameMusic.play();
        }
    }
    
    public void stopAllMusic() {
        if (menuMusic != null && menuMusic.isPlaying()) {
            menuMusic.stop();
        }
        if (gameMusic != null && gameMusic.isPlaying()) {
            gameMusic.stop();
        }
    }
    
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }
    
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) {
            stopAllMusic();
        }
    }
    
    public void setSoundVolume(float volume) {
        this.soundVolume = Math.max(0f, Math.min(1f, volume));
    }
    
    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(0f, Math.min(1f, volume));
        if (menuMusic != null && menuMusic.isPlaying()) {
            menuMusic.setVolume(this.musicVolume);
        }
        if (gameMusic != null && gameMusic.isPlaying()) {
            gameMusic.setVolume(this.musicVolume);
        }
    }
    
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    public boolean isMusicEnabled() {
        return musicEnabled;
    }
    
    public void dispose() {
        if (goalSound != null) goalSound.dispose();
        if (paddleHitSound != null) paddleHitSound.dispose();
        if (wallHitSound != null) wallHitSound.dispose();
        if (powerUpSound != null) powerUpSound.dispose();
        if (achievementSound != null) achievementSound.dispose();
        if (menuMusic != null) menuMusic.dispose();
        if (gameMusic != null) gameMusic.dispose();
    }
}
