package com.shelfy.app.ui.designsystem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * 1dp rule track, 3dp burgundy fill with a round ink-blob end;
 * animates width over 700ms with PathInterpolator(0.4f, 0f, 0.1f, 1f).
 */
public class InkProgressView extends View {

    private float progress = 0f;
    private float animatedProgress = 0f;
    private float thicknessPx;
    private ValueAnimator animator;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public InkProgressView(Context context) {
        this(context, null);
    }

    public InkProgressView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public InkProgressView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        thicknessPx = UiUtils.dp(context, 3f);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.InkProgressView);
            progress = a.getFloat(R.styleable.InkProgressView_inkProgress, 0f);
            thicknessPx = a.getDimension(R.styleable.InkProgressView_inkThickness, thicknessPx);
            a.recycle();
        }
        animatedProgress = Math.max(0f, Math.min(1f, progress));

        trackPaint.setColor(UiUtils.resolveColor(context, R.attr.shelfyRule));
        trackPaint.setStrokeWidth(UiUtils.dp(context, 1f));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(ContextCompat.getColor(context, R.color.burgundy));
        fillPaint.setStrokeWidth(thicknessPx);
        fillPaint.setStrokeCap(Paint.Cap.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
    }

    public void setProgress(float value, boolean animate) {
        float clamped = Math.max(0f, Math.min(1f, value));
        this.progress = clamped;
        if (animator != null) animator.cancel();

        if (animate && UiUtils.animationsEnabled(getContext())) {
            animator = ValueAnimator.ofFloat(animatedProgress, clamped);
            animator.setDuration(700L);
            animator.setInterpolator(UiUtils.EASE_INK);
            animator.addUpdateListener(a -> {
                animatedProgress = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        } else {
            animatedProgress = clamped;
            invalidate();
        }
        setContentDescription(Math.round(clamped * 100) + " percent");
    }

    public void setProgress(float value) {
        setProgress(value, true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int h = Math.round(thicknessPx + UiUtils.dp(getContext(), 6f));
        int w = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float cy = getHeight() / 2f;
        float blobR = (thicknessPx + UiUtils.dp(getContext(), 4f)) / 2f;
        float usableW = Math.max(1f, w - 2f * blobR);
        float endX = blobR + usableW * animatedProgress;

        canvas.drawLine(blobR, cy, w - blobR, cy, trackPaint);
        canvas.drawLine(blobR, cy, endX, cy, fillPaint);
        canvas.drawCircle(endX, cy, blobR, fillPaint);
    }
}
