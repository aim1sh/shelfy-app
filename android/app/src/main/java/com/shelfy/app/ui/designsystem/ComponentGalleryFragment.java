package com.shelfy.app.ui.designsystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

import java.util.HashSet;
import java.util.Set;

/**
 * Debug-only Component Gallery showcasing all Shelfy design system components and 10 book cover patterns.
 */
public class ComponentGalleryFragment extends BaseFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_component_gallery, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        View tb = view.findViewById(R.id.cg_topbar);
        ((TextView) tb.findViewById(R.id.top_bar_title)).setText("Component Gallery");
        tb.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());

        AvatarView av = view.findViewById(R.id.cg_avatar);
        av.bind("Eleanor Marsh", "#713b42", null);

        LinearLayout row = view.findViewById(R.id.cg_covers_row);
        Set<String> seenPatterns = new HashSet<>();
        for (Book b : SeedData.getBooks()) {
            if (seenPatterns.add(b.cover.pattern)) {
                BookCoverView cov = new BookCoverView(requireContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        UiUtils.dpInt(requireContext(), 88f),
                        UiUtils.dpInt(requireContext(), 132f)
                );
                lp.setMarginEnd(UiUtils.dpInt(requireContext(), 12f));
                cov.setLayoutParams(lp);
                cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
                cov.setOnClickListener(v -> showToast("Pattern: " + b.cover.pattern));
                row.addView(cov);
            }
        }
    }
}
