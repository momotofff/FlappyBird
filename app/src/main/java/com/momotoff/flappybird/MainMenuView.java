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
import android.view.View;

public class MainMenuView extends View {

    private Paint titlePaint;
    private Paint buttonPaint;
    private Paint panelPaint;
    private Bitmap background;
    private int panelWidth, panelHeight, panelX, panelY;
    private Rect startButtonRect;
    private Rect exitButtonRect;
    private MainMenuListener listener;

    private TimeManager timeManager;

    // Единый цвет для всего текста
    private final int TEXT_COLOR = 0xFF2C3E50;

    private int screenWidth, screenHeight;
    private float density;

    // Интерфейс для обработки событий меню
    public interface MainMenuListener {
        void onStartGame();
        void onExitGame();
    }

    public MainMenuView(Context context, MainMenuListener listener, TimeManager timeManager) {
        super(context);
        this.listener = listener;
        this.timeManager = timeManager;

        // Получаем параметры экрана
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        screenWidth = metrics.widthPixels;
        screenHeight = metrics.heightPixels;
        density = metrics.density;

        setupPaints();

        background = timeManager.getBackgroundDay();
        startButtonRect = new Rect();
        exitButtonRect = new Rect();
    }

    private void setupPaints() {
        // Уменьшаем размеры текста из-за баннера
        int titleTextSize = (int)(screenHeight * 0.2f); // было 0.2f
        int buttonTextSize = (int)(screenHeight * 0.1f); // было 0.1f

        // Title Paint
        titlePaint = new Paint();
        titlePaint.setColor(TEXT_COLOR);
        titlePaint.setTextSize(titleTextSize);
        titlePaint.setAntiAlias(true);
        titlePaint.setFakeBoldText(true);
        titlePaint.setShadowLayer(8 * density, 4 * density, 4 * density, Color.BLACK);

        // Button Paint
        buttonPaint = new Paint();
        buttonPaint.setColor(TEXT_COLOR);
        buttonPaint.setTextSize(buttonTextSize);
        buttonPaint.setAntiAlias(true);
        buttonPaint.setFakeBoldText(true);
        buttonPaint.setShadowLayer(5 * density, 3 * density, 3 * density, Color.BLACK);

        // Panel Paint
        panelPaint = new Paint();
        panelPaint.setColor(0xE0FFFFFF);
        panelPaint.setAntiAlias(true);

        try {
            FontManager.setMaruMonicaFont(titlePaint);
            FontManager.setMaruMonicaFont(buttonPaint);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Высота баннера для корректировки UI (10% экрана)
        int bannerHeight = (int)(screenHeight * 0.1f);

        // Рисуем фон (без учета баннера)
        if (background != null) {
            canvas.drawBitmap(background, null,
                    new Rect(0, 0, screenWidth, screenHeight), null);
        } else {
            canvas.drawColor(0xFF87CEEB);
        }

        // Уменьшаем высоту панели из-за баннера
        int panelWidth = (int)(screenWidth * 0.5f);
        int panelHeight = (int)((screenHeight - bannerHeight) * 0.7f); // Учитываем баннер
        int panelX = (screenWidth - panelWidth) / 2;
        int panelY = ((screenHeight - bannerHeight) - panelHeight) / 2; // Центрируем с учетом баннера

        this.panelX = panelX;
        this.panelY = panelY;
        this.panelWidth = panelWidth;
        this.panelHeight = panelHeight;

        RectF panelRect = new RectF(panelX, panelY, panelX + panelWidth, panelY + panelHeight);
        canvas.drawRoundRect(panelRect, 30 * density, 30 * density, panelPaint);

        // Заголовок
        String titleText = "FLAPPY BIRD";
        float titleWidth = titlePaint.measureText(titleText);
        int titleX = (int)(screenWidth / 2 - titleWidth / 2);
        int titleY = panelY + (int)(panelHeight * 0.3f);
        canvas.drawText(titleText, titleX, titleY, titlePaint);

        // Кнопка старта
        String startText = "TAP TO START";
        float startTextWidth = buttonPaint.measureText(startText);
        int startX = (int)(screenWidth / 2 - startTextWidth / 2);
        int startY = panelY + (int)(panelHeight * 0.6f);
        canvas.drawText(startText, startX, startY, buttonPaint);

        // Область кнопки старта
        int buttonPadding = (int)(25 * density);
        startButtonRect.set(startX - buttonPadding, startY - (int)(45 * density),
                startX + (int)startTextWidth + buttonPadding, startY + (int)(25 * density));

        // Кнопка выхода
        String exitText = "EXIT GAME";
        float exitTextWidth = buttonPaint.measureText(exitText);
        int exitX = (int)(screenWidth / 2 - exitTextWidth / 2);
        int exitY = panelY + (int)(panelHeight * 0.8f);
        canvas.drawText(exitText, exitX, exitY, buttonPaint);

        // Область кнопки выхода
        exitButtonRect.set(exitX - buttonPadding, exitY - (int)(45 * density),
                exitX + (int)exitTextWidth + buttonPadding, exitY + (int)(25 * density));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int x = (int) event.getX();
            int y = (int) event.getY();

            // Высота баннера для обработки тапов
            int bannerHeight = (int)(screenHeight * 0.1f);

            // Игнорируем тапы в области баннера (нижние 10% экрана)
            if (y > screenHeight - bannerHeight) {
                return true; // Баннер обработает тап сам
            }

            // Проверяем нажатие на кнопку "TAP TO START"
            if (startButtonRect.contains(x, y)) {
                if (listener != null) {
                    listener.onStartGame();
                }
                return true;
            }

            // Проверяем нажатие на кнопку "EXIT GAME"
            if (exitButtonRect.contains(x, y)) {
                if (listener != null) {
                    listener.onExitGame();
                }
                return true;
            }

            // Также можно тапнуть по всей панели для старта (опционально)
            if (x > panelX && x < panelX + panelWidth &&
                    y > panelY && y < panelY + panelHeight) {
                if (listener != null) {
                    listener.onStartGame();
                }
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
}