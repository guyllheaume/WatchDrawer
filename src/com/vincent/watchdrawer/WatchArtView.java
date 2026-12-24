package com.vincent.watchdrawer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Placeholder dessiné quand une montre n'a pas encore de photo liée :
 * un cadran simple, couleur stable dérivée du nom, bracelet haut/bas.
 */
final class WatchArtView extends View {
    private static final int[] DIALS = {
            0xFF17456F, 0xFFF1EADC, 0xFF20242A, 0xFF315F63,
            0xFFD9B878, 0xFFE8E2D4, 0xFF5B2A2A, 0xFF2E4A2E
    };
    private static final int[] STRAPS = {
            0xFF263746, 0xFF6D4C34, 0xFF777D84, 0xFF1D2C2E,
            0xFF4A3220, 0xFF2D2D2D, 0xFF3A2222, 0xFF223322
    };

    private final int dialColor;
    private final int strapColor;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    WatchArtView(Context ctx, String seed) {
        super(ctx);
        int idx = Math.abs(seed == null ? 0 : seed.hashCode()) % DIALS.length;
        dialColor = DIALS[idx];
        strapColor = STRAPS[idx];
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.34f;

        // Bracelet
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(strapColor);
        float strapW = r * 0.92f;
        RectF top = new RectF(cx - strapW / 2, cy - h * 0.48f, cx + strapW / 2, cy);
        RectF bottom = new RectF(cx - strapW / 2, cy, cx + strapW / 2, cy + h * 0.48f);
        canvas.drawRoundRect(top, 10, 10, paint);
        canvas.drawRoundRect(bottom, 10, 10, paint);

        // Boitier + cadran
        paint.setColor(0xFFC7CCD1);
        canvas.drawCircle(cx, cy, r * 1.08f, paint);
        paint.setColor(dialColor);
        canvas.drawCircle(cx, cy, r, paint);

        // Index
        boolean lightDial = Color.luminance(dialColor) > 0.55f;
        paint.setColor(lightDial ? 0xFF263746 : 0xFFFFF7E8);
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30 - 90);
            float x1 = cx + (float) Math.cos(a) * r * 0.82f;
            float y1 = cy + (float) Math.sin(a) * r * 0.82f;
            canvas.drawCircle(x1, y1, r * 0.045f, paint);
        }

        // Aiguilles 10h10
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(r * 0.09f);
        double hourA = Math.toRadians(-55);
        double minA = Math.toRadians(55);
        canvas.drawLine(cx, cy,
                cx + (float) Math.sin(hourA) * r * 0.52f,
                cy - (float) Math.cos(hourA) * r * 0.52f, paint);
        paint.setStrokeWidth(r * 0.07f);
        canvas.drawLine(cx, cy,
                cx + (float) Math.sin(minA) * r * 0.74f,
                cy - (float) Math.cos(minA) * r * 0.74f, paint);

        // Centre champagne
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE0C184);
        canvas.drawCircle(cx, cy, r * 0.09f, paint);
    }
}
