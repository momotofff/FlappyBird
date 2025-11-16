package com.momotoff.flappybird;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.yandex.mobile.ads.banner.BannerAdEventListener;
import com.yandex.mobile.ads.banner.BannerAdSize;
import com.yandex.mobile.ads.banner.BannerAdView;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.common.InitializationListener;
import com.yandex.mobile.ads.common.MobileAds;

public class MainActivity extends Activity implements MainMenuView.MainMenuListener {

    private TimeManager timeManager;
    private MainMenuView menuView;
    private FrameLayout container;
    private BannerAdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // РАННЯЯ загрузка шрифта
        try {
            FontManager.initialize(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Инициализация Yandex Mobile Ads
        MobileAds.initialize(this, new InitializationListener() {
            @Override
            public void onInitializationCompleted() {
                Log.d("AD_DEBUG", "✅ Yandex Ads инициализированы");
            }
        });

        // РАННЯЯ предзагрузка изображений
        timeManager = new TimeManager(this);

        // Устанавливаем полноэкранный режим
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);

        // Создаем контейнер для MainMenuView и баннера
        container = new FrameLayout(this);
        setContentView(container);

        // 1. СНАЧАЛА создаем и добавляем баннер
        setupAdBanner();

        // 2. ПОТОМ создаем и добавляем игровое меню
        menuView = new MainMenuView(this, this, timeManager);
        container.addView(menuView);

        // 3. Убедимся, что баннер поверх меню
        if (adView != null) {
            adView.bringToFront();
        }
    }

    private void setupAdBanner() {
        try {
            // Создаем баннер
            adView = new BannerAdView(this);
            adView.setAdUnitId("R-M-17753648-1");

            // Получаем размеры экрана
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int screenWidth = metrics.widthPixels;
            int screenHeight = metrics.heightPixels;
            int bannerHeight = (int)(screenHeight * 0.1f);

            // Размер баннера
            adView.setAdSize(BannerAdSize.inlineSize(this, screenWidth, bannerHeight));

            // Настройки видимости
            adView.setVisibility(View.VISIBLE);
            adView.setBackgroundColor(Color.RED); // ВРЕМЕННО: красный фон для видимости

            // Добавляем слушатель для отладки
            adView.setBannerAdEventListener(new BannerAdEventListener() {
                @Override
                public void onAdLoaded() {
                    Log.d("AD_DEBUG", "✅ Баннер загружен успешно");
                    adView.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAdFailedToLoad(AdRequestError error) {
                    Log.e("AD_DEBUG", "❌ Ошибка загрузки: " + error.getDescription());
                }

                @Override
                public void onAdClicked() {
                    Log.d("AD_DEBUG", "👆 Баннер кликнули");
                }

                @Override
                public void onLeftApplication() {}

                @Override
                public void onReturnedToApplication() {}

                @Override
                public void onImpression(ImpressionData impressionData) {
                    Log.d("AD_DEBUG", "👀 Показ баннера");
                }
            });

            // Layout параметры
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            params.gravity = Gravity.BOTTOM;
            adView.setLayoutParams(params);

            // Добавляем баннер в контейнер
            container.addView(adView);
            Log.d("AD_DEBUG", "✅ Баннер создан и добавлен в контейнер");

            // Загружаем рекламу
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);

        } catch (Exception e) {
            Log.e("AD_DEBUG", "💥 Ошибка создания баннера: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adView != null) {
            adView.destroy();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (adView != null) {
            adView.destroy();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    // Реализация методов интерфейса MainMenuListener
    @Override
    public void onStartGame() {
        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onExitGame() {
        finish();
    }
}