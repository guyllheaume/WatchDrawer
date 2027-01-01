package com.vincent.watchdrawer;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Watch Drawer 2.2.4 — tiroir, fiche, calendrier, stats.
 * UI 100 % programmatique, aucune dépendance, données 100 % locales.
 * Photos et documents référencés (URI persistante), jamais copiés.
 */
public class MainActivity extends Activity {

    // Palette resserrée (Vincent) : pas d’accent libre. Clair = fond blanc/coquille,
    // matière en secondaire ; sombre = fond matière, secondaire blanc/coquille.
    // GOLD garde son nom historique : c’est le secondaire/accent de la palette.
    // Les anciennes couleurs d’accent restent dans le code, invisibles dans l’interface.
    private int BG, SURFACE, SURFACE2, BORDER, NAV, HERO, GOLD, GOLD_DARK, TEXT, TEXT2;
    // Secondaire coquille d’œuf (demande Vincent) : police et cadres contrastés.
    static final int EGGSHELL = 0xFFF3E9D2;
    static final int EGGSHELL2 = 0xFFE3D3B4;
    static final int TEAL = 0xFF315F63;

    // {nom, fond, surface, surface2, bordure, menu, héros}
    static final Object[][] BG_OPTIONS = {
            {"Havane", 0xFF2E1B0F, 0xFF452C18, 0xFF50341E, 0xFF96663A, 0xFF382214, 0xFF573A22},
            {"Charbon", 0xFF141210, 0xFF241F19, 0xFF2E2820, 0xFF6B583D, 0xFF1D1A16, 0xFF3D3222},
            {"Bleu nuit", 0xFF101722, 0xFF1B2637, 0xFF22314A, 0xFF40536E, 0xFF16202F, 0xFF24344E},
            {"Vert bouteille", 0xFF122019, 0xFF1D3026, 0xFF243B2E, 0xFF42604E, 0xFF182820, 0xFF2A4436},
            {"Copper", 0xFF33190D, 0xFF4E2A16, 0xFF5C341E, 0xFFC47B4A, 0xFF3E2010, 0xFF6B3E22},
    };
    static final Object[][] LIGHT_BG_OPTIONS = {
            {"Blanc naturel", 0xFFFAF7F0, 0xFFFFFDF8, 0xFFF1EADC, 0xFFFBF4E3},
            {"Coquille d’œuf", 0xFFEBD9B4, 0xFFF6EAD0, 0xFFE2CFA3, 0xFFF3E9D2},
    };
    // Encre et cadres du thème clair : les quatre matières des fonds sombres.
    static final Object[][] INK_OPTIONS = {
            {"Havane", 0xFF4A3520},
            {"Charbon", 0xFF26231F},
            {"Bleu nuit", 0xFF1D2C44},
            {"Vert bouteille", 0xFF1F3A2E},
            {"Copper", 0xFF6B3418},
    };

    private SharedPreferences uiPrefs;
    private int themeMode = 0;      // 0 sombre, 1 clair old money, 2 système
    private int materialIndex = 0;  // matière unique : fond sombre, encre claire
    private int paperIndex = 1;     // papier unique : fond clair, secondaire sombre (0 blanc, 1 coquille)
    private int fontMode = 0;       // 0 Inter, 1 EB Garamond, 2 Système (police perso installée)
    private String userName = "";   // nom affiché dans la salutation
    private boolean reminderMorningOn = true, reminderEveningOn = true;
    private String reminderMorningTime = "08:00", reminderEveningTime = "20:00";
    private final java.util.Set<String> calendarTagFilters = new java.util.HashSet<>();
    private boolean calendarTagAnd = true;
    private Typeface garamond, garamondBold, garamondItalic;
    private Typeface inter, interMedium, interSemibold, interBold, interItalic;
    private String focusField = ""; // champ à caler à l’ouverture de l’édition
    private int density = 2;        // 2, 3, 4 par ligne, 1 = liste, 5 = boîte
    private final List<Integer> displayOrder = new ArrayList<>();
    private int zoomPct = 100;      // zoom d'interface 85-115 %
    private int langMode = 0;       // 0 système, 1 français, 2 English

    private boolean english() {
        return langMode == 2
                || (langMode == 0 && Locale.getDefault().getLanguage().equals("en"));
    }

    private Locale loc() { return english() ? Locale.ENGLISH : Locale.FRENCH; }

    private String tr(String s) { return english() ? Strings.translate(s) : s; }

    /** EB Garamond embarquée, licence OFL dans assets/licenses. Repli serif système. */
    private Typeface garamond(boolean bold, boolean italic) {
        try {
            // Même ressource res/font que le widget : une seule copie dans l'APK.
            if (italic) {
                if (garamondItalic == null)
                    garamondItalic = getResources().getFont(R.font.eb_garamond_italic);
                return garamondItalic;
            }
            if (bold) {
                if (garamondBold == null)
                    garamondBold = getResources().getFont(R.font.eb_garamond_bold);
                return garamondBold;
            }
            if (garamond == null)
                garamond = getResources().getFont(R.font.eb_garamond);
            return garamond;
        } catch (Exception e) {
            return Typeface.create("serif", italic ? Typeface.ITALIC
                    : bold ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    /** Inter embarquée (OFL), subset latin. Repli sans système. */
    private Typeface inter(int weight, boolean italic) {
        try {
            if (italic) {
                if (interItalic == null)
                    interItalic = getResources().getFont(R.font.inter_italic);
                return interItalic;
            }
            switch (weight) {
                case 500:
                    if (interMedium == null)
                        interMedium = getResources().getFont(R.font.inter_medium);
                    return interMedium;
                case 600:
                    if (interSemibold == null)
                        interSemibold = getResources().getFont(R.font.inter_semibold);
                    return interSemibold;
                case 700:
                    if (interBold == null)
                        interBold = getResources().getFont(R.font.inter_bold);
                    return interBold;
                default:
                    if (inter == null)
                        inter = getResources().getFont(R.font.inter);
                    return inter;
            }
        } catch (Exception e) {
            return Typeface.create(Typeface.DEFAULT,
                    italic ? Typeface.ITALIC : weight >= 600 ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private Typeface appTypeface(boolean bold) {
        if (fontMode == 1) return garamond(bold, false);
        if (fontMode == 2) return Typeface.create(Typeface.DEFAULT,
                bold ? Typeface.BOLD : Typeface.NORMAL);
        return inter(bold ? 600 : 400, false);
    }

    /** Titres : Garamond éditoriale ou Inter Medium/Bold selon le choix. */
    private Typeface displayTypeface(boolean bold) {
        if (fontMode == 1) return garamond(bold, false);
        if (fontMode == 2) return Typeface.create(Typeface.DEFAULT,
                bold ? Typeface.BOLD : Typeface.NORMAL);
        return inter(bold ? 700 : 500, false);
    }

    private Typeface italicTypeface() {
        if (fontMode == 1) return garamond(false, true);
        if (fontMode == 2) return Typeface.create(Typeface.DEFAULT, Typeface.ITALIC);
        return inter(400, true);
    }

    private String greeting() {
        int hour = java.time.LocalTime.now().getHour();
        String hello = hour >= 23 || hour < 5 ? "Bonne nuit"
                : hour >= 18 ? "Bonsoir" : "Bonjour";
        String name = userName == null ? "" : userName.trim();
        return name.isEmpty() ? hello : hello + ", " + name;
    }

    /** Coût par porté plafonné au prix d'achat : jamais plus que la montre. */
    private double costPerWear(double price, double days) {
        if (price <= 0) return 0;
        if (days <= 0) return price;
        return Math.min(price, price / days);
    }

    /** Texte lisible sur un fond donné : clair sur foncé, foncé sur clair. */
    private int contrastOn(int bg) {
        double r = ((bg >> 16) & 0xFF) / 255.0;
        double g = ((bg >> 8) & 0xFF) / 255.0;
        double b = (bg & 0xFF) / 255.0;
        double lum = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return lum > 0.55 ? TEXT : 0xFFFFFFFF;
    }

    private String tagsLabel(List<String> tags) {
        StringBuilder sb = new StringBuilder();
        for (String t : tags) {
            if (sb.length() > 0) sb.append("  ");
            sb.append("#").append(t);
        }
        return sb.toString();
    }

    /** Bouton enregistrer flottant : rond, disquette dessinée, discret, bas à droite. */
    private View floatingSave(Runnable action) {
        FrameLayout fab = new FrameLayout(this);
        fab.setBackground(roundedStroke(GOLD, BORDER, 999, 1));
        fab.setElevation(dp(8));
        fab.setContentDescription(tr("Enregistrer"));
        View icon = new View(this) {
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                float w = getWidth(), h = getHeight();
                float x = w * 0.26f, y = h * 0.24f, s = w * 0.48f;
                android.graphics.Path body = new android.graphics.Path();
                body.moveTo(x, y);
                body.lineTo(x + s * 0.78f, y);
                body.lineTo(x + s, y + s * 0.22f);
                body.lineTo(x + s, y + s);
                body.lineTo(x, y + s);
                body.close();
                p.setColor(GOLD_DARK);
                canvas.drawPath(body, p);
                p.setColor(GOLD);
                canvas.drawRect(x + s * 0.18f, y + s * 0.06f, x + s * 0.72f, y + s * 0.38f, p);
                canvas.drawRect(x + s * 0.16f, y + s * 0.56f, x + s * 0.84f, y + s * 0.94f, p);
                p.setColor(GOLD_DARK);
                canvas.drawRect(x + s * 0.58f, y + s * 0.12f, x + s * 0.66f, y + s * 0.32f, p);
            }
        };
        fab.addView(icon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        fab.setOnClickListener(v -> action.run());
        fab.setOnApplyWindowInsetsListener((v, insets) -> {
            int ime = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
            v.setTranslationY(ime > 0 ? -ime : 0);
            return insets;
        });
        return fab;
    }

    /** Fenêtre contextuelle maison : forme, couleurs et police de l’appli,
     *  glisse depuis le bas comme un tiroir qu’on tire, repart en sens inverse. */
    private class Dlg {
        private String titleText, messageText;
        private View customView;
        private CharSequence[] items;
        private boolean[] multiChecked;
        private android.content.DialogInterface.OnClickListener itemsListener;
        private android.content.DialogInterface.OnMultiChoiceClickListener multiListener;
        private String positiveText, negativeText, neutralText;
        private android.content.DialogInterface.OnClickListener positiveListener,
                negativeListener, neutralListener;
        private android.app.Dialog dialog;
        private LinearLayout sheet;
        private boolean closing;

        Dlg setTitle(CharSequence t) { titleText = t == null ? null : tr(t.toString()); return this; }
        Dlg setMessage(CharSequence m) { messageText = m == null ? null : tr(m.toString()); return this; }
        Dlg setView(View v) { customView = v; return this; }
        Dlg setItems(CharSequence[] labels,
                     android.content.DialogInterface.OnClickListener l) {
            items = labels; itemsListener = l; return this;
        }
        Dlg setMultiChoiceItems(CharSequence[] labels, boolean[] checked,
                                android.content.DialogInterface.OnMultiChoiceClickListener l) {
            items = labels; multiChecked = checked; multiListener = l; return this;
        }
        Dlg setPositiveButton(CharSequence t,
                              android.content.DialogInterface.OnClickListener l) {
            positiveText = tr(t.toString()); positiveListener = l; return this;
        }
        Dlg setNegativeButton(CharSequence t,
                              android.content.DialogInterface.OnClickListener l) {
            negativeText = tr(t.toString()); negativeListener = l; return this;
        }
        Dlg setNeutralButton(CharSequence t,
                             android.content.DialogInterface.OnClickListener l) {
            neutralText = tr(t.toString()); neutralListener = l; return this;
        }

        void dismiss() { close(); }
        private void close() {
            if (dialog == null || closing) return;
            closing = true;
            sheet.animate().translationY(sheet.getHeight() + dp(40))
                    .setDuration(220)
                    .setInterpolator(new android.view.animation.AccelerateInterpolator())
                    .withEndAction(() -> dialog.dismiss()).start();
        }

        void show() {
            dialog = new android.app.Dialog(MainActivity.this);
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            FrameLayout root = new FrameLayout(MainActivity.this);
            root.setPadding(dp(10), 0, dp(10), dp(10));
            sheet = column();
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(SURFACE);
            bg.setCornerRadii(new float[]{dp(28), dp(28), dp(28), dp(28), dp(24), dp(24), dp(24), dp(24)});
            bg.setStroke(dp(1), BORDER);
            sheet.setBackground(bg);
            sheet.setPadding(dp(20), dp(12), dp(20), dp(18));
            // Poignée du tiroir
            View handle = new View(MainActivity.this);
            handle.setBackground(rounded(BORDER, 0, 999));
            LinearLayout handleRow = new LinearLayout(MainActivity.this);
            handleRow.setGravity(Gravity.CENTER_HORIZONTAL);
            handleRow.addView(handle, new LinearLayout.LayoutParams(dp(52), dp(5)));
            sheet.addView(handleRow, matchWrap());
            spacer(sheet, 12);
            // Poignée glissable : tirer vers le bas rabat la fenêtre.
            handleRow.setPadding(0, dp(6), 0, dp(6));
            handleRow.setOnTouchListener(new View.OnTouchListener() {
                private float startY;
                @Override public boolean onTouch(View v, android.view.MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case android.view.MotionEvent.ACTION_DOWN:
                            startY = e.getRawY();
                            sheet.animate().cancel();
                            return true;
                        case android.view.MotionEvent.ACTION_MOVE:
                            float dy = Math.max(0, e.getRawY() - startY);
                            sheet.setTranslationY(dy);
                            return true;
                        case android.view.MotionEvent.ACTION_UP:
                        case android.view.MotionEvent.ACTION_CANCEL:
                            if (sheet.getTranslationY() > dp(110)) {
                                close();
                            } else {
                                sheet.animate().translationY(0).setDuration(180)
                                        .setInterpolator(new android.view.animation.DecelerateInterpolator())
                                        .start();
                            }
                            return true;
                        default:
                            return false;
                    }
                }
            });
            if (titleText != null) {
                TextView t = text(titleText, 21, TEXT, false);
                t.setTypeface(displayTypeface(false));
                sheet.addView(t);
                spacer(sheet, 6);
            }
            if (messageText != null) {
                sheet.addView(text(messageText, 14, TEXT2, false));
                spacer(sheet, 10);
            }
            if (customView != null) {
                if (customView.getParent() != null) {
                    ((ViewGroup) customView.getParent()).removeView(customView);
                }
                if (customView instanceof ScrollView) {
                    int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.50f);
                    sheet.addView(customView, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, maxH));
                } else {
                    sheet.addView(customView, matchWrap());
                }
                spacer(sheet, 8);
            }
            if (items != null) {
                LinearLayout list = column();
                for (int i = 0; i < items.length; i++) {
                    final int idx = i;
                    LinearLayout row = new LinearLayout(MainActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(14), dp(13), dp(14), dp(13));
                    if (multiChecked != null) {
                        TextView check = text(multiChecked[i] ? "✓" : "", 15,
                                multiChecked[i] ? GOLD_DARK : TEXT2, true);
                        check.setGravity(Gravity.CENTER);
                        check.setBackground(rounded(multiChecked[i] ? GOLD : SURFACE2, BORDER, 999));
                        row.addView(check, new LinearLayout.LayoutParams(dp(32), dp(32)));
                        spacerH(row, 12);
                        row.setBackground(rounded(multiChecked[i] ? HERO : SURFACE2,
                                multiChecked[i] ? GOLD : BORDER, 16));
                        row.addView(text(tr(items[i].toString()), 15, TEXT, false),
                                new LinearLayout.LayoutParams(0,
                                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        row.setOnClickListener(v -> {
                            multiChecked[idx] = !multiChecked[idx];
                            if (multiListener != null) {
                                multiListener.onClick(dialog, idx, multiChecked[idx]);
                            }
                            check.setText(multiChecked[idx] ? "✓" : "");
                            check.setTextColor(multiChecked[idx] ? GOLD_DARK : TEXT2);
                            check.setBackground(rounded(
                                    multiChecked[idx] ? GOLD : SURFACE2, BORDER, 999));
                            row.setBackground(rounded(multiChecked[idx] ? HERO : SURFACE2,
                                    multiChecked[idx] ? GOLD : BORDER, 16));
                        });
                    } else {
                        row.setBackground(rounded(SURFACE2, BORDER, 16));
                        row.addView(text(tr(items[i].toString()), 15, TEXT, false),
                                new LinearLayout.LayoutParams(0,
                                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        row.addView(text("›", 20, GOLD, true));
                        row.setOnClickListener(v -> {
                            close();
                            if (itemsListener != null) itemsListener.onClick(dialog, idx);
                        });
                    }
                    list.addView(row, matchWrap());
                    spacer(list, 8);
                }
                ScrollView scrollItems = new ScrollView(MainActivity.this);
                scrollItems.addView(list);
                int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.52f);
                sheet.addView(scrollItems, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) {{
                    height = Math.min(maxH, dp(64) * items.length);
                }});
                spacer(sheet, 6);
            }
            LinearLayout buttons = new LinearLayout(MainActivity.this);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            if (negativeText != null) {
                Button b = button(negativeText, false);
                b.setOnClickListener(v -> {
                    close();
                    if (negativeListener != null) negativeListener.onClick(dialog, -2);
                });
                buttons.addView(b, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                spacerH(buttons, 10);
            }
            if (neutralText != null) {
                Button b = button(neutralText, false);
                b.setOnClickListener(v -> {
                    close();
                    if (neutralListener != null) neutralListener.onClick(dialog, -3);
                });
                buttons.addView(b, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                spacerH(buttons, 10);
            }
            boolean saveFab = positiveText != null
                    && (positiveText.equals(tr("Enregistrer")));
            if (positiveText != null && !saveFab) {
                Button b = button(positiveText, true);
                b.setOnClickListener(v -> {
                    close();
                    if (positiveListener != null) positiveListener.onClick(dialog, -1);
                });
                buttons.addView(b, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            if (buttons.getChildCount() > 0) sheet.addView(buttons, matchWrap());
            if (saveFab) spacer(sheet, 54);
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sheetLp.gravity = Gravity.BOTTOM;
            root.addView(sheet, sheetLp);
            if (saveFab) {
                View fab = floatingSave(() -> {
                    close();
                    if (positiveListener != null) positiveListener.onClick(dialog, -1);
                });
                FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(dp(58), dp(58));
                fabLp.gravity = Gravity.BOTTOM | Gravity.END;
                fabLp.setMargins(0, 0, dp(18), dp(18));
                root.addView(fab, fabLp);
                fab.setTranslationY(900);
                fab.post(() -> fab.animate().translationY(0).setDuration(300)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f))
                        .start());
            }
            dialog.setContentView(root);
            android.view.Window win = dialog.getWindow();
            if (win != null) {
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                win.setGravity(Gravity.BOTTOM);
                win.setDimAmount(0.45f);
                win.setSoftInputMode(android.view.WindowManager.LayoutParams
                        .SOFT_INPUT_ADJUST_RESIZE);
            }
            dialog.setOnCancelListener(d -> close());
            dialog.show();
            // Ouverture type tiroir : glisse depuis le bas.
            sheet.setTranslationY(900);
            sheet.post(() -> sheet.animate().translationY(0).setDuration(300)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f))
                    .start());
        }
    }
    private int insetTop = 0;       // zones système Android (px), lues via WindowInsets
    private int insetBottom = 0;
    private int lastInsetTop = -1, lastInsetBottom = -1;
    private int imeBottom = 0;
    private ScrollView currentScroll;
    private final Map<String,Integer> scrollPositions = new HashMap<>();
    private boolean preserveScroll = false;
    private LinearLayout currentScrollInner;
    private FrameLayout rootView;

    private float zoom() { return zoomPct / 100f; }

    private void loadAppearance() {
        uiPrefs = getSharedPreferences("ui", MODE_PRIVATE);
        themeMode = clamp(uiPrefs.getInt("theme", 0), 3);
        // Migration douce : material/paper reprennent les anciennes clés ink/lightBg.
        materialIndex = clamp(uiPrefs.getInt("material",
                clamp(uiPrefs.getInt("ink", 0), INK_OPTIONS.length)), INK_OPTIONS.length);
        paperIndex = clamp(uiPrefs.getInt("paper",
                clamp(uiPrefs.getInt("lightBg", 1), 2)), 2);
        fontMode = clamp(uiPrefs.getInt("font", 0), 3);
        userName = uiPrefs.getString("userName", "");
        reminderMorningOn = uiPrefs.getBoolean("reminderMorningOn", true);
        reminderEveningOn = uiPrefs.getBoolean("reminderEveningOn", true);
        reminderMorningTime = uiPrefs.getString("reminderMorningTime", "08:00");
        reminderEveningTime = uiPrefs.getString("reminderEveningTime", "20:00");
        density = uiPrefs.getInt("density", 2);
        if (density != 1 && density != 2 && density != 3 && density != 4 && density != 5) density = 2;
        displayOrder.clear();
        for (String part : uiPrefs.getString("displayOrder", "2,3,4,1,5").split(",")) {
            try {
                int v = Integer.parseInt(part.trim());
                if ((v == 1 || v == 2 || v == 3 || v == 4 || v == 5)
                        && !displayOrder.contains(v)) displayOrder.add(v);
            } catch (Exception ignored) { }
        }
        for (int v : new int[]{2, 3, 4, 1, 5}) if (!displayOrder.contains(v)) displayOrder.add(v);
        zoomPct = Math.max(85, Math.min(115, uiPrefs.getInt("zoom", 100)));
        langMode = clamp(uiPrefs.getInt("lang", 0), 3);
        applyPalette();
    }

    private int clamp(int v, int len) { return Math.max(0, Math.min(len - 1, v)); }

    private static int blend(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private boolean effectiveLight() {
        if (themeMode == 1) return true;
        if (themeMode == 2) {
            int night = getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return night != android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }
        return false;
    }

    private void applyPalette() {
        if (effectiveLight()) {
            // Clair : fond blanc naturel / coquille d’œuf, tout le secondaire
            // et l’accent dans la matière choisie.
            Object[] lb = LIGHT_BG_OPTIONS[paperIndex];
            int ink = (int) INK_OPTIONS[materialIndex][1];
            BG = (int) lb[1]; SURFACE = (int) lb[2];
            HERO = blend(ink, BG, 0.90f); NAV = SURFACE;
            // Secondaire dérivé papier+matière : blanc naturel = teinte
            // matière (comme l'encadré montre du jour), jamais coquille ;
            // coquille choisie = sa teinte chaude conservée.
            SURFACE2 = paperIndex == 0 ? HERO : (int) lb[3];
            BORDER = blend(ink, BG, 0.45f);
            TEXT = ink;
            TEXT2 = blend(ink, BG, 0.32f);
            GOLD = ink;
            GOLD_DARK = BG;
        } else {
            // Sombre : fond dans une des quatre matières, secondaire et accent
            // en blanc naturel ou coquille d’œuf.
            Object[] b = BG_OPTIONS[materialIndex];
            int secondary = paperIndex == 0 ? 0xFFFAF7F0 : EGGSHELL;
            BG = (int) b[1]; SURFACE = (int) b[2]; SURFACE2 = (int) b[3];
            NAV = (int) b[5]; HERO = (int) b[6];
            BORDER = blend(secondary, BG, 0.58f);
            TEXT = secondary;
            TEXT2 = blend(secondary, BG, 0.28f);
            GOLD = secondary;
            GOLD_DARK = BG;
        }
        applyStatusBarAppearance();
    }

    /** Icônes de barre de statut : sombres en thème clair. Jamais avant l’affichage. */
    private void applyStatusBarAppearance() {
        if (rootView == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController c = getWindow().getInsetsController();
                if (c != null) c.setSystemBarsAppearance(
                        effectiveLight()
                                ? android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS : 0,
                        android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } catch (Exception ignored) {
            // La barre de statut ne doit jamais empêcher l’appli de s’ouvrir.
        }
    }

    private String displayOrderString() {
        StringBuilder sb = new StringBuilder();
        for (int v : displayOrder) {
            if (sb.length() > 0) sb.append(",");
            sb.append(v);
        }
        return sb.toString();
    }

    private void saveAppearance() {
        uiPrefs.edit().putInt("theme", themeMode)
                .remove("lightBg").remove("ink").remove("bg").remove("accent")
                .remove("darkSecondary").remove("reminderDismissedMorning")
                .remove("reminderDismissedEvening")
                .putInt("material", materialIndex).putInt("paper", paperIndex)
                .putInt("font", fontMode)
                .putInt("density", density).putInt("zoom", zoomPct).putInt("lang", langMode)
                .putString("displayOrder", displayOrderString()).putString("userName", userName)
                .putBoolean("reminderMorningOn", reminderMorningOn)
                .putBoolean("reminderEveningOn", reminderEveningOn)
                .putString("reminderMorningTime", reminderMorningTime)
                .putString("reminderEveningTime", reminderEveningTime).apply();
        syncWidgetToday(); // police/langue du widget suivent le réglage
    }

    /** Repeint le chrome (fond, menu) puis reconstruit l'écran courant. */
    private void refreshAppearance() {
        applyPalette();
        if (rootView != null) rootView.setBackgroundColor(BG);
        show(screen);
    }

    private static final int REQ_PHOTO_WATCH = 11;
    private static final int REQ_DOC_WATCH = 12;
    private static final int REQ_PHOTO_DAY = 13;
    private static final int REQ_EXPORT = 14;
    private static final int REQ_IMPORT = 15;
    private static final int REQ_FAMILY = 16;

    private Store store;
    private FrameLayout content;
    private LinearLayout navBar;
    private boolean navForwarding;
    private Map<String, View> currentStatCards = new HashMap<>();
    private float navDownX; private boolean navDragging;
    private View gearView;

    private String screen = "tiroir";       // tiroir / calendrier / stats / reglages / fiche / edition
    private String selectedWatchId = null;
    private YearMonth calendarMonth = YearMonth.now();
    private boolean calendarWeekMode = false;
    private LocalDate calendarWeekStart = LocalDate.now()
            .minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
    private LocalDate selectedDay = LocalDate.now();
    private float touchDownX, touchDownY;
    private int statsPeriod = 1;
    private int mesuresMode = 0; // 0 précision, 1 réserve            // 0 semaine, 1 mois, 2 année, 3 tout, 4 perso
    private boolean serialRevealed = false;

    // État du formulaire d'édition
    private Watch editing = null;
    private final Map<String, EditText> fields = new HashMap<>();
    private Spinner statusSpinner, movementSpinner, typeSpinner;
    private final List<String> editingTypes = new ArrayList<>();
    private String selectedBoxId = "";
    private Bitmap pendingFamily = null;

    // Cibles des sélecteurs de fichiers
    private String pendingWatchId = null;
    private LocalDate pendingDay = null;

    private final android.util.LruCache<String, Bitmap> thumbCache =
            new android.util.LruCache<String, Bitmap>(24 * 1024) {
                @Override protected int sizeOf(String key, Bitmap bmp) {
                    return Math.max(1, bmp.getByteCount() / 1024); // borne ~24 Mo
                }
            };


    // Décodage vignettes hors thread UI : placeholder cadran, photo posée à l'arrivée.
    private final java.util.concurrent.ExecutorService thumbExecutor =
            java.util.concurrent.Executors.newFixedThreadPool(3);
    private final java.util.Set<String> thumbPending =
            java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private final Map<String, java.util.List<java.lang.ref.WeakReference<ImageView>>>
            thumbWaiters = new HashMap<>();

    private void maybeAutoBackup() {
        try {
            int mode = uiPrefs.getInt("autoBackupMode", 2); // 0 daily, 1 weekly, 2 never
            if (mode == 2) return;
            long last = uiPrefs.getLong("autoBackupLast", 0);
            long interval = mode == 0 ? 86400000L : 7L * 86400000L;
            if (System.currentTimeMillis() - last < interval) return;
            java.io.File dir = getExternalFilesDir(null);
            if (dir == null) return;
            org.json.JSONObject root = store.toJson();
            org.json.JSONObject settings = new org.json.JSONObject();
            for (Map.Entry<String, ?> e : uiPrefs.getAll().entrySet()) {
                settings.put(e.getKey(), e.getValue());
            }
            root.put("settings", settings);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(
                    new java.io.File(dir, "watch-drawer-auto-backup.json"))) {
                out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
            }
            uiPrefs.edit().putLong("autoBackupLast", System.currentTimeMillis()).apply();
        } catch (Exception ignored) { }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        loadAppearance();

        rootView = new FrameLayout(this);
        rootView.setBackgroundColor(BG);

        content = new FrameLayout(this);
        rootView.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Menu bas : pilule flottante solide, basse et proportionnée (référence Telegram),
        // posée juste au-dessus de la navigation système, pas perchée.
        navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout.LayoutParams navLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(66), Gravity.BOTTOM);
        navLp.setMargins(dp(14), 0, dp(14), dp(12));
        rootView.addView(navBar, navLp);

        // Zones système réelles : le header descend sous statut + capsule MonOrb,
        // la pilule reste au-dessus des gestes/boutons Android.
        rootView.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                insetTop = bars.top;
                insetBottom = bars.bottom;
                imeBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
            } else {
                insetTop = insets.getSystemWindowInsetTop();
                insetBottom = insets.getSystemWindowInsetBottom();
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) navBar.getLayoutParams();
            lp.bottomMargin = insetBottom + dp(12);
            navBar.setLayoutParams(lp);
            boolean changed = insetTop != lastInsetTop || insetBottom != lastInsetBottom;
            lastInsetTop = insetTop;
            lastInsetBottom = insetBottom;
            if (changed && !screen.equals("edition")) {
                show(screen);
            } else {
                applyScrollPadding();   // clavier : le bas de page remonte, sans rebuild
            }
            return insets;
        });

        setContentView(rootView);
        applyStatusBarAppearance();
        if (savedInstanceState == null) showSplash();
        handleWidgetIntent(getIntent());
        rootView.postDelayed(() -> new Thread(this::maybeAutoBackup).start(), 1200);
        syncWidgetToday();
        if (store.recoveredCorrupt) {
            toast("Données locales illisibles : copie de secours conservée, "
                    + "importe ta sauvegarde pour restaurer.");
        }
    }

    /** Landing animée : montre qui sort du tiroir, titre et tagline qui
     *  s'écrivent, ~1,7 s, tap pour passer. Rejouée depuis À propos. */
    private void showSplash() { showLanding(null); }

    private void showLanding(Runnable onDone) {
        try {
            FrameLayout splash = new FrameLayout(this);
            splash.setBackgroundColor(BG);
            splash.setClickable(true);
            float[] prog = {0f};
            boolean[] done = {false};
            View logo = new View(this) {
                @Override protected void onDraw(Canvas c) {
                    super.onDraw(c);
                    float t = Math.min(1f, prog[0] / 0.55f);
                    float e = 1f - (1f - t) * (1f - t) * (1f - t);
                    float cx = getWidth() / 2f, base = getHeight() * 0.78f;
                    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    // Montre qui sort du tiroir : vrai boîtier, couronne,
                    // cadran contrasté, index et aiguilles épaisses.
                    float r = dp(36), wy = base - dp(18) - e * dp(54);
                    // Couronne à 3 h, derrière le boîtier.
                    paint.setStyle(Paint.Style.FILL); paint.setColor(0xFFD98A5F);
                    android.graphics.RectF crown = new android.graphics.RectF(
                            cx + r - dp(2), wy - dp(7), cx + r + dp(9), wy + dp(7));
                    c.drawRoundRect(crown, dp(3), dp(3), paint);
                    // Boîtier : anneau épais métal/cuivre, lisible clair et sombre.
                    paint.setColor(0xFFB87347);
                    c.drawCircle(cx, wy, r, paint);
                    paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(3));
                    paint.setColor(GOLD); c.drawCircle(cx, wy, r - dp(2), paint);
                    // Cadran sombre contrasté dans le boîtier.
                    paint.setStyle(Paint.Style.FILL); paint.setColor(0xFF1D140E);
                    c.drawCircle(cx, wy, r - dp(8), paint);
                    // Index des heures, crème, plus grands à 12/3/6/9.
                    paint.setColor(0xFFF3E9D2); paint.setStrokeCap(Paint.Cap.ROUND);
                    for (int i = 0; i < 12; i++) {
                        double a = Math.PI * 2 * i / 12;
                        float r1 = r - dp(i % 3 == 0 ? 17 : 15), r2 = r - dp(11);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(dp(i % 3 == 0 ? 4 : 3));
                        c.drawLine(cx + (float) Math.sin(a) * r1,
                                wy - (float) Math.cos(a) * r1,
                                cx + (float) Math.sin(a) * r2,
                                wy - (float) Math.cos(a) * r2, paint);
                    }
                    // Aiguilles épaisses crème, trotteuse cuivre.
                    paint.setColor(0xFFF3E9D2); paint.setStrokeWidth(dp(6));
                    c.drawLine(cx, wy, cx - r * 0.38f, wy - r * 0.42f, paint);
                    paint.setStrokeWidth(dp(5));
                    c.drawLine(cx, wy, cx + r * 0.52f, wy - r * 0.30f, paint);
                    paint.setColor(0xFFD98A5F); paint.setStrokeWidth(dp(2));
                    c.drawLine(cx, wy, cx + r * 0.16f, wy + r * 0.55f, paint);
                    paint.setStyle(Paint.Style.FILL);
                    c.drawCircle(cx, wy, dp(5), paint);
                    // Façade du tiroir entrouvert.
                    paint.setColor(SURFACE2);
                    android.graphics.RectF drawer = new android.graphics.RectF(
                            cx - dp(62), base - dp(26), cx + dp(62), base + dp(34));
                    c.drawRoundRect(drawer, dp(10), dp(10), paint);
                    paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2));
                    paint.setColor(BORDER); c.drawRoundRect(drawer, dp(10), dp(10), paint);
                    paint.setStyle(Paint.Style.FILL); paint.setColor(0xFFD98A5F);
                    android.graphics.RectF handle = new android.graphics.RectF(
                            cx - dp(18), base - dp(2), cx + dp(18), base + dp(6));
                    c.drawRoundRect(handle, dp(4), dp(4), paint);
                }
            };
            LinearLayout col = column();
            col.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(200), dp(170));
            logoLp.gravity = Gravity.CENTER_HORIZONTAL;
            col.addView(logo, logoLp);
            TextView name = text("", 34, TEXT, true);
            name.setTypeface(displayTypeface(true));
            name.setGravity(Gravity.CENTER);
            name.setMinHeight(dp(48));
            col.addView(name);
            View line = new View(this);
            line.setBackgroundColor(GOLD);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(dp(120), dp(3));
            lineLp.gravity = Gravity.CENTER_HORIZONTAL;
            lineLp.setMargins(0, dp(10), 0, dp(12));
            col.addView(line, lineLp);
            TextView tagline = text("", 19, TEXT2, false);
            tagline.setTypeface(italicTypeface());
            tagline.setGravity(Gravity.CENTER);
            tagline.setMinHeight(dp(30));
            col.addView(tagline);
            splash.addView(col, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            rootView.addView(splash, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            String title = "Watch Drawer", tag = "Your collection, enhanced";
            Runnable finish = () -> {
                if (done[0]) return;
                done[0] = true;
                splash.animate().alpha(0f).setDuration(240)
                        .withEndAction(() -> {
                            rootView.removeView(splash);
                            if (onDone != null) onDone.run();
                        }).start();
            };
            splash.setOnClickListener(v -> finish.run());
            android.animation.ValueAnimator anim =
                    android.animation.ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(2200);
            anim.addUpdateListener(a -> {
                prog[0] = (float) a.getAnimatedValue();
                logo.invalidate();
                float tp = Math.max(0f, Math.min(1f, (prog[0] - 0.30f) / 0.45f));
                name.setText(title.substring(0, Math.round(title.length() * tp)));
                float gp = Math.max(0f, Math.min(1f, (prog[0] - 0.62f) / 0.36f));
                tagline.setText(tag);
                tagline.setAlpha(gp < 0.75f ? 0f : Math.min(1f, (gp - 0.75f) / 0.14f));
                line.setScaleX(Math.max(0.01f, gp));
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    splash.postDelayed(finish, 200);
                }
            });
            anim.start();
        } catch (Exception ignored) {
            if (onDone != null) onDone.run();
        }
    }

    /** À propos : rejoue la landing, puis version, créateur, langage, manifesto. */
    private void showAbout() {
        showLanding(() -> {
            LinearLayout body = column();
            body.addView(text("Watch Drawer 2.2.4", 17, TEXT, true));
            spacer(body, 6);
            body.addView(text("Créateur : Vincent, passionné d’horlogerie, non-développeur. "
                    + "Application codée par une IA exécutant sa vision, testée version "
                    + "après version sur sa propre collection.", 13, TEXT2, false));
            spacer(body, 6);
            body.addView(text("Langage : Java natif Android, aucune dépendance. "
                    + "Polices EB Garamond et Inter, SIL Open Font License 1.1, "
                    + "licences incluses dans l’appli.", 13, TEXT2, false));
            spacer(body, 8);
            body.addView(text("Manifesto", 15, TEXT, true));
            body.addView(text("100 % local, 100 % privé. Ta collection est privée. Elle vit sur ton téléphone, "
                    + "pas dans un cloud. Zéro permission, aucun compte, aucun tracking, "
                    + "aucune publicité. Tes montres, ton journal de porté, tes papiers, "
                    + "dans un tiroir qui n’appartient qu’à toi. Libre et open source (GPL-3.0).",
                    13, TEXT2, false));
            new Dlg().setTitle("À propos").setView(body)
                    .setPositiveButton("Fermer", null).show();
        });
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleWidgetIntent(intent);
    }

    @Override protected void onPause() {
        super.onPause();
        syncWidgetToday();
    }

    /** Écrit le nom léger de la montre du jour pour le widget (jamais de photo/données). */
    private void syncWidgetToday() {
        try {
            if (store == null) return;
            LocalDate today = LocalDate.now();
            WearDay day = store.day(today);
            java.util.List<String> names = new ArrayList<>();
            if (day != null) for (WearEntry e : day.entries) {
                Watch w = store.byId(e.watchId);
                if (w != null) names.add(w.title());
            }
            String label = names.isEmpty() ? ""
                    : names.get(0) + (names.size() > 1 ? " +" + (names.size() - 1) : "");
            SharedPreferences wp = getSharedPreferences("widget", MODE_PRIVATE);
            if (!label.equals(wp.getString("todayName", ""))
                    || !today.toString().equals(wp.getString("todayDate", ""))
                    || wp.getInt("fontMode", -1) != fontMode
                    || wp.getInt("langMode", -1) != langMode
                    || wp.getInt("wBg", 0) != SURFACE
                    || wp.getInt("wTitle", 0) != TEXT
                    || wp.getInt("wSub", 0) != TEXT2
                    || wp.getInt("wStroke", 0) != GOLD) {
                wp.edit().putString("todayName", label)
                        .putString("todayDate", today.toString())
                        .putInt("fontMode", fontMode)
                        .putInt("langMode", langMode)
                        .putInt("wBg", SURFACE).putInt("wTitle", TEXT)
                        .putInt("wSub", TEXT2).putInt("wStroke", GOLD).apply();
                TodayWidget.updateAll(this);
            }
        } catch (Exception ignored) { }
    }

    private void handleWidgetIntent(Intent intent) {
        show("tiroir");
        if (intent != null && intent.getBooleanExtra("chooseToday", false)) {
            // Widget unique : ouvrir directement le sélecteur existant du jour.
            content.post(() -> chooseWatchForDay(LocalDate.now()));
        }
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (themeMode == 2) refreshAppearance();
    }

    @Override
    public void onBackPressed() {
        if (screen.equals("jour")) {
            show("calendrier");
        } else if (screen.equals("boite")) {
            show("tiroir");
        } else if (screen.equals("precisionDetail")) {
            show("precision");
        } else if (screen.equals("fiche") || screen.equals("edition")) {
            show("tiroir");
        } else if (!screen.equals("tiroir")) {
            show("tiroir");
        } else {
            super.onBackPressed();
        }
    }

    /** Glisser horizontal dans le calendrier : mois/semaine précédent ou suivant. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (navBar != null && navBar.getVisibility() == View.VISIBLE) {
            int[] loc = new int[2]; navBar.getLocationOnScreen(loc);
            boolean inNav = ev.getRawY() >= loc[1] && ev.getRawY() <= loc[1] + navBar.getHeight()
                    && ev.getRawX() >= loc[0] && ev.getRawX() <= loc[0] + navBar.getWidth();
            if (ev.getAction() == MotionEvent.ACTION_DOWN && inNav) {
                navDownX = ev.getRawX(); navDragging = false;
            } else if (ev.getAction() == MotionEvent.ACTION_MOVE && inNav
                    && Math.abs(ev.getRawX() - navDownX) > dp(24)) {
                navDragging = true;
                int hi = Math.max(0, Math.min(3,
                        (int) ((ev.getRawX() - loc[0]) / Math.max(1, navBar.getWidth()) * 4)));
                for (int i = 0; i < navBar.getChildCount(); i++) {
                    View child = navBar.getChildAt(i);
                    boolean on = i == hi;
                    child.setBackground(on ? rounded(blend(SURFACE2, GOLD, 0.35f), 0, 999) : null);
                    child.animate().scaleX(on ? 1.06f : 1f).scaleY(on ? 1.06f : 1f)
                            .setDuration(120).start();
                }
                return true;
            } else if (ev.getAction() == MotionEvent.ACTION_UP && navDragging) {
                navDragging = false;
                String[] dests = {"tiroir", "calendrier", "stats", "precision"};
                int idx = Math.max(0, Math.min(3,
                        (int) ((ev.getRawX() - loc[0]) / Math.max(1, navBar.getWidth()) * 4)));
                String dest = dests[idx];
                if (!dest.equals(screen) && content.getChildCount() > 0) {
                    View cur = content.getChildAt(0);
                    cur.animate().alpha(0f).scaleX(1.04f).scaleY(1.04f).translationY(-dp(14)).setDuration(260)
                            .withEndAction(() -> {
                                show(dest);
                                if (content.getChildCount() > 0) {
                                    View nw = content.getChildAt(0);
                                    nw.setAlpha(0f); nw.setScaleX(1.04f); nw.setScaleY(1.04f);
                                    nw.setTranslationY(dp(14));
                                    nw.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                                            .setDuration(260).start();
                                }
                            }).start();
                }
                return true;
            }
        }
        if (screen.equals("calendrier")) {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                touchDownX = ev.getX();
                touchDownY = ev.getY();
            } else if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = ev.getX() - touchDownX;
                float dy = ev.getY() - touchDownY;
                // Pas de déplacement pendant le glisser : la page ne doit
                // pas paraître plus large que l'écran, seule l'animation
                // d'entrée du nouveau mois joue, en un seul temps.
            } else if (ev.getAction() == MotionEvent.ACTION_UP
                    || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                float dx = ev.getX() - touchDownX;
                float dy = ev.getY() - touchDownY;
                if (ev.getAction() == MotionEvent.ACTION_UP
                        && Math.abs(dx) > dp(70) && Math.abs(dx) > Math.abs(dy) * 2) {
                    shiftCalendar(dx < 0 ? 1 : -1);
                    return true;   // consomme : pas de clic sur le jour en dessous
                }

            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private void shiftCalendar(int dir) {
        pendingCalAnim = dir;
        if (calendarWeekMode) {
            calendarWeekStart = calendarWeekStart.plusWeeks(dir);
            calendarMonth = YearMonth.from(calendarWeekStart);
        } else {
            calendarMonth = calendarMonth.plusMonths(dir);
        }
        show("calendrier");
    }

    // ---------- Navigation ----------

    private int pendingCalAnim = 0;
    private String screenBeforeSettings = "tiroir";   // -1/1 glisser calendrier, 2 fondu, 0 aucun

    private void show(String target) {
        syncWidgetToday();
        String prevScreen = screen;
        boolean tabChange = !target.equals(screen);
        preserveScroll = !tabChange;
        if (currentScroll != null) scrollPositions.put(screen, currentScroll.getScrollY());
        screen = target;
        if (!target.equals("fiche")) serialRevealed = false;
        content.removeAllViews();
        View v;
        switch (target) {
            case "calendrier": v = buildCalendar(); break;
            case "jour": v = buildDaySheet(); break;
            case "stats": v = buildStats(); break;
            case "reglages": v = buildSettings(); break;
            case "fiche": v = buildFiche(); break;
            case "edition": v = buildEditor(); break;
            case "boite": v = buildBox(); break;
            case "precision": v = buildPrecisionHub(); break;
            case "precisionDetail": v = buildPrecision(); break;
            default: v = buildDrawer(); break;
        }
        content.addView(v, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        buildNav();
        if (pendingCalAnim != 0 && target.equals("calendrier")) {
            int dir = pendingCalAnim;
            pendingCalAnim = 0;
            v.setAlpha(0f);
            v.setTranslationX(dir == 2 ? 0 : dir * dp(64));
            v.animate().alpha(1f).translationX(0).setDuration(300)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        } else if (tabChange) {
            boolean detail = target.equals("fiche") || target.equals("boite")
                    || target.equals("jour") || target.equals("precisionDetail")
                    || target.equals("edition") || target.equals("reglages");
            java.util.List<String> tabs = java.util.Arrays.asList(
                    "tiroir", "calendrier", "stats", "precision");
            int from = tabs.indexOf(prevScreen), to = tabs.indexOf(target);
            v.setAlpha(0f);
            if (detail) {
                v.setTranslationY(dp(72));
                v.animate().alpha(1f).translationY(0).setDuration(300)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            } else if (from >= 0 && to >= 0 && from != to) {
                v.setTranslationX((to > from ? 1 : -1) * dp(48));
                v.animate().alpha(1f).translationX(0).setDuration(300)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            } else {
                v.setTranslationY(dp(24));
                v.animate().alpha(1f).translationY(0).setDuration(300)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
            }
        }
    }

    private void buildNav() {
        navBar.setVisibility(screen.equals("edition") ? View.GONE : View.VISIBLE);
        navBar.removeAllViews();
        navBar.setBackground(rounded(NAV, BORDER, 999));
        navBar.setPadding(dp(6), dp(4), dp(6), dp(4));
        navBar.setElevation(dp(8));
        navBar.setOnTouchListener(new View.OnTouchListener() {
            float startX = -1; boolean dragged = false;
            public boolean onTouch(View v, android.view.MotionEvent e) {
                String[] dests = {"tiroir", "calendrier", "stats", "precision"};
                if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    startX = e.getX(); dragged = false; return false;
                }
                if (e.getAction() == android.view.MotionEvent.ACTION_MOVE
                        && Math.abs(e.getX() - startX) > dp(24)) { dragged = true; return true; }
                if (e.getAction() == android.view.MotionEvent.ACTION_UP && dragged) {
                    int idx = Math.max(0, Math.min(3,
                            (int) (e.getX() / Math.max(1, v.getWidth()) * 4)));
                    String dest = dests[idx];
                    if (!dest.equals(screen) && content.getChildCount() > 0) {
                        View cur = content.getChildAt(0);
                        cur.animate().alpha(0f).scaleX(0.985f).scaleY(0.985f)
                                .setDuration(250)
                                .setInterpolator(new android.view.animation.AccelerateInterpolator())
                                .withEndAction(() -> {
                                    show(dest);
                                    if (content.getChildCount() > 0) {
                                        View nw = content.getChildAt(0);
                                        nw.setAlpha(0f); nw.setScaleX(0.985f); nw.setScaleY(0.985f);
                                        nw.animate().alpha(1f).scaleX(1f).scaleY(1f)
                                                .setDuration(250)
                                                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                                                .start();
                                    }
                                }).start();
                    }
                    return true;
                }
                return dragged;
            }
        });
        String[][] items = {
                {"▦", "Tiroir", "tiroir"},
                {"▤", "Calendrier", "calendrier"},
                {"◔", "Stats", "stats"},
                {"◷", "Mesures", "precision"},
        };
        for (String[] it : items) {
            boolean on = screen.equals(it[2])
                    || (it[2].equals("tiroir") && (screen.equals("fiche") || screen.equals("edition") || screen.equals("boite")))
                    || (it[2].equals("precision") && screen.equals("precisionDetail"))
                    || (it[2].equals("calendrier") && screen.equals("jour"));
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            int kind = it[2].equals("tiroir") ? NavIconView.DRAWER
                    : it[2].equals("calendrier") ? NavIconView.CALENDAR
                    : it[2].equals("stats") ? NavIconView.STATS : NavIconView.PRECISION;
            NavIconView icon = new NavIconView(this, kind, on ? GOLD : TEXT2,
                    Math.max(2f, dp(2)));
            item.addView(icon, new LinearLayout.LayoutParams(dp(26), dp(26)));
            TextView label = text(it[1], 12.5f, on ? GOLD : TEXT2, on);
            label.setGravity(Gravity.CENTER);
            item.addView(label);
            if (on) item.setBackground(rounded(SURFACE2, 0, 999));
            item.setPadding(0, dp(5), 0, dp(5));
            final String dest = it[2];
            item.setOnClickListener(v -> show(dest));
            navBar.addView(item, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        // Roue crantée discrète en haut à droite pour les réglages généraux.
        if (gearView != null && gearView.getParent() == rootView) rootView.removeView(gearView);
        FrameLayout gear = new FrameLayout(this);
        gear.setBackground(rounded(SURFACE, BORDER, 999));
        gear.setElevation(dp(4));
        gear.setContentDescription(tr("Réglages"));
        NavIconView gearIcon = new NavIconView(this, NavIconView.SETTINGS,
                screen.equals("reglages") ? GOLD : TEXT2, Math.max(2f, dp(2)));
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(dp(22), dp(22));
        iconLp.gravity = Gravity.CENTER;
        gear.addView(gearIcon, iconLp);
        gear.setOnClickListener(v -> {
            if (screen.equals("reglages")) {
                if (content.getChildCount() > 0) {
                    View cur = content.getChildAt(0);
                    cur.animate().alpha(0f).translationY(dp(72)).setDuration(300)
                            .setInterpolator(new android.view.animation.AccelerateInterpolator())
                            .withEndAction(() -> show(screenBeforeSettings)).start();
                } else show(screenBeforeSettings);
            } else {
                screenBeforeSettings = screen;
                show("reglages");
            }
        });
        FrameLayout.LayoutParams gearLp = new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.TOP | Gravity.END);
        gearLp.setMargins(0, insetTop + dp(8), dp(14), 0);
        gearView = gear;
        gear.setVisibility(screen.equals("edition") ? View.GONE : View.VISIBLE);
        rootView.addView(gear, gearLp);
    }

    // ---------- Helpers UI ----------

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density * zoom()); }

    /** ✔/✖ absents des subsets Garamond et Inter (vérifié dans les TTF) :
     *  seul le symbole passe en police système grasse. */
    private CharSequence glyphSafe(String s) {
        if (s == null
                || !(s.contains("✔") || s.contains("✖")
                     || s.contains("✓") || s.contains("✕"))) return s;
        android.text.SpannableString out = new android.text.SpannableString(s);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '✔' || c == '✖' || c == '✓' || c == '✕') {
                out.setSpan(new android.text.style.MetricAffectingSpan() {
                    @Override public void updateDrawState(android.text.TextPaint tp) {
                        tp.setTypeface(Typeface.DEFAULT_BOLD);
                    }
                    @Override public void updateMeasureState(android.text.TextPaint tp) {
                        tp.setTypeface(Typeface.DEFAULT_BOLD);
                    }
                }, i, i + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return out;
    }

    TextView text(String s, float size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(glyphSafe(tr(s)));
        tv.setTextSize(size * zoom());
        tv.setTextColor(color);
        tv.setTypeface(appTypeface(bold));
        if (fontMode != 0) tv.setTextScaleX(1.05f); // +5 % historique Garamond/Système, Inter nette
        if (fontMode == 1) tv.setTextSize(size * zoom() * 1.08f); // Garamond paraît petite
        return tv;
    }

    TextView title(String s) {
        TextView tv = text(s, 28, TEXT, false);
        tv.setTypeface(displayTypeface(false));
        if (fontMode == 1) tv.setTextSize(30 * zoom());
        return tv;
    }

    TextView kicker(String s) {
        TextView tv = text(tr(s).toUpperCase(loc()), 11, GOLD, true);
        tv.setLetterSpacing(0.18f);
        return tv;
    }

    GradientDrawable rounded(int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp((int) radiusDp));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    GradientDrawable roundedStroke(int fill, int stroke, float radiusDp, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp((int) radiusDp));
        if (stroke != 0) g.setStroke(dp(strokeDp), stroke);
        return g;
    }

    LinearLayout card(int fill, int stroke) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(rounded(fill, stroke, 20));
        l.setPadding(dp(14), dp(14), dp(14), dp(14));
        return l;
    }

    Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(glyphSafe(tr(label)));
        b.setAllCaps(false);
        b.setTextSize(14 * zoom());
        b.setTextColor(primary ? GOLD_DARK : TEXT);
        b.setTypeface(appTypeface(true));
        b.setBackground(rounded(primary ? GOLD : SURFACE2, primary ? 0 : BORDER, 999));
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        return b;
    }

    /** Chip ✔/✖ allongé et peu haut, police choisie (symbole en repli système). */
    Button partChip(String label, boolean active, int heightDp) {
        Button b = button(label, active);
        b.setTextSize((fontMode == 1 ? 15f : 14f) * zoom());
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        return b;
    }

    ScrollView scroll(LinearLayout inner) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        currentScroll = sv;
        currentScrollInner = inner;
        applyScrollPadding();
        sv.addView(inner, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (preserveScroll) {
            int y = scrollPositions.getOrDefault(screen, 0);
            sv.post(() -> sv.scrollTo(0, y));
        }
        return sv;
    }

    /** Bandeau sticky générique (même design que les périodes Stats) :
     *  copie fixe en haut, fond thème opaque, dès que la barre en ligne
     *  atteint le haut de l'écran. Surcouche : aucun saut de mise en page,
     *  roue crantée dégagée à droite. */
    private View stickyWrap(LinearLayout page, View inline, View sticky) {
        ScrollView sv = scroll(page);
        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        sticky.setElevation(dp(6));
        sticky.setVisibility(View.GONE);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP);
        lp.setMargins(dp(16), insetTop + dp(8), dp(16) + dp(52), 0);
        wrap.addView(sticky, lp);
        Runnable update = () -> {
            int[] loc = new int[2];
            inline.getLocationOnScreen(loc);
            int[] rootLoc = new int[2];
            wrap.getLocationOnScreen(rootLoc);
            int dist = loc[1] - rootLoc[1] - (insetTop + dp(8));
            float zone = Math.max(dp(90), wrap.getHeight() * 0.15f);
            float prog = Math.max(0f, Math.min(1f, 1f - dist / zone));
            inline.setPivotX(0f);
            float ratio = inline.getWidth() > 0 ? (float) (inline.getWidth() - dp(52)) / inline.getWidth() : 0.86f;
            inline.setScaleX(1f - (1f - ratio) * prog);
            boolean showSticky = dist < 0;
            sticky.setPivotX(0f);
            sticky.setScaleX(1f);
            sticky.setVisibility(showSticky ? View.VISIBLE : View.GONE);
            inline.setVisibility(showSticky ? View.INVISIBLE : View.VISIBLE);
        };
        sv.getViewTreeObserver().addOnScrollChangedListener(update::run);
        wrap.post(update);
        return wrap;
    }

    private void applyScrollPadding() {
        if (currentScrollInner == null) return;
        int bottom = Math.max(insetBottom + dp(104), imeBottom + dp(24));
        currentScrollInner.setPadding(dp(16), insetTop + dp(40), dp(16), bottom);
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    void spacer(LinearLayout parent, int hDp) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(hDp)));
    }

    LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    void toast(String s) { Toast.makeText(this, tr(s), Toast.LENGTH_SHORT).show(); }

    /** Photo référencée si elle existe et se lit, sinon cadran dessiné. */
    View watchVisual(Watch w, int heightDp) {
        String thumbUri = w.photoUri;
        if (!thumbUri.isEmpty()) {
            FrameLayout box = new FrameLayout(this);
            WatchArtView art = new WatchArtView(this, w.title());
            box.addView(art, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ImageView iv = new ImageView(this);
            loadThumbAsync(iv, thumbUri);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setScaleX(w.cropScale); iv.setScaleY(w.cropScale);
            iv.setTranslationX(w.cropX); iv.setTranslationY(w.cropY);
            iv.setOnLongClickListener(v -> { cropDialog(w); return true; });
            if (heightDp < 120) iv.setOnClickListener(v -> {
                selectedWatchId = w.id; show("fiche");
            });
            iv.setBackground(rounded(SURFACE2, 0, 16));
            iv.setClipToOutline(true);
            box.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if (heightDp >= 120) {
            TextView pencil = text("✎", 15, TEXT, true);
            pencil.setGravity(Gravity.CENTER);
            pencil.setBackground(rounded(SURFACE, BORDER, 999));
            pencil.setOnClickListener(v -> cropDialog(w));
            FrameLayout.LayoutParams pencilLp = new FrameLayout.LayoutParams(dp(32), dp(32),
                    Gravity.BOTTOM | Gravity.END);
            pencilLp.setMargins(0, 0, dp(8), dp(8));
            box.addView(pencil, pencilLp);
            }
            box.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
            return box;
        }
        WatchArtView art = new WatchArtView(this, w.title());
        art.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
        return art;
    }

    void cropDialog(Watch w) {
        LinearLayout box = column();
        box.addView(text("Recadrer la miniature", 18, TEXT, true));
        box.addView(text("Glisse la photo pour la déplacer, curseur pour zoomer.", 13, TEXT2, false));
        spacer(box, 10);
        FrameLayout frame = new FrameLayout(this);
        frame.setClipChildren(true);
        ImageView iv = new ImageView(this);
        loadThumbAsync(iv, w.photoUri);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        final float[] scale = {w.cropScale};
        final float[] tx = {w.cropX};
        final float[] ty = {w.cropY};
        Runnable apply = () -> { iv.setScaleX(scale[0]); iv.setScaleY(scale[0]);
            iv.setTranslationX(tx[0]); iv.setTranslationY(ty[0]); };
        apply.run();
        frame.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220)));
        frame.setOnTouchListener(new View.OnTouchListener() {
            float lx, ly;
            public boolean onTouch(View v, android.view.MotionEvent e) {
                if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) { lx = e.getX(); ly = e.getY(); }
                if (e.getAction() == android.view.MotionEvent.ACTION_MOVE) {
                    tx[0] += e.getX() - lx; ty[0] += e.getY() - ly;
                    lx = e.getX(); ly = e.getY(); apply.run();
                }
                return true;
            }
        });
        box.addView(frame, matchWrap());
        android.widget.SeekBar zoom = new android.widget.SeekBar(this);
        zoom.setMax(200);
        zoom.setProgress((int) ((scale[0] - 1f) * 100));
        zoom.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(android.widget.SeekBar sb, int pr, boolean u) {
                scale[0] = 1f + pr / 100f; apply.run();
            }
            public void onStartTrackingTouch(android.widget.SeekBar sb) { }
            public void onStopTrackingTouch(android.widget.SeekBar sb) { }
        });
        box.addView(zoom, matchWrap());
        new Dlg().setTitle("Recadrer").setView(box)
                .setPositiveButton("Enregistrer", (d, i) -> {
                    w.cropScale = scale[0]; w.cropX = tx[0]; w.cropY = ty[0];
                    store.save(); show(screen);
                })
                .setNegativeButton("Réinitialiser", (d, i) -> {
                    w.cropScale = 1f; w.cropX = 0f; w.cropY = 0f;
                    store.save(); show(screen);
                }).show();
    }

    Bitmap loadThumb(String uriString) {
        if (uriString == null || uriString.isEmpty()) return null;
        Bitmap cached = thumbCache.get(uriString);
        return cached != null ? cached : decodeThumb(uriString);
    }

    private Bitmap decodeThumb(String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 600) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp != null) thumbCache.put(uriString, bmp);
            return bmp;
        } catch (Exception e) {
            return null; // fichier déplacé/supprimé : placeholder, pas de crash
        }
    }

    /** Pose la vignette dès qu'elle est décodée, sans bloquer l'écran. */
    void loadThumbAsync(ImageView iv, String uriString) {
        if (uriString == null || uriString.isEmpty()) return;
        Bitmap cached = thumbCache.get(uriString);
        if (cached != null) { iv.setImageBitmap(cached); return; }
        iv.setTag(uriString);
        synchronized (thumbWaiters) {
            thumbWaiters.computeIfAbsent(uriString, k -> new ArrayList<>())
                    .add(new java.lang.ref.WeakReference<>(iv));
        }
        if (!thumbPending.add(uriString)) return;
        thumbExecutor.execute(() -> {
            Bitmap bmp = decodeThumb(uriString);
            thumbPending.remove(uriString);
            if (bmp == null) return;
            runOnUiThread(() -> {
                java.util.List<java.lang.ref.WeakReference<ImageView>> waiters;
                synchronized (thumbWaiters) { waiters = thumbWaiters.remove(uriString); }
                if (waiters == null) return;
                for (java.lang.ref.WeakReference<ImageView> ref : waiters) {
                    ImageView target = ref.get();
                    if (target != null && uriString.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                }
            });
        });
    }

    String lastWornLabel(Watch w) {
        LocalDate last = store.lastWorn(w.id);
        if (last == null) return "Jamais portée";
        long days = ChronoUnit.DAYS.between(last, LocalDate.now());
        if (days == 0) return "Portée aujourd’hui";
        if (days == 1) return "Portée hier";
        return "Il y a " + days + " jours";
    }


    /** Sélecteur segmenté en pilule : libellés, index actif, callback. */
    private LinearLayout segmented(String[] labels, int active,
                                   java.util.function.IntConsumer onPick) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        for (int i = 0; i < labels.length; i++) {
            boolean on = i == active;
            TextView tv = text(labels[i], 13, on ? GOLD_DARK : TEXT2, on);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, dp(8), 0, dp(8));
            if (on) tv.setBackground(rounded(GOLD, 0, 999));
            final int idx = i;
            tv.setOnClickListener(v -> {
                for (int j = 0; j < bar.getChildCount(); j++) {
                    TextView c = (TextView) bar.getChildAt(j);
                    boolean sel = j == idx;
                    c.setTextColor(sel ? GOLD_DARK : TEXT2);
                    c.setTypeface(appTypeface(sel));
                    c.setBackground(sel ? rounded(GOLD, 0, 999) : null);
                }
                onPick.accept(idx);
            });
            bar.addView(tv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return bar;
    }

    private String displayLabel(int v) {
        return v == 1 ? "Liste" : v == 5 ? "Boîte" : String.valueOf(v);
    }

    /** Afficher : 2 / 3 / 4 / Liste / Boîte, glissables pour rapprocher le favori du pouce. */
    private LinearLayout densitySelector() { return densitySelector(false); }

    private LinearLayout densitySelector(boolean barOnly) {
        LinearLayout wrap = column();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView lab = text("Afficher", 13, TEXT2, true);
        row.addView(lab);
        spacerH(row, 10);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        List<TextView> chips = new ArrayList<>();
        for (int i = 0; i < displayOrder.size(); i++) {
            final int value = displayOrder.get(i);
            final int index = i;
            boolean on = density == value;
            TextView tv = text(displayLabel(value), 12.5f, on ? GOLD_DARK : TEXT2, on);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, dp(8), 0, dp(8));
            if (on) tv.setBackground(rounded(GOLD, 0, 999));
            chips.add(tv);
            tv.setOnTouchListener(new View.OnTouchListener() {
                float downRawX, downRawY;
                boolean dragging, vertical;
                @Override public boolean onTouch(View v, MotionEvent ev) {
                    if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                        downRawX = ev.getRawX(); downRawY = ev.getRawY();
                        dragging = false; vertical = false;
                        return true;
                    }
                    int slot = Math.max(dp(40), v.getWidth());
                    float dx = ev.getRawX() - downRawX;
                    int shift = Math.round(dx / slot);
                    int target = Math.max(0, Math.min(displayOrder.size() - 1, index + shift));
                    if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                        float dy = ev.getRawY() - downRawY;
                        if (!dragging && Math.abs(dy) > dp(12)
                                && Math.abs(dy) > Math.abs(dx)) vertical = true;
                        if (vertical) return false; // laisser la page défiler
                        if (Math.abs(dx) > dp(8) && Math.abs(dx) > Math.abs(dy)) {
                            dragging = true;
                            if (v.getParent() != null)
                                v.getParent().requestDisallowInterceptTouchEvent(true);
                            v.setTranslationX(dx);
                            v.setElevation(dp(6));
                            // Saisi en surbrillance, emplacement de chute cerclé.
                            tv.setBackground(roundedStroke(GOLD, GOLD, 999, 2));
                            tv.setTextColor(GOLD_DARK);
                            for (int k = 0; k < chips.size(); k++) {
                                if (k == index) continue;
                                TextView chip = chips.get(k);
                                boolean chipOn = density == displayOrder.get(k);
                                if (k == target && target != index) {
                                    chip.setBackground(roundedStroke(HERO, GOLD, 999, 2));
                                    chip.setTextColor(TEXT);
                                } else {
                                    chip.setBackground(chipOn ? rounded(GOLD, 0, 999) : null);
                                    chip.setTextColor(chipOn ? GOLD_DARK : TEXT2);
                                }
                            }
                        }
                        return true;
                    }
                    if (ev.getAction() == MotionEvent.ACTION_CANCEL) {
                        v.setTranslationX(0); v.setElevation(0);
                        return true; // annulation (scroll) : aucune sélection
                    }
                    if (ev.getAction() == MotionEvent.ACTION_UP) {
                        v.setTranslationX(0);
                        v.setElevation(0);
                        if (vertical) return true;
                        if (dragging && target != index) {
                            displayOrder.remove(index);
                            displayOrder.add(target, value);
                            saveAppearance();
                            v.post(() -> show(screen));
                            return true;
                        }
                        if (!dragging) {
                            density = value;
                            saveAppearance();
                        }
                        v.post(() -> show(screen));
                        return true;
                    }
                    return true;
                }
            });
            bar.addView(tv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        if (barOnly) return bar;
        row.addView(bar, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        wrap.addView(row, matchWrap());
        TextView hint = text("Glisse un affichage pour le rapprocher de ton pouce.",
                11, TEXT2, false);
        hint.setGravity(Gravity.CENTER);
        wrap.addView(hint, matchWrap());
        return wrap;
    }

    /** Rangée de pastilles de couleur avec libellé, anneau sur le choix actif. */
    private LinearLayout swatches(Object[][] options, int active, boolean background,
                                  java.util.function.IntConsumer onPick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < options.length; i++) {
            LinearLayout cell = column();
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout dotBox = new FrameLayout(this);
            View dot = new View(this);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor((int) options[i][background ? 2 : 1]);
            g.setStroke(dp(1), BORDER);
            dot.setBackground(g);
            FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(dp(42), dp(42),
                    Gravity.CENTER);
            dotBox.addView(dot, dotLp);
            if (i == active) {
                View ring = new View(this);
                GradientDrawable rg = new GradientDrawable();
                rg.setShape(GradientDrawable.OVAL);
                rg.setColor(0x00000000);
                rg.setStroke(dp(3), GOLD);
                ring.setBackground(rg);
                dotBox.addView(ring, new FrameLayout.LayoutParams(dp(54), dp(54),
                        Gravity.CENTER));
            }
            cell.addView(dotBox, new LinearLayout.LayoutParams(dp(56), dp(56)));
            TextView lab = text((String) options[i][0], 11,
                    i == active ? GOLD : TEXT2, i == active);
            lab.setGravity(Gravity.CENTER);
            cell.addView(lab);
            final int idx = i;
            cell.setOnClickListener(v -> onPick.accept(idx));
            row.addView(cell, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return row;
    }

    // ---------- Boîtes (watchbox) ----------

    private List<Integer> boxRowSizes(int n) {
        List<Integer> sizes = new ArrayList<>();
        if (n <= 4) { if (n > 0) sizes.add(n); return sizes; }
        int rows = (n + 3) / 4;
        int base = n / rows, extra = n % rows;
        for (int i = 0; i < rows; i++) sizes.add(base + (i < extra ? 1 : 0));
        return sizes;
    }

    private LinearLayout boxWatchRows(List<Watch> list) {
        LinearLayout wrap = column();
        int idx = 0;
        for (int size : boxRowSizes(list.size())) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_HORIZONTAL);
            for (int j = 0; j < size; j++) {
                Watch w = list.get(idx++);
                boolean isToday = store.day(LocalDate.now()) != null
                        && store.day(LocalDate.now()).has(w.id);
                LinearLayout cell = card(SURFACE2, isToday ? GOLD : BORDER);
                cell.setPadding(dp(8), dp(8), dp(8), dp(8));
                cell.addView(watchVisual(w, 64));
                spacer(cell, 6);
                TextView brand = text(w.brand.isEmpty() ? w.title() : w.brand, 11.5f, TEXT, true);
                brand.setSingleLine(true);
                brand.setEllipsize(TextUtils.TruncateAt.END);
                brand.setGravity(Gravity.CENTER);
                cell.addView(brand);
                cell.setOnClickListener(v -> { selectedWatchId = w.id; show("fiche"); });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(4), 0, dp(4), dp(8));
                row.addView(cell, lp);
            }
            wrap.addView(row, matchWrap());
        }
        return wrap;
    }

    private void createBoxDialog(java.util.function.Consumer<WatchBox> after) {
        EditText input = new EditText(this);
        input.setHint(tr("Nom de la boîte"));
        input.setTextColor(TEXT);
        input.setHintTextColor(TEXT2);
        new Dlg().setTitle("Nouvelle boîte")
                .setMessage("Une montre n’appartient qu’à une boîte à la fois.")
                .setView(input)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Créer", (d, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) { toast("Donne un nom à la boîte"); return; }
                    WatchBox box = new WatchBox(name);
                    store.boxes.add(box);
                    store.save();
                    if (after != null) after.accept(box);
                }).show();
    }

    /** Déplacer une montre : choix de boîte, sans boîte, ou nouvelle boîte. */
    private void chooseBoxForWatch(Watch w) {
        List<String> labels = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        labels.add("Sans boîte"); ids.add("");
        for (WatchBox b : store.boxes) { labels.add(b.name); ids.add(b.id); }
        labels.add("＋ Nouvelle boîte…"); ids.add(null);
        String current = w.boxId.isEmpty() ? "Sans boîte" : store.boxName(w.boxId);
        new Dlg().setTitle("Boîte de " + w.title())
                .setMessage("Actuellement : " + current
                        + ". Le changement compte à partir d’aujourd’hui pour les stats.")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    String target = ids.get(which);
                    if (target == null) {
                        createBoxDialog(box -> {
                            store.moveWatch(w, box.id);
                            store.save();
                            toast(w.title() + " → " + box.name);
                            show(screen);
                        });
                    } else {
                        store.moveWatch(w, target);
                        store.save();
                        toast(w.title() + " → " + labels.get(which));
                        show(screen);
                    }
                }).show();
    }

    private LinearLayout boxActionBar(WatchBox box, String boxId, boolean hasWatches) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        bar.setElevation(dp(6));
        String[][] actions = {{"＋−", "Watches"}, {"✎", "Rename"},
                {"", "Family"}, {"", "Delete"}};
        for (String[] a : actions) {
            String label = a[1];
            if (box == null && !label.equals("Watches")) continue;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            boolean danger = label.equals("Delete");
            if (label.equals("Family") || label.equals("Delete")) {
                NavIconView flat = new NavIconView(this,
                        label.equals("Family") ? NavIconView.CAMERA : NavIconView.TRASH,
                        danger ? 0xFFD92D20 : GOLD, Math.max(2f, dp(2)));
                item.addView(flat, new LinearLayout.LayoutParams(dp(24), dp(24)));
            } else {
                TextView icon = text(a[0], 17, GOLD, true);
                icon.setGravity(Gravity.CENTER);
                item.addView(icon);
            }
            TextView lab = text(label, 10.5f, danger ? 0xFFD92D20 : TEXT, danger);
            lab.setGravity(Gravity.CENTER);
            item.addView(lab);
            item.setOnClickListener(v -> {
                switch (label) {
                    case "Watches": manageBoxWatches(boxId); break;
                    case "Rename": {
                        EditText input = new EditText(this);
                        input.setText(box.name); input.setTextColor(TEXT);
                        new Dlg().setTitle("Renommer la boîte").setView(input)
                                .setNegativeButton("Annuler", null)
                                .setPositiveButton("Enregistrer", (d, which) -> {
                                    String name = input.getText().toString().trim();
                                    if (!name.isEmpty()) { box.name = name; store.save(); show("boite"); }
                                }).show();
                        break;
                    }
                    case "Family":
                        if (hasWatches) createFamilyPhoto(boxId);
                        else toast("Cette boîte est vide");
                        break;
                    default:
                        new Dlg().setTitle("Supprimer " + box.name + " ?")
                                .setMessage("Ses montres passeront en Sans boîte. L’historique de porté et de boîtes est conservé.")
                                .setNegativeButton("Annuler", null)
                                .setPositiveButton("Supprimer", (d, which) -> {
                                    store.removeBox(box.id); store.save();
                                    selectedBoxId = ""; density = 5; saveAppearance();
                                    show("tiroir");
                                }).show();
                        break;
                }
            });
            bar.addView(item, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return bar;
    }

    private View buildBox() {
        WatchBox box = store.boxById(selectedBoxId);
        String boxId = box != null ? box.id : "";
        List<Watch> list = store.watchesInBox(boxId);
        LinearLayout page = column();
        TextView back = text("‹  Tiroir", 14, GOLD, true);
        back.setOnClickListener(v -> show("tiroir"));
        page.addView(back);
        spacer(page, 10);
        page.addView(kicker("Boîte"));
        page.addView(title(box != null ? box.name : "Sans boîte"));
        page.addView(text(list.size() + " montre(s)", 13, TEXT2, false));
        spacer(page, 10);
        if (list.isEmpty()) {
            LinearLayout empty = card(SURFACE, BORDER);
            empty.addView(text("Cette boîte est vide", 16, TEXT, true));
            empty.addView(text("Ajoute des montres de ta collection, elles quitteront leur boîte actuelle.",
                    13, TEXT2, false));
            page.addView(empty, matchWrap());
            spacer(page, 10);
        } else {
            page.addView(boxWatchRows(list), matchWrap());
            spacer(page, 6);
        }
        spacer(page, 6);
        page.addView(boxActionBar(box, boxId, !list.isEmpty()), matchWrap());
        spacer(page, 12);
        return scroll(page);
    }

    private void manageBoxWatches(String boxId) {
        if (store.watches.isEmpty()) { toast("Ton tiroir est vide"); return; }
        String[] labels = new String[store.watches.size()];
        boolean[] checked = new boolean[store.watches.size()];
        for (int i = 0; i < store.watches.size(); i++) {
            Watch w = store.watches.get(i);
            String where = w.boxId.isEmpty() ? "Sans boîte" : store.boxName(w.boxId);
            labels[i] = w.title() + " · " + where;
            checked[i] = w.boxId.equals(boxId);
        }
        new Dlg().setTitle(boxId.isEmpty() ? "Montres sans boîte" : store.boxName(boxId))
                .setMultiChoiceItems(labels, checked,  (d, which, isChecked) -> {
                    int count = 0; for (boolean c : checked) if (c) count++;
                    if (isChecked && count >= 2) { toast("Deux stats max par export"); return; }
                    checked[which] = isChecked;
                })
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", (d, which) -> {
                    for (int i = 0; i < store.watches.size(); i++) {
                        Watch w = store.watches.get(i);
                        if (checked[i] && !w.boxId.equals(boxId)) store.moveWatch(w, boxId);
                        if (!checked[i] && w.boxId.equals(boxId)) store.moveWatch(w, "");
                    }
                    store.save();
                    show("boite");
                }).show();
    }

    /** Photo de famille : tiroir à emplacements, photo posée sur un coussin discret. */
    private void createFamilyPhoto(String boxId) {
        List<Watch> list = store.watchesInBox(boxId);
        if (list.isEmpty()) { toast("Cette boîte est vide"); return; }
        String name = boxId.isEmpty() ? "Sans boîte" : store.boxName(boxId);
        int cols = list.size() <= 2 ? list.size() : list.size() <= 6 ? 3 : 4;
        int rows = (list.size() + cols - 1) / cols;
        int W = 1200;
        int drawerX = 64, drawerW = W - 128;
        int innerX = drawerX + 42, innerW = drawerW - 84;
        int cellW = innerW / cols;
        int cellH = cellW + 92;
        int headH = 250;
        int drawerTop = headH;
        int drawerH = 58 + rows * cellH + 46;
        int H = drawerTop + drawerH + 96;
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setFilterBitmap(true);
        boolean light = effectiveLight();
        int wood = light ? blend(TEXT, BG, 0.22f) : blend(BG, 0xFF000000, 0.18f);
        int woodDark = light ? blend(TEXT, BG, 0.05f) : blend(BG, 0xFF000000, 0.42f);
        int lining = light ? blend(TEXT, BG, 0.90f) : blend(BG, TEXT, 0.08f);
        int cushionBase = light ? blend(TEXT, BG, 0.78f) : blend(BG, TEXT, 0.22f);
        int cushionLight = blend(cushionBase, light ? BG : TEXT, 0.28f);
        int cushionShade = blend(cushionBase, 0xFF000000, 0.22f);

        paint.setColor(BG);
        canvas.drawRect(0, 0, W, H, paint);
        // En-tête : nom de la boîte, police de l'appli.
        paint.setColor(GOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(30);
        paint.setTypeface(appTypeface(true));
        paint.setLetterSpacing(0.22f);
        canvas.drawText("WATCH DRAWER", W / 2f, 82, paint);
        paint.setLetterSpacing(0f);
        paint.setColor(TEXT);
        paint.setTextSize(76);
        paint.setTypeface(displayTypeface(false));
        canvas.drawText(name, W / 2f, 172, paint);
        paint.setColor(TEXT2);
        paint.setTextSize(32);
        paint.setTypeface(appTypeface(false));
        canvas.drawText(list.size() + (english() ? " watch(es)" : " montre(s)"), W / 2f, 222, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Tiroir : cadre bois, intérieur doublé, compartiments.
        RectF drawer = new RectF(drawerX, drawerTop, drawerX + drawerW, drawerTop + drawerH);
        paint.setColor(woodDark);
        canvas.drawRoundRect(new RectF(drawer.left, drawer.top + 14, drawer.right,
                drawer.bottom + 14), 30, 30, paint);
        paint.setColor(wood);
        canvas.drawRoundRect(drawer, 30, 30, paint);
        RectF inner = new RectF(innerX, drawerTop + 42, innerX + innerW,
                drawerTop + drawerH - 42);
        paint.setColor(lining);
        canvas.drawRoundRect(inner, 18, 18, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5);
        paint.setColor(woodDark);
        canvas.drawRoundRect(inner, 18, 18, paint);
        // Séparateurs de compartiments
        paint.setStrokeWidth(7);
        for (int c = 1; c < cols; c++) {
            float x = innerX + c * cellW;
            canvas.drawLine(x, inner.top + 10, x, inner.bottom - 10, paint);
        }
        for (int r = 1; r < rows; r++) {
            float y = drawerTop + 58 + r * cellH - 8;
            canvas.drawLine(inner.left + 10, y, inner.right - 10, y, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        // Poignée du tiroir
        paint.setColor(GOLD);
        canvas.drawRoundRect(new RectF(W / 2f - 72, drawer.bottom - 30,
                W / 2f + 72, drawer.bottom - 14), 8, 8, paint);

        for (int i = 0; i < list.size(); i++) {
            Watch w = list.get(i);
            int x = innerX + (i % cols) * cellW;
            int y = drawerTop + 58 + (i / cols) * cellH;
            // Photo : rectangle, fond compris. Coussin discret qui dépasse légèrement.
            RectF photoRect = new RectF(x + 30, y + 18, x + cellW - 30, y + cellW - 34);
            RectF cushion = new RectF(photoRect.left - 14, photoRect.top - 14,
                    photoRect.right + 14, photoRect.bottom + 14);
            // Ombre portée du coussin
            paint.setColor(0x55000000);
            canvas.drawRoundRect(new RectF(cushion.left + 5, cushion.top + 9,
                    cushion.right + 5, cushion.bottom + 9), 30, 30, paint);
            // Bouffant : dégradé radial clair au centre, bords ombrés
            android.graphics.RadialGradient grad = new android.graphics.RadialGradient(
                    cushion.centerX(), cushion.centerY() - cushion.height() * 0.16f,
                    cushion.width() * 0.72f,
                    new int[]{cushionLight, cushionBase, cushionShade},
                    new float[]{0f, 0.62f, 1f}, android.graphics.Shader.TileMode.CLAMP);
            paint.setShader(grad);
            canvas.drawRoundRect(cushion, 30, 30, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            paint.setColor(cushionShade);
            canvas.drawRoundRect(cushion, 30, 30, paint);
            // Pli central, visible dans les marges qui dépassent de la photo
            paint.setStrokeWidth(4);
            paint.setColor(blend(cushionShade, 0xFF000000, 0.25f));
            canvas.drawLine(cushion.centerX(), cushion.top + 6,
                    cushion.centerX(), photoRect.top - 3, paint);
            canvas.drawLine(cushion.centerX(), photoRect.bottom + 3,
                    cushion.centerX(), cushion.bottom - 6, paint);
            paint.setStrokeWidth(2);
            paint.setColor(cushionLight);
            canvas.drawLine(cushion.centerX() + 4, cushion.top + 6,
                    cushion.centerX() + 4, photoRect.top - 3, paint);
            canvas.drawLine(cushion.centerX() + 4, photoRect.bottom + 3,
                    cushion.centerX() + 4, cushion.bottom - 6, paint);
            paint.setStyle(Paint.Style.FILL);

            Bitmap photo = loadThumb(w.photoUri);
            if (photo != null) {
                float scale = Math.max(photoRect.width() / photo.getWidth(),
                        photoRect.height() / photo.getHeight());
                float dw = photo.getWidth() * scale, dh = photo.getHeight() * scale;
                canvas.save();
                android.graphics.Path clip = new android.graphics.Path();
                clip.addRoundRect(photoRect, 18, 18, android.graphics.Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawBitmap(photo, null,
                        new RectF(photoRect.centerX() - dw / 2, photoRect.centerY() - dh / 2,
                                photoRect.centerX() + dw / 2, photoRect.centerY() + dh / 2), paint);
                canvas.restore();
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3);
                paint.setColor(woodDark);
                canvas.drawRoundRect(photoRect, 18, 18, paint);
                paint.setStyle(Paint.Style.FILL);
            } else {
                paint.setColor(GOLD);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(6);
                canvas.drawCircle(photoRect.centerX(), photoRect.centerY(),
                        Math.min(photoRect.width(), photoRect.height()) / 3.4f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            paint.setColor(TEXT);
            paint.setTextSize(29);
            paint.setTypeface(appTypeface(false));
            paint.setTextAlign(Paint.Align.CENTER);
            String label = w.title();
            if (label.length() > 24) label = label.substring(0, 23) + "…";
            canvas.drawText(label, x + cellW / 2f, y + cellW + 44, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }
        // Date en bas à droite
        paint.setColor(TEXT2);
        paint.setTextSize(30);
        paint.setTypeface(italicTypeface());
        paint.setTextAlign(Paint.Align.RIGHT);
        String dateLabel = LocalDate.now().format(
                DateTimeFormatter.ofPattern("d MMMM yyyy", loc()));
        canvas.drawText(dateLabel, W - 70, H - 38, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        pendingFamily = bmp;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_TITLE,
                "watch-drawer-" + name.toLowerCase(loc()).replaceAll("[^a-z0-9]+", "-") + ".png");
        startActivityForResult(intent, REQ_FAMILY);
    }
    // ---------- Écran Tiroir (A, cases) ----------

    private void tabHeader(LinearLayout page, String titleText, String subtitle) {
        page.addView(title(titleText));
        LinearLayout lineRow = new LinearLayout(this);
        lineRow.setOrientation(LinearLayout.HORIZONTAL);
        View line = new View(this);
        line.setBackgroundColor(GOLD);
        lineRow.addView(line, new LinearLayout.LayoutParams(0, dp(2), 2f));
        lineRow.addView(new View(this), new LinearLayout.LayoutParams(0, dp(2), 1f));
        LinearLayout.LayoutParams lp = matchWrap();
        lp.leftMargin = dp(3); lp.topMargin = dp(4); lp.bottomMargin = dp(10);
        page.addView(lineRow, lp);
        if (subtitle != null && !subtitle.isEmpty()) {
            page.addView(text(subtitle, 14, GOLD, true));
            spacer(page, 8);
        }
    }

    private View buildDrawer() {
        LinearLayout page = column();
        tabHeader(page, "Watch Drawer", greeting());
        long loans = store.watches.stream().filter(w -> w.status.equals("Prêt/test")).count();
        page.addView(text(store.watches.size() + " pièces"
                + (loans > 0 ? " · " + loans + " prêt" + (loans > 1 ? "s" : "") + " en cours" : ""),
                13, TEXT2, false));
        spacer(page, 14);

        // Rappels du jour par tag, locaux, sur l'accueil seulement.
        {
            int dow = LocalDate.now().getDayOfWeek().getValue();
            String nowTime = String.format(Locale.ROOT, "%02d:%02d",
                    java.time.LocalTime.now().getHour(), java.time.LocalTime.now().getMinute());
            boolean morningDue = reminderMorningOn
                    && nowTime.compareTo(reminderMorningTime) >= 0;
            boolean eveningDue = reminderEveningOn
                    && nowTime.compareTo(reminderEveningTime) >= 0;
            if (morningDue || eveningDue) {
                for (TagDef t : store.tagBank) {
                    if (t.weekday != dow) continue;
                    if (t.moment == 2 && !eveningDue) continue;
                    if (t.moment != 2 && !morningDue) continue;
                    if (store.participation(LocalDate.now(), t.name) != 0) continue;
                    LinearLayout banner = new LinearLayout(this);
                    banner.setOrientation(LinearLayout.HORIZONTAL);
                    banner.setGravity(Gravity.CENTER_VERTICAL);
                    banner.setBackground(rounded(SURFACE, BORDER, 999));
                    banner.setPadding(dp(14), dp(6), dp(6), dp(6));
                    TextView tagLab = text("#" + t.name, 14, TEXT, true);
                    tagLab.setSingleLine(true);
                    tagLab.setEllipsize(TextUtils.TruncateAt.END);
                    banner.addView(tagLab, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Button join = partChip("✔", false, 36);
                    join.setContentDescription(tr("Je participe"));
                    join.setOnClickListener(v -> {
                        store.setParticipation(LocalDate.now(), t.name, 1);
                        store.save();
                        show("tiroir");
                    });
                    Button skip = partChip("✖", false, 36);
                    skip.setContentDescription(tr("Pas cette fois"));
                    skip.setOnClickListener(v -> {
                        store.setParticipation(LocalDate.now(), t.name, -1);
                        store.save();
                        show("tiroir");
                    });
                    banner.addView(join, new LinearLayout.LayoutParams(dp(58), dp(36)));
                    spacerH(banner, 6);
                    banner.addView(skip, new LinearLayout.LayoutParams(dp(58), dp(36)));
                    page.addView(banner, matchWrap());
                    spacer(page, 12);
                }
            }
        }

        // Montre(s) du jour, mise(s) en avant
        LocalDate today = LocalDate.now();
        WearDay todayDay = store.day(today);
        List<Watch> todayWatches = new ArrayList<>();
        if (todayDay != null) {
            for (WearEntry e : todayDay.entries) {
                Watch tw = store.byId(e.watchId);
                if (tw != null) todayWatches.add(tw);
            }
        }
        Watch todayWatch = todayWatches.isEmpty() ? null : todayWatches.get(0);
        LinearLayout hero = card(HERO, GOLD);
        hero.setBackground(roundedStroke(HERO, GOLD, 24, 4));
        if (todayWatch != null) {
            TextView lab = text(todayWatches.size() > 1
                    ? "MONTRES DU JOUR · " + todayWatches.size() : "MONTRE DU JOUR",
                    10, GOLD_DARK, true);
            lab.setBackground(rounded(GOLD, 0, 999));
            lab.setPadding(dp(9), dp(3), dp(9), dp(3));
            LinearLayout labRow = new LinearLayout(this);
            labRow.addView(lab, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            hero.addView(labRow);
            spacer(hero, 8);
            hero.addView(watchVisual(todayWatch, 150));
            spacer(hero, 8);
            StringBuilder names = new StringBuilder();
            for (Watch tw : todayWatches) {
                if (names.length() > 0) names.append("  ·  ");
                names.append(tw.title());
                if (todayWatches.size() > 1) {
                    WearEntry te = todayDay.entry(tw.id);
                    if (te != null) names.append(" ").append(Math.round(todayDay.shareOf(te) * 100)).append(" %");
                }
            }
            TextView name = text(names.toString(), 21, TEXT, false);
            name.setTypeface(displayTypeface(false));
            hero.addView(name);
            long dayPhotos = todayDay.entries.stream()
                    .filter(e -> !e.photoUri.isEmpty()).count();
            hero.addView(text(dayPhotos == 0
                    ? "Photo du jour à ajouter depuis la fiche du jour"
                    : dayPhotos + " photo(s) du jour · référencée(s) depuis ta galerie",
                    12.5f, TEXT2, false));
            hero.setOnClickListener(v -> { selectedDay = today; show("jour"); });
        } else {
            hero.addView(text("Aujourd’hui, tu portes…", 18, TEXT, true));
            spacer(hero, 4);
            hero.addView(text("Choisis la ou les montres du jour, le calendrier et les stats suivront tout seuls.",
                    13, TEXT2, false));
            spacer(hero, 10);
            Button choose = button("Choisir la montre du jour", true);
            choose.setOnClickListener(v -> chooseWatchForDay(today));
            hero.addView(choose, matchWrap());
        }
        page.addView(hero, matchWrap());
        spacer(page, 14);

        // Densité au choix : 2, 3, 4 pièces par ligne, ou liste détaillée
        LinearLayout densityInline = densitySelector();
        page.addView(densityInline, matchWrap());
        spacer(page, 12);

        if (store.watches.isEmpty()) {
            LinearLayout empty = card(SURFACE, BORDER);
            empty.addView(text("Ton tiroir est vide", 16, TEXT, true));
            empty.addView(text("Ajoute ta première montre : marque et modèle suffisent, le reste quand tu veux.",
                    13, TEXT2, false));
            page.addView(empty, matchWrap());
            spacer(page, 10);
        } else if (density == 5) {
            List<String> boxIds = new ArrayList<>();
            for (WatchBox b : store.boxes) boxIds.add(b.id);
            if (!store.watchesInBox("").isEmpty() || boxIds.isEmpty()) boxIds.add("");
            for (String boxId : boxIds) {
                List<Watch> inBox = store.watchesInBox(boxId);
                LinearLayout boxCard = card(SURFACE, BORDER);
                LinearLayout head = new LinearLayout(this);
                head.setOrientation(LinearLayout.HORIZONTAL);
                head.setGravity(Gravity.CENTER_VERTICAL);
                TextView boxName = text(boxId.isEmpty() ? "Sans boîte" : store.boxName(boxId),
                        18, TEXT, true);
                boxName.setTypeface(displayTypeface(false));
                head.addView(boxName, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                head.addView(text(inBox.size() + " ›", 14, GOLD, true));
                boxCard.addView(head);
                spacer(boxCard, 8);
                if (inBox.isEmpty()) {
                    boxCard.addView(text("Aucune montre rangée pour l’instant.", 13, TEXT2, false));
                } else {
                    boxCard.addView(boxWatchRows(inBox), matchWrap());
                }
                boxCard.setOnClickListener(v -> { selectedBoxId = boxId; show("boite"); });
                page.addView(boxCard, matchWrap());
                spacer(page, 12);
            }
            Button newBox = button("＋  Nouvelle boîte", false);
            newBox.setOnClickListener(v -> createBoxDialog(box -> {
                selectedBoxId = box.id;
                show("boite");
            }));
            page.addView(newBox, matchWrap());
            spacer(page, 10);
        } else if (density == 1) {
            for (Watch w : store.watches) {
                boolean isToday = todayWatch != null && todayWatch.id.equals(w.id);
                LinearLayout rowCard = new LinearLayout(this);
                rowCard.setOrientation(LinearLayout.HORIZONTAL);
                rowCard.setGravity(Gravity.CENTER_VERTICAL);
                rowCard.setBackground(rounded(SURFACE2, isToday ? GOLD : BORDER, 20));
                rowCard.setPadding(dp(12), dp(10), dp(12), dp(10));
                FrameLayout visualBox = new FrameLayout(this);
                visualBox.addView(watchVisual(w, 76));
                rowCard.addView(visualBox, new LinearLayout.LayoutParams(dp(84), dp(76)));
                spacerH(rowCard, 12);
                LinearLayout infos = column();
                TextView name = text(w.title(), 17, TEXT, false);
                name.setTypeface(displayTypeface(false));
                infos.addView(name);
                StringBuilder specs = new StringBuilder();
                if (!w.diameter.isEmpty()) specs.append(w.diameter).append(" mm");
                if (!w.movementType.equals("À définir")) {
                    if (specs.length() > 0) specs.append(" · ");
                    specs.append(w.movementType);
                }
                if (!w.status.equals("Possédée")) {
                    if (specs.length() > 0) specs.append(" · ");
                    specs.append(w.status);
                }
                if (specs.length() > 0) infos.addView(text(specs.toString(), 12.5f, TEXT2, false));
                infos.addView(text(lastWornLabel(w), 12.5f, GOLD, true));
                rowCard.addView(infos, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                rowCard.addView(text("›", 22, GOLD, true));
                rowCard.setOnClickListener(v -> { selectedWatchId = w.id; show("fiche"); });
                page.addView(rowCard, matchWrap());
                spacer(page, 10);
            }
        } else {
            int cols = density;
            int visualH = cols == 2 ? 104 : cols == 3 ? 78 : 58;
            float brandSize = cols == 2 ? 14 : cols == 3 ? 12.5f : 11;
            float metaSize = cols == 2 ? 12 : cols == 3 ? 11 : 10;
            for (int i = 0; i < store.watches.size(); i += cols) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int j = i; j < Math.min(i + cols, store.watches.size()); j++) {
                    Watch w = store.watches.get(j);
                    boolean isToday = todayWatch != null && todayWatch.id.equals(w.id);
                    LinearLayout cell = card(SURFACE2, isToday ? GOLD : BORDER);
                    cell.setPadding(dp(10), dp(10), dp(10), dp(10));
                    cell.addView(watchVisual(w, visualH));
                    spacer(cell, 8);
                    TextView brand = text(w.brand.isEmpty() ? w.title() : w.brand,
                            brandSize, TEXT, true);
                    brand.setSingleLine(true);
                    brand.setEllipsize(TextUtils.TruncateAt.END);
                    cell.addView(brand);
                    if (!w.model.isEmpty() && cols < 4) {
                        TextView model = text(w.model, metaSize + 0.5f, TEXT2, false);
                        model.setSingleLine(true);
                        model.setEllipsize(TextUtils.TruncateAt.END);
                        cell.addView(model);
                    }
                    String meta = lastWornLabel(w);
                    if (w.status.equals("Prêt/test")) meta = "Prêt/test · " + meta;
                    if (!w.status.equals("Possédée")) meta = w.status + " · " + meta;
                    TextView metaTv = text(meta, metaSize, GOLD, true);
                    metaTv.setSingleLine(true);
                    metaTv.setEllipsize(TextUtils.TruncateAt.END);
                    cell.addView(metaTv);
                    cell.setOnClickListener(v -> { selectedWatchId = w.id; show("fiche"); });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lp.setMargins(j == i ? 0 : dp(5), 0,
                            j == Math.min(i + cols, store.watches.size()) - 1 ? 0 : dp(5), dp(10));
                    row.addView(cell, lp);
                }
                int missing = cols - (store.watches.size() - i);
                for (int k = 0; k < missing; k++) {
                    View filler = new View(this);
                    row.addView(filler, new LinearLayout.LayoutParams(0, 1, 1f));
                }
                page.addView(row, matchWrap());
            }
        }

        spacer(page, 4);
        Button add = button("＋  Ajouter une montre", true);
        add.setOnClickListener(v -> { editing = new Watch(); show("edition"); });
        page.addView(add, matchWrap());

        // Affichage sticky : même bandeau que les périodes Stats.
        return stickyWrap(page, densityInline, densitySelector(true));
    }

    /** Choix des montres portées un jour donné : photo de couverture, cases à cocher, sans limite. */
    private void chooseWatchForDay(LocalDate date) {
        if (store.watches.isEmpty()) {
            toast("Ajoute d’abord une montre au tiroir");
            return;
        }
        WearDay current = store.day(date);
        int count = store.watches.size();
        boolean[] checked = new boolean[count];
        int[] shares = new int[count];
        for (int i = 0; i < count; i++) {
            WearEntry e = current != null ? current.entry(store.watches.get(i).id) : null;
            checked[i] = e != null;
            if (e != null && current != null) {
                shares[i] = (int) Math.round(current.shareOf(e) * 100 / 5.0) * 5;
            }
        }
        ScrollView scrollList = new ScrollView(this);
        LinearLayout list = column();
        list.setPadding(dp(14), dp(8), dp(14), dp(8));
        list.setBackgroundColor(BG);
        list.addView(text("Coche les montres portées. La proportion de chacune "
                + "se règle ensuite dans la fiche du jour, quand la journée est connue.",
                12, TEXT2, false));
        spacer(list, 8);
        List<SeekBar> sliders = new ArrayList<>();
        List<TextView> shareLabels = new ArrayList<>();
        List<LinearLayout> sliderRows = new ArrayList<>();
        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            int checkedCount = 0;
            for (boolean c : checked) if (c) checkedCount++;
            for (int i = 0; i < count; i++) {
                sliderRows.get(i).setVisibility(View.GONE); // proportion : fiche du jour
                sliders.get(i).setProgress(Math.max(1, shares[i] / 5));
                shareLabels.get(i).setText(shares[i] + " %");
            }
        };
        java.util.function.IntConsumer equalize = unused -> {
            List<Integer> ids = new ArrayList<>();
            for (int i = 0; i < count; i++) if (checked[i]) ids.add(i);
            if (ids.size() == 1) { shares[ids.get(0)] = 100; return; }
            if (ids.isEmpty()) return;
            int base = (100 / ids.size() / 5) * 5;
            int rest = 100 - base * ids.size();
            for (int i : ids) {
                shares[i] = base + (rest >= 5 ? 5 : 0);
                if (rest >= 5) rest -= 5;
            }
        };
        if (current == null) equalize.accept(0);
        for (int i = 0; i < count; i++) {
            Watch w = store.watches.get(i);
            LinearLayout block = column();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(10), dp(8));
            FrameLayout visualBox = new FrameLayout(this);
            String thumbUri = w.photoUri;
            if (!thumbUri.isEmpty()) {
                ImageView iv = new ImageView(this);
                loadThumbAsync(iv, thumbUri);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setClipToOutline(true);
                iv.setBackground(rounded(SURFACE2, 0, 12));
                visualBox.addView(iv, new FrameLayout.LayoutParams(dp(52), dp(52)));
            } else {
                visualBox.addView(new WatchArtView(this, w.title()),
                        new FrameLayout.LayoutParams(dp(52), dp(52)));
            }
            row.addView(visualBox, new LinearLayout.LayoutParams(dp(52), dp(52)));
            spacerH(row, 12);
            LinearLayout infos = column();
            infos.addView(text(w.title(), 15, TEXT, true));
            infos.addView(text(lastWornLabel(w), 12, TEXT2, false));
            row.addView(infos, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView check = text(checked[i] ? "✓" : "", 18, GOLD_DARK, true);
            check.setGravity(Gravity.CENTER);
            check.setBackground(rounded(checked[i] ? GOLD : SURFACE, BORDER, 999));
            row.addView(check, new LinearLayout.LayoutParams(dp(34), dp(34)));
            row.setBackground(rounded(checked[i] ? HERO : SURFACE,
                    checked[i] ? GOLD : BORDER, 16));
            block.addView(row, matchWrap());
            LinearLayout sliderRow = new LinearLayout(this);
            sliderRow.setOrientation(LinearLayout.HORIZONTAL);
            sliderRow.setGravity(Gravity.CENTER_VERTICAL);
            sliderRow.setPadding(dp(10), 0, dp(10), 0);
            SeekBar slider = new SeekBar(this);
            slider.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
            slider.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));
            slider.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(BORDER));
            slider.setMax(20);
            slider.setProgress(Math.max(1, shares[i] / 5));
            TextView shareLabel = text(shares[i] + " %", 14, GOLD, true);
            shareLabel.setGravity(Gravity.END);
            sliderRow.addView(slider, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            sliderRow.addView(shareLabel, new LinearLayout.LayoutParams(dp(56),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            block.addView(sliderRow, matchWrap());
            sliders.add(slider);
            shareLabels.add(shareLabel);
            sliderRows.add(sliderRow);
            final int idx = i;
            row.setOnClickListener(v -> {
                checked[idx] = !checked[idx];
                check.setText(checked[idx] ? "✓" : "");
                check.setBackground(rounded(checked[idx] ? GOLD : SURFACE, BORDER, 999));
                row.setBackground(rounded(checked[idx] ? HERO : SURFACE,
                        checked[idx] ? GOLD : BORDER, 16));
                equalize.accept(0);
                refresh[0].run();
            });
            slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    if (!fromUser) return;
                    int value = Math.max(5, Math.min(90, progress * 5));
                    int delta = value - shares[idx];
                    if (delta == 0) return;
                    shares[idx] = value;
                    List<Integer> others = new ArrayList<>();
                    for (int k = idx + 1; k < count; k++) if (checked[k]) others.add(k);
                    if (others.isEmpty()) {
                        for (int k = 0; k < idx; k++) if (checked[k]) others.add(k);
                    }
                    int guard = 0;
                    while (delta != 0 && guard++ < 60) {
                        boolean moved = false;
                        for (int k : others) {
                            if (delta == 0) break;
                            if (delta > 0 && shares[k] > 5) { shares[k] -= 5; delta -= 5; moved = true; }
                            else if (delta < 0 && shares[k] < 90) { shares[k] += 5; delta += 5; moved = true; }
                        }
                        if (!moved) { shares[idx] -= delta; break; }
                    }
                    refresh[0].run();
                }
                @Override public void onStartTrackingTouch(SeekBar bar) { }
                @Override public void onStopTrackingTouch(SeekBar bar) { }
            });
            list.addView(block, matchWrap());
            spacer(list, 8);
        }
        refresh[0].run();
        scrollList.addView(list);
        new Dlg()
                .setTitle(date.equals(LocalDate.now()) ? "Montres du jour"
                        : "Portées le " + date.format(
                                DateTimeFormatter.ofPattern("d MMMM", loc())))
                .setView(scrollList)
                .setNegativeButton("Fermer", null)
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    List<String> ids = new ArrayList<>();
                    java.util.Map<String, Integer> shareMap = new HashMap<>();
                    for (int i = 0; i < count; i++) {
                        if (checked[i]) {
                            ids.add(store.watches.get(i).id);
                            shareMap.put(store.watches.get(i).id, shares[i]);
                        }
                    }
                    store.setDaySelection(date, ids, shareMap);
                    store.save();
                    show(screen);
                })
                .show();
    }

    // ---------- Écran Fiche montre ----------


    private LinearLayout accordion(LinearLayout page, String title, String summary,
                           boolean open, View content) {
        LinearLayout box = card(SURFACE, BORDER);
        TextView head = text(tr(title) + (open ? "  ▾" : "  ▸")
                + (summary.isEmpty() ? "" : "   " + tr(summary)), 15, TEXT, true);
        box.addView(head);
        content.setVisibility(open ? View.VISIBLE : View.GONE);
        spacer(box, 6);
        box.addView(content, matchWrap());
        head.setOnClickListener(v -> {
            boolean nowOpen = content.getVisibility() != View.VISIBLE;
            content.setVisibility(nowOpen ? View.VISIBLE : View.GONE);
            head.setText(tr(title) + (nowOpen ? "  ▾" : "  ▸")
                    + (summary.isEmpty() ? "" : "   " + tr(summary)));
        });
        page.addView(box, matchWrap());
        spacer(page, 10);
        return box;
    }

    private LinearLayout ficheActionBar(Watch w) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        bar.setElevation(dp(6));
        String[][] actions = {{"＋","Porter"},{"✎","Modifier"},{"#","Tags"},{"▦","Boîte"},{"▣","Doc"}};
        for (String[] a : actions) {
            String label = a[1];
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            TextView icon = text(a[0], 17, GOLD, true);
            icon.setGravity(Gravity.CENTER);
            item.addView(icon);
            TextView lab = text(label, 10.5f, TEXT, false);
            lab.setGravity(Gravity.CENTER);
            item.addView(lab);
            item.setOnClickListener(v -> {
                switch (label) {
                    case "Porter":
                        store.addToDay(LocalDate.now(), w.id); store.save();
                        toast(w.title() + " portée aujourd’hui"); show("tiroir"); break;
                    case "Modifier": editing = copyOf(w); show("edition"); break;
                    case "Tags": editing = copyOf(w); focusField = "tags"; show("edition"); break;
                    case "Boîte": chooseBoxForWatch(w); break;
                    default:
                        if (!w.docUri.isEmpty()) openUri(w.docUri); else pickWatchDoc(w.id);
                        break;
                }
            });
            bar.addView(item, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return bar;
    }


    private View watchSchema(Watch w, int mode) {
        View v = new View(this) {
            @Override protected void onDraw(Canvas c) {
                super.onDraw(c);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2));
                paint.setColor(TEXT2);
                if (mode == 2) { // carte garantie format carte de crédit
                    float cw = getWidth() * 0.92f, ch = cw * 0.63f;
                    android.graphics.RectF card = new android.graphics.RectF(
                            cx - cw / 2, cy - ch / 2, cx + cw / 2, cy + ch / 2);
                    paint.setStyle(Paint.Style.FILL); paint.setColor(0xFF1D140E);
                    c.drawRoundRect(card, dp(18), dp(18), paint);
                    paint.setStyle(Paint.Style.STROKE); paint.setColor(GOLD);
                    c.drawRoundRect(card, dp(18), dp(18), paint);
                    paint.setStyle(Paint.Style.FILL); paint.setColor(0xFFF3E9D2);
                    paint.setTextSize(dp(17)); paint.setFakeBoldText(true);
                    c.drawText("WATCH DRAWER", card.left + dp(20), card.top + dp(34), paint);
                    paint.setColor(GOLD); paint.setTextSize(dp(13));
                    c.drawText("GARANTIE", card.right - dp(92), card.top + dp(34), paint);
                    paint.setFakeBoldText(false); paint.setTextSize(dp(14));
                    String[][] rows = {{"Référence", w.reference.isEmpty() ? "—" : w.reference},
                            {"Achat", orDash(w.purchaseDate)},
                            {"Garantie", orDash(w.warrantyEnd)},
                            {"Série", w.serial.isEmpty() ? "—" : "••••••"}};
                    for (int i = 0; i < rows.length; i++) {
                        float y = card.top + dp(72) + i * dp(30);
                        paint.setColor(0xFFC8BEAF);
                        c.drawText(tr(rows[i][0]), card.left + dp(20), y, paint);
                        paint.setColor(0xFFF3E9D2); paint.setFakeBoldText(true);
                        float tw = paint.measureText(rows[i][1]);
                        c.drawText(rows[i][1], card.right - dp(20) - tw, y, paint);
                        paint.setFakeBoldText(false);
                    }
                    return;
                }
                float r = Math.min(getWidth(), getHeight()) * 0.34f;
                if (mode == 0) { // face technique
                    for (int sgn = -1; sgn <= 1; sgn += 2) {
                        android.graphics.Path strap = new android.graphics.Path();
                        strap.moveTo(cx - r * 0.42f, cy + sgn * r * 0.92f);
                        strap.lineTo(cx + r * 0.42f, cy + sgn * r * 0.92f);
                        strap.lineTo(cx + r * 0.34f, cy + sgn * r * 1.55f);
                        strap.lineTo(cx - r * 0.34f, cy + sgn * r * 1.55f);
                        strap.close(); c.drawPath(strap, paint);
                    }
                    for (float rr : new float[]{r, r * 0.94f, r * 0.86f, r * 0.78f})
                        c.drawCircle(cx, cy, rr, paint);
                    paint.setStyle(Paint.Style.FILL); paint.setColor(GOLD);
                    c.drawRoundRect(new android.graphics.RectF(cx + r, cy - dp(10),
                            cx + r + dp(16), cy + dp(10)), dp(4), dp(4), paint);
                    paint.setColor(TEXT);
                    for (int i = 0; i < 12; i++) {
                        double a = i * Math.PI / 6;
                        paint.setStrokeWidth(dp(i % 3 == 0 ? 4 : 3));
                        paint.setStyle(Paint.Style.STROKE); paint.setColor(TEXT);
                        c.drawLine(cx + (float) Math.sin(a) * r * 0.62f,
                                cy - (float) Math.cos(a) * r * 0.62f,
                                cx + (float) Math.sin(a) * r * 0.74f,
                                cy - (float) Math.cos(a) * r * 0.74f, paint);
                    }
                    paint.setStrokeWidth(dp(5));
                    c.drawLine(cx, cy, cx - r * 0.36f, cy - r * 0.44f, paint);
                    c.drawLine(cx, cy, cx + r * 0.52f, cy - r * 0.26f, paint);
                    paint.setStyle(Paint.Style.FILL); paint.setColor(GOLD);
                    c.drawCircle(cx, cy, dp(5), paint);
                    paint.setColor(TEXT); paint.setTextSize(dp(14)); paint.setFakeBoldText(true);
                    String dim = "Ø " + mm(w.diameter) + " · " + mm(w.lugToLug)
                            + " · " + mm(w.lugWidth) + " · " + mm(w.thickness);
                    c.drawText(dim, cx - paint.measureText(dim) / 2, getHeight() - dp(10), paint);
                } else { // dos mouvement adapté
                    c.drawCircle(cx, cy, r, paint);
                    c.drawCircle(cx, cy, r * 0.88f, paint);
                    boolean quartz = w.movementType.equals("Quartz")
                            || w.movementType.equals("Solaire");
                    paint.setColor(GOLD);
                    if (quartz) {
                        c.drawRoundRect(new android.graphics.RectF(cx - r * 0.55f, cy - r * 0.38f,
                                cx + r * 0.55f, cy + r * 0.38f), dp(10), dp(10), paint);
                        c.drawCircle(cx + r * 0.32f, cy - r * 0.12f, r * 0.18f, paint);
                        paint.setStyle(Paint.Style.FILL); paint.setTextSize(dp(18));
                        paint.setFakeBoldText(true);
                        c.drawText(w.movementType.equals("Solaire") ? "SOLAR" : "QUARTZ",
                                cx - r * 0.48f, cy + r * 0.12f, paint);
                    } else {
                        float[][] gears = {{-0.34f, -0.24f, 0.34f}, {0.38f, 0.05f, 0.26f},
                                {-0.05f, 0.48f, 0.38f}};
                        for (float[] g : gears) {
                            float gx = cx + g[0] * r, gy = cy + g[1] * r, gr = g[2] * r;
                            c.drawCircle(gx, gy, gr, paint);
                            for (int i = 0; i < 8; i++) {
                                double a = i * Math.PI / 4;
                                c.drawLine(gx + (float) Math.cos(a) * gr,
                                        gy + (float) Math.sin(a) * gr,
                                        gx + (float) Math.cos(a) * (gr + dp(5)),
                                        gy + (float) Math.sin(a) * (gr + dp(5)), paint);
                            }
                        }
                        if (w.movementType.equals("Automatique")) {
                            paint.setColor(TEXT); paint.setStrokeWidth(dp(10));
                            c.drawArc(new android.graphics.RectF(cx - r * 0.68f, cy - r * 0.68f,
                                    cx + r * 0.68f, cy + r * 0.68f), 190, 160, false, paint);
                        }
                    }
                    paint.setStyle(Paint.Style.FILL); paint.setColor(TEXT);
                    paint.setTextSize(dp(14)); paint.setFakeBoldText(true);
                    String mv = tr(w.movementType)
                            + (w.calibre.isEmpty() ? "" : " · " + w.calibre)
                            + " · " + powerReserveLabel(w);
                    c.drawText(mv, cx - paint.measureText(mv) / 2, getHeight() - dp(10), paint);
                }
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(mode == 2 ? 250 : 330)));
        v.setOnClickListener(x -> { editing = copyOf(w); show("edition"); });
        return v;
    }

    private View buildFiche() {
        Watch w = store.byId(selectedWatchId);
        if (w == null) return buildDrawer();
        LinearLayout page = column();

        TextView back = text("‹  Tiroir", 14, GOLD, true);
        back.setOnClickListener(v -> show("tiroir"));
        page.addView(back);
        spacer(page, 10);
        page.addView(kicker(w.status));
        page.addView(watchVisual(w, 210));
        spacer(page, 10);
        TextView name = text(w.title(), 26, TEXT, false);
        name.setTypeface(displayTypeface(false));
        page.addView(name);
        LinearLayout actionBar = ficheActionBar(w);
        page.addView(actionBar, matchWrap());
        spacer(page, 12);
        java.util.Map<String, View> sectionAnchors = new java.util.HashMap<>();
        String[] shortcutLabels = {"Identité", "Dimensions", "Mouvement", "Porté",
                "Dates importantes", "Photos du jour", "Achat / vente", "Tags et notes"};
        for (int i = 0; i < shortcutLabels.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, shortcutLabels.length); j++) {
                String lab = shortcutLabels[j];
                TextView chip = text(lab, 13, TEXT, true);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(8), dp(10), dp(8), dp(10));
                chip.setBackground(rounded(SURFACE, BORDER, 999));
                chip.setOnClickListener(v -> {
                    View target = sectionAnchors.get(lab);
                    if (target != null && currentScroll != null) {
                        int[] loc = new int[2]; target.getLocationOnScreen(loc);
                        int[] rootLoc = new int[2]; currentScroll.getLocationOnScreen(rootLoc);
                        int y = currentScroll.getScrollY() + loc[1] - rootLoc[1] - dp(90);
                        currentScroll.smoothScrollTo(0, Math.max(0, y));
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(j == i ? 0 : dp(4), 0, j == i ? dp(4) : 0, dp(8));
                row.addView(chip, lp);
            }
            page.addView(row, matchWrap());
        }
        spacer(page, 4);
        // Specs en grille 2 colonnes
        String[][] specs = {
                {w.diameter.contains("x") || w.diameter.contains("X") ? "Dimensions" : "Diamètre", mm(w.diameter)},
                {"Cornes à cornes", mm(w.lugToLug)},
                {"Épaisseur", mm(w.thickness)},
                {"Entrecorne", mm(w.lugWidth)},
                {"Étanchéité", w.waterResistance.isEmpty() ? "—" : w.waterResistance},
                {"Mouvement", w.movementType},
                {"Réserve de marche", powerReserveLabel(w)},
                {"Type", w.watchTypes.isEmpty() ? "—" : String.join(" + ", w.watchTypes)},
                {"Nationalité", w.nationalities.isEmpty() ? "—" : String.join(" + ", w.nationalities)},
                {"Calibre", w.calibre.isEmpty() ? "—" : w.calibre},
                {"Année/édition", w.yearEdition.isEmpty() ? "—" : w.yearEdition},
                {"Portés", fmtDays(store.wearDays(w.id)) + " jours"},
        };
        String[] specKeys = {"diameter", "lugToLug", "thickness", "lugWidth",
                "waterResistance", "movement", "powerReserve", "type", "nationality",
                "calibre", "yearEdition", ""};
        LinearLayout identityBox = column();
        LinearLayout dimensionsBox = column();
        LinearLayout movementBox = column();
        for (int i = 0; i < specs.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, specs.length); j++) {
                LinearLayout cell = column();
                cell.setBackground(rounded(SURFACE, BORDER, 999));
                cell.setPadding(dp(16), dp(10), dp(16), dp(10));
                cell.addView(text(tr(specs[j][0]).toUpperCase(loc()), 10, GOLD, true));
                cell.addView(text(specs[j][1], 15, TEXT, true));
                final String key = specKeys[j];
                if (!key.isEmpty()) {
                    cell.setOnClickListener(v -> {
                        editing = copyOf(w);
                        focusField = key;
                        show("edition");
                    });
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(j == i ? 0 : dp(4), 0, j == i ? dp(4) : 0, dp(8));
                row.addView(cell, lp);
            }
            if (i < 6) dimensionsBox.addView(row, matchWrap());
            else if (i < 10) movementBox.addView(row, matchWrap());
            else identityBox.addView(row, matchWrap());
        }
        sectionAnchors.put("Identité", accordion(page, "Identité", w.reference.isEmpty() ? w.status : "Réf. " + w.reference, true, identityBox));
        sectionAnchors.put("Dimensions", accordion(page, "Dimensions", mm(w.diameter), false, dimensionsBox));
        sectionAnchors.put("Mouvement", accordion(page, "Mouvement", w.movementType, false, movementBox));

        // Porté : semaine, mois, année, total, coût par porté
        LocalDate now = LocalDate.now();
        LocalDate weekStart = now.minusDays(now.getDayOfWeek().getValue() - 1);
        double wearsTotal = store.wearDays(w.id);
        LinearLayout worn = card(SURFACE, BORDER);
        worn.addView(text("Porté", 16, TEXT, true));
        spacer(worn, 6);
        worn.addView(text("Cette semaine : "
                + fmtDays(store.wearDaysBetween(w.id, weekStart, weekStart.plusDays(6)))
                + " · Ce mois : " + fmtDays(store.wearDaysBetween(w.id,
                        now.withDayOfMonth(1), now.withDayOfMonth(now.lengthOfMonth())))
                + " · Cette année : " + fmtDays(store.wearDaysBetween(w.id,
                        now.withDayOfYear(1), now.withDayOfYear(now.lengthOfYear()))),
                13.5f, TEXT2, false));
        worn.addView(text("Total : " + fmtDays(wearsTotal) + " jour" + (wearsTotal > 1 ? "s" : "")
                + " · " + lastWornLabel(w), 13.5f, TEXT2, false));
        if (w.priceEuros() > 0 && wearsTotal > 0) {
            worn.addView(text("Coût par porté : "
                    + String.format(loc(), "%,.2f €", costPerWear(w.priceEuros(), wearsTotal)),
                    14, GOLD, true));
        } else if (w.priceEuros() > 0) {
            worn.addView(text("Coût par porté : dès le premier porté renseigné.",
                    13, TEXT2, false));
        }
        sectionAnchors.put("Porté", accordion(page, "Porté", "", false, worn));

        // Dates importantes à venir
        LinearLayout dates = card(SURFACE, BORDER);
        dates.addView(text("Dates importantes", 16, TEXT, true));
        spacer(dates, 6);
        List<String[]> upcoming = upcomingDates(w);
        if (upcoming.isEmpty()) {
            dates.addView(text("Renseigne retour de prêt, fin de garantie ou prochaine "
                    + "révision dans « Modifier la fiche » : elles apparaîtront ici, "
                    + "avec l’anniversaire d’achat.", 13, TEXT2, false));
        } else {
            for (String[] u : upcoming) {
                boolean soon = u[2].equals("soon");
                dates.addView(text(u[0] + " : " + u[1], 13.5f,
                        soon ? GOLD : TEXT2, soon));
            }
        }
        sectionAnchors.put("Dates importantes", accordion(page, "Dates importantes", "", false, dates));

        // Galerie : photos du jour de cette montre uniquement
        List<Map.Entry<LocalDate, String>> gallery = new ArrayList<>();
        for (Map.Entry<String, WearDay> e : store.wear.entrySet()) {
            WearEntry en = e.getValue().entry(w.id);
            if (en == null || en.photoUri.isEmpty()) continue;
            try { gallery.add(new java.util.AbstractMap.SimpleEntry<>(
                    LocalDate.parse(e.getKey()), en.photoUri)); }
            catch (Exception ignored) { }
        }
        gallery.sort((a, b) -> b.getKey().compareTo(a.getKey()));
        LinearLayout gal = card(SURFACE, BORDER);
        gal.addView(text("Photos du jour", 16, TEXT, true));
        spacer(gal, 6);
        if (gallery.isEmpty()) {
            gal.addView(text("Aucune photo du jour pour cette montre. Ajoute-en depuis "
                    + "la fiche d’une journée du calendrier.", 13, TEXT2, false));
        } else {
            for (int i = 0; i < gallery.size(); i += 3) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int j = i; j < Math.min(i + 3, gallery.size()); j++) {
                    LocalDate d = gallery.get(j).getKey();
                    LinearLayout cell = column();
                    String thumbUri = gallery.get(j).getValue();
                    if (!thumbUri.isEmpty()) {
                        ImageView iv = new ImageView(this);
                        loadThumbAsync(iv, thumbUri);
                        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        iv.setClipToOutline(true);
                        iv.setBackground(rounded(SURFACE2, 0, 12));
                        cell.addView(iv, new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(92)));
                    } else {
                        cell.addView(new WatchArtView(this, w.title()),
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT, dp(92)));
                    }
                    TextView dl = text(d.format(DateTimeFormatter.ofPattern(
                            "d MMM yyyy", loc())), 11, TEXT2, false);
                    dl.setGravity(Gravity.CENTER);
                    cell.addView(dl);
                    cell.setOnClickListener(v -> { selectedDay = d; show("jour"); });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lp.setMargins(j == i ? 0 : dp(4), 0,
                            j == Math.min(i + 3, gallery.size()) - 1 ? 0 : dp(4), dp(8));
                    row.addView(cell, lp);
                }
                gal.addView(row, matchWrap());
            }
        }
        sectionAnchors.put("Photos du jour", accordion(page, "Photos du jour", "", false, gal));

        // Achat & papiers
        LinearLayout papers = card(SURFACE, BORDER);
        papers.addView(text("Achat & papiers", 16, TEXT, true));
        spacer(papers, 6);
        papers.addView(text("Date d’achat : " + orDash(w.purchaseDate), 13.5f, TEXT2, false));
        papers.addView(text("Prix : " + (w.priceEuros() >= 0
                ? String.format(loc(), "%,.0f €", w.priceEuros()) : "—"), 13.5f, TEXT2, false));
        if (!w.seller.isEmpty()) papers.addView(text("Vendeur : " + w.seller, 13.5f, TEXT2, false));
        if (!w.saleDate.isEmpty()) papers.addView(text("Date de vente : " + w.saleDate, 13.5f, TEXT2, false));
        if (!w.salePrice.isEmpty()) papers.addView(text("Prix de vente : " + w.salePrice + " €", 13.5f, TEXT2, false));
        if (!w.buyer.isEmpty()) papers.addView(text("Acheteur : " + w.buyer, 13.5f, TEXT2, false));
        if (!w.warrantyEnd.isEmpty()) papers.addView(text("Fin de garantie : " + w.warrantyEnd, 13.5f, TEXT2, false));
        TextView serial = text("N° de série : " + (w.serial.isEmpty() ? "—"
                : serialRevealed ? w.serial : "••••••  (toucher pour révéler)"), 13.5f, TEXT2, false);
        serial.setOnClickListener(v -> { serialRevealed = !serialRevealed; show("fiche"); });
        papers.addView(serial);
        spacer(papers, 8);
        if (!w.docUri.isEmpty()) {
            Button openDoc = button("Ouvrir le document lié"
                    + (w.docName.isEmpty() ? "" : " · " + w.docName), false);
            openDoc.setOnClickListener(v -> openUri(w.docUri));
            papers.addView(openDoc, matchWrap());
            spacer(papers, 6);
        }
        Button linkDoc = button(w.docUri.isEmpty()
                ? "Lier facture / document (sans copie)" : "Remplacer le document lié", false);
        linkDoc.setOnClickListener(v -> pickWatchDoc(w.id));
        papers.addView(linkDoc, matchWrap());
        sectionAnchors.put("Achat / vente", accordion(page, "Achat / vente", w.saleDate.isEmpty() ? "" : "vendue " + w.saleDate, false, papers));

        if (!w.notes.isEmpty()) {
            LinearLayout notes = card(SURFACE, BORDER);
            notes.addView(text("Notes", 16, TEXT, true));
            notes.addView(text(w.notes, 13.5f, TEXT2, false));
            page.addView(notes, matchWrap());
            spacer(page, 10);
        }

        LinearLayout tagsSection = card(SURFACE, BORDER);
        tagsSection.addView(text("Tags", 16, TEXT, true));
        tagsSection.addView(text(w.tags.isEmpty()
                ? "Aucun tag pour cette montre."
                : tagsLabel(w.tags), 14, w.tags.isEmpty() ? TEXT2 : GOLD, !w.tags.isEmpty()));
        tagsSection.addView(text("Boîte : "
                + (w.boxId.isEmpty() ? "Sans boîte" : store.boxName(w.boxId))
                + " · Précision : " + accuracySummary(w), 12.5f, TEXT2, false));
        sectionAnchors.put("Tags et notes", accordion(page, "Tags et notes", w.tags.isEmpty() ? "" : tagsLabel(w.tags), false, tagsSection));

        ScrollView sv = scroll(page);
        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout sticky = ficheActionBar(w);
        sticky.setVisibility(View.GONE);
        FrameLayout.LayoutParams stickyLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP);
        stickyLp.setMargins(dp(16), insetTop + dp(8), dp(16) + dp(52), 0);
        wrap.addView(sticky, stickyLp);
        sv.getViewTreeObserver().addOnScrollChangedListener(() -> {
            int[] loc = new int[2];
            actionBar.getLocationOnScreen(loc);
            int[] rootLoc = new int[2];
            wrap.getLocationOnScreen(rootLoc);
            int dist = loc[1] - rootLoc[1] - (insetTop + dp(8));
            float zone = Math.max(dp(90), wrap.getHeight() * 0.15f);
            float prog = Math.max(0f, Math.min(1f, 1f - dist / zone));
            actionBar.setPivotX(0f);
            float ratio = actionBar.getWidth() > 0 ? (float) (actionBar.getWidth() - dp(52)) / actionBar.getWidth() : 0.86f;
            actionBar.setScaleX(1f - (1f - ratio) * prog);
            sticky.setPivotX(0f);
            sticky.setScaleX(1f);
            sticky.setVisibility(dist < 0 ? View.VISIBLE : View.GONE);
            actionBar.setVisibility(dist < 0 ? View.INVISIBLE : View.VISIBLE);
        });
        return wrap;
    }

    private String mm(String v) { return v == null || v.trim().isEmpty() ? "—" : v.trim() + " mm"; }
    private String orDash(String v) { return v == null || v.trim().isEmpty() ? "—" : v.trim(); }

    /** Parse JJ/MM/AAAA (ou AAAA-MM-JJ). Null si illisible, jamais de guess. */
    private LocalDate parseDateFr(String v) {
        if (v == null || v.trim().isEmpty()) return null;
        String t = v.trim();
        try { return LocalDate.parse(t, DateTimeFormatter.ofPattern("d/M/yyyy")); }
        catch (Exception ignored) { }
        try { return LocalDate.parse(t); }
        catch (Exception ignored) { }
        return null;
    }

    private String relativeDay(LocalDate d) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), d);
        String base = d.format(DateTimeFormatter.ofPattern("d MMMM yyyy", loc()));
        if (days == 0) return base + " · aujourd’hui";
        if (days == 1) return base + " · demain";
        if (days > 1) return base + " · dans " + days + " jours";
        if (days == -1) return base + " · hier";
        return base + " · dépassée de " + (-days) + " jours";
    }

    /** {libellé, détail, soon|later} triées par date croissante. */
    private List<String[]> upcomingDates(Watch w) {
        List<Object[]> raw = new ArrayList<>();
        LocalDate ret = parseDateFr(w.returnDate);
        if (ret != null) raw.add(new Object[]{ret, "Retour de prêt / test"});
        LocalDate war = parseDateFr(w.warrantyEnd);
        if (war != null) raw.add(new Object[]{war, "Fin de garantie"});
        LocalDate serv = parseDateFr(w.serviceDate);
        if (serv != null) raw.add(new Object[]{serv, "Prochaine révision"});
        LocalDate bought = parseDateFr(w.purchaseDate);
        if (bought != null) {
            LocalDate next = bought.withYear(LocalDate.now().getYear());
            if (next.isBefore(LocalDate.now())) next = next.plusYears(1);
            int years = next.getYear() - bought.getYear();
            if (years > 0) raw.add(new Object[]{next,
                    "Anniversaire d’achat (" + years + " an" + (years > 1 ? "s" : "") + ")"});
        }
        raw.sort((a, b) -> ((LocalDate) a[0]).compareTo((LocalDate) b[0]));
        List<String[]> out = new ArrayList<>();
        for (Object[] r : raw) {
            LocalDate d = (LocalDate) r[0];
            long days = ChronoUnit.DAYS.between(LocalDate.now(), d);
            out.add(new String[]{(String) r[1], relativeDay(d),
                    days <= 30 ? "soon" : "later"});
        }
        return out;
    }

    private Watch copyOf(Watch w) {
        try { return Watch.fromJson(w.toJson()); }
        catch (Exception e) { return w; }
    }

    private void openUri(String uriString) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(uriString));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            toast("Document introuvable : il a peut-être été déplacé");
        }
    }

    // ---------- Écran Édition ----------

    private EditText field(LinearLayout page, String key, String label, String value,
                           boolean numeric, boolean multiline) {
        page.addView(text(label, 12, GOLD, true));
        EditText et = new EditText(this);
        et.setText(value);
        et.setTextColor(TEXT);
        et.setTypeface(appTypeface(false));
        et.setHintTextColor(TEXT2);
        et.setTextSize(15 * zoom());
        et.setBackground(rounded(SURFACE2, BORDER, 14));
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (numeric) et.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (multiline) {
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            et.setMinLines(3);
            et.setGravity(Gravity.TOP);
        }
        et.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && currentScroll != null) {
                currentScroll.postDelayed(() -> {
                    int[] loc = new int[2];
                    et.getLocationOnScreen(loc);
                    int[] rootLoc = new int[2];
                    currentScroll.getLocationOnScreen(rootLoc);
                    int target = currentScroll.getScrollY() + loc[1] - rootLoc[1] - dp(90);
                    currentScroll.smoothScrollTo(0, Math.max(0, target));
                }, 280);
            }
        });
        fields.put(key, et);
        page.addView(et, matchWrap());
        spacer(page, 10);
        return et;
    }

    private Spinner spinner(LinearLayout page, String label, String[] options, String current) {
        page.addView(text(label, 12, GOLD, true));
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, options) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setText(tr(getItem(pos)));
                tv.setTextColor(TEXT);
                tv.setTypeface(appTypeface(false));
                return tv;
            }
            @Override public View getDropDownView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(pos, convert, parent);
                tv.setText(tr(getItem(pos)));
                tv.setTextColor(TEXT);
                tv.setTypeface(appTypeface(false));
                tv.setBackgroundColor(SURFACE);
                tv.setPadding(dp(14), dp(12), dp(14), dp(12));
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(adapter);
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(current)) sp.setSelection(i);
        }
        sp.setBackground(rounded(SURFACE2, BORDER, 14));
        sp.setPopupBackgroundDrawable(rounded(SURFACE, BORDER, 16));
        sp.setPadding(dp(8), dp(8), dp(8), dp(8));
        page.addView(sp, matchWrap());
        spacer(page, 10);
        return sp;
    }

    static final String[] COUNTRIES = {
            "Allemagne", "Argentine", "Australie", "Autriche", "Belgique", "Brésil",
            "Canada", "Chine", "Corée du Sud", "Danemark", "Espagne", "États-Unis",
            "Finlande", "France", "Hong Kong", "Inde", "Irlande", "Italie", "Japon",
            "Luxembourg", "Mexique", "Monaco", "Norvège", "Nouvelle-Zélande",
            "Pays-Bas", "Pologne", "Portugal", "Royaume-Uni", "Russie", "Singapour",
            "Suède", "Suisse", "Taïwan", "Thaïlande", "Turquie", "Ukraine",
            "Émirats arabes unis"
    };

    static final String[] COUNTRIES_EN = {
            "Germany", "Argentina", "Australia", "Austria", "Belgium", "Brazil",
            "Canada", "China", "South Korea", "Denmark", "Spain", "United States",
            "Finland", "France", "Hong Kong", "India", "Ireland", "Italy", "Japan",
            "Luxembourg", "Mexico", "Monaco", "Norway", "New Zealand",
            "Netherlands", "Poland", "Portugal", "United Kingdom", "Russia", "Singapore",
            "Sweden", "Switzerland", "Taiwan", "Thailand", "Turkey", "Ukraine",
            "United Arab Emirates"
    };

    /** Nationalité : sélecteur de pays qui réagit à la frappe. */
    private void countryField(LinearLayout page, String value) {
        page.addView(text("Nationalités (séparées par ; ex. Royaume-Uni;Suisse)", 12, GOLD, true));
        android.widget.MultiAutoCompleteTextView ac = new android.widget.MultiAutoCompleteTextView(this);
        ac.setText(value);
        ac.setTextColor(TEXT);
        ac.setTypeface(appTypeface(false));
        ac.setHintTextColor(TEXT2);
        ac.setTextSize(15 * zoom());
        ac.setBackground(rounded(SURFACE2, BORDER, 14));
        ac.setPadding(dp(12), dp(10), dp(12), dp(10));
        ac.setThreshold(1);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_dropdown_item_1line, english() ? COUNTRIES_EN : COUNTRIES) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setTextColor(TEXT);
                tv.setBackgroundColor(SURFACE);
                tv.setPadding(dp(14), dp(12), dp(14), dp(12));
                return tv;
            }
            @Override public View getDropDownView(int pos, View convert, ViewGroup parent) {
                return getView(pos, convert, parent);
            }
        };
        ac.setAdapter(adapter);
        ac.setTokenizer(new android.widget.MultiAutoCompleteTextView.Tokenizer() {
            public int findTokenStart(CharSequence text, int cursor) {
                int i = cursor;
                while (i > 0 && text.charAt(i - 1) != ';' && text.charAt(i - 1) != ',') i--;
                while (i < cursor && text.charAt(i) == ' ') i++;
                return i;
            }
            public int findTokenEnd(CharSequence text, int cursor) {
                int i = cursor;
                while (i < text.length() && text.charAt(i) != ';' && text.charAt(i) != ',') i++;
                return i;
            }
            public CharSequence terminateToken(CharSequence text) { return text + ";"; }
        });
        ac.setDropDownBackgroundDrawable(rounded(SURFACE, BORDER, 14));
        ac.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && currentScroll != null) {
                currentScroll.postDelayed(() -> {
                    int[] loc = new int[2];
                    ac.getLocationOnScreen(loc);
                    int[] rootLoc = new int[2];
                    currentScroll.getLocationOnScreen(rootLoc);
                    int target = currentScroll.getScrollY() + loc[1] - rootLoc[1] - dp(90);
                    currentScroll.smoothScrollTo(0, Math.max(0, target));
                }, 280);
            }
        });
        fields.put("nationality", ac);
        page.addView(ac, matchWrap());
        spacer(page, 10);
    }

    private LinearLayout pairRow(LinearLayout parent) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 2; i++) {
            LinearLayout col = column();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, i == 0 ? dp(4) : 0, 0);
            row.addView(col, lp);
        }
        parent.addView(row, matchWrap());
        return row;
    }

    private View buildEditor() {
        if (editing == null) editing = new Watch();
        fields.clear();
        boolean isNew = store.byId(editing.id) == null;
        LinearLayout page = column();
        TextView back = text("‹  Retour", 14, GOLD, true);
        back.setOnClickListener(v -> show(isNew ? "tiroir" : "fiche"));
        page.addView(back);
        spacer(page, 8);
        page.addView(title(isNew ? "Nouvelle montre" : "Modifier la fiche"));
        page.addView(text("Marque et modèle suffisent. Tout le reste est optionnel et modifiable.",
                13, TEXT2, false));
        spacer(page, 14);

        page.addView(watchVisual(editing, 150));
        spacer(page, 8);
        Button photo = button(editing.photoUri.isEmpty()
                ? "Lier une photo depuis la galerie (sans copie)" : "Remplacer la photo liée", false);
        photo.setOnClickListener(v -> { harvestEditor(); pickWatchPhoto(editing.id); });
        page.addView(photo, matchWrap());
        spacer(page, 14);

        LinearLayout secIdentity = column();
        LinearLayout secMovement = column();
        LinearLayout secDimensions = column();
        LinearLayout secPurchase = column();
        LinearLayout secNotes = column();
        field(secIdentity, "brand", "Marque", editing.brand, false, false);
        field(secIdentity, "model", "Modèle", editing.model, false, false);
        field(secIdentity, "reference", "Référence", editing.reference, false, false);
        field(secIdentity, "yearEdition", "Année/édition", editing.yearEdition, false, false);
        statusSpinner = spinner(secIdentity, "Statut",
                new String[]{"Possédée", "Vendue/perdue", "Au coffre/prêtée", "Prêt/test", "Wishlist"}, editing.status);
        movementSpinner = spinner(secMovement, "Type de mouvement",
                new String[]{"À définir", "Automatique", "Manuelle", "Quartz", "Solaire"},
                editing.movementType);
        field(secMovement, "calibre", "Calibre", editing.calibre, false, false);
        field(secMovement, "powerReserve", "Réserve (h)", editing.powerReserve, true, false);
        String[] typeOptions = {"Diver", "Dress", "Chrono", "GMT",
                "Field", "Pilote", "Racing", "GADA", "Sport chic", "Vintage",
                "Squelette"};
        editingTypes.clear();
        editingTypes.addAll(editing.watchTypes);
        if (editingTypes.isEmpty() && !editing.watchType.isEmpty()) {
            editingTypes.add(editing.watchType);
        }
        secIdentity.addView(text("Types (combinables)", 12, GOLD, true));
        LinearLayout typeGrid = column();
        for (int r = 0; r < typeOptions.length; r += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = r; c < Math.min(r + 3, typeOptions.length); c++) {
                String type = typeOptions[c];
                boolean on = editingTypes.contains(type);
                TextView chip = text(type, 13, on ? GOLD_DARK : TEXT2, on);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(6), dp(9), dp(6), dp(9));
                chip.setBackground(rounded(on ? GOLD : SURFACE, BORDER, 999));
                chip.setOnClickListener(v -> {
                    if (editingTypes.contains(type)) editingTypes.remove(type);
                    else editingTypes.add(type);
                    boolean nowOn = editingTypes.contains(type);
                    chip.setTextColor(nowOn ? GOLD_DARK : TEXT2);
                    chip.setBackground(rounded(nowOn ? GOLD : SURFACE, BORDER, 999));
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(chip, lp);
            }
            typeGrid.addView(row, matchWrap());
        }
        secIdentity.addView(typeGrid, matchWrap());
        spacer(secIdentity, 6);
        List<String> customTypes = new ArrayList<>();
        for (String t : editingTypes) {
            boolean known = false;
            for (String o : typeOptions) if (o.equals(t)) known = true;
            if (!known) customTypes.add(t);
        }
        field(secIdentity, "watchTypeOther", "Autre type",
                String.join("; ", customTypes), false, false);
        countryField(secIdentity, editing.nationalities.isEmpty()
                ? editing.nationality : String.join("; ", editing.nationalities));
        field(secNotes, "tags", "Tags",
                String.join(", ", editing.tags), false, false);
        LinearLayout dimRow0 = pairRow(secDimensions);
        field((LinearLayout) dimRow0.getChildAt(0), "diameter", "Diamètre (mm)", editing.diameter, false, false);
        field((LinearLayout) dimRow0.getChildAt(1), "waterResistance", "Étanchéité", editing.waterResistance, false, false);
        LinearLayout dimRow1 = pairRow(secDimensions);
        field((LinearLayout) dimRow1.getChildAt(0), "lugToLug", "Cornes à cornes (mm)", editing.lugToLug, true, false);
        field((LinearLayout) dimRow1.getChildAt(1), "thickness", "Épaisseur (mm)", editing.thickness, true, false);
        LinearLayout dimRow2 = pairRow(secDimensions);
        field((LinearLayout) dimRow2.getChildAt(0), "lugWidth", "Entrecorne (mm)", editing.lugWidth, true, false);
        LinearLayout purRow1 = pairRow(secPurchase);
        field((LinearLayout) purRow1.getChildAt(0), "purchaseDate", "Date d’achat", editing.purchaseDate, false, false);
        field((LinearLayout) purRow1.getChildAt(1), "purchasePrice", "Prix d’achat (€)", editing.purchasePrice, true, false);
        field(secPurchase, "seller", "Vendeur", editing.seller, false, false);
        LinearLayout purRow2 = pairRow(secPurchase);
        field((LinearLayout) purRow2.getChildAt(0), "saleDate", "Date de vente", editing.saleDate, false, false);
        field((LinearLayout) purRow2.getChildAt(1), "salePrice", "Prix de vente (€)", editing.salePrice, true, false);
        field(secPurchase, "buyer", "Acheteur", editing.buyer, false, false);
        field(secPurchase, "returnDate", "Retour prêt/test", editing.returnDate, false, false);
        field(secPurchase, "warrantyEnd", "Fin de garantie", editing.warrantyEnd, false, false);
        field(secPurchase, "serviceDate", "Prochaine révision", editing.serviceDate, false, false);
        field(secPurchase, "serial", "N° de série", editing.serial, false, false);
        field(secNotes, "notes", "Notes", editing.notes, false, true);

        accordion(page, "Identité", "", true, secIdentity);
        accordion(page, "Dimensions", "", false, secDimensions);
        accordion(page, "Mouvement", "", false, secMovement);
        accordion(page, "Achat / vente", "", false, secPurchase);
        accordion(page, "Tags et notes", "", false, secNotes);
        Runnable saveAction = () -> {
            harvestEditor();
            if (editing.brand.trim().isEmpty() && editing.model.trim().isEmpty()) {
                toast("Donne au moins une marque ou un modèle");
                return;
            }
            Watch existing = store.byId(editing.id);
            if (existing == null) {
                store.watches.add(editing);
            } else {
                int idx = store.watches.indexOf(existing);
                store.watches.set(idx, editing);
            }
            store.save();
            selectedWatchId = editing.id;
            editing = null;
            show("fiche");
        };

        if (!isNew) {
            spacer(page, 10);
            Button delete = button("Supprimer cette montre", false);
            delete.setTextColor(effectiveLight() ? 0xFFB3261E : 0xFFE88A7A);
            delete.setOnClickListener(v -> new Dlg()
                    .setTitle("Supprimer " + editing.title() + " ?")
                    .setMessage("La fiche et son historique de porté seront retirés du tiroir. "
                            + "Tes photos et documents d’origine ne sont pas touchés.")
                    .setNegativeButton("Annuler", null)
                    .setPositiveButton("Supprimer", (d, which) -> {
                        store.removeWatch(editing.id);
                        store.save();
                        editing = null;
                        show("tiroir");
                    })
                    .show());
            page.addView(delete, matchWrap());
        }
        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(scroll(page), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View fab = floatingSave(saveAction);
        FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(dp(58), dp(58));
        fabLp.gravity = Gravity.BOTTOM | Gravity.END;
        fabLp.setMargins(0, 0, dp(18), dp(24));
        wrap.addView(fab, fabLp);
        if (!focusField.isEmpty()) {
            final String key = focusField;
            focusField = "";
            wrap.postDelayed(() -> {
                View target = fields.get(key);
                if (target == null && key.equals("movement")) target = movementSpinner;
                if (target == null && key.equals("type")) target = typeSpinner;
                if (target == null) return;
                final View t = target;
                if (currentScroll != null) {
                    int[] loc = new int[2];
                    t.getLocationOnScreen(loc);
                    int[] rootLoc = new int[2];
                    currentScroll.getLocationOnScreen(rootLoc);
                    int y = currentScroll.getScrollY() + loc[1] - rootLoc[1] - dp(120);
                    currentScroll.smoothScrollTo(0, Math.max(0, y));
                }
                t.requestFocus();
                if (t instanceof EditText) {
                    EditText et = (EditText) t;
                    et.setSelection(et.getText().length());
                    android.view.inputmethod.InputMethodManager imm =
                            (android.view.inputmethod.InputMethodManager)
                                    getSystemService(INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(et,
                            android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                } else {
                    t.postDelayed(() -> t.performClick(), 350);
                }
            }, 320);
        }
        return wrap;
    }

    /** Relit les champs du formulaire dans l'objet en cours d'édition. */
    private void harvestEditor() {
        if (editing == null) return;
        editing.brand = valueOf("brand");
        editing.model = valueOf("model");
        editing.reference = valueOf("reference"); editing.yearEdition = valueOf("yearEdition");
        editing.calibre = valueOf("calibre");
        editing.powerReserve = valueOf("powerReserve");
        editing.watchTypes.clear();
        editing.watchTypes.addAll(editingTypes);
        for (String raw : valueOf("watchTypeOther").split("[;,]")) {
            String t = raw.trim();
            if (!t.isEmpty() && !editing.watchTypes.contains(t)) editing.watchTypes.add(t);
        }
        editing.watchType = editing.watchTypes.isEmpty() ? "" : editing.watchTypes.get(0);
        editing.nationalities.clear();
        for (String raw : valueOf("nationality").split("[;,]")) {
            String t = raw.trim();
            if (!t.isEmpty() && !editing.nationalities.contains(t)) editing.nationalities.add(t);
        }
        editing.nationality = editing.nationalities.isEmpty() ? "" : editing.nationalities.get(0);
        editing.tags.clear();
        for (String raw : valueOf("tags").split("[;,]")) {
            String t = store.ensureTag(raw);
            if (!t.isEmpty() && !editing.tags.contains(t)) editing.tags.add(t);
        }
        editing.diameter = valueOf("diameter");
        editing.lugToLug = valueOf("lugToLug");
        editing.thickness = valueOf("thickness");
        editing.lugWidth = valueOf("lugWidth"); editing.waterResistance = valueOf("waterResistance");
        editing.purchaseDate = valueOf("purchaseDate");
        editing.purchasePrice = valueOf("purchasePrice");
        editing.seller = valueOf("seller"); editing.saleDate=valueOf("saleDate"); editing.salePrice=valueOf("salePrice"); editing.buyer=valueOf("buyer");
        editing.returnDate = valueOf("returnDate");
        editing.warrantyEnd = valueOf("warrantyEnd");
        editing.serviceDate = valueOf("serviceDate");
        editing.serial = valueOf("serial");
        editing.notes = valueOf("notes");
        if (statusSpinner != null && statusSpinner.getSelectedItem() != null) {
            editing.status = statusSpinner.getSelectedItem().toString();
        }
        if (movementSpinner != null && movementSpinner.getSelectedItem() != null) {
            editing.movementType = movementSpinner.getSelectedItem().toString();
        }
    }

    private String valueOf(String key) {
        EditText et = fields.get(key);
        return et == null ? "" : et.getText().toString().trim();
    }

    // ---------- Écran Calendrier ----------

    private void chooseCalendarTagFilter() {
        LinearLayout box = column();
        box.addView(segmented(new String[]{"ET", "OU"}, calendarTagAnd ? 0 : 1, idx -> {
            calendarTagAnd = idx == 0;
        }), matchWrap());
        spacer(box, 6);
        box.addView(text("ET : tous les tags sélectionnés. OU : au moins un.", 12.5f, TEXT2, false));
        spacer(box, 10);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int chars = 0;
        for (TagDef t : store.tagBank) {
            String lab = "#" + t.name;
            if (chars > 0 && chars + lab.length() > 30) {
                box.addView(row, matchWrap()); spacer(box, 6);
                row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); chars = 0;
            }
            boolean on = calendarTagFilters.contains(t.name);
            TextView c = text(lab, 13, on ? GOLD_DARK : TEXT, on);
            c.setPadding(dp(12), dp(8), dp(12), dp(8));
            c.setBackground(rounded(on ? GOLD : SURFACE2, BORDER, 999));
            c.setOnClickListener(v -> {
                if (calendarTagFilters.contains(t.name)) calendarTagFilters.remove(t.name);
                else calendarTagFilters.add(t.name);
                boolean now = calendarTagFilters.contains(t.name);
                c.setTextColor(now ? GOLD_DARK : TEXT);
                c.setBackground(rounded(now ? GOLD : SURFACE2, BORDER, 999));
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(6), 0);
            row.addView(c, lp);
            chars += lab.length() + 2;
        }
        if (chars > 0) box.addView(row, matchWrap());
        new Dlg().setTitle("Filtre par tag").setView(box)
                .setNegativeButton("Effacer", (d, w) -> {
                    calendarTagFilters.clear(); show("calendrier");
                })
                .setPositiveButton("Appliquer", (d, w) -> show("calendrier"))
                .show();
    }

    private boolean entryMatchesTags(WearEntry e) {
        if (calendarTagFilters.isEmpty()) return true;
        if (calendarTagAnd) return e.tags.containsAll(calendarTagFilters);
        for (String t : calendarTagFilters) if (e.tags.contains(t)) return true;
        return false;
    }

    private WearEntry matchingEntry(WearDay wd) {
        if (wd == null) return null;
        WearEntry best = null;
        double bestShare = -1;
        for (WearEntry e : wd.entries) {
            if (!entryMatchesTags(e)) continue;
            double share = wd.shareOf(e);
            if (share > bestShare) { bestShare = share; best = e; }
        }
        return best;
    }

    /** Bandeau navigation calendrier, même taille/design que les périodes
     *  Stats, sans couleur d'accent (le chip Mois/Semaine porte déjà
     *  l'accent) : mois ou semaine en gras normal au centre, pilules
     *  précédent/suivant en teinte tertiaire HERO (celle de l'encadré
     *  montre du jour). En ligne et en copie sticky. */
    private LinearLayout calendarNavBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        String titleText;
        if (calendarWeekMode) {
            titleText = "Semaine du " + calendarWeekStart.format(
                    DateTimeFormatter.ofPattern("d MMMM", loc()));
        } else {
            String monthLabel = calendarMonth.format(
                    DateTimeFormatter.ofPattern("MMMM yyyy", loc()));
            titleText = monthLabel.substring(0, 1).toUpperCase(loc())
                    + monthLabel.substring(1);
        }
        TextView prev = text("‹", 18, TEXT, true);
        prev.setGravity(Gravity.CENTER);
        prev.setPadding(0, dp(6), 0, dp(6));
        prev.setBackground(rounded(HERO, 0, 999));
        prev.setContentDescription(tr(calendarWeekMode
                ? "Semaine précédente" : "Mois précédent"));
        prev.setOnClickListener(v -> shiftCalendar(-1));
        bar.addView(prev, new LinearLayout.LayoutParams(dp(56),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView titleTv = text(titleText, 15, TEXT, true);
        titleTv.setGravity(Gravity.CENTER);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleTv.setAutoSizeTextTypeUniformWithConfiguration(dp(11), dp(16), dp(1),
                android.util.TypedValue.COMPLEX_UNIT_PX);
        bar.addView(titleTv, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView next = text("›", 18, TEXT, true);
        next.setGravity(Gravity.CENTER);
        next.setPadding(0, dp(6), 0, dp(6));
        next.setBackground(rounded(HERO, 0, 999));
        next.setContentDescription(tr(calendarWeekMode
                ? "Semaine suivante" : "Mois suivant"));
        next.setOnClickListener(v -> shiftCalendar(1));
        bar.addView(next, new LinearLayout.LayoutParams(dp(56),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    private View buildCalendar() {
        LinearLayout page = column();
        tabHeader(page, "Calendrier", "Journal de porté");
        LinearLayout calNav = calendarNavBar();
        page.addView(calNav, matchWrap());
        spacer(page, 8);
        page.addView(text("Glisse à gauche ou à droite pour changer de "
                + (calendarWeekMode ? "semaine" : "mois")
                + " · touche un jour pour ouvrir sa fiche", 12.5f, TEXT2, false));
        spacer(page, 10);
        page.addView(segmented(new String[]{"Mois", "Semaine"},
                calendarWeekMode ? 1 : 0, idx -> {
                    calendarWeekMode = idx == 1;
                    if (calendarWeekMode) {
                        LocalDate ref = YearMonth.from(LocalDate.now()).equals(calendarMonth)
                                ? LocalDate.now() : calendarMonth.atDay(1);
                        calendarWeekStart = ref.minusDays(ref.getDayOfWeek().getValue() - 1);
                    } else {
                        calendarMonth = YearMonth.from(calendarWeekStart);
                    }
                    pendingCalAnim = 2;
                    show("calendrier");
                }), matchWrap());
        spacer(page, 10);
        if (!store.tagBank.isEmpty()) {
            String label = calendarTagFilters.isEmpty() ? "Filtre par tag"
                    : "Filtre par tag · " + calendarTagFilters.size() + " ("
                    + (calendarTagAnd ? "ET" : "OU") + ")";
            TextView chip = text(label, 13,
                    calendarTagFilters.isEmpty() ? TEXT2 : GOLD_DARK,
                    !calendarTagFilters.isEmpty());
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), dp(9), dp(16), dp(9));
            chip.setBackground(rounded(calendarTagFilters.isEmpty() ? SURFACE : GOLD, BORDER, 999));
            chip.setOnClickListener(v -> chooseCalendarTagFilter());
            page.addView(chip, matchWrap());
            spacer(page, 12);
        }
        if (calendarWeekMode) {
            String[] dow = english()
                    ? new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"}
                    : new String[]{"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
            for (int i = 0; i < 7; i++) {
                LocalDate date = calendarWeekStart.plusDays(i);
                boolean isToday = date.equals(LocalDate.now());
                WearDay wd = store.day(date);
                LinearLayout rowCard = new LinearLayout(this);
                rowCard.setOrientation(LinearLayout.HORIZONTAL);
                rowCard.setGravity(Gravity.CENTER_VERTICAL);
                rowCard.setBackground(rounded(isToday ? HERO : SURFACE,
                        isToday ? GOLD : BORDER, 18));
                rowCard.setPadding(dp(12), dp(10), dp(12), dp(10));
                LinearLayout infos = column();
                String weekMarks = store.participationMarks(date);
                infos.addView(text(dow[i] + " " + date.getDayOfMonth()
                        + (isToday ? " · aujourd’hui" : "")
                        + (weekMarks.isEmpty() ? "" : "  " + weekMarks), 14, TEXT, true));
                if (wd == null || wd.entries.isEmpty()) {
                    infos.addView(text("Rien de renseigné", 12.5f, TEXT2, false));
                } else {
                    StringBuilder names = new StringBuilder();
                    for (WearEntry e : wd.entries) {
                        if (!entryMatchesTags(e)) continue;
                        Watch w = store.byId(e.watchId);
                        if (w == null) continue;
                        if (names.length() > 0) names.append("  ·  ");
                        names.append(w.title());
                    }
                    infos.addView(text(names.length() > 0 ? names.toString()
                            : "Rien avec ce filtre", 13, GOLD, true));
                }
                rowCard.addView(infos, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (wd != null) {
                    for (WearEntry e : wd.entries) {
                        if (!entryMatchesTags(e)) continue;
                        Watch w = store.byId(e.watchId);
                        if (w == null) continue;
                        String thumbUri = e.photoUri.isEmpty() ? w.photoUri : e.photoUri;
                        if (!thumbUri.isEmpty()) {
                            ImageView iv = new ImageView(this);
                            loadThumbAsync(iv, thumbUri);
                            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            iv.setClipToOutline(true);
                            iv.setBackground(rounded(SURFACE2, 0, 10));
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
                            lp.setMargins(dp(6), 0, 0, 0);
                            rowCard.addView(iv, lp);
                        }
                    }
                }
                rowCard.setOnClickListener(v -> { selectedDay = date; show("jour"); });
                page.addView(rowCard, matchWrap());
                spacer(page, 8);
            }
            return stickyWrap(page, calNav, calendarNavBar());
        }

        int filled = 0;
        for (int d = 1; d <= calendarMonth.lengthOfMonth(); d++) {
            if (store.day(calendarMonth.atDay(d)) != null) filled++;
        }
        page.addView(text(filled + " jours renseignés ce mois-ci", 13, TEXT2, false));
        spacer(page, 10);

        String[] dow = english()
                ? new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}
                : new String[]{"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        LinearLayout dowRow = new LinearLayout(this);
        dowRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String d : dow) {
            TextView tv = text(d, 11, GOLD, true);
            tv.setGravity(Gravity.CENTER);
            dowRow.addView(tv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        page.addView(dowRow, matchWrap());
        spacer(page, 6);

        LocalDate first = calendarMonth.atDay(1);
        int offset = first.getDayOfWeek().getValue() - 1; // lundi = 0
        int days = calendarMonth.lengthOfMonth();
        int cells = offset + days;
        int rows = (cells + 6) / 7;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 7; c++) {
                int dayNum = r * 7 + c - offset + 1;
                LinearLayout cell = column();
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(dp(2), dp(6), dp(2), dp(6));
                if (dayNum >= 1 && dayNum <= days) {
                    LocalDate date = calendarMonth.atDay(dayNum);
                    boolean isToday = date.equals(LocalDate.now());
                    WearDay wd = store.day(date);
                    cell.setBackground(rounded(isToday ? HERO : SURFACE,
                            isToday ? GOLD : BORDER, 12));
                    android.widget.FrameLayout numRow = new android.widget.FrameLayout(this);
                    TextView num = text(String.valueOf(dayNum), 13, TEXT, isToday);
                    num.setGravity(Gravity.CENTER);
                    numRow.addView(num, new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
                    String marks = store.participationMarks(date);
                    if (!marks.isEmpty()) {
                        TextView markTv = text(marks, 9, TEXT, true);
                        markTv.setGravity(Gravity.END);
                        android.widget.FrameLayout.LayoutParams mlp =
                                new android.widget.FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        mlp.gravity = Gravity.END | Gravity.TOP;
                        numRow.addView(markTv, mlp);
                    }
                    cell.addView(numRow, matchWrap());
                    WearEntry match = matchingEntry(wd);
                    Watch w = match != null ? store.byId(match.watchId) : null;
                    if (w != null) {
                        String thumbUri = match.photoUri.isEmpty() ? w.photoUri : match.photoUri;
                        if (!thumbUri.isEmpty()) {
                            ImageView iv = new ImageView(this);
                            loadThumbAsync(iv, thumbUri);
                            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            iv.setClipToOutline(true);
                            iv.setBackground(rounded(SURFACE2, 0, 8));
                            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
                            cell.addView(iv);
                        } else {
                            WatchArtView art = new WatchArtView(this, w.title());
                            art.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
                            cell.addView(art);
                        }
                        if (wd.entries.size() > 1) {
                            TextView more = text("+" + (wd.entries.size() - 1), 10, GOLD, true);
                            more.setGravity(Gravity.CENTER);
                            cell.addView(more);
                        }
                    } else {
                        TextView dot = text("·", 16, TEXT2, false);
                        dot.setGravity(Gravity.CENTER);
                        cell.addView(dot);
                    }
                    cell.setOnClickListener(v -> { selectedDay = date; show("jour"); });
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(66), 1f);
                lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                row.addView(cell, lp);
            }
            page.addView(row, matchWrap());
        }

        spacer(page, 12);
        WearDay todayDay = store.day(LocalDate.now());
        LinearLayout sheet = card(SURFACE, BORDER);
        StringBuilder todayNames = new StringBuilder();
        if (todayDay != null) {
            for (WearEntry e : todayDay.entries) {
                Watch w = store.byId(e.watchId);
                if (w == null) continue;
                if (todayNames.length() > 0) todayNames.append("  ·  ");
                todayNames.append(w.title());
            }
        }
        sheet.addView(text(todayNames.length() > 0
                ? "Aujourd’hui · " + todayNames : "Aujourd’hui · rien de renseigné",
                16, TEXT, true));
        sheet.addView(text("Les photos du jour restent dans ta galerie : l’appli les référence, elle ne les copie pas.",
                13, TEXT2, false));
        spacer(sheet, 10);
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button dayBtn = button("Fiche du jour", true);
        dayBtn.setOnClickListener(v -> { selectedDay = LocalDate.now(); show("jour"); });
        Button changeBtn = button("Montres portées", false);
        changeBtn.setOnClickListener(v -> chooseWatchForDay(LocalDate.now()));
        actions.addView(dayBtn, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        spacerH(actions, 8);
        actions.addView(changeBtn, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(actions, matchWrap());
        page.addView(sheet, matchWrap());

        return stickyWrap(page, calNav, calendarNavBar());
    }

    /** Fiche d’une journée : montres portées, photos en grand, actions. */
    private View buildDaySheet() {
        LocalDate date = selectedDay;
        LinearLayout page = column();
        TextView back = text("‹  Calendrier", 14, GOLD, true);
        back.setOnClickListener(v -> show("calendrier"));
        page.addView(back);
        spacer(page, 10);
        page.addView(kicker(date.equals(LocalDate.now()) ? "Aujourd’hui" : "Journal de porté"));
        String label = date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", loc()));
        page.addView(title(label.substring(0, 1).toUpperCase(loc()) + label.substring(1)));
        spacer(page, 12);

        // Rappels de tag du jour : ✔ participé / ✖ décliné, modifiable après coup.
        {
            List<TagDef> dueTags = new ArrayList<>();
            for (TagDef t : store.tagBank)
                if (t.weekday == date.getDayOfWeek().getValue()) dueTags.add(t);
            if (!dueTags.isEmpty()) {
                LinearLayout partCard = card(SURFACE, BORDER);
                partCard.addView(text("Rappel du jour", 16, TEXT, true));
                partCard.addView(text("✔ si tu participes, ✖ si tu passes. "
                        + "Touche à nouveau pour effacer.", 12.5f, TEXT2, false));
                spacer(partCard, 8);
                for (TagDef t : dueTags) {
                    int state = store.participation(date, t.name);
                    TextView lab = text("#" + t.name
                            + (state > 0 ? "  ✔" : state < 0 ? "  ✖" : ""),
                            15, TEXT, true);
                    lab.setSingleLine(true);
                    partCard.addView(lab, matchWrap());
                    spacer(partCard, 6);
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    Button yes = partChip("✔  Je participe", state > 0, 40);
                    yes.setOnClickListener(v -> {
                        store.setParticipation(date, t.name, state > 0 ? 0 : 1);
                        store.save(); show("jour");
                    });
                    Button no = partChip("✖  Pas cette fois", state < 0, 40);
                    no.setOnClickListener(v -> {
                        store.setParticipation(date, t.name, state < 0 ? 0 : -1);
                        store.save(); show("jour");
                    });
                    row.addView(yes, new LinearLayout.LayoutParams(0, dp(40), 1f));
                    spacerH(row, 8);
                    row.addView(no, new LinearLayout.LayoutParams(0, dp(40), 1f));
                    partCard.addView(row, matchWrap());
                    spacer(partCard, 10);
                }
                page.addView(partCard, matchWrap());
                spacer(page, 12);
            }
        }

        WearDay wd = store.day(date);
        if (wd == null || wd.entries.isEmpty()) {
            LinearLayout empty = card(SURFACE, BORDER);
            empty.addView(text("Rien de renseigné ce jour-là", 16, TEXT, true));
            empty.addView(text("Ajoute la ou les montres portées, plusieurs sont possibles.",
                    13, TEXT2, false));
            spacer(empty, 10);
            Button add = button("Choisir les montres portées", true);
            add.setOnClickListener(v -> chooseWatchForDay(date));
            empty.addView(add, matchWrap());
            page.addView(empty, matchWrap());
            return scroll(page);
        }

        if (wd.entries.size() > 1) {
            LinearLayout prop = card(SURFACE, BORDER);
            prop.addView(text("Proportion de la journée", 16, TEXT, true));
            prop.addView(text("Par pas de 5 %. Les suivantes se rééquilibrent pour rester à 100 %.",
                    12.5f, TEXT2, false));
            spacer(prop, 8);
            int n = wd.entries.size();
            int[] dayShares = new int[n];
            for (int i = 0; i < n; i++) {
                dayShares[i] = Math.max(5, (int) Math.round(
                        wd.shareOf(wd.entries.get(i)) * 100 / 5.0) * 5);
            }
            List<SeekBar> daySliders = new ArrayList<>();
            List<TextView> dayLabels = new ArrayList<>();
            Runnable[] dayRefresh = new Runnable[1];
            dayRefresh[0] = () -> {
                for (int i = 0; i < n; i++) {
                    daySliders.get(i).setProgress(Math.max(1, dayShares[i] / 5));
                    dayLabels.get(i).setText(dayShares[i] + " %");
                }
            };
            for (int i = 0; i < n; i++) {
                Watch pw = store.byId(wd.entries.get(i).watchId);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView nm = text(pw != null ? pw.title() : "Montre", 13, TEXT, true);
                nm.setSingleLine(true);
                nm.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(nm, new LinearLayout.LayoutParams(dp(104),
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                SeekBar slider = new SeekBar(this);
            slider.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
            slider.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));
            slider.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(BORDER));
                slider.setMax(20);
                slider.setProgress(Math.max(1, dayShares[i] / 5));
                row.addView(slider, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView lab = text(dayShares[i] + " %", 14, GOLD, true);
                lab.setGravity(Gravity.END);
                row.addView(lab, new LinearLayout.LayoutParams(dp(52),
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                prop.addView(row, matchWrap());
                daySliders.add(slider);
                dayLabels.add(lab);
                final int idx = i;
                slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override public void onProgressChanged(SeekBar bar, int progress,
                                                            boolean fromUser) {
                        if (!fromUser) return;
                        int value = Math.max(5, Math.min(90, progress * 5));
                        int delta = value - dayShares[idx];
                        if (delta == 0) return;
                        dayShares[idx] = value;
                        List<Integer> others = new ArrayList<>();
                        for (int k = idx + 1; k < n; k++) others.add(k);
                        if (others.isEmpty()) for (int k = 0; k < idx; k++) others.add(k);
                        int guard = 0;
                        while (delta != 0 && guard++ < 60) {
                            boolean moved = false;
                            for (int k : others) {
                                if (delta == 0) break;
                                if (delta > 0 && dayShares[k] > 5) {
                                    dayShares[k] -= 5; delta -= 5; moved = true;
                                } else if (delta < 0 && dayShares[k] < 90) {
                                    dayShares[k] += 5; delta += 5; moved = true;
                                }
                            }
                            if (!moved) { dayShares[idx] -= delta; break; }
                        }
                        for (int k = 0; k < n; k++) wd.entries.get(k).share = dayShares[k];
                        store.save();
                        dayRefresh[0].run();
                    }
                    @Override public void onStartTrackingTouch(SeekBar bar) { }
                    @Override public void onStopTrackingTouch(SeekBar bar) { show("jour"); }
                });
            }
            page.addView(prop, matchWrap());
            spacer(page, 12);
        }

        for (WearEntry e : new ArrayList<>(wd.entries)) {
            Watch w = store.byId(e.watchId);
            if (w == null) continue;
            LinearLayout card = card(SURFACE, BORDER);
            String thumbUri = e.photoUri;
            if (!thumbUri.isEmpty()) {
                ImageView iv = new ImageView(this);
                loadThumbAsync(iv, thumbUri);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setClipToOutline(true);
                iv.setBackground(rounded(SURFACE2, 0, 16));
                card.addView(iv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(230)));
                spacer(card, 10);
            } else {
                card.addView(watchVisual(w, 170));
                spacer(card, 10);
            }
            TextView name = text(w.title(), 20, TEXT, false);
            name.setTypeface(displayTypeface(false));
            card.addView(name);
            if (wd.entries.size() > 1) {
                card.addView(text(Math.round(wd.shareOf(e) * 100) + " % de la journée",
                        13, GOLD, true));
            }
            card.addView(text(e.photoUri.isEmpty()
                    ? "Pas encore de photo du jour pour cette montre"
                    : "Photo du jour · référencée depuis ta galerie", 12.5f, TEXT2, false));
            spacer(card, 8);
            Button tagsBtn = button(e.tags.isEmpty() ? "＋ Tags du jour"
                    : "Tags du jour : " + tagsLabel(e.tags), false);
            tagsBtn.setOnClickListener(v -> editDayTags(date, e));
            card.addView(tagsBtn, matchWrap());
            spacer(card, 10);
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button photoBtn = button(e.photoUri.isEmpty() ? "Photo du jour" : "Changer la photo", true);
            photoBtn.setOnClickListener(v -> pickDayPhoto(date, w.id));
            Button ficheBtn = button("Fiche", false);
            ficheBtn.setOnClickListener(v -> { selectedWatchId = w.id; show("fiche"); });
            actions.addView(photoBtn, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            spacerH(actions, 8);
            actions.addView(ficheBtn, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(actions, matchWrap());
            spacer(card, 8);
            Button remove = button("Retirer de cette journée", false);
            remove.setTextColor(effectiveLight() ? 0xFFB3261E : 0xFFE88A7A);
            remove.setOnClickListener(v -> {
                store.removeFromDay(date, w.id);
                store.save();
                show("jour");
            });
            card.addView(remove, matchWrap());
            page.addView(card, matchWrap());
            spacer(page, 12);
        }

        Button add = button("＋  Ajouter / changer les montres", true);
        add.setOnClickListener(v -> chooseWatchForDay(date));
        page.addView(add, matchWrap());
        return scroll(page);
    }

    /** Tags d'une entrée du jour : banque à cocher + nouveau tag à la main. */
    private void editDayTags(LocalDate date, WearEntry entry) {
        LinearLayout box = column();
        box.setPadding(dp(14), dp(8), dp(14), dp(8));
        box.setBackgroundColor(BG);
        box.addView(text("Repris des tags de la montre, ajustables pour ce jour seulement.",
                12.5f, TEXT2, false));
        spacer(box, 8);
        EditText newTag = new EditText(this);
        newTag.setHint(tr("Nouveaux tags, ex. lume;pluie;bureau"));
        newTag.setTextColor(TEXT);
        newTag.setHintTextColor(TEXT2);
        newTag.setTypeface(appTypeface(false));
        newTag.setBackground(rounded(SURFACE2, BORDER, 12));
        newTag.setPadding(dp(12), dp(10), dp(12), dp(10));
        newTag.setSingleLine(true);
        box.addView(newTag, matchWrap());
        spacer(box, 8);
        List<String> names = new ArrayList<>();
        for (TagDef t : store.tagBank) names.add(t.name);
        boolean[] checked = new boolean[names.size()];
        List<TextView> checks = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            checked[i] = entry.tags.contains(names.get(i));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(8), dp(10), dp(8));
            TextView lab = text("#" + names.get(i), 15, TEXT, checked[i]);
            row.addView(lab, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView check = text(checked[i] ? "✓" : "", 16, GOLD_DARK, true);
            check.setGravity(Gravity.CENTER);
            check.setBackground(rounded(checked[i] ? GOLD : SURFACE, BORDER, 999));
            row.addView(check, new LinearLayout.LayoutParams(dp(32), dp(32)));
            row.setBackground(rounded(checked[i] ? HERO : SURFACE,
                    checked[i] ? GOLD : BORDER, 14));
            checks.add(check);
            final int idx = i;
            row.setOnClickListener(v -> {
                checked[idx] = !checked[idx];
                check.setText(checked[idx] ? "✓" : "");
                check.setBackground(rounded(checked[idx] ? GOLD : SURFACE, BORDER, 999));
                row.setBackground(rounded(checked[idx] ? HERO : SURFACE,
                        checked[idx] ? GOLD : BORDER, 14));
            });
            box.addView(row, matchWrap());
            spacer(box, 6);
        }
        ScrollView scrollBox = new ScrollView(this);
        scrollBox.addView(box);
        new Dlg().setTitle("Tags du jour")
                .setView(scrollBox)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", (d, which) -> {
                    entry.tags.clear();
                    for (int i = 0; i < names.size(); i++) {
                        if (checked[i]) entry.tags.add(names.get(i));
                    }
                    for (String raw : newTag.getText().toString().split("[;,]")) {
                        String added = store.ensureTag(raw);
                        if (!added.isEmpty() && !entry.tags.contains(added)) entry.tags.add(added);
                    }
                    store.save();
                    show("jour");
                }).show();
    }

    private void spacerH(LinearLayout parent, int wDp) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(dp(wDp), 1));
    }

    // ---------- Écran Stats ----------

    private LocalDate parseFr(String s) {
        try { return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        catch (Exception e) { return null; }
    }

    private void chooseStatsPeriod() {
        LinearLayout box = column();
        box.addView(text("Du (JJ/MM/AAAA)", 12, GOLD, true));
        EditText fromIn = new EditText(this);
        fromIn.setText(uiPrefs.getString("statsFrom",
                LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        fromIn.setTextColor(TEXT); fromIn.setTypeface(appTypeface(false));
        fromIn.setBackground(rounded(SURFACE2, BORDER, 14));
        fromIn.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.addView(fromIn, matchWrap());
        spacer(box, 10);
        box.addView(text("Au (JJ/MM/AAAA)", 12, GOLD, true));
        EditText toIn = new EditText(this);
        toIn.setText(uiPrefs.getString("statsTo",
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        toIn.setTextColor(TEXT); toIn.setTypeface(appTypeface(false));
        toIn.setBackground(rounded(SURFACE2, BORDER, 14));
        toIn.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.addView(toIn, matchWrap());
        spacer(box, 10);
        android.widget.Switch sw = new android.widget.Switch(this);
        sw.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));
        sw.setTrackTintList(android.content.res.ColorStateList.valueOf(BORDER));
        sw.setText(tr("Jusqu’à aujourd’hui"));
        sw.setTextColor(TEXT); sw.setTypeface(appTypeface(false));
        sw.setChecked(uiPrefs.getBoolean("statsToToday", true));
        toIn.setEnabled(!sw.isChecked());
        toIn.setAlpha(sw.isChecked() ? 0.45f : 1f);
        sw.setOnCheckedChangeListener((b, on) -> {
            toIn.setEnabled(!on); toIn.setAlpha(on ? 0.45f : 1f);
        });
        box.addView(sw, matchWrap());
        spacer(box, 6);
        box.addView(text("Activé, la fin avance d’un jour chaque jour, sans action. "
                + "La période est sauvegardée jusqu’à nouvelle saisie.", 12.5f, TEXT2, false));
        new Dlg().setTitle("Période perso").setView(box)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Enregistrer", (d, w) -> {
                    if (parseFr(fromIn.getText().toString().trim()) == null
                            || (!sw.isChecked() && parseFr(toIn.getText().toString().trim()) == null)) {
                        toast("Date invalide"); return;
                    }
                    uiPrefs.edit()
                            .putString("statsFrom", fromIn.getText().toString().trim())
                            .putString("statsTo", toIn.getText().toString().trim())
                            .putBoolean("statsToToday", sw.isChecked()).apply();
                    statsPeriod = 4;
                    show("stats");
                }).show();
    }

    private boolean inStatsPeriod(LocalDate d, LocalDate now) {
        if (statsPeriod == 3) return true;
        if (statsPeriod == 2) return d.getYear() == now.getYear();
        if (statsPeriod == 1) return YearMonth.from(d).equals(YearMonth.from(now));
        if (statsPeriod == 0) return !d.isBefore(now.minusDays(6)) && !d.isAfter(now);
        LocalDate from = parseFr(uiPrefs.getString("statsFrom", ""));
        LocalDate to = uiPrefs.getBoolean("statsToToday", true) ? now
                : parseFr(uiPrefs.getString("statsTo", ""));
        return from != null && to != null && !d.isBefore(from) && !d.isAfter(to);
    }

    private boolean statShown(String key) {
        return uiPrefs.getBoolean("stat_" + key, true);
    }

    private void chooseStatsShown() {
        Map<String, String> labels = new java.util.LinkedHashMap<>();
        labels.put("movement", "Par mouvement");
        labels.put("size", "Par taille de boitier");
        labels.put("rotation", "Rotation");
        labels.put("cost", "Coût par porté");
        labels.put("box", "Par boîte");
        labels.put("tag", "Par tag");
        labels.put("dust", "Elles prennent la poussière");
        labels.put("streak", "Plus longue série");
        labels.put("duo", "Duo favori");
        org.json.JSONArray customs = customStats();
        for (int i = 0; i < customs.length(); i++) {
            org.json.JSONObject o = customs.optJSONObject(i);
            if (o != null) labels.put(o.optString("id"), o.optString("name", "Ma stat"));
        }
        List<String> order = new ArrayList<>();
        for (String part : uiPrefs.getString("statOrder",
                "movement,size,rotation,cost,box,tag,dust,streak,duo").split(",")) {
            if (labels.containsKey(part.trim()) && !order.contains(part.trim())) order.add(part.trim());
        }
        for (String k : labels.keySet()) if (!order.contains(k)) order.add(k);
        LinearLayout box = column();
        // Liste défilante plafonnée par Dlg : toutes les stats restent
        // accessibles au doigt, boutons de la fenêtre toujours visibles.
        ScrollView scrollBox = new ScrollView(this);
        scrollBox.setFillViewport(false);
        scrollBox.addView(box);
        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            // Petit rechargement propre après le geste : jamais de reconstruction
            // pendant le glisser, jamais de plantage. Position de défilement gardée.
            int keepScrollY = scrollBox.getScrollY();
            box.removeAllViews();
            box.addView(text("Glisse la poignée à gauche pour organiser l’ordre d’affichage.",
                    12.5f, TEXT2, false));
            spacer(box, 8);
            List<LinearLayout> rows = new ArrayList<>();
            for (int i = 0; i < order.size(); i++) {
                String key = order.get(i);
                final int index = i;
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(rounded(SURFACE2, BORDER, 14));
                row.setPadding(dp(4), dp(2), dp(8), dp(2));
                TextView handle = text("≡", 22, GOLD, true);
                handle.setGravity(Gravity.CENTER);
                handle.setPadding(dp(12), dp(8), dp(12), dp(8));
                row.addView(handle);
                android.widget.CheckBox cb = new android.widget.CheckBox(this);
                cb.setButtonTintList(android.content.res.ColorStateList.valueOf(GOLD));
                cb.setText(tr(labels.get(key)));
                cb.setTextColor(TEXT); cb.setTypeface(appTypeface(false)); cb.setTextSize(15);
                cb.setChecked(statShown(key));
                cb.setOnCheckedChangeListener((b, on) ->
                        uiPrefs.edit().putBoolean("stat_" + key, on).apply());
                row.addView(cb, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                rows.add(row);
                handle.setOnTouchListener(new View.OnTouchListener() {
                    float downRawY; boolean dragging;
                    @Override public boolean onTouch(View v, MotionEvent ev) {
                        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                            downRawY = ev.getRawY(); dragging = false;
                            ViewParent par = v.getParent();
                            while (par != null) {
                                par.requestDisallowInterceptTouchEvent(true);
                                par = par.getParent();
                            }
                            return true;
                        }
                        int slot = Math.max(dp(44), row.getHeight());
                        float dy = ev.getRawY() - downRawY;
                        int target = Math.max(0, Math.min(order.size() - 1,
                                index + Math.round(dy / slot)));
                        if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                            if (Math.abs(dy) > dp(8)) {
                                dragging = true;
                                row.setTranslationY(dy); row.setElevation(dp(6));
                                row.setBackground(roundedStroke(HERO, GOLD, 14, 2));
                                for (int k = 0; k < rows.size(); k++) {
                                    if (k == index) continue;
                                    rows.get(k).setBackground(k == target && target != index
                                            ? roundedStroke(SURFACE, GOLD, 14, 2)
                                            : rounded(SURFACE2, BORDER, 14));
                                }
                            }
                            return true;
                        }
                        if (ev.getAction() == MotionEvent.ACTION_UP
                                || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                            row.setTranslationY(0); row.setElevation(0);
                            if (dragging && target != index
                                    && ev.getAction() == MotionEvent.ACTION_UP) {
                                String moved = order.remove(index);
                                order.add(target, moved);
                                uiPrefs.edit().putString("statOrder",
                                        String.join(",", order)).apply();
                                box.post(rebuild[0]);
                                return true;
                            }
                            box.post(rebuild[0]);
                            return true;
                        }
                        return true;
                    }
                });
                box.addView(row, matchWrap());
                spacer(box, 6);
            }
            scrollBox.post(() -> scrollBox.scrollTo(0, keepScrollY));
        };
        rebuild[0].run();
        new Dlg().setTitle("Stats affichées").setView(scrollBox)
                .setPositiveButton("Appliquer", (d, w) -> show("stats")).show();
    }

    /** Ligne de stat : seul le nom de la montre est graissé, pour contraster. */
    private TextView statLine(String prefix, String name, String suffix, float size, int color) {
        TextView tv = text("", size, color, false);
        android.text.SpannableString span =
                new android.text.SpannableString(tr(prefix + name + suffix));
        String full = span.toString();
        int start = full.indexOf(name);
        if (start >= 0) {
            span.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    start, start + name.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tv.setText(span);
        return tv;
    }

    /** Ligne duo : les deux noms graissés et cliquables, texte replié dans la carte. */
    private TextView duoLine(Watch a, Watch b, String suffix, int color) {
        TextView tv = text("", 13.5f, color, false);
        String full = a.title() + " + " + b.title() + tr(suffix);
        android.text.SpannableString span = new android.text.SpannableString(full);
        int[][] ranges = {{full.indexOf(a.title()), a.title().length()},
                {full.indexOf(b.title(), Math.max(0, full.indexOf(a.title())
                        + a.title().length())), b.title().length()}};
        Watch[] watches = {a, b};
        for (int i = 0; i < 2; i++) {
            int start = ranges[i][0];
            if (start < 0) continue;
            span.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    start, start + ranges[i][1],
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            final Watch w = watches[i];
            span.setSpan(new android.text.style.ClickableSpan() {
                @Override public void onClick(View v) { showWatchMini(w); }
                @Override public void updateDrawState(android.text.TextPaint ds) {
                    ds.setUnderlineText(false);
                }
            }, start, start + ranges[i][1],
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tv.setText(span);
        tv.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        tv.setHighlightColor(0x00000000);
        return tv;
    }

    private void showWatchMini(Watch w) {
        LinearLayout box = column();
        View miniPhoto = watchVisual(w, 170); box.addView(miniPhoto, matchWrap());
        spacer(box, 10);
        box.addView(text(w.title(), 20, TEXT, true));
        StringBuilder sb = new StringBuilder();
        if (!w.reference.isEmpty()) sb.append("Réf. ").append(w.reference);
        if (!w.yearEdition.isEmpty()) sb.append(sb.length() > 0 ? " · " : "").append(w.yearEdition);
        sb.append(sb.length() > 0 ? " · " : "").append(w.status);
        box.addView(text(sb.toString(), 13, TEXT2, false));
        spacer(box, 6);
        box.addView(text(w.movementType
                + (w.calibre.isEmpty() ? "" : " · " + w.calibre)
                + (w.diameter.isEmpty() ? "" : " · " + mm(w.diameter))
                + (w.waterResistance.isEmpty() ? "" : " · " + w.waterResistance), 13.5f, TEXT, false));
        box.addView(text("Portés : " + fmtDays(store.wearDays(w.id)) + " jours", 13.5f, GOLD, true));
        Dlg miniDlg = new Dlg().setTitle("Mini fiche").setView(box)
                .setNegativeButton("Fermer", null)
                .setPositiveButton("Ouvrir la fiche", (d, x) -> {
                    selectedWatchId = w.id; show("fiche");
                });
        miniPhoto.setOnClickListener(v -> { miniDlg.dismiss(); selectedWatchId = w.id; show("fiche"); });
        miniDlg.show();
    }

    private org.json.JSONArray customStats() {
        try {
            org.json.JSONArray arr = new org.json.JSONArray(uiPrefs.getString("customStats", "[]"));
            boolean changed = false;
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject o = arr.optJSONObject(i);
                if (o != null && o.optString("id").isEmpty()) {
                    o.put("id", "c" + System.currentTimeMillis() + i); changed = true;
                }
            }
            if (changed) uiPrefs.edit().putString("customStats", arr.toString()).apply();
            return arr;
        } catch (Exception e) { return new org.json.JSONArray(); }
    }

    private double parseNum(String v) {
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("[0-9]+(?:[.,][0-9]+)?").matcher(v == null ? "" : v);
            return m.find() ? Double.parseDouble(m.group().replace(',', '.')) : -1;
        } catch (Exception e) { return -1; }
    }

    private void createCustomStat() {
        LinearLayout box = column();
        EditText name = field(box, "csName", "Nom de ma stat", "", false, false);
        Spinner measure = spinner(box, "Mesure",
                new String[]{"Jours portés", "Prix d’achat", "Coût par porté",
                        "Jours depuis dernier porté", "Diamètre", "Cornes à cornes",
                        "Épaisseur", "Entrecorne", "Réserve de marche", "Étanchéité",
                        "Année/édition"}, "Jours portés");
        List<String> boxOpts = new ArrayList<>(); boxOpts.add("Toutes les boîtes");
        for (WatchBox b : store.boxes) boxOpts.add(b.name);
        Spinner boxSp = spinner(box, "Boîte", boxOpts.toArray(new String[0]), boxOpts.get(0));
        List<String> tagOpts = new ArrayList<>(); tagOpts.add("Tous les tags");
        for (TagDef t : store.tagBank) tagOpts.add("#" + t.name);
        Spinner tagSp = spinner(box, "Tag", tagOpts.toArray(new String[0]), tagOpts.get(0));
        Spinner moveSp = spinner(box, "Mouvement",
                new String[]{"Tous", "Automatique", "Manuelle", "Quartz", "Solaire", "Mécanique"},
                "Tous");
        EditText type = field(box, "csType", "Type (optionnel, ex. Dress)", "", false, false);
        List<String> brandOpts = new ArrayList<>(); brandOpts.add("Toutes les marques");
        for (Watch w : store.watches) if (!w.brand.isEmpty() && !brandOpts.contains(w.brand)) brandOpts.add(w.brand);
        Spinner brandSp = spinner(box, "Marque", brandOpts.toArray(new String[0]), brandOpts.get(0));
        List<String> natOpts = new ArrayList<>(); natOpts.add("Toutes les nationalités");
        for (Watch w : store.watches) for (String n : w.nationalities)
            if (!natOpts.contains(n)) natOpts.add(n);
        Spinner natSp = spinner(box, "Nationalité", natOpts.toArray(new String[0]), natOpts.get(0));
        Spinner calc = spinner(box, "Calcul",
                new String[]{"Total", "Moyenne", "Médiane", "Minimum", "Maximum",
                        "Variance", "Écart type", "Part du total"}, "Total");
        ScrollView scroll = new ScrollView(this); scroll.addView(box);
        new Dlg().setTitle("Créer une stat").setView(scroll)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Créer", (d, x) -> {
                    try {
                        org.json.JSONArray arr = customStats();
                        org.json.JSONObject o = new org.json.JSONObject();
                        o.put("name", name.getText().toString().trim().isEmpty()
                                ? "Ma stat" : name.getText().toString().trim());
                        o.put("measure", measure.getSelectedItemPosition());
                        o.put("box", boxSp.getSelectedItemPosition() == 0 ? ""
                                : store.boxes.get(boxSp.getSelectedItemPosition() - 1).id);
                        o.put("tag", tagSp.getSelectedItemPosition() == 0 ? ""
                                : store.tagBank.get(tagSp.getSelectedItemPosition() - 1).name);
                        o.put("movement", moveSp.getSelectedItem().toString());
                        o.put("type", type.getText().toString().trim());
                        o.put("calc", calc.getSelectedItemPosition());
                        o.put("brand", brandSp.getSelectedItemPosition() == 0 ? ""
                                : brandSp.getSelectedItem().toString());
                        o.put("nationality", natSp.getSelectedItemPosition() == 0 ? ""
                                : natSp.getSelectedItem().toString());
                        o.put("id", "c" + System.currentTimeMillis());
                        arr.put(o);
                        String ord = uiPrefs.getString("statOrder",
                                "movement,size,rotation,cost,box,tag,dust,streak,duo");
                        uiPrefs.edit().putString("statOrder",
                                o.optString("id") + "," + ord).apply();
                        uiPrefs.edit().putString("customStats", arr.toString()).apply();
                    } catch (Exception ignored) { }
                    show("stats");
                }).show();
    }

    private double calcValues(List<Double> vals, int calc, double totalAll) {
        if (vals.isEmpty()) return 0;
        List<Double> sorted = new ArrayList<>(vals);
        java.util.Collections.sort(sorted);
        double sum = 0; for (double v : vals) sum += v;
        double mean = sum / vals.size();
        switch (calc) {
            case 1: return mean;
            case 2: return vals.size() % 2 == 1 ? sorted.get(vals.size() / 2)
                    : (sorted.get(vals.size() / 2 - 1) + sorted.get(vals.size() / 2)) / 2;
            case 3: return sorted.get(0);
            case 4: return sorted.get(sorted.size() - 1);
            case 5: case 6: {
                double var = 0; for (double v : vals) var += (v - mean) * (v - mean);
                var /= vals.size();
                return calc == 5 ? var : Math.sqrt(var);
            }
            case 7: return totalAll == 0 ? 0 : sum * 100.0 / totalAll;
            default: return sum;
        }
    }

    private void createDuel() {
        LinearLayout box = column();
        List<String> watchOpts = new ArrayList<>();
        for (Watch w : store.watches) watchOpts.add(w.title());
        Spinner duel1 = spinner(box, "Montre 1", watchOpts.toArray(new String[0]),
                watchOpts.isEmpty() ? "" : watchOpts.get(0));
        Spinner duel2 = spinner(box, "Montre 2", watchOpts.toArray(new String[0]),
                watchOpts.size() > 1 ? watchOpts.get(1) : "");
        new Dlg().setTitle("Duel de montres").setView(box)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Créer le duel", (d, x) -> {
                    if (store.watches.size() < 2) return;
                    try {
                        org.json.JSONArray arr = customStats();
                        org.json.JSONObject o = new org.json.JSONObject();
                        o.put("duel", true);
                        o.put("watch1", store.watches.get(duel1.getSelectedItemPosition()).id);
                        o.put("watch2", store.watches.get(duel2.getSelectedItemPosition()).id);
                        o.put("name", "Duel : " + duel1.getSelectedItem()
                                + " vs " + duel2.getSelectedItem());
                        o.put("id", "c" + System.currentTimeMillis());
                        arr.put(o);
                        uiPrefs.edit().putString("customStats", arr.toString()).apply();
                        String ord = uiPrefs.getString("statOrder",
                                "movement,size,rotation,cost,box,tag,dust,streak,duo");
                        uiPrefs.edit().putString("statOrder",
                                o.optString("id") + "," + ord).apply();
                    } catch (Exception ignored) { }
                    show("stats");
                }).show();
    }

    /** Barre des périodes Stats : pastilles glissables, ordre sauvegardé.
     *  Utilisée en ligne dans la page et en copie sticky en haut pendant
     *  le défilement (seules les périodes restent fixes, pas les autres chips). */
    private LinearLayout buildStatsPeriodBar() {
        // Sélecteur de période, pastilles glissables, ordre sauvegardé
        LinearLayout period = new LinearLayout(this);
        period.setOrientation(LinearLayout.HORIZONTAL);
        period.setBackground(rounded(SURFACE, BORDER, 999));
        period.setPadding(dp(4), dp(4), dp(4), dp(4));
        String[] labels = {"Semaine", "Mois", "Année", "Tout", "Perso"};
        List<Integer> order = new ArrayList<>();
        for (String part : uiPrefs.getString("statsOrder", "0,1,2,3,4").split(",")) {
            try { int v = Integer.parseInt(part.trim());
                if (v >= 0 && v < 5 && !order.contains(v)) order.add(v); } catch (Exception ignored) {}
        }
        for (int v = 0; v < 5; v++) if (!order.contains(v)) order.add(v);
        List<TextView> pchips = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            final int value = order.get(i);
            final int index = i;
            boolean on = statsPeriod == value;
            TextView tv = text(labels[value], 12f, on ? GOLD_DARK : TEXT2, on);
            tv.setGravity(Gravity.CENTER);
            tv.setSingleLine(true);
            tv.setPadding(0, dp(8), 0, dp(8));
            if (on) tv.setBackground(rounded(GOLD, 0, 999));
            pchips.add(tv);
            tv.setOnTouchListener(new View.OnTouchListener() {
                float downRawX, downRawY; boolean dragging, vertical;
                @Override public boolean onTouch(View v, MotionEvent ev) {
                    if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                        downRawX = ev.getRawX(); downRawY = ev.getRawY();
                        dragging = false; vertical = false;
                        return true;
                    }
                    int slot = Math.max(dp(40), v.getWidth());
                    float dx = ev.getRawX() - downRawX;
                    int target = Math.max(0, Math.min(order.size() - 1, index + Math.round(dx / slot)));
                    if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                        float dy = ev.getRawY() - downRawY;
                        if (!dragging && Math.abs(dy) > dp(12)
                                && Math.abs(dy) > Math.abs(dx)) vertical = true;
                        if (vertical) return false; // laisser la page défiler
                        if (Math.abs(dx) > dp(8) && Math.abs(dx) > Math.abs(dy)) {
                            dragging = true;
                            if (v.getParent() != null)
                                v.getParent().requestDisallowInterceptTouchEvent(true);
                            v.setTranslationX(dx); v.setElevation(dp(6));
                            tv.setBackground(roundedStroke(GOLD, GOLD, 999, 2));
                            tv.setTextColor(GOLD_DARK);
                            for (int k = 0; k < pchips.size(); k++) {
                                if (k == index) continue;
                                TextView chip = pchips.get(k);
                                boolean chipOn = statsPeriod == order.get(k);
                                if (k == target && target != index) {
                                    chip.setBackground(roundedStroke(HERO, GOLD, 999, 2));
                                    chip.setTextColor(TEXT);
                                } else {
                                    chip.setBackground(chipOn ? rounded(GOLD, 0, 999) : null);
                                    chip.setTextColor(chipOn ? GOLD_DARK : TEXT2);
                                }
                            }
                        }
                        return true;
                    }
                    if (ev.getAction() == MotionEvent.ACTION_CANCEL) {
                        v.setTranslationX(0); v.setElevation(0);
                        return true; // annulation (scroll) : aucune sélection
                    }
                    if (ev.getAction() == MotionEvent.ACTION_UP) {
                        v.setTranslationX(0); v.setElevation(0);
                        if (vertical) return true;
                        if (dragging && target != index) {
                            order.remove(index); order.add(target, value);
                            StringBuilder sb = new StringBuilder();
                            for (int o : order) { if (sb.length() > 0) sb.append(","); sb.append(o); }
                            uiPrefs.edit().putString("statsOrder", sb.toString()).apply();
                            v.post(() -> show("stats"));
                            return true;
                        }
                        if (!dragging) {
                            if (value == 4 && statsPeriod == 4) { chooseStatsPeriod(); return true; }
                            statsPeriod = value;
                        }
                        v.post(() -> show("stats"));
                        return true;
                    }
                    return true;
                }
            });
            period.addView(tv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return period;
    }

    void exportStatMenu() {
        String[] labels = {"Rotation", "Coût par porté", "Par mouvement",
                "Par boîte", "Par tag", "Elles prennent la poussière"};
        boolean[] checked = new boolean[labels.length];
        LinearLayout box = column();
        java.util.List<TextView> rows = new ArrayList<>();
        Runnable refresh = () -> {
            int count = 0; for (boolean c : checked) if (c) count++;
            for (int i = 0; i < rows.size(); i++) {
                boolean blocked = !checked[i] && count >= 2;
                rows.get(i).setAlpha(blocked ? 0.35f : 1f);
                rows.get(i).setEnabled(!blocked);
            }
        };
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView row = text("☐  " + labels[i], 16, TEXT, false);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setBackground(rounded(SURFACE2, BORDER, 16));
            row.setOnClickListener(v -> {
                int count = 0; for (boolean c : checked) if (c) count++;
                if (!checked[idx] && count >= 2) return;
                checked[idx] = !checked[idx];
                row.setText((checked[idx] ? "☑  " : "☐  ") + labels[idx]);
                refresh.run();
            });
            rows.add(row); box.addView(row, matchWrap()); spacer(box, 8);
        }
        new Dlg().setTitle("Export stat").setView(box)
                .setPositiveButton("Prévisualiser", (d, which) -> {
                    java.util.List<String> sel = new ArrayList<>();
                    for (int i = 0; i < labels.length; i++) if (checked[i]) sel.add(labels[i]);
                    if (sel.isEmpty()) sel.add(labels[0]);
                    previewExport(sel);
                }).show();
    }

    void previewExport(java.util.List<String> titles) {
        LinearLayout box = column();
        box.addView(text(String.join(" · ", titles), 15, TEXT, true));
        box.addView(text("Aperçu : encadré(s) stat, logo Watch Drawer en haut, "
                + "date et tagline en bas. Enregistrement dans Pictures/WatchDrawer.", 13, TEXT2, false));
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        View saveChip = new View(this) {
            @Override protected void onDraw(Canvas canvas) {
                Paint pp = new Paint(Paint.ANTI_ALIAS_FLAG);
                pp.setStyle(Paint.Style.STROKE); pp.setStrokeWidth(dp(2));
                pp.setStrokeCap(Paint.Cap.ROUND); pp.setColor(TEXT);
                float w = getWidth(), h = getHeight();
                float x = w * 0.22f, y = h * 0.18f, sz = w * 0.56f;
                android.graphics.Path body = new android.graphics.Path();
                body.moveTo(x, y); body.lineTo(x + sz * 0.78f, y);
                body.lineTo(x + sz, y + sz * 0.22f); body.lineTo(x + sz, y + sz);
                body.lineTo(x, y + sz); body.close();
                canvas.drawPath(body, pp);
                canvas.drawRect(x + sz * 0.22f, y, x + sz * 0.68f, y + sz * 0.34f, pp);
                canvas.drawRect(x + sz * 0.18f, y + sz * 0.58f, x + sz * 0.82f, y + sz, pp);
            }
        };
        
        
        
        NavIconView trashChip = new NavIconView(this, NavIconView.TRASH, 0xFFD92D20, Math.max(2f, dp(2)));
        
        
        
        FrameLayout saveWrap = new FrameLayout(this);
        saveWrap.setBackground(roundedStroke(SURFACE, BORDER, 999, 1));
        saveWrap.addView(saveChip, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
        chips.addView(saveWrap, new LinearLayout.LayoutParams(0, dp(52), 1f));
        spacerH(chips, 12);
        FrameLayout trashWrap = new FrameLayout(this);
        trashWrap.setBackground(roundedStroke(SURFACE, BORDER, 999, 1));
        trashWrap.addView(trashChip, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
        chips.addView(trashWrap, new LinearLayout.LayoutParams(0, dp(52), 1f));
        spacer(box, 10); box.addView(chips, matchWrap());
        Dlg dlg = new Dlg().setTitle("Export stat").setView(box);
        saveWrap.setOnClickListener(v -> { dlg.dismiss(); shareStatsCards(titles); });
        trashWrap.setOnClickListener(v -> dlg.dismiss());
        dlg.show();
    }

    void shareStatsCards(java.util.List<String> titles) {
        // Une seule fiche regroupant toutes les stats sélectionnées
        try {
            java.util.List<Bitmap> shots = new ArrayList<>();
            int totalH = 300;
            for (String title : titles) {
                String key = title.equals("Rotation") ? "rotation"
                        : title.equals("Coût par porté") ? "cost"
                        : title.equals("Par mouvement") ? "movement"
                        : title.equals("Par boîte") ? "box"
                        : title.equals("Par tag") ? "tag" : "dust";
                View v = currentStatCards.get(key);
                if (v == null || v.getWidth() == 0) continue;
                Bitmap shot = Bitmap.createBitmap(v.getWidth(), v.getHeight(),
                        Bitmap.Config.ARGB_8888);
                v.draw(new Canvas(shot));
                shots.add(shot);
                totalH += shot.getHeight() * 1080 / Math.max(1, shot.getWidth()) + 24;
            }
            boolean landscape = shots.size() == 2;
            int outW = landscape ? 1920 : 1080;
            int maxShotH = 0;
            for (Bitmap shot : shots) maxShotH = Math.max(maxShotH,
                    shot.getHeight() * 920 / Math.max(1, shot.getWidth()));
            int outH = landscape ? 210 + maxShotH + 90 : totalH;
            Bitmap outBmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
            Canvas oc = new Canvas(outBmp); Paint op = new Paint(Paint.ANTI_ALIAS_FLAG);
            op.setColor(BG); oc.drawRect(0, 0, outW, outH, op);
            // Vrai logo : cadran sombre + tiroir havane + poignée cuivre
            op.setColor(0xFF241A12); oc.drawCircle(90, 78, 48, op);
            op.setStyle(Paint.Style.STROKE); op.setStrokeWidth(7); op.setColor(0xFFFFF7E8);
            oc.drawCircle(90, 78, 48, op);
            oc.drawLine(90, 78, 68, 50, op); oc.drawLine(90, 78, 118, 68, op);
            op.setStyle(Paint.Style.FILL); op.setColor(0xFFD98A5F);
            oc.drawCircle(90, 78, 8, op);
            op.setColor(0xFF37291B);
            oc.drawRoundRect(32, 116, 148, 168, 16, 16, op);
            op.setColor(0xFFD98A5F);
            oc.drawRoundRect(64, 136, 116, 150, 7, 7, op);
            op.setColor(TEXT); op.setTextSize(72); op.setFakeBoldText(false);
            oc.drawText("Watch Drawer", 180, 125, op);
            int y = 210;
            if (landscape) {
                for (int i = 0; i < shots.size(); i++) {
                    Bitmap shot = shots.get(i);
                    int h = shot.getHeight() * 920 / Math.max(1, shot.getWidth());
                    oc.drawBitmap(shot, null, new android.graphics.RectF(
                            20 + i * 960, y, 940 + i * 960, y + h), op);
                }
            } else {
                for (Bitmap shot : shots) {
                    int h = shot.getHeight() * 1080 / Math.max(1, shot.getWidth());
                    oc.drawBitmap(shot, null, new android.graphics.RectF(0, y, 1080, y + h), op);
                    y += h + 24;
                }
            }
            op.setColor(TEXT2); op.setTextSize(34); op.setFakeBoldText(false);
            oc.drawText(LocalDate.now().toString() + " · Your collection, enhanced", 40, outH - 30, op);
            android.content.ContentValues cv = new android.content.ContentValues();
            cv.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "watch-drawer-stats.png");
            cv.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/WatchDrawer");
            android.net.Uri uri = getContentResolver().insert(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri != null) {
                java.io.OutputStream os = getContentResolver().openOutputStream(uri);
                outBmp.compress(Bitmap.CompressFormat.PNG, 100, os); os.close();
                toast("Stats sauvegardées dans Pictures/WatchDrawer");
            }
        } catch (Exception ex) { toast("Export impossible"); }
    }

    void shareStatsCard(String statTitle) {
        // Export = fiche stat de l'appli telle quelle, logo + date + tagline
        try {
            String key = statTitle.equals("Rotation") ? "rotation"
                    : statTitle.equals("Coût par porté") ? "cost"
                    : statTitle.equals("Par mouvement") ? "movement"
                    : statTitle.equals("Par boîte") ? "box"
                    : statTitle.equals("Par tag") ? "tag" : "dust";
            View pageView = currentStatCards.get(key);
            if (pageView == null) pageView = content.getChildAt(0);
            Bitmap shot = Bitmap.createBitmap(Math.max(1, pageView.getWidth()),
                    Math.max(1, pageView.getHeight()), Bitmap.Config.ARGB_8888);
            pageView.draw(new Canvas(shot));
            int W = 1080, H = shot.getHeight() * W / Math.max(1, shot.getWidth()) + 220;
            Bitmap outBmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
            Canvas oc = new Canvas(outBmp); Paint op = new Paint(Paint.ANTI_ALIAS_FLAG);
            op.setColor(BG); oc.drawRect(0, 0, W, H, op);
            // Vrai logo : cadran sombre + tiroir havane + poignée cuivre
            op.setColor(0xFF241A12); oc.drawCircle(90, 78, 48, op);
            op.setStyle(Paint.Style.STROKE); op.setStrokeWidth(7); op.setColor(0xFFFFF7E8);
            oc.drawCircle(90, 78, 48, op);
            oc.drawLine(90, 78, 68, 50, op); oc.drawLine(90, 78, 118, 68, op);
            op.setStyle(Paint.Style.FILL); op.setColor(0xFFD98A5F);
            oc.drawCircle(90, 78, 8, op);
            op.setColor(0xFF37291B);
            oc.drawRoundRect(32, 116, 148, 168, 16, 16, op);
            op.setColor(0xFFD98A5F);
            oc.drawRoundRect(64, 136, 116, 150, 7, 7, op);
            op.setColor(GOLD); op.setTextSize(44);
            oc.drawText("Watch Drawer · " + statTitle, 140, 95, op);
            oc.drawBitmap(shot, null, new android.graphics.RectF(0, 140, W, H - 80), op);
            op.setColor(TEXT2); op.setTextSize(34); op.setFakeBoldText(false);
            oc.drawText(LocalDate.now().toString() + " · Your collection, enhanced", 40, H - 30, op);
            android.content.ContentValues cv2 = new android.content.ContentValues();
            cv2.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "watch-drawer-stat.png");
            cv2.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv2.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/WatchDrawer");
            android.net.Uri uri2 = getContentResolver().insert(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv2);
            if (uri2 != null) {
                java.io.OutputStream os = getContentResolver().openOutputStream(uri2);
                outBmp.compress(Bitmap.CompressFormat.PNG, 100, os); os.close();
                toast("Stat sauvegardée dans ta galerie");
            }
            return;
        } catch (Exception ex) { toast("Export impossible"); return; }
    }

    void shareStatsCardOld(String statTitle) {
        Map<String, Double> per = new HashMap<>();
        LocalDate now = LocalDate.now();
        for (Map.Entry<String, WearDay> e : store.wear.entrySet()) {
            LocalDate d; try { d = LocalDate.parse(e.getKey()); } catch (Exception ex) { continue; }
            if (!inStatsPeriod(d, now)) continue;
            for (WearEntry en : e.getValue().entries) {
                Watch w = store.byId(en.watchId);
                if (w != null && w.countsInWearStats())
                    per.merge(w.id, e.getValue().shareOf(en), Double::sum);
            }
        }
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(per.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        double total = 0; for (double v : per.values()) total += v;
        int W = 1080, H = 1350;
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp); Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(BG); c.drawRect(0, 0, W, H, paint);
        paint.setColor(SURFACE); c.drawRoundRect(36, 36, W - 36, H - 36, 48, 48, paint);
        paint.setColor(GOLD); c.drawRoundRect(70, 170, 330, 182, 6, 6, paint);
        paint.setColor(GOLD); paint.setTextSize(64); paint.setFakeBoldText(true);
        paint.setColor(GOLD); c.drawCircle(105, 105, 42, paint);
        paint.setColor(TEXT); paint.setTextSize(36); c.drawText("WD", 82, 118, paint);
        paint.setColor(GOLD); paint.setTextSize(54);
        c.drawText(statTitle.toUpperCase(loc()), 180, 125, paint);
        int[] heights = {520, 400, 300};
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            Watch w = store.byId(sorted.get(i).getKey());
            int x = 70 + i * 330; int top = 1150 - heights[i];
            Bitmap photo = w == null ? null : loadThumb(w.photoUri);
            if (photo != null) {
                float ratio = Math.min(290f / photo.getWidth(), 290f / photo.getHeight());
                float pw = photo.getWidth() * ratio, ph = photo.getHeight() * ratio;
                c.drawBitmap(photo, null, new android.graphics.RectF(
                        x + (290 - pw) / 2, top - 10 - ph, x + (290 + pw) / 2, top - 10), paint);
            }
            paint.setColor(i == 0 ? GOLD : SURFACE2);
            c.drawRoundRect(x, top, x + 290, 1150, 28, 28, paint);
            paint.setColor(TEXT); paint.setTextSize(54);
            int pct = total == 0 ? 0 : (int) Math.round(sorted.get(i).getValue() / total * 100);
            c.drawText((i + 1) + " · " + pct + "%", x + 30, top + 80, paint);
            paint.setTextSize(34);
            c.drawText(w == null ? "" : w.title(), x + 30, top + 140, paint);
        }
        paint.setColor(TEXT2); paint.setTextSize(36); paint.setFakeBoldText(false);
        c.drawText("Watch Drawer · Your collection, enhanced", 70, 1280, paint);
        try {
            android.content.ContentValues cv = new android.content.ContentValues();
            cv.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                    "watch-drawer-stats.png");
            cv.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png");
            android.net.Uri uri = getContentResolver().insert(
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri != null) {
                java.io.OutputStream out = getContentResolver().openOutputStream(uri);
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out); out.close();
                toast("Carte sauvegardée dans ta galerie");
            }
        } catch (Exception ex) { toast("Partage impossible"); }
    }

    private View buildStats() {
        LinearLayout page = column();
        tabHeader(page, "Stats", "Tes montres en chiffres");
        page.addView(text("Calculé depuis ton journal de porté, sans saisie en plus.", 13, TEXT2, false));
        spacer(page, 12);

        LinearLayout period = buildStatsPeriodBar();
        page.addView(period, matchWrap());
        if (statsPeriod == 4) {
            spacer(page, 8);
            String from = uiPrefs.getString("statsFrom", "");
            boolean toToday = uiPrefs.getBoolean("statsToToday", true);
            String to = toToday ? "aujourd’hui" : uiPrefs.getString("statsTo", "");
            TextView sum = text((from.isEmpty() ? "Choisir la période" : from + " → " + to)
                    + "  ·  Modifier", 13, GOLD, true);
            sum.setGravity(Gravity.CENTER);
            sum.setOnClickListener(v -> chooseStatsPeriod());
            page.addView(sum, matchWrap());
        }
        spacer(page, 8);
        LinearLayout shownRow = new LinearLayout(this);
        shownRow.setOrientation(LinearLayout.HORIZONTAL);
        shownRow.setBackground(rounded(SURFACE, BORDER, 999));
        shownRow.setPadding(dp(6), dp(6), dp(6), dp(6));
        shownRow.setElevation(dp(6));
        TextView shownChip = text("Stats affichées", 13, TEXT2, true);
        shownChip.setGravity(Gravity.CENTER);
        shownChip.setPadding(dp(6), dp(7), dp(6), dp(7));
        shownChip.setSingleLine(true);
        shownChip.setMaxLines(1);
        shownChip.setEllipsize(android.text.TextUtils.TruncateAt.END);
        shownChip.setAutoSizeTextTypeUniformWithConfiguration(dp(9), dp(14), dp(1), android.util.TypedValue.COMPLEX_UNIT_PX);
        shownChip.setBackground(rounded(SURFACE2, 0, 999));
        shownChip.setOnClickListener(v -> chooseStatsShown());
        shownRow.addView(shownChip, new LinearLayout.LayoutParams(0, dp(38), 1f));
        spacerH(shownRow, 10);
        TextView createChip = text("＋ Créer une stat", 13, GOLD_DARK, true);
        createChip.setGravity(Gravity.CENTER);
        createChip.setPadding(dp(6), dp(7), dp(6), dp(7));
        createChip.setSingleLine(true);
        createChip.setMaxLines(1);
        createChip.setEllipsize(android.text.TextUtils.TruncateAt.END);
        createChip.setAutoSizeTextTypeUniformWithConfiguration(dp(9), dp(14), dp(1), android.util.TypedValue.COMPLEX_UNIT_PX);
        createChip.setBackground(rounded(GOLD, GOLD, 999));
        createChip.setOnClickListener(v -> createCustomStat());
        shownRow.addView(createChip, new LinearLayout.LayoutParams(0, dp(38), 1.3f));
        spacerH(shownRow, 10);
        TextView duelChip = text("⚔ Duel", 13, TEXT, true);
        duelChip.setGravity(Gravity.CENTER);
        duelChip.setPadding(dp(6), dp(7), dp(6), dp(7));
        duelChip.setSingleLine(true);
        duelChip.setMaxLines(1);
        duelChip.setEllipsize(android.text.TextUtils.TruncateAt.END);
        duelChip.setAutoSizeTextTypeUniformWithConfiguration(dp(9), dp(14), dp(1), android.util.TypedValue.COMPLEX_UNIT_PX);
        duelChip.setBackground(rounded(SURFACE2, 0, 999));
        duelChip.setOnClickListener(v -> createDuel());
        shownRow.addView(duelChip, new LinearLayout.LayoutParams(0, dp(38), 0.6f));
        page.addView(shownRow, matchWrap());
        spacer(page, 6);
        TextView shareChip = text("Export stat", 13, GOLD, true);
        shareChip.setGravity(Gravity.CENTER);
        shareChip.setPadding(dp(12), dp(9), dp(12), dp(9));
        shareChip.setBackground(rounded(SURFACE, GOLD, 999));
        shareChip.setOnClickListener(v -> exportStatMenu());
        page.addView(shareChip, matchWrap());
        spacer(page, 6); // écart chips -> première stat : 6 dp, aucun spacer caché (cartes insérées plus bas)

        Map<String, View> statCards = new java.util.LinkedHashMap<>();
        currentStatCards = statCards;
        // Jours portés dans la période
        LocalDate now = LocalDate.now();
        List<Map.Entry<LocalDate, Watch>> entries = new ArrayList<>();
        List<Double> entryShares = new ArrayList<>();
        for (Map.Entry<String, WearDay> e : store.wear.entrySet()) {
            LocalDate d;
            try { d = LocalDate.parse(e.getKey()); } catch (Exception ex) { continue; }
            if (!inStatsPeriod(d, now)) continue;
            for (WearEntry en : e.getValue().entries) {
                Watch w = store.byId(en.watchId);
                if (w != null && w.countsInWearStats()) {
                    entries.add(new java.util.AbstractMap.SimpleEntry<>(d, w));
                    entryShares.add(e.getValue().shareOf(en));
                }
            }
        }
        double total = 0;
        for (double sh : entryShares) total += sh;

        if (total == 0) {
            LinearLayout empty = card(SURFACE, BORDER);
            empty.addView(text("Pas encore de porté sur la période", 16, TEXT, true));
            empty.addView(text("Renseigne la montre du jour dans le tiroir ou le calendrier, "
                    + "et les stats se construiront toutes seules.", 13, TEXT2, false));
            page.addView(empty, matchWrap());
            spacer(page, 12);
        } else {
            // Quartz / mécanique
            double mech = 0, quartz = 0, unknown = 0, auto = 0, manual = 0, solar = 0;
            double small = 0, mid = 0, large = 0, noSize = 0;
            Map<String, Double> perWatch = new HashMap<>();
            for (int ei = 0; ei < entries.size(); ei++) {
                Watch w = entries.get(ei).getValue();
                double sh = entryShares.get(ei);
                perWatch.merge(w.id, sh, Double::sum);
                switch (w.movementType) {
                    case "Automatique": mech += sh; auto += sh; break;
                    case "Manuelle": mech += sh; manual += sh; break;
                    case "Quartz": quartz += sh; break;
                    case "Solaire": quartz += sh; solar += sh; break;
                    default: unknown += sh; break;
                }
                double d = w.diameterMm();
                if (d < 0) noSize += sh;
                else if (d < 37) small += sh;
                else if (d < 40) mid += sh;
                else large += sh;
            }

            LinearLayout moveCard = card(SURFACE, BORDER);
            moveCard.addView(text("Par mouvement", 17, TEXT, true));
            moveCard.addView(text("Part des journées sur la période (" + fmtDays(total) + " jour(s) pondérés selon la proportion de chaque montre).",
                    12.5f, TEXT2, false));
            spacer(moveCard, 10);
            moveCard.addView(segmentBar(mech, quartz, unknown, total), matchWrap());
            spacer(moveCard, 8);
            moveCard.addView(text("Mécanique : " + pct(mech, total) + " · " + fmtDays(mech)
                    + " (dont " + fmtDays(auto) + " auto, " + fmtDays(manual) + " manuelle)", 13, TEXT2, false));
            moveCard.addView(text("Quartz : " + pct(quartz, total) + " · " + fmtDays(quartz)
                    + (solar > 0 ? " (dont " + fmtDays(solar) + " solaire)" : ""), 13, TEXT2, false));
            if (unknown > 0) {
                moveCard.addView(text("Type à définir : " + pct(unknown, total) + " · " + fmtDays(unknown)
                        + " — précise le mouvement dans les fiches.", 13, GOLD, false));
            }
            statCards.put("movement", moveCard);

            LinearLayout sizeCard = card(SURFACE, BORDER);
            sizeCard.addView(text("Par taille de boitier", 17, TEXT, true));
            sizeCard.addView(text("Le diamètre que tu portes vraiment.", 12.5f, TEXT2, false));
            spacer(sizeCard, 6);
            sizeCard.addView(sizeBar("Moins de 37 mm", small, total), matchWrap());
            sizeCard.addView(sizeBar("37 à 39,9 mm", mid, total), matchWrap());
            sizeCard.addView(sizeBar("40 mm et +", large, total), matchWrap());
            if (noSize > 0) {
                sizeCard.addView(text(fmtDays(noSize) + " jour(s) sans diamètre renseigné.", 12.5f, GOLD, false));
            }
            statCards.put("size", sizeCard);

            // Rotation par montre : camembert légendé
            LinearLayout rotCard = card(SURFACE, BORDER);
            rotCard.addView(text("Rotation", 17, TEXT, true));
            spacer(rotCard, 8);
            List<Watch> sorted = new ArrayList<>(store.watches);
            sorted.sort((a, b) -> Double.compare(
                    perWatch.getOrDefault(b.id, 0.0), perWatch.getOrDefault(a.id, 0.0)));
            List<Integer> pieValues = new ArrayList<>();
            for (Watch w : sorted) pieValues.add((int) Math.round(perWatch.getOrDefault(w.id, 0.0) * 10));
            PieView pie = new PieView(this, pieValues, SURFACE);
            pie.setOnTouchListener((v, ev) -> {
                if (ev.getAction() == MotionEvent.ACTION_UP) {
                    int idx = pie.sliceAt(ev.getX(), ev.getY());
                    if (idx >= 0 && idx < sorted.size()) showWatchMini(sorted.get(idx));
                }
                return true;
            });
            rotCard.addView(pie, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(210)));
            spacer(rotCard, 10);
            for (int i = 0; i < sorted.size(); i++) {
                Watch w = sorted.get(i);
                double n = perWatch.getOrDefault(w.id, 0.0);
                LinearLayout line = new LinearLayout(this);
                line.setOrientation(LinearLayout.HORIZONTAL);
                line.setGravity(Gravity.CENTER_VERTICAL);
                View dot = new View(this);
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(PieView.COLORS[i % PieView.COLORS.length]);
                dot.setBackground(g);
                line.addView(dot, new LinearLayout.LayoutParams(dp(14), dp(14)));
                spacerH(line, 10);
                TextView nameTv = text(w.title(), 13.5f, TEXT, true);
                nameTv.setOnClickListener(v -> showWatchMini(w));
                line.addView(nameTv,
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                line.setOnClickListener(v -> showWatchMini(w));
                line.addView(text(fmtDays(n) + " j · " + pct(n, total), 13, GOLD, true));
                rotCard.addView(line, matchWrap());
                spacer(rotCard, 5);
            }
            statCards.put("rotation", rotCard);

            // Classement coût par porté sur la période, meilleur au pire
            LinearLayout costCard = card(SURFACE, BORDER);
            costCard.addView(text("Coût par porté sur la période", 17, TEXT, true));
            costCard.addView(text("Prix d’achat divisé par les portés de la période, plafonné au prix d’achat. Meilleur en haut, pire en bas.",
                    12.5f, TEXT2, false));
            spacer(costCard, 8);
            List<Watch> ranked = new ArrayList<>();
            for (Watch w : store.watches) {
                if (w.priceEuros() > 0 && perWatch.getOrDefault(w.id, 0.0) > 0) ranked.add(w);
            }
            ranked.sort((a, b) -> Double.compare(
                    costPerWear(a.priceEuros(), perWatch.getOrDefault(a.id, 0.0)),
                    costPerWear(b.priceEuros(), perWatch.getOrDefault(b.id, 0.0))));
            if (ranked.isEmpty()) {
                costCard.addView(text("Renseigne un prix d’achat sur les fiches pour voir le classement.",
                        13, GOLD, false));
            } else {
                for (int i = 0; i < ranked.size(); i++) {
                    Watch w = ranked.get(i);
                    double n = perWatch.getOrDefault(w.id, 0.0);
                    String badge = ranked.size() > 1 && i == 0 ? " · Meilleur"
                            : ranked.size() > 1 && i == ranked.size() - 1 ? " · Pire" : "";
                    TextView costLine = statLine((i + 1) + " · ", w.title(),
                            badge + " — " + fmtDays(n) + " jour(s) · "
                            + String.format(loc(), "%,.2f €", costPerWear(w.priceEuros(), n))
                            + " / porté", 13.5f, i == 0 ? GOLD : TEXT);
                    costLine.setOnClickListener(v -> showWatchMini(w));
                    costCard.addView(costLine);
                    spacer(costCard, 5);
                }
            }
            statCards.put("cost", costCard);

            // Stats par boîte : chaque porté compte pour la boîte du jour porté
            LinearLayout boxCard = card(SURFACE, BORDER);
            boxCard.addView(text("Par boîte", 17, TEXT, true));
            boxCard.addView(text("Portés de la période, attribués à la boîte de la montre le jour porté. Un déplacement compte à partir de sa date.",
                    12.5f, TEXT2, false));
            spacer(boxCard, 8);
            Map<String, Double> perBox = new HashMap<>();
            for (int ei = 0; ei < entries.size(); ei++) {
                Map.Entry<LocalDate, Watch> e = entries.get(ei);
                perBox.merge(store.boxIdOn(e.getValue().id, e.getKey()),
                        entryShares.get(ei), Double::sum);
            }
            List<String> statBoxIds = new ArrayList<>();
            for (WatchBox b : store.boxes) statBoxIds.add(b.id);
            if (perBox.containsKey("") || !store.watchesInBox("").isEmpty()) statBoxIds.add("");
            for (String id : perBox.keySet()) if (!statBoxIds.contains(id)) statBoxIds.add(id);
            statBoxIds.sort((a, b) -> Double.compare(
                    perBox.getOrDefault(b, 0.0), perBox.getOrDefault(a, 0.0)));
            if (statBoxIds.isEmpty()) {
                boxCard.addView(text("Crée une boîte dans le tiroir, vue Boîte.", 13, GOLD, false));
            }
            for (String id : statBoxIds) {
                double n = perBox.getOrDefault(id, 0.0);
                List<Watch> current = store.watchesInBox(id);
                double boxPrice = 0;
                for (Watch bw : current) if (bw.priceEuros() > 0) boxPrice += bw.priceEuros();
                String label = id.isEmpty() ? "Sans boîte"
                        : store.boxById(id) != null ? store.boxName(id) : "Boîte supprimée";
                StringBuilder line = new StringBuilder(label + " — " + fmtDays(n) + " jour(s) · "
                        + current.size() + " montre(s)");
                if (boxPrice > 0) {
                    line.append(" · ").append(String.format(loc(), "%,.0f €", boxPrice));
                    if (n > 0) line.append(" · ").append(String.format(loc(), "%,.2f € / porté",
                            costPerWear(boxPrice, n)));
                }
                TextView boxLine = statLine("", label, line.toString().substring(label.length()),
                        13.5f, TEXT);
                if (!id.isEmpty()) {
                    boxLine.setOnClickListener(v -> { selectedBoxId = id; show("boite"); });
                }
                boxCard.addView(boxLine);
                spacer(boxCard, 5);
            }
            statCards.put("box", boxCard);

            // Stats par tag, pondérées comme le reste
            if (!store.tagBank.isEmpty()) {
                LinearLayout tagCard = card(SURFACE, BORDER);
                tagCard.addView(text("Par tag", 17, TEXT, true));
                tagCard.addView(text("Journées pondérées portant chaque tag sur la période.",
                        12.5f, TEXT2, false));
                spacer(tagCard, 8);
                Map<String, Double> perTag = new HashMap<>();
                for (int ei = 0; ei < entries.size(); ei++) {
                    Map.Entry<LocalDate, Watch> e = entries.get(ei);
                    WearDay day = store.day(e.getKey());
                    WearEntry en = day != null ? day.entry(e.getValue().id) : null;
                    if (en == null) continue;
                    for (String t : en.tags) {
                        perTag.merge(t, entryShares.get(ei), Double::sum);
                    }
                }
                List<TagDef> sortedTags = new ArrayList<>(store.tagBank);
                sortedTags.sort((a, b) -> Double.compare(
                        perTag.getOrDefault(b.name, 0.0), perTag.getOrDefault(a.name, 0.0)));
                Map<String, int[]> partCounts = new HashMap<>();
                for (Map.Entry<String, Integer> pe : store.tagParticipation.entrySet()) {
                    int sep = pe.getKey().indexOf('|');
                    if (sep <= 0) continue;
                    LocalDate pd;
                    try { pd = LocalDate.parse(pe.getKey().substring(0, sep)); }
                    catch (Exception ex) { continue; }
                    if (!inStatsPeriod(pd, now)) continue;
                    int[] c = partCounts.computeIfAbsent(
                            pe.getKey().substring(sep + 1), k -> new int[2]);
                    if (pe.getValue() > 0) c[0]++; else c[1]++;
                }
                for (TagDef t : sortedTags) {
                    double n = perTag.getOrDefault(t.name, 0.0);
                    int[] c = partCounts.get(t.name);
                    String partSuffix = c != null && (c[0] > 0 || c[1] > 0)
                            ? " · ✔ " + c[0] + " · ✖ " + c[1] : "";
                    tagCard.addView(text("#" + t.name + " — " + fmtDays(n)
                            + " jour(s) · " + pct(n, total) + partSuffix,
                            13.5f, TEXT, n > 0));
                    spacer(tagCard, 5);
                }
                statCards.put("tag", tagCard);
            }
        }

        // Elles prennent la poussière : général et par boîte
        {
            List<Watch> neglected = new ArrayList<>();
            for (Watch w : store.watches) if (w.countsInWearStats()) neglected.add(w);
            neglected.sort((a, b) -> {
                LocalDate la = store.lastWorn(a.id), lb = store.lastWorn(b.id);
                if (la == null && lb == null) return a.title().compareTo(b.title());
                if (la == null) return -1;
                if (lb == null) return 1;
                return la.compareTo(lb);
            });
            LinearLayout neglectCard = card(SURFACE, BORDER);
            neglectCard.addView(text("Elles prennent la poussière", 17, TEXT, true));
            neglectCard.addView(text("Jamais portées d’abord, puis pas portées depuis le plus longtemps.",
                    12.5f, TEXT2, false));
            spacer(neglectCard, 8);
            if (neglected.isEmpty()) {
                neglectCard.addView(text("Aucune montre au tiroir.", 13, TEXT2, false));
            }
            int shown = 0;
            for (Watch w : neglected) {
                if (shown++ >= 5) break;
                LocalDate last = store.lastWorn(w.id);
                String when = last == null ? "jamais portée"
                        : "pas portée depuis " + ChronoUnit.DAYS.between(last, LocalDate.now()) + " j";
                String where = w.boxId.isEmpty() ? "Sans boîte" : store.boxName(w.boxId);
                TextView dustLine = statLine(shown + ". ", w.title(),
                        " — " + when + " · " + where, 13.5f, shown == 1 ? GOLD : TEXT);
                dustLine.setOnClickListener(v -> showWatchMini(w));
                neglectCard.addView(dustLine);
                spacer(neglectCard, 5);
            }
            if (!store.boxes.isEmpty()) {
                spacer(neglectCard, 6);
                neglectCard.addView(text("Par boîte", 14, TEXT, true));
                spacer(neglectCard, 4);
                List<String> neglectBoxIds = new ArrayList<>();
                for (WatchBox b : store.boxes) neglectBoxIds.add(b.id);
                if (!store.watchesInBox("").isEmpty()) neglectBoxIds.add("");
                for (String id : neglectBoxIds) {
                    Watch worst = null;
                    long never = 0;
                    for (Watch w : neglected) {
                        if (!w.boxId.equals(id)) continue;
                        if (store.lastWorn(w.id) == null) never++;
                        if (worst == null) worst = w;
                    }
                    String label = id.isEmpty() ? "Sans boîte" : store.boxName(id);
                    if (worst == null) {
                        neglectCard.addView(text(label + " — aucune montre", 13, TEXT2, false));
                    } else {
                        LocalDate last = store.lastWorn(worst.id);
                        String when = last == null ? "jamais portée"
                                : "pas portée depuis "
                                        + ChronoUnit.DAYS.between(last, LocalDate.now()) + " j";
                        TextView worstLine = statLine(label + " — ", worst.title(),
                                ", " + when + (never > 0 ? " · " + never + " jamais portée(s)" : ""),
                                13, TEXT);
                        { Watch fw = worst; worstLine.setOnClickListener(v -> showWatchMini(fw)); }
                        neglectCard.addView(worstLine);
                    }
                    spacer(neglectCard, 4);
                }
            }
            statCards.put("dust", neglectCard);
            // Stats perso créées par Vincent
            Map<String, Double> perWatch = new HashMap<>();
            for (int ei = 0; ei < entries.size(); ei++) {
                perWatch.merge(entries.get(ei).getValue().id, entryShares.get(ei), Double::sum);
            }
            org.json.JSONArray customs = customStats();
            String[] measureNames = {"Jours portés", "Prix d’achat", "Coût par porté",
                    "Jours depuis dernier porté", "Diamètre", "Cornes à cornes",
                    "Épaisseur", "Entrecorne", "Réserve de marche", "Étanchéité",
                    "Année/édition"};
            String[] calcNames = {"Total", "Moyenne", "Médiane", "Minimum", "Maximum",
                    "Variance", "Écart type", "Part du total"};
            for (int ci = 0; ci < customs.length(); ci++) {
                org.json.JSONObject o = customs.optJSONObject(ci);
                if (o == null) continue;
                if (o.optBoolean("duel")) {
                    Watch a = store.byId(o.optString("watch1"));
                    Watch b = store.byId(o.optString("watch2"));
                    if (a == null || b == null) continue;
                    LinearLayout dc = card(SURFACE, GOLD);
                    LinearLayout head = new LinearLayout(this);
                    head.setOrientation(LinearLayout.HORIZONTAL);
                    head.setGravity(Gravity.CENTER_VERTICAL);
                    TextView ta = text(a.title(), 16, TEXT, true);
                    ta.setOnClickListener(v -> showWatchMini(a));
                    head.addView(ta, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    head.addView(text("VS", 15, GOLD, true));
                    TextView tb = text(b.title(), 16, TEXT, true);
                    tb.setGravity(Gravity.END);
                    tb.setOnClickListener(v -> showWatchMini(b));
                    head.addView(tb, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView del = text("  ✕", 16, TEXT2, true);
                    final int delIdx = ci;
                    del.setOnClickListener(v -> {
                        org.json.JSONArray arr = customStats(); arr.remove(delIdx);
                        uiPrefs.edit().putString("customStats", arr.toString()).apply();
                        show("stats");
                    });
                    head.addView(del);
                    dc.addView(head, matchWrap());
                    spacer(dc, 8);
                    double da = perWatch.getOrDefault(a.id, 0.0);
                    double db = perWatch.getOrDefault(b.id, 0.0);
                    LocalDate la = store.lastWorn(a.id), lb = store.lastWorn(b.id);
                    Object[][] rows = {
                            {"Jours portés", fmtDays(da) + " j", fmtDays(db) + " j", da, db, 1},
                            {"Part de la période", pct(da, total), pct(db, total), da, db, 1},
                            {"Coût par porté", String.format(loc(), "%,.0f €", costPerWear(a.priceEuros(), da)),
                                    String.format(loc(), "%,.0f €", costPerWear(b.priceEuros(), db)),
                                    costPerWear(a.priceEuros(), da), costPerWear(b.priceEuros(), db), -1},
                            {"Prix d’achat", String.format(loc(), "%,.0f €", a.priceEuros()),
                                    String.format(loc(), "%,.0f €", b.priceEuros()), 0.0, 0.0, 0},
                            {"Diamètre", a.diameter + " mm", b.diameter + " mm", 0.0, 0.0, 0},
                            {"Cornes à cornes", a.lugToLug + " mm", b.lugToLug + " mm", 0.0, 0.0, 0},
                            {"Épaisseur", a.thickness + " mm", b.thickness + " mm", 0.0, 0.0, 0},
                            {"Étanchéité", a.waterResistance, b.waterResistance, 0.0, 0.0, 0},
                            {"Dernier porté", la == null ? "jamais" : "il y a "
                                    + ChronoUnit.DAYS.between(la, LocalDate.now()) + " j",
                                    lb == null ? "jamais" : "il y a "
                                    + ChronoUnit.DAYS.between(lb, LocalDate.now()) + " j",
                                    la == null ? 9999.0 : (double) ChronoUnit.DAYS.between(la, LocalDate.now()),
                                    lb == null ? 9999.0 : (double) ChronoUnit.DAYS.between(lb, LocalDate.now()), -1},
                    };
                    int scoreA = 0, scoreB = 0, draws = 0;
                    for (Object[] r : rows) {
                        double va = (Double) r[3], vb = (Double) r[4];
                        int dir = (Integer) r[5];
                        int win = dir == 0 || va == vb ? -1 : (va - vb) * dir > 0 ? 0 : 1;
                        if (win == 0) scoreA++; else if (win == 1) scoreB++; else draws++;
                        LinearLayout row = new LinearLayout(this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.addView(text((String) r[0], 13, TEXT2, false),
                                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
                        row.addView(text((String) r[1], 13.5f, win == 0 ? GOLD : TEXT, win == 0),
                                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        TextView vbTv = text((String) r[2], 13.5f, win == 1 ? GOLD : TEXT, win == 1);
                        vbTv.setGravity(Gravity.END);
                        row.addView(vbTv, new LinearLayout.LayoutParams(0,
                                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        dc.addView(row, matchWrap());
                        spacer(dc, 4);
                    }
                    spacer(dc, 4);
                    dc.addView(text("Score : " + a.title() + " " + scoreA + " · "
                            + b.title() + " " + scoreB + " · égalités " + draws, 13.5f, GOLD, true));
                    statCards.put(o.optString("id"), dc);
                    continue;
                }
                int measure = o.optInt("measure", 0), calc = o.optInt("calc", 0);
                List<Double> vals = new ArrayList<>();
                List<Watch> matched = new ArrayList<>();
                for (Watch w : store.watches) {
                    if (!o.optString("box").isEmpty() && !o.optString("box").equals(w.boxId)) continue;
                    if (!o.optString("tag").isEmpty() && !w.tags.contains(o.optString("tag"))) continue;
                    String mv = o.optString("movement", "Tous");
                    if (!mv.equals("Tous") && !mv.equals(w.movementType)
                            && !(mv.equals("Mécanique") && (w.movementType.equals("Automatique")
                            || w.movementType.equals("Manuelle")))) continue;
                    if (!o.optString("brand").isEmpty()
                            && !o.optString("brand").equals(w.brand)) continue;
                    if (!o.optString("nationality").isEmpty()
                            && !w.nationalities.contains(o.optString("nationality"))) continue;
                    if (!o.optString("type").isEmpty()) {
                        boolean has = false;
                        for (String t : w.watchTypes) if (t.equalsIgnoreCase(o.optString("type"))) has = true;
                        if (!has && !w.watchType.equalsIgnoreCase(o.optString("type"))) continue;
                    }
                    double v;
                    switch (measure) {
                        case 1: v = w.priceEuros(); break;
                        case 2: v = costPerWear(w.priceEuros(), perWatch.getOrDefault(w.id, 0.0)); break;
                        case 3: {
                            LocalDate last = store.lastWorn(w.id);
                            v = last == null ? -1 : ChronoUnit.DAYS.between(last, LocalDate.now());
                            break;
                        }
                        case 4: v = w.diameterMm(); break;
                        case 5: v = parseNum(w.lugToLug); break;
                        case 6: v = parseNum(w.thickness); break;
                        case 7: v = parseNum(w.lugWidth); break;
                        case 8: v = parseNum(w.powerReserve); break;
                        case 9: v = parseNum(w.waterResistance); break;
                        case 10: v = parseNum(w.yearEdition); break;
                        default: v = perWatch.getOrDefault(w.id, 0.0);
                    }
                    if (v < 0) continue;
                    vals.add(v); matched.add(w);
                }
                double result = calcValues(vals, calc, total);
                String unit = measure == 1 || measure == 2 ? " €"
                        : measure >= 4 && measure <= 7 ? " mm"
                        : measure == 8 ? " h" : measure == 9 ? " m"
                        : measure == 10 ? "" : calc == 7 ? " %" : " j";
                LinearLayout cc = card(SURFACE, GOLD);
                LinearLayout head = new LinearLayout(this);
                head.setOrientation(LinearLayout.HORIZONTAL);
                head.setGravity(Gravity.CENTER_VERTICAL);
                head.addView(text(o.optString("name", "Ma stat"), 17, TEXT, true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView del = text("✕", 16, TEXT2, true);
                final int delIdx = ci;
                del.setOnClickListener(v -> {
                    org.json.JSONArray arr = customStats();
                    arr.remove(delIdx);
                    uiPrefs.edit().putString("customStats", arr.toString()).apply();
                    show("stats");
                });
                head.addView(del);
                cc.addView(head, matchWrap());
                cc.addView(text(calcNames[calc] + " · " + measureNames[measure]
                        + " · " + matched.size() + " montre(s) · période choisie",
                        12.5f, TEXT2, false));
                spacer(cc, 6);
                cc.addView(text(String.format(loc(), "%,.2f", result) + unit, 26, GOLD, true));
                for (int mi = 0; mi < matched.size() && mi < 6; mi++) {
                    Watch mw = matched.get(mi);
                    TextView line = statLine("", mw.title(),
                            " — " + String.format(loc(), "%,.2f", vals.get(mi)) + unit, 13, TEXT);
                    line.setOnClickListener(v -> showWatchMini(mw));
                    cc.addView(line);
                }
                statCards.put(o.optString("id"), cc);
            }
            // Stats combinées : plus longue série et duo favori, sur la période choisie.
            {
                Map<String, java.util.TreeSet<LocalDate>> daysByWatch = new HashMap<>();
                Map<LocalDate, List<Watch>> watchesByDay = new HashMap<>();
                // Série : seule la montre principale du jour compte (plus gros
                // pourcentage). À égalité de pourcentage, les deux sont principales.
                Map<LocalDate, Double> bestShareByDay = new HashMap<>();
                for (int ei = 0; ei < entries.size(); ei++) {
                    LocalDate d = entries.get(ei).getKey();
                    bestShareByDay.merge(d, entryShares.get(ei), Math::max);
                }
                for (int ei = 0; ei < entries.size(); ei++) {
                    Map.Entry<LocalDate, Watch> e = entries.get(ei);
                    if (entryShares.get(ei) >= bestShareByDay.getOrDefault(e.getKey(), 0.0) - 1e-9) {
                        daysByWatch.computeIfAbsent(e.getValue().id,
                                k -> new java.util.TreeSet<>()).add(e.getKey());
                    }
                    List<Watch> dayList = watchesByDay.computeIfAbsent(e.getKey(),
                            k -> new ArrayList<>());
                    boolean already = false;
                    for (Watch dw : dayList) if (dw.id.equals(e.getValue().id)) already = true;
                    if (!already) dayList.add(e.getValue());
                }
                DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("d MMM", loc());
                // Plus longue série de jours d'affilée (égalités toutes affichées, max 5)
                LinearLayout streakCard = card(SURFACE, BORDER);
                streakCard.addView(text("Plus longue série", 17, TEXT, true));
                streakCard.addView(text("Le plus de jours d’affilée avec la même montre principale du jour, sur la période.",
                        12.5f, TEXT2, false));
                spacer(streakCard, 8);
                int bestStreak = 0;
                List<Object[]> bestRuns = new ArrayList<>();
                for (Map.Entry<String, java.util.TreeSet<LocalDate>> e : daysByWatch.entrySet()) {
                    Watch w = store.byId(e.getKey());
                    if (w == null) continue;
                    LocalDate runStart = null, prev = null;
                    int runLen = 0;
                    for (LocalDate d : e.getValue()) {
                        if (prev != null && d.equals(prev.plusDays(1))) runLen++;
                        else { runStart = d; runLen = 1; }
                        prev = d;
                        if (runLen > bestStreak) {
                            bestStreak = runLen; bestRuns.clear();
                            bestRuns.add(new Object[]{w, runLen, runStart, d});
                        } else if (runLen == bestStreak && runLen > 0) {
                            // Ne garder que la fin de chaque série maximale : remplacer
                            // l'entrée de même montre et même début si elle existe.
                            boolean replaced = false;
                            for (int i = 0; i < bestRuns.size(); i++) {
                                Object[] r = bestRuns.get(i);
                                if (((Watch) r[0]).id.equals(w.id) && r[2].equals(runStart)) {
                                    bestRuns.set(i, new Object[]{w, runLen, runStart, d});
                                    replaced = true;
                                }
                            }
                            if (!replaced) bestRuns.add(new Object[]{w, runLen, runStart, d});
                        }
                    }
                }
                if (bestRuns.isEmpty()) {
                    streakCard.addView(text("Pas encore de porté sur la période", 13, TEXT2, false));
                } else {
                    int shownRuns = 0;
                    for (Object[] r : bestRuns) {
                        if (shownRuns++ >= 5) break;
                        Watch w = (Watch) r[0];
                        String when = ((LocalDate) r[2]).equals(r[3])
                                ? ((LocalDate) r[2]).format(dayFmt)
                                : ((LocalDate) r[2]).format(dayFmt) + " → "
                                        + ((LocalDate) r[3]).format(dayFmt);
                        TextView line = statLine("", w.title(),
                                " — " + r[1] + " jour(s) d’affilée · " + when,
                                13.5f, shownRuns == 1 ? GOLD : TEXT);
                        line.setOnClickListener(v -> showWatchMini(w));
                        streakCard.addView(line);
                        spacer(streakCard, 5);
                    }
                    if (bestRuns.size() > 5) {
                        streakCard.addView(text("Égalité entre " + bestRuns.size() + " séries.",
                                12.5f, TEXT2, false));
                    }
                }
                statCards.put("streak", streakCard);

                // Duo favori : paire portée le même jour le plus souvent
                LinearLayout duoCard = card(SURFACE, BORDER);
                duoCard.addView(text("Duo favori", 17, TEXT, true));
                duoCard.addView(text("Les deux montres portées ensemble le plus souvent, sur la période.",
                        12.5f, TEXT2, false));
                spacer(duoCard, 8);
                Map<String, Integer> pairCounts = new HashMap<>();
                Map<String, Watch[]> pairWatches = new HashMap<>();
                for (List<Watch> dayList : watchesByDay.values()) {
                    for (int i = 0; i < dayList.size(); i++) {
                        for (int j = i + 1; j < dayList.size(); j++) {
                            Watch a = dayList.get(i), b = dayList.get(j);
                            String key = a.id.compareTo(b.id) < 0
                                    ? a.id + "|" + b.id : b.id + "|" + a.id;
                            pairCounts.merge(key, 1, Integer::sum);
                            pairWatches.put(key, new Watch[]{a, b});
                        }
                    }
                }
                if (pairCounts.isEmpty()) {
                    duoCard.addView(text("Aucun jour à deux montres sur la période.",
                            13, TEXT2, false));
                } else {
                    List<Map.Entry<String, Integer>> pairs =
                            new ArrayList<>(pairCounts.entrySet());
                    pairs.sort((x, y) -> Integer.compare(y.getValue(), x.getValue()));
                    int bestPair = pairs.get(0).getValue();
                    int shownPairs = 0;
                    for (Map.Entry<String, Integer> pe : pairs) {
                        if (pe.getValue() != bestPair || shownPairs >= 5) break;
                        shownPairs++;
                        Watch[] ab = pairWatches.get(pe.getKey());
                        // Une seule ligne de texte qui se replie dans la carte, comme
                        // les autres stats. L'ancien LinearLayout horizontal mesurait
                        // les noms longs sans largeur bornée : le dernier enfant était
                        // écrasé, la ligne devenait immense et le texte centré
                        // verticalement tombait hors de l'écran (carte vide en 1.6.1).
                        TextView line = duoLine(ab[0], ab[1],
                                " — " + pe.getValue() + " jour(s) ensemble",
                                shownPairs == 1 ? GOLD : TEXT);
                        duoCard.addView(line, matchWrap());
                        spacer(duoCard, 5);
                    }
                    int tieCount = 0;
                    for (Map.Entry<String, Integer> pe : pairs)
                        if (pe.getValue() == bestPair) tieCount++;
                    if (tieCount > 5) {
                        duoCard.addView(text("Égalité entre " + tieCount + " duos.",
                                12.5f, TEXT2, false));
                    }
                }
                statCards.put("duo", duoCard);
            }
            List<String> seen = new ArrayList<>();
            for (String key : uiPrefs.getString("statOrder",
                    "movement,size,rotation,cost,box,tag,dust,streak,duo").split(",")) {
                View c = statCards.get(key.trim());
                if (c != null && statShown(key.trim()) && !seen.contains(key.trim())) {
                    seen.add(key.trim());
                    page.addView(c, matchWrap()); spacer(page, 12);
                }
            }
            for (Map.Entry<String, View> e : statCards.entrySet()) {
                if (!seen.contains(e.getKey()) && statShown(e.getKey())) {
                    page.addView(e.getValue(), matchWrap()); spacer(page, 12);
                }
            }
        }

        // Oubliée + coût par porté (toujours visibles)
        Watch forgotten = null;
        long forgottenDays = -1;
        for (Watch w : store.watches) {
            if (!w.countsInWearStats()) continue;
            LocalDate last = store.lastWorn(w.id);
            long days = last == null ? Long.MAX_VALUE / 2
                    : ChronoUnit.DAYS.between(last, LocalDate.now());
            if (days > forgottenDays) { forgottenDays = days; forgotten = w; }
        }


        // Périodes sticky : dès que la barre en ligne atteint le haut de
        // l'écran, sa copie reste fixe en haut (sous la zone système, à
        // gauche de la roue crantée) pour changer de période sans remonter.
        // Fond thème opaque, aucun saut de mise en page (surcouche).
        ScrollView sv = scroll(page);
        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout stickyPeriod = buildStatsPeriodBar();
        stickyPeriod.setElevation(dp(6));
        stickyPeriod.setVisibility(View.GONE);
        FrameLayout.LayoutParams stickyLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP);
        stickyLp.setMargins(dp(16), insetTop + dp(8), dp(16) + dp(52), 0);
        wrap.addView(stickyPeriod, stickyLp);
        Runnable updateSticky = () -> {
            int[] loc = new int[2];
            period.getLocationOnScreen(loc);
            int[] rootLoc = new int[2];
            wrap.getLocationOnScreen(rootLoc);
            int dist = loc[1] - rootLoc[1] - (insetTop + dp(8));
            float zone = Math.max(dp(90), wrap.getHeight() * 0.15f);
            float prog = Math.max(0f, Math.min(1f, 1f - dist / zone));
            period.setPivotX(0f);
            float ratio = period.getWidth() > 0
                    ? (float) (period.getWidth() - dp(52)) / period.getWidth() : 0.86f;
            period.setScaleX(1f - (1f - ratio) * prog);
            stickyPeriod.setVisibility(dist < 0 ? View.VISIBLE : View.GONE);
            period.setVisibility(dist < 0 ? View.INVISIBLE : View.VISIBLE);
        };
        sv.getViewTreeObserver().addOnScrollChangedListener(updateSticky::run);
        wrap.post(updateSticky);
        return wrap;
    }

    private String powerReserveLabel(Watch w) {
        String v = w.powerReserve.trim();
        if (v.isEmpty()) return "—";
        return v.toLowerCase(loc()).contains("h") ? v : v + " h";
    }

    /** Jours pondérés, une décimale, sans décimale inutile. */
    private String fmtDays(double n) {
        double r = Math.round(n * 10) / 10.0;
        if (r == Math.floor(r)) return String.valueOf((int) r);
        return String.format(loc(), "%.1f", r);
    }

    private String pct(double n, double total) {
        return total == 0 ? "0 %" : Math.round(n * 100.0 / total) + " %";
    }

    private View segmentBar(double mech, double quartz, double unknown, double total) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE2, BORDER, 12));
        bar.setClipToOutline(true);
        addSegment(bar, mech, GOLD, contrastOn(GOLD), "Mécanique " + pct(mech, total));
        int quartzCol = blend(GOLD, BG, 0.38f);
        addSegment(bar, quartz, quartzCol, contrastOn(quartzCol), "Quartz " + pct(quartz, total));
        int unknownCol = blend(TEXT2, BG, 0.25f);
        addSegment(bar, unknown, unknownCol, contrastOn(unknownCol), pct(unknown, total));
        if (total == 0) addSegment(bar, 1, SURFACE2, TEXT2, "—");
        return bar;
    }

    private void addSegment(LinearLayout bar, double weight, int bg, int fg, String label) {
        if (weight <= 0) return;
        TextView tv = text(label, 12, fg, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundColor(bg);
        tv.setPadding(dp(4), dp(9), dp(4), dp(9));
        tv.setSingleLine(true);
        bar.addView(tv, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, (float) weight));
    }

    private View sizeBar(String label, double n, double total) {
        LinearLayout wrap = column();
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.addView(text(label, 13, TEXT, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        line.addView(text(pct(n, total) + " · " + fmtDays(n), 12.5f, TEXT2, false));
        wrap.addView(line, matchWrap());
        LinearLayout track = new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackground(rounded(SURFACE2, 0, 999));
        track.setClipToOutline(true);
        if (n > 0) {
            View fill = new View(this);
            fill.setBackgroundColor(GOLD);
            track.addView(fill, new LinearLayout.LayoutParams(0, dp(9), (float) n));
        }
        if (total - n > 0) {
            View rest = new View(this);
            track.addView(rest, new LinearLayout.LayoutParams(0, dp(9), (float) (total - n)));
        }
        wrap.addView(track, matchWrap());
        spacer(wrap, 10);
        return wrap;
    }

    // ---------- Écran Réglages ----------

    private String validTime(String raw, String fallback) {
        try {
            String[] parts = raw.trim().split(":");
            int h = Integer.parseInt(parts[0]);
            int m = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            if (h < 0 || h > 23 || m < 0 || m > 59) return fallback;
            return String.format(Locale.ROOT, "%02d:%02d", h, m);
        } catch (Exception e) { return fallback; }
    }

    private void chooseTagWeekday(TagDef tag) {
        String[] options = {"Sans rappel", "Lundi", "Mardi", "Mercredi", "Jeudi",
                "Vendredi", "Samedi", "Dimanche", "Supprimer le tag"};
        new Dlg().setTitle("#" + tag.name + " · jour de rappel")
                .setItems(options, (d, which) -> {
                    if (which == options.length - 1) {
                        store.tagBank.remove(tag);
                        for (Watch w : store.watches) w.tags.remove(tag.name);
                        for (WearDay day : store.wear.values()) {
                            for (WearEntry e : day.entries) e.tags.remove(tag.name);
                        }
                        store.save(); show("reglages");
                    } else if (which == 0) {
                        tag.weekday = 0; store.save(); show("reglages");
                    } else {
                        tag.weekday = which;
                        new Dlg().setTitle("#" + tag.name + " · rappel programmé")
                                .setItems(new String[]{"Matin · " + reminderMorningTime,
                                        "Soir · " + reminderEveningTime}, (d2, which2) -> {
                                    tag.moment = which2 == 1 ? 2 : 1;
                                    store.save(); show("reglages");
                                }).show();
                    }
                }).show();
    }


    // ---------- Précision longue durée ----------

    private double driftPerDay(AccuracyPoint a, AccuracyPoint b) {
        double realDays = (b.realMillis - a.realMillis) / 86400000.0;
        if (realDays <= 0) return 0;
        double watchSeconds = (b.watchMillis - a.watchMillis) / 1000.0;
        double realSeconds = (b.realMillis - a.realMillis) / 1000.0;
        return (watchSeconds - realSeconds) / realDays;
    }

    private String fmtDrift(double d) {
        return String.format(loc(), "%+.1f s / jour", d);
    }

    private String accuracySummary(Watch w) {
        List<AccuracyPoint> pts = store.pointsFor(w.id, store.currentSeries(w.id));
        if (pts.size() < 2) return pts.isEmpty() ? "aucune mesure" : "1 point, à vérifier";
        return fmtDrift(driftPerDay(pts.get(0), pts.get(pts.size() - 1)));
    }


    private final android.os.Handler clockHandler = new android.os.Handler(
            android.os.Looper.getMainLooper());
    private Runnable clockRunnable;

    private String fmtDuration(long millis) {
        long min = Math.max(0, millis / 60000);
        return (min / 60) + " h " + String.format(Locale.ROOT, "%02d", min % 60);
    }

    private void buildReserve(LinearLayout page) {
        LinearLayout form = card(SURFACE, BORDER);
        form.addView(text("Test de réserve de marche", 16, TEXT, true));
        form.addView(text("Montre remontée à fond : TOP départ, ou saisis jour et heure. "
                + "Quand elle s’arrête, TOP arrêt sur le test en cours.", 12.5f, TEXT2, false));
        spacer(form, 10);
        List<String> names = new ArrayList<>();
        for (Watch w : store.watches) names.add(w.title());
        if (names.isEmpty()) names.add("Aucune montre");
        Spinner watchSpinner = spinner(form, "Montre concernée",
                names.toArray(new String[0]), names.get(0));
        EditText dateInput = field(form, "resDate", "Jour de départ (JJ/MM/AAAA)",
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), false, false);
        EditText timeInput = field(form, "resTime", "Heure de départ (HH:MM)",
                java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), false, false);
        Button top = button("TOP départ, remontée à fond", true);
        top.setPadding(dp(20), dp(20), dp(20), dp(20));
        top.setOnClickListener(v -> {
            int idx = watchSpinner.getSelectedItemPosition();
            if (idx < 0 || idx >= store.watches.size()) return;
            ReserveTest t = new ReserveTest();
            t.watchId = store.watches.get(idx).id;
            t.startMillis = System.currentTimeMillis();
            store.reserveTests.add(t); store.save();
            toast("Décompte lancé pour " + store.watches.get(idx).title());
            show("precision");
        });
        form.addView(top, matchWrap());
        spacer(form, 8);
        Button manual = button("Départ à l’heure saisie", false);
        manual.setOnClickListener(v -> {
            int idx = watchSpinner.getSelectedItemPosition();
            LocalDate date = parseDateFr(dateInput.getText().toString());
            String[] parts = timeInput.getText().toString().trim().split(":");
            if (idx < 0 || idx >= store.watches.size() || date == null || parts.length < 2) {
                toast("Jour ou heure illisible"); return;
            }
            try {
                ReserveTest t = new ReserveTest();
                t.watchId = store.watches.get(idx).id;
                t.startMillis = date.atTime(Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1])).atZone(java.time.ZoneId.systemDefault())
                        .toInstant().toEpochMilli();
                store.reserveTests.add(t); store.save(); show("precision");
            } catch (Exception e) { toast("Heure illisible, format HH:MM"); }
        });
        form.addView(manual, matchWrap());
        page.addView(form, matchWrap());
        spacer(page, 12);

        LinearLayout list = card(SURFACE, BORDER);
        list.addView(text("Tests en cours et historique", 16, TEXT, true));
        spacer(list, 6);
        if (store.reserveTests.isEmpty()) {
            list.addView(text("Aucun test pour l’instant.", 13, TEXT2, false));
        }
        List<ReserveTest> sorted = new ArrayList<>(store.reserveTests);
        sorted.sort((a, b) -> Long.compare(b.startMillis, a.startMillis));
        for (ReserveTest t : sorted) {
            Watch w = store.byId(t.watchId);
            if (w == null) continue;
            boolean open = t.stopMillis == 0;
            long dur = (open ? System.currentTimeMillis() : t.stopMillis) - t.startMillis;
            String announced = w.powerReserve.trim();
            String line = w.title() + " — " + (open ? "en cours, " : "")
                    + fmtDuration(dur)
                    + (announced.isEmpty() ? "" : " · annoncée " + announced + " h");
            TextView tv = statLine("", w.title(), line.substring(w.title().length()),
                    14, open ? GOLD : TEXT);
            list.addView(tv, matchWrap());
            list.addView(text("Départ " + java.time.Instant.ofEpochMilli(t.startMillis)
                    .atZone(java.time.ZoneId.systemDefault()).format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    + (open ? "" : " · arrêt " + java.time.Instant.ofEpochMilli(t.stopMillis)
                    .atZone(java.time.ZoneId.systemDefault()).format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))), 12, TEXT2, false));
            if (open) {
                Button stop = button("TOP arrêt, elle s’est arrêtée", true);
                stop.setOnClickListener(v -> {
                    t.stopMillis = System.currentTimeMillis(); store.save();
                    toast("Réserve mesurée : " + fmtDuration(t.stopMillis - t.startMillis));
                    show("precision");
                });
                list.addView(stop, matchWrap());
            }
            spacer(list, 8);
        }
        page.addView(list, matchWrap());
    }

    /** Bandeau Mesures Accuracy / Power reserve, même design que les
     *  périodes Stats : pilule unique, sélection accentuée. En ligne et
     *  en copie sticky. */
    private LinearLayout mesuresModeBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(rounded(SURFACE, BORDER, 999));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        String[] modes = {"Précision", "Réserve de marche"};
        for (int i = 0; i < 2; i++) {
            final int mode = i;
            boolean on = mesuresMode == i;
            TextView chip = text(modes[i], 13, on ? GOLD_DARK : TEXT2, on);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(0, dp(8), 0, dp(8));
            if (on) chip.setBackground(rounded(GOLD, 0, 999));
            chip.setOnClickListener(v -> { mesuresMode = mode; show("precision"); });
            bar.addView(chip, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return bar;
    }

    private View buildPrecisionHub() {
        LinearLayout page = column();
        tabHeader(page, "Mesures", "Précision et réserve de marche");
        spacer(page, 8);
        LinearLayout modeBar = mesuresModeBar();
        page.addView(modeBar, matchWrap());
        spacer(page, 12);
        if (mesuresMode == 1) {
            buildReserve(page);
            return stickyWrap(page, modeBar, mesuresModeBar());
        }
        LinearLayout clockCard = card(HERO, GOLD);
        clockCard.addView(text("Heure réelle", 13, TEXT2, true));
        TextView clock = text("", 42, TEXT, true);
        clock.setGravity(Gravity.CENTER);
        clockCard.addView(clock, matchWrap());
        clockCard.addView(text("Pour régler ta montre à la seconde, ici même.",
                12.5f, TEXT2, false));
        page.addView(clockCard, matchWrap());
        spacer(page, 12);
        if (clockRunnable != null) clockHandler.removeCallbacks(clockRunnable);
        clockRunnable = new Runnable() {
            @Override public void run() {
                if (!screen.equals("precision")) return;
                clock.setText(java.time.LocalTime.now().format(
                        DateTimeFormatter.ofPattern("HH:mm:ss")));
                clockHandler.postDelayed(this, 200);
            }
        };
        clockHandler.post(clockRunnable);

        LinearLayout form = card(SURFACE, BORDER);
        form.addView(text("Nouveau point TOP", 16, TEXT, true));
        form.addView(text("Choisis la montre, inscris l’heure qu’elle va afficher, "
                + "puis tape TOP au passage exact. La mesure ira dans ses stats.",
                12.5f, TEXT2, false));
        spacer(form, 10);
        form.addView(text("Montre concernée", 12, GOLD, true));
        Spinner watchSpinner = new Spinner(this);
        List<String> names = new ArrayList<>();
        for (Watch w : store.watches) names.add(w.title());
        if (names.isEmpty()) names.add("Aucune montre");
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, names) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setTextColor(TEXT);
                tv.setTypeface(appTypeface(false));
                return tv;
            }
            @Override public View getDropDownView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(pos, convert, parent);
                tv.setTextColor(TEXT);
                tv.setTypeface(appTypeface(false));
                tv.setBackgroundColor(SURFACE);
                tv.setPadding(dp(14), dp(12), dp(14), dp(12));
                return tv;
            }
        };
        watchSpinner.setAdapter(adapter);
        watchSpinner.setBackground(rounded(SURFACE2, BORDER, 14));
        watchSpinner.setPopupBackgroundDrawable(rounded(SURFACE, BORDER, 16));
        watchSpinner.setPadding(dp(8), dp(8), dp(8), dp(8));
        for (int i = 0; i < store.watches.size(); i++) {
            if (store.watches.get(i).id.equals(selectedWatchId)) watchSpinner.setSelection(i);
        }
        form.addView(watchSpinner, matchWrap());
        spacer(form, 10);
        form.addView(text("Date affichée (JJ/MM/AAAA)", 12, GOLD, true));
        EditText dateInput = new EditText(this);
        dateInput.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateInput.setTextColor(TEXT);
        dateInput.setTypeface(appTypeface(false));
        dateInput.setBackground(rounded(SURFACE2, BORDER, 12));
        dateInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        dateInput.setSingleLine(true);
        form.addView(dateInput, matchWrap());
        spacer(form, 10);
        form.addView(text("Heure affichée par la montre (HH:MM:SS)", 12, GOLD, true));
        EditText timeInput = new EditText(this);
        java.time.LocalTime next = java.time.LocalTime.now().plusMinutes(2)
                .withSecond(0).withNano(0);
        timeInput.setText(String.format(Locale.ROOT, "%02d:%02d:00",
                next.getHour(), next.getMinute()));
        timeInput.setTextColor(TEXT);
        timeInput.setTypeface(appTypeface(false));
        timeInput.setTextSize(20 * zoom());
        timeInput.setGravity(Gravity.CENTER);
        timeInput.setBackground(rounded(SURFACE2, BORDER, 12));
        timeInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        timeInput.setSingleLine(true);
        form.addView(timeInput, matchWrap());
        spacer(form, 10);
        form.addView(text("Note (portée, repos cadran en haut…)", 12, GOLD, true));
        EditText noteInput = new EditText(this);
        noteInput.setTextColor(TEXT);
        noteInput.setHintTextColor(TEXT2);
        noteInput.setTypeface(appTypeface(false));
        noteInput.setBackground(rounded(SURFACE2, BORDER, 12));
        noteInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        noteInput.setSingleLine(true);
        form.addView(noteInput, matchWrap());
        spacer(form, 14);
        Button top = button("TOP", true);
        top.setTextSize(24 * zoom());
        top.setPadding(dp(20), dp(26), dp(20), dp(26));
        top.setOnClickListener(v -> {
            long realNow = System.currentTimeMillis();
            int idx = watchSpinner.getSelectedItemPosition();
            if (idx < 0 || idx >= store.watches.size()) {
                toast("Ajoute d’abord une montre au tiroir");
                return;
            }
            Watch w = store.watches.get(idx);
            LocalDate date = parseDateFr(dateInput.getText().toString());
            if (date == null) { toast("Date illisible, format JJ/MM/AAAA"); return; }
            String[] parts = timeInput.getText().toString().trim().split(":");
            try {
                int h = Integer.parseInt(parts[0]);
                int m = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
                int sec = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
                if (h < 0 || h > 23 || m < 0 || m > 59 || sec < 0 || sec > 59) {
                    toast("Heure illisible, format HH:MM:SS");
                    return;
                }
                AccuracyPoint pt = new AccuracyPoint();
                pt.watchId = w.id;
                pt.seriesId = store.currentSeries(w.id);
                pt.realMillis = realNow;
                pt.watchMillis = date.atTime(h, m, sec)
                        .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                pt.note = noteInput.getText().toString().trim();
                store.accuracyPoints.add(pt);
                store.save();
                selectedWatchId = w.id;
                toast("Point enregistré pour " + w.title());
                show("precisionDetail");
            } catch (Exception e) {
                toast("Heure illisible, format HH:MM:SS");
            }
        });
        form.addView(top, matchWrap());
        page.addView(form, matchWrap());
        spacer(page, 12);

        LinearLayout list = card(SURFACE, BORDER);
        list.addView(text("Par montre", 16, TEXT, true));
        spacer(list, 6);
        if (store.watches.isEmpty()) {
            list.addView(text("Aucune montre au tiroir.", 13, TEXT2, false));
        }
        for (Watch w : store.watches) {
            Button row = button(w.title() + " · " + accuracySummary(w), false);
            row.setOnClickListener(v -> {
                selectedWatchId = w.id;
                show("precisionDetail");
            });
            list.addView(row, matchWrap());
            spacer(list, 6);
        }
        page.addView(list, matchWrap());
        return stickyWrap(page, modeBar, mesuresModeBar());
    }

    private View buildPrecision() {
        Watch w = store.byId(selectedWatchId);
        if (w == null) return buildDrawer();
        LinearLayout page = column();
        TextView back = text("‹  Précision", 14, GOLD, true);
        back.setOnClickListener(v -> show("precisionDetail"));
        page.addView(back);
        spacer(page, 10);
        page.addView(kicker("Précision longue durée"));
        page.addView(title(w.title()));
        page.addView(text("Inscris l’heure que la montre va afficher, puis tape TOP "
                + "au moment exact où elle l’affiche. Le temps écoulé entre les points "
                + "est calculé automatiquement.", 13, TEXT2, false));
        spacer(page, 14);

        String series = store.currentSeries(w.id);
        List<AccuracyPoint> pts = store.pointsFor(w.id, series);
        if (pts.size() >= 2) {
            LinearLayout result = card(HERO, GOLD);
            result.addView(text("Dérive de la série", 15, TEXT, true));
            result.addView(text(fmtDrift(driftPerDay(pts.get(0), pts.get(pts.size() - 1))),
                    26, GOLD, true));
            double days = (pts.get(pts.size() - 1).realMillis - pts.get(0).realMillis)
                    / 86400000.0;
            result.addView(text(String.format(loc(),
                    "Sur %.2f jour(s), %d point(s). Dernier intervalle : %s.",
                    days, pts.size(),
                    fmtDrift(driftPerDay(pts.get(pts.size() - 2), pts.get(pts.size() - 1)))),
                    12.5f, TEXT2, false));
            page.addView(result, matchWrap());
            spacer(page, 12);
        } else if (pts.size() == 1) {
            LinearLayout waiting = card(SURFACE, BORDER);
            waiting.addView(text("Point de départ enregistré", 15, TEXT, true));
            waiting.addView(text("Reviens dans un jour ou plus, inscris l’heure affichée "
                    + "et tape TOP au passage exact.", 13, TEXT2, false));
            page.addView(waiting, matchWrap());
            spacer(page, 12);
        }

        LinearLayout form = card(SURFACE, BORDER);
        form.addView(text(pts.isEmpty() ? "Nouveau point de départ" : "Nouveau point",
                16, TEXT, true));
        spacer(form, 8);
        form.addView(text("Date affichée (JJ/MM/AAAA)", 12, GOLD, true));
        EditText dateInput = new EditText(this);
        dateInput.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateInput.setTextColor(TEXT);
        dateInput.setTypeface(appTypeface(false));
        dateInput.setBackground(rounded(SURFACE2, BORDER, 12));
        dateInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        dateInput.setSingleLine(true);
        form.addView(dateInput, matchWrap());
        spacer(form, 10);
        form.addView(text("Heure affichée par la montre (HH:MM:SS)", 12, GOLD, true));
        EditText timeInput = new EditText(this);
        java.time.LocalTime next = java.time.LocalTime.now().plusMinutes(2)
                .withSecond(0).withNano(0);
        timeInput.setText(String.format(Locale.ROOT, "%02d:%02d:00",
                next.getHour(), next.getMinute()));
        timeInput.setTextColor(TEXT);
        timeInput.setTypeface(appTypeface(false));
        timeInput.setTextSize(20 * zoom());
        timeInput.setGravity(Gravity.CENTER);
        timeInput.setBackground(rounded(SURFACE2, BORDER, 12));
        timeInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        timeInput.setSingleLine(true);
        form.addView(timeInput, matchWrap());
        spacer(form, 10);
        form.addView(text("Note (portée, repos cadran en haut…)", 12, GOLD, true));
        EditText noteInput = new EditText(this);
        noteInput.setTextColor(TEXT);
        noteInput.setHintTextColor(TEXT2);
        noteInput.setTypeface(appTypeface(false));
        noteInput.setBackground(rounded(SURFACE2, BORDER, 12));
        noteInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        noteInput.setSingleLine(true);
        form.addView(noteInput, matchWrap());
        spacer(form, 14);
        Button top = button("TOP", true);
        top.setTextSize(24 * zoom());
        top.setPadding(dp(20), dp(26), dp(20), dp(26));
        top.setOnClickListener(v -> {
            long realNow = System.currentTimeMillis();
            LocalDate date = parseDateFr(dateInput.getText().toString());
            if (date == null) { toast("Date illisible, format JJ/MM/AAAA"); return; }
            String[] parts = timeInput.getText().toString().trim().split(":");
            try {
                int h = Integer.parseInt(parts[0]);
                int m = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
                int sec = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
                if (h < 0 || h > 23 || m < 0 || m > 59 || sec < 0 || sec > 59) {
                    toast("Heure illisible, format HH:MM:SS");
                    return;
                }
                AccuracyPoint pt = new AccuracyPoint();
                pt.watchId = w.id;
                pt.seriesId = store.currentSeries(w.id);
                pt.realMillis = realNow;
                pt.watchMillis = date.atTime(h, m, sec)
                        .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                pt.note = noteInput.getText().toString().trim();
                store.accuracyPoints.add(pt);
                store.save();
                toast("Point enregistré");
                show("precisionDetail");
            } catch (Exception e) {
                toast("Heure illisible, format HH:MM:SS");
            }
        });
        form.addView(top, matchWrap());
        page.addView(form, matchWrap());
        spacer(page, 12);

        if (!pts.isEmpty()) {
            LinearLayout history = card(SURFACE, BORDER);
            history.addView(text("Points de la série", 16, TEXT, true));
            spacer(history, 6);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm:ss", loc());
            for (int i = 0; i < pts.size(); i++) {
                AccuracyPoint pt = pts.get(i);
                java.time.LocalDateTime watchTime = java.time.LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(pt.watchMillis),
                        java.time.ZoneId.systemDefault());
                double offset = (pt.watchMillis - pt.realMillis) / 1000.0;
                String line = (i + 1) + ". Montre " + watchTime.format(fmt)
                        + " · écart " + String.format(loc(), "%+.1f s", offset)
                        + (pt.note.isEmpty() ? "" : " · " + pt.note);
                if (i > 0) {
                    line += " · " + fmtDrift(driftPerDay(pts.get(i - 1), pt));
                }
                history.addView(text(line, 13, TEXT, false));
                spacer(history, 5);
            }
            spacer(history, 6);
            Button undo = button("Supprimer le dernier point", false);
            undo.setOnClickListener(v -> {
                store.accuracyPoints.remove(pts.get(pts.size() - 1));
                store.save();
                show("precisionDetail");
            });
            history.addView(undo, matchWrap());
            spacer(history, 8);
            Button newSeries = button("Remise à l’heure · nouvelle série", false);
            newSeries.setOnClickListener(v -> new Dlg()
                    .setTitle("Nouvelle série ?")
                    .setMessage("Les points actuels restent dans l’historique. "
                            + "Le prochain point repartira d’une série neuve.")
                    .setNegativeButton("Annuler", null)
                    .setPositiveButton("Nouvelle série", (d, which) -> {
                        store.newAccuracySeries(w.id);
                        store.save();
                        show("precisionDetail");
                    }).show());
            history.addView(newSeries, matchWrap());
            page.addView(history, matchWrap());
            spacer(page, 12);
        }

        List<AccuracyPoint> all = store.pointsFor(w.id, null);
        if (all.size() > pts.size()) {
            page.addView(text("Séries précédentes : " + (all.size() - pts.size())
                    + " point(s) conservé(s) dans l’historique et l’export.",
                    12.5f, TEXT2, false));
        }
        return scroll(page);
    }

    private View buildSettings() {
        LinearLayout page = column();
        page.addView(kicker("Watch Drawer"));
        page.addView(title("Réglages"));
        spacer(page, 12);

        LinearLayout profile = card(SURFACE, BORDER);
        profile.addView(text("Profil", 16, TEXT, true));
        spacer(profile, 8);
        profile.addView(text("Nom d’utilisateur", 14, TEXT, true));
        profile.addView(text("Pour le Bonjour, Bonsoir ou Bonne nuit de l’accueil. Vide = salutation seule.",
                12.5f, TEXT2, false));
        spacer(profile, 6);
        EditText nameInput = new EditText(this);
        nameInput.setText(userName);
        nameInput.setHint(tr("Ton prénom ou pseudo"));
        nameInput.setTextColor(TEXT);
        nameInput.setHintTextColor(TEXT2);
        nameInput.setTypeface(appTypeface(false));
        nameInput.setBackground(rounded(SURFACE2, BORDER, 12));
        nameInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        nameInput.setSingleLine(true);
        profile.addView(nameInput, matchWrap());
        spacer(profile, 8);
        Button saveName = button("Enregistrer le nom", true);
        saveName.setOnClickListener(v -> {
            userName = nameInput.getText().toString().trim();
            saveAppearance();
            toast("Nom enregistré");
            show("reglages");
        });
        profile.addView(saveName, matchWrap());
        page.addView(profile, matchWrap());
        spacer(page, 10);

        LinearLayout tagsCard = card(SURFACE, BORDER);
        tagsCard.addView(text("Tags et rappels", 16, TEXT, true));
        tagsCard.addView(text("Banque de hashtags : #titanium, #solaire, #lume… "
                + "Touche un tag pour lui donner un jour de rappel, ex. Titanium Tuesday. "
                + "Rappel local sur l’accueil, aucune notification.",
                12.5f, TEXT2, false));
        spacer(tagsCard, 8);
        if (store.tagBank.isEmpty()) {
            tagsCard.addView(text("Aucun tag pour l’instant. Ajoute-en un ci-dessous, "
                    + "ou depuis la fiche d’une montre.", 13, GOLD, false));
            spacer(tagsCard, 6);
        }
        String[] dayNames = {"", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        int chipChars = 0;
        for (TagDef t : new ArrayList<>(store.tagBank)) {
            String label = "#" + t.name + (t.weekday > 0
                    ? " · " + dayNames[t.weekday].substring(0, 3) + ". "
                    + (t.moment == 2 ? "soir" : "matin") : "");
            if (chipChars > 0 && chipChars + label.length() > 34) {
                tagsCard.addView(chipRow, matchWrap());
                spacer(tagsCard, 6);
                chipRow = new LinearLayout(this);
                chipRow.setOrientation(LinearLayout.HORIZONTAL);
                chipChars = 0;
            }
            TextView chip = text(label, 12.5f, t.weekday > 0 ? GOLD_DARK : TEXT, t.weekday > 0);
            chip.setPadding(dp(10), dp(7), dp(10), dp(7));
            chip.setBackground(rounded(t.weekday > 0 ? GOLD : SURFACE2, BORDER, 999));
            chip.setOnClickListener(v -> chooseTagWeekday(t));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0, 0, dp(6), 0);
            chipRow.addView(chip, clp);
            chipChars += label.length() + 2;
        }
        if (chipChars > 0) { tagsCard.addView(chipRow, matchWrap()); spacer(tagsCard, 6); }
        EditText newTagInput = new EditText(this);
        newTagInput.setHint(tr("Nouveaux tags, ex. TitaniumTuesday;lume"));
        newTagInput.setTextColor(TEXT);
        newTagInput.setHintTextColor(TEXT2);
        newTagInput.setTypeface(appTypeface(false));
        newTagInput.setBackground(rounded(SURFACE2, BORDER, 12));
        newTagInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        newTagInput.setSingleLine(true);
        tagsCard.addView(newTagInput, matchWrap());
        spacer(tagsCard, 8);
        Button addTag = button("Ajouter le tag", true);
        addTag.setOnClickListener(v -> {
            boolean any = false;
            for (String raw : newTagInput.getText().toString().split("[;,]")) {
                if (!store.ensureTag(raw).isEmpty()) any = true;
            }
            if (!any) { toast("Écris un tag d’abord"); return; }
            store.save();
            show("reglages");
        });
        tagsCard.addView(addTag, matchWrap());
        spacer(tagsCard, 12);
        tagsCard.addView(text("Rappel du matin", 14, TEXT, true));
        tagsCard.addView(segmented(new String[]{"Activé", "Désactivé"},
                reminderMorningOn ? 0 : 1, idx -> {
                    reminderMorningOn = idx == 0;
                    saveAppearance();
                    show("reglages");
                }), matchWrap());
        spacer(tagsCard, 6);
        EditText morningTime = new EditText(this);
        morningTime.setText(reminderMorningTime);
        morningTime.setHint("08:00");
        morningTime.setTextColor(TEXT);
        morningTime.setHintTextColor(TEXT2);
        morningTime.setTypeface(appTypeface(false));
        morningTime.setBackground(rounded(SURFACE2, BORDER, 12));
        morningTime.setPadding(dp(12), dp(10), dp(12), dp(10));
        morningTime.setSingleLine(true);
        tagsCard.addView(morningTime, matchWrap());
        spacer(tagsCard, 10);
        tagsCard.addView(text("Rappel du soir", 14, TEXT, true));
        tagsCard.addView(segmented(new String[]{"Activé", "Désactivé"},
                reminderEveningOn ? 0 : 1, idx -> {
                    reminderEveningOn = idx == 0;
                    saveAppearance();
                    show("reglages");
                }), matchWrap());
        spacer(tagsCard, 6);
        EditText eveningTime = new EditText(this);
        eveningTime.setText(reminderEveningTime);
        eveningTime.setHint("20:00");
        eveningTime.setTextColor(TEXT);
        eveningTime.setHintTextColor(TEXT2);
        eveningTime.setTypeface(appTypeface(false));
        eveningTime.setBackground(rounded(SURFACE2, BORDER, 12));
        eveningTime.setPadding(dp(12), dp(10), dp(12), dp(10));
        eveningTime.setSingleLine(true);
        tagsCard.addView(eveningTime, matchWrap());
        spacer(tagsCard, 8);
        Button saveReminders = button("Enregistrer les heures", true);
        saveReminders.setOnClickListener(v -> {
            reminderMorningTime = validTime(morningTime.getText().toString(), "08:00");
            reminderEveningTime = validTime(eveningTime.getText().toString(), "20:00");
            saveAppearance();
            toast("Rappels enregistrés");
            show("reglages");
        });
        tagsCard.addView(saveReminders, matchWrap());
        long activeReminders = store.tagBank.stream().filter(t -> t.weekday > 0).count();
        accordion(page, "Tags et rappels", activeReminders + " rappel(s) · matin "
                + reminderMorningTime + " · soir " + reminderEveningTime, false, tagsCard);

        LinearLayout appearance = card(SURFACE, BORDER);
        appearance.addView(text("Apparence", 16, TEXT, true));
        spacer(appearance, 8);
        appearance.addView(text("Langue", 14, TEXT, true));
        spacer(appearance, 6);
        appearance.addView(segmented(new String[]{"Système", "Français", "English"},
                langMode, idx -> {
                    langMode = idx;
                    saveAppearance();
                    refreshAppearance();
                }), matchWrap());
        spacer(appearance, 8);
        appearance.addView(text("Thème", 14, TEXT, true));
        spacer(appearance, 6);
        int[] themeModes = {2, 0, 1};
        int themeActive = themeMode == 2 ? 0 : themeMode == 0 ? 1 : 2;
        appearance.addView(segmented(new String[]{"Système", "Sombre", "Clair"}, themeActive, idx -> {
            themeMode = themeModes[idx];
            saveAppearance();
            refreshAppearance();
        }), matchWrap());
        spacer(appearance, 12);
        appearance.addView(text("MATIÈRE", 11, GOLD, true));
        spacer(appearance, 6);
        appearance.addView(swatches(INK_OPTIONS, materialIndex, false, idx -> {
            materialIndex = idx;
            saveAppearance();
            refreshAppearance();
        }), matchWrap());
        appearance.addView(text("Fond en thème sombre, encre et cadres en thème clair.",
                12, TEXT2, false));
        spacer(appearance, 12);
        appearance.addView(text("PAPIER", 11, GOLD, true));
        spacer(appearance, 6);
        appearance.addView(segmented(new String[]{"Blanc naturel", "Coquille d’œuf"},
                paperIndex, idx -> {
                    paperIndex = idx;
                    saveAppearance();
                    refreshAppearance();
                }), matchWrap());
        appearance.addView(text("Fond en thème clair, secondaire en thème sombre.",
                12, TEXT2, false));
        spacer(appearance, 12);
        appearance.addView(text("POLICE", 11, GOLD, true));
        spacer(appearance, 6);
        appearance.addView(segmented(new String[]{"Inter", "Garamond", "Système"},
                fontMode, idx -> {
                    fontMode = idx;
                    saveAppearance();
                    refreshAppearance();
                }), matchWrap());
        spacer(appearance, 12);
        TextView zoomLabel = text("Zoom d’interface · " + zoomPct + " %", 14, TEXT, true);
        appearance.addView(zoomLabel);
        appearance.addView(text("Textes, cases et menu grandissent ensemble.",
                12.5f, TEXT2, false));
        SeekBar zoomBar = new SeekBar(this);
            zoomBar.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
            zoomBar.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));
            zoomBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(BORDER));
        zoomBar.setMax(6);              // 85, 90, …, 115 %
        zoomBar.setProgress((zoomPct - 85) / 5);
        zoomBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                zoomLabel.setText(tr("Zoom d’interface · " + (85 + progress * 5) + " %"));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                zoomPct = 85 + bar.getProgress() * 5;
                saveAppearance();
                refreshAppearance();
            }
        });
        appearance.addView(zoomBar, matchWrap());
        page.addView(appearance, matchWrap());
        spacer(page, 10);

        LinearLayout backup = card(SURFACE, BORDER);
        backup.addView(text("Sauvegarde", 16, TEXT, true));
        backup.addView(text("Exporte collection, journal, nom et tous tes réglages en un fichier JSON, photos exceptées. "
                + "Les liens vers photos et documents pointent vers ce téléphone : "
                + "sur un autre appareil, il faudra les relier.", 13, TEXT2, false));
        spacer(backup, 10);
        Button exportBtn = button("Exporter la sauvegarde", true);
        exportBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "watch-drawer-sauvegarde.json");
            startActivityForResult(intent, REQ_EXPORT);
        });
        backup.addView(exportBtn, matchWrap());
        spacer(backup, 8);
        Button importBtn = button("Importer une sauvegarde", false);
        importBtn.setOnClickListener(v -> new Dlg()
                .setTitle("Importer une sauvegarde ?")
                .setMessage("Elle remplacera la collection et le journal actuels de ce téléphone.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Choisir le fichier", (d, which) -> {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    startActivityForResult(intent, REQ_IMPORT);
                })
                .show());
        backup.addView(importBtn, matchWrap());
        spacer(backup, 12);
        backup.addView(text("Sauvegarde automatique", 14, TEXT, true));
        spacer(backup, 6);
        backup.addView(segmented(new String[]{"Quotidienne", "Hebdo", "Jamais"},
                uiPrefs.getInt("autoBackupMode", 2), idx -> {
                    uiPrefs.edit().putInt("autoBackupMode", idx)
                            .putLong("autoBackupLast", 0).apply();
                    maybeAutoBackup();
                    show("reglages");
                }), matchWrap());
        backup.addView(text("Exporte tes données en JSON. Tes photos ne sont pas "
                + "sauvegardées dans l’appli, pour la garder légère.", 12, TEXT2, false));
        page.addView(backup, matchWrap());
        spacer(page, 10);

        LinearLayout about = card(SURFACE, BORDER);
        about.setClickable(true);
        about.setOnClickListener(v -> showAbout());
        about.addView(text("À propos", 16, TEXT, true));
        about.addView(text("Watch Drawer 2.2.4 · Your collection, enhanced\n"
                + "Toucher pour rejouer l’animation et lire le manifesto.",
                13, TEXT2, false));
        page.addView(about, matchWrap());

        return scroll(page);
    }

    // ---------- Sélecteurs de fichiers (références, jamais de copie) ----------

    private void pickWatchPhoto(String watchId) {
        pendingWatchId = watchId;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_PHOTO_WATCH);
    }

    private void pickWatchDoc(String watchId) {
        pendingWatchId = watchId;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_DOC_WATCH);
    }

    private void pickDayPhoto(LocalDate date, String watchId) {
        pendingDay = date;
        pendingWatchId = watchId;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_PHOTO_DAY);
    }

    private void persistPermission(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
    }

    private String displayName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignored) { }
        return "";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        switch (requestCode) {
            case REQ_PHOTO_WATCH: {
                persistPermission(uri);
                if (editing != null && editing.id.equals(pendingWatchId)) {
                    editing.photoUri = uri.toString();
                    thumbCache.remove(uri.toString());
                    show("edition");
                }
                break;
            }
            case REQ_DOC_WATCH: {
                persistPermission(uri);
                Watch w = store.byId(pendingWatchId);
                if (w != null) {
                    w.docUri = uri.toString();
                    w.docName = displayName(uri);
                    store.save();
                    toast("Document lié, sans copie");
                    show("fiche");
                }
                break;
            }
            case REQ_PHOTO_DAY: {
                persistPermission(uri);
                if (pendingDay != null) {
                    WearDay d = store.day(pendingDay);
                    WearEntry en = d != null ? d.entry(pendingWatchId) : null;
                    if (en != null) {
                        en.photoUri = uri.toString();
                        store.save();
                        toast("Photo du jour liée, sans copie");
                    }
                    selectedDay = pendingDay;
                    show("jour");
                }
                break;
            }
            case REQ_EXPORT: {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    org.json.JSONObject root = store.toJson();
                    org.json.JSONObject settings = new org.json.JSONObject();
                    for (Map.Entry<String, ?> e : uiPrefs.getAll().entrySet()) {
                        settings.put(e.getKey(), e.getValue());
                    }
                    root.put("settings", settings);
                    out.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
                    toast("Sauvegarde exportée");
                } catch (Exception e) {
                    toast("Export impossible : " + e.getMessage());
                }
                break;
            }
            case REQ_FAMILY: {
                if (pendingFamily != null) {
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        pendingFamily.compress(Bitmap.CompressFormat.PNG, 100, out);
                        toast("Photo de famille enregistrée");
                    } catch (Exception e) {
                        toast("Photo de famille impossible : " + e.getMessage());
                    }
                    pendingFamily = null;
                }
                break;
            }
            case REQ_IMPORT: {
                try (InputStream in = getContentResolver().openInputStream(uri);
                     BufferedReader reader = new BufferedReader(
                             new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    org.json.JSONObject root = new JSONObject(sb.toString());
                    store.loadFromJson(root);
                    store.save();
                    org.json.JSONObject settings = root.optJSONObject("settings");
                    if (settings != null) {
                        SharedPreferences.Editor ed = uiPrefs.edit();
                        java.util.Iterator<String> keys = settings.keys();
                        while (keys.hasNext()) {
                            String k = keys.next();
                            Object v = settings.opt(k);
                            if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                            else if (v instanceof Float || v instanceof Double)
                                ed.putFloat(k, ((Number) v).floatValue());
                            else if (v instanceof Number) {
                                long lv = ((Number) v).longValue();
                                // autoBackupLast est un timestamp long : jamais tronqué.
                                if (k.equals("autoBackupLast")
                                        || lv > Integer.MAX_VALUE || lv < Integer.MIN_VALUE)
                                    ed.putLong(k, lv);
                                else ed.putInt(k, (int) lv);
                            }
                            else if (v != null) ed.putString(k, v.toString());
                        }
                        ed.apply();
                        loadAppearance();
                        applyPalette();
                        if (rootView != null) rootView.setBackgroundColor(BG);
                    }
                    thumbCache.evictAll();
                    syncWidgetToday();
                    toast("Sauvegarde importée : " + store.watches.size() + " montres");
                    show("tiroir");
                } catch (Exception e) {
                    toast("Import impossible : fichier illisible");
                }
                break;
            }
        }
    }
}
