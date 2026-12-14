package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Custom 5-tab bottom navigation bar with double hairline top border,
 * translucent parchment background, 1.8-stroke active icons, and a dropping burgundy bookmark ribbon.
 */
public class ShelfyTabBar extends LinearLayout {

    public enum Tab {
        HOME, DISCOVER, SHELF, JOURNAL, PROFILE
    }

    public interface OnTabSelectListener {
        void onTabSelected(Tab tab);
    }

    private Tab activeTab = Tab.HOME;
    @Nullable private OnTabSelectListener listener;

    private final TabItem[] items = new TabItem[5];
    private final Paint rulePaint = new Paint();

    public ShelfyTabBar(@NonNull Context context) {
        this(context, null);
    }

    public ShelfyTabBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ShelfyTabBar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(HORIZONTAL);
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);
        setBackgroundColor(UiUtils.resolveColor(context, R.attr.shelfyBackgroundTranslucent));

        int padH = UiUtils.dpInt(context, 8f);
        setPadding(padH, UiUtils.dpInt(context, 6f), padH, UiUtils.dpInt(context, 6f));

        rulePaint.setColor(UiUtils.resolveColor(context, R.attr.shelfyRule));
        rulePaint.setStrokeWidth(UiUtils.dp(context, 1f));

        items[0] = createTab(Tab.HOME, getString(R.string.tab_home), R.drawable.ic_home, R.drawable.ic_home_active);
        items[1] = createTab(Tab.DISCOVER, getString(R.string.tab_discover), R.drawable.ic_compass, R.drawable.ic_compass_active);
        items[2] = createTab(Tab.SHELF, getString(R.string.tab_shelf), R.drawable.ic_shelf, R.drawable.ic_shelf_active);
        items[3] = createTab(Tab.JOURNAL, getString(R.string.tab_journal), R.drawable.ic_journal, R.drawable.ic_journal_active);
        items[4] = createTab(Tab.PROFILE, getString(R.string.tab_profile), R.drawable.ic_user, R.drawable.ic_user_active);

        for (TabItem item : items) {
            addView(item.root);
        }
        setActiveTab(Tab.HOME, false);
    }

    private String getString(int resId) {
        return getContext().getString(resId);
    }

    private TabItem createTab(Tab tab, String label, @DrawableRes int iconNormal, @DrawableRes int iconActive) {
        Context ctx = getContext();
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setClipChildren(false);
        col.setPadding(0, UiUtils.dpInt(ctx, 6f), 0, UiUtils.dpInt(ctx, 4f));
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        col.setLayoutParams(lp);
        col.setClickable(true);
        col.setFocusable(true);
        col.setContentDescription(label);

        RibbonNotchView ribbon = new RibbonNotchView(ctx);
        LayoutParams ribLp = new LayoutParams(UiUtils.dpInt(ctx, 14f), UiUtils.dpInt(ctx, 9f));
        ribLp.topMargin = -UiUtils.dpInt(ctx, 12f);
        ribLp.bottomMargin = UiUtils.dpInt(ctx, 2f);
        ribbon.setLayoutParams(ribLp);
        ribbon.setVisibility(INVISIBLE);
        col.addView(ribbon);

        ImageView icon = new ImageView(ctx);
        int iconSize = UiUtils.dpInt(ctx, 23f);
        LayoutParams iconLp = new LayoutParams(iconSize, iconSize);
        icon.setLayoutParams(iconLp);
        col.addView(icon);

        TextView text = new TextView(ctx);
        text.setText(label);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        text.setLetterSpacing(0.02f);
        LayoutParams textLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        textLp.topMargin = UiUtils.dpInt(ctx, 4f);
        text.setLayoutParams(textLp);
        col.addView(text);

        col.setOnClickListener(v -> {
            UiUtils.hapticTick(v);
            if (listener != null) {
                listener.onTabSelected(tab);
            }
        });

        return new TabItem(tab, col, ribbon, icon, text, iconNormal, iconActive);
    }

    public void setOnTabSelectListener(@Nullable OnTabSelectListener listener) {
        this.listener = listener;
    }

    public void setActiveTab(Tab tab, boolean animate) {
        boolean changed = this.activeTab != tab;
        this.activeTab = tab;
        int burgundy = UiUtils.resolveColor(getContext(), R.attr.shelfyAccent);
        int sepia = UiUtils.resolveColor(getContext(), R.attr.shelfyTextSecondary);
        Typeface semi = ResourcesCompat.getFont(getContext(), R.font.dm_sans_semibold);
        Typeface med = ResourcesCompat.getFont(getContext(), R.font.dm_sans_medium);

        for (TabItem item : items) {
            boolean on = item.tab == tab;
            item.root.setSelected(on);
            item.icon.setImageResource(on ? item.iconActive : item.iconNormal);
            item.icon.setColorFilter(on ? burgundy : sepia);
            item.text.setTextColor(on ? burgundy : sepia);
            item.text.setTypeface(on ? semi : med);
            if (on) {
                item.ribbon.setVisibility(VISIBLE);
                if (animate && changed) {
                    UiUtils.animateBookmarkDrop(item.ribbon);
                }
            } else {
                item.ribbon.setVisibility(INVISIBLE);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        // Double hairline top border
        rulePaint.setAlpha(255);
        canvas.drawLine(0f, 0f, w, 0f, rulePaint);
        rulePaint.setAlpha(153);
        float y2 = UiUtils.dp(getContext(), 3f);
        canvas.drawLine(0f, y2, w, y2, rulePaint);
    }

    private static class TabItem {
        final Tab tab;
        final LinearLayout root;
        final RibbonNotchView ribbon;
        final ImageView icon;
        final TextView text;
        final int iconNormal;
        final int iconActive;

        TabItem(Tab tab, LinearLayout root, RibbonNotchView ribbon, ImageView icon, TextView text, int iconNormal, int iconActive) {
            this.tab = tab;
            this.root = root;
            this.ribbon = ribbon;
            this.icon = icon;
            this.text = text;
            this.iconNormal = iconNormal;
            this.iconActive = iconActive;
        }
    }

    private static class RibbonNotchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        RibbonNotchView(Context context) {
            super(context);
            paint.setColor(ContextCompat.getColor(context, R.color.burgundy));
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            path.reset();
            path.moveTo(0f, 0f);
            path.lineTo(w, 0f);
            path.lineTo(w, h);
            path.lineTo(w * 0.5f, h * 0.65f);
            path.lineTo(0f, h);
            path.close();
            canvas.drawPath(path, paint);
        }
    }
}
