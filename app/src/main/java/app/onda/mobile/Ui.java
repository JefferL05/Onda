package app.onda.mobile;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Onda design system, version 2 — "Corrente" (the current).
 *
 * One visual language for every surface: an abyssal ocean canvas, tiered
 * graphite surfaces, a cyan→violet aurora saved for things that matter
 * (now playing, the primary action, live state) and a strict type scale.
 *
 * Everything is drawn in code, so the app ships with no resource pipeline and
 * every interactive state (pressed, focused, selected, disabled) is coherent.
 */
public final class Ui {

    // ------------------------------------------------------------- palette: Electric Audio Flow
    public static final int BG          = 0xFF0E141C;  // surface base: #0e141c
    public static final int S0          = 0xFF090F16;  // surface-container-lowest: #090f16
    public static final int S1          = 0xFF161C24;  // surface-container-low: #161c24 (cards)
    public static final int S2          = 0xFF1A2028;  // surface-container: #1a2028 (raised / chips)
    public static final int S3          = 0xFF242A33;  // surface-container-high: #242a33
    public static final int S4          = 0xFF2F353E;  // surface-container-highest: #2f353e
    public static final int LINE        = 0x14FFFFFF;  // rgba(255,255,255,0.06) hairline
    public static final int LINE_STRONG = 0x24FFFFFF;

    public static final int TEXT        = 0xFFDDE3EE;  // on-surface: #dde3ee
    public static final int TEXT2       = 0xFFBBC9CF;  // on-surface-variant: #bbc9cf
    public static final int TEXT3       = 0xFF859399;  // outline: #859399

    public static final int CYAN        = 0xFF00D2FF;  // primary-container: #00d2ff (electric cyan)
    public static final int CYAN_LIGHT  = 0xFFA5E7FF;  // primary: #a5e7ff
    public static final int CYAN_DEEP   = 0xFF00566A;  // on-primary-container
    public static final int BLUE_ACCENT = 0xFF4E8EFF;  // secondary-container: #4e8eff (electric cobalt)
    public static final int BLUE_SOFT   = 0xFFAEC6FF;  // secondary: #aec6ff
    public static final int VIOLET      = 0xFF8B6BFF;  // accent
    public static final int VIOLET_SOFT = 0xFFC9BCFF;
    public static final int GREEN       = 0xFF38E0A0;  // offline / positive
    public static final int AMBER       = 0xFFF5B14C;  // downloading
    public static final int RED         = 0xFFFF7A7A;
    public static final int GLASS       = 0xE60E141C;

    // Genre accents (Explorar grid). Rock is lightened from #9B51E0 so the
    // icon keeps >= 4.5:1 contrast on the S2 card (5.5:1).
    public static final int GENRE_POP        = 0xFFFF3366;
    public static final int GENRE_HIP_HOP    = 0xFFFF9900;
    public static final int GENRE_ELECTRONIC = CYAN;
    public static final int GENRE_ROCK       = 0xFFB07FE8;
    public static final int GENRE_ACOUSTIC   = 0xFF27AE60;
    public static final int GENRE_MPB        = 0xFF2F80ED;

    // Legacy aliases kept for existing call sites.
    public static final int RAISED = S2, PANEL = S2, PANEL_HIGH = S3, PANEL_HIGHER = S3,
            PANEL_HIGHEST = S4, STROKE = LINE_STRONG, STROKE_SOFT = LINE, WHITE = TEXT,
            MUTED = TEXT2, MUTED_DIM = TEXT3, GREEN_DARK = CYAN_DEEP,
            VIOLET_CONTAINER = BLUE_ACCENT, VIOLET_LIGHT = BLUE_SOFT,
            OFFLINE = GREEN, DOWNLOADING = AMBER, DANGER = RED;

    public static final int WIDE_DP = 840;
    public static final int TOUCH = 48;

    /** Single lateral page margin (dp). Cards sit on it; their inner padding
     *  is what offsets covers, so cover edges line up across sections. */
    public static final int PAGE_MARGIN = 20;

    // Closed radius scale (dp): S inner art / small surfaces, M rows and
    // fields, L cards, XL hero art, PILL chips/badges/circles. No other
    // radius should appear at a call site.
    public static final int RADIUS_S = 12;
    public static final int RADIUS_M = 16;
    public static final int RADIUS_L = 20;
    public static final int RADIUS_XL = 24;
    public static final int RADIUS_PILL = 999;

    // Closed type scale (sp). Glyph sizes in circular buttons are icon
    // sizes, not type, and stay outside this scale.
    public static final int TEXT_DISPLAY = 30;
    public static final int TEXT_HEADLINE = 22;
    public static final int TEXT_SECTION = 17;
    public static final int TEXT_BODY = 14;
    public static final int TEXT_META = 12;
    public static final int TEXT_EYEBROW = 10;

    private Ui() {}

    private static float density = 1f;

    public static int dp(Context context, int value) {
        density = context.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
    private static int dpStatic(int value) { return Math.round(value * density); }

    // ------------------------------------------------------------ shapes
    public static GradientDrawable card() { return card(RADIUS_L); }

    public static GradientDrawable card(int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(S1);
        background.setCornerRadius(dpStatic(radiusDp));
        // LINE_STRONG (not the hairline) so cards separate from BG at a glance.
        background.setStroke(dpStatic(1), LINE_STRONG);
        return background;
    }

    public static GradientDrawable surface(Context context, int color, int radius, boolean focused) {
        return surface(context, color, radius, focused ? CYAN : LINE, focused ? 2 : 1);
    }

    /** Surface with the stronger card border, for rows/floating bars on BG. */
    public static GradientDrawable surfaceStrong(Context context, int color, int radius) {
        return surface(context, color, radius, LINE_STRONG, 1);
    }

    private static GradientDrawable surface(Context context, int color, int radius, int stroke, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radius));
        drawable.setStroke(dp(context, strokeDp), stroke);
        return drawable;
    }

    /** Borderless S3 placeholder block (skeleton bars, cover backing). */
    public static GradientDrawable placeholder(Context context, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(S3);
        drawable.setCornerRadius(dp(context, radius));
        return drawable;
    }

    // ------------------------------------------------------------ shimmer
    // Alpha-only skeleton pulse. State is keyed weakly by view (the cover
    // tag belongs to CoverCache), stops on detach and resumes on re-attach
    // only while still marked loading; stopShimmer clears the mark.
    private static final WeakHashMap<View, Boolean> SHIMMERING = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> SHIMMER_WATCHED = new WeakHashMap<>();

    public static void startShimmer(View view) {
        if (view == null) return;
        if (!SHIMMER_WATCHED.containsKey(view)) {
            SHIMMER_WATCHED.put(view, Boolean.TRUE);
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    if (SHIMMERING.containsKey(v)) runShimmer(v);
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    v.clearAnimation();
                    v.setAlpha(1f);
                }
            });
        }
        boolean already = SHIMMERING.containsKey(view);
        SHIMMERING.put(view, Boolean.TRUE);
        if (!already || view.getAnimation() == null) runShimmer(view);
    }

    private static void runShimmer(View view) {
        AlphaAnimation pulse = new AlphaAnimation(1f, 0.55f);
        pulse.setDuration(900);
        pulse.setRepeatMode(Animation.REVERSE);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        view.startAnimation(pulse);
    }

    public static void stopShimmer(View view) {
        if (view == null) return;
        SHIMMERING.remove(view);
        view.clearAnimation();
        view.setAlpha(1f);
    }

    /** The Onda signature: cyan→violet diagonal, used for the one true primary action. */
    public static GradientDrawable aurora(Context context, int radius) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{CYAN, VIOLET});
        drawable.setCornerRadius(dp(context, radius));
        return drawable;
    }

    public static GradientDrawable auroraSoft(Context context, int radius, int alpha) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{withAlpha(CYAN, alpha), withAlpha(VIOLET, alpha)});
        drawable.setCornerRadius(dp(context, radius));
        return drawable;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    // ------------------------------------------------- cover-derived backdrop
    /**
     * Dominant-ish cover colour by manual pixel sampling (no Palette
     * dependency): a coarse grid, weighted toward saturated pixels so a
     * colourful subject wins over a grey/white border. Returns 0 when there
     * is no usable bitmap, so callers can fall back to {@link #auroraBackdrop()}.
     */
    public static int dominantColor(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()
                || bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) return 0;
        int stepX = Math.max(1, bitmap.getWidth() / 24);
        int stepY = Math.max(1, bitmap.getHeight() / 24);
        double weight = 0, red = 0, green = 0, blue = 0;
        double plainWeight = 0, plainRed = 0, plainGreen = 0, plainBlue = 0;
        try {
        for (int y = stepY / 2; y < bitmap.getHeight(); y += stepY) {
            for (int x = stepX / 2; x < bitmap.getWidth(); x += stepX) {
                int pixel = bitmap.getPixel(x, y);
                if (Color.alpha(pixel) < 128) continue;
                int r = Color.red(pixel), g = Color.green(pixel), b = Color.blue(pixel);
                plainWeight += 1;
                plainRed += r; plainGreen += g; plainBlue += b;
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                // Skip near-black/near-white: they carry no hue worth tinting with.
                if (max < 24 || min > 232) continue;
                double saturation = max == 0 ? 0 : (max - min) / (double) max;
                double w = 0.35 + saturation;
                weight += w;
                red += r * w; green += g * w; blue += b * w;
            }
        }
        } catch (RuntimeException unreadable) {
            return 0; // e.g. a hardware bitmap: caller uses the aurora fallback.
        }
        if (weight > 0) {
            return Color.rgb((int) Math.round(red / weight),
                    (int) Math.round(green / weight), (int) Math.round(blue / weight));
        }
        if (plainWeight > 0) {
            return Color.rgb((int) Math.round(plainRed / plainWeight),
                    (int) Math.round(plainGreen / plainWeight),
                    (int) Math.round(plainBlue / plainWeight));
        }
        return 0;
    }

    private static double luminance(int color) {
        return 0.2126 * linear(Color.red(color))
                + 0.7152 * linear(Color.green(color))
                + 0.0722 * linear(Color.blue(color));
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= 0.03928 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    /**
     * Vertical cover tint → BG. The top stop is the cover colour pulled
     * toward BG and darkened until its relative luminance is at most 0.045,
     * which keeps TEXT, TEXT2 and the cyan eyebrow/badge above 4.5:1 on it;
     * everything below the midpoint is closer to BG still.
     */
    public static GradientDrawable coverGradient(int dominant) {
        int top = blend(BG, dominant, 0.45f);
        for (int i = 0; i < 6 && luminance(top) > 0.045; i++) {
            top = blend(top, BG, 0.30f);
        }
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, blend(top, BG, 0.55f), BG});
    }

    /** Darkened aurora fallback when no cover colour is available yet. */
    public static GradientDrawable auroraBackdrop() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{blend(BG, CYAN, 0.18f), blend(BG, VIOLET, 0.12f), BG});
    }

    // ------------------------------------------------------------ segmented
    /** Single pill container holding segmented options (Detalhes/Letras/Fila). */
    public static LinearLayout segmented(Context context) {
        LinearLayout container = row(context);
        container.setBackground(surfaceStrong(context, S1, RADIUS_PILL));
        int padding = dp(context, 4);
        container.setPadding(padding, padding, padding, padding);
        return container;
    }

    /**
     * One segment's resting/selected look: selected is a soft cyan pill with
     * bright text, unselected is quiet TEXT2 on the container. Callers wrap
     * with {@link #ripple(View, int)} afterwards for press feedback.
     */
    public static void styleSegment(TextView label, boolean selected) {
        Context context = label.getContext();
        label.setBackground(selected
                ? surface(context, withAlpha(CYAN, 0x2E), RADIUS_PILL, false)
                : null);
        label.setTextColor(selected ? CYAN_LIGHT : TEXT2);
        label.setTypeface(Typeface.create("sans-serif-medium",
                selected ? Typeface.BOLD : Typeface.NORMAL));
        label.setSelected(selected);
    }

    // ------------------------------------------------- interaction
    public static void interactive(View view, int color, int radius) {
        Context context = view.getContext();
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, surface(context, color, radius, true));
        states.addState(new int[]{android.R.attr.state_selected}, surface(context, color, radius, true));
        states.addState(new int[]{android.R.attr.state_pressed}, surface(context, blend(color, CYAN, 0.10f), radius, false));
        states.addState(new int[]{-android.R.attr.state_enabled}, surface(context, withAlpha(color, 0x60), radius, false));
        states.addState(new int[]{}, surface(context, color, radius, false));

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(context, radius));

        view.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(CYAN, 0x38)), states, mask));
        view.setFocusable(true);
        view.setSoundEffectsEnabled(true);
    }

    /** Soft press feedback without changing the visual identity of custom backgrounds. */
    public static void ripple(View view, int radius) {
        Context context = view.getContext();
        Drawable content = view.getBackground();
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(context, radius));
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(CYAN, 0x38)),
                content, mask));
        view.setFocusable(true);
        view.setSoundEffectsEnabled(true);
    }

    public static int blend(int base, int over, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        return Color.rgb(
                Math.round(Color.red(base) * (1 - a) + Color.red(over) * a),
                Math.round(Color.green(base) * (1 - a) + Color.green(over) * a),
                Math.round(Color.blue(base) * (1 - a) + Color.blue(over) * a));
    }

    public static void roundClip(View view, int radiusDp) {
        final int radius = dp(view.getContext(), radiusDp);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
            }
        });
        view.setClipToOutline(true);
    }

    // ----------------------------------------------------------- type
    /** Display — 30 sp, tight. Screen titles. */
    public static TextView display(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_DISPLAY);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(TEXT);
        view.setLetterSpacing(-0.02f);
        view.setLineSpacing(dp(context, 2), 1f);
        return view;
    }

    /** Headline — 22 sp semibold. Section anchors, collection titles. */
    public static TextView headline(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_HEADLINE);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(TEXT);
        view.setLetterSpacing(-0.01f);
        view.setLineSpacing(dp(context, 3), 1f);
        return view;
    }

    /** Section heading — 17 sp semibold, with generous air above. */
    public static TextView section(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_SECTION);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(TEXT);
        view.setPadding(0, dp(context, 24), 0, dp(context, 12));
        return view;
    }

    /** Eyebrow — 10 sp, tracked caps, cyan. The "where am I" line. */
    public static TextView eyebrow(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text.toUpperCase(Locale.ROOT));
        view.setTextSize(TEXT_EYEBROW);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(CYAN);
        view.setLetterSpacing(0.16f);
        view.setPadding(0, dp(context, 4), 0, dp(context, 6));
        return view;
    }

    /** Body — 14 sp regular, comfortable leading. */
    public static TextView body(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_BODY);
        view.setTextColor(TEXT2);
        view.setLineSpacing(dp(context, 5), 1f);
        return view;
    }

    /** Meta — 12 sp. Artist names, counts, durations. */
    public static TextView meta(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_META);
        view.setTextColor(TEXT2);
        view.setMaxLines(1);
        view.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return view;
    }

    public static TextView title(Context context, String text, int size, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(size);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(color);
        view.setMaxLines(2);
        view.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return view;
    }

    // -------------------------------------------------------- controls
    /** Primary CTA — aurora fill, ink text. Exactly one per screen region. */
    public static Button primary(Context context, String text) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(TEXT_BODY);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ColorStateList textColors = new ColorStateList(
                new int[][]{new int[]{-android.R.attr.state_enabled}, new int[]{}},
                new int[]{withAlpha(BG, 0x60), BG});
        button.setTextColor(textColors);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(0xFFFFFFFF, 0x40)),
                aurora(context, RADIUS_PILL), aurora(context, RADIUS_PILL)));
        button.setMinHeight(dp(context, 52));
        button.setPadding(dp(context, 22), 0, dp(context, 22), 0);
        button.setGravity(Gravity.CENTER);
        return button;
    }

    /**
     * Ergonomic Action button with vector glyph and text.
     * Guarantees 8dp spacing, vertical centering, single line with ellipsize,
     * minimum touch target of 48dp+ (or 52dp for primary) and ripple feedback.
     */
    public static LinearLayout actionButton(Context context, String glyphData, String text, boolean primary) {
        LinearLayout button = row(context);
        button.setGravity(Gravity.CENTER);
        button.setFocusable(true);
        button.setClickable(true);
        int fgColor = primary ? BG : CYAN;
        int heightDp = primary ? 52 : TOUCH;
        button.setMinimumHeight(dp(context, heightDp));

        if (primary) {
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(0xFFFFFFFF, 0x40)),
                    aurora(context, RADIUS_PILL), aurora(context, RADIUS_PILL)));
            button.setPadding(dp(context, 20), 0, dp(context, 20), 0);
        } else {
            interactive(button, S2, RADIUS_M);
            button.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        }

        if (glyphData != null && !glyphData.isEmpty()) {
            ImageView icon = Glyph.view(context, glyphData, 18, fgColor);
            button.addView(icon);
        }

        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(TEXT_BODY);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setTextColor(fgColor);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (glyphData != null && !glyphData.isEmpty()) {
            label.setPadding(dp(context, 8), 0, 0, 0);
        }
        button.addView(label);
        button.setContentDescription(text);
        return button;
    }

    /** Circular primary transport control. */
    public static Button circle(Context context, String glyph) {
        Button button = new Button(context);
        button.setText(glyph);
        button.setAllCaps(false);
        button.setTextSize(24); // glyph size, not type (see type scale)
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(BG);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(0xFFFFFFFF, 0x40)),
                aurora(context, RADIUS_PILL), aurora(context, RADIUS_PILL)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(context, 64), dp(context, 64));
        button.setLayoutParams(params);
        button.setContentDescription(button.getText());
        return button;
    }

    /** Ghost / secondary — quiet surface, cyan label. */
    public static Button ghost(Context context, String text) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(TEXT_BODY);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ColorStateList textColors = new ColorStateList(
                new int[][]{new int[]{-android.R.attr.state_enabled}, new int[]{}},
                new int[]{withAlpha(CYAN, 0x60), CYAN});
        button.setTextColor(textColors);
        interactive(button, S2, RADIUS_M);
        button.setMinHeight(dp(context, TOUCH));
        button.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        button.setAllCaps(false);
        button.setMaxLines(2);
        button.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return button;
    }

    /** Filter chip. Active = cyan wash + bright text (not a hard block). */
    public static Button chip(Context context, String text, boolean selected) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(TEXT_BODY);
        button.setTypeface(Typeface.create("sans-serif-medium", selected ? Typeface.BOLD : Typeface.NORMAL));
        interactive(button, selected ? withAlpha(CYAN, 0x24) : S2, RADIUS_PILL);
        button.setTextColor(selected ? CYAN : TEXT2);
        button.setSelected(selected);
        button.setMinHeight(dp(context, TOUCH));
        button.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        return button;
    }

    public static Button pill(Context context, String text, int background, int foreground) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(TEXT_META);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(foreground);
        interactive(button, background, RADIUS_PILL);
        button.setMinHeight(dp(context, TOUCH));
        button.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        return button;
    }

    /** Tiny status badge. */
    public static TextView badge(Context context, String text, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TEXT_EYEBROW);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(color);
        view.setAllCaps(true);
        view.setLetterSpacing(0.08f);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(context, 7), dp(context, 3), dp(context, 7), dp(context, 3));
        // Pill, not the old 6dp: at badge height 12dp already reads as a pill.
        view.setBackground(surface(context, withAlpha(color, 0x22), RADIUS_PILL, false));
        return view;
    }

    /** High-fidelity audio badge: FLAC 24-bit, Lossless, Baixada */
    public static TextView fidelityBadge(Context context, String label) {
        int color = CYAN;
        if ("Baixada".equalsIgnoreCase(label) || "Offline".equalsIgnoreCase(label)) color = GREEN;
        else if (label != null && label.contains("FLAC")) color = CYAN;
        else if (label != null && label.contains("Lossless")) color = BLUE_SOFT;
        return badge(context, label, color);
    }

    /** 64dp Master play button background with Electric Cyan gradient and diffuse aura. */
    public static GradientDrawable masterPlay(Context context) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{CYAN, BLUE_ACCENT});
        drawable.setShape(GradientDrawable.OVAL);
        return drawable;
    }

    // ----------------------------------------------------------- media
    public static ImageView cover(Context context, int sizeDp, int radiusDp) {
        ImageView view = new ImageView(context);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setBackground(placeholder(context, radiusDp));
        view.setImageResource(R.drawable.ic_onda);
        roundClip(view, radiusDp);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp));
        view.setLayoutParams(params);
        return view;
    }

    /** Square cover that fills its parent width. */
    public static ImageView coverFill(Context context, int radiusDp) {
        ImageView view = new ImageView(context);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setBackground(placeholder(context, radiusDp));
        view.setImageResource(R.drawable.ic_onda);
        roundClip(view, radiusDp);
        return view;
    }

    // -------------------------------------------------------- layout
    public static LinearLayout row(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    public static LinearLayout column(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    public static android.widget.HorizontalScrollView strip(Context context) {
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        return scroll;
    }

    /** Standard card with card background and generous inner padding. */
    public static LinearLayout cardContainer(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(card(RADIUS_L));
        int padding = dp(context, 16);
        box.setPadding(padding, padding, padding, padding);
        return box;
    }

    /** Section header: title on the left, optional quiet action on the right. */
    public static LinearLayout sectionHeader(Context context, String title, String action, Runnable run) {
        LinearLayout header = row(context);
        header.setPadding(dp(context, 20), dp(context, 20), dp(context, 20), dp(context, 8));
        TextView text = section(context, title);
        text.setPadding(0, 0, 0, 0);
        header.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        if (action != null) {
            Button link = new Button(context);
            link.setText(action);
            link.setAllCaps(false);
            link.setTextSize(TEXT_META);
            link.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            link.setTextColor(CYAN);
            link.setBackground(null);
            link.setPadding(dp(context, 12), 0, 0, 0);
            link.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            link.setMinWidth(dp(context, TOUCH));
            link.setMinimumWidth(dp(context, TOUCH));
            link.setMinHeight(dp(context, TOUCH));
            link.setOnClickListener(v -> run.run());
            header.addView(link);
        }
        return header;
    }

    /** Empty state: vector glyph (a Glyph path), headline, explanation, optional action. */
    public static LinearLayout empty(Context context, String glyph, String title, String detail, String action, Runnable run) {
        LinearLayout box = column(context);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(context, 24), dp(context, 40), dp(context, 24), dp(context, 40));
        if (glyph != null && !glyph.isEmpty()) {
            box.addView(Glyph.view(context, glyph, 40, withAlpha(CYAN, 0xA0)));
        }
        TextView heading = headline(context, title);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, dp(context, 14), 0, dp(context, 6));
        box.addView(heading);
        TextView text = body(context, detail);
        text.setGravity(Gravity.CENTER);
        box.addView(text);
        if (action != null) {
            Button button = primary(context, action);
            button.setOnClickListener(v -> run.run());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, dp(context, 48));
            params.topMargin = dp(context, 18);
            box.addView(button, params);
        }
        return box;
    }

    /** Cyan tint for sliders, matching the checkboxes. */
    public static void tint(SeekBar bar) {
        bar.setProgressTintList(ColorStateList.valueOf(CYAN));
        bar.setThumbTintList(ColorStateList.valueOf(CYAN));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(withAlpha(TEXT3, 0x66)));
    }

    /** Cyan tint for progress bars, matching the checkboxes. */
    public static void tint(ProgressBar bar) {
        bar.setProgressTintList(ColorStateList.valueOf(CYAN));
        bar.setIndeterminateTintList(ColorStateList.valueOf(CYAN));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(withAlpha(TEXT3, 0x66)));
    }

    public static String formatDuration(long seconds) { return Display.duration(seconds); }
    public static String formatClock(long ms) { return Display.clock(ms); }
    public static String formatSize(long bytes) { return Display.size(bytes); }

    public static String totalDuration(List<LibraryStore.Track> tracks) {
        long total = 0;
        int known = 0;
        for (LibraryStore.Track t : tracks) if (t.durationSec > 0) { total += t.durationSec; known++; }
        if (known == 0) return "duração indisponível";
        String base = Display.duration(total);
        return known < tracks.size() ? "~" + base : base;
    }

    /** Plural helper: songs(n) → "1 música" / "12 músicas". */
    public static String songs(int count) { return count + (count == 1 ? " música" : " músicas"); }
}
