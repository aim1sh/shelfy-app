package com.shelfy.app.ui.designsystem;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

import java.util.Locale;

/**
 * Custom Canvas book cover with 10 geometric patterns, typographic title/author,
 * spine gradient, paper noise multiply, diagonal sheen, asymmetric corners, and press lift.
 */
public class BookCoverView extends View {

    private String title = "";
    private String author = "";
    private int bgColor = 0xFF34483B;
    private int fgColor = 0xFFE6D8BD;
    private int accentColor = 0xFFA4774F;
    private String pattern = "frame";
    private String serif = "display";
    private float fixedWidthPx = 0f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint artStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint artFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spineLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint noisePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint authorPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private final Path clipPath = new Path();
    private final Path artPath = new Path();
    private final RectF boundsRect = new RectF();
    private final float[] cornerRadii = new float[8];

    private Typeface displaySemibold;
    private Typeface brandSemibold;
    private Typeface monoRegular;

    @Nullable private StaticLayout titleLayout;
    @Nullable private StaticLayout authorLayout;
    private float titleTopY = 0f;
    private float titleSidePad = 0f;
    private float authorTopY = 0f;

    private int lastW = -1;
    private int lastH = -1;

    private static BitmapShader sharedNoiseShader;

    public BookCoverView(Context context) {
        this(context, null);
    }

    public BookCoverView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BookCoverView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.BookCoverView);
            fixedWidthPx = a.getDimension(R.styleable.BookCoverView_coverWidth, 0f);
            a.recycle();
        }
        init(context);
    }

    private void init(Context context) {
        displaySemibold = ResourcesCompat.getFont(context, R.font.cormorant_garamond_semibold);
        brandSemibold = ResourcesCompat.getFont(context, R.font.playfair_display_semibold);
        monoRegular = ResourcesCompat.getFont(context, R.font.ibm_plex_mono_regular);

        artStrokePaint.setStyle(Paint.Style.STROKE);
        artFillPaint.setStyle(Paint.Style.FILL);

        spineLinePaint.setColor(0x26FFFFFF);
        spineLinePaint.setStrokeWidth(UiUtils.dp(context, 1f));

        if (sharedNoiseShader == null) {
            Bitmap bm = BitmapFactory.decodeResource(context.getResources(), R.drawable.paper_noise);
            if (bm != null) {
                sharedNoiseShader = new BitmapShader(bm, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            }
        }
        if (sharedNoiseShader != null) {
            noisePaint.setShader(sharedNoiseShader);
            noisePaint.setAlpha(150);
            noisePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
        }

        float rLeft = UiUtils.dp(context, 1f);
        float rRight = UiUtils.dp(context, 3f);
        cornerRadii[0] = rLeft; cornerRadii[1] = rLeft;
        cornerRadii[2] = rRight; cornerRadii[3] = rRight;
        cornerRadii[4] = rRight; cornerRadii[5] = rRight;
        cornerRadii[6] = rLeft; cornerRadii[7] = rLeft;

        setElevation(UiUtils.dp(context, 5f));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            int ink = ContextCompat.getColor(context, R.color.ink);
            setOutlineAmbientShadowColor(ink);
            setOutlineSpotShadowColor(ink);
        }
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rRight);
            }
        });
        setClipToOutline(false);
    }

    public void setCover(String title, String author, String bgHex, String fgHex, String accentHex, String pattern, @Nullable String serif) {
        this.title = title != null ? title : "";
        this.author = author != null ? author : "";
        this.bgColor = parseColorSafe(bgHex, 0xFF34483B);
        this.fgColor = parseColorSafe(fgHex, 0xFFE6D8BD);
        this.accentColor = parseColorSafe(accentHex, 0xFFA4774F);
        this.pattern = pattern != null ? pattern : "plain";
        this.serif = serif != null ? serif : "display";

        bgPaint.setColor(this.bgColor);
        artStrokePaint.setColor(this.accentColor);
        artFillPaint.setColor(this.accentColor);
        titlePaint.setColor(this.fgColor);
        authorPaint.setColor(Color.argb(204, Color.red(this.fgColor), Color.green(this.fgColor), Color.blue(this.fgColor)));

        setContentDescription("Open " + this.title + " by " + this.author);
        rebuildTextLayouts(getWidth(), getHeight());
        invalidate();
    }

    private int parseColorSafe(String hex, int fallback) {
        if (hex == null || hex.isEmpty()) return fallback;
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w;
        if (fixedWidthPx > 0 && MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.EXACTLY) {
            w = Math.round(fixedWidthPx);
        } else {
            w = MeasureSpec.getSize(widthMeasureSpec);
            if (w <= 0) w = UiUtils.dpInt(getContext(), 96f);
        }
        int h = Math.round(w * 1.5f);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;

        boundsRect.set(0f, 0f, w, h);
        clipPath.reset();
        clipPath.addRoundRect(boundsRect, cornerRadii, Path.Direction.CW);

        float spineW = w * 0.07f;
        spinePaint.setShader(new LinearGradient(
                0f, 0f, spineW, 0f,
                new int[]{0x4D000000, 0x1A000000, 0x1AFFFFFF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));

        sheenPaint.setShader(new LinearGradient(
                0f, 0f, w, h,
                new int[]{0x1AFFFFFF, 0x00000000, 0x26000000},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));

        rebuildTextLayouts(w, h);
    }

    private void rebuildTextLayouts(int w, int h) {
        if (w <= 0 || h <= 0) return;
        lastW = w;
        lastH = h;

        titleSidePad = w * 0.11f;
        titleTopY = w * 0.14f;
        int availW = Math.max(1, Math.round(w - 2f * titleSidePad));

        boolean isLong = title.length() > 18;
        float minPx = UiUtils.sp(getContext(), 7f);
        float titleSize = Math.max(minPx, w * (isLong ? 0.105f : 0.135f));

        titlePaint.setTextSize(titleSize);
        titlePaint.setTypeface("brand".equals(serif) ? brandSemibold : displaySemibold);
        titlePaint.setLetterSpacing(0.01f);

        titleLayout = StaticLayout.Builder.obtain(title, 0, title.length(), titlePaint, availW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.02f)
                .setIncludePad(false)
                .build();

        float minAuthorWidth = UiUtils.dp(getContext(), 64f);
        if (w >= minAuthorWidth && !author.isEmpty()) {
            float authorSize = Math.max(UiUtils.sp(getContext(), 5f), w * 0.052f);
            authorPaint.setTextSize(authorSize);
            authorPaint.setTypeface(monoRegular);
            authorPaint.setLetterSpacing(0.14f);
            String upperAuthor = author.toUpperCase(Locale.ROOT);
            authorLayout = StaticLayout.Builder.obtain(upperAuthor, 0, upperAuthor.length(), authorPaint, availW)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setIncludePad(false)
                    .build();
            authorTopY = titleTopY + titleLayout.getHeight() + w * 0.06f;
        } else {
            authorLayout = null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (w != lastW || h != lastH) {
            rebuildTextLayouts(w, h);
        }

        int saveCount = canvas.save();
        canvas.clipPath(clipPath);

        // Background
        canvas.drawRect(0f, 0f, w, h, bgPaint);

        // Pattern in 100x150 virtual space
        canvas.save();
        canvas.scale(w / 100f, h / 150f);
        drawPattern(canvas);
        canvas.restore();

        // Title & Author
        if (titleLayout != null) {
            canvas.save();
            canvas.translate(titleSidePad, titleTopY);
            titleLayout.draw(canvas);
            canvas.restore();
        }
        if (authorLayout != null) {
            canvas.save();
            canvas.translate(titleSidePad, authorTopY);
            authorLayout.draw(canvas);
            canvas.restore();
        }

        // Left spine gradient + 1dp highlight line
        float spineW = w * 0.07f;
        canvas.drawRect(0f, 0f, spineW, h, spinePaint);
        canvas.drawLine(spineW, 0f, spineW, h, spineLinePaint);

        // Paper grain noise
        if (noisePaint.getShader() != null) {
            canvas.drawRect(0f, 0f, w, h, noisePaint);
        }

        // Diagonal sheen
        canvas.drawRect(0f, 0f, w, h, sheenPaint);

        canvas.restoreToCount(saveCount);
    }

    private void drawPattern(Canvas canvas) {
        artFillPaint.setAlpha(255);
        switch (pattern) {
            case "frame":
                artStrokePaint.setStrokeWidth(1f);
                canvas.drawRect(6f, 6f, 94f, 144f, artStrokePaint);
                artStrokePaint.setStrokeWidth(0.5f);
                canvas.drawRect(9f, 9f, 91f, 141f, artStrokePaint);
                artPath.reset();
                artPath.moveTo(50f, 92f);
                artPath.lineTo(54f, 98f);
                artPath.lineTo(50f, 104f);
                artPath.lineTo(46f, 98f);
                artPath.close();
                canvas.drawPath(artPath, artFillPaint);
                break;

            case "stripes":
                artFillPaint.setAlpha(217);
                for (int y = 100; y <= 124; y += 8) {
                    canvas.drawRect(0f, y, 100f, y + 3f, artFillPaint);
                }
                break;

            case "circle":
                artStrokePaint.setStrokeWidth(1.2f);
                canvas.drawCircle(50f, 96f, 26f, artStrokePaint);
                artFillPaint.setAlpha(230);
                canvas.drawCircle(50f, 96f, 18f, artFillPaint);
                break;

            case "diamond":
                artStrokePaint.setStrokeWidth(1.2f);
                artPath.reset();
                artPath.moveTo(50f, 70f);
                artPath.lineTo(76f, 100f);
                artPath.lineTo(50f, 130f);
                artPath.lineTo(24f, 100f);
                artPath.close();
                canvas.drawPath(artPath, artStrokePaint);
                artPath.reset();
                artPath.moveTo(50f, 82f);
                artPath.lineTo(66f, 100f);
                artPath.lineTo(50f, 118f);
                artPath.lineTo(34f, 100f);
                artPath.close();
                canvas.drawPath(artPath, artFillPaint);
                break;

            case "arch":
                artStrokePaint.setStrokeWidth(1.2f);
                artPath.reset();
                artPath.moveTo(26f, 140f);
                artPath.lineTo(26f, 96f);
                artPath.arcTo(26f, 72f, 74f, 120f, 180f, 180f, false);
                artPath.lineTo(74f, 140f);
                canvas.drawPath(artPath, artStrokePaint);

                artFillPaint.setAlpha(217);
                artPath.reset();
                artPath.moveTo(32f, 140f);
                artPath.lineTo(32f, 97f);
                artPath.arcTo(32f, 79f, 68f, 115f, 180f, 180f, false);
                artPath.lineTo(68f, 140f);
                artPath.close();
                canvas.drawPath(artPath, artFillPaint);
                break;

            case "band":
                canvas.drawRect(0f, 86f, 100f, 108f, artFillPaint);
                break;

            case "sun":
                artPath.reset();
                artPath.moveTo(18f, 128f);
                artPath.arcTo(18f, 96f, 82f, 160f, 180f, 180f, false);
                artPath.close();
                canvas.drawPath(artPath, artFillPaint);
                artStrokePaint.setStrokeWidth(1.2f);
                for (int i = 0; i < 9; i++) {
                    double angle = Math.PI + (i * Math.PI) / 8.0;
                    float x1 = (float) (50.0 + Math.cos(angle) * 38.0);
                    float y1 = (float) (128.0 + Math.sin(angle) * 38.0);
                    float x2 = (float) (50.0 + Math.cos(angle) * 46.0);
                    float y2 = (float) (128.0 + Math.sin(angle) * 46.0);
                    canvas.drawLine(x1, y1, x2, y2, artStrokePaint);
                }
                break;

            case "waves":
                artStrokePaint.setStrokeWidth(1.1f);
                for (int y = 96; y <= 128; y += 8) {
                    artPath.reset();
                    artPath.moveTo(0f, y);
                    artPath.quadTo(12.5f, y - 6f, 25f, y);
                    artPath.quadTo(37.5f, y + 6f, 50f, y);
                    artPath.quadTo(62.5f, y - 6f, 75f, y);
                    artPath.quadTo(87.5f, y + 6f, 100f, y);
                    canvas.drawPath(artPath, artStrokePaint);
                }
                break;

            case "grid":
                artStrokePaint.setStrokeWidth(0.7f);
                for (int i = 0; i < 5; i++) {
                    float x = 20f + i * 15f;
                    canvas.drawLine(x, 82f, x, 134f, artStrokePaint);
                }
                for (int i = 0; i < 4; i++) {
                    float y = 86f + i * 15f;
                    canvas.drawLine(20f, y, 80f, y, artStrokePaint);
                }
                canvas.drawRect(35f, 101f, 50f, 116f, artFillPaint);
                break;

            default: // plain
                artStrokePaint.setStrokeWidth(1.2f);
                canvas.drawLine(30f, 96f, 70f, 96f, artStrokePaint);
                break;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (isClickable() && UiUtils.animationsEnabled(getContext())) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    animate()
                            .translationY(-UiUtils.dp(getContext(), 4f))
                            .scaleX(0.985f)
                            .scaleY(0.985f)
                            .setDuration(250L)
                            .setInterpolator(UiUtils.EASE_PAGE)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animate()
                            .translationY(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(250L)
                            .setInterpolator(UiUtils.EASE_PAGE)
                            .start();
                    break;
            }
        }
        return super.onTouchEvent(event);
    }
}
