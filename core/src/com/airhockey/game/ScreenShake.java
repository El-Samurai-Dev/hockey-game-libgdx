package com.airhockey.game;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class ScreenShake {
    
    private float shakeTime = 0f;
    private float shakeMagnitude = 0f;
    
    public void shake(float magnitude, float duration) {
        this.shakeMagnitude = magnitude;
        this.shakeTime = duration;
    }
    
    public void update(float deltaTime, OrthographicCamera camera) {
        if (shakeTime > 0) {
            // Calcular offset aleatório que decai com o tempo
            float intensity = shakeTime / 0.5f; // Normaliza para duração
            float currentMagnitude = shakeMagnitude * Math.min(intensity, 1.0f);
            float offsetX = MathUtils.random(-currentMagnitude, currentMagnitude);
            float offsetY = MathUtils.random(-currentMagnitude, currentMagnitude);
            
            // Aplicar shake mantendo a posição central base
            camera.position.x = camera.viewportWidth / 2f + offsetX;
            camera.position.y = camera.viewportHeight / 2f + offsetY;
            camera.update();
            
            // Decrementar tempo
            shakeTime -= deltaTime;
            
            // Restaurar posição central quando acabar
            if (shakeTime <= 0) {
                camera.position.x = camera.viewportWidth / 2f;
                camera.position.y = camera.viewportHeight / 2f;
                camera.update();
                shakeTime = 0;
            }
        }
    }
    
    public boolean isShaking() {
        return shakeTime > 0;
    }
}
