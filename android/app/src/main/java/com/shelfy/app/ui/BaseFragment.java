package com.shelfy.app.ui;

import android.animation.Animator;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.util.UiUtils;

public abstract class BaseFragment extends Fragment {

    protected ShelfyViewModel vm() {
        return new ViewModelProvider(requireActivity()).get(ShelfyViewModel.class);
    }

    @Nullable
    protected MainActivity mainActivity() {
        return getActivity() instanceof MainActivity ? (MainActivity) getActivity() : null;
    }

    protected NavController nav() {
        return NavHostFragment.findNavController(this);
    }

    protected void showToast(String msg) {
        MainActivity a = mainActivity();
        if (a != null) a.showToast(msg);
    }

    protected void showErrorToast(String msg) {
        MainActivity a = mainActivity();
        if (a != null) a.showErrorToast(msg);
    }

    protected NavOptions pageTurn() {
        MainActivity a = mainActivity();
        return a != null ? a.pageTurnOptions() : new NavOptions.Builder().build();
    }

    protected void navigateTo(@IdRes int destId, @Nullable Bundle args) {
        nav().navigate(destId, args, pageTurn());
    }

    protected void openBook(String bookId) {
        Bundle b = new Bundle();
        b.putString("bookId", bookId);
        navigateTo(R.id.bookDetailsFragment, b);
    }

    protected void openReaderProfile(@Nullable String readerId) {
        Bundle b = new Bundle();
        if (readerId != null) b.putString("readerId", readerId);
        navigateTo(R.id.profileFragment, b);
    }

    protected void openDiscoverGenre(@Nullable String genre) {
        Bundle b = new Bundle();
        if (genre != null) b.putString("genre", genre);
        navigateTo(R.id.discoverFragment, b);
    }

    protected void openProgress(String bookId) {
        Bundle b = new Bundle();
        b.putString("bookId", bookId);
        navigateTo(R.id.progressFragment, b);
    }

    protected void openReview(String bookId) {
        Bundle b = new Bundle();
        b.putString("bookId", bookId);
        navigateTo(R.id.reviewFragment, b);
    }

    protected void openEntryEditor(@Nullable String entryId, @Nullable String bookId) {
        Bundle b = new Bundle();
        if (entryId != null) b.putString("entryId", entryId);
        if (bookId != null) b.putString("bookId", bookId);
        navigateTo(R.id.entryEditorFragment, b);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // High cameraDistance and left-edge pivot for 3D page-turn animation
        view.setPivotX(0f);
        view.setCameraDistance(view.getResources().getDisplayMetrics().density * 1400f * 8f);
    }

    @Nullable
    @Override
    public Animator onCreateAnimator(int transit, boolean enter, int nextAnim) {
        if (!UiUtils.animationsEnabled(requireContext())) {
            return null;
        }
        return super.onCreateAnimator(transit, enter, nextAnim);
    }
}
