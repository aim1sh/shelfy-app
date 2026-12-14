package com.shelfy.app.ui.screens.social;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.format.DateUtils;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.shelfy.app.R;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.databinding.FragmentNotificationsBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.designsystem.BookCoverView;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NotificationsFragment extends BaseFragment {

    private FragmentNotificationsBinding binding;
    private Set<String> followingSet = Collections.emptySet();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View tb = binding.notifTopbar.getRoot();
        ((TextView) tb.findViewById(R.id.top_bar_title)).setText("Notifications");
        tb.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());
        LinearLayout right = tb.findViewById(R.id.top_bar_right);

        TextView markRead = new TextView(requireContext());
        markRead.setText("Mark read");
        markRead.setTextColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
        markRead.setTextSize(12.5f);
        markRead.setGravity(Gravity.CENTER);
        markRead.setPadding(UiUtils.dpInt(requireContext(), 8f), 0, UiUtils.dpInt(requireContext(), 8f), 0);
        markRead.setOnClickListener(v -> vm().notificationRepo.markAllRead(vm().authRepo.getCurrentUid()));
        right.addView(markRead);

        // Mark notifications read after 600ms
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAdded()) vm().notificationRepo.markAllRead(vm().authRepo.getCurrentUid());
        }, 600L);

        vm().getFollowing().observe(getViewLifecycleOwner(), set -> {
            followingSet = set != null ? set : Collections.emptySet();
        });

        vm().getNotifications().observe(getViewLifecycleOwner(), res -> {
            List<NotificationItem> list = res != null && res.data != null && !res.data.isEmpty()
                    ? res.data : SeedData.getDemoNotices();
            renderGroups(list);
        });
    }

    private void renderGroups(List<NotificationItem> items) {
        binding.notifGroupsContainer.removeAllViews();
        Map<String, List<NotificationItem>> groups = new LinkedHashMap<>();
        groups.put("Today", new ArrayList<>());
        groups.put("Yesterday", new ArrayList<>());
        groups.put("This week", new ArrayList<>());

        long now = System.currentTimeMillis();
        for (NotificationItem n : items) {
            long age = now - n.createdAt;
            if (age < 24 * 3600_000L) groups.get("Today").add(n);
            else if (age < 48 * 3600_000L) groups.get("Yesterday").add(n);
            else groups.get("This week").add(n);
        }

        LayoutInflater inf = LayoutInflater.from(requireContext());
        int gold = ContextCompat.getColor(requireContext(), R.color.gold);
        int rule = UiUtils.resolveColor(requireContext(), R.attr.shelfyRule);

        for (Map.Entry<String, List<NotificationItem>> entry : groups.entrySet()) {
            if (entry.getValue().isEmpty()) continue;

            LinearLayout header = new LinearLayout(requireContext());
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(UiUtils.dpInt(requireContext(), 24f), UiUtils.dpInt(requireContext(), 24f),
                    UiUtils.dpInt(requireContext(), 24f), UiUtils.dpInt(requireContext(), 4f));

            TextView gLabel = new TextView(requireContext());
            gLabel.setText(entry.getKey().toUpperCase());
            gLabel.setTextColor(gold);
            gLabel.setTextSize(10.5f);
            gLabel.setLetterSpacing(0.16f);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.setMarginEnd(UiUtils.dpInt(requireContext(), 12f));
            gLabel.setLayoutParams(glp);

            View line = new View(requireContext());
            line.setLayoutParams(new LinearLayout.LayoutParams(0, UiUtils.dpInt(requireContext(), 1f), 1f));
            line.setBackgroundColor(rule);

            header.addView(gLabel);
            header.addView(line);
            binding.notifGroupsContainer.addView(header);

            for (NotificationItem n : entry.getValue()) {
                View row = inf.inflate(R.layout.item_notification, binding.notifGroupsContainer, false);
                if (!n.read) {
                    row.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.cream_60));
                    row.findViewById(R.id.notif_unread_dot).setVisibility(View.VISIBLE);
                }

                AvatarView av = row.findViewById(R.id.notif_avatar);
                av.bind(n.fromName, n.fromTone, n.fromPhotoUrl);
                row.findViewById(R.id.notif_avatar_box).setOnClickListener(v -> openReaderProfile(n.fromUid));

                ImageView kindIcon = row.findViewById(R.id.notif_kind_icon);
                kindIcon.setImageResource("like".equals(n.kind) ? R.drawable.ic_heart_filled
                        : "comment".equals(n.kind) ? R.drawable.ic_comment
                        : "follow".equals(n.kind) ? R.drawable.ic_users
                        : "finished".equals(n.kind) ? R.drawable.ic_check : R.drawable.ic_list);

                Book b = n.bookId != null && !n.bookId.isEmpty() ? vm().bookRepo.getBookById(n.bookId) : null;
                String msg = n.fromName + " " + n.text + (b != null ? " " + b.title : "");
                SpannableString ss = new SpannableString(msg);
                ss.setSpan(new StyleSpan(Typeface.BOLD), 0, n.fromName.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (b != null) {
                    int bStart = msg.lastIndexOf(b.title);
                    if (bStart >= 0) {
                        ss.setSpan(new StyleSpan(Typeface.BOLD_ITALIC), bStart, bStart + b.title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
                ((TextView) row.findViewById(R.id.notif_text)).setText(ss);

                CharSequence rel = DateUtils.getRelativeTimeSpanString(n.createdAt, now, DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
                ((TextView) row.findViewById(R.id.notif_time)).setText(rel + " ago");

                if ("follow".equals(n.kind)) {
                    MaterialButton fb = row.findViewById(R.id.notif_follow_btn);
                    fb.setVisibility(View.VISIBLE);
                    boolean on = followingSet.contains(n.fromUid);
                    fb.setText(on ? "Following" : "Follow back");
                    fb.setOnClickListener(v -> {
                        String uid = vm().authRepo.getCurrentUid();
                        if (uid == null) return;
                        vm().socialRepo.toggleFollow(uid, vm().getProfileValue(), n.fromUid,
                                () -> showToast(on ? "Unfollowed " + n.fromName : "Following " + n.fromName + " back"),
                                this::showErrorToast);
                    });
                }

                if (b != null) {
                    BookCoverView cov = row.findViewById(R.id.notif_cover);
                    cov.setVisibility(View.VISIBLE);
                    cov.setCover(b.title, b.author, b.cover.bg, b.cover.fg, b.cover.accent, b.cover.pattern, b.cover.serif);
                    cov.setOnClickListener(v -> openBook(b.id));
                }

                binding.notifGroupsContainer.addView(row);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
