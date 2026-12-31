package com.vincent.watchdrawer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Icônes du menu bas dessinées au trait, toutes à la même taille optique. */
final class NavIconView extends View {
    static final int DRAWER = 0, CALENDAR = 1, STATS = 2, SETTINGS = 3, PRECISION = 4, CAMERA = 5, TRASH = 6;

    private final int kind;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    NavIconView(Context ctx, int kind, int color, float strokePx) {
        super(ctx);
        this.kind = kind;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokePx);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        float u = Math.min(w, h);
        float cx = w / 2f, cy = h / 2f;
        float r = u * 0.36f;
        switch (kind) {
            case DRAWER: {
                float cell = r * 0.82f, gap = r * 0.28f, rad = r * 0.22f;
                for (int i = 0; i < 2; i++) {
                    for (int j = 0; j < 2; j++) {
                        float left = cx - cell - gap / 2 + j * (cell + gap);
                        float top = cy - cell - gap / 2 + i * (cell + gap);
                        c.drawRoundRect(new RectF(left, top, left + cell, top + cell),
                                rad, rad, paint);
                    }
                }
                break;
            }
            case CALENDAR: {
                RectF box = new RectF(cx - r, cy - r * 0.82f, cx + r, cy + r * 0.95f);
                c.drawRoundRect(box, r * 0.28f, r * 0.28f, paint);
                c.drawLine(box.left, cy - r * 0.32f, box.right, cy - r * 0.32f, paint);
                c.drawLine(cx - r * 0.52f, box.top - r * 0.22f, cx - r * 0.52f, box.top + r * 0.18f, paint);
                c.drawLine(cx + r * 0.52f, box.top - r * 0.22f, cx + r * 0.52f, box.top + r * 0.18f, paint);
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy + r * 0.34f, r * 0.13f, paint);
                paint.setStyle(Paint.Style.STROKE);
                break;
            }
            case STATS: {
                float base = cy + r * 0.9f;
                float[] heights = {0.75f, 1.25f, 1.0f};
                for (int i = 0; i < 3; i++) {
                    float x = cx + (i - 1) * r * 0.72f;
                    c.drawLine(x, base, x, base - r * heights[i], paint);
                }
                c.drawLine(cx - r * 1.05f, base, cx + r * 1.05f, base, paint);
                break;
            }
            case PRECISION: { // cadran + aiguilles
                c.drawCircle(cx, cy, r, paint);
                c.drawLine(cx, cy, cx, cy - r * 0.62f, paint);
                c.drawLine(cx, cy, cx + r * 0.45f, cy + r * 0.28f, paint);
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, r * 0.12f, paint);
                paint.setStyle(Paint.Style.STROKE);
                break;
            }
            case CAMERA: {
                RectF body = new RectF(cx - r, cy - r * 0.62f, cx + r, cy + r * 0.78f);
                c.drawRoundRect(body, r * 0.24f, r * 0.24f, paint);
                c.drawLine(cx - r * 0.34f, body.top, cx - r * 0.18f, body.top - r * 0.3f, paint);
                c.drawLine(cx - r * 0.18f, body.top - r * 0.3f, cx + r * 0.18f, body.top - r * 0.3f, paint);
                c.drawLine(cx + r * 0.18f, body.top - r * 0.3f, cx + r * 0.34f, body.top, paint);
                c.drawCircle(cx, cy + r * 0.08f, r * 0.34f, paint);
                break;
            }
            case TRASH: {
                c.drawLine(cx - r * 0.85f, cy - r * 0.62f, cx + r * 0.85f, cy - r * 0.62f, paint);
                c.drawLine(cx - r * 0.3f, cy - r * 0.62f, cx - r * 0.18f, cy - r * 0.92f, paint);
                c.drawLine(cx - r * 0.18f, cy - r * 0.92f, cx + r * 0.18f, cy - r * 0.92f, paint);
                c.drawLine(cx + r * 0.18f, cy - r * 0.92f, cx + r * 0.3f, cy - r * 0.62f, paint);
                c.drawLine(cx - r * 0.62f, cy - r * 0.62f, cx - r * 0.48f, cy + r * 0.92f, paint);
                c.drawLine(cx + r * 0.62f, cy - r * 0.62f, cx + r * 0.48f, cy + r * 0.92f, paint);
                c.drawLine(cx - r * 0.48f, cy + r * 0.92f, cx + r * 0.48f, cy + r * 0.92f, paint);
                c.drawLine(cx, cy - r * 0.28f, cx, cy + r * 0.58f, paint);
                break;
            }
            default: { // SETTINGS : engrenage simplifié, anneau + rayons + centre
                c.drawCircle(cx, cy, r * 0.52f, paint);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    float x1 = cx + (float) Math.cos(a) * r * 0.72f;
                    float y1 = cy + (float) Math.sin(a) * r * 0.72f;
                    float x2 = cx + (float) Math.cos(a) * r * 1.02f;
                    float y2 = cy + (float) Math.sin(a) * r * 1.02f;
                    c.drawLine(x1, y1, x2, y2, paint);
                }
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, r * 0.14f, paint);
                paint.setStyle(Paint.Style.STROKE);
                break;
            }
        }
    }
}
