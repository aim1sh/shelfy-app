package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.shelfy.app.R;

/**
 * Custom Canvas view drawing the Shelfy Ex Libris emblem, with optional circular stamp text.
 */
public class EmblemView extends View {

    private boolean stamp = false;
    @ColorInt private int emblemColor;

    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path ringTextPath = new Path();
    private final Path bookPath = new Path();
    private final Path bookLinesPath = new Path();
    private final Path starPath = new Path();

    public EmblemView(Context context) {
        this(context, null);
    }

    public EmblemView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public EmblemView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        emblemColor = ContextCompat.getColor(context, R.color.burgundy);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.EmblemView);
            stamp = a.getBoolean(R.styleable.EmblemView_stamp, false);
            emblemColor = a.getColor(R.styleable.EmblemView_emblemColor, emblemColor);
            a.recycle();
        }
        setupPaints(context);
        buildGeometry();
    }

    private void setupPaints(Context context) {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(emblemColor);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        dashedPaint.setStyle(Paint.Style.STROKE);
        dashedPaint.setColor(emblemColor);
        dashedPaint.setStrokeWidth(0.8f);
        dashedPaint.setPathEffect(new DashPathEffect(new float[]{1.5f, 2.5f}, 0f));

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(emblemColor);

        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setColor(emblemColor);
        textPaint.setTextSize(8.2f);
        textPaint.setLetterSpacing(0.24f);
        Typeface mono = ResourcesCompat.getFont(context, R.font.ibm_plex_mono_regular);
        if (mono != null) {
            textPaint.setTypeface(mono);
        }
    }

    private void buildGeometry() {
        // Circular path starting at 9 o'clock going clockwise
        ringTextPath.reset();
        ringTextPath.addCircle(60f, 60f, 44f, Path.Direction.CW);

        // Open book (viewBox 0..120)
        bookPath.reset();
        bookPath.moveTo(34f, 50f);
        bookPath.quadTo(47f, 45f, 60f, 52f);
        bookPath.quadTo(73f, 45f, 86f, 50f);
        bookPath.lineTo(86f, 78f);
        bookPath.quadTo(73f, 74f, 60f, 80f);
        bookPath.quadTo(47f, 74f, 34f, 78f);
        bookPath.close();

        bookLinesPath.reset();
        bookLinesPath.moveTo(40f, 58f);
        bookLinesPath.quadTo(47f, 56.5f, 54f, 59f);
        bookLinesPath.moveTo(40f, 65f);
        bookLinesPath.quadTo(47f, 63.5f, 54f, 66f);
        bookLinesPath.moveTo(66f, 59f);
        bookLinesPath.quadTo(73f, 56.5f, 80f, 58f);
        bookLinesPath.moveTo(66f, 66f);
        bookLinesPath.quadTo(73f, 63.5f, 80f, 65f);

        // Star above book
        starPath.reset();
        starPath.moveTo(60f, 32f);
        starPath.lineTo(62f, 37f);
        starPath.lineTo(67f, 37.4f);
        starPath.lineTo(63.1f, 40.5f);
        starPath.lineTo(64.4f, 45.5f);
        starPath.lineTo(60f, 42.7f);
        starPath.lineTo(55.6f, 45.5f);
        starPath.lineTo(56.9f, 40.5f);
        starPath.lineTo(53f, 37.4f);
        starPath.lineTo(58f, 37f);
        starPath.close();
    }

    public void setStamp(boolean stamp) {
        this.stamp = stamp;
        invalidate();
    }

    public void setEmblemColor(@ColorInt int color) {
        this.emblemColor = color;
        strokePaint.setColor(color);
        dashedPaint.setColor(color);
        fillPaint.setColor(color);
        textPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float scale = Math.min(w, h) / 120f;
        canvas.save();
        canvas.translate((w - 120f * scale) / 2f, (h - 120f * scale) / 2f);
        canvas.scale(scale, scale);

        strokePaint.setStrokeWidth(2f);
        canvas.drawCircle(60f, 60f, 57f, strokePaint);
        strokePaint.setStrokeWidth(0.8f);
        canvas.drawCircle(60f, 60f, 52f, strokePaint);

        if (stamp) {
            canvas.drawTextOnPath("SHELFY · EX LIBRIS · A LITTLE CORNER ·", ringTextPath, 0f, 3f, textPaint);
            canvas.drawCircle(60f, 60f, 36f, dashedPaint);
        } else {
            canvas.drawCircle(60f, 60f, 44f, dashedPaint);
        }

        strokePaint.setStrokeWidth(2.4f);
        canvas.drawPath(bookPath, strokePaint);
        canvas.drawLine(60f, 52f, 60f, 80f, strokePaint);

        strokePaint.setStrokeWidth(1.3f);
        canvas.drawPath(bookLinesPath, strokePaint);

        canvas.drawPath(starPath, fillPaint);

        canvas.restore();
    }
}
