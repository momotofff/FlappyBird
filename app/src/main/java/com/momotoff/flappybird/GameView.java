package com.momotoff.flappybird;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private MainThread thread;
    private Bird bird;
    private ArrayList<Pipe> pipes;
    private Random random;
    private int pipeGap = 300;
    private int pipeDistance = 600;
    private int score = 0;
    private boolean gameOver = false;
    private Paint scorePaint;
    private Paint gameOverPaint;
    private Paint backButtonPaint;
    private boolean isPaused = false;
    private boolean showBackButton = false;

    // Временные переменные для контроля скорости
    private long lastUpdateTime;
    private static final long UPDATE_INTERVAL = 16; // ~60 FPS

    public GameView(Context context) {
        super(context);

        getHolder().addCallback(this);
        thread = new MainThread(getHolder(), this);

        // Инициализация объектов
        bird = new Bird();
        pipes = new ArrayList<>();
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();

        // Настройка рисования текста
        scorePaint = new Paint();
        scorePaint.setColor(Color.WHITE);
        scorePaint.setTextSize(60);
        scorePaint.setAntiAlias(true);

        gameOverPaint = new Paint();
        gameOverPaint.setColor(Color.RED);
        gameOverPaint.setTextSize(80);
        gameOverPaint.setAntiAlias(true);

        backButtonPaint = new Paint();
        backButtonPaint.setColor(Color.BLUE);
        backButtonPaint.setTextSize(50);
        backButtonPaint.setAntiAlias(true);

        setFocusable(true);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        thread.setRunning(true);
        thread.start();
        lastUpdateTime = System.currentTimeMillis();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        while (retry) {
            try {
                thread.setRunning(false);
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            retry = false;
        }
    }

    public void pauseGame() {
        isPaused = true;
    }

    public void resumeGame() {
        isPaused = false;
        lastUpdateTime = System.currentTimeMillis();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int x = (int) event.getX();
            int y = (int) event.getY();

            if (gameOver) {
                // Проверяем нажатие на кнопку "Back to Menu"
                if (showBackButton && y > getHeight() - 150 && y < getHeight() - 80) {
                    // Возвращаемся в меню
                    ((GameActivity) getContext()).finish();
                    return true;
                }
                // Или перезапуск игры
                resetGame();
            } else {
                bird.jump();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    public void update() {
        if (!gameOver && !isPaused) {
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - lastUpdateTime;

            // Обновляем физику только если прошло достаточно времени
            if (elapsedTime >= UPDATE_INTERVAL) {
                bird.update();

                // Генерация новых труб
                if (pipes.isEmpty() ||
                        pipes.get(pipes.size() - 1).getX() < getWidth() - pipeDistance) {
                    createPipe();
                }

                // Обновление труб и проверка столкновений
                for (int i = 0; i < pipes.size(); i++) {
                    Pipe pipe = pipes.get(i);
                    pipe.update();

                    // Проверка столкновения
                    if (pipe.collides(bird)) {
                        gameOver = true;
                        showBackButton = true;
                    }

                    // Увеличение счета
                    if (!pipe.isPassed() && pipe.getX() + pipe.getWidth() < bird.getX()) {
                        pipe.setPassed(true);
                        score++;
                    }

                    // Удаление труб за экраном
                    if (pipe.getX() + pipe.getWidth() < 0) {
                        pipes.remove(i);
                        i--;
                    }
                }

                // Проверка столкновения с землей
                if (bird.getY() + bird.getRadius() > getHeight() - 20) {
                    gameOver = true;
                    showBackButton = true;
                }

                lastUpdateTime = currentTime;
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (canvas != null) {
            // Рисование фона
            Paint backgroundPaint = new Paint();
            backgroundPaint.setColor(Color.rgb(135, 206, 235));
            canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);

            // Рисование земли
            Paint groundPaint = new Paint();
            groundPaint.setColor(Color.rgb(222, 216, 149));
            canvas.drawRect(0, getHeight() - 20, getWidth(), getHeight(), groundPaint);

            // Рисование птицы
            bird.draw(canvas);

            // Рисование труб
            for (Pipe pipe : pipes) {
                pipe.draw(canvas);
            }

            // Рисование счета
            canvas.drawText("Score: " + score, 50, 80, scorePaint);

            // Рисование Game Over
            if (gameOver) {
                canvas.drawText("Game Over", getWidth()/2 - 160, getHeight()/2, gameOverPaint);
                canvas.drawText("Tap to restart", getWidth()/2 - 140, getHeight()/2 + 80, scorePaint);

                // Кнопка возврата в меню
                if (showBackButton) {
                    canvas.drawText("Back to Menu", getWidth()/2 - 120, getHeight() - 100, backButtonPaint);
                }
            }

            // Рисование паузы
            if (isPaused && !gameOver) {
                Paint pausePaint = new Paint();
                pausePaint.setColor(Color.BLUE);
                pausePaint.setTextSize(100);
                pausePaint.setAntiAlias(true);
                canvas.drawText("PAUSED", getWidth()/2 - 120, getHeight()/2, pausePaint);
            }
        }
    }

    private void createPipe() {
        int pipeHeight = random.nextInt(getHeight()/2) + 150;
        pipes.add(new Pipe(getWidth(), pipeHeight, pipeGap, getHeight()));
    }

    private void resetGame() {
        bird = new Bird();
        pipes.clear();
        score = 0;
        gameOver = false;
        showBackButton = false;
        isPaused = false;
        lastUpdateTime = System.currentTimeMillis();
    }
}