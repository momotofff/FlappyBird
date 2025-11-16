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

    public TimeManager(Context context) {
        this.context = context;
        loadAllImages();
    }

    private void loadAllImages() {
        backgroundDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_day);
        backgroundNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_night);
        birdDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_day);
        birdNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.bird_night);
        streetLightDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_day);
        streetLightNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.street_light_night);
        balloonDay = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_day);
        balloonNight = BitmapFactory.decodeResource(context.getResources(), R.drawable.balloon_night);
    }

    public boolean isDayTime() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        return hour >= 6 && hour < 20;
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
    public boolean isNightTime() {
        return !isDayTime();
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
}