package com.momotoff.flappybird;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.util.Calendar;

public class TimeManager {
    private Context context;
    private Bitmap backgroundDay;
    private Bitmap backgroundNight;
    private Bitmap birdDay;
    private Bitmap birdNight;
    private Bitmap streetLightDay;
    private Bitmap streetLightNight;
    private Bitmap balloonDay;
    private Bitmap balloonNight;

    // Флаг предзагрузки
    private boolean isPreloaded = false;

    public TimeManager(Context context) {
        this.context = context;
        // Загружаем изображения сразу в конструкторе
        preloadBitmaps();
    }

    public void preloadBitmaps() {
        if (!isPreloaded) {
            // Используем оптимизированные настройки загрузки
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565; // Экономия 50% памяти
            options.inSampleSize = 1; // Без уменьшения качества
            options.inPurgeable = true; // Разрешить очистку памяти
            options.inInputShareable = true; // Разрешить совместное использование

            try {
                // Загружаем все изображения с оптимизацией
                backgroundDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_day, options);
                backgroundNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_night, options);
                birdDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_day, options);
                birdNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_night, options);
                streetLightDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_day, options);
                streetLightNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_night, options);
                balloonDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_day, options);
                balloonNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_night, options);

                isPreloaded = true;

            } catch (OutOfMemoryError e) {
                // Если памяти мало, используем более агрессивную оптимизацию
                options.inSampleSize = 2; // Уменьшаем в 2 раза
                reloadWithReducedQuality(options);
            }
        }
    }

    private void reloadWithReducedQuality(BitmapFactory.Options options) {
        try {
            backgroundDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_day, options);
            backgroundNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_night, options);
            birdDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_day, options);
            birdNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_night, options);
            streetLightDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_day, options);
            streetLightNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_night, options);
            balloonDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_day, options);
            balloonNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_night, options);

            isPreloaded = true;
        } catch (OutOfMemoryError e) {
            // Если все еще ошибка, используем минимальное качество
            options.inSampleSize = 4;
            loadEssentialImagesOnly(options);
        }
    }

    private void loadEssentialImagesOnly(BitmapFactory.Options options) {
        // Загружаем только самые необходимые изображения
        backgroundDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_day, options);
        birdDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_day, options);
        streetLightDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_day, options);
        balloonDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_day, options);

        // Для ночных версий используем дневные как фолбэк
        backgroundNight = backgroundDay;
        birdNight = birdDay;
        streetLightNight = streetLightDay;
        balloonNight = balloonDay;

        isPreloaded = true;
    }

    public boolean isDayTime() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        return hour >= 6 && hour < 20;
    }

    public boolean isNightTime() {
        return !isDayTime();
    }

    public Bitmap getCurrentBackground() {
        return isDayTime() ? backgroundDay : backgroundNight;
    }

    public Bitmap getCurrentBird() {
        return isDayTime() ? birdDay : birdNight;
    }

    public Bitmap getCurrentStreetLight() {
        return isDayTime() ? streetLightDay : streetLightNight;
    }

    public Bitmap getCurrentBalloon() {
        return isDayTime() ? balloonDay : balloonNight;
    }

    // Геттеры для отдельных изображений
    public Bitmap getBackgroundDay() { return backgroundDay; }
    public Bitmap getBackgroundNight() { return backgroundNight; }
    public Bitmap getBirdDay() { return birdDay; }
    public Bitmap getBirdNight() { return birdNight; }
    public Bitmap getStreetLightDay() { return streetLightDay; }
    public Bitmap getStreetLightNight() { return streetLightNight; }
    public Bitmap getBalloonDay() { return balloonDay; }
    public Bitmap getBalloonNight() { return balloonNight; }

    // Сеттеры
    public void setBackgroundDay(Bitmap backgroundDay) { this.backgroundDay = backgroundDay; }
    public void setBackgroundNight(Bitmap backgroundNight) { this.backgroundNight = backgroundNight; }
    public void setBirdDay(Bitmap birdDay) { this.birdDay = birdDay; }
    public void setBirdNight(Bitmap birdNight) { this.birdNight = birdNight; }
    public void setStreetLightDay(Bitmap streetLightDay) { this.streetLightDay = streetLightDay; }
    public void setStreetLightNight(Bitmap streetLightNight) { this.streetLightNight = streetLightNight; }
    public void setBalloonDay(Bitmap balloonDay) { this.balloonDay = balloonDay; }
    public void setBalloonNight(Bitmap balloonNight) { this.balloonNight = balloonNight; }

    // Метод для очистки памяти
    public void cleanup() {
        if (isPreloaded) {
            recycleBitmap(backgroundDay);
            recycleBitmap(backgroundNight);
            recycleBitmap(birdDay);
            recycleBitmap(birdNight);
            recycleBitmap(streetLightDay);
            recycleBitmap(streetLightNight);
            recycleBitmap(balloonDay);
            recycleBitmap(balloonNight);

            backgroundDay = null;
            backgroundNight = null;
            birdDay = null;
            birdNight = null;
            streetLightDay = null;
            streetLightNight = null;
            balloonDay = null;
            balloonNight = null;

            isPreloaded = false;
        }
    }

    private void recycleBitmap(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
    }

    // Метод для перезагрузки изображений (например, при смене ориентации)
    public void reloadBitmaps() {
        cleanup();
        preloadBitmaps();
    }
}