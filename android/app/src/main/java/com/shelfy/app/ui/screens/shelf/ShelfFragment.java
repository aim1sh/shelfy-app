package com.shelfy.app.ui.screens.shelf;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.repository.ShelfRepository;
import com.shelfy.app.databinding.FragmentShelfBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.InkProgressView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ShelfFragment extends BaseFragment {

    private static final String[] TAB_KEYS = {"want", "reading", "read", "dnf"};
    private static final String[] TAB_LABELS = {"Want to Read", "Reading", "Read", "DNF"};
    private static final String[] SORTS = {"Recently added", "Title", "Author", "Rating"};

    private FragmentShelfBinding binding;
    private String activeShelf = "read";
    private boolean gridView = true;
    private int sortIndex = 0;
    private String query = "";
    private Map<String, ShelfItem> shelfMap = Collections.emptyMap();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentShelfBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String fullTitle = "My Little Library.";
        SpannableString ss = new SpannableString(fullTitle);
        int idx = fullTitle.indexOf("Library.");
        ss.setSpan(new StyleSpan(Typeface.ITALIC), idx, fullTitle.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.burgundy)), idx, fullTitle.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.shelfTitle.setText(ss);

        binding.shelfAddBtn.setOnClickListener(v -> navigateTo(R.id.searchFragment, null));

        binding.shelfSortBtn.setOnClickListener(v -> {
            sortIndex = (sortIndex + 1) % SORTS.length;
            binding.shelfSortLabel.setText(SORTS[sortIndex]);
            renderContent(false);
        });

        binding.shelfSearchOpen.setOnClickListener(v -> {
            binding.shelfSortBtn.setVisibility(View.GONE);
            binding.shelfToolbarSpacer.setVisibility(View.GONE);
            binding.shelfSearchOpen.setVisibility(View.GONE);
            binding.shelfSearchBox.setVisibility(View.VISIBLE);
            binding.shelfSearchInput.requestFocus();
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(binding.shelfSearchInput, InputMethodManager.SHOW_IMPLICIT);
        });

        binding.shelfSearchClose.setOnClickListener(v -> {
            query = "";
            binding.shelfSearchInput.setText("");
            binding.shelfSearchBox.setVisibility(View.GONE);
            binding.shelfSortBtn.setVisibility(View.VISIBLE);
            binding.shelfToolbarSpacer.setVisibility(View.VISIBLE);
            binding.shelfSearchOpen.setVisibility(View.VISIBLE);
            renderContent(false);
        });

        binding.shelfSearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                renderContent(false);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.shelfViewGrid.setOnClickListener(v -> {
            if (!gridView) {
                gridView = true;
                updateViewToggle();
                renderContent(true);
            }
        });
        binding.shelfViewList.setOnClickListener(v -> {
            if (gridView) {
                gridView = false;
                updateViewToggle();
                renderContent(true);
            }
        });
        updateViewToggle();

        vm().getMyProfile().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                String name = res.data.name != null && !res.data.name.isEmpty() ? res.data.name : "Eleanor Marsh";
                binding.shelfExLibris.setText("Ex Libris · " + name);
                int goal = res.data.yearlyGoal > 0 ? res.data.yearlyGoal : 52;
                binding.shelfGoalText.setText("34 / " + goal);
                binding.shelfGoalProgress.setProgress(34f / goal, true);
            }
        });

        vm().getShelf().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                shelfMap = res.data;
                updateStatsAndTabs();
                renderContent(false);
            }
        });
    }

    private void updateStatsAndTabs() {
        int want = 0, reading = 0, read = 0, dnf = 0;
        double ratingSum = 0;
        int ratingCount = 0;
        for (ShelfItem s : shelfMap.values()) {
            if ("want".equals(s.status)) want++;
            else if ("reading".equals(s.status)) reading++;
            else if ("read".equals(s.status)) read++;
            else if ("dnf".equals(s.status)) dnf++;
            if (s.rating > 0) {
                ratingSum += s.rating;
                ratingCount++;
            }
        }
        binding.shelfStatRead.setText(String.valueOf(read));
        binding.shelfStatReading.setText(String.valueOf(reading));
        binding.shelfStatAvg.setText(String.format(Locale.US, "%.1f", ratingCount > 0 ? ratingSum / ratingCount : 0.0));

        int[] counts = {want, reading, read, dnf};
        binding.shelfTabsRow.removeAllViews();
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
        Typeface semi = ResourcesCompat.getFont(requireContext(), R.font.dm_sans_semibold);
        Typeface mono = ResourcesCompat.getFont(requireContext(), R.font.ibm_plex_mono_regular);

        for (int i = 0; i < TAB_KEYS.length; i++) {
            String key = TAB_KEYS[i];
            boolean on = key.equals(activeShelf);

            LinearLayout tab = new LinearLayout(requireContext());
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER_HORIZONTAL);
            tab.setPadding(UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 10f),
                    UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 8f));
            tab.setBackgroundResource(on ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
            tab.setTranslationY(on ? UiUtils.dp(requireContext(), -2f) : 0f);
            tab.setSelected(on);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMarginEnd(i < TAB_KEYS.length - 1 ? UiUtils.dpInt(requireContext(), 4f) : 0);
            tab.setLayoutParams(lp);

            TextView lbl = new TextView(requireContext());
            lbl.setText(TAB_LABELS[i]);
            lbl.setTypeface(semi);
            lbl.setTextSize(12f);
            lbl.setGravity(Gravity.CENTER);
            lbl.setTextColor(on ? burgundy : sepia);

            TextView cnt = new TextView(requireContext());
            cnt.setText(String.valueOf(counts[i]));
            cnt.setTypeface(mono);
            cnt.setTextSize(10f);
            cnt.setTextColor(sepia);

            tab.addView(lbl);
            tab.addView(cnt);
            tab.setOnClickListener(v -> {
                UiUtils.hapticTick(v);
                activeShelf = key;
                updateStatsAndTabs();
                renderContent(true);
            });
            binding.shelfTabsRow.addView(tab);
        }
    }

    private void updateViewToggle() {
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int parchment = UiUtils.resolveColor(requireContext(), R.attr.shelfyBackground);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        binding.shelfViewGrid.setBackgroundColor(gridView ? ink : android.graphics.Color.TRANSPARENT);
        binding.shelfViewGrid.setColorFilter(gridView ? parchment : sepia);
        binding.shelfViewList.setBackgroundColor(!gridView ? ink : android.graphics.Color.TRANSPARENT);
        binding.shelfViewList.setColorFilter(!gridView ? parchment : sepia);
    }

    private void renderContent(boolean animate) {
        List<Book> books = new ArrayList<>();
        String term = query.trim().toLowerCase(Locale.ROOT);
        for (ShelfItem s : shelfMap.values()) {
            if (activeShelf.equals(s.status)) {
                Book b = vm().bookRepo.getBookById(s.bookId);
                if (term.isEmpty() || (b.title + " " + b.author).toLowerCase(Locale.ROOT).contains(term)) {
                    books.add(b);
                }
            }
        }

        String sort = SORTS[sortIndex];
        if ("Title".equals(sort)) {
            books.sort((a, b) -> a.title.compareToIgnoreCase(b.title));
        } else if ("Author".equals(sort)) {
            books.sort((a, b) -> lastWord(a.author).compareToIgnoreCase(lastWord(b.author)));
        } else if ("Rating".equals(sort)) {
            books.sort((a, b) -> {
                double ra = shelfMap.get(a.id) != null && shelfMap.get(a.id).rating > 0 ? shelfMap.get(a.id).rating : a.rating;
                double rb = shelfMap.get(b.id) != null && shelfMap.get(b.id).rating > 0 ? shelfMap.get(b.id).rating : b.rating;
                return Double.compare(rb, ra);
            });
        }

        binding.shelfUpdateProgressBtn.setVisibility("reading".equals(activeShelf) && !books.isEmpty() ? View.VISIBLE : View.GONE);
        if (!books.isEmpty()) {
            binding.shelfUpdateProgressBtn.setOnClickListener(v -> openProgress(books.get(0).id));
        }

        if (books.isEmpty()) {
            binding.shelfRv.setVisibility(View.GONE);
            binding.shelfEmpty.setVisibility(View.VISIBLE);
            if (!term.isEmpty()) {
                binding.shelfEmpty.setIcon(R.drawable.ic_search);
                binding.shelfEmpty.setTitle("Not on this shelf.");
                binding.shelfEmpty.setBody("Nothing in " + ShelfRepository.statusLabel(activeShelf) + " matches “" + query + "”.");
                binding.shelfEmpty.setAction("Clear search", v -> binding.shelfSearchClose.performClick());
            } else {
                binding.shelfEmpty.setIcon(R.drawable.ic_book);
                binding.shelfEmpty.setTitle("An empty shelf, full of promise.");
                binding.shelfEmpty.setBody("Books you add here will appear like spines on a well-loved shelf.");
                binding.shelfEmpty.setAction("Find a book", v -> openDiscoverGenre(null));
            }
        } else {
            binding.shelfEmpty.setVisibility(View.GONE);
            binding.shelfRv.setVisibility(View.VISIBLE);
            binding.shelfRv.setLayoutManager(new LinearLayoutManager(requireContext()));
            if (gridView) {
                while (binding.shelfRv.getItemDecorationCount() > 0) {
                    binding.shelfRv.removeItemDecorationAt(0);
                }
                List<List<Book>> rows = new ArrayList<>();
                for (int i = 0; i < books.size(); i += 3) {
                    rows.add(books.subList(i, Math.min(books.size(), i + 3)));
                }
                binding.shelfRv.setAdapter(new PlankGridAdapter(rows));
            } else {
                if (binding.shelfRv.getItemDecorationCount() == 0) {
                    binding.shelfRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
                }
                binding.shelfRv.setAdapter(new ShelfListAdapter(books));
            }
        }

        if (animate) {
            UiUtils.animateRise(binding.shelfContentContainer, 0L);
        }
    }

    private String lastWord(String s) {
        String[] p = s.trim().split("\\s+");
        return p.length > 0 ? p[p.length - 1] : s;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class PlankGridAdapter extends RecyclerView.Adapter<PlankGridAdapter.VH> {
        private final List<List<Book>> rows;
        PlankGridAdapter(List<List<Book>> rows) { this.rows = rows; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shelf_plank_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            List<Book> row = rows.get(position);
            h.coversRow.removeAllViews();
            h.metaRow.removeAllViews();

            int screenW = getResources().getDisplayMetrics().widthPixels;
            int padH = UiUtils.dpInt(requireContext(), 48f);
            int gaps = UiUtils.dpInt(requireContext(), 32f);
            int coverW = Math.max(UiUtils.dpInt(requireContext(), 76f), (screenW - padH - gaps) / 3);
            int coverH = Math.round(coverW * 1.5f);
            int gapPx = UiUtils.dpInt(requireContext(), 16f);

            Typeface displaySemi = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_semibold);
            int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
            int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

            for (int i = 0; i < 3; i++) {
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(coverW, coverH);
                clp.setMarginEnd(i < 2 ? gapPx : 0);

                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(coverW, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.setMarginEnd(i < 2 ? gapPx : 0);

                if (i < row.size()) {
                    Book b = row.get(i);
                    BookCoverView cov = new BookCoverView(requireContext());
                    cov.setLayoutParams(clp);
                    cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
                    cov.setOnClickListener(v -> openBook(b.id));
                    h.coversRow.addView(cov);

                    LinearLayout metaCol = new LinearLayout(requireContext());
                    metaCol.setOrientation(LinearLayout.VERTICAL);
                    metaCol.setLayoutParams(mlp);

                    TextView title = new TextView(requireContext());
                    title.setText(b.title);
                    title.setTypeface(displaySemi);
                    title.setTextSize(14.5f);
                    title.setTextColor(ink);
                    title.setMaxLines(1);
                    title.setEllipsize(TextUtils.TruncateAt.END);
                    metaCol.addView(title);

                    ShelfItem item = shelfMap.get(b.id);
                    if ("reading".equals(activeShelf) && item != null) {
                        InkProgressView ip = new InkProgressView(requireContext());
                        LinearLayout.LayoutParams iplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        iplp.topMargin = UiUtils.dpInt(requireContext(), 6f);
                        ip.setLayoutParams(iplp);
                        float frac = b.pages > 0 ? (float) item.currentPage / b.pages : 0f;
                        ip.setProgress(frac, false);
                        metaCol.addView(ip);

                        TextView pct = new TextView(requireContext());
                        pct.setText(Math.round(frac * 100) + "%");
                        pct.setTextSize(10f);
                        pct.setTextColor(sepia);
                        metaCol.addView(pct);
                    } else if (item != null && item.rating > 0) {
                        StarsView sv = new StarsView(requireContext());
                        sv.setStarSizeDp(9f);
                        sv.setValue((float) item.rating);
                        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        slp.topMargin = UiUtils.dpInt(requireContext(), 4f);
                        sv.setLayoutParams(slp);
                        metaCol.addView(sv);
                    }
                    h.metaRow.addView(metaCol);
                } else {
                    View spacer = new View(requireContext());
                    spacer.setLayoutParams(clp);
                    h.coversRow.addView(spacer);
                    View mSpacer = new View(requireContext());
                    mSpacer.setLayoutParams(mlp);
                    h.metaRow.addView(mSpacer);
                }
            }
        }

        @Override
        public int getItemCount() { return rows.size(); }

        class VH extends RecyclerView.ViewHolder {
            final LinearLayout coversRow, metaRow;
            VH(View v) {
                super(v);
                coversRow = v.findViewById(R.id.plank_covers_row);
                metaRow = v.findViewById(R.id.plank_meta_row);
            }
        }
    }

    private class ShelfListAdapter extends RecyclerView.Adapter<ShelfListAdapter.VH> {
        private final List<Book> items;
        ShelfListAdapter(List<Book> items) { this.items = items; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shelf_list_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Book b = items.get(position);
            h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            h.title.setText(b.title);
            h.authorYear.setText(b.author + " · " + b.year);

            ShelfItem item = shelfMap.get(b.id);
            if ("reading".equals(activeShelf) && item != null) {
                h.stars.setVisibility(View.GONE);
                h.progressBox.setVisibility(View.VISIBLE);
                float frac = b.pages > 0 ? (float) item.currentPage / b.pages : 0f;
                h.progress.setProgress(frac, false);
                h.pct.setText(Math.round(frac * 100) + "%");
            } else if (item != null && item.rating > 0) {
                h.progressBox.setVisibility(View.GONE);
                h.stars.setVisibility(View.VISIBLE);
                h.stars.setStarSizeDp(9f);
                h.stars.setValue((float) item.rating);
            } else {
                h.progressBox.setVisibility(View.GONE);
                h.stars.setVisibility(View.GONE);
            }
            h.itemView.setOnClickListener(v -> openBook(b.id));
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            final BookCoverView cover;
            final TextView title, authorYear, pct;
            final StarsView stars;
            final View progressBox;
            final InkProgressView progress;
            VH(View v) {
                super(v);
                cover = v.findViewById(R.id.sl_cover);
                title = v.findViewById(R.id.sl_title);
                authorYear = v.findViewById(R.id.sl_author_year);
                stars = v.findViewById(R.id.sl_stars);
                progressBox = v.findViewById(R.id.sl_progress_box);
                progress = v.findViewById(R.id.sl_progress);
                pct = v.findViewById(R.id.sl_pct);
            }
        }
    }
}
