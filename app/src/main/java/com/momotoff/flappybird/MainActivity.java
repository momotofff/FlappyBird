package com.momotoff.flappybird;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Устанавливаем горизонтальную ориентацию
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        // Устанавливаем полноэкранный режим
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);

        // Создаем меню
        createMenu();
    }

    private void createMenu() {
        // Создаем вертикальный layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xFF87CEEB); // Голубой фон
        layout.setGravity(android.view.Gravity.CENTER);

        // Кнопка "Start Game"
        Button btnStart = new Button(this);
        btnStart.setText("Start Game");
        btnStart.setTextSize(24);
        btnStart.setBackgroundColor(0xFFFFFF00); // Желтый
        btnStart.setTextColor(0xFF000000); // Черный
        btnStart.setPadding(50, 30, 50, 30);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 50);
        btnStart.setLayoutParams(params);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Запускаем игровую активность
                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                startActivity(intent);
            }
        });

        // Кнопка "Exit"
        Button btnExit = new Button(this);
        btnExit.setText("Exit");
        btnExit.setTextSize(24);
        btnExit.setBackgroundColor(0xFFFF0000); // Красный
        btnExit.setTextColor(0xFFFFFFFF); // Белый
        btnExit.setPadding(50, 30, 50, 30);
        btnExit.setLayoutParams(params);

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем приложение
                finish();
            }
        });

        // Добавляем кнопки в layout
        layout.addView(btnStart);
        layout.addView(btnExit);

        setContentView(layout);
    }
}