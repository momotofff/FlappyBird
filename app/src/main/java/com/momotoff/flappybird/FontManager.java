package com.momotoff.flappybird;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.widget.TextView;

public class FontManager {
    private static Typeface maruMonicaFont;

    public static void initialize(Context context) {
        if (maruMonicaFont == null) {
            maruMonicaFont = Typeface.createFromAsset(context.getAssets(), "fonts/maru_monica.ttf");
        }
    }

    public static Typeface getMaruMonicaFont() {
        return maruMonicaFont;
    }

    public static void setMaruMonicaFont(TextView textView) {
        if (maruMonicaFont != null) {
            textView.setTypeface(maruMonicaFont);
        }
    }

    public static void setMaruMonicaFont(Paint paint) {
        if (maruMonicaFont != null) {
            paint.setTypeface(maruMonicaFont);
        }
    }
}