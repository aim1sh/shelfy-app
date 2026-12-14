package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Custom in-app toast host: ink background, parchment text, gold circled check (or burgundy error circle),
 * rises from just above the bottom bar, auto-dismisses after 2.4s.
 */
public class ToastHost extends FrameLayout {

    private final LinearLayout pill;
    private final FrameLayout iconCircle;
    private final ImageView iconView;
    private final TextView textView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideRunnable = this::hide;

    public ToastHost(@NonNull Context context) {
        this(context, null);
    }

    public ToastHost(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ToastHost(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClipChildren(false);
        LayoutInflater.from(context).inflate(R.layout.view_toast_host, this, true);
        pill = findViewById(R.id.toast_pill);
        iconCircle = findViewById(R.id.toast_icon_circle);
        iconView = findViewById(R.id.toast_icon);
        textView = findViewById(R.id.toast_text);
        pill.setVisibility(GONE);
    }

    public void show(String message) {
        show(message, false);
    }

    public void showError(String message) {
        show(message, true);
    }

    public void show(String message, boolean isError) {
        handler.removeCallbacks(hideRunnable);
        textView.setText(message);
        if (isError) {
            iconCircle.setBackgroundResource(R.drawable.bg_circle_burgundy);
            iconView.setImageResource(R.drawable.ic_x);
            iconView.setColorFilter(ContextCompat.getColor(getContext(), R.color.parchment));
        } else {
            iconCircle.setBackgroundResource(R.drawable.bg_circle_gold);
            iconView.setImageResource(R.drawable.ic_check);
            iconView.setColorFilter(ContextCompat.getColor(getContext(), R.color.gold));
        }

        pill.animate().cancel();
        pill.setVisibility(VISIBLE);
        if (UiUtils.animationsEnabled(getContext())) {
            pill.setAlpha(0f);
            pill.setTranslationY(UiUtils.dp(getContext(), 14f));
            pill.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(280L)
                    .setInterpolator(UiUtils.EASE_PAGE)
                    .start();
        } else {
            pill.setAlpha(1f);
            pill.setTranslationY(0f);
        }
        announceForAccessibility(message);
        handler.postDelayed(hideRunnable, 2400L);
    }

    public void hide() {
        handler.removeCallbacks(hideRunnable);
        if (pill.getVisibility() != VISIBLE) return;
        if (UiUtils.animationsEnabled(getContext())) {
            pill.animate()
                    .alpha(0f)
                    .translationY(UiUtils.dp(getContext(), 8f))
                    .setDuration(200L)
                    .withEndAction(() -> pill.setVisibility(GONE))
                    .start();
        } else {
            pill.setVisibility(GONE);
        }
    }
}
