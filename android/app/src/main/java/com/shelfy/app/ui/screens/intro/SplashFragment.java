package com.shelfy.app.ui.screens.intro;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavOptions;

import com.shelfy.app.R;
import com.shelfy.app.databinding.FragmentSplashBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

public class SplashFragment extends BaseFragment {

    private FragmentSplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated = false;
    private final Runnable autoAdvance = this::advance;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        UiUtils.animateStamp(binding.splashEmblem, 200L);
        UiUtils.animateRise(binding.splashWordmark, 700L);
        UiUtils.animateRise(binding.splashFleuron, 1000L);
        UiUtils.animateRise(binding.splashTagline, 1200L);

        if (UiUtils.animationsEnabled(requireContext())) {
            binding.splashBottom.setAlpha(0f);
            binding.splashBottom.animate().alpha(1f).setDuration(350L).setStartDelay(1800L).start();
            pulseDot(binding.splashDot1, 0L);
            pulseDot(binding.splashDot2, 200L);
            pulseDot(binding.splashDot3, 400L);
        }

        binding.splashRoot.setOnClickListener(v -> advance());
        handler.postDelayed(autoAdvance, 3200L);
    }

    private void pulseDot(View dot, long delay) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(dot, View.ALPHA, 0.25f, 1f);
        anim.setDuration(700L);
        anim.setStartDelay(delay);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        anim.start();
    }

    private void advance() {
        if (navigated || !isAdded()) return;
        navigated = true;
        handler.removeCallbacks(autoAdvance);

        int dest;
        if (!vm().isOnboardingSeen()) {
            dest = R.id.onboardingFragment;
        } else if (vm().authRepo.getCurrentUser() != null) {
            dest = R.id.homeFragment;
        } else {
            dest = R.id.authFragment;
        }

        NavOptions opts = new NavOptions.Builder()
                .setPopUpTo(R.id.splashFragment, true)
                .setEnterAnim(R.animator.fade_in)
                .setExitAnim(R.animator.fade_out)
                .build();
        nav().navigate(dest, null, opts);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(autoAdvance);
        binding = null;
    }
}
