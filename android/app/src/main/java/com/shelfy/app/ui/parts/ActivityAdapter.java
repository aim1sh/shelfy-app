package com.shelfy.app.ui.parts;

import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shelfy.app.R;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.repository.BookRepository;
import com.shelfy.app.data.repository.ReviewRepository;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.util.UiUtils;

import java.util.Locale;

public class ActivityAdapter extends ListAdapter<ActivityItem, ActivityAdapter.VH> {

    public interface Callbacks {
        void onAuthorClick(String uid);
        void onBookClick(String bookId);
        void onLikeClick(ActivityItem item, int position);
        void onCommentClick(ActivityItem item, Book book);
    }

    private final boolean compact;
    private final BookRepository bookRepo;
    private final ReviewRepository reviewRepo;
    private final Callbacks callbacks;

    public ActivityAdapter(boolean compact, BookRepository bookRepo, ReviewRepository reviewRepo, Callbacks callbacks) {
        super(DIFF);
        this.compact = compact;
        this.bookRepo = bookRepo;
        this.reviewRepo = reviewRepo;
        this.callbacks = callbacks;
    }

    private static final DiffUtil.ItemCallback<ActivityItem> DIFF = new DiffUtil.ItemCallback<ActivityItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ActivityItem a, @NonNull ActivityItem b) {
            return a.id.equals(b.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull ActivityItem a, @NonNull ActivityItem b) {
            return a.likesCount == b.likesCount && a.commentsCount == b.commentsCount && a.text.equals(b.text);
        }
    };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_card, parent, false);
        return new VH(v, compact);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ActivityItem a = getItem(position);
        Book b = bookRepo.getBookById(a.bookId);

        h.avatar.bind(a.authorName, a.authorTone, a.authorPhotoUrl);
        h.avatar.setOnClickListener(v -> callbacks.onAuthorClick(a.uid));
        h.authorArea.setOnClickListener(v -> callbacks.onAuthorClick(a.uid));

        String verb = verbFor(a.kind);
        SpannableString ss = new SpannableString(a.authorName + " " + verb);
        int ink = UiUtils.resolveColor(h.itemView.getContext(), R.attr.shelfyTextPrimary);
        int sepia = UiUtils.resolveColor(h.itemView.getContext(), R.attr.shelfyTextSecondary);
        ss.setSpan(new StyleSpan(Typeface.BOLD), 0, a.authorName.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ink), 0, a.authorName.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(sepia), a.authorName.length(), ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        h.authorLine.setText(ss);

        CharSequence relTime = DateUtils.getRelativeTimeSpanString(a.createdAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
        h.handleTime.setText("@" + a.authorHandle + " · " + relTime);
        h.milestoneFlag.setVisibility("milestone".equals(a.kind) ? View.VISIBLE : View.GONE);

        h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
        h.cover.setOnClickListener(v -> callbacks.onBookClick(b.id));
        h.bookTitle.setText(b.title);
        h.bookTitle.setOnClickListener(v -> callbacks.onBookClick(b.id));
        h.bookMeta.setText((b.author + " · " + b.year).toUpperCase(Locale.ROOT));

        if (a.rating != null && a.rating > 0) {
            h.stars.setVisibility(View.VISIBLE);
            h.stars.setValue(a.rating.floatValue());
        } else {
            h.stars.setVisibility(View.GONE);
        }

        if (a.meta != null && !a.meta.isEmpty()) {
            h.metaBadge.setVisibility(View.VISIBLE);
            h.metaBadge.setText(a.meta);
            if ("milestone".equals(a.kind)) {
                h.metaBadge.setBackgroundResource(R.drawable.bg_card_border);
                h.metaBadge.setPadding(UiUtils.dpInt(h.itemView.getContext(), 8), UiUtils.dpInt(h.itemView.getContext(), 4),
                        UiUtils.dpInt(h.itemView.getContext(), 8), UiUtils.dpInt(h.itemView.getContext(), 4));
                h.metaBadge.setTypeface(ResourcesCompat.getFont(h.itemView.getContext(), R.font.ibm_plex_mono_regular));
                h.metaBadge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.gold));
                h.metaBadge.setAllCaps(true);
                h.metaBadge.setTextSize(10.5f);
            } else {
                h.metaBadge.setBackground(null);
                h.metaBadge.setPadding(0, 0, 0, 0);
                h.metaBadge.setTypeface(ResourcesCompat.getFont(h.itemView.getContext(), R.font.lora_italic));
                h.metaBadge.setTextColor(sepia);
                h.metaBadge.setAllCaps(false);
                h.metaBadge.setTextSize(12.5f);
            }
        } else {
            h.metaBadge.setVisibility(View.GONE);
        }

        if (a.text != null && !a.text.isEmpty()) {
            h.text.setVisibility(View.VISIBLE);
            h.text.setText(a.text);
        } else {
            h.text.setVisibility(View.GONE);
        }

        boolean isLiked = reviewRepo.isLikedLocally(a.id);
        int burgundy = UiUtils.resolveColor(h.itemView.getContext(), R.attr.shelfyAccent);
        h.likeIcon.setImageResource(isLiked ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        h.likeIcon.setColorFilter(isLiked ? burgundy : sepia);
        h.likeCount.setTextColor(isLiked ? burgundy : sepia);
        h.likeCount.setText(UiUtils.fmtCount(a.likesCount + (isLiked ? 1 : 0)));
        h.likeBtn.setContentDescription(isLiked ? "Unlike" : "Like");
        h.likeBtn.setOnClickListener(v -> {
            UiUtils.hapticTick(v);
            if (UiUtils.animationsEnabled(v.getContext())) {
                h.likeIcon.animate().scaleX(1.32f).scaleY(1.32f).rotation(-8f).setDuration(150L)
                        .withEndAction(() -> h.likeIcon.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(200L).start())
                        .start();
            }
            callbacks.onLikeClick(a, h.getBindingAdapterPosition());
        });

        h.commentCount.setText(String.valueOf(a.commentsCount));
        h.commentBtn.setOnClickListener(v -> callbacks.onCommentClick(a, b));
    }

    private String verbFor(String kind) {
        switch (kind) {
            case "finished": return "finished";
            case "milestone": return "reached a milestone";
            case "shelved": return "shelved";
            case "started": return "began reading";
            default: return "reviewed";
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final AvatarView avatar;
        final View authorArea;
        final TextView authorLine;
        final TextView handleTime;
        final ImageView milestoneFlag;
        final BookCoverView cover;
        final TextView bookTitle;
        final TextView bookMeta;
        final StarsView stars;
        final TextView metaBadge;
        final TextView text;
        final View footer;
        final View likeBtn;
        final ImageView likeIcon;
        final TextView likeCount;
        final View commentBtn;
        final TextView commentCount;

        VH(View v, boolean compact) {
            super(v);
            avatar = v.findViewById(R.id.act_avatar);
            authorArea = v.findViewById(R.id.act_author_area);
            authorLine = v.findViewById(R.id.act_author_line);
            handleTime = v.findViewById(R.id.act_handle_time);
            milestoneFlag = v.findViewById(R.id.act_milestone_flag);
            cover = v.findViewById(R.id.act_cover);
            bookTitle = v.findViewById(R.id.act_book_title);
            bookMeta = v.findViewById(R.id.act_book_meta);
            stars = v.findViewById(R.id.act_stars);
            metaBadge = v.findViewById(R.id.act_meta_badge);
            text = v.findViewById(R.id.act_text);
            footer = v.findViewById(R.id.act_footer);
            likeBtn = v.findViewById(R.id.act_like_btn);
            likeIcon = v.findViewById(R.id.act_like_icon);
            likeCount = v.findViewById(R.id.act_like_count);
            commentBtn = v.findViewById(R.id.act_comment_btn);
            commentCount = v.findViewById(R.id.act_comment_count);

            int wPx = UiUtils.dpInt(v.getContext(), compact ? 58f : 70f);
            ViewGroup.LayoutParams lp = cover.getLayoutParams();
            lp.width = wPx;
            lp.height = Math.round(wPx * 1.5f);
            cover.setLayoutParams(lp);
            footer.setPadding(wPx + UiUtils.dpInt(v.getContext(), 16f), 0, 0, 0);

            if (compact) {
                text.setMaxLines(3);
                text.setEllipsize(TextUtils.TruncateAt.END);
            }
        }
    }
}
