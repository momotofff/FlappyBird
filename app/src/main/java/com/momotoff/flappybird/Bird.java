package com.momotoff.flappybird;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;

public class Bird {
    private int x, y;
    private int width, height;
    private float velocity;
    private float gravity;
    private float jumpStrength;
    private Bitmap birdBitmap;
    private float rotation = 0;
    private int screenWidth, screenHeight;

    public Bird(Bitmap birdBitmap, int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        updateBitmap(birdBitmap);

        // Адаптивная начальная позиция
        x = screenWidth / 4; // 25% от ширины экрана
        y = screenHeight / 2; // Центр по высоте

        // Адаптивная физика
        gravity = 3.0f * (screenHeight / 1920f); // Нормализовано для FullHD
        jumpStrength = -35f * (screenHeight / 1920f);
        velocity = 0;
    }

    // ... остальные методы без изменений
    public void updateBitmap(Bitmap newBitmap) {
        this.birdBitmap = newBitmap;
        this.width = birdBitmap.getWidth();
        this.height = birdBitmap.getHeight();
    }

    public void update() {
        velocity += gravity;
        y += velocity;

        rotation = velocity * 2;
        if (rotation > 30) rotation = 30;
        if (rotation < -30) rotation = -30;

        if (y < height/2) {
            y = height/2;
            velocity = 0;
        }
    }

    public void jump() {
        velocity = jumpStrength;
    }

    public void draw(Canvas canvas) {
        Matrix matrix = new Matrix();
        matrix.postTranslate(x, y - height/2);
        matrix.postRotate(rotation, x + width/2, y);
        canvas.drawBitmap(birdBitmap, matrix, null);
    }

    public int getX() { return x + width/2; }
    public int getY() { return y; }
    public int getRadius() { return Math.max(width, height) / 2; }
}