package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Dashed rule border empty state with circled gold icon, italic Cormorant title, Lora body, and optional outline button.
 */
public class EmptyStateView extends LinearLayout {

    private final ImageView iconView;
    private final TextView titleView;
    private final TextView bodyView;
    private final MaterialButton actionButton;

    public EmptyStateView(Context context) {
        this(context, null);
    }

    public EmptyStateView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public EmptyStateView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setBackgroundResource(R.drawable.bg_dashed_border);
        int padH = UiUtils.dpInt(context, 24f);
        int padV = UiUtils.dpInt(context, 40f);
        setPadding(padH, padV, padH, padV);

        LayoutInflater.from(context).inflate(R.layout.view_empty_state, this, true);
        iconView = findViewById(R.id.empty_icon);
        titleView = findViewById(R.id.empty_title);
        bodyView = findViewById(R.id.empty_body);
        actionButton = findViewById(R.id.empty_action);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.EmptyStateView);
            int iconRes = a.getResourceId(R.styleable.EmptyStateView_emptyIcon, R.drawable.ic_book);
            iconView.setImageResource(iconRes);
            setTitle(a.getString(R.styleable.EmptyStateView_emptyTitle));
            setBody(a.getString(R.styleable.EmptyStateView_emptyBody));
            setAction(a.getString(R.styleable.EmptyStateView_emptyAction), null);
            a.recycle();
        } else {
            iconView.setImageResource(R.drawable.ic_book);
        }
    }

    public void setIcon(@DrawableRes int iconRes) {
        iconView.setImageResource(iconRes);
    }

    public void setTitle(@Nullable String title) {
        titleView.setText(title != null ? title : "");
    }

    public void setBody(@Nullable String body) {
        bodyView.setText(body != null ? body : "");
    }

    public void setAction(@Nullable String label, @Nullable OnClickListener listener) {
        if (label == null || label.isEmpty()) {
            actionButton.setVisibility(GONE);
        } else {
            actionButton.setText(label);
            actionButton.setVisibility(VISIBLE);
            actionButton.setOnClickListener(listener);
        }
    }
}
