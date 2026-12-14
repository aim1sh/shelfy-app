package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

/**
 * Editorial section header: "No. 01" gold mono + kicker + hairline, then 27sp Cormorant title + underlined action.
 */
public class SectionHeaderView extends LinearLayout {

    private final TextView noView;
    private final TextView kickerView;
    private final TextView titleView;
    private final TextView actionView;

    public SectionHeaderView(Context context) {
        this(context, null);
    }

    public SectionHeaderView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SectionHeaderView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        int padH = UiUtils.dpInt(context, 24f);
        setPadding(padH, 0, padH, UiUtils.dpInt(context, 16f));

        LayoutInflater.from(context).inflate(R.layout.view_section_header, this, true);
        noView = findViewById(R.id.section_no);
        kickerView = findViewById(R.id.section_kicker);
        titleView = findViewById(R.id.section_title);
        actionView = findViewById(R.id.section_action);
        actionView.setPaintFlags(actionView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.SectionHeaderView);
            setNo(a.getString(R.styleable.SectionHeaderView_sectionNo));
            setKicker(a.getString(R.styleable.SectionHeaderView_sectionKicker));
            setTitle(a.getString(R.styleable.SectionHeaderView_sectionTitle));
            setAction(a.getString(R.styleable.SectionHeaderView_sectionAction));
            a.recycle();
        }
    }

    public void setNo(@Nullable String no) {
        if (no == null || no.isEmpty()) {
            noView.setVisibility(View.GONE);
        } else {
            noView.setText("No. " + no);
            noView.setVisibility(View.VISIBLE);
        }
    }

    public void setKicker(@Nullable String kicker) {
        if (kicker == null || kicker.isEmpty()) {
            kickerView.setVisibility(View.GONE);
        } else {
            kickerView.setText(kicker);
            kickerView.setVisibility(View.VISIBLE);
        }
    }

    public void setTitle(@Nullable String title) {
        titleView.setText(title != null ? title : "");
    }

    public void setAction(@Nullable String action) {
        if (action == null || action.isEmpty()) {
            actionView.setVisibility(View.GONE);
        } else {
            actionView.setText(action);
            actionView.setVisibility(View.VISIBLE);
        }
    }

    public void setOnActionClickListener(@Nullable OnClickListener listener) {
        actionView.setOnClickListener(listener);
    }
}
