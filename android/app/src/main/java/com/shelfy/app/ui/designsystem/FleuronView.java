package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Literary fleuron ornament: rule line — diamond with center dot — rule line.
 */
public class FleuronView extends View {

    private final Paint rulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goldStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goldFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path diamondPath = new Path();

    public FleuronView(Context context) {
        this(context, null);
    }

    public FleuronView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FleuronView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        int gold = ContextCompat.getColor(context, R.color.gold);
        int rule = UiUtils.resolveColor(context, R.attr.shelfyRule);

        rulePaint.setColor(rule);
        rulePaint.setStrokeWidth(UiUtils.dp(context, 1f));

        goldStroke.setColor(gold);
        goldStroke.setStyle(Paint.Style.STROKE);
        goldStroke.setStrokeWidth(UiUtils.dp(context, 1f));

        goldFill.setColor(gold);
        goldFill.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int h = UiUtils.dpInt(getContext(), 12f);
        int resolvedW = resolveSize(UiUtils.dpInt(getContext(), 220f), widthMeasureSpec);
        setMeasuredDimension(resolvedW, resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cy = h / 2f;
        float cx = w / 2f;
        float gap = UiUtils.dp(getContext(), 12f);
        float halfD = UiUtils.dp(getContext(), 4.5f);

        // Outer hairlines
        float leftEnd = cx - halfD - gap;
        float rightStart = cx + halfD + gap;
        if (leftEnd > 0) {
            canvas.drawLine(0f, cy, leftEnd, cy, rulePaint);
            canvas.drawLine(rightStart, cy, w, cy, rulePaint);
        }

        // Gold diamond
        diamondPath.reset();
        diamondPath.moveTo(cx, cy - halfD);
        diamondPath.lineTo(cx + halfD, cy);
        diamondPath.lineTo(cx, cy + halfD);
        diamondPath.lineTo(cx - halfD, cy);
        diamondPath.close();
        canvas.drawPath(diamondPath, goldStroke);

        // Center dot
        canvas.drawCircle(cx, cy, UiUtils.dp(getContext(), 1.2f), goldFill);
    }
}
