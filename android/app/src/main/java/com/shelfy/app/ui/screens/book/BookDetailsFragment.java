package com.shelfy.app.ui.screens.book;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.MutableLiveData;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;
import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.ReadingList;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.Review;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.repository.ShelfRepository;
import com.shelfy.app.databinding.FragmentBookDetailsBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.ui.parts.CarouselAdapter;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class BookDetailsFragment extends BaseFragment {

    private FragmentBookDetailsBinding binding;
    private Book book;
    private boolean expandedDesc = false;
    private final Set<Integer> revealedSpoilers = new HashSet<>();
    private final Set<String> addedLists = new HashSet<>();
    private final Set<String> savedQuoteIds = new HashSet<>();
    private ListenerRegistration reviewsReg;
    private final MutableLiveData<Resource<List<Review>>> reviewsLive = new MutableLiveData<>();
    private ReviewAdapter reviewAdapter;
    private QuoteAdapter quoteAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBookDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String bookId = getArguments() != null ? getArguments().getString("bookId", "remains") : "remains";
        book = vm().bookRepo.getBookById(bookId);

        setupTopBar();
        bindHeroAndMeta();
        setupCatalogueCard();
        setupStatsAndHistogram();
        setupQuotes();
        setupReviews();
        setupLists();
        setupSimilar();
        observeShelfAndRatings();
    }

    private void setupTopBar() {
        View topBar = binding.bookTopbar.getRoot();
        ((TextView) topBar.findViewById(R.id.top_bar_kicker)).setText("Book Dossier");
        topBar.findViewById(R.id.top_bar_kicker).setVisibility(View.VISIBLE);
        ((TextView) topBar.findViewById(R.id.top_bar_title)).setText(book.title);
        topBar.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());

        LinearLayout right = topBar.findViewById(R.id.top_bar_right);
        ImageButton share = makeTopIconBtn(R.drawable.ic_share, "Share");
        share.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Shelfy Book", book.title + " by " + book.author));
            }
            showToast("Link copied to clipboard");
        });
        ImageButton plus = makeTopIconBtn(R.drawable.ic_plus, "Add to shelf");
        plus.setOnClickListener(v -> {
            MainActivity a = mainActivity();
            if (a != null) a.openShelfSheet(book.id);
        });
        right.addView(share);
        right.addView(plus);
    }

    private ImageButton makeTopIconBtn(int iconRes, String desc) {
        ImageButton b = new ImageButton(requireContext());
        int sz = UiUtils.dpInt(requireContext(), 44f);
        b.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
        b.setBackgroundResource(android.R.color.transparent);
        b.setImageResource(iconRes);
        b.setColorFilter(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
        b.setContentDescription(desc);
        return b;
    }

    private void bindHeroAndMeta() {
        binding.bookHeroCover.setCover(book.title, book.author, book.cover.bg, book.cover.fg, book.cover.accent, book.cover.pattern, book.cover.serif);
        binding.bookTitle.setText(book.title);
        binding.bookAuthor.setText("by " + book.author);
        binding.bookYear.setText(String.valueOf(book.year));
        binding.bookGenre.setText(book.genre);
        binding.bookGenre.setPaintFlags(binding.bookGenre.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.bookGenre.setOnClickListener(v -> openDiscoverGenre(book.genre));
        binding.bookPages.setText(book.pages + " pp");

        binding.bookStatRating.setText(String.format(Locale.US, "%.1f", book.rating));
        binding.bookStatStars.setValue((float) book.rating);
        binding.bookStatStars.setStarSizeDp(10f);
        binding.bookStatRatingsCount.setText(UiUtils.fmtCount(book.ratingsCount));
        binding.bookStatReviewsCount.setText(UiUtils.fmtCount(book.reviewsCount));

        binding.bookStarInput.setOnRatingChangeListener(rating -> {
            String uid = vm().authRepo.getCurrentUid();
            if (uid != null) vm().shelfRepo.setRating(uid, book.id, rating);
            if (rating > 0f) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (isAdded()) openReview(book.id);
                }, 380L);
            }
        });

        binding.bookBlurb.setText(book.blurb);
        binding.bookDescription.setText(book.description);
        binding.bookReadMore.setPaintFlags(binding.bookReadMore.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.bookReadMore.setOnClickListener(v -> {
            expandedDesc = !expandedDesc;
            binding.bookDescription.setMaxLines(expandedDesc ? Integer.MAX_VALUE : 4);
            binding.bookReadMore.setText(expandedDesc ? "Show less" : "Read more");
        });

        binding.bookBottomReview.setOnClickListener(v -> openReview(book.id));
    }

    private void setupCatalogueCard() {
        binding.bookCallNumber.setText(book.getCallNumber());
        String[][] rows = {
                {"Publisher", book.publisher},
                {"First published", String.valueOf(book.year)},
                {"Length", book.pages + " pages"},
                {"Shelved under", book.genre}
        };
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int rule = UiUtils.resolveColor(requireContext(), R.attr.shelfyRule);

        for (int i = 0; i < rows.length; i++) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(UiUtils.dpInt(requireContext(), 16f), UiUtils.dpInt(requireContext(), 8f),
                    UiUtils.dpInt(requireContext(), 16f), UiUtils.dpInt(requireContext(), 8f));
            TextView k = new TextView(requireContext());
            k.setText(rows[i][0].toUpperCase(Locale.ROOT));
            k.setTextColor(sepia);
            k.setTextSize(11.5f);
            k.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView val = new TextView(requireContext());
            val.setText(rows[i][1]);
            val.setTextColor(ink);
            val.setTextSize(11.5f);
            row.addView(k);
            row.addView(val);
            binding.bookCatalogueRows.addView(row);
            if (i < rows.length - 1) {
                View div = new View(requireContext());
                div.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), 1f)));
                div.setBackgroundColor(rule);
                binding.bookCatalogueRows.addView(div);
            }
        }
    }

    private void setupStatsAndHistogram() {
        binding.statHaveRead.setText(UiUtils.fmtCount(Math.round(book.ratingsCount * 1.6f)));
        binding.statReadingNow.setText(UiUtils.fmtCount(Math.round(book.ratingsCount * 0.08f)));
        binding.statWantRead.setText(UiUtils.fmtCount(Math.round(book.ratingsCount * 2.3f)));

        double[] base = {0.62, 0.24, 0.09, 0.03, 0.02};
        int forest = ContextCompat.getColor(requireContext(), R.color.forest);
        int cream = UiUtils.resolveColor(requireContext(), R.attr.shelfySurface);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        for (int i = 0; i < 5; i++) {
            double v = i == 0 ? base[i] - (5.0 - book.rating) * 0.3 : base[i] + (5.0 - book.rating) * 0.07;
            double pct = Math.max(0.02, Math.min(1.0, v));

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, UiUtils.dpInt(requireContext(), 3f), 0, UiUtils.dpInt(requireContext(), 3f));

            TextView starLabel = new TextView(requireContext());
            starLabel.setText((5 - i) + "★");
            starLabel.setTextColor(sepia);
            starLabel.setTextSize(11f);
            starLabel.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 28f), ViewGroup.LayoutParams.WRAP_CONTENT));

            android.widget.FrameLayout barBg = new android.widget.FrameLayout(requireContext());
            barBg.setBackgroundColor(cream);
            barBg.setLayoutParams(new LinearLayout.LayoutParams(0, UiUtils.dpInt(requireContext(), 8f), 1f));
            View barFill = new View(requireContext());
            barFill.setBackgroundColor(forest);
            barBg.addView(barFill, new android.widget.FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
            barBg.post(() -> {
                ViewGroup.LayoutParams lp = barFill.getLayoutParams();
                lp.width = Math.max(4, Math.round(barBg.getWidth() * (float) pct));
                barFill.setLayoutParams(lp);
            });

            TextView pctLabel = new TextView(requireContext());
            pctLabel.setText(Math.round(Math.max(0.01, v) * 100) + "%");
            pctLabel.setTextColor(sepia);
            pctLabel.setTextSize(11f);
            pctLabel.setGravity(Gravity.END);
            pctLabel.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 36f), ViewGroup.LayoutParams.WRAP_CONTENT));

            row.addView(starLabel);
            row.addView(barBg);
            row.addView(pctLabel);
            binding.bookHistogram.addView(row);
        }
    }

    private void setupQuotes() {
        binding.bookSecQuotes.setKicker(book.quotes.size() + " highlighted");
        binding.bookQuotesRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        quoteAdapter = new QuoteAdapter();
        binding.bookQuotesRv.setAdapter(quoteAdapter);

        vm().getSavedQuotes().observe(getViewLifecycleOwner(), res -> {
            savedQuoteIds.clear();
            if (res != null && res.data != null) {
                for (SavedQuote q : res.data) savedQuoteIds.add(q.id);
            }
            quoteAdapter.notifyDataSetChanged();
        });
    }

    private void setupReviews() {
        binding.bookSecReviews.setOnActionClickListener(v -> openReview(book.id));
        binding.bookReviewsRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.bookReviewsRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        reviewAdapter = new ReviewAdapter();
        binding.bookReviewsRv.setAdapter(reviewAdapter);

        reviewsReg = vm().reviewRepo.observeBookReviews(book.id, reviewsLive);
        reviewsLive.observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                String uid = vm().authRepo.getCurrentUid();
                Review mine = null;
                List<Review> others = new ArrayList<>();
                for (Review r : res.data) {
                    if (uid != null && uid.equals(r.uid)) mine = r;
                    else others.add(r);
                }
                if (mine != null) {
                    binding.bookMyReviewBox.setVisibility(View.VISIBLE);
                    UserProfile p = vm().getProfileValue();
                    binding.bookMyRevAvatar.bind(p != null ? p.name : "Me", p != null ? p.tone : "#713b42", p != null ? p.photoUrl : null);
                    binding.bookMyRevStars.setValue((float) mine.rating);
                    binding.bookMyRevStars.setStarSizeDp(11f);
                    binding.bookMyRevText.setText(mine.text);
                    binding.bookMyRevEdit.setOnClickListener(v -> openReview(book.id));
                    binding.bookBottomReview.setText("Edit your review");
                } else {
                    binding.bookMyReviewBox.setVisibility(View.GONE);
                    binding.bookBottomReview.setText("Rate & Review");
                }
                reviewAdapter.submit(others);
            }
        });
    }

    private void setupLists() {
        List<ReadingList> lists = SeedData.getDemoLists();
        LayoutInflater inf = LayoutInflater.from(requireContext());
        int forest = ContextCompat.getColor(requireContext(), R.color.forest);
        int parchment = ContextCompat.getColor(requireContext(), R.color.parchment);
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);

        for (ReadingList l : lists) {
            View row = inf.inflate(R.layout.item_shelf_status_row, binding.bookListsContainer, false);
            row.findViewById(R.id.row_icon).setVisibility(View.GONE);
            TextView title = row.findViewById(R.id.row_label);
            ImageView check = row.findViewById(R.id.row_check);
            title.setText(l.title + " · " + l.bookIds.size() + " books");
            check.setVisibility(View.VISIBLE);

            Runnable renderState = () -> {
                boolean on = l.bookIds.contains(book.id) || addedLists.contains(l.title);
                if (on) {
                    check.setImageResource(R.drawable.ic_check);
                    check.setColorFilter(forest);
                } else {
                    check.setImageResource(R.drawable.ic_plus);
                    check.setColorFilter(burgundy);
                }
            };
            renderState.run();

            row.setOnClickListener(v -> {
                if (l.bookIds.contains(book.id)) return;
                if (addedLists.contains(l.title)) {
                    addedLists.remove(l.title);
                    showToast("Removed from “" + l.title + "”");
                } else {
                    addedLists.add(l.title);
                    showToast("Added to “" + l.title + "”");
                }
                renderState.run();
            });
            binding.bookListsContainer.addView(row);
        }
    }

    private void setupSimilar() {
        List<Book> similar = new ArrayList<>();
        for (Book x : vm().bookRepo.getCachedBooks()) {
            if (!x.id.equals(book.id) && (x.genre.equals(book.genre) || Math.abs(x.year - book.year) < 25)) {
                similar.add(x);
                if (similar.size() >= 6) break;
            }
        }
        binding.bookSimilarRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        CarouselAdapter adapter = new CarouselAdapter(100, true, false, b -> openBook(b.id));
        binding.bookSimilarRv.setAdapter(adapter);
        adapter.submitList(similar);
    }

    private void observeShelfAndRatings() {
        vm().getShelf().observe(getViewLifecycleOwner(), res -> {
            ShelfItem item = res != null && res.data != null ? res.data.get(book.id) : null;
            String status = item != null ? item.status : null;
            double mine = item != null ? item.rating : 0.0;
            int page = item != null ? item.currentPage : 0;

            binding.bookRatingLabel.setText(mine > 0 ? "Your rating" : "Tap to rate & review");
            binding.bookStarInput.setValue((float) mine);

            boolean want = "want".equals(status);
            if (want && binding.bookWantRibbon.getVisibility() != View.VISIBLE) {
                binding.bookWantRibbon.setVisibility(View.VISIBLE);
                UiUtils.animateBookmarkDrop(binding.bookWantRibbon);
            } else if (!want) {
                binding.bookWantRibbon.setVisibility(View.GONE);
            }

            binding.bookBottomWant.setImageResource(want ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            binding.bookBottomWant.setColorFilter(want
                    ? ContextCompat.getColor(requireContext(), R.color.burgundy)
                    : UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
            binding.bookBottomWant.setOnClickListener(v -> toggleStatus("want", status));

            if ("reading".equals(status)) {
                binding.bookProgressRow.setVisibility(View.VISIBLE);
                binding.bookProgressText.setText("On page " + page + " of " + book.pages);
                binding.bookProgressRow.setOnClickListener(v -> openProgress(book.id));
            } else {
                binding.bookProgressRow.setVisibility(View.GONE);
            }

            renderStatusGrid(status);
        });
    }

    private void renderStatusGrid(@Nullable String currentStatus) {
        binding.bookStatusGrid.removeAllViews();
        String[] keys = {"want", "reading", "read", "dnf"};
        int[] icons = {R.drawable.ic_bookmark, R.drawable.ic_book, R.drawable.ic_check, R.drawable.ic_x};
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int parchment = ContextCompat.getColor(requireContext(), R.color.parchment);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);

        for (int i = 0; i < keys.length; i++) {
            String st = keys[i];
            boolean on = st.equals(currentStatus);

            LinearLayout btn = new LinearLayout(requireContext());
            btn.setOrientation(LinearLayout.HORIZONTAL);
            btn.setGravity(Gravity.CENTER_VERTICAL);
            btn.setPadding(UiUtils.dpInt(requireContext(), 14f), 0, UiUtils.dpInt(requireContext(), 14f), 0);
            btn.setBackgroundColor(on ? burgundy : UiUtils.resolveColor(requireContext(), R.attr.shelfyBackground));
            if (!on) btn.setBackgroundResource(R.drawable.bg_card_border);

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = UiUtils.dpInt(requireContext(), 48f);
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 4f),
                    UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 4f));
            btn.setLayoutParams(glp);

            ImageView iv = new ImageView(requireContext());
            int isz = UiUtils.dpInt(requireContext(), 17f);
            iv.setLayoutParams(new LinearLayout.LayoutParams(isz, isz));
            iv.setImageResource(on && "want".equals(st) ? R.drawable.ic_bookmark_filled : icons[i]);
            iv.setColorFilter(on ? parchment : ink);

            TextView tv = new TextView(requireContext());
            tv.setText(ShelfRepository.statusLabel(st));
            tv.setTextColor(on ? parchment : ink);
            tv.setTextSize(13f);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMarginStart(UiUtils.dpInt(requireContext(), 10f));
            tv.setLayoutParams(tlp);

            btn.addView(iv);
            btn.addView(tv);
            btn.setOnClickListener(v -> toggleStatus(st, currentStatus));
            binding.bookStatusGrid.addView(btn);
        }
    }

    private void toggleStatus(String target, @Nullable String current) {
        UiUtils.hapticTick(binding.bookStatusGrid);
        String uid = vm().authRepo.getCurrentUid();
        if (uid == null) return;
        if (target.equals(current)) {
            vm().shelfRepo.setStatus(uid, vm().getProfileValue(), book, null, null, null);
            showToast("Removed from " + ShelfRepository.statusLabel(target));
        } else {
            vm().shelfRepo.setStatus(uid, vm().getProfileValue(), book, target, null, null);
            showToast("Shelved under " + ShelfRepository.statusLabel(target));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reviewsReg != null) {
            reviewsReg.remove();
            reviewsReg = null;
        }
        binding = null;
    }

    private class QuoteAdapter extends RecyclerView.Adapter<QuoteAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quote_card, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            String qText = book.quotes.get(position);
            String key = book.id + "-q" + position;
            boolean kept = savedQuoteIds.contains(key);
            h.text.setText(qText);
            h.highlights.setText("Highlighted by " + UiUtils.fmtCount(Math.max(100, 1200 - position * 430)));
            h.btn.setImageResource(kept ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            h.btn.setColorFilter(kept
                    ? ContextCompat.getColor(requireContext(), R.color.burgundy)
                    : UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary));
            h.btn.setOnClickListener(v -> {
                String uid = vm().authRepo.getCurrentUid();
                if (uid == null) return;
                SavedQuote sq = new SavedQuote(key, qText, book.id, 0, System.currentTimeMillis());
                vm().journalRepo.toggleSavedQuote(uid, sq, kept,
                        () -> showToast(kept ? "Quote removed" : "Quote saved to your journal"),
                        BookDetailsFragment.this::showErrorToast);
            });
        }

        @Override
        public int getItemCount() { return book.quotes.size(); }

        class VH extends RecyclerView.ViewHolder {
            final TextView text, highlights;
            final ImageButton btn;
            VH(View v) {
                super(v);
                text = v.findViewById(R.id.quote_text);
                highlights = v.findViewById(R.id.quote_highlights);
                btn = v.findViewById(R.id.quote_bookmark_btn);
            }
        }
    }

    private class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.VH> {
        private List<Review> items = new ArrayList<>();
        void submit(List<Review> list) { this.items = list; notifyDataSetChanged(); }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Review r = items.get(position);
            h.avatar.bind(r.authorName, r.authorTone, r.authorPhotoUrl);
            h.authorName.setText(r.authorName);
            h.time.setText(android.text.format.DateUtils.getRelativeTimeSpanString(r.createdAt, System.currentTimeMillis(), android.text.format.DateUtils.DAY_IN_MILLIS));
            h.authorArea.setOnClickListener(v -> openReaderProfile(r.uid));
            h.stars.setValue((float) r.rating);
            h.stars.setStarSizeDp(11f);

            boolean hidden = r.spoiler && !revealedSpoilers.contains(position);
            h.spoilerBar.setVisibility(hidden ? View.VISIBLE : View.GONE);
            h.body.setVisibility(hidden ? View.GONE : View.VISIBLE);
            h.body.setText(r.text);
            h.spoilerBar.setOnClickListener(v -> {
                revealedSpoilers.add(position);
                notifyItemChanged(position);
            });

            boolean liked = vm().reviewRepo.isLikedLocally(r.id);
            int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
            int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
            h.likeIcon.setImageResource(liked ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
            h.likeIcon.setColorFilter(liked ? burgundy : sepia);
            h.likeCount.setTextColor(liked ? burgundy : sepia);
            h.likeCount.setText(String.valueOf(r.likesCount + (liked ? 1 : 0)));
            h.likeBtn.setOnClickListener(v -> {
                UiUtils.hapticTick(v);
                vm().reviewRepo.toggleLikeOptimistic("reviews", r.id, vm().authRepo.getCurrentUid(),
                        () -> showErrorToast("Could not update like"));
                notifyItemChanged(position);
            });
            h.replyBtn.setOnClickListener(v -> {
                MainActivity a = mainActivity();
                if (a != null) a.openCommentsSheet("reviews", r.id, book.title, r.uid, book.id);
            });
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            final AvatarView avatar;
            final View authorArea, spoilerBar, likeBtn, replyBtn;
            final TextView authorName, time, body, likeCount;
            final StarsView stars;
            final ImageView likeIcon;
            VH(View v) {
                super(v);
                avatar = v.findViewById(R.id.rev_avatar);
                authorArea = v.findViewById(R.id.rev_author_area);
                authorName = v.findViewById(R.id.rev_author_name);
                time = v.findViewById(R.id.rev_time);
                stars = v.findViewById(R.id.rev_stars);
                spoilerBar = v.findViewById(R.id.rev_spoiler_bar);
                body = v.findViewById(R.id.rev_body);
                likeBtn = v.findViewById(R.id.rev_like_btn);
                likeIcon = v.findViewById(R.id.rev_like_icon);
                likeCount = v.findViewById(R.id.rev_like_count);
                replyBtn = v.findViewById(R.id.rev_reply_btn);
            }
        }
    }
}
