package com.vincent.watchdrawer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.List;

/** Camembert de rotation : une part par montre portée, couleurs légendées. */
final class PieView extends View {
    static final int[] COLORS = {
            0xFFD98A5F, 0xFF39D0C4, 0xFFE0C184, 0xFFC96A7A, 0xFF7FA8C9,
            0xFF9DBE7A, 0xFFB48AC9, 0xFFCFD6DD, 0xFF8A6D4B, 0xFF5F7A8A,
    };

    private final List<Integer> values;
    private final int holeColor;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    PieView(Context ctx, List<Integer> values, int holeColor) {
        super(ctx);
        this.values = values;
        this.holeColor = holeColor;
    }

    int sliceAt(float x, float y) {
        int total = 0;
        for (int v : values) total += v;
        if (total == 0) return -1;
        double dx = x - getWidth() / 2.0, dy = y - getHeight() / 2.0;
        double dist = Math.hypot(dx, dy);
        float size = Math.min(getWidth(), getHeight());
        if (dist < size * 0.30f || dist > size / 2f) return -1;
        double angle = Math.toDegrees(Math.atan2(dy, dx)) + 90;
        if (angle < 0) angle += 360;
        float start = 0;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) == 0) continue;
            float sweep = values.get(i) * 360f / total;
            if (angle >= start && angle < start + sweep) return i;
            start += sweep;
        }
        return -1;
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int total = 0;
        for (int v : values) total += v;
        if (total == 0) return;
        float size = Math.min(getWidth(), getHeight());
        float left = (getWidth() - size) / 2f, top = (getHeight() - size) / 2f;
        RectF box = new RectF(left + 4, top + 4, left + size - 4, top + size - 4);
        float start = -90f;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) == 0) continue;
            float sweep = values.get(i) * 360f / total;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(COLORS[i % COLORS.length]);
            c.drawArc(box, start, sweep, true, paint);
            start += sweep;
        }
        // Anneau plutôt que disque plein : plus léger, total lisible au centre par la légende.
        paint.setColor(holeColor);
        float hole = size * 0.30f;
        c.drawCircle(getWidth() / 2f, getHeight() / 2f, hole, paint);
    }
}
