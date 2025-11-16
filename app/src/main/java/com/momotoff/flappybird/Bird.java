package com.momotoff.flappybird;

import android.graphics.Bitmap;
import android.graphics.Canvas;

public class Bird {
    private int x, y;
    private int width, height;
    private float velocity;
    private float gravity;
    private float jumpStrength;
    private Bitmap birdBitmap;

    public Bird(Bitmap birdBitmap) {
        updateBitmap(birdBitmap);
        x = 200;
        y = 300;
        velocity = 0;
        gravity = 1.2f; // Сильная гравитация
        jumpStrength = -20f; // Сильный прыжок
    }

    public void updateBitmap(Bitmap newBitmap) {
        this.birdBitmap = newBitmap;
        this.width = birdBitmap.getWidth();
        this.height = birdBitmap.getHeight();
    }

    public void update() {
        velocity += gravity;
        y += velocity;

        if (y < height/2) {
            y = height/2;
            velocity = 0;
        }
    }

    public void jump() {
        velocity = jumpStrength;
    }

    public void draw(Canvas canvas) {
        canvas.drawBitmap(birdBitmap, x, y - height/2, null);
    }

    public int getX() { return x + width/2; }
    public int getY() { return y; }
    public int getRadius() { return Math.max(width, height) / 2; }
}