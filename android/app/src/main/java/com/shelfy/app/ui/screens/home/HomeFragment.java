package com.shelfy.app.ui.screens.home;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.databinding.FragmentHomeBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.InkProgressView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.ui.parts.ActivityAdapter;
import com.shelfy.app.ui.parts.CarouselAdapter;
import com.shelfy.app.util.UiUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends BaseFragment {

    private FragmentHomeBinding binding;
    private final RecyclerView.RecycledViewPool sharedPool = new RecyclerView.RecycledViewPool();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupMasthead();
        setupReadingSection();
        setupTrendingSection();
        setupQuoteOfDay();
        setupCommunitySection();
        setupRecommendations();
    }

    private void setupMasthead() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE · dd MMMM", Locale.ENGLISH);
        binding.homeDateLabel.setText(fmt.format(new Date()).toUpperCase(Locale.ENGLISH));

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String part = hour < 12 ? "morning" : (hour < 18 ? "afternoon" : "evening");
        String full = "Good " + part + ",\nreader.";
        SpannableString ss = new SpannableString(full);
        int idx = full.indexOf("reader.");
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        ss.setSpan(new StyleSpan(Typeface.ITALIC), idx, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(burgundy), idx, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.homeGreeting.setText(ss);

        binding.homeBellBtn.setOnClickListener(v -> navigateTo(R.id.notificationsFragment, null));
        vm().getUnreadCount().observe(getViewLifecycleOwner(), count -> {
            int n = count != null ? count : 0;
            binding.homeBellBadge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
            binding.homeBellBtn.setContentDescription(n > 0 ? "Notifications, " + n + " unread" : "Notifications");
        });
    }

    private void setupReadingSection() {
        binding.homeSecReading.setOnActionClickListener(v -> navigateTo(R.id.shelfFragment, null));
        binding.homeReadingRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.homeReadingRv.setRecycledViewPool(sharedPool);
        new PagerSnapHelper().attachToRecyclerView(binding.homeReadingRv);

        ReadingAdapter adapter = new ReadingAdapter();
        binding.homeReadingRv.setAdapter(adapter);

        vm().getShelf().observe(getViewLifecycleOwner(), res -> {
            List<ReadingPair> reading = new ArrayList<>();
            if (res != null && res.data != null) {
                for (Map.Entry<String, ShelfItem> e : res.data.entrySet()) {
                    if ("reading".equals(e.getValue().status)) {
                        reading.add(new ReadingPair(vm().bookRepo.getBookById(e.getKey()), e.getValue().currentPage));
                    }
                }
            }
            binding.homeNightstandCount.setText(getResources().getQuantityString(
                    R.plurals.books_open_nightstand, reading.size(), reading.size()));
            binding.homeReadingEmpty.setVisibility(reading.isEmpty() ? View.VISIBLE : View.GONE);
            binding.homeReadingRv.setVisibility(reading.isEmpty() ? View.GONE : View.VISIBLE);
            adapter.submit(reading);
        });
    }

    private void setupTrendingSection() {
        binding.homeSecTrending.setOnActionClickListener(v -> openDiscoverGenre(null));
        binding.homeTrendingRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.homeTrendingRv.setRecycledViewPool(sharedPool);

        CarouselAdapter adapter = new CarouselAdapter(112, true, true, book -> openBook(book.id));
        binding.homeTrendingRv.setAdapter(adapter);

        vm().getBooks().observe(getViewLifecycleOwner(), res -> {
            List<Book> trending = new ArrayList<>();
            for (String id : Arrays.asList("james", "piranesi", "secret", "orbital", "rebecca", "intermezzo")) {
                trending.add(vm().bookRepo.getBookById(id));
            }
            adapter.submitList(trending);
        });
    }

    private void setupQuoteOfDay() {
        binding.homeQotdText.setText(SeedData.QOTD_TEXT);
        binding.homeQotdAuthor.setText("— " + SeedData.QOTD_AUTHOR.toUpperCase(Locale.ROOT) + ", " + SeedData.QOTD_SOURCE);

        vm().getSavedQuotes().observe(getViewLifecycleOwner(), res -> {
            boolean saved = false;
            if (res != null && res.data != null) {
                for (SavedQuote q : res.data) {
                    if ("qotd".equals(q.id)) {
                        saved = true;
                        break;
                    }
                }
            }
            int color = ContextCompat.getColor(requireContext(), saved ? R.color.forest : R.color.burgundy);
            binding.homeQotdIcon.setImageResource(saved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            binding.homeQotdIcon.setColorFilter(color);
            binding.homeQotdLabel.setText(saved ? "Saved to journal" : "Keep this quote");
            binding.homeQotdLabel.setTextColor(color);

            final boolean isSavedNow = saved;
            binding.homeQotdSave.setOnClickListener(v -> {
                UiUtils.hapticTick(v);
                String uid = vm().authRepo.getCurrentUid();
                if (uid == null) return;
                SavedQuote q = new SavedQuote("qotd", SeedData.QOTD_TEXT, "middlemarch", 0, System.currentTimeMillis());
                vm().journalRepo.toggleSavedQuote(uid, q, isSavedNow,
                        () -> {
                            if (!isSavedNow) UiUtils.animateBookmarkDrop(binding.homeQotdIcon);
                            showToast(isSavedNow ? "Removed from your quotes" : "Saved to your commonplace book");
                        },
                        this::showErrorToast);
            });
        });
    }

    private void setupCommunitySection() {
        binding.homeSecCommunity.setOnActionClickListener(v -> navigateTo(R.id.communityFragment, null));
        binding.homeActivityRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.homeActivityRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        ActivityAdapter adapter = new ActivityAdapter(true, vm().bookRepo, vm().reviewRepo, new ActivityAdapter.Callbacks() {
            @Override public void onAuthorClick(String uid) { openReaderProfile(uid); }
            @Override public void onBookClick(String bookId) { openBook(bookId); }
            @Override public void onLikeClick(ActivityItem item, int position) {
                vm().reviewRepo.toggleLikeOptimistic("activity", item.id, vm().authRepo.getCurrentUid(),
                        () -> showErrorToast("Could not update like"));
                binding.homeActivityRv.getAdapter().notifyItemChanged(position);
            }
            @Override public void onCommentClick(ActivityItem item, Book book) {
                MainActivity a = mainActivity();
                if (a != null) a.openCommentsSheet("activity", item.id, book.title, item.uid, book.id);
            }
        });
        binding.homeActivityRv.setAdapter(adapter);
        adapter.submitList(SeedData.getActivity().subList(0, 3));
    }

    private void setupRecommendations() {
        binding.homeRecsRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.homeRecsRv.setRecycledViewPool(sharedPool);
        List<RecItem> recs = Arrays.asList(
                new RecItem("secret", "Because you loved Stoner"),
                new RecItem("master", "Readers of Piranesi also kept"),
                new RecItem("sargasso", "A companion to Jane Eyre"),
                new RecItem("trumpet", "A hidden gem for the curious")
        );
        binding.homeRecsRv.setAdapter(new RecAdapter(recs));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class ReadingPair {
        final Book book;
        final int page;
        ReadingPair(Book book, int page) { this.book = book; this.page = page; }
    }

    private class ReadingAdapter extends RecyclerView.Adapter<ReadingAdapter.VH> {
        private List<ReadingPair> items = new ArrayList<>();
        void submit(List<ReadingPair> list) { this.items = list; notifyDataSetChanged(); }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_reading, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ReadingPair p = items.get(position);
            Book b = p.book;
            h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            h.cover.setOnClickListener(v -> openBook(b.id));
            h.title.setText(b.title);
            h.title.setOnClickListener(v -> openBook(b.id));
            h.author.setText(b.author);
            h.pages.setText("p. " + p.page + " / " + b.pages);
            float frac = b.pages > 0 ? (float) p.page / b.pages : 0f;
            h.pct.setText(Math.round(frac * 100) + "%");
            h.progress.setProgress(frac, true);
            h.updateBtn.setOnClickListener(v -> openProgress(b.id));
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            final BookCoverView cover;
            final TextView title, author, pages, pct;
            final InkProgressView progress;
            final View updateBtn;
            VH(View v) {
                super(v);
                cover = v.findViewById(R.id.reading_cover);
                title = v.findViewById(R.id.reading_title);
                author = v.findViewById(R.id.reading_author);
                pages = v.findViewById(R.id.reading_pages);
                pct = v.findViewById(R.id.reading_pct);
                progress = v.findViewById(R.id.reading_progress);
                updateBtn = v.findViewById(R.id.reading_update_btn);
            }
        }
    }

    private static class RecItem {
        final String bookId, why;
        RecItem(String bookId, String why) { this.bookId = bookId; this.why = why; }
    }

    private class RecAdapter extends RecyclerView.Adapter<RecAdapter.VH> {
        private final List<RecItem> recs;
        RecAdapter(List<RecItem> recs) { this.recs = recs; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_rec, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            RecItem r = recs.get(position);
            Book b = vm().bookRepo.getBookById(r.bookId);
            h.why.setText(r.why);
            h.year.setText(String.valueOf(b.year));
            h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            h.title.setText(b.title);
            h.author.setText(b.author);
            h.stars.setValue((float) b.rating);
            h.blurb.setText(b.blurb);
            h.itemView.setOnClickListener(v -> openBook(b.id));
        }

        @Override
        public int getItemCount() { return recs.size(); }

        class VH extends RecyclerView.ViewHolder {
            final TextView why, year, title, author, blurb;
            final BookCoverView cover;
            final StarsView stars;
            VH(View v) {
                super(v);
                why = v.findViewById(R.id.rec_why);
                year = v.findViewById(R.id.rec_year);
                cover = v.findViewById(R.id.rec_cover);
                title = v.findViewById(R.id.rec_title);
                author = v.findViewById(R.id.rec_author);
                stars = v.findViewById(R.id.rec_stars);
                blurb = v.findViewById(R.id.rec_blurb);
            }
        }
    }
}
