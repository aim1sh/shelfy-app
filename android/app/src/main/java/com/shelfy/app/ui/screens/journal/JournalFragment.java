package com.shelfy.app.ui.screens.journal;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.chip.Chip;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.databinding.FragmentJournalBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.util.UiUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class JournalFragment extends BaseFragment {

    private FragmentJournalBinding binding;
    private String filter = "all";
    private List<JournalEntry> allEntries = Collections.emptyList();
    private List<SavedQuote> allQuotes = Collections.emptyList();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentJournalBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String fullTitle = "Dear Reading Diary…";
        SpannableString ss = new SpannableString(fullTitle);
        int idx = fullTitle.indexOf("Diary…");
        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.burgundy)), idx, fullTitle.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.journalTitle.setText(ss);

        binding.journalNewCta.setOnClickListener(v -> openEntryEditor(null, null));
        binding.journalEmpty.setAction("Write an entry", v -> openEntryEditor(null, null));

        String[][] filters = {{"all", "All"}, {"reflection", "Reflections"}, {"note", "Book notes"}};
        for (String[] f : filters) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText(f[1]);
            c.setCheckable(true);
            c.setChecked(f[0].equals(filter));
            c.setOnClickListener(v -> {
                filter = f[0];
                renderEntries();
            });
            binding.journalFilterChips.addView(c);
        }

        vm().getEntries().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                allEntries = res.data;
                updateStatsLine();
                renderEntries();
                renderAttachedBooks();
            }
        });

        vm().getSavedQuotes().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                allQuotes = res.data;
                updateStatsLine();
                renderQuotes();
            }
        });

        vm().getShelf().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                renderHistory(res.data);
            }
        });
    }

    private void updateStatsLine() {
        int qCount = allQuotes.isEmpty() ? SeedData.getDemoQuotes().size() : allQuotes.size();
        binding.journalStats.setText(allEntries.size() + " entries · " + qCount + " quotes kept · 12-day writing streak");
    }

    private void renderEntries() {
        List<JournalEntry> filtered = new ArrayList<>();
        for (JournalEntry e : allEntries) {
            if ("all".equals(filter) || filter.equals(e.kind)) filtered.add(e);
        }

        binding.journalEntriesList.removeAllViews();
        if (filtered.isEmpty()) {
            binding.journalEmpty.setVisibility(View.VISIBLE);
            return;
        }
        binding.journalEmpty.setVisibility(View.GONE);

        LayoutInflater inf = LayoutInflater.from(requireContext());
        float[] tilts = {-0.6f, 0.5f, -0.3f};
        for (int i = 0; i < filtered.size(); i++) {
            JournalEntry e = filtered.get(i);
            View row = inf.inflate(R.layout.item_journal_note, binding.journalEntriesList, false);
            View card = row.findViewById(R.id.note_card);
            card.setRotation(tilts[i % 3]);

            String[] dm = formatDayMonth(e.date);
            ((TextView) row.findViewById(R.id.note_day)).setText(dm[0]);
            ((TextView) row.findViewById(R.id.note_month)).setText(dm[1]);
            ((TextView) row.findViewById(R.id.note_kind)).setText("note".equals(e.kind) ? "Book note" : "Reflection");
            row.findViewById(R.id.note_draft_badge).setVisibility(e.draft ? View.VISIBLE : View.GONE);
            ((TextView) row.findViewById(R.id.note_title)).setText(e.title != null && !e.title.isEmpty() ? e.title : "Untitled entry");
            ((TextView) row.findViewById(R.id.note_body)).setText(e.body);

            if (e.bookId != null && !e.bookId.isEmpty()) {
                Book b = vm().bookRepo.getBookById(e.bookId);
                row.findViewById(R.id.note_book_chip).setVisibility(View.VISIBLE);
                BookCoverView cov = row.findViewById(R.id.note_book_cover);
                cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
                ((TextView) row.findViewById(R.id.note_book_title)).setText(b.title);
            }
            if (e.tags != null && !e.tags.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (String t : e.tags) sb.append("#").append(t).append(" ");
                ((TextView) row.findViewById(R.id.note_tags)).setText(sb.toString().trim());
            } else {
                ((TextView) row.findViewById(R.id.note_tags)).setText("");
            }

            card.setOnClickListener(v -> openEntryEditor(e.id, e.bookId));
            binding.journalEntriesList.addView(row);
        }
    }

    private void renderQuotes() {
        List<SavedQuote> list = allQuotes.isEmpty() ? SeedData.getDemoQuotes() : allQuotes;
        binding.journalQuotesRow.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(requireContext());
        for (SavedQuote q : list) {
            View card = inf.inflate(R.layout.item_saved_quote, binding.journalQuotesRow, false);
            Book b = vm().bookRepo.getBookById(q.bookId);
            ((TextView) card.findViewById(R.id.sq_text)).setText(q.text);
            ((TextView) card.findViewById(R.id.sq_source)).setText(b.title + (q.page > 0 ? " · p. " + q.page : ""));
            binding.journalQuotesRow.addView(card);
        }
    }

    private void renderAttachedBooks() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (JournalEntry e : allEntries) {
            if (e.bookId != null && !e.bookId.isEmpty()) {
                counts.put(e.bookId, counts.getOrDefault(e.bookId, 0) + 1);
            }
        }
        binding.journalBooksRow.removeAllViews();
        int parchment = ContextCompat.getColor(requireContext(), R.color.parchment);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            Book b = vm().bookRepo.getBookById(entry.getKey());
            int n = entry.getValue();

            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 92f), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(UiUtils.dpInt(requireContext(), 16f));
            col.setLayoutParams(lp);
            col.setClipChildren(false);

            FrameLayout box = new FrameLayout(requireContext());
            box.setClipChildren(false);
            BookCoverView cov = new BookCoverView(requireContext());
            cov.setLayoutParams(new FrameLayout.LayoutParams(UiUtils.dpInt(requireContext(), 92f), UiUtils.dpInt(requireContext(), 138f)));
            cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            cov.setOnClickListener(v -> openBook(b.id));
            box.addView(cov);

            TextView badge = new TextView(requireContext());
            badge.setText(String.valueOf(n));
            badge.setTextColor(parchment);
            badge.setTextSize(10.5f);
            badge.setGravity(Gravity.CENTER);
            badge.setBackgroundResource(R.drawable.bg_circle_burgundy);
            int bsz = UiUtils.dpInt(requireContext(), 24f);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(bsz, bsz, Gravity.TOP | Gravity.END);
            blp.topMargin = -UiUtils.dpInt(requireContext(), 6f);
            blp.rightMargin = -UiUtils.dpInt(requireContext(), 6f);
            box.addView(badge, blp);

            TextView lbl = new TextView(requireContext());
            lbl.setText(getResources().getQuantityString(R.plurals.notes_count, n, n));
            lbl.setTextColor(sepia);
            lbl.setTextSize(11.5f);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = UiUtils.dpInt(requireContext(), 8f);
            lbl.setLayoutParams(llp);

            col.addView(box);
            col.addView(lbl);
            binding.journalBooksRow.addView(col);
        }
    }

    private void renderHistory(Map<String, ShelfItem> shelf) {
        binding.journalHistoryList.removeAllViews();
        String[] months = {"Mar 04", "Feb 22", "Feb 09", "Jan 30", "Jan 14"};
        List<ShelfItem> read = new ArrayList<>();
        for (ShelfItem s : shelf.values()) {
            if ("read".equals(s.status)) {
                read.add(s);
                if (read.size() >= 5) break;
            }
        }
        int gold = ContextCompat.getColor(requireContext(), R.color.gold);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        Typeface displaySemi = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_semibold);

        for (int i = 0; i < read.size(); i++) {
            ShelfItem s = read.get(i);
            Book b = vm().bookRepo.getBookById(s.bookId);

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, UiUtils.dpInt(requireContext(), 8f), 0, UiUtils.dpInt(requireContext(), 8f));
            row.setOnClickListener(v -> openBook(b.id));

            View dot = new View(requireContext());
            int dsz = UiUtils.dpInt(requireContext(), 9f);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dsz, dsz);
            dlp.setMarginEnd(UiUtils.dpInt(requireContext(), 14f));
            dot.setLayoutParams(dlp);
            dot.setBackgroundColor(gold);

            TextView dateTv = new TextView(requireContext());
            dateTv.setText(months[i % months.length].toUpperCase(Locale.ROOT));
            dateTv.setTextColor(sepia);
            dateTv.setTextSize(10.5f);
            dateTv.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 56f), ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView titleTv = new TextView(requireContext());
            titleTv.setText("Finished " + b.title);
            titleTv.setTypeface(displaySemi);
            titleTv.setTextSize(17f);
            titleTv.setTextColor(ink);
            titleTv.setMaxLines(1);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(titleTv);

            if (s.rating > 0) {
                StarsView sv = new StarsView(requireContext());
                sv.setStarSizeDp(10f);
                sv.setValue((float) s.rating);
                col.addView(sv);
            }

            row.addView(dot);
            row.addView(dateTv);
            row.addView(col);
            binding.journalHistoryList.addView(row);
        }
    }

    private String[] formatDayMonth(String isoDate) {
        try {
            Date dt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            if (dt != null) {
                String day = new SimpleDateFormat("dd", Locale.UK).format(dt);
                String mon = new SimpleDateFormat("MMM", Locale.UK).format(dt).toUpperCase(Locale.UK);
                return new String[]{day, mon};
            }
        } catch (Exception ignored) {}
        return new String[]{"12", "MAR"};
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
