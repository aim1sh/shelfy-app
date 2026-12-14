package com.shelfy.app.ui.screens.discover;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.databinding.FragmentSearchBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.util.UiUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SearchFragment extends BaseFragment {

    private FragmentSearchBinding binding;
    private SearchResultAdapter resultAdapter;
    private Map<String, ShelfItem> currentShelf = Collections.emptyMap();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String initQ = getArguments() != null ? getArguments().getString("query") : null;
        if (initQ != null) binding.searchInput.setText(initQ);

        binding.searchCancelBtn.setOnClickListener(v -> nav().popBackStack());
        binding.searchClearBtn.setOnClickListener(v -> binding.searchInput.setText(""));
        binding.searchClearRecents.setPaintFlags(binding.searchClearRecents.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.searchClearRecents.setOnClickListener(v -> {
            vm().bookRepo.clearRecentSearches(requireContext());
            renderRecents();
        });

        binding.searchEmptyView.setAction("Browse Discover", v -> openDiscoverGenre(null));

        resultAdapter = new SearchResultAdapter();
        binding.searchResultsRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.searchResultsRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.searchResultsRv.setAdapter(resultAdapter);

        vm().getShelf().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                currentShelf = res.data;
                resultAdapter.notifyDataSetChanged();
            }
        });

        setupIdleSections();
        renderRecents();

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String q = binding.searchInput.getText().toString().trim();
                if (!q.isEmpty()) runSearchTerm(q);
                return true;
            }
            return false;
        });

        // Autofocus after 350ms
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (binding != null && isAdded()) {
                binding.searchInput.requestFocus();
                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(binding.searchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 350L);

        updateQuery(binding.searchInput.getText().toString());
    }

    private void runSearchTerm(String term) {
        vm().bookRepo.addRecentSearch(requireContext(), term);
        renderRecents();
        binding.searchInput.setText(term);
        binding.searchInput.setSelection(term.length());
    }

    private void updateQuery(String raw) {
        String term = raw.trim();
        binding.searchClearBtn.setVisibility(raw.isEmpty() ? View.GONE : View.VISIBLE);

        if (term.isEmpty()) {
            binding.searchIdleContainer.setVisibility(View.VISIBLE);
            binding.searchResultsContainer.setVisibility(View.GONE);
            binding.searchEmptyContainer.setVisibility(View.GONE);
            return;
        }

        binding.searchIdleContainer.setVisibility(View.GONE);
        vm().bookRepo.searchBooks(term, res -> {
            if (!isAdded() || binding == null || res.data == null) return;
            List<Book> results = res.data;
            if (results.isEmpty()) {
                binding.searchResultsContainer.setVisibility(View.GONE);
                binding.searchEmptyContainer.setVisibility(View.VISIBLE);
                binding.searchEmptyView.setBody("We couldn't find anything for “" + term + "”. Check the spelling, or try an author's surname.");
            } else {
                binding.searchEmptyContainer.setVisibility(View.GONE);
                binding.searchResultsContainer.setVisibility(View.VISIBLE);
                binding.searchResultsCount.setText(getResources().getQuantityString(
                        R.plurals.search_results_count, results.size(), results.size(), term));
                resultAdapter.submit(results);
            }
        });
    }

    private void renderRecents() {
        List<String> recents = vm().bookRepo.getRecentSearches(requireContext());
        binding.searchRecentsList.removeAllViews();
        binding.searchClearRecents.setVisibility(recents.isEmpty() ? View.GONE : View.VISIBLE);
        binding.searchRecentsEmpty.setVisibility(recents.isEmpty() ? View.VISIBLE : View.GONE);

        Typeface lora = ResourcesCompat.getFont(requireContext(), R.font.lora_regular);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        for (String r : recents) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(UiUtils.dpInt(requireContext(), 48f));

            TextView tv = new TextView(requireContext());
            tv.setText(r);
            tv.setTypeface(lora);
            tv.setTextSize(15f);
            tv.setTextColor(ink);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setOnClickListener(v -> runSearchTerm(r));

            ImageButton del = new ImageButton(requireContext());
            del.setImageResource(R.drawable.ic_x);
            del.setColorFilter(sepia);
            del.setBackgroundResource(android.R.color.transparent);
            del.setContentDescription("Remove " + r);
            int sz = UiUtils.dpInt(requireContext(), 44f);
            del.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
            del.setOnClickListener(v -> {
                vm().bookRepo.removeRecentSearch(requireContext(), r);
                renderRecents();
            });

            row.addView(tv);
            row.addView(del);
            binding.searchRecentsList.addView(row);
        }
    }

    private void setupIdleSections() {
        for (String p : new String[]{"Piranesi", "dark academia", "Rebecca", "Stoic philosophy", "short novels", "Baldwin"}) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText(p);
            c.setOnClickListener(v -> runSearchTerm(p));
            binding.searchPopularChips.addView(c);
        }

        for (String s : new String[]{"Rebecca", "Rooney", "Poetry"}) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText(s);
            c.setOnClickListener(v -> runSearchTerm(s));
            binding.searchSuggestChips.addView(c);
        }

        String[][] authors = {
                {"Ursula K. Le Guin", "4 books shelved this week", "#34483b"},
                {"Kazuo Ishiguro", "New edition announced", "#713b42"},
                {"Shirley Jackson", "Gothic Season pick", "#292721"},
                {"Susanna Clarke", "Most-reviewed in March", "#3f5a63"}
        };
        LayoutInflater inf = LayoutInflater.from(requireContext());
        for (String[] a : authors) {
            View card = inf.inflate(R.layout.item_trending_author, binding.searchAuthorsRow, false);
            ((AvatarView) card.findViewById(R.id.ta_avatar)).bind(a[0], a[2], null);
            ((TextView) card.findViewById(R.id.ta_name)).setText(a[0]);
            ((TextView) card.findViewById(R.id.ta_note)).setText(a[1]);
            String[] parts = a[0].split("\\s+");
            String surname = parts[parts.length - 1];
            card.setOnClickListener(v -> runSearchTerm(surname));
            binding.searchAuthorsRow.addView(card);
        }

        String[] genres = {"Fiction", "Mystery", "Fantasy", "Poetry", "Philosophy", "Horror"};
        int[] tileColors = {R.color.genre_fiction, R.color.genre_mystery, R.color.genre_fantasy,
                R.color.genre_poetry, R.color.genre_philosophy, R.color.genre_horror};
        Typeface displayItalic = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_semibold_italic);
        int parchment = ContextCompat.getColor(requireContext(), R.color.parchment);

        for (int i = 0; i < genres.length; i++) {
            String g = genres[i];
            FrameLayout tile = new FrameLayout(requireContext());
            tile.setBackgroundColor(ContextCompat.getColor(requireContext(), tileColors[i]));
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = UiUtils.dpInt(requireContext(), 68f);
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 4f),
                    UiUtils.dpInt(requireContext(), 4f), UiUtils.dpInt(requireContext(), 4f));
            tile.setLayoutParams(glp);

            TextView tv = new TextView(requireContext());
            tv.setText(g);
            tv.setTypeface(displayItalic);
            tv.setTextSize(21f);
            tv.setTextColor(parchment);
            FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL | Gravity.START);
            tlp.setMarginStart(UiUtils.dpInt(requireContext(), 16f));
            tile.addView(tv, tlp);

            tile.setOnClickListener(v -> openDiscoverGenre(g));
            binding.searchGenreGrid.addView(tile);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.VH> {
        private List<Book> items = Collections.emptyList();
        void submit(List<Book> list) { this.items = list; notifyDataSetChanged(); }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_result, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Book b = items.get(position);
            h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            h.cover.setOnClickListener(v -> openBook(b.id));
            h.info.setOnClickListener(v -> openBook(b.id));
            h.title.setText(b.title);
            h.authorYear.setText(b.author + " · " + b.year);
            h.stars.setValue((float) b.rating);
            h.stars.setStarSizeDp(10f);
            h.rating.setText(b.rating + " · " + UiUtils.fmtCount(b.ratingsCount));

            boolean shelved = currentShelf.containsKey(b.id);
            if (shelved) {
                h.addBtn.setBackgroundResource(R.drawable.bg_circle_burgundy);
                h.addBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.forest)));
                h.addBtn.setImageResource(R.drawable.ic_check);
                h.addBtn.setColorFilter(ContextCompat.getColor(requireContext(), R.color.parchment));
                h.addBtn.setContentDescription("On shelf, change status for " + b.title);
            } else {
                h.addBtn.setBackgroundResource(R.drawable.bg_circle_rule);
                h.addBtn.setBackgroundTintList(null);
                h.addBtn.setImageResource(R.drawable.ic_plus);
                h.addBtn.setColorFilter(UiUtils.resolveColor(requireContext(), R.attr.shelfyAccent));
                h.addBtn.setContentDescription("Add " + b.title + " to shelf");
            }
            h.addBtn.setOnClickListener(v -> {
                MainActivity a = mainActivity();
                if (a != null) a.openShelfSheet(b.id);
            });
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            final BookCoverView cover;
            final View info;
            final TextView title, authorYear, rating;
            final StarsView stars;
            final ImageButton addBtn;
            VH(View v) {
                super(v);
                cover = v.findViewById(R.id.sr_cover);
                info = v.findViewById(R.id.sr_info);
                title = v.findViewById(R.id.sr_title);
                authorYear = v.findViewById(R.id.sr_author_year);
                stars = v.findViewById(R.id.sr_stars);
                rating = v.findViewById(R.id.sr_rating);
                addBtn = v.findViewById(R.id.sr_add_btn);
            }
        }
    }
}
