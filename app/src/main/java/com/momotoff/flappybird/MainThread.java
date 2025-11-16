package com.momotoff.flappybird;

import android.graphics.Canvas;
import android.view.SurfaceHolder;

public class MainThread extends Thread {
    private SurfaceHolder surfaceHolder;
    private GameView gameView;
    private boolean running;
    private static final int MAX_FPS = 60;
    private static final long OPTIMAL_TIME = 1000000000 / MAX_FPS;

    public MainThread(SurfaceHolder surfaceHolder, GameView gameView) {
        this.surfaceHolder = surfaceHolder;
        this.gameView = gameView;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    @Override
    public void run() {
        long startTime;
        long updateDuration;
        long sleepTime;

        while (running) {
            startTime = System.nanoTime();

            // Оптимизированный рендеринг
            Canvas canvas = null;
            try {
                canvas = surfaceHolder.lockCanvas();
                if (canvas != null) {
                    synchronized (surfaceHolder) {
                        gameView.update();
                        gameView.draw(canvas);
                    }
                }
            } finally {
                if (canvas != null) {
                    surfaceHolder.unlockCanvasAndPost(canvas);
                }
            }

            // Точный контроль FPS
            updateDuration = System.nanoTime() - startTime;
            sleepTime = (OPTIMAL_TIME - updateDuration) / 1000000;

            if (sleepTime > 0) {
                try {
                    sleep(sleepTime);
                } catch (InterruptedException e) {
                    // Игнорируем
                }
            }
        }
    }
}