package com.airhockey.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Interpolation;
import java.util.ArrayList;
import java.util.Iterator;

public class AchievementNotificationRenderer {
    
    public static class NotificationData {
        public AchievementSystem.Achievement achievement;
        public float timeRemaining;
        public float totalTime;
        public float yOffset;
        public boolean isEntering;
        public boolean isExiting;
        
        public NotificationData(AchievementSystem.Achievement achievement) {
            this.achievement = achievement;
            this.totalTime = 4.5f; // 4.5 segundos por conquista
            this.timeRemaining = totalTime;
            this.yOffset = 0f;
            this.isEntering = true;
            this.isExiting = false;
        }
        
        public float getAlpha() {
            if (isEntering) {
                // Fade in suave nos primeiros 0.5 segundos
                float enterProgress = Math.min(1f, (totalTime - timeRemaining) / 0.5f);
                return Interpolation.fade.apply(enterProgress) * 0.85f; // 85% máximo de transparência
            } else if (isExiting) {
                // Fade out suave nos últimos 1.0 segundos
                float exitProgress = Math.min(1f, (1.0f - timeRemaining) / 1.0f);
                return Interpolation.fade.apply(1f - exitProgress) * 0.85f;
            } else {
                // Visível com 85% de opacidade
                return 0.85f;
            }
        }
        
        public float getScale() {
            if (isEntering) {
                // Escala cresce suavemente
                float enterProgress = Math.min(1f, (totalTime - timeRemaining) / 0.3f);
                return Interpolation.swingOut.apply(0.5f + enterProgress * 0.5f);
            }
            return 1.0f;
        }
        
        public void update(float deltaTime) {
            timeRemaining -= deltaTime;
            
            if (isEntering && (totalTime - timeRemaining) > 0.5f) {
                isEntering = false;
            }
            
            if (!isExiting && timeRemaining <= 1.0f) {
                isExiting = true;
            }
        }
        
        public boolean shouldRemove() {
            return timeRemaining <= 0f;
        }
    }
    
    private ArrayList<NotificationData> activeNotifications;
    private GlyphLayout glyphLayout;
    private static final float NOTIFICATION_WIDTH = 450f;
    private static final float NOTIFICATION_HEIGHT = 100f;
    private static final float NOTIFICATION_SPACING = 15f;
    
    public AchievementNotificationRenderer() {
        activeNotifications = new ArrayList<>();
        glyphLayout = new GlyphLayout();
    }
    
    public void addNotification(AchievementSystem.Achievement achievement) {
        // Verificar se a conquista já está sendo exibida
        for (NotificationData notification : activeNotifications) {
            if (notification.achievement == achievement) {
                return; // Não duplicar
            }
        }
        
        NotificationData newNotification = new NotificationData(achievement);
        activeNotifications.add(newNotification);
        
        // Ajustar posições das notificações
        updateNotificationPositions();
    }
    
    private void updateNotificationPositions() {
        for (int i = 0; i < activeNotifications.size(); i++) {
            NotificationData notification = activeNotifications.get(i);
            float targetY = (NOTIFICATION_HEIGHT + NOTIFICATION_SPACING) * i;
            notification.yOffset = targetY;
        }
    }
    
    public void update(float deltaTime) {
        Iterator<NotificationData> iterator = activeNotifications.iterator();
        while (iterator.hasNext()) {
            NotificationData notification = iterator.next();
            notification.update(deltaTime);
            
            if (notification.shouldRemove()) {
                iterator.remove();
            }
        }
        
        // Atualizar posições após remoções
        if (!activeNotifications.isEmpty()) {
            updateNotificationPositions();
        }
    }
    
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font, 
                      float worldWidth, float worldHeight) {
        
        if (activeNotifications.isEmpty()) return;
        
        for (NotificationData notification : activeNotifications) {
            renderSingleNotification(batch, shapeRenderer, font, notification, worldWidth, worldHeight);
        }
    }
    
    private void renderSingleNotification(SpriteBatch batch, ShapeRenderer shapeRenderer, 
                                        BitmapFont font, NotificationData notification,
                                        float worldWidth, float worldHeight) {
        
        float alpha = notification.getAlpha();
        if (alpha <= 0f) return;
        
        float scale = notification.getScale();
        
        // Posição da notificação (centralizada abaixo do cronômetro)
        float x = (worldWidth - NOTIFICATION_WIDTH * scale) / 2f;
        float y = worldHeight - 200f - notification.yOffset; // Abaixo do cronômetro
        
        // Ajustar posição baseado na escala
        float scaledWidth = NOTIFICATION_WIDTH * scale;
        float scaledHeight = NOTIFICATION_HEIGHT * scale;
        float scaledX = x + (NOTIFICATION_WIDTH - scaledWidth) / 2f;
        float scaledY = y + (NOTIFICATION_HEIGHT - scaledHeight) / 2f;
        
        // Renderizar fundo com transparência melhorada
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Fundo principal com transparência muito suave
        Color bgColor = new Color(0.05f, 0.05f, 0.05f, 0.45f * alpha);
        shapeRenderer.setColor(bgColor);
        shapeRenderer.rect(scaledX, scaledY, scaledWidth, scaledHeight);
        
        // Gradiente sutil no fundo com mais transparência
        Color gradientColor = new Color(0.15f, 0.1f, 0.05f, 0.25f * alpha);
        shapeRenderer.setColor(gradientColor);
        shapeRenderer.rect(scaledX, scaledY + scaledHeight * 0.7f, scaledWidth, scaledHeight * 0.3f);
        
        shapeRenderer.end();
        
        // Borda dourada elegante com transparência
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        Color borderColor = new Color(1f, 0.8f, 0f, alpha * 0.6f);
        shapeRenderer.setColor(borderColor);
        shapeRenderer.rect(scaledX - 2, scaledY - 2, scaledWidth + 4, scaledHeight + 4);
        
        // Borda interna mais sutil e transparente
        Color innerBorderColor = new Color(1f, 1f, 0.7f, alpha * 0.4f);
        shapeRenderer.setColor(innerBorderColor);
        shapeRenderer.rect(scaledX - 1, scaledY - 1, scaledWidth + 2, scaledHeight + 2);
        
        shapeRenderer.end();
        
        // Renderizar texto
        batch.begin();
        
        // Salvar configurações da fonte
        float originalScale = font.getData().scaleX;
        Color originalColor = font.getColor().cpy();
        
        // Título "CONQUISTA DESBLOQUEADA!" mais compacto
        font.getData().setScale(1.0f * scale);
        Color titleColor = new Color(1f, 0.9f, 0.2f, alpha); // Dourado brilhante
        font.setColor(titleColor);
        
        String titleText = "CONQUISTA DESBLOQUEADA!";
        glyphLayout.setText(font, titleText);
        float titleX = scaledX + (scaledWidth - glyphLayout.width) / 2f;
        float titleY = scaledY + scaledHeight - 15f;
        font.draw(batch, titleText, titleX, titleY);
        
        // Nome da conquista mais destacado
        font.getData().setScale(1.6f * scale);
        Color nameColor = new Color(1f, 1f, 1f, alpha); // Branco puro
        font.setColor(nameColor);
        
        String nameText = notification.achievement.getName();
        glyphLayout.setText(font, nameText);
        float nameX = scaledX + (scaledWidth - glyphLayout.width) / 2f;
        float nameY = scaledY + scaledHeight - 40f;
        font.draw(batch, nameText, nameX, nameY);
        
        // Descrição mais legível
        font.getData().setScale(0.9f * scale);
        Color descColor = new Color(0.9f, 0.9f, 0.9f, alpha); // Cinza bem claro
        font.setColor(descColor);
        
        String descText = notification.achievement.getDescription();
        glyphLayout.setText(font, descText);
        float descX = scaledX + (scaledWidth - glyphLayout.width) / 2f;
        float descY = scaledY + scaledHeight - 70f;
        font.draw(batch, descText, descX, descY);
        
        // Restaurar configurações da fonte
        font.getData().setScale(originalScale);
        font.setColor(originalColor);
        
        batch.end();
        
        // Efeito de brilho nas bordas (opcional)
        if (notification.isEntering) {
            renderGlowEffect(shapeRenderer, scaledX, scaledY, scaledWidth, scaledHeight, alpha);
        }
    }
    
    private void renderGlowEffect(ShapeRenderer shapeRenderer, float x, float y, 
                                float width, float height, float alpha) {
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        
        // Múltiplas bordas com transparências diferentes para criar efeito de brilho
        for (int i = 0; i < 5; i++) {
            float glowAlpha = alpha * (0.8f - i * 0.15f);
            Color glowColor = new Color(1f, 1f, 0f, glowAlpha);
            shapeRenderer.setColor(glowColor);
            
            float offset = i * 2f;
            shapeRenderer.rect(x - offset, y - offset, width + offset * 2, height + offset * 2);
        }
        
        shapeRenderer.end();
    }
    
    public boolean hasActiveNotifications() {
        return !activeNotifications.isEmpty();
    }
    
    public int getActiveNotificationCount() {
        return activeNotifications.size();
    }
    
    public void clearAllNotifications() {
        activeNotifications.clear();
    }
}