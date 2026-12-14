package com.shelfy.app.ui.screens.social;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.ReadingList;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.databinding.FragmentProfileBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.ui.designsystem.StarsView;
import com.shelfy.app.ui.parts.ActivityAdapter;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ProfileFragment extends BaseFragment {

    private FragmentProfileBinding binding;
    @Nullable private String readerId;
    private boolean isOwn = true;
    private Set<String> followingSet = Collections.emptySet();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        readerId = getArguments() != null ? getArguments().getString("readerId") : null;
        String myUid = vm().authRepo.getCurrentUid();
        isOwn = readerId == null || readerId.equals(myUid);

        if (isOwn) {
            binding.profOwnBar.setVisibility(View.VISIBLE);
            binding.profTopbar.getRoot().setVisibility(View.GONE);
            binding.profSettingsBtn.setOnClickListener(v -> navigateTo(R.id.settingsFragment, null));
            binding.profOwnActions.setVisibility(View.VISIBLE);
            binding.profFollowBtn.setVisibility(View.GONE);
            binding.profEditBtn.setOnClickListener(v -> navigateTo(R.id.editProfileFragment, null));
            binding.profShareBtn.setOnClickListener(v -> showToast("Profile link copied"));
            binding.profSecActivity.setAction("Reading room");
            binding.profSecActivity.setOnActionClickListener(v -> navigateTo(R.id.communityFragment, null));

            vm().getMyProfile().observe(getViewLifecycleOwner(), res -> {
                if (res != null && res.data != null) bindProfile(res.data);
            });
        } else {
            binding.profOwnBar.setVisibility(View.GONE);
            View tb = binding.profTopbar.getRoot();
            tb.setVisibility(View.VISIBLE);
            ((TextView) tb.findViewById(R.id.top_bar_kicker)).setText("Reader");
            tb.findViewById(R.id.top_bar_kicker).setVisibility(View.VISIBLE);
            tb.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());
            LinearLayout right = tb.findViewById(R.id.top_bar_right);
            ImageButton more = new ImageButton(requireContext());
            int sz = UiUtils.dpInt(requireContext(), 44f);
            more.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
            more.setBackgroundResource(android.R.color.transparent);
            more.setImageResource(R.drawable.ic_more);
            more.setColorFilter(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
            more.setContentDescription("More");
            more.setOnClickListener(v -> showToast("Profile link copied"));
            right.addView(more);

            binding.profOwnActions.setVisibility(View.GONE);
            binding.profFollowBtn.setVisibility(View.VISIBLE);

            vm().socialRepo.loadUserProfile(readerId, res -> {
                if (isAdded() && binding != null && res.data != null) {
                    ((TextView) tb.findViewById(R.id.top_bar_title)).setText(res.data.name);
                    bindProfile(res.data);
                }
            });
        }

        vm().getFollowing().observe(getViewLifecycleOwner(), set -> {
            followingSet = set != null ? set : Collections.emptySet();
            updateFollowButton();
        });

        renderChart();
        renderLists();
    }

    private void bindProfile(UserProfile p) {
        binding.profAvatar.bind(p.name, p.tone, p.photoUrl);
        binding.profName.setText(p.name != null && !p.name.isEmpty() ? p.name : "Eleanor Marsh");
        binding.profHandle.setText("@" + (p.handle != null && !p.handle.isEmpty() ? p.handle : "eleanor.reads"));
        binding.profBio.setText(p.bio);

        if (isOwn) {
            binding.profLocation.setVisibility(View.VISIBLE);
            String loc = p.location != null && !p.location.isEmpty() ? p.location : "Edinburgh";
            binding.profLocation.setText(loc + " · Reader since 2021");
        } else {
            binding.profLocation.setVisibility(View.GONE);
        }

        binding.profStatBooks.setText(UiUtils.fmtCount(p.booksReadCount > 0 ? p.booksReadCount : 130));
        binding.profStatFollowers.setText(UiUtils.fmtCount(p.followersCount));
        binding.profStatFollowing.setText(UiUtils.fmtCount(p.followingCount));

        binding.profGenresGroup.removeAllViews();
        List<String> genres = p.favoriteGenres != null && !p.favoriteGenres.isEmpty()
                ? p.favoriteGenres : Arrays.asList("Classics", "Fiction", "Poetry", "Mystery");
        for (String g : genres) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText(g);
            c.setCheckable(false);
            c.setChipStrokeColor(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.burgundy_40)));
            c.setTextColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
            c.setOnClickListener(v -> openDiscoverGenre(g));
            binding.profGenresGroup.addView(c);
        }

        List<String> authors = p.favoriteAuthors != null && !p.favoriteAuthors.isEmpty()
                ? p.favoriteAuthors : Arrays.asList("George Eliot", "Kazuo Ishiguro", "Ursula K. Le Guin");
        binding.profAuthors.setText(String.join(" · ", authors));

        // Four Favorites
        binding.profFavoritesRow.removeAllViews();
        List<String> favs = p.favoriteBooks != null && p.favoriteBooks.size() == 4
                ? p.favoriteBooks : Arrays.asList("middlemarch", "remains", "piranesi", "stoner");
        int gap = UiUtils.dpInt(requireContext(), 12f);
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int covW = Math.max(UiUtils.dpInt(requireContext(), 60f), (screenW - UiUtils.dpInt(requireContext(), 48f) - gap * 3) / 4);
        for (int i = 0; i < favs.size(); i++) {
            Book b = vm().bookRepo.getBookById(favs.get(i));
            BookCoverView cov = new BookCoverView(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(covW, Math.round(covW * 1.5f));
            lp.setMarginEnd(i < favs.size() - 1 ? gap : 0);
            cov.setLayoutParams(lp);
            cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
            cov.setOnClickListener(v -> openBook(b.id));
            binding.profFavoritesRow.addView(cov);
        }

        renderRecentlyReviewed();
        renderActivity(p);
        updateFollowButton();
    }

    private void updateFollowButton() {
        if (isOwn || readerId == null || binding == null) return;
        boolean on = followingSet.contains(readerId);
        binding.profFollowBtn.setText(on ? "Following" : "Follow");
        binding.profFollowBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(
                requireContext(), on ? R.color.parchment : R.color.forest)));
        binding.profFollowBtn.setTextColor(ContextCompat.getColor(requireContext(), on ? R.color.ink : R.color.parchment));
        binding.profFollowBtn.setOnClickListener(v -> {
            String myUid = vm().authRepo.getCurrentUid();
            if (myUid == null) return;
            vm().socialRepo.toggleFollow(myUid, vm().getProfileValue(), readerId,
                    () -> showToast(on ? "Unfollowed reader" : "You now follow this reader"),
                    this::showErrorToast);
        });
    }

    private void renderChart() {
        binding.profChartRow.removeAllViews();
        int[] months = {2, 3, 4, 2, 5, 3, 4, 6, 2, 3, 4, 3};
        String letters = "JFMAMJJASOND";
        int curMonth = Calendar.getInstance().get(Calendar.MONTH);
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int forest = ContextCompat.getColor(requireContext(), R.color.forest_75);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        for (int i = 0; i < 12; i++) {
            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            clp.setMarginEnd(i < 11 ? UiUtils.dpInt(requireContext(), 6f) : 0);
            col.setLayoutParams(clp);

            View bar = new View(requireContext());
            bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), months[i] * 9f)));
            bar.setBackgroundColor(i == curMonth ? burgundy : forest);

            TextView lbl = new TextView(requireContext());
            lbl.setText(String.valueOf(letters.charAt(i)));
            lbl.setTextColor(sepia);
            lbl.setTextSize(8.5f);
            lbl.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = UiUtils.dpInt(requireContext(), 4f);
            lbl.setLayoutParams(llp);

            col.addView(bar);
            col.addView(lbl);
            binding.profChartRow.addView(col);
        }
    }

    private void renderRecentlyReviewed() {
        binding.profReviewedList.removeAllViews();
        List<String> ids = isOwn ? Arrays.asList("stoner", "piranesi", "giovanni") : Arrays.asList("rebecca", "stoner", "lefthand");
        double[] stars = {5.0, 4.5, 4.0};
        Typeface displaySemi = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_semibold);
        Typeface lora = ResourcesCompat.getFont(requireContext(), R.font.lora_regular);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int rule = UiUtils.resolveColor(requireContext(), R.attr.shelfyRule);

        for (int i = 0; i < ids.size(); i++) {
            Book b = vm().bookRepo.getBookById(ids.get(i));
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(UiUtils.dpInt(requireContext(), 24f), UiUtils.dpInt(requireContext(), 16f),
                    UiUtils.dpInt(requireContext(), 24f), UiUtils.dpInt(requireContext(), 16f));
            row.setOnClickListener(v -> openBook(b.id));

            BookCoverView cov = new BookCoverView(requireContext());
            cov.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 48f), UiUtils.dpInt(requireContext(), 72f)));
            cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);

            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMarginStart(UiUtils.dpInt(requireContext(), 16f));
            col.setLayoutParams(clp);

            TextView title = new TextView(requireContext());
            title.setText(b.title);
            title.setTypeface(displaySemi);
            title.setTextSize(18f);
            title.setTextColor(ink);

            StarsView sv = new StarsView(requireContext());
            sv.setStarSizeDp(11f);
            sv.setValue((float) stars[i]);

            TextView blurb = new TextView(requireContext());
            blurb.setText(b.blurb);
            blurb.setTypeface(lora);
            blurb.setTextSize(13f);
            blurb.setTextColor(ink);
            blurb.setMaxLines(2);
            blurb.setEllipsize(TextUtils.TruncateAt.END);

            col.addView(title);
            col.addView(sv);
            col.addView(blurb);
            row.addView(cov);
            row.addView(col);
            binding.profReviewedList.addView(row);

            View div = new View(requireContext());
            div.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), 1f)));
            div.setBackgroundColor(rule);
            binding.profReviewedList.addView(div);
        }
    }

    private void renderLists() {
        binding.profListsRow.removeAllViews();
        Typeface displaySemi = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_semibold);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        for (ReadingList l : SeedData.getDemoLists()) {
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 200f), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(UiUtils.dpInt(requireContext(), 16f));
            card.setLayoutParams(lp);
            card.setOnClickListener(v -> showToast("Opening “" + l.title + "”"));

            FrameLayout fan = new FrameLayout(requireContext());
            fan.setBackgroundResource(R.drawable.bg_card_border);
            fan.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), 110f)));

            for (int i = 0; i < Math.min(4, l.bookIds.size()); i++) {
                Book b = vm().bookRepo.getBookById(l.bookIds.get(i));
                BookCoverView cov = new BookCoverView(requireContext());
                FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(UiUtils.dpInt(requireContext(), 58f), UiUtils.dpInt(requireContext(), 87f));
                clp.topMargin = UiUtils.dpInt(requireContext(), 12f);
                clp.leftMargin = UiUtils.dpInt(requireContext(), 14f + i * 32f);
                cov.setLayoutParams(clp);
                cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
                fan.addView(cov);
            }

            TextView title = new TextView(requireContext());
            title.setText(l.title);
            title.setTypeface(displaySemi);
            title.setTextSize(18f);
            title.setTextColor(ink);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = UiUtils.dpInt(requireContext(), 10f);
            title.setLayoutParams(tlp);

            TextView count = new TextView(requireContext());
            count.setText(l.bookIds.size() + " books");
            count.setTextSize(10.5f);
            count.setTextColor(sepia);

            card.addView(fan);
            card.addView(title);
            card.addView(count);
            binding.profListsRow.addView(card);
        }
    }

    private void renderActivity(UserProfile p) {
        if (isOwn) {
            binding.profOwnActivityList.setVisibility(View.VISIBLE);
            binding.profOtherActivityRv.setVisibility(View.GONE);
            binding.profOwnActivityList.removeAllViews();

            String[][] rows = {
                    {"check", "Finished", "stoner", "Mar 04"},
                    {"pen", "Reviewed", "stoner", "Mar 04"},
                    {"bookmark", "Moved bookmark in", "remains", "Today"},
                    {"book", "Started", "lefthand", "Mar 09"}
            };
            int gold = ContextCompat.getColor(requireContext(), R.color.gold);
            int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
            int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);

            for (String[] r : rows) {
                Book b = vm().bookRepo.getBookById(r[2]);
                LinearLayout row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, UiUtils.dpInt(requireContext(), 6f), 0, UiUtils.dpInt(requireContext(), 6f));
                row.setOnClickListener(v -> openBook(b.id));

                FrameLayout iconCircle = new FrameLayout(requireContext());
                int sz = UiUtils.dpInt(requireContext(), 32f);
                iconCircle.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
                iconCircle.setBackgroundResource(R.drawable.bg_circle_rule);
                ImageView iv = new ImageView(requireContext());
                int isz = UiUtils.dpInt(requireContext(), 15f);
                iv.setLayoutParams(new FrameLayout.LayoutParams(isz, isz, Gravity.CENTER));
                iv.setImageResource("check".equals(r[0]) ? R.drawable.ic_check
                        : "pen".equals(r[0]) ? R.drawable.ic_pen
                        : "bookmark".equals(r[0]) ? R.drawable.ic_bookmark : R.drawable.ic_book);
                iv.setColorFilter(gold);
                iconCircle.addView(iv);

                TextView label = new TextView(requireContext());
                label.setText(r[1] + " " + b.title);
                label.setTextColor(ink);
                label.setTextSize(13.5f);
                LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                llp.setMarginStart(UiUtils.dpInt(requireContext(), 12f));
                label.setLayoutParams(llp);

                TextView time = new TextView(requireContext());
                time.setText(r[3]);
                time.setTextColor(sepia);
                time.setTextSize(10.5f);

                row.addView(iconCircle);
                row.addView(label);
                row.addView(time);
                binding.profOwnActivityList.addView(row);
            }
        } else {
            binding.profOwnActivityList.setVisibility(View.GONE);
            binding.profOtherActivityRv.setVisibility(View.VISIBLE);
            binding.profOtherActivityRv.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.profOtherActivityRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
            ActivityAdapter adapter = new ActivityAdapter(true, vm().bookRepo, vm().reviewRepo, new ActivityAdapter.Callbacks() {
                @Override public void onAuthorClick(String uid) {}
                @Override public void onBookClick(String bookId) { openBook(bookId); }
                @Override public void onLikeClick(ActivityItem item, int position) {
                    vm().reviewRepo.toggleLikeOptimistic("activity", item.id, vm().authRepo.getCurrentUid(), () -> {});
                    binding.profOtherActivityRv.getAdapter().notifyItemChanged(position);
                }
                @Override public void onCommentClick(ActivityItem item, Book book) {
                    MainActivity a = mainActivity();
                    if (a != null) a.openCommentsSheet("activity", item.id, book.title, item.uid, book.id);
                }
            });
            binding.profOtherActivityRv.setAdapter(adapter);
            List<ActivityItem> acts = new ArrayList<>();
            for (ActivityItem a : SeedData.getActivity()) {
                if (a.uid.equals(p.uid)) acts.add(a);
            }
            adapter.submitList(acts);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
