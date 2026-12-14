package com.shelfy.app.ui.parts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.util.UiUtils;

import java.util.Locale;

public class CarouselAdapter extends ListAdapter<Book, CarouselAdapter.VH> {

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    private final int coverWidthDp;
    private final boolean showMeta;
    private final boolean showRank;
    private final OnBookClickListener listener;

    public CarouselAdapter(int coverWidthDp, boolean showMeta, boolean showRank, OnBookClickListener listener) {
        super(DIFF);
        this.coverWidthDp = coverWidthDp;
        this.showMeta = showMeta;
        this.showRank = showRank;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Book> DIFF = new DiffUtil.ItemCallback<Book>() {
        @Override
        public boolean areItemsTheSame(@NonNull Book a, @NonNull Book b) {
            return a.id.equals(b.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Book a, @NonNull Book b) {
            return a.title.equals(b.title) && a.rating == b.rating;
        }
    };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel_book, parent, false);
        return new VH(v, coverWidthDp);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Book b = getItem(position);
        holder.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
        holder.cover.setOnClickListener(v -> listener.onBookClick(b));

        if (showMeta) {
            holder.meta.setVisibility(View.VISIBLE);
            if (showRank) {
                holder.rank.setVisibility(View.VISIBLE);
                holder.rank.setText(String.format(Locale.US, "%02d", position + 1));
            } else {
                holder.rank.setVisibility(View.GONE);
            }
            holder.title.setText(b.title);
            holder.author.setText(b.author);
            holder.stars.setValue((float) b.rating);
            holder.rating.setText(String.format(Locale.US, "%.1f", b.rating));
        } else {
            holder.meta.setVisibility(View.GONE);
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final BookCoverView cover;
        final View meta;
        final TextView rank;
        final TextView title;
        final TextView author;
        final StarsView stars;
        final TextView rating;

        VH(View v, int coverWidthDp) {
            super(v);
            cover = v.findViewById(R.id.carousel_cover);
            meta = v.findViewById(R.id.carousel_meta);
            rank = v.findViewById(R.id.carousel_rank);
            title = v.findViewById(R.id.carousel_title);
            author = v.findViewById(R.id.carousel_author);
            stars = v.findViewById(R.id.carousel_stars);
            rating = v.findViewById(R.id.carousel_rating);

            int wPx = UiUtils.dpInt(v.getContext(), coverWidthDp);
            ViewGroup.LayoutParams lp = cover.getLayoutParams();
            lp.width = wPx;
            lp.height = Math.round(wPx * 1.5f);
            cover.setLayoutParams(lp);
            ViewGroup.LayoutParams mlp = meta.getLayoutParams();
            mlp.width = wPx;
            meta.setLayoutParams(mlp);
            stars.setStarSizeDp(10f);
        }
    }
}
