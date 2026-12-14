package com.shelfy.app.util;

import android.content.Context;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;

public final class UiUtils {

    public static final PathInterpolator EASE_PAGE = new PathInterpolator(0.2f, 0.7f, 0.2f, 1.0f);
    public static final PathInterpolator EASE_INK = new PathInterpolator(0.4f, 0.0f, 0.1f, 1.0f);
    public static final PathInterpolator EASE_SHEET = new PathInterpolator(0.2f, 0.8f, 0.2f, 1.0f);

    private UiUtils() {}

    public static float dp(Context ctx, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    public static int dpInt(Context ctx, float dp) {
        return Math.round(dp(ctx, dp));
    }

    public static float sp(Context ctx, float sp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, ctx.getResources().getDisplayMetrics());
    }

    @ColorInt
    public static int resolveColor(Context ctx, @AttrRes int attr) {
        TypedValue tv = new TypedValue();
        ctx.getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    public static boolean animationsEnabled(Context ctx) {
        float scale = Settings.Global.getFloat(
                ctx.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
        );
        return scale > 0f;
    }

    public static void hapticTick(View view) {
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    public static void animateRise(View view, long delayMs) {
        if (view == null) return;
        if (!animationsEnabled(view.getContext())) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            return;
        }
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 14f));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500L)
                .setStartDelay(delayMs)
                .setInterpolator(EASE_PAGE)
                .start();
    }

    public static void animateStamp(View view, long delayMs) {
        if (view == null) return;
        if (!animationsEnabled(view.getContext())) {
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setRotation(-6f);
            return;
        }
        view.setAlpha(0f);
        view.setScaleX(1.6f);
        view.setScaleY(1.6f);
        view.setRotation(-14f);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotation(-6f)
                .setDuration(500L)
                .setStartDelay(delayMs)
                .setInterpolator(new PathInterpolator(0.3f, 1.2f, 0.5f, 1.0f))
                .start();
    }

    public static void animateBookmarkDrop(View view) {
        if (view == null) return;
        if (!animationsEnabled(view.getContext())) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            view.setScaleY(1f);
            return;
        }
        view.setPivotY(0f);
        view.setAlpha(0f);
        view.setTranslationY(-dp(view.getContext(), 10f));
        view.setScaleY(0.6f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleY(1f)
                .setDuration(450L)
                .setInterpolator(new PathInterpolator(0.3f, 1.4f, 0.5f, 1.0f))
                .start();
    }

    public static String fmtCount(int n) {
        if (n >= 10000) {
            return (n / 1000) + "k";
        } else if (n >= 1000) {
            return String.format(java.util.Locale.US, "%.1fk", n / 1000.0);
        }
        return String.valueOf(n);
    }
}
