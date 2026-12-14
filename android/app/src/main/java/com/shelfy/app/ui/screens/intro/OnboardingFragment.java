package com.shelfy.app.ui.screens.intro;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.shelfy.app.R;
import com.shelfy.app.databinding.FragmentOnboardingBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

public class OnboardingFragment extends BaseFragment {

    private FragmentOnboardingBinding binding;
    private final View[] dots = new View[3];

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Slide[] slides = {
                new Slide(R.drawable.onboard_1, "PLATE I.", getString(R.string.onboard_1_kicker),
                        getString(R.string.onboard_1_title), getString(R.string.onboard_1_body)),
                new Slide(R.drawable.onboard_2, "PLATE II.", getString(R.string.onboard_2_kicker),
                        getString(R.string.onboard_2_title), getString(R.string.onboard_2_body)),
                new Slide(R.drawable.onboard_3, "PLATE III.", getString(R.string.onboard_3_kicker),
                        getString(R.string.onboard_3_title), getString(R.string.onboard_3_body))
        };

        binding.onboardPager.setAdapter(new SlideAdapter(slides));
        binding.onboardPager.setPageTransformer((page, pos) -> {
            page.setAlpha(1f - Math.min(1f, Math.abs(pos) * 0.45f));
            page.setPivotX(0f);
            page.setRotationY(pos * -9f);
        });

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            View dot = new View(requireContext());
            dot.setContentDescription("Slide " + (i + 1));
            dot.setOnClickListener(v -> binding.onboardPager.setCurrentItem(idx, true));
            dots[i] = dot;
            binding.onboardDots.addView(dot);
        }

        binding.onboardPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateControls(position);
            }
        });
        updateControls(0);

        binding.onboardSkip.setOnClickListener(v -> finishOnboarding());
        binding.onboardNext.setOnClickListener(v -> {
            int cur = binding.onboardPager.getCurrentItem();
            if (cur < 2) {
                binding.onboardPager.setCurrentItem(cur + 1, true);
            } else {
                finishOnboarding();
            }
        });
    }

    private void updateControls(int pos) {
        boolean last = pos == 2;
        binding.onboardSkip.setVisibility(last ? View.INVISIBLE : View.VISIBLE);
        binding.onboardNext.setText(last ? R.string.get_started : R.string.continue_label);

        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int gold = ContextCompat.getColor(requireContext(), R.color.gold);
        int rule = UiUtils.resolveColor(requireContext(), R.attr.shelfyRule);

        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    UiUtils.dpInt(requireContext(), i == pos ? 40f : 16f),
                    UiUtils.dpInt(requireContext(), 5f)
            );
            lp.setMarginEnd(UiUtils.dpInt(requireContext(), 8f));
            dots[i].setLayoutParams(lp);
            dots[i].setBackgroundColor(i == pos ? burgundy : (i < pos ? gold : rule));
        }
    }

    private void finishOnboarding() {
        vm().setOnboardingSeen();
        int dest = vm().authRepo.getCurrentUser() != null ? R.id.homeFragment : R.id.authFragment;
        NavOptions opts = new NavOptions.Builder()
                .setPopUpTo(R.id.onboardingFragment, true)
                .setEnterAnim(R.animator.fade_in)
                .setExitAnim(R.animator.fade_out)
                .build();
        nav().navigate(dest, null, opts);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class Slide {
        final int imageRes;
        final String plate, kicker, title, body;
        Slide(int imageRes, String plate, String kicker, String title, String body) {
            this.imageRes = imageRes;
            this.plate = plate;
            this.kicker = kicker;
            this.title = title;
            this.body = body;
        }
    }

    private static class SlideAdapter extends RecyclerView.Adapter<SlideAdapter.VH> {
        private final Slide[] slides;
        SlideAdapter(Slide[] slides) { this.slides = slides; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding_slide, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Slide s = slides[position];
            h.image.setImageResource(s.imageRes);
            h.plate.setText(s.plate);
            h.kicker.setText(s.kicker);
            h.title.setText(s.title);
            h.body.setText(s.body);
        }

        @Override
        public int getItemCount() { return slides.length; }

        static class VH extends RecyclerView.ViewHolder {
            final ImageView image;
            final TextView plate, kicker, title, body;
            VH(View v) {
                super(v);
                image = v.findViewById(R.id.slide_image);
                plate = v.findViewById(R.id.slide_plate);
                kicker = v.findViewById(R.id.slide_kicker);
                title = v.findViewById(R.id.slide_title);
                body = v.findViewById(R.id.slide_body);
            }
        }
    }
}
