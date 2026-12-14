package com.shelfy.app.ui.screens.book;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.repository.ShelfRepository;
import com.shelfy.app.databinding.FragmentProgressBinding;
import com.shelfy.app.ui.BaseFragment;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class ProgressFragment extends BaseFragment {

    private FragmentProgressBinding binding;
    private Book book;
    private int startPage = 0;
    private int currentPage = 0;
    private boolean updatingInputProgrammatically = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String bookId = getArguments() != null ? getArguments().getString("bookId", "remains") : "remains";
        book = vm().bookRepo.getBookById(bookId);

        View topBar = binding.progTopbar.getRoot();
        ((TextView) topBar.findViewById(R.id.top_bar_kicker)).setText("Reading Progress");
        topBar.findViewById(R.id.top_bar_kicker).setVisibility(View.VISIBLE);
        ((TextView) topBar.findViewById(R.id.top_bar_title)).setText("Move your bookmark");
        topBar.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());

        binding.progCover.setCover(book.title, book.author, book.cover.bg, book.cover.fg, book.cover.accent, book.cover.pattern, book.cover.serif);
        binding.progTitle.setText(book.title);
        binding.progAuthor.setText(book.author);
        binding.progTotalLabel.setText("p. " + book.pages);
        binding.progOfTotal.setText("/ " + book.pages);
        binding.progTrack.setTotalPages(book.pages);

        Resource<Map<String, ShelfItem>> res = vm().getShelf().getValue();
        ShelfItem item = res != null && res.data != null ? res.data.get(book.id) : null;
        startPage = item != null ? item.currentPage : 0;
        setPage(startPage, true);

        binding.progTrack.setOnPageChangeListener(p -> setPage(p, true));
        binding.progMinusBtn.setOnClickListener(v -> setPage(currentPage - 1, true));
        binding.progPlusBtn.setOnClickListener(v -> setPage(currentPage + 1, true));
        binding.progChip10.setOnClickListener(v -> setPage(currentPage + 10, true));
        binding.progChipChapter.setOnClickListener(v -> setPage(currentPage + 24, true));
        binding.progChip50.setOnClickListener(v -> setPage(currentPage + 50, true));
        binding.progChipDone.setOnClickListener(v -> setPage(book.pages, true));

        binding.progPageInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updatingInputProgrammatically) return;
                try {
                    int val = s.toString().isEmpty() ? 0 : Integer.parseInt(s.toString());
                    setPage(val, false);
                } catch (NumberFormatException ignored) {}
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.progNoteInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSaveButton();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.progSaveBtn.setOnClickListener(v -> save());
    }

    private void setPage(int raw, boolean updateEditText) {
        currentPage = Math.max(0, Math.min(book.pages, raw));
        float pct = book.pages > 0 ? (float) currentPage / book.pages : 0f;
        binding.progPct.setText(String.valueOf(Math.round(pct * 100f)));

        int left = Math.max(0, book.pages - currentPage);
        int mins = ShelfRepository.calculateMinutesLeft(currentPage, book.pages);
        binding.progTimeLeft.setText(left > 0
                ? left + " pages left · about " + (mins / 60) + "h " + (mins % 60) + "m"
                : "The end. Bravo.");

        binding.progTrack.setCurrentPage(currentPage);

        if (updateEditText) {
            updatingInputProgrammatically = true;
            binding.progPageInput.setText(String.valueOf(currentPage));
            binding.progPageInput.setSelection(binding.progPageInput.getText().length());
            updatingInputProgrammatically = false;
        }
        updateSaveButton();
    }

    private void updateSaveButton() {
        String note = binding.progNoteInput.getText() != null ? binding.progNoteInput.getText().toString().trim() : "";
        boolean changed = currentPage != startPage || !note.isEmpty();
        boolean finished = currentPage >= book.pages;
        binding.progSaveBtn.setEnabled(changed);
        binding.progSaveBtn.setText(finished ? "Mark as finished" : "Update progress");
        int bgColor = ContextCompat.getColor(requireContext(), finished ? R.color.forest : R.color.burgundy);
        binding.progSaveBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(bgColor));
    }

    private void save() {
        String uid = vm().authRepo.getCurrentUid();
        if (uid == null) return;
        String note = binding.progNoteInput.getText() != null ? binding.progNoteInput.getText().toString().trim() : "";

        if (!note.isEmpty()) {
            JournalEntry entry = new JournalEntry();
            entry.title = "Notes at page " + currentPage;
            entry.body = note;
            entry.date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            entry.bookId = book.id;
            entry.tags = Collections.singletonList("progress");
            entry.kind = "note";
            entry.draft = false;
            vm().journalRepo.saveEntry(uid, entry, () -> {}, err -> {});
        }

        vm().shelfRepo.setProgress(uid, vm().getProfileValue(), book, currentPage,
                () -> {
                    if (!isAdded()) return;
                    nav().popBackStack();
                    if (currentPage >= book.pages) {
                        showToast("Finished! " + book.title + " is now shelved under Read.");
                    } else {
                        showToast("Bookmark moved to page " + currentPage + (!note.isEmpty() ? " · note saved" : ""));
                    }
                },
                this::showErrorToast);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
