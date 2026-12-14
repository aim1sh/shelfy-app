package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.bumptech.glide.Glide;
import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Circular stamp-style avatar: tone circle, Playfair italic initials in parchment,
 * 1.5dp parchment gap ring, 1dp tone outer ring, or Glide-loaded photo in inner circle.
 */
public class AvatarView extends FrameLayout {

    private int toneColor;
    private int parchmentColor;
    private String initials = "";
    private float sizePx;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ImageView photoView;

    public AvatarView(@NonNull Context context) {
        this(context, null);
    }

    public AvatarView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AvatarView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWillNotDraw(false);
        toneColor = ContextCompat.getColor(context, R.color.burgundy);
        parchmentColor = ContextCompat.getColor(context, R.color.parchment);
        sizePx = UiUtils.dp(context, 40f);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.AvatarView);
            sizePx = a.getDimension(R.styleable.AvatarView_avatarSize, sizePx);
            a.recycle();
        }

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(toneColor);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(UiUtils.dp(context, 1f));
        ringPaint.setColor(toneColor);

        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setColor(parchmentColor);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Typeface playfairItalic = ResourcesCompat.getFont(context, R.font.playfair_display_italic);
        if (playfairItalic != null) {
            textPaint.setTypeface(playfairItalic);
        }

        photoView = new ImageView(context);
        photoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photoView.setVisibility(GONE);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER);
        int inset = UiUtils.dpInt(context, 2.5f);
        lp.setMargins(inset, inset, inset, inset);
        addView(photoView, lp);
    }

    public void bind(@Nullable String name, @Nullable String toneHex, @Nullable String photoUrl) {
        if (toneHex != null && !toneHex.isEmpty()) {
            try {
                toneColor = Color.parseColor(toneHex);
            } catch (IllegalArgumentException ignored) {
                toneColor = ContextCompat.getColor(getContext(), R.color.burgundy);
            }
        } else {
            toneColor = ContextCompat.getColor(getContext(), R.color.burgundy);
        }
        fillPaint.setColor(toneColor);
        ringPaint.setColor(toneColor);

        initials = extractInitials(name);
        setContentDescription(name != null ? name : "Reader avatar");

        if (photoUrl != null && !photoUrl.isEmpty()) {
            photoView.setVisibility(VISIBLE);
            Glide.with(this)
                    .load(photoUrl)
                    .circleCrop()
                    .into(photoView);
        } else {
            Glide.with(this).clear(photoView);
            photoView.setVisibility(GONE);
        }
        invalidate();
    }

    private String extractInitials(@Nullable String name) {
        if (name == null || name.trim().isEmpty()) return "";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(2, parts.length); i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.toString();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int s = Math.round(sizePx);
        int w = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(widthMeasureSpec) : s;
        int h = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(heightMeasureSpec) : s;
        setMeasuredDimension(w, h);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float halfRing = UiUtils.dp(getContext(), 0.5f);
        float gap = UiUtils.dp(getContext(), 2.5f);
        float outerR = Math.min(w, h) / 2f - halfRing;
        float innerR = Math.max(1f, Math.min(w, h) / 2f - gap);

        canvas.drawCircle(cx, cy, outerR, ringPaint);
        canvas.drawCircle(cx, cy, innerR, fillPaint);

        super.dispatchDraw(canvas);

        if (photoView.getVisibility() != VISIBLE && !initials.isEmpty()) {
            textPaint.setTextSize(innerR * 2f * 0.38f);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(initials, cx, textY, textPaint);
        }
    }
}
