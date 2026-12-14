package com.shelfy.app.ui.designsystem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Parchment skeleton shimmer shaped like covers and text lines for loading states.
 */
public class SkeletonView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float shimmerAlpha = 0.45f;
    private ValueAnimator animator;

    public SkeletonView(Context context) {
        this(context, null);
    }

    public SkeletonView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SkeletonView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        paint.setColor(UiUtils.resolveColor(context, R.attr.shelfySurface));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (UiUtils.animationsEnabled(getContext())) {
            animator = ValueAnimator.ofFloat(0.4f, 0.85f);
            animator.setDuration(900L);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(a -> {
                shimmerAlpha = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        paint.setAlpha(Math.round(shimmerAlpha * 255));
        rect.set(0f, 0f, getWidth(), getHeight());
        float r = UiUtils.dp(getContext(), 3f);
        canvas.drawRoundRect(rect, r, r, paint);
    }
}
