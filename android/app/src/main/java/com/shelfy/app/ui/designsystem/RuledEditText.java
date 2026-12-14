package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatEditText;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * EditText that draws 1dp rule-colored horizontal lines every 32dp, aligned to 32sp lineHeight
 * and scrolling with the text.
 */
public class RuledEditText extends AppCompatEditText {

    private final Paint rulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float lineStepPx;

    public RuledEditText(@NonNull Context context) {
        this(context, null);
    }

    public RuledEditText(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, androidx.appcompat.R.attr.editTextStyle);
    }

    public RuledEditText(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        rulePaint.setColor(UiUtils.resolveColor(context, R.attr.shelfyRule));
        rulePaint.setAlpha(217);
        rulePaint.setStrokeWidth(UiUtils.dp(context, 1f));
        lineStepPx = UiUtils.dp(context, 32f);
        setLineHeight(Math.round(UiUtils.sp(context, 32f)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float step = getLineHeight() > 0 ? getLineHeight() : lineStepPx;
        int scrollY = getScrollY();
        int padTop = getPaddingTop();
        int width = getWidth();
        int height = getHeight();

        float startY = padTop + step - (scrollY % step);
        for (float y = startY; y < scrollY + height; y += step) {
            canvas.drawLine(0f, y, width, y, rulePaint);
        }
        super.onDraw(canvas);
    }
}
