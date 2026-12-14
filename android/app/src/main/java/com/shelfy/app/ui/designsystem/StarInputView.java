package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Interactive 5-star input with half-star precision, staggered star-pop animation,
 * haptic tick, and TalkBack adjustable range accessibility.
 */
public class StarInputView extends View {

    public interface OnRatingChangeListener {
        void onRatingChanged(float rating);
    }

    private float value = 0f;
    private float starSizePx;
    private float gapPx;
    private int fillColor;
    private int emptyColor;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path starPath = new Path();

    private final float[] starScale = {1f, 1f, 1f, 1f, 1f};
    private final float[] starRot = {0f, 0f, 0f, 0f, 0f};
    private final long[] starAnimStart = {-1L, -1L, -1L, -1L, -1L};

    @Nullable private OnRatingChangeListener listener;

    public StarInputView(Context context) {
        this(context, null);
    }

    public StarInputView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public StarInputView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        starSizePx = UiUtils.dp(context, 40f);
        gapPx = UiUtils.dp(context, 6f);
        fillColor = ContextCompat.getColor(context, R.color.burgundy);
        emptyColor = ContextCompat.getColor(context, R.color.star_empty_burgundy);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.StarInputView);
            value = a.getFloat(R.styleable.StarInputView_starInputValue, 0f);
            starSizePx = a.getDimension(R.styleable.StarInputView_starInputSize, starSizePx);
            a.recycle();
        }

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(fillColor);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeWidth(UiUtils.dp(context, 1.3f));

        buildStarPath();
        setupAccessibility();
        updateContentDescription();
    }

    private void buildStarPath() {
        starPath.reset();
        float[][] pts = {
                {12f, 2.8f}, {14.75f, 8.66f}, {21.15f, 9.4f}, {16.41f, 13.78f}, {17.68f, 20.1f},
                {12f, 16.92f}, {6.32f, 20.1f}, {7.59f, 13.78f}, {2.85f, 9.4f}, {9.25f, 8.66f}
        };
        float scale = starSizePx / 24f;
        starPath.moveTo(pts[0][0] * scale, pts[0][1] * scale);
        for (int i = 1; i < pts.length; i++) {
            starPath.lineTo(pts[i][0] * scale, pts[i][1] * scale);
        }
        starPath.close();
    }

    private void setupAccessibility() {
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        ViewCompat.setAccessibilityDelegate(this, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(@NonNull View host, @NonNull AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.SeekBar");
                info.setRangeInfo(AccessibilityNodeInfoCompat.RangeInfoCompat.obtain(
                        AccessibilityNodeInfoCompat.RangeInfoCompat.RANGE_TYPE_FLOAT,
                        0f, 5f, value
                ));
                info.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_FORWARD);
                info.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_BACKWARD);
            }

            @Override
            public boolean performAccessibilityAction(@NonNull View host, int action, @Nullable Bundle args) {
                if (action == AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD) {
                    setRatingInternal(Math.min(5f, value + 0.5f), true);
                    return true;
                } else if (action == AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD) {
                    setRatingInternal(Math.max(0f, value - 0.5f), true);
                    return true;
                }
                return super.performAccessibilityAction(host, action, args);
            }
        });
    }

    public void setOnRatingChangeListener(@Nullable OnRatingChangeListener listener) {
        this.listener = listener;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = clampHalf(value);
        updateContentDescription();
        invalidate();
    }

    private float clampHalf(float v) {
        float clamped = Math.max(0f, Math.min(5f, v));
        return Math.round(clamped * 2f) / 2f;
    }

    private void setRatingInternal(float next, boolean notifyListener) {
        next = clampHalf(next);
        if (next == value) return;
        float prev = value;
        value = next;
        updateContentDescription();
        UiUtils.hapticTick(this);

        if (UiUtils.animationsEnabled(getContext()) && next > 0f) {
            long now = android.os.SystemClock.uptimeMillis();
            for (int i = 0; i < 5; i++) {
                if (next > i && (prev <= i || next != prev)) {
                    starAnimStart[i] = now + i * 40L;
                }
            }
            postInvalidateOnAnimation();
        } else {
            invalidate();
        }

        if (notifyListener && listener != null) {
            listener.onRatingChanged(value);
        }
    }

    private void updateContentDescription() {
        setContentDescription(String.format(java.util.Locale.US, "%.1f out of 5", value));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int padV = UiUtils.dpInt(getContext(), 6f);
        int w = Math.round(5f * starSizePx + 4f * gapPx);
        int h = Math.round(starSizePx + padV * 2f);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float x = event.getX();
            float step = starSizePx + gapPx;
            int idx = Math.max(0, Math.min(4, (int) (x / step)));
            float localX = x - idx * step;
            float half = localX < (starSizePx * 0.5f) ? 0.5f : 1.0f;
            float tapped = idx + half;
            float next = (tapped == value) ? 0f : tapped;
            setRatingInternal(next, true);
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long now = android.os.SystemClock.uptimeMillis();
        boolean animating = false;
        float topY = (getHeight() - starSizePx) / 2f;

        for (int i = 0; i < 5; i++) {
            float scale = 1f;
            float rot = 0f;
            if (starAnimStart[i] > 0L) {
                long elapsed = now - starAnimStart[i];
                if (elapsed < 0L) {
                    animating = true;
                } else if (elapsed < 380L) {
                    animating = true;
                    float t = elapsed / 380f;
                    if (t < 0.4f) {
                        float k = t / 0.4f;
                        scale = 1f + 0.32f * k;
                        rot = -8f * k;
                    } else {
                        float k = (t - 0.4f) / 0.6f;
                        scale = 1.32f - 0.32f * k;
                        rot = -8f * (1f - k);
                    }
                } else {
                    starAnimStart[i] = -1L;
                }
            }

            float dx = i * (starSizePx + gapPx);
            float cx = dx + starSizePx / 2f;
            float cy = topY + starSizePx / 2f;
            float fillPct = Math.max(0f, Math.min(1f, value - i));

            canvas.save();
            canvas.translate(cx, cy);
            canvas.scale(scale, scale);
            canvas.rotate(rot);
            canvas.translate(-starSizePx / 2f, -starSizePx / 2f);

            if (fillPct > 0f) {
                canvas.save();
                canvas.clipRect(0f, 0f, starSizePx * fillPct, starSizePx);
                canvas.drawPath(starPath, fillPaint);
                canvas.restore();
            }
            strokePaint.setColor(fillPct > 0f ? fillColor : emptyColor);
            canvas.drawPath(starPath, strokePaint);
            canvas.restore();
        }

        if (animating) {
            postInvalidateOnAnimation();
        }
    }
}
