package com.momotoff.flappybird;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

public class Balloon {
    private int x;
    private int width;
    private int balloonHeight;
    private int gap;
    private int screenHeight;
    private int speed;
    private boolean passed;
    private Bitmap streetLightBitmap;
    private Bitmap balloonBitmap;

    // Добавляем реальные размеры для коллизий
    private int balloonWidth, balloonActualHeight;
    private int streetLightWidth, streetLightHeight;

    public Balloon(int startX, int balloonHeight, int gapHeight, int screenHeight,
                   Bitmap streetLightBitmap, Bitmap balloonBitmap) {
        this.x = startX;
        this.balloonHeight = balloonHeight;
        this.gap = gapHeight;
        this.screenHeight = screenHeight;
        this.speed = 20;
        this.passed = false;
        this.streetLightBitmap = streetLightBitmap;
        this.balloonBitmap = balloonBitmap;

        // Используем реальные размеры из bitmap
        this.balloonWidth = balloonBitmap != null ? balloonBitmap.getWidth() : 0;
        this.balloonActualHeight = balloonBitmap != null ? balloonBitmap.getHeight() : 0;
        this.streetLightWidth = streetLightBitmap != null ? streetLightBitmap.getWidth() : 0;
        this.streetLightHeight = streetLightBitmap != null ? streetLightBitmap.getHeight() : 0;

        // Ширина препятствия = максимальная из двух ширин
        this.width = Math.max(balloonWidth, streetLightWidth);
    }

    public void updateBitmaps(Bitmap newStreetLight, Bitmap newBalloon) {
        this.streetLightBitmap = newStreetLight;
        this.balloonBitmap = newBalloon;

        // Обновляем размеры при смене bitmap
        this.balloonWidth = balloonBitmap != null ? balloonBitmap.getWidth() : 0;
        this.balloonActualHeight = balloonBitmap != null ? balloonBitmap.getHeight() : 0;
        this.streetLightWidth = streetLightBitmap != null ? streetLightBitmap.getWidth() : 0;
        this.streetLightHeight = streetLightBitmap != null ? streetLightBitmap.getHeight() : 0;
        this.width = Math.max(balloonWidth, streetLightWidth);
    }

    public void update() {
        x -= speed;
    }

    public void draw(Canvas canvas, boolean isNight) {
        if (balloonBitmap != null) {
            // Центрируем воздушный шар
            int balloonX = x + width/2 - balloonWidth/2;
            int balloonY = balloonHeight - balloonActualHeight;
            canvas.drawBitmap(balloonBitmap, balloonX, balloonY, null);
        }

        if (streetLightBitmap != null) {
            // Центрируем фонарный столб
            int lightX = x + width/2 - streetLightWidth/2;
            int lightY = balloonHeight + gap;
            canvas.drawBitmap(streetLightBitmap, lightX, lightY, null);
        }
    }

    public boolean collides(int birdX, int birdY, int birdRadius) {
        // Центр препятствия по X
        int centerX = x + width/2;

        // 1. Проверка столкновения с воздушным шаром
        if (balloonBitmap != null) {
            int balloonCenterX = centerX;
            int balloonCenterY = balloonHeight - balloonActualHeight/2;
            int balloonCollisionRadius = Math.min(balloonWidth, balloonActualHeight) / 2;

            // Упрощенная круговая коллизия для шара
            int dx = birdX - balloonCenterX;
            int dy = birdY - balloonCenterY;
            int distance = (int)Math.sqrt(dx * dx + dy * dy);

            if (distance < balloonCollisionRadius + birdRadius) {
                return true;
            }
        }

        // 2. Проверка столкновения с фонарным столбом
        if (streetLightBitmap != null) {
            int streetLightX = centerX - streetLightWidth/2;
            int streetLightY = balloonHeight + gap;
            int streetLightBottom = streetLightY + streetLightHeight;

            // Прямоугольная коллизия для столба
            if (birdX + birdRadius > streetLightX &&
                    birdX - birdRadius < streetLightX + streetLightWidth &&
                    birdY + birdRadius > streetLightY &&
                    birdY - birdRadius < streetLightBottom) {
                return true;
            }
        }

        return false;
    }

    // Метод для отладки - возвращает границы для отрисовки
    public Rect getBalloonBounds() {
        if (balloonBitmap == null) return new Rect();
        int balloonX = x + width/2 - balloonWidth/2;
        int balloonY = balloonHeight - balloonActualHeight;
        return new Rect(balloonX, balloonY, balloonX + balloonWidth, balloonY + balloonActualHeight);
    }

    public Rect getStreetLightBounds() {
        if (streetLightBitmap == null) return new Rect();
        int lightX = x + width/2 - streetLightWidth/2;
        int lightY = balloonHeight + gap;
        return new Rect(lightX, lightY, lightX + streetLightWidth, lightY + streetLightHeight);
    }

    public int getX() { return x; }
    public int getWidth() { return width; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
}