package com.momotoff.flappybird;

import android.graphics.Bitmap;
import android.graphics.Canvas;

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

    public Balloon(int startX, int balloonHeight, int gapHeight, int screenHeight,
                   Bitmap streetLightBitmap, Bitmap balloonBitmap) {
        this.x = startX;
        this.width = 150;
        this.balloonHeight = balloonHeight;
        this.gap = gapHeight;
        this.screenHeight = screenHeight;
        this.speed = 15; // Высокая скорость!
        this.passed = false;
        this.streetLightBitmap = streetLightBitmap;
        this.balloonBitmap = balloonBitmap;
    }

    public void updateBitmaps(Bitmap newStreetLight, Bitmap newBalloon) {
        this.streetLightBitmap = newStreetLight;
        this.balloonBitmap = newBalloon;
    }

    public void update() {
        x -= speed;
    }

    public void draw(Canvas canvas, boolean isNight) {
        if (balloonBitmap != null) {
            canvas.drawBitmap(balloonBitmap,
                    x + width/2 - balloonBitmap.getWidth()/2,
                    balloonHeight - balloonBitmap.getHeight(),
                    null);
        }

        if (streetLightBitmap != null) {
            int lightY = balloonHeight + gap;
            canvas.drawBitmap(streetLightBitmap,
                    x + width/2 - streetLightBitmap.getWidth()/2,
                    lightY,
                    null);
        }
    }

    public boolean collides(Bird bird) {
        int birdX = bird.getX();
        int birdY = bird.getY();
        int birdRadius = bird.getRadius();

        // Упрощенная проверка столкновений
        if (balloonBitmap != null) {
            int balloonCenterX = x + width/2;
            int balloonBottom = balloonHeight;

            if (birdX + birdRadius > balloonCenterX - balloonBitmap.getWidth()/2 &&
                    birdX - birdRadius < balloonCenterX + balloonBitmap.getWidth()/2 &&
                    birdY - birdRadius < balloonBottom &&
                    birdY + birdRadius > balloonBottom - balloonBitmap.getHeight()) {
                return true;
            }
        }

        if (streetLightBitmap != null) {
            if (birdX + birdRadius > x + width/2 - streetLightBitmap.getWidth()/2 &&
                    birdX - birdRadius < x + width/2 + streetLightBitmap.getWidth()/2 &&
                    birdY + birdRadius > balloonHeight + gap) {
                return true;
            }
        }

        return false;
    }

    public int getX() { return x; }
    public int getWidth() { return width; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
}