package com.shelfy.app.ui.screens.book;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shelfy.app.R;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.databinding.FragmentReviewBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

import java.util.Calendar;
import java.util.Map;

public class ReviewFragment extends BaseFragment {

    private static final String[] MOOD = {"", "Not for me", "Had its moments", "A good read", "A great read", "A lifelong favorite"};

    private FragmentReviewBinding binding;
    private Book book;
    private float rating = 0f;
    private boolean isPublic = true;
    private boolean publishing = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String bookId = getArguments() != null ? getArguments().getString("bookId", "piranesi") : "piranesi";
        book = vm().bookRepo.getBookById(bookId);

        binding.revBookCover.setCover(book.title, book.author, book.cover.bg, book.cover.fg, book.cover.accent, book.cover.pattern, book.cover.serif);
        binding.revBookTitle.setText(book.title);
        binding.revBookAuthor.setText(book.author + ", " + book.year);
        binding.revCancel.setOnClickListener(v -> nav().popBackStack());

        Resource<Map<String, ShelfItem>> shelfRes = vm().getShelf().getValue();
        ShelfItem existing = shelfRes != null && shelfRes.data != null ? shelfRes.data.get(book.id) : null;
        if (existing != null && existing.rating > 0) {
            rating = (float) existing.rating;
            binding.revStarInput.setValue(rating);
        }

        binding.revStarInput.setOnRatingChangeListener(r -> {
            rating = r;
            updateRatingUi();
        });

        binding.revEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String t = s.toString().trim();
                int words = t.isEmpty() ? 0 : t.split("\\s+").length;
                binding.revWordCount.setText(words + " words");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.revPubCard.setOnClickListener(v -> { isPublic = true; updateVisibilityCards(); });
        binding.revPrivCard.setOnClickListener(v -> { isPublic = false; updateVisibilityCards(); });

        binding.revPublishTop.setOnClickListener(v -> publish());
        binding.revPublishBtn.setOnClickListener(v -> publish());

        updateRatingUi();
        updateVisibilityCards();
    }

    private void updateRatingUi() {
        boolean can = rating > 0f && !publishing;
        binding.revPublishTop.setEnabled(can);
        binding.revPublishTop.setAlpha(can ? 1f : 0.35f);
        binding.revPublishBtn.setEnabled(can);
        binding.revPublishBtn.setText(rating > 0f ? "Publish review" : "Choose a rating to publish");

        if (rating > 0f) {
            int idx = Math.min(5, Math.max(1, (int) Math.ceil(rating)));
            binding.revMood.setText(MOOD[idx] + " · " + rating + " / 5");
            binding.revMood.setTextColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
        } else {
            binding.revMood.setText("Half-stars welcome. Tap the left of a star.");
            binding.revMood.setTextColor(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary));
        }
    }

    private void updateVisibilityCards() {
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int parchment = UiUtils.resolveColor(requireContext(), R.attr.shelfyBackground);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        if (isPublic) {
            binding.revPubCard.setBackgroundColor(ink);
            binding.revPubIcon.setColorFilter(parchment);
            binding.revPubTitle.setTextColor(parchment);
            binding.revPubSub.setTextColor(parchment);

            binding.revPrivCard.setBackgroundResource(R.drawable.bg_card_border);
            binding.revPrivIcon.setColorFilter(ink);
            binding.revPrivTitle.setTextColor(ink);
            binding.revPrivSub.setTextColor(sepia);
        } else {
            binding.revPrivCard.setBackgroundColor(ink);
            binding.revPrivIcon.setColorFilter(parchment);
            binding.revPrivTitle.setTextColor(parchment);
            binding.revPrivSub.setTextColor(parchment);

            binding.revPubCard.setBackgroundResource(R.drawable.bg_card_border);
            binding.revPubIcon.setColorFilter(ink);
            binding.revPubTitle.setTextColor(ink);
            binding.revPubSub.setTextColor(sepia);
        }
    }

    private void publish() {
        if (rating <= 0f || publishing) return;
        String uid = vm().authRepo.getCurrentUid();
        if (uid == null) return;
        publishing = true;
        updateRatingUi();
        UiUtils.hapticTick(binding.revPublishBtn);

        String text = binding.revEditText.getText() != null ? binding.revEditText.getText().toString() : "";
        boolean spoiler = binding.revSpoilerSwitch.isChecked();

        vm().reviewRepo.publishReview(uid, vm().getProfileValue(), book, rating, text, spoiler, isPublic,
                () -> {
                    if (!isAdded() || binding == null) return;
                    binding.revStampYear.setText("SHELFY · " + Calendar.getInstance().get(Calendar.YEAR));
                    binding.revStampStars.setValue(rating);
                    binding.revStampStars.setStarSizeDp(12f);
                    binding.revFiledOverlay.setVisibility(View.VISIBLE);
                    UiUtils.animateStamp(binding.revFiledStamp, 0L);

                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!isAdded()) return;
                        nav().popBackStack();
                        showToast(isPublic ? "Review published to the reading room" : "Private review saved to your journal");
                    }, 1300L);
                },
                err -> {
                    publishing = false;
                    updateRatingUi();
                    showErrorToast(err);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
