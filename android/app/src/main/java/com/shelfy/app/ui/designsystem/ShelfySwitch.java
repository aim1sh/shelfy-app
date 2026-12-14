package com.shelfy.app.ui.designsystem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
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
 * 48x28dp switch: forest track when on, cream/rule when off, parchment thumb.
 */
public class ShelfySwitch extends View {

    public interface OnCheckedChangeListener {
        void onCheckedChanged(boolean checked);
    }

    private boolean checked = false;
    private float thumbFraction = 0f;
    private ValueAnimator animator;
    @Nullable private OnCheckedChangeListener listener;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();

    private int forestColor;
    private int creamColor;
    private int ruleColor;
    private int parchmentColor;

    public ShelfySwitch(Context context) {
        this(context, null);
    }

    public ShelfySwitch(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ShelfySwitch(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        forestColor = ContextCompat.getColor(context, R.color.forest);
        creamColor = UiUtils.resolveColor(context, R.attr.shelfySurface);
        ruleColor = UiUtils.resolveColor(context, R.attr.shelfyRule);
        parchmentColor = ContextCompat.getColor(context, R.color.parchment);

        trackPaint.setStyle(Paint.Style.FILL);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(UiUtils.dp(context, 1f));
        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(parchmentColor);

        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> toggle());

        ViewCompat.setAccessibilityDelegate(this, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(@NonNull View host, @NonNull AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(checked);
            }
        });
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked, boolean animate) {
        if (this.checked == checked && animator == null) {
            thumbFraction = checked ? 1f : 0f;
            invalidate();
            return;
        }
        this.checked = checked;
        if (animator != null) animator.cancel();
        float target = checked ? 1f : 0f;
        if (animate && UiUtils.animationsEnabled(getContext())) {
            animator = ValueAnimator.ofFloat(thumbFraction, target);
            animator.setDuration(200L);
            animator.setInterpolator(UiUtils.EASE_PAGE);
            animator.addUpdateListener(a -> {
                thumbFraction = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        } else {
            thumbFraction = target;
            invalidate();
        }
    }

    public void toggle() {
        setChecked(!checked, true);
        UiUtils.hapticTick(this);
        if (listener != null) {
            listener.onCheckedChanged(checked);
        }
    }

    public void setOnCheckedChangeListener(@Nullable OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = UiUtils.dpInt(getContext(), 48f);
        int h = UiUtils.dpInt(getContext(), 28f);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float r = h / 2f;
        float inset = UiUtils.dp(getContext(), 0.5f);
        trackRect.set(inset, inset, w - inset, h - inset);

        trackPaint.setColor(checked ? forestColor : creamColor);
        borderPaint.setColor(checked ? forestColor : ruleColor);
        canvas.drawRoundRect(trackRect, r, r, trackPaint);
        canvas.drawRoundRect(trackRect, r, r, borderPaint);

        float thumbSize = UiUtils.dp(getContext(), 20f);
        float thumbPad = UiUtils.dp(getContext(), 4f);
        float minX = thumbPad + thumbSize / 2f;
        float maxX = w - thumbPad - thumbSize / 2f;
        float cx = minX + (maxX - minX) * thumbFraction;
        canvas.drawCircle(cx, h / 2f, thumbSize / 2f, thumbPaint);
    }
}
