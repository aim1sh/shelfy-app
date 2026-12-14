package com.shelfy.app.ui.screens.journal;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.databinding.FragmentEntryEditorBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.ShelfyBottomSheet;
import com.shelfy.app.util.UiUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EntryEditorFragment extends BaseFragment {

    private FragmentEntryEditorBinding binding;
    @Nullable private JournalEntry existing;
    private String dateIso;
    @Nullable private String attachedBookId;
    private final List<String> tags = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEntryEditorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String entryId = getArguments() != null ? getArguments().getString("entryId") : null;
        String argBookId = getArguments() != null ? getArguments().getString("bookId") : null;

        if (entryId != null) {
            Resource<List<JournalEntry>> res = vm().getEntries().getValue();
            if (res != null && res.data != null) {
                for (JournalEntry e : res.data) {
                    if (entryId.equals(e.id)) {
                        existing = e;
                        break;
                    }
                }
            }
        }

        if (existing != null) {
            binding.eeHeaderLabel.setText("Edit entry");
            binding.eeTitleInput.setText(existing.title);
            binding.eeBodyInput.setText(existing.body);
            dateIso = existing.date;
            attachedBookId = existing.bookId;
            if (existing.tags != null) tags.addAll(existing.tags);
        } else {
            dateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            attachedBookId = argBookId;
        }

        binding.eeCancel.setOnClickListener(v -> nav().popBackStack());
        binding.eeSaveDraftTop.setOnClickListener(v -> save(true));
        binding.eeDraftBtn.setOnClickListener(v -> save(true));
        binding.eePublishBtn.setOnClickListener(v -> save(false));

        binding.eeDatePill.setOnClickListener(v -> openDatePicker());
        binding.eeBookPill.setOnClickListener(v -> openBookPicker());

        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateState(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        binding.eeTitleInput.addTextChangedListener(tw);
        binding.eeBodyInput.addTextChangedListener(tw);

        binding.eeTagInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTagFromInput();
                return true;
            }
            return false;
        });
        binding.eeTagInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) addTagFromInput();
        });

        updateDateUi();
        updateBookPillUi();
        renderTags();
        updateState();
    }

    private void openDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Entry date")
                .build();
        picker.addOnPositiveButtonClickListener(ms -> {
            dateIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ms));
            updateDateUi();
        });
        picker.show(getChildFragmentManager(), "date_picker");
    }

    private void updateDateUi() {
        binding.eeDatePillText.setText(dateIso);
        try {
            Date dt = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateIso);
            if (dt != null) {
                binding.eeFullDate.setText(new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.UK).format(dt));
            }
        } catch (Exception ignored) {
            binding.eeFullDate.setText(dateIso);
        }
    }

    private void updateBookPillUi() {
        if (attachedBookId != null && !attachedBookId.isEmpty()) {
            Book b = vm().bookRepo.getBookById(attachedBookId);
            binding.eeBookPillText.setText(b.title);
            int forest = ContextCompat.getColor(requireContext(), R.color.forest);
            binding.eeBookPillText.setTextColor(forest);
            binding.eeBookIcon.setColorFilter(forest);
        } else {
            binding.eeBookPillText.setText("Attach a book");
            int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
            binding.eeBookPillText.setTextColor(sepia);
            binding.eeBookIcon.setColorFilter(sepia);
        }
    }

    private void addTagFromInput() {
        String raw = binding.eeTagInput.getText().toString().trim().replaceAll("^#+", "");
        if (!raw.isEmpty() && !tags.contains(raw)) {
            tags.add(raw);
            renderTags();
        }
        binding.eeTagInput.setText("");
    }

    private void renderTags() {
        binding.eeTagsGroup.removeAllViews();
        for (String t : new ArrayList<>(tags)) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText("#" + t);
            c.setCloseIconVisible(true);
            c.setOnCloseIconClickListener(v -> {
                tags.remove(t);
                renderTags();
            });
            binding.eeTagsGroup.addView(c);
        }
    }

    private void updateState() {
        String title = binding.eeTitleInput.getText().toString().trim();
        String body = binding.eeBodyInput.getText().toString().trim();
        int words = body.isEmpty() ? 0 : body.split("\\s+").length;
        binding.eeWordCount.setText(words + " words");

        boolean can = !title.isEmpty() || !body.isEmpty();
        binding.eeSaveDraftTop.setEnabled(can);
        binding.eeSaveDraftTop.setAlpha(can ? 1f : 0.35f);
        binding.eeDraftBtn.setEnabled(can);
        binding.eePublishBtn.setEnabled(can);
    }

    private void save(boolean draft) {
        String uid = vm().authRepo.getCurrentUid();
        if (uid == null) return;

        JournalEntry e = existing != null ? existing : new JournalEntry();
        e.title = binding.eeTitleInput.getText().toString().trim();
        e.body = binding.eeBodyInput.getText().toString().trim();
        e.date = dateIso;
        e.bookId = attachedBookId;
        e.tags = new ArrayList<>(tags);
        e.draft = draft;
        if (e.kind == null || e.kind.isEmpty()) {
            e.kind = attachedBookId != null ? "note" : "reflection";
        }

        vm().journalRepo.saveEntry(uid, e,
                () -> {
                    if (!isAdded()) return;
                    nav().popBackStack();
                    showToast(draft ? "Draft tucked away in your journal" : "Entry pressed into your journal");
                },
                this::showErrorToast);
    }

    private void openBookPicker() {
        AttachBookSheet.newInstance(attachedBookId, selectedId -> {
            attachedBookId = selectedId;
            updateBookPillUi();
        }).show(getChildFragmentManager(), "attach_book");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public static class AttachBookSheet extends ShelfyBottomSheet {
        interface OnPick { void onPicked(@Nullable String bookId); }
        private String currentId;
        private OnPick onPick;

        static AttachBookSheet newInstance(@Nullable String currentId, OnPick onPick) {
            AttachBookSheet s = new AttachBookSheet();
            s.currentId = currentId;
            s.onPick = onPick;
            return s;
        }

        @Override protected String getSheetTitle() { return "Attach a book"; }
        @Nullable @Override protected String getSheetKicker() { return "From your shelves"; }

        @Nullable
        @Override
        protected View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState) {
            LinearLayout list = new LinearLayout(requireContext());
            list.setOrientation(LinearLayout.VERTICAL);

            if (currentId != null) {
                TextView detach = new TextView(requireContext());
                detach.setText("× Detach book");
                detach.setTextColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
                detach.setPadding(0, UiUtils.dpInt(requireContext(), 12f), 0, UiUtils.dpInt(requireContext(), 12f));
                detach.setOnClickListener(v -> {
                    if (onPick != null) onPick.onPicked(null);
                    dismiss();
                });
                list.addView(detach);
            }

            com.shelfy.app.ui.ShelfyViewModel vm = new androidx.lifecycle.ViewModelProvider(requireActivity()).get(com.shelfy.app.ui.ShelfyViewModel.class);
            Resource<Map<String, ShelfItem>> res = vm.getShelf().getValue();
            if (res != null && res.data != null) {
                for (String bookId : res.data.keySet()) {
                    Book b = vm.bookRepo.getBookById(bookId);
                    LinearLayout row = new LinearLayout(requireContext());
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setPadding(0, UiUtils.dpInt(requireContext(), 10f), 0, UiUtils.dpInt(requireContext(), 10f));

                    BookCoverView cov = new BookCoverView(requireContext());
                    cov.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 34f), UiUtils.dpInt(requireContext(), 51f)));
                    cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);

                    LinearLayout col = new LinearLayout(requireContext());
                    col.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    clp.setMarginStart(UiUtils.dpInt(requireContext(), 12f));
                    col.setLayoutParams(clp);

                    TextView t = new TextView(requireContext());
                    t.setText(b.title);
                    t.setTextSize(17f);
                    TextView a = new TextView(requireContext());
                    a.setText(b.author);
                    a.setTextSize(12f);
                    col.addView(t);
                    col.addView(a);

                    row.addView(cov);
                    row.addView(col);
                    row.setOnClickListener(v -> {
                        if (onPick != null) onPick.onPicked(b.id);
                        dismiss();
                    });
                    list.addView(row);
                }
            }
            return list;
        }
    }
}
