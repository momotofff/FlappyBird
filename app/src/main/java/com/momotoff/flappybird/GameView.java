package com.momotoff.flappybird;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.DisplayMetrics;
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

    private boolean isInitialized = false;

    // Относительные размеры вместо абсолютных
    private float gapRatio = 0.3f; // 30% высоты экрана
    private float distanceRatio = 0.6f; // 60% ширины экрана
    private int score = 0;
    private boolean gameOver = false;
    private Paint scorePaint;
    private Paint gameOverPaint;
    private Paint buttonPaint;
    private Paint panelPaint;
    private boolean isPaused = false;
    private boolean showMenuButtons = false;

    private long lastUpdateTime;
    private static final long UPDATE_INTERVAL = 16;

    private TimeManager timeManager;

    // Переменные для анимированного фона
    private int backgroundOffset = 0;
    private int backgroundSpeed;

    // Области для кнопок
    private Rect restartButtonRect;
    private Rect menuButtonRect;

    // Единый цвет для всего текста
    private final int TEXT_COLOR = 0xFF2C3E50;

    // Относительные размеры
    private int screenWidth, screenHeight;
    private float density;

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh)
    {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;

        // Инициализируем только один раз при первом получении размеров
        if (!isInitialized) {
            initializeGame();
            isInitialized = true;
        }
    }

    private void initializeGame() {
        // Оптимизированное масштабирование изображений
        scaleImagesOptimized();

        // Инициализация объектов с текущими изображениями
        bird = new Bird(timeManager.getCurrentBird(), screenWidth, screenHeight);
        balloons = new ArrayList<>();
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();

        // Инициализируем области кнопок
        restartButtonRect = new Rect();
        menuButtonRect = new Rect();

        setupPaints();
    }

    public GameView(Context context) {
        super(context);

        // Получаем параметры экрана ДО инициализации
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        screenWidth = metrics.widthPixels;
        screenHeight = metrics.heightPixels;
        density = metrics.density;

        // Инициализируем скорость фона
        backgroundSpeed = (int)(4 * density);

        getHolder().addCallback(this);
        thread = new MainThread(getHolder(), this);

        timeManager = new TimeManager(context);

        // Инициализируем области кнопок сразу
        restartButtonRect = new Rect();
        menuButtonRect = new Rect();

        setFocusable(true);
    }

    private void scaleImagesOptimized() {
        // Масштабируем изображения относительно размера экрана
        int birdWidth = (int)(screenWidth * 0.08f); // 8% ширины экрана
        int birdHeight = (int)(birdWidth * 0.7f); // Соотношение сторон

        int streetLightWidth = (int)(screenWidth * 0.1f); // 10% ширины экрана
        int streetLightHeight = (int)(screenHeight * 0.4f); // 40% высоты экрана

        int balloonWidth = (int)(screenWidth * 0.15f); // 15% ширины экрана
        int balloonHeight = (int)(balloonWidth * 1.25f); // Соотношение сторон

        // Птица
        timeManager.setBirdDay(Bitmap.createScaledBitmap(timeManager.getBirdDay(), birdWidth, birdHeight, true));
        timeManager.setBirdNight(Bitmap.createScaledBitmap(timeManager.getBirdNight(), birdWidth, birdHeight, true));

        // Фонарный столб
        timeManager.setStreetLightDay(Bitmap.createScaledBitmap(timeManager.getStreetLightDay(), streetLightWidth, streetLightHeight, true));
        timeManager.setStreetLightNight(Bitmap.createScaledBitmap(timeManager.getStreetLightNight(), streetLightWidth, streetLightHeight, true));

        // Воздушный шар
        timeManager.setBalloonDay(Bitmap.createScaledBitmap(timeManager.getBalloonDay(), balloonWidth, balloonHeight, true));
        timeManager.setBalloonNight(Bitmap.createScaledBitmap(timeManager.getBalloonNight(), balloonWidth, balloonHeight, true));

        // Оптимизируем фон
        Bitmap backgroundDay = timeManager.getBackgroundDay();
        Bitmap backgroundNight = timeManager.getBackgroundNight();
        if (backgroundDay != null && backgroundNight != null) {
            timeManager.setBackgroundDay(Bitmap.createScaledBitmap(backgroundDay, screenWidth, screenHeight, true));
            timeManager.setBackgroundNight(Bitmap.createScaledBitmap(backgroundNight, screenWidth, screenHeight, true));
        }
    }

    private void setupPaints() {
        // УВЕЛИЧЕННЫЕ размеры текста
        int scoreTextSize = (int)(screenHeight * 0.06f);
        int gameOverTextSize = (int)(screenHeight * 0.2f);
        int buttonTextSize = (int)(screenHeight * 0.1f);

        // Score Paint
        scorePaint = new Paint();
        scorePaint.setColor(TEXT_COLOR);
        scorePaint.setTextSize(scoreTextSize);
        scorePaint.setAntiAlias(true);
        scorePaint.setFakeBoldText(true); // Добавил жирность
        scorePaint.setShadowLayer(5 * density, 3 * density, 3 * density, Color.BLACK); // Увеличил тень

        // Game Over Paint
        gameOverPaint = new Paint();
        gameOverPaint.setColor(TEXT_COLOR);
        gameOverPaint.setTextSize(gameOverTextSize);
        gameOverPaint.setAntiAlias(true);
        gameOverPaint.setFakeBoldText(true);
        gameOverPaint.setShadowLayer(8 * density, 4 * density, 4 * density, Color.BLACK); // Увеличил тень

        // Button Paint
        buttonPaint = new Paint();
        buttonPaint.setColor(TEXT_COLOR);
        buttonPaint.setTextSize(buttonTextSize);
        buttonPaint.setAntiAlias(true);
        buttonPaint.setFakeBoldText(true);
        buttonPaint.setShadowLayer(5 * density, 3 * density, 3 * density, Color.BLACK); // Увеличил тень

        // Panel Paint
        panelPaint = new Paint();
        panelPaint.setColor(0xE0FFFFFF);
        panelPaint.setAntiAlias(true);

        // Применяем шрифты
        try {
            FontManager.setMaruMonicaFont(scorePaint);
            FontManager.setMaruMonicaFont(gameOverPaint);
            FontManager.setMaruMonicaFont(buttonPaint);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (canvas != null) {
            // Минимальная очистка
            canvas.drawColor(Color.BLACK);

            drawBackgroundOptimized(canvas);
            drawGround(canvas);

            // Рисуем только видимые объекты
            for (int i = 0; i < balloons.size(); i++) {
                Balloon balloon = balloons.get(i);
                if (balloon.getX() + balloon.getWidth() > 0) { // Только видимые
                    balloon.draw(canvas, timeManager.isNightTime());
                }
            }

            bird.draw(canvas);
            drawUIOptimized(canvas);
        }
    }

    private void drawBackgroundOptimized(Canvas canvas) {
        Bitmap background = timeManager.getCurrentBackground();
        if (background != null) {
            canvas.drawBitmap(background,
                    new Rect(0, 0, background.getWidth(), background.getHeight()),
                    new Rect(backgroundOffset, 0, backgroundOffset + screenWidth, screenHeight),
                    null);

            int secondBgOffset = backgroundOffset + screenWidth;
            canvas.drawBitmap(background,
                    new Rect(0, 0, background.getWidth(), background.getHeight()),
                    new Rect(secondBgOffset, 0, secondBgOffset + screenWidth, screenHeight),
                    null);

            int thirdBgOffset = backgroundOffset + screenWidth * 2;
            canvas.drawBitmap(background,
                    new Rect(0, 0, background.getWidth(), background.getHeight()),
                    new Rect(thirdBgOffset, 0, thirdBgOffset + screenWidth, screenHeight),
                    null);
        } else {
            Paint backgroundPaint = new Paint();
            if (timeManager.isDayTime()) {
                backgroundPaint.setColor(Color.rgb(135, 206, 235));
            } else {
                backgroundPaint.setColor(Color.rgb(20, 20, 40));
            }
            canvas.drawRect(0, 0, screenWidth, screenHeight, backgroundPaint);
        }
    }

    private void drawGround(Canvas canvas) {
        Paint groundPaint = new Paint();
        groundPaint.setColor(Color.rgb(80, 80, 80)); // Серый цвет земли

        // Рисуем землю внизу экрана
        int groundHeight = (int)(screenHeight * 0.01f); // 1% высоты экрана для земли
        canvas.drawRect(0, screenHeight - groundHeight, screenWidth, screenHeight, groundPaint);
    }

    private void drawUIOptimized(Canvas canvas) {
        // Счет
        String scoreText = "" + score;
        float scoreTextWidth = scorePaint.measureText(scoreText);
        int scoreX = (int)(screenWidth / 2 - scoreTextWidth / 2);
        int scoreY = (int)(screenHeight * 0.1f);
        canvas.drawText(scoreText, scoreX, scoreY, scorePaint);

        if (gameOver) {
            // ТАКАЯ ЖЕ панель как в главном меню - узкая и высокая
            int panelWidth = (int)(screenWidth * 0.5f); // 50% ширины как в меню
            int panelHeight = (int)(screenHeight * 0.8f); // 80% высоты как в меню
            int panelX = (screenWidth - panelWidth) / 2;
            int panelY = (screenHeight - panelHeight) / 2;

            RectF panelRect = new RectF(panelX, panelY, panelX + panelWidth, panelY + panelHeight);
            canvas.drawRoundRect(panelRect, 30 * density, 30 * density, panelPaint);

            // Game Over текст
            String gameOverText = "GAME OVER";
            float gameOverWidth = gameOverPaint.measureText(gameOverText);
            int gameOverX = (int)(screenWidth / 2 - gameOverWidth / 2);
            int gameOverY = panelY + (int)(panelHeight * 0.3f); // Такая же позиция как заголовок в меню
            canvas.drawText(gameOverText, gameOverX, gameOverY, gameOverPaint);

            // Кнопка рестарта
            String restartText = "TAP TO RESTART";
            float restartTextWidth = buttonPaint.measureText(restartText);
            int restartX = (int)(screenWidth / 2 - restartTextWidth / 2);
            int restartY = panelY + (int)(panelHeight * 0.6f); // Такая же позиция как старт в меню
            canvas.drawText(restartText, restartX, restartY, buttonPaint);

            // Область кнопки рестарта
            int buttonPadding = (int)(25 * density);
            restartButtonRect.set(restartX - buttonPadding, restartY - (int)(45 * density),
                    restartX + (int)restartTextWidth + buttonPadding, restartY + (int)(25 * density));

            // Кнопка выхода в меню
            String menuText = "BACK TO MENU";
            float menuTextWidth = buttonPaint.measureText(menuText);
            int menuX = (int)(screenWidth / 2 - menuTextWidth / 2);
            int menuY = panelY + (int)(panelHeight * 0.8f); // Такая же позиция как выход в меню
            canvas.drawText(menuText, menuX, menuY, buttonPaint);

            // Область кнопки меню
            menuButtonRect.set(menuX - buttonPadding, menuY - (int)(45 * density),
                    menuX + (int)menuTextWidth + buttonPadding, menuY + (int)(25 * density));

            showMenuButtons = true;
        }

        if (isPaused && !gameOver) {
            Paint pausePaint = new Paint();
            pausePaint.setColor(TEXT_COLOR);
            pausePaint.setTextSize((int)(screenHeight * 0.12f));
            pausePaint.setAntiAlias(true);
            pausePaint.setFakeBoldText(true);
            pausePaint.setShadowLayer(5 * density, 3 * density, 3 * density, Color.BLACK);
            try {
                FontManager.setMaruMonicaFont(pausePaint);
            } catch (Exception e) {
                e.printStackTrace();
            }
            String pauseText = "PAUSED";
            float pauseWidth = pausePaint.measureText(pauseText);
            canvas.drawText(pauseText, screenWidth / 2 - pauseWidth/2, screenHeight/2, pausePaint);
        }
    }

    public void update() {
        if (!gameOver && !isPaused) {
            long currentTime = System.currentTimeMillis();
            long elapsedTime = currentTime - lastUpdateTime;

            if (elapsedTime >= UPDATE_INTERVAL) {
                backgroundOffset -= backgroundSpeed;
                if (backgroundOffset <= -screenWidth * 2) {
                    backgroundOffset = 0;
                }

                updateObjectsGraphics();
                bird.update();

                // Генерация препятствий
                int gap = (int)(screenHeight * gapRatio);
                int distance = (int)(screenWidth * distanceRatio);

                if (balloons.isEmpty() || balloons.get(balloons.size() - 1).getX() < screenWidth - distance) {
                    createBalloon();
                }

                // Обновляем препятствия
                for (int i = balloons.size() - 1; i >= 0; i--) {
                    Balloon balloon = balloons.get(i);
                    balloon.update();

                    balloon.updateBitmaps(timeManager.getCurrentStreetLight(), timeManager.getCurrentBalloon());

                    // Проверка столкновений с препятствиями
                    if (balloon.collides(bird.getX(), bird.getY(), bird.getRadius())) {
                        gameOver = true;
                        showMenuButtons = true;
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

                // ПРОСТАЯ ПРОВЕРКА СТОЛКНОВЕНИЯ С ЗЕМЛЕЙ - нижний край экрана
                if (bird.getY() + bird.getRadius() >= screenHeight) {
                    gameOver = true;
                    showMenuButtons = true;
                }

                lastUpdateTime = currentTime;
            }
        }
    }

    private void updateObjectsGraphics() {
        bird.updateBitmap(timeManager.getCurrentBird());
    }

    private void createBalloon() {
        int gap = (int)(screenHeight * gapRatio);
        int balloonHeight = random.nextInt(screenHeight/3) + (int)(screenHeight * 0.2f);
        balloons.add(new Balloon(screenWidth, balloonHeight, gap, screenHeight,
                timeManager.getCurrentStreetLight(), timeManager.getCurrentBalloon()));
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        thread.setRunning(true);
        thread.start();
        lastUpdateTime = System.currentTimeMillis();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        screenWidth = width;
        screenHeight = height;
    }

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

            // Отладочный вывод
            android.util.Log.d("GameView", "Touch at: " + x + ", " + y);
            android.util.Log.d("GameView", "Menu button area: " + menuButtonRect.toString());
            android.util.Log.d("GameView", "Game over: " + gameOver + ", Show buttons: " + showMenuButtons);

            if (gameOver && showMenuButtons) {
                if (menuButtonRect.contains(x, y)) {
                    android.util.Log.d("GameView", "BACK TO MENU button clicked");
                    ((GameActivity) getContext()).returnToMenu();
                    return true;
                }

                int panelWidth = (int)(screenWidth * 0.5f);
                int panelHeight = (int)(screenHeight * 0.8f);
                int panelX = (screenWidth - panelWidth) / 2;
                int panelY = (screenHeight - panelHeight) / 2;

                if (restartButtonRect.contains(x, y)) {
                    android.util.Log.d("GameView", "TAP TO RESTART button clicked");
                    resetGame();
                    return true;
                }

                // Клик по панели (но не по кнопкам)
                if (x > panelX && x < panelX + panelWidth && y > panelY && y < panelY + panelHeight) {
                    android.util.Log.d("GameView", "Panel area clicked - restarting");
                    resetGame();
                    return true;
                }
            } else if (gameOver) {
                resetGame();
            } else {
                bird.jump();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void resetGame() {
        bird = new Bird(timeManager.getCurrentBird(), screenWidth, screenHeight);
        balloons.clear();
        score = 0;
        gameOver = false;
        showMenuButtons = false;
        isPaused = false;
        lastUpdateTime = System.currentTimeMillis();
        backgroundOffset = 0;
    }
}