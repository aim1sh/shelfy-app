package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Displays 5 stars with fractional fill using clipRect, gold fill, and light-brown empty stroke.
 */
public class StarsView extends View {

    private float value = 0f;
    private float starSizePx;
    private float gapPx;
    @ColorInt private int fillColor;
    @ColorInt private int emptyColor;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path starPath = new Path();

    public StarsView(Context context) {
        this(context, null);
    }

    public StarsView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public StarsView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        starSizePx = UiUtils.dp(context, 12f);
        gapPx = UiUtils.dp(context, 1f);
        fillColor = ContextCompat.getColor(context, R.color.gold);
        emptyColor = ContextCompat.getColor(context, R.color.star_empty_gold);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.StarsView);
            value = a.getFloat(R.styleable.StarsView_starValue, 0f);
            starSizePx = a.getDimension(R.styleable.StarsView_starSize, starSizePx);
            fillColor = a.getColor(R.styleable.StarsView_starFillColor, fillColor);
            emptyColor = a.getColor(R.styleable.StarsView_starEmptyColor, emptyColor);
            a.recycle();
        }

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(fillColor);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeWidth(starSizePx * 0.06f);
        buildStarPath();
        updateContentDescription();
    }

    private void buildStarPath() {
        starPath.reset();
        // Normalized 24x24 star coordinates from ui.tsx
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

    public void setValue(float value) {
        this.value = Math.max(0f, Math.min(5f, value));
        updateContentDescription();
        invalidate();
    }

    public void setStarSizeDp(float dp) {
        this.starSizePx = UiUtils.dp(getContext(), dp);
        strokePaint.setStrokeWidth(starSizePx * 0.06f);
        buildStarPath();
        requestLayout();
        invalidate();
    }

    private void updateContentDescription() {
        setContentDescription(String.format(java.util.Locale.US, "%.1f out of 5 stars", value));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = Math.round(5f * starSizePx + 4f * gapPx);
        int h = Math.round(starSizePx);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < 5; i++) {
            float dx = i * (starSizePx + gapPx);
            float fillPct = Math.max(0f, Math.min(1f, value - i));

            canvas.save();
            canvas.translate(dx, 0f);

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
    }
}
