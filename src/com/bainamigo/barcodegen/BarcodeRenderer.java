package com.bainamigo.barcodegen;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

/** Draws a Code 128 barcode with its text underneath into a Bitmap. */
public class BarcodeRenderer {

    public static Bitmap render(String text, int moduleWidth, int barHeight) {
        int[] widths = Code128.encode(text);
        int modules = 0;
        for (int w : widths) modules += w;

        int quiet = 10 * moduleWidth;           // quiet zone each side
        int textArea = moduleWidth * 14;
        int width = modules * moduleWidth + quiet * 2;
        int height = barHeight + textArea + moduleWidth * 4;

        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        canvas.drawColor(Color.WHITE);

        Paint bar = new Paint();
        bar.setColor(Color.BLACK);
        bar.setAntiAlias(false);

        int x = quiet;
        for (int i = 0; i < widths.length; i++) {
            int w = widths[i] * moduleWidth;
            if (i % 2 == 0) canvas.drawRect(x, moduleWidth * 2, x + w, moduleWidth * 2 + barHeight, bar);
            x += w;
        }

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(Color.BLACK);
        tp.setTypeface(Typeface.MONOSPACE);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTextSize(moduleWidth * 9f);
        tp.setLetterSpacing(0.15f);
        canvas.drawText(text, width / 2f, barHeight + moduleWidth * 2 + moduleWidth * 11f, tp);
        return bmp;
    }
}
