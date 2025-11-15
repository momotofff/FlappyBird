package com.momotoff.flappybird;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Pipe {
    private int x;
    private int width;
    private int topHeight;
    private int gap;
    private int screenHeight;
    private int speed;
    private boolean passed;

    public Pipe(int startX, int topPipeHeight, int gapHeight, int screenHeight) {
        this.x = startX;
        this.width = 80;
        this.topHeight = topPipeHeight;
        this.gap = gapHeight;
        this.screenHeight = screenHeight;
        this.speed = 5; // Уменьшил скорость до нормальной
        this.passed = false;
    }

    public void update() {
        x -= speed;
    }

    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.GREEN);

        // Верхняя труба
        canvas.drawRect(x, 0, x + width, topHeight, paint);

        // Нижняя труба
        int bottomPipeY = topHeight + gap;
        canvas.drawRect(x, bottomPipeY, x + width, screenHeight, paint);
    }

    public boolean collides(Bird bird) {
        int birdX = bird.getX();
        int birdY = bird.getY();
        int birdRadius = bird.getRadius();

        // Проверка столкновения с верхней трубой
        if (birdX + birdRadius > x && birdX - birdRadius < x + width) {
            if (birdY - birdRadius < topHeight || birdY + birdRadius > topHeight + gap) {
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