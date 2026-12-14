package com.shelfy.app.ui.screens.discover;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.repository.BookRepository;
import com.shelfy.app.data.repository.BookRepository.Era;
import com.shelfy.app.data.repository.BookRepository.Length;
import com.shelfy.app.data.repository.BookRepository.Sort;
import com.shelfy.app.databinding.FragmentDiscoverBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.ui.parts.CarouselAdapter;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DiscoverFragment extends BaseFragment {

    private FragmentDiscoverBinding binding;
    @Nullable private String selectedGenre = null;
    private Sort sort = Sort.POPULAR;
    private Length length = Length.ANY;
    private Era era = Era.ANY;
    private final RecyclerView.RecycledViewPool sharedPool = new RecyclerView.RecycledViewPool();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiscoverBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String argGenre = getArguments() != null ? getArguments().getString("genre") : null;
        if (argGenre != null) {
            selectedGenre = argGenre;
            View topBar = binding.discoverTopbar.getRoot();
            topBar.setVisibility(View.VISIBLE);
            TextView tbTitle = topBar.findViewById(R.id.top_bar_title);
            ImageButton tbBack = topBar.findViewById(R.id.top_bar_back);
            tbTitle.setText("Discover");
            tbBack.setOnClickListener(v -> nav().popBackStack());
        }

        String titleText = "Find your next story.";
        SpannableString ss = new SpannableString(titleText);
        int idx = titleText.indexOf("story.");
        ss.setSpan(new StyleSpan(Typeface.ITALIC), idx, titleText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.burgundy)), idx, titleText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.discoverTitle.setText(ss);

        binding.discoverSearchBar.setOnClickListener(v -> navigateTo(R.id.searchFragment, null));
        binding.discoverFilterBtn.setOnClickListener(v -> openFilterSheet());
        binding.discoverClearBtn.setPaintFlags(binding.discoverClearBtn.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.discoverClearBtn.setOnClickListener(v -> {
            selectedGenre = null;
            sort = Sort.POPULAR;
            length = Length.ANY;
            era = Era.ANY;
            rebuildGenreChips();
            refreshView();
        });
        binding.discoverEmpty.setAction("Reset filters", v -> {
            length = Length.ANY;
            era = Era.ANY;
            refreshView();
        });

        rebuildGenreChips();
        setupBrowseSections();
        binding.discoverGridRv.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        vm().getBooks().observe(getViewLifecycleOwner(), res -> refreshView());
    }

    private void rebuildGenreChips() {
        binding.discoverGenreChips.removeAllViews();
        addGenreChip("All", selectedGenre == null, () -> {
            selectedGenre = null;
            rebuildGenreChips();
            refreshView();
        });
        for (String g : SeedData.GENRES) {
            addGenreChip(g, g.equals(selectedGenre), () -> {
                selectedGenre = g.equals(selectedGenre) ? null : g;
                rebuildGenreChips();
                refreshView();
            });
        }
    }

    private void addGenreChip(String label, boolean checked, Runnable onClick) {
        Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
        c.setText(label);
        c.setCheckable(true);
        c.setChecked(checked);
        c.setOnClickListener(v -> onClick.run());
        binding.discoverGenreChips.addView(c);
    }

    private void setupBrowseSections() {
        binding.discoverFeaturedBanner.setOnClickListener(v -> {
            selectedGenre = "Mystery";
            rebuildGenreChips();
            refreshView();
        });
        setStaticCover(binding.featuredCover1, "hillhouse");
        setStaticCover(binding.featuredCover2, "janeeyre");
        setStaticCover(binding.featuredCover3, "rebecca");

        setupCarousel(binding.discoverTrendingRv, Arrays.asList("james", "piranesi", "secret", "orbital", "intermezzo", "rebecca"), 112, true);
        binding.discoverSecClassics.setOnActionClickListener(v -> {
            selectedGenre = "Classics";
            rebuildGenreChips();
            refreshView();
        });
        setupCarousel(binding.discoverClassicsRv, Arrays.asList("middlemarch", "janeeyre", "frankenstein", "roomview", "master", "leaves"), 104, false);
        setupCarousel(binding.discoverNewRv, Arrays.asList("james", "intermezzo", "orbital", "piranesi"), 104, false);

        List<Book> favs = new ArrayList<>();
        for (Book b : vm().bookRepo.getCachedBooks()) {
            if (b.rating >= 4.3) favs.add(b);
        }
        favs.sort((a, b) -> Integer.compare(b.ratingsCount, a.ratingsCount));
        binding.discoverFavoritesRv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.discoverFavoritesRv.setRecycledViewPool(sharedPool);
        CarouselAdapter favAdapter = new CarouselAdapter(104, true, false, book -> openBook(book.id));
        binding.discoverFavoritesRv.setAdapter(favAdapter);
        favAdapter.submitList(favs);

        // Hidden Literary Gems
        String[] numerals = {"i", "ii", "iii"};
        List<String> gemIds = Arrays.asList("trumpet", "sargasso", "bluets");
        LayoutInflater inf = LayoutInflater.from(requireContext());
        binding.discoverGemsList.removeAllViews();
        for (int i = 0; i < gemIds.size(); i++) {
            Book b = vm().bookRepo.getBookById(gemIds.get(i));
            View row = inf.inflate(R.layout.item_hidden_gem, binding.discoverGemsList, false);
            ((TextView) row.findViewById(R.id.gem_numeral)).setText(numerals[i]);
            BookCoverView cov = row.findViewById(R.id.gem_cover);
            cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            ((TextView) row.findViewById(R.id.gem_title)).setText(b.title);
            ((TextView) row.findViewById(R.id.gem_author)).setText(b.author + ", " + b.year);
            ((TextView) row.findViewById(R.id.gem_blurb)).setText(b.blurb);
            row.setOnClickListener(v -> openBook(b.id));
            binding.discoverGemsList.addView(row);
        }
    }

    private void setStaticCover(BookCoverView view, String bookId) {
        Book b = vm().bookRepo.getBookById(bookId);
        view.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
    }

    private void setupCarousel(RecyclerView rv, List<String> ids, int widthDp, boolean rank) {
        rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setRecycledViewPool(sharedPool);
        CarouselAdapter adapter = new CarouselAdapter(widthDp, true, rank, book -> openBook(book.id));
        rv.setAdapter(adapter);
        List<Book> books = new ArrayList<>();
        for (String id : ids) books.add(vm().bookRepo.getBookById(id));
        adapter.submitList(books);
    }

    private boolean isFilterActive() {
        return sort != Sort.POPULAR || length != Length.ANY || era != Era.ANY;
    }

    private List<Book> computeResults(Sort s, Length l, Era e, @Nullable String genre) {
        List<Book> all = vm().bookRepo.getCachedBooks();
        List<Book> byGenre = new ArrayList<>();
        for (Book b : all) {
            if (BookRepository.matchesGenre(b, genre)) byGenre.add(b);
        }
        return BookRepository.applyFilters(byGenre, s, l, e);
    }

    private void refreshView() {
        boolean active = isFilterActive();
        binding.discoverFilterDot.setVisibility(active ? View.VISIBLE : View.GONE);
        if (active) {
            binding.discoverFilterBtn.setBackgroundColor(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
            binding.discoverFilterBtn.setColorFilter(UiUtils.resolveColor(requireContext(), R.attr.shelfyBackground));
        } else {
            binding.discoverFilterBtn.setBackgroundResource(R.drawable.bg_card_border);
            binding.discoverFilterBtn.setColorFilter(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
        }

        if (selectedGenre != null || active) {
            binding.discoverFilteredSection.setVisibility(View.VISIBLE);
            binding.discoverBrowseSection.setVisibility(View.GONE);
            List<Book> results = computeResults(sort, length, era, selectedGenre);
            binding.discoverFilterMeta.setText(results.size() + " volumes · " + sort.label);
            binding.discoverFilterHeading.setText(selectedGenre != null ? selectedGenre : "All shelves");

            if (results.isEmpty()) {
                binding.discoverGridRv.setVisibility(View.GONE);
                binding.discoverEmpty.setVisibility(View.VISIBLE);
            } else {
                binding.discoverEmpty.setVisibility(View.GONE);
                binding.discoverGridRv.setVisibility(View.VISIBLE);
                binding.discoverGridRv.setAdapter(new GridBookAdapter(results));
            }
            UiUtils.animateRise(binding.discoverFilteredSection, 0L);
        } else {
            binding.discoverFilteredSection.setVisibility(View.GONE);
            binding.discoverBrowseSection.setVisibility(View.VISIBLE);
        }
    }

    private void openFilterSheet() {
        FilterSheet.newInstance(sort, length, era, new FilterSheet.Listener() {
            @Override
            public void onFiltersChanged(Sort s, Length l, Era e) {
                sort = s;
                length = l;
                era = e;
                refreshView();
            }

            @Override
            public int getMatchingCount(Sort s, Length l, Era e) {
                return computeResults(s, l, e, selectedGenre).size();
            }
        }).show(getChildFragmentManager(), "filter_sheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class GridBookAdapter extends RecyclerView.Adapter<GridBookAdapter.VH> {
        private final List<Book> items;
        GridBookAdapter(List<Book> items) { this.items = items; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_discover_grid, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Book b = items.get(position);
            h.cover.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            h.cover.setOnClickListener(v -> openBook(b.id));
            h.title.setText(b.title);
            h.stars.setValue((float) b.rating);
            h.stars.setStarSizeDp(9f);
            h.rating.setText(String.format(Locale.US, "%.1f", b.rating));
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            final BookCoverView cover;
            final TextView title, rating;
            final StarsView stars;
            VH(View v) {
                super(v);
                cover = v.findViewById(R.id.grid_cover);
                title = v.findViewById(R.id.grid_title);
                stars = v.findViewById(R.id.grid_stars);
                rating = v.findViewById(R.id.grid_rating);
            }
        }
    }
}
