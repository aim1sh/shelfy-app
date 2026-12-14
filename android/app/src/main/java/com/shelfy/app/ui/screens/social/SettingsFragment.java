package com.shelfy.app.ui.screens.social;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.navigation.NavOptions;

import com.google.android.material.button.MaterialButton;
import com.shelfy.app.BuildConfig;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.databinding.FragmentSettingsBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.ui.designsystem.ShelfyBottomSheet;
import com.shelfy.app.ui.designsystem.ShelfySwitch;
import com.shelfy.app.util.UiUtils;

public class SettingsFragment extends BaseFragment {

    private FragmentSettingsBinding binding;
    private UserProfile profile = new UserProfile();
    @Nullable private String expandedKey = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View tb = binding.setTopbar.getRoot();
        ((TextView) tb.findViewById(R.id.top_bar_title)).setText("Settings");
        tb.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());

        vm().getMyProfile().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                profile = res.data;
                if (profile.settings == null) profile.settings = new UserProfile.UserSettings();
                if (profile.settings.notif == null) profile.settings.notif = new UserProfile.NotifSettings();
                binding.setAvatar.bind(profile.name, profile.tone, profile.photoUrl);
                binding.setName.setText(profile.name != null && !profile.name.isEmpty() ? profile.name : "Eleanor Marsh");
                binding.setHandle.setText("@" + (profile.handle != null && !profile.handle.isEmpty() ? profile.handle : "eleanor.reads"));
                rebuildGroups();
            }
        });

        rebuildGroups();
    }

    private void rebuildGroups() {
        binding.setAccountGroup.removeAllViews();
        binding.setPrefsGroup.removeAllViews();
        binding.setLogoutGroup.removeAllViews();
        binding.setDebugGroup.removeAllViews();

        String email = vm().authRepo.getCurrentUser() != null && vm().authRepo.getCurrentUser().getEmail() != null
                ? vm().authRepo.getCurrentUser().getEmail() : "eleanor@marsh.co.uk";

        // Account
        addRow(binding.setAccountGroup, R.drawable.ic_pen, "Edit profile", null, false, null,
                v -> navigateTo(R.id.editProfileFragment, null));
        addDivider(binding.setAccountGroup);
        addRow(binding.setAccountGroup, R.drawable.ic_mail, "Account settings", email, false, buildAccountContent(email),
                v -> toggleExpand("acct"));
        addDivider(binding.setAccountGroup);
        addRow(binding.setAccountGroup, R.drawable.ic_shield, "Privacy settings", null, false, buildPrivacyContent(),
                v -> toggleExpand("priv"));

        // Preferences
        addRow(binding.setPrefsGroup, R.drawable.ic_bell, "Notification preferences", null, false, buildNotifContent(),
                v -> toggleExpand("notif"));
        addDivider(binding.setPrefsGroup);
        String theme = vm().getTheme().getValue() != null ? vm().getTheme().getValue() : "Parchment";
        addRow(binding.setPrefsGroup, R.drawable.ic_palette, "Appearance", theme, false, buildAppearanceContent(theme),
                v -> toggleExpand("look"));
        addDivider(binding.setPrefsGroup);
        int goal = profile.yearlyGoal > 0 ? profile.yearlyGoal : 52;
        addRow(binding.setPrefsGroup, R.drawable.ic_book, "Reading preferences", goal + " / year", false, buildReadingContent(goal),
                v -> toggleExpand("read"));
        addDivider(binding.setPrefsGroup);
        addRow(binding.setPrefsGroup, R.drawable.ic_help, "Help & support", null, false, null,
                v -> showToast("The librarian will be with you shortly"));

        // Debug
        if (BuildConfig.DEBUG) {
            binding.setDebugSection.setVisibility(View.VISIBLE);
            addRow(binding.setDebugGroup, R.drawable.ic_grid, "Component Gallery", null, false, null,
                    v -> navigateTo(R.id.componentGalleryFragment, null));
            addDivider(binding.setDebugGroup);
            addRow(binding.setDebugGroup, R.drawable.ic_book, "Seed demo data", null, false, null,
                    v -> vm().authRepo.seedDemoData(vm().authRepo.getCurrentUid(), res -> {
                        if (res.status == Resource.Status.SUCCESS) showToast("Demo library seeded to Firestore");
                        else if (res.status == Resource.Status.ERROR) showErrorToast(res.message);
                    }));
        }

        // Log out
        addRow(binding.setLogoutGroup, R.drawable.ic_logout, "Log out", null, true, null,
                v -> openLogoutSheet());
    }

    private void toggleExpand(String key) {
        expandedKey = key.equals(expandedKey) ? null : key;
        rebuildGroups();
    }

    private void addDivider(LinearLayout parent) {
        View div = new View(requireContext());
        div.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), 1f)));
        div.setBackgroundColor(UiUtils.resolveColor(requireContext(), R.attr.shelfyRule));
        parent.addView(div);
    }

    private void addRow(LinearLayout parent, @DrawableRes int iconRes, String label, @Nullable String detail,
                        boolean danger, @Nullable View expandedContent, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(UiUtils.dpInt(requireContext(), 56f));
        row.setPadding(UiUtils.dpInt(requireContext(), 20f), 0, UiUtils.dpInt(requireContext(), 20f), 0);
        row.setOnClickListener(onClick);

        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);

        ImageView icon = new ImageView(requireContext());
        int isz = UiUtils.dpInt(requireContext(), 19f);
        icon.setLayoutParams(new LinearLayout.LayoutParams(isz, isz));
        icon.setImageResource(iconRes);
        icon.setColorFilter(danger ? burgundy : sepia);

        TextView lbl = new TextView(requireContext());
        lbl.setText(label);
        lbl.setTextColor(danger ? burgundy : ink);
        lbl.setTextSize(14.5f);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        llp.setMarginStart(UiUtils.dpInt(requireContext(), 14f));
        lbl.setLayoutParams(llp);

        row.addView(icon);
        row.addView(lbl);

        if (detail != null) {
            TextView det = new TextView(requireContext());
            det.setText(detail);
            det.setTextColor(sepia);
            det.setTextSize(12.5f);
            det.setMaxWidth(UiUtils.dpInt(requireContext(), 120f));
            det.setMaxLines(1);
            det.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.setMarginEnd(UiUtils.dpInt(requireContext(), 8f));
            det.setLayoutParams(dlp);
            row.addView(det);
        }

        if (!danger) {
            ImageView chev = new ImageView(requireContext());
            int csz = UiUtils.dpInt(requireContext(), 16f);
            chev.setLayoutParams(new LinearLayout.LayoutParams(csz, csz));
            chev.setImageResource(expandedContent != null ? R.drawable.ic_chev_d : R.drawable.ic_chev_r);
            chev.setColorFilter(sepia);
            boolean isOpen = isExpandedForLabel(label);
            if (expandedContent != null && isOpen) chev.setRotation(180f);
            row.addView(chev);
        }

        parent.addView(row);

        if (expandedContent != null && isExpandedForLabel(label)) {
            LinearLayout box = new LinearLayout(requireContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.cream_40));
            box.setPadding(UiUtils.dpInt(requireContext(), 20f), UiUtils.dpInt(requireContext(), 12f),
                    UiUtils.dpInt(requireContext(), 20f), UiUtils.dpInt(requireContext(), 12f));
            box.addView(expandedContent);
            parent.addView(box);
        }
    }

    private boolean isExpandedForLabel(String label) {
        if ("Account settings".equals(label)) return "acct".equals(expandedKey);
        if ("Privacy settings".equals(label)) return "priv".equals(expandedKey);
        if ("Notification preferences".equals(label)) return "notif".equals(expandedKey);
        if ("Appearance".equals(label)) return "look".equals(expandedKey);
        if ("Reading preferences".equals(label)) return "read".equals(expandedKey);
        return false;
    }

    private View buildAccountContent(String email) {
        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(makeActionPair("Email", email, null));
        col.addView(makeActionPair("Password", "Change", v ->
                vm().authRepo.sendPasswordReset(email, res -> {
                    if (res.status == Resource.Status.SUCCESS) showToast("Password reset link sent");
                })));
        col.addView(makeActionPair("Export my library", "CSV", v -> showToast("Export prepared: 22 books, 3 entries")));
        return col;
    }

    private View makeActionPair(String left, String right, @Nullable View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, UiUtils.dpInt(requireContext(), 6f), 0, UiUtils.dpInt(requireContext(), 6f));
        TextView l = new TextView(requireContext());
        l.setText(left);
        l.setTextColor(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary));
        l.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView r = new TextView(requireContext());
        r.setText(right);
        r.setTextColor(onClick != null ? ContextCompat.getColor(requireContext(), R.color.burgundy)
                : UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
        if (onClick != null) r.setOnClickListener(onClick);
        row.addView(l);
        row.addView(r);
        return row;
    }

    private View buildPrivacyContent() {
        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(makeToggleLine("Private profile", profile.settings.privateProfile, v -> {
            profile.settings.privateProfile = v;
            saveSettings();
        }));
        col.addView(makeToggleLine("Hide reading activity", profile.settings.hideActivity, v -> {
            profile.settings.hideActivity = v;
            saveSettings();
        }));
        col.addView(makeToggleLine("Blur spoilers by default", profile.settings.blurSpoilers, v -> {
            profile.settings.blurSpoilers = v;
            saveSettings();
        }));
        return col;
    }

    private View buildNotifContent() {
        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(makeToggleLine("Likes on my reviews", profile.settings.notif.likes, v -> { profile.settings.notif.likes = v; saveSettings(); }));
        col.addView(makeToggleLine("Comments", profile.settings.notif.comments, v -> { profile.settings.notif.comments = v; saveSettings(); }));
        col.addView(makeToggleLine("New followers", profile.settings.notif.follows, v -> { profile.settings.notif.follows = v; saveSettings(); }));
        col.addView(makeToggleLine("Friends finish a book", profile.settings.notif.friends, v -> { profile.settings.notif.friends = v; saveSettings(); }));
        col.addView(makeToggleLine("Sunday reading digest", profile.settings.notif.digest, v -> { profile.settings.notif.digest = v; saveSettings(); }));
        return col;
    }

    private View buildAppearanceContent(String currentTheme) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[][] themes = {
                {"Parchment", "#f2e8d5", "#292721"},
                {"Antique", "#e6d8bd", "#34483b"},
                {"Lamplight", "#292721", "#e6d8bd"}
        };
        Typeface displayItalic = ResourcesCompat.getFont(requireContext(), R.font.cormorant_garamond_italic);

        for (int i = 0; i < themes.length; i++) {
            String[] t = themes[i];
            boolean on = t[0].equals(currentTheme);
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(UiUtils.dpInt(requireContext(), 8f), UiUtils.dpInt(requireContext(), 8f),
                    UiUtils.dpInt(requireContext(), 8f), UiUtils.dpInt(requireContext(), 8f));
            card.setBackgroundResource(R.drawable.bg_card_border);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMarginEnd(i < 2 ? UiUtils.dpInt(requireContext(), 8f) : 0);
            card.setLayoutParams(lp);

            TextView swatch = new TextView(requireContext());
            swatch.setText("Aa");
            swatch.setTypeface(displayItalic);
            swatch.setTextSize(20f);
            swatch.setGravity(Gravity.CENTER);
            swatch.setBackgroundColor(Color.parseColor(t[1]));
            swatch.setTextColor(Color.parseColor(t[2]));
            swatch.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dpInt(requireContext(), 48f)));

            TextView name = new TextView(requireContext());
            name.setText(t[0]);
            name.setTextSize(11.5f);
            name.setTextColor(on ? ContextCompat.getColor(requireContext(), R.color.burgundy)
                    : UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary));
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = UiUtils.dpInt(requireContext(), 4f);
            name.setLayoutParams(nlp);

            card.addView(swatch);
            card.addView(name);
            card.setOnClickListener(v -> {
                vm().setTheme(t[0]);
                showToast(t[0] + " theme selected");
            });
            row.addView(card);
        }
        return row;
    }

    private View buildReadingContent(int goal) {
        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout stepper = new LinearLayout(requireContext());
        stepper.setOrientation(LinearLayout.HORIZONTAL);
        stepper.setGravity(Gravity.CENTER_VERTICAL);
        stepper.setPadding(0, UiUtils.dpInt(requireContext(), 6f), 0, UiUtils.dpInt(requireContext(), 6f));

        TextView lbl = new TextView(requireContext());
        lbl.setText("Yearly reading goal");
        lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView minus = new TextView(requireContext());
        minus.setText("−");
        minus.setGravity(Gravity.CENTER);
        minus.setBackgroundResource(R.drawable.bg_circle_rule);
        int bsz = UiUtils.dpInt(requireContext(), 32f);
        minus.setLayoutParams(new LinearLayout.LayoutParams(bsz, bsz));
        minus.setOnClickListener(v -> {
            profile.yearlyGoal = Math.max(1, goal - 1);
            saveSettings();
            rebuildGroups();
        });

        TextView val = new TextView(requireContext());
        val.setText(String.valueOf(goal));
        val.setGravity(Gravity.CENTER);
        val.setLayoutParams(new LinearLayout.LayoutParams(UiUtils.dpInt(requireContext(), 40f), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView plus = new TextView(requireContext());
        plus.setText("+");
        plus.setGravity(Gravity.CENTER);
        plus.setBackgroundResource(R.drawable.bg_circle_rule);
        plus.setLayoutParams(new LinearLayout.LayoutParams(bsz, bsz));
        plus.setOnClickListener(v -> {
            profile.yearlyGoal = goal + 1;
            saveSettings();
            rebuildGroups();
        });

        stepper.addView(lbl);
        stepper.addView(minus);
        stepper.addView(val);
        stepper.addView(plus);
        col.addView(stepper);

        col.addView(makeToggleLine("Track pages, not percent", profile.settings.trackPages, v -> {
            profile.settings.trackPages = v;
            saveSettings();
            showToast("Pages it is");
        }));
        return col;
    }

    private View makeToggleLine(String label, boolean initial, ShelfySwitch.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, UiUtils.dpInt(requireContext(), 8f), 0, UiUtils.dpInt(requireContext(), 8f));

        TextView tv = new TextView(requireContext());
        tv.setText(label);
        tv.setTextSize(13.5f);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ShelfySwitch sw = new ShelfySwitch(requireContext());
        sw.setChecked(initial, false);
        sw.setContentDescription(label);
        sw.setOnCheckedChangeListener(listener);

        row.addView(tv);
        row.addView(sw);
        return row;
    }

    private void saveSettings() {
        String uid = vm().authRepo.getCurrentUid();
        if (uid != null) {
            vm().socialRepo.updateSettings(uid, profile.settings, profile.yearlyGoal > 0 ? profile.yearlyGoal : 52);
        }
    }

    private void openLogoutSheet() {
        LogoutSheet.newInstance(() -> {
            vm().authRepo.signOut(requireContext(), () -> {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    NavOptions opts = new NavOptions.Builder()
                            .setPopUpTo(R.id.nav_graph, true)
                            .setEnterAnim(R.animator.fade_in)
                            .build();
                    nav().navigate(R.id.authFragment, null, opts);
                });
            });
        }).show(getChildFragmentManager(), "logout_sheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public static class LogoutSheet extends ShelfyBottomSheet {
        private Runnable onConfirm;
        static LogoutSheet newInstance(Runnable onConfirm) {
            LogoutSheet s = new LogoutSheet();
            s.onConfirm = onConfirm;
            return s;
        }
        @Override protected String getSheetTitle() { return "Leave the library?"; }
        @Nullable @Override protected String getSheetKicker() { return "Log out"; }
        @Nullable @Override protected View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState) {
            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);

            TextView body = new TextView(requireContext());
            body.setText("Your shelves, journal, and bookmarks will be waiting exactly as you left them.");
            body.setTextSize(14.5f);
            body.setTextColor(UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary));
            col.addView(body);

            LinearLayout btns = new LinearLayout(requireContext());
            btns.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = UiUtils.dpInt(requireContext(), 24f);
            btns.setLayoutParams(blp);

            MaterialButton stay = new MaterialButton(requireContext(), null, R.style.Widget_Shelfy_Button_Outline);
            stay.setText("Stay");
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, UiUtils.dpInt(requireContext(), 44f), 1f);
            slp.setMarginEnd(UiUtils.dpInt(requireContext(), 12f));
            stay.setLayoutParams(slp);
            stay.setOnClickListener(v -> dismiss());

            MaterialButton out = new MaterialButton(requireContext(), null, R.style.Widget_Shelfy_Button_Primary);
            out.setText("Log out");
            out.setLayoutParams(new LinearLayout.LayoutParams(0, UiUtils.dpInt(requireContext(), 44f), 1f));
            out.setOnClickListener(v -> {
                dismiss();
                if (onConfirm != null) onConfirm.run();
            });

            btns.addView(stay);
            btns.addView(out);
            col.addView(btns);
            return col;
        }
    }
}
