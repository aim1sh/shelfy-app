package com.shelfy.app.ui.screens.discover;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.shelfy.app.R;
import com.shelfy.app.data.repository.BookRepository.Era;
import com.shelfy.app.data.repository.BookRepository.Length;
import com.shelfy.app.data.repository.BookRepository.Sort;
import com.shelfy.app.ui.designsystem.ShelfyBottomSheet;

public class FilterSheet extends ShelfyBottomSheet {

    public interface Listener {
        void onFiltersChanged(Sort sort, Length length, Era era);
        int getMatchingCount(Sort sort, Length length, Era era);
    }

    private Sort sort = Sort.POPULAR;
    private Length length = Length.ANY;
    private Era era = Era.ANY;
    @Nullable private Listener listener;

    public static FilterSheet newInstance(Sort sort, Length length, Era era, Listener listener) {
        FilterSheet s = new FilterSheet();
        s.sort = sort;
        s.length = length;
        s.era = era;
        s.listener = listener;
        return s;
    }

    @Override
    protected String getSheetTitle() {
        return "Sort & filter";
    }

    @Nullable
    @Override
    protected String getSheetKicker() {
        return "Refine the aisles";
    }

    @Nullable
    @Override
    protected View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.sheet_filter, container, false);
        ChipGroup sortGroup = v.findViewById(R.id.filter_sort_group);
        ChipGroup lengthGroup = v.findViewById(R.id.filter_length_group);
        ChipGroup eraGroup = v.findViewById(R.id.filter_era_group);
        MaterialButton resetBtn = v.findViewById(R.id.filter_reset_btn);
        MaterialButton applyBtn = v.findViewById(R.id.filter_apply_btn);

        Runnable updateCount = () -> {
            int n = listener != null ? listener.getMatchingCount(sort, length, era) : 0;
            applyBtn.setText("Show " + n + " books");
        };

        for (Sort s : Sort.values()) {
            Chip c = makeChip(inflater, sortGroup, s.label, s == sort);
            c.setOnClickListener(btn -> { sort = s; updateCount.run(); });
            sortGroup.addView(c);
        }
        String[] lenHints = {"", " < 250 pp", " 250–450 pp", " 450+ pp"};
        Length[] lengths = Length.values();
        for (int i = 0; i < lengths.length; i++) {
            Length l = lengths[i];
            Chip c = makeChip(inflater, lengthGroup, l.label + lenHints[i], l == length);
            c.setOnClickListener(btn -> { length = l; updateCount.run(); });
            lengthGroup.addView(c);
        }
        for (Era e : Era.values()) {
            Chip c = makeChip(inflater, eraGroup, e.label, e == era);
            c.setOnClickListener(btn -> { era = e; updateCount.run(); });
            eraGroup.addView(c);
        }

        updateCount.run();

        resetBtn.setOnClickListener(btn -> {
            sort = Sort.POPULAR;
            length = Length.ANY;
            era = Era.ANY;
            if (sortGroup.getChildCount() > 0) ((Chip) sortGroup.getChildAt(0)).setChecked(true);
            if (lengthGroup.getChildCount() > 0) ((Chip) lengthGroup.getChildAt(0)).setChecked(true);
            if (eraGroup.getChildCount() > 0) ((Chip) eraGroup.getChildAt(0)).setChecked(true);
            updateCount.run();
        });

        applyBtn.setOnClickListener(btn -> {
            if (listener != null) listener.onFiltersChanged(sort, length, era);
            dismiss();
        });

        return v;
    }

    private Chip makeChip(LayoutInflater inflater, ChipGroup parent, String text, boolean checked) {
        Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
        c.setText(text);
        c.setCheckable(true);
        c.setChecked(checked);
        return c;
    }
}
