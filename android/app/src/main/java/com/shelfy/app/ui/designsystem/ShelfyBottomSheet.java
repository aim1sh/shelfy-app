package com.shelfy.app.ui.designsystem;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.shelfy.app.R;

/**
 * Base BottomSheetDialogFragment: ink 45% scrim, parchment background, 18dp top corners,
 * drag handle, mono kicker + Cormorant 24sp title, close X, STATE_EXPANDED, max 86% height.
 */
public abstract class ShelfyBottomSheet extends BottomSheetDialogFragment {

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext(), R.style.ThemeOverlay_Shelfy_BottomSheetDialog);
        dialog.setOnShowListener(d -> {
            BottomSheetDialog bsd = (BottomSheetDialog) d;
            FrameLayout bottomSheet = bsd.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
                int maxH = (int) (requireContext().getResources().getDisplayMetrics().heightPixels * 0.86f);
                behavior.setMaxHeight(maxH);
            }
            Window w = bsd.getWindow();
            if (w != null) {
                w.setDimAmount(0.45f);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.view_bottom_sheet_base, container, false);
        TextView kickerView = root.findViewById(R.id.sheet_kicker);
        TextView titleView = root.findViewById(R.id.sheet_title);
        ImageButton closeBtn = root.findViewById(R.id.sheet_close);
        FrameLayout contentHost = root.findViewById(R.id.sheet_content);

        String kicker = getSheetKicker();
        if (kicker != null && !kicker.isEmpty()) {
            kickerView.setText(kicker);
            kickerView.setVisibility(View.VISIBLE);
        }
        titleView.setText(getSheetTitle());
        closeBtn.setOnClickListener(v -> dismiss());

        View content = onCreateSheetContent(inflater, contentHost, savedInstanceState);
        if (content != null && content.getParent() == null) {
            contentHost.addView(content);
        }
        return root;
    }

    protected abstract String getSheetTitle();

    @Nullable
    protected String getSheetKicker() {
        return null;
    }

    @Nullable
    protected abstract View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState);
}
