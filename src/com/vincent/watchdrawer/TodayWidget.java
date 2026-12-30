package com.vincent.watchdrawer;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.RemoteViews;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Widget unique « Montre du jour » : accès rapide au sélecteur du jour.
 * Anti-crash : le provider ne lit que des préférences légères écrites par
 * l'appli (nom + date + police/langue), jamais les données complètes ni
 * de photo. Fond adaptatif clair/sombre via values / values-night.
 *
 * Police : le lanceur gonfle le layout RemoteViews dans son propre
 * processus et ignore android:fontFamily pointant sur une police de
 * l'appli (constaté en 1.6.5 : Garamond choisie, widget en police
 * système). Le texte est donc rendu en bitmap ici, dans le processus
 * de l'appli, avec la vraie police choisie, puis posé en ImageView.
 * En cas d'échec du rendu, repli sur les layouts texte.
 */
public class TodayWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) update(ctx, mgr, id, mgr.getAppWidgetOptions(id));
    }

    @Override public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr,
            int id, Bundle options) {
        update(ctx, mgr, id, options);
    }

    static void updateAll(Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, TodayWidget.class));
            for (int id : ids) update(ctx, mgr, id, mgr.getAppWidgetOptions(id));
        } catch (Exception ignored) { }
    }

    private static void update(Context ctx, AppWidgetManager mgr, int id, Bundle options) {
        try {
            boolean en = Locale.getDefault().getLanguage().equals("en");
            int fontMode = 1; // défaut Garamond, corrigé à la 1re synchro de l'appli
            String subtitle = null;
            int wBg = 0, wTitle = 0, wSub = 0, wStroke = 0;
            try {
                SharedPreferences wp = ctx.getSharedPreferences("widget", Context.MODE_PRIVATE);
                int langMode = wp.getInt("langMode", 0);
                if (langMode == 2) en = true;
                else if (langMode == 1) en = false;
                fontMode = wp.getInt("fontMode", 1);
                wBg = wp.getInt("wBg", 0); wTitle = wp.getInt("wTitle", 0);
                wSub = wp.getInt("wSub", 0); wStroke = wp.getInt("wStroke", 0);
                String name = wp.getString("todayName", "");
                String date = wp.getString("todayDate", "");
                if (name != null && !name.isEmpty()
                        && LocalDate.now().toString().equals(date)) subtitle = name;
            } catch (Exception ignored) { }
            if (subtitle == null) subtitle = en ? "Tap to choose" : "Toucher pour choisir";
            String title = en ? "Watch of the day" : "Montre du jour";

            // Largeur portrait accordée par le lanceur (maxWidth), sinon 2x1.
            int widthDp = 170;
            if (options != null) {
                int maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0);
                int minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
                if (maxW > 0) widthDp = maxW;
                else if (minW > 0) widthDp = minW;
            }
            // Tailles nettement réduites vs 1.6.5 (19/15sp, illisible en 2x1).
            // Garamond paraît petite : +1sp sur le titre seulement.
            boolean garamond = fontMode == 1;
            float titleSp, subSp;
            if (widthDp >= 260) {          // 4x1 et plus
                titleSp = garamond ? 16f : 15f; subSp = garamond ? 13f : 12f;
            } else if (widthDp >= 205) {   // 3x1
                titleSp = garamond ? 15f : 14f; subSp = garamond ? 12f : 11.5f;
            } else {                       // 2x1, cas le plus fréquent
                titleSp = garamond ? 14f : 13f; subSp = garamond ? 11.5f : 11f;
            }

            RemoteViews views = null;
            try {
                Bitmap text = renderText(ctx, title, subtitle, fontMode,
                        widthDp, titleSp, subSp, wTitle, wSub);
                if (text != null) {
                    views = new RemoteViews(ctx.getPackageName(), R.layout.widget_pill);
                    views.setImageViewBitmap(R.id.widget_text, text);
                    if (wBg != 0) views.setImageViewBitmap(R.id.widget_bg,
                            renderPill(ctx, widthDp, wBg, wStroke));
                    views.setContentDescription(R.id.widget_root, title + ". " + subtitle);
                }
            } catch (Exception ignored) { views = null; }
            if (views == null) { // Repli texte, mêmes tailles réduites.
                views = new RemoteViews(ctx.getPackageName(),
                        garamond ? R.layout.widget_pill_text
                                 : R.layout.widget_pill_system);
                if (wTitle != 0) views.setTextColor(R.id.widget_title, wTitle);
                if (wSub != 0) views.setTextColor(R.id.widget_subtitle, wSub);
                views.setTextViewText(R.id.widget_title, title);
                views.setTextViewText(R.id.widget_subtitle, subtitle);
                views.setTextViewTextSize(R.id.widget_title,
                        TypedValue.COMPLEX_UNIT_SP, titleSp);
                views.setTextViewTextSize(R.id.widget_subtitle,
                        TypedValue.COMPLEX_UNIT_SP, subSp);
            }
            Intent intent = new Intent(ctx, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("chooseToday", true);
            PendingIntent pi = PendingIntent.getActivity(ctx, id, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_root, pi);
            mgr.updateAppWidget(id, views);
        } catch (Exception ignored) {
            // Jamais de crash depuis le widget : au pire, il reste tel quel.
        }
    }

    /** Pilule aux couleurs du thème choisi, synchronisées par l'appli. */
    private static Bitmap renderPill(Context ctx, int widthDp, int bg, int stroke) {
        float d = ctx.getResources().getDisplayMetrics().density;
        int w = Math.max(80, Math.round(widthDp * d)), h = Math.round(62 * d);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        android.graphics.RectF r = new android.graphics.RectF(1.5f * d, 1.5f * d, w - 1.5f * d, h - 1.5f * d);
        p.setStyle(Paint.Style.FILL); p.setColor(bg);
        c.drawRoundRect(r, h / 2f, h / 2f, p);
        if (stroke != 0) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3 * d); p.setColor(stroke);
            c.drawRoundRect(r, h / 2f, h / 2f, p);
        }
        return bmp;
    }

    /** Rend titre + sous-titre dans la police choisie, couleurs du thème. */
    private static Bitmap renderText(Context ctx, String title, String subtitle,
            int fontMode, int widthDp, float titleSp, float subSp, int wTitle, int wSub) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float density = dm.density;
        // Zone texte : largeur widget moins paddings (12+12), icône 30, marge 8.
        int textWidthDp = Math.max(70, widthDp - 62);
        int w = Math.round(textWidthDp * density);
        int h = Math.round(46 * density);
        boolean night = (ctx.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Typeface titleFace, subFace;
        if (fontMode == 1) {
            titleFace = ctx.getResources().getFont(R.font.eb_garamond_bold);
            subFace = ctx.getResources().getFont(R.font.eb_garamond);
        } else if (fontMode == 2) {
            titleFace = Typeface.DEFAULT_BOLD;
            subFace = Typeface.DEFAULT;
        } else {
            titleFace = ctx.getResources().getFont(R.font.inter_semibold);
            subFace = ctx.getResources().getFont(R.font.inter);
        }
        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setTypeface(titleFace);
        titlePaint.setTextSize(titleSp * dm.scaledDensity);
        titlePaint.setColor(wTitle != 0 ? wTitle : night ? 0xFFFAF7F0 : 0xFF1D2C44);
        TextPaint subPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setTypeface(subFace);
        subPaint.setTextSize(subSp * dm.scaledDensity);
        subPaint.setColor(wSub != 0 ? wSub : night ? 0xFFC9D2DE : 0xFF5A6B80);
        CharSequence t = TextUtils.ellipsize(title, titlePaint, w, TextUtils.TruncateAt.END);
        CharSequence s = TextUtils.ellipsize(subtitle, subPaint, w, TextUtils.TruncateAt.END);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        float titleBaseline = -titlePaint.ascent();
        canvas.drawText(t, 0, t.length(), 0, titleBaseline, titlePaint);
        float subBaseline = titleBaseline + titlePaint.descent()
                + 2 * density - subPaint.ascent();
        if (subBaseline + subPaint.descent() > h)
            subBaseline = h - subPaint.descent();
        canvas.drawText(s, 0, s.length(), 0, subBaseline, subPaint);
        return bmp;
    }
}
