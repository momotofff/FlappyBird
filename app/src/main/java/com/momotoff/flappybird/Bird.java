package com.momotoff.flappybird;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Bird {
    private int x, y;
    private int radius;
    private float velocity;
    private float gravity;
    private float jumpStrength;

    public Bird() {
        radius = 30;
        x = 200;
        y = 300;
        velocity = 0;
        gravity = 0.5f; // Уменьшил гравитацию
        jumpStrength = -12f; // Уменьшил силу прыжка
    }

    public void update() {
        velocity += gravity;
        y += velocity;

        // Ограничение, чтобы птица не улетела слишком высоко
        if (y < radius) {
            y = radius;
            velocity = 0;
        }
    }

    public void jump() {
        velocity = jumpStrength;
    }

    public void draw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(Color.YELLOW);
        canvas.drawCircle(x, y, radius, paint);

        // Глаз птицы
        paint.setColor(Color.BLACK);
        canvas.drawCircle(x + 10, y - 6, 5, paint);

        // Клюв
        paint.setColor(Color.rgb(255, 165, 0));
        canvas.drawRect(x + 20, y - 3, x + 30, y + 3, paint);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getRadius() { return radius; }
}