package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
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
 * Page-block bookmark track with repeating vertical page stripes, burgundy translucent progress fill,
 * ink underline, and a draggable 18x50dp V-cut burgundy ribbon bookmark handle.
 */
public class BookmarkTrackView extends View {

    public interface OnPageChangeListener {
        void onPageChanged(int page);
    }

    private int totalPages = 300;
    private int currentPage = 0;
    private int lastHapticTen = -1;
    @Nullable private OnPageChangeListener listener;

    private final Paint stripeLightPaint = new Paint();
    private final Paint stripeDarkPaint = new Paint();
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillTintPaint = new Paint();
    private final Paint underlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ribbonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ribbonPath = new Path();
    private final RectF blockRect = new RectF();

    public BookmarkTrackView(Context context) {
        this(context, null);
    }

    public BookmarkTrackView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BookmarkTrackView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        stripeLightPaint.setColor(ContextCompat.getColor(context, R.color.page_stripe_light));
        stripeDarkPaint.setColor(ContextCompat.getColor(context, R.color.page_stripe_dark));

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(UiUtils.resolveColor(context, R.attr.shelfyRule));
        borderPaint.setStrokeWidth(UiUtils.dp(context, 1f));

        fillTintPaint.setColor(ContextCompat.getColor(context, R.color.burgundy_15));

        int burgundy = ContextCompat.getColor(context, R.color.burgundy);
        underlinePaint.setColor(burgundy);
        underlinePaint.setStrokeWidth(UiUtils.dp(context, 2f));
        underlinePaint.setStrokeCap(Paint.Cap.ROUND);

        ribbonPaint.setColor(burgundy);
        ribbonPaint.setStyle(Paint.Style.FILL);
        ribbonPaint.setShadowLayer(UiUtils.dp(context, 4f), 0f, UiUtils.dp(context, 2f), 0x66292721);

        setupAccessibility();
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
                        AccessibilityNodeInfoCompat.RangeInfoCompat.RANGE_TYPE_INT,
                        0f, totalPages, currentPage
                ));
                info.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_FORWARD);
                info.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_BACKWARD);
            }

            @Override
            public boolean performAccessibilityAction(@NonNull View host, int action, @Nullable Bundle args) {
                int step = Math.max(1, totalPages / 20);
                if (action == AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD) {
                    setPageFromUser(Math.min(totalPages, currentPage + step));
                    return true;
                } else if (action == AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD) {
                    setPageFromUser(Math.max(0, currentPage - step));
                    return true;
                }
                return super.performAccessibilityAction(host, action, args);
            }
        });
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = Math.max(1, totalPages);
        this.currentPage = Math.min(this.currentPage, this.totalPages);
        invalidate();
    }

    public void setCurrentPage(int page) {
        this.currentPage = Math.max(0, Math.min(totalPages, page));
        setContentDescription("Page " + currentPage + " of " + totalPages);
        invalidate();
    }

    public void setOnPageChangeListener(@Nullable OnPageChangeListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int h = UiUtils.dpInt(getContext(), 64f);
        int w = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                updateFromTouchX(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouchX(event.getX());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                getParent().requestDisallowInterceptTouchEvent(false);
                performClick();
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void updateFromTouchX(float x) {
        float pad = UiUtils.dp(getContext(), 9f);
        float usable = Math.max(1f, getWidth() - 2f * pad);
        float frac = Math.max(0f, Math.min(1f, (x - pad) / usable));
        int page = Math.round(frac * totalPages);
        setPageFromUser(page);
    }

    private void setPageFromUser(int page) {
        if (page == currentPage) return;
        currentPage = page;
        int ten = page / 10;
        if (ten != lastHapticTen) {
            lastHapticTen = ten;
            UiUtils.hapticTick(this);
        }
        setContentDescription("Page " + currentPage + " of " + totalPages);
        invalidate();
        if (listener != null) {
            listener.onPageChanged(currentPage);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float pad = UiUtils.dp(getContext(), 9f);
        float blockTop = UiUtils.dp(getContext(), 12f);
        float blockH = UiUtils.dp(getContext(), 28f);
        float blockBottom = blockTop + blockH;

        blockRect.set(pad, blockTop, w - pad, blockBottom);

        // Repeating vertical stripes inside page block
        canvas.save();
        canvas.clipRect(blockRect);
        canvas.drawRect(blockRect, stripeLightPaint);
        float stripeStep = UiUtils.dp(getContext(), 3f);
        float stripeW = UiUtils.dp(getContext(), 1f);
        for (float sx = pad + UiUtils.dp(getContext(), 2f); sx < w - pad; sx += stripeStep) {
            canvas.drawRect(sx, blockTop, sx + stripeW, blockBottom, stripeDarkPaint);
        }

        float pct = totalPages > 0 ? (float) currentPage / totalPages : 0f;
        float fillRight = pad + (w - 2f * pad) * pct;
        canvas.drawRect(pad, blockTop, fillRight, blockBottom, fillTintPaint);
        canvas.restore();

        canvas.drawRoundRect(blockRect, UiUtils.dp(getContext(), 2f), UiUtils.dp(getContext(), 2f), borderPaint);

        // Ink underline
        float lineY = UiUtils.dp(getContext(), 52f);
        canvas.drawLine(pad, lineY, fillRight, lineY, underlinePaint);

        // Draggable 18x50dp V-cut burgundy ribbon
        float ribW = UiUtils.dp(getContext(), 18f);
        float ribH = UiUtils.dp(getContext(), 50f);
        float ribLeft = fillRight - ribW / 2f;
        float ribRight = fillRight + ribW / 2f;
        float vNotchY = ribH * 0.78f;

        ribbonPath.reset();
        ribbonPath.moveTo(ribLeft, 0f);
        ribbonPath.lineTo(ribRight, 0f);
        ribbonPath.lineTo(ribRight, ribH);
        ribbonPath.lineTo(fillRight, vNotchY);
        ribbonPath.lineTo(ribLeft, ribH);
        ribbonPath.close();
        canvas.drawPath(ribbonPath, ribbonPaint);
    }
}
