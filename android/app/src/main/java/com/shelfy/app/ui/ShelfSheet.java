package com.shelfy.app.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.repository.ShelfRepository;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.ShelfyBottomSheet;
import com.shelfy.app.util.UiUtils;

import java.util.Map;

public class ShelfSheet extends ShelfyBottomSheet {

    private static final String ARG_BOOK_ID = "book_id";

    public static ShelfSheet newInstance(String bookId) {
        ShelfSheet s = new ShelfSheet();
        Bundle b = new Bundle();
        b.putString(ARG_BOOK_ID, bookId);
        s.setArguments(b);
        return s;
    }

    private ShelfyViewModel vm;
    private Book book;

    @Override
    protected String getSheetTitle() {
        return "Add to shelf";
    }

    @Nullable
    @Override
    protected String getSheetKicker() {
        String id = getArguments() != null ? getArguments().getString(ARG_BOOK_ID) : "";
        vm = new ViewModelProvider(requireActivity()).get(ShelfyViewModel.class);
        book = vm.bookRepo.getBookById(id);
        return book.title;
    }

    @Nullable
    @Override
    protected View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.sheet_shelf, container, false);
        BookCoverView cover = v.findViewById(R.id.sheet_book_cover);
        TextView title = v.findViewById(R.id.sheet_book_title);
        TextView author = v.findViewById(R.id.sheet_book_author);
        LinearLayout rowsContainer = v.findViewById(R.id.sheet_status_rows);
        View removeBtn = v.findViewById(R.id.sheet_remove_btn);

        cover.setCover(book.title, book.author, book.cover.bg, book.cover.fg, book.cover.accent, book.cover.pattern, book.cover.serif);
        title.setText(book.title);
        author.setText(book.author);

        Resource<Map<String, ShelfItem>> res = vm.getShelf().getValue();
        ShelfItem curItem = res != null && res.data != null ? res.data.get(book.id) : null;
        String currentStatus = curItem != null ? curItem.status : null;

        String[] keys = {"want", "reading", "read", "dnf"};
        int[] icons = {R.drawable.ic_bookmark, R.drawable.ic_book, R.drawable.ic_check, R.drawable.ic_x};

        for (int i = 0; i < keys.length; i++) {
            String st = keys[i];
            boolean on = st.equals(currentStatus);
            View row = inflater.inflate(R.layout.item_shelf_status_row, rowsContainer, false);
            ImageView icon = row.findViewById(R.id.row_icon);
            TextView label = row.findViewById(R.id.row_label);
            ImageView check = row.findViewById(R.id.row_check);

            icon.setImageResource(icons[i]);
            label.setText(ShelfRepository.statusLabel(st));
            if (on) {
                row.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
                icon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.parchment));
                label.setTextColor(ContextCompat.getColor(requireContext(), R.color.parchment));
                check.setVisibility(View.VISIBLE);
            } else {
                row.setBackgroundResource(R.drawable.bg_card_border);
                int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
                icon.setColorFilter(ink);
                label.setTextColor(ink);
                check.setVisibility(View.GONE);
            }

            row.setOnClickListener(btn -> {
                UiUtils.hapticTick(btn);
                String uid = vm.authRepo.getCurrentUid();
                vm.shelfRepo.setStatus(uid, vm.getProfileValue(), book, st, null, null);
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showToast(book.title + " shelved under " + ShelfRepository.statusLabel(st));
                }
                new Handler(Looper.getMainLooper()).postDelayed(this::dismissAllowingStateLoss, 260L);
            });
            rowsContainer.addView(row);
        }

        if (currentStatus != null) {
            removeBtn.setVisibility(View.VISIBLE);
            removeBtn.setOnClickListener(btn -> {
                String uid = vm.authRepo.getCurrentUid();
                vm.shelfRepo.setStatus(uid, vm.getProfileValue(), book, null, null, null);
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showToast("Removed from your shelves");
                }
                dismissAllowingStateLoss();
            });
        } else {
            removeBtn.setVisibility(View.GONE);
        }

        return v;
    }
}
