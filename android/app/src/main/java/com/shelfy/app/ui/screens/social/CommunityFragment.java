package com.shelfy.app.ui.screens.social;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.databinding.FragmentCommunityBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.parts.ActivityAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class CommunityFragment extends BaseFragment {

    private FragmentCommunityBinding binding;
    private String kindFilter = "all";
    private ActivityAdapter topAdapter;
    private ActivityAdapter restAdapter;
    private Set<String> followingSet = Collections.emptySet();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCommunityBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View topBar = binding.commTopbar.getRoot();
        ((TextView) topBar.findViewById(R.id.top_bar_kicker)).setText("Community");
        topBar.findViewById(R.id.top_bar_kicker).setVisibility(View.VISIBLE);
        ((TextView) topBar.findViewById(R.id.top_bar_title)).setText("The Reading Room");
        topBar.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());

        String full = "Notes from the Reading Room";
        SpannableString ss = new SpannableString(full);
        int idx = full.indexOf("Reading Room");
        ss.setSpan(new StyleSpan(Typeface.ITALIC), idx, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.burgundy)), idx, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.commHeading.setText(ss);

        String[][] chips = {{"all", "Everything"}, {"review", "Reviews"}, {"finished", "Finished"}, {"milestone", "Milestones"}, {"shelved", "Shelved"}};
        for (String[] c : chips) {
            Chip chip = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            chip.setText(c[1]);
            chip.setCheckable(true);
            chip.setChecked(c[0].equals(kindFilter));
            chip.setOnClickListener(v -> {
                kindFilter = c[0];
                loadFeed();
            });
            binding.commFilterChips.addView(chip);
        }

        ActivityAdapter.Callbacks cb = new ActivityAdapter.Callbacks() {
            @Override public void onAuthorClick(String uid) { openReaderProfile(uid); }
            @Override public void onBookClick(String bookId) { openBook(bookId); }
            @Override public void onLikeClick(ActivityItem item, int position) {
                vm().reviewRepo.toggleLikeOptimistic("activity", item.id, vm().authRepo.getCurrentUid(),
                        () -> showErrorToast("Could not update like"));
                topAdapter.notifyDataSetChanged();
                restAdapter.notifyDataSetChanged();
            }
            @Override public void onCommentClick(ActivityItem item, Book book) {
                MainActivity a = mainActivity();
                if (a != null) a.openCommentsSheet("activity", item.id, book.title, item.uid, book.id);
            }
        };

        topAdapter = new ActivityAdapter(false, vm().bookRepo, vm().reviewRepo, cb);
        restAdapter = new ActivityAdapter(false, vm().bookRepo, vm().reviewRepo, cb);

        binding.commTopRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.commTopRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.commTopRv.setAdapter(topAdapter);

        binding.commRestRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.commRestRv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.commRestRv.setAdapter(restAdapter);

        binding.commRefresh.setOnRefreshListener(this::loadFeed);

        vm().getFollowing().observe(getViewLifecycleOwner(), set -> {
            followingSet = set != null ? set : Collections.emptySet();
            renderSuggestedReaders();
            loadFeed();
        });
        renderSuggestedReaders();
        loadFeed();
    }

    private void loadFeed() {
        List<String> uids = new ArrayList<>(followingSet);
        vm().socialRepo.loadFollowingFeed(uids, kindFilter, null, 20, res -> {
            if (!isAdded() || binding == null) return;
            binding.commRefresh.setRefreshing(false);
            if (res.data == null) return;
            List<ActivityItem> list = res.data;
            int split = Math.min(3, list.size());
            topAdapter.submitList(list.subList(0, split));
            restAdapter.submitList(list.subList(split, list.size()));
            binding.commSuggestedBox.setVisibility("all".equals(kindFilter) ? View.VISIBLE : View.GONE);
        });
    }

    private void renderSuggestedReaders() {
        binding.commReadersRow.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(requireContext());
        List<UserProfile> readers = SeedData.getReaders();
        for (String id : Arrays.asList("harriet", "sol", "mei", "iris")) {
            UserProfile r = null;
            for (UserProfile u : readers) if (u.uid.equals(id)) { r = u; break; }
            if (r == null) continue;
            final UserProfile reader = r;

            View card = inf.inflate(R.layout.item_reader_card, binding.commReadersRow, false);
            ((AvatarView) card.findViewById(R.id.rc_avatar)).bind(reader.name, reader.tone, reader.photoUrl);
            ((TextView) card.findViewById(R.id.rc_name)).setText(reader.name);
            ((TextView) card.findViewById(R.id.rc_handle)).setText("@" + reader.handle);
            ((TextView) card.findViewById(R.id.rc_bio)).setText(reader.bio);
            MaterialButton btn = card.findViewById(R.id.rc_follow_btn);

            boolean isFollowing = followingSet.contains(reader.uid);
            btn.setText(isFollowing ? "Following" : "Follow");
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(
                    requireContext(), isFollowing ? R.color.parchment : R.color.forest)));
            btn.setTextColor(ContextCompat.getColor(requireContext(), isFollowing ? R.color.ink : R.color.parchment));

            btn.setOnClickListener(v -> {
                String uid = vm().authRepo.getCurrentUid();
                if (uid == null) return;
                vm().socialRepo.toggleFollow(uid, vm().getProfileValue(), reader.uid,
                        () -> showToast(isFollowing ? "Unfollowed " + reader.name : "You now follow " + reader.name),
                        this::showErrorToast);
            });

            card.setOnClickListener(v -> openReaderProfile(reader.uid));
            binding.commReadersRow.addView(card);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
