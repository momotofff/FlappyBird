package com.momotoff.flappybird;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.ArrayList;
import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private MainThread thread;
    private Bird bird;
    private ArrayList<Balloon> balloons;
    private Random random;
    private int gap = 400;
    private int distance = 700;
    private int score = 0;
    private boolean gameOver = false;
    private Paint scorePaint;
    private Paint gameOverPaint;
    private Paint backButtonPaint;
    private boolean isPaused = false;
    private boolean showBackButton = false;

    private long lastUpdateTime;
    private static final long UPDATE_INTERVAL = 16; // 60 FPS

    private TimeManager timeManager;

    // Переменные для анимированного фона
    private int backgroundOffset = 0;
    private int backgroundSpeed = 8; // Увеличил скорость фона

    public GameView(Context context) {
        super(context);

        getHolder().addCallback(this);
        thread = new MainThread(getHolder(), this);

        timeManager = new TimeManager(context);

        // Оптимизированное масштабирование изображений
        scaleImagesOptimized();

        // Инициализация объектов
        bird = new Bird(timeManager.getCurrentBird());
        balloons = new ArrayList<>();
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();

        setupPaints();
        setFocusable(true);
    }

    private void scaleImagesOptimized() {
        // Уменьшаем размеры для производительности
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        // Птица - оптимальный размер
        timeManager.setBirdDay(Bitmap.createScaledBitmap(timeManager.getBirdDay(), 100, 70, true));
        timeManager.setBirdNight(Bitmap.createScaledBitmap(timeManager.getBirdNight(), 100, 70, true));

        // Фонарный столб - уменьшаем размер
        timeManager.setStreetLightDay(Bitmap.createScaledBitmap(timeManager.getStreetLightDay(), 120, 400, true));
        timeManager.setStreetLightNight(Bitmap.createScaledBitmap(timeManager.getStreetLightNight(), 120, 400, true));

        // Воздушный шар - уменьшаем размер
        timeManager.setBalloonDay(Bitmap.createScaledBitmap(timeManager.getBalloonDay(), 200, 250, true));
        timeManager.setBalloonNight(Bitmap.createScaledBitmap(timeManager.getBalloonNight(), 200, 250, true));

        // Оптимизируем фон
        Bitmap backgroundDay = timeManager.getBackgroundDay();
        Bitmap backgroundNight = timeManager.getBackgroundNight();
        if (backgroundDay != null && backgroundNight != null) {
            timeManager.setBackgroundDay(Bitmap.createScaledBitmap(backgroundDay, screenWidth, screenHeight, true));
            timeManager.setBackgroundNight(Bitmap.createScaledBitmap(backgroundNight, screenWidth, screenHeight, true));
        }
    }

    private void setupPaints() {
        scorePaint = new Paint();
        scorePaint.setColor(Color.WHITE);
        scorePaint.setTextSize(50); // Уменьшил размер текста
        scorePaint.setAntiAlias(true);
        scorePaint.setShadowLayer(2, 1, 1, Color.BLACK); // Уменьшил тень

        gameOverPaint = new Paint();
        gameOverPaint.setColor(Color.RED);
        gameOverPaint.setTextSize(70); // Уменьшил размер текста
        gameOverPaint.setAntiAlias(true);
        gameOverPaint.setShadowLayer(2, 1, 1, Color.BLACK);

        backButtonPaint = new Paint();
        backButtonPaint.setColor(Color.BLUE);
        backButtonPaint.setTextSize(40); // Уменьшил размер текста
        backButtonPaint.setAntiAlias(true);
        backButtonPaint.setShadowLayer(2, 1, 1, Color.BLACK);
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (canvas != null) {
            // Очищаем канвас
            canvas.drawColor(Color.BLACK);

            drawBackgroundOptimized(canvas);
            drawGround(canvas);

            // Рисуем объекты игры
            for (Balloon balloon : balloons) {
                balloon.draw(canvas, timeManager.isNightTime());
            }

            bird.draw(canvas);
            drawUIOptimized(canvas);
        }
    }

    private void drawBackgroundOptimized(Canvas canvas) {
        Bitmap background = timeManager.getCurrentBackground();
        if (background != null) {
            // Исправленная логика анимации фона
            int bgWidth = background.getWidth();
            int bgHeight = background.getHeight();

            // Первый экземпляр фона
            canvas.drawBitmap(background,
                    new Rect(0, 0, bgWidth, bgHeight),
                    new Rect(backgroundOffset, 0, backgroundOffset + getWidth(), getHeight()),
                    null);

            // Второй экземпляр фона для бесшовности
            int secondBgOffset = backgroundOffset + getWidth();
            canvas.drawBitmap(background,
                    new Rect(0, 0, bgWidth, bgHeight),
                    new Rect(secondBgOffset, 0, secondBgOffset + getWidth(), getHeight()),
                    null);

            // Третий экземпляр на случай быстрой скорости
            int thirdBgOffset = backgroundOffset + getWidth() * 2;
            canvas.drawBitmap(background,
                    new Rect(0, 0, bgWidth, bgHeight),
                    new Rect(thirdBgOffset, 0, thirdBgOffset + getWidth(), getHeight()),
                    null);
        } else {
            // Фолбэк если фон не загрузился
            Paint backgroundPaint = new Paint();
            if (timeManager.isDayTime()) {
                backgroundPaint.setColor(Color.rgb(135, 206, 235));
            } else {
                backgroundPaint.setColor(Color.rgb(20, 20, 40));
            }
            canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        }
    }

    private void drawGround(Canvas canvas) {
        Paint groundPaint = new Paint();
        groundPaint.setColor(Color.rgb(80, 80, 80)); // Упрощенный цвет
        canvas.drawRect(0, getHeight() - 40, getWidth(), getHeight(), groundPaint);
    }

    private void drawUIOptimized(Canvas canvas) {
        // Упрощенный UI
        canvas.drawText("" + score, getWidth()/2 - 20, 80, scorePaint);

        if (gameOver) {
            canvas.drawText("Game Over", getWidth()/2 - 140, getHeight()/2, gameOverPaint);
            canvas.drawText("Tap to restart", getWidth()/2 - 120, getHeight()/2 + 70, scorePaint);
        }

        if (isPaused && !gameOver) {
            Paint pausePaint = new Paint();
            pausePaint.setColor(Color.BLUE);
            pausePaint.setTextSize(80);
            pausePaint.setAntiAlias(true);
            canvas.drawText("PAUSED", getWidth()/2 - 100, getHeight()/2, pausePaint);
        }
    }

    public void update() {
        if (!gameOver && !isPaused) {
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - lastUpdateTime;

            if (elapsedTime >= UPDATE_INTERVAL) {
                // Обновляем анимацию фона (исправленная логика)
                backgroundOffset -= backgroundSpeed;

                // Сбрасываем смещение когда фон полностью ушел за экран
                if (backgroundOffset <= -getWidth() * 2) {
                    backgroundOffset = 0;
                }

                // Обновляем графику объектов если время изменилось
                updateObjectsGraphics();

                // Обновляем птицу
                bird.update();

                // Генерация препятствий
                if (balloons.isEmpty() || balloons.get(balloons.size() - 1).getX() < getWidth() - distance) {
                    createBalloon();
                }

                // Обновляем препятствия
                for (int i = balloons.size() - 1; i >= 0; i--) {
                    Balloon balloon = balloons.get(i);
                    balloon.update();

                    // Обновляем графику шара
                    balloon.updateBitmaps(timeManager.getCurrentStreetLight(), timeManager.getCurrentBalloon());

                    // Проверка столкновений
                    if (balloon.collides(bird)) {
                        gameOver = true;
                        showBackButton = true;
                        break;
                    }

                    // Увеличение счета
                    if (!balloon.isPassed() && balloon.getX() + balloon.getWidth() < bird.getX()) {
                        balloon.setPassed(true);
                        score++;
                    }

                    // Удаление за экраном
                    if (balloon.getX() + balloon.getWidth() < 0) {
                        balloons.remove(i);
                    }
                }

                // Проверка земли
                if (bird.getY() + bird.getRadius() > getHeight() - 40) {
                    gameOver = true;
                    showBackButton = true;
                }

                lastUpdateTime = currentTime;
            }
        }
    }

    private void updateObjectsGraphics() {
        // Обновляем изображение птицы если время изменилось
        bird.updateBitmap(timeManager.getCurrentBird());
    }

    private void createBalloon() {
        int balloonHeight = random.nextInt(getHeight()/2) + 200;
        balloons.add(new Balloon(getWidth(), balloonHeight, gap, getHeight(),
                timeManager.getCurrentStreetLight(), timeManager.getCurrentBalloon()));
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
            if (gameOver) {
                resetGame();
            } else {
                bird.jump();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void resetGame() {
        bird = new Bird(timeManager.getCurrentBird());
        balloons.clear();
        score = 0;
        gameOver = false;
        showBackButton = false;
        isPaused = false;
        lastUpdateTime = System.currentTimeMillis();
        backgroundOffset = 0;
    }
}