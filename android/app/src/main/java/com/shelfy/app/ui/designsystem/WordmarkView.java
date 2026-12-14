package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.AttributeSet;
import android.graphics.Typeface;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.shelfy.app.R;

/**
 * Renders "shelfy." in Playfair Display italic medium with an upright burgundy period.
 */
public class WordmarkView extends AppCompatTextView {

    public WordmarkView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public WordmarkView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public WordmarkView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        Typeface playfairItalic = ResourcesCompat.getFont(context, R.font.playfair_display_medium_italic);
        if (playfairItalic != null) {
            setTypeface(playfairItalic);
        }
        setLetterSpacing(-0.02f);
        setIncludeFontPadding(false);
        SpannableString ss = new SpannableString("shelfy.");
        int burgundy = ContextCompat.getColor(context, R.color.burgundy);
        ss.setSpan(new StyleSpan(Typeface.NORMAL), 6, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(burgundy), 6, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        setText(ss);
    }
}
