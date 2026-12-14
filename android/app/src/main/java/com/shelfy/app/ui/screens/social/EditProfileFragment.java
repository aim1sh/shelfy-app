package com.shelfy.app.ui.screens.social;

import android.graphics.Paint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.chip.Chip;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.databinding.FragmentEditProfileBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class EditProfileFragment extends BaseFragment {

    private FragmentEditProfileBinding binding;
    private UserProfile profile = new UserProfile();
    private String oldHandle = "";
    private final List<String> selectedGenres = new ArrayList<>();

    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null && isAdded()) {
                    String uid = vm().authRepo.getCurrentUid();
                    if (uid == null) return;
                    showToast("Uploading portrait…");
                    vm().socialRepo.uploadAvatar(requireContext(), uid, uri, res -> {
                        if (!isAdded() || binding == null) return;
                        if (res.status == Resource.Status.SUCCESS && res.data != null) {
                            profile.photoUrl = res.data;
                            binding.epAvatar.bind(profile.name, profile.tone, profile.photoUrl);
                            showToast("Portrait updated");
                        } else if (res.status == Resource.Status.ERROR) {
                            showErrorToast(res.message);
                        }
                    });
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View tb = binding.epTopbar.getRoot();
        ((TextView) tb.findViewById(R.id.top_bar_title)).setText("Edit profile");
        tb.findViewById(R.id.top_bar_back).setOnClickListener(v -> nav().popBackStack());
        LinearLayout right = tb.findViewById(R.id.top_bar_right);
        TextView saveTop = new TextView(requireContext());
        saveTop.setText("Save");
        saveTop.setTextColor(ContextCompat.getColor(requireContext(), R.color.burgundy));
        saveTop.setTextSize(14f);
        saveTop.setGravity(Gravity.CENTER);
        saveTop.setPadding(UiUtils.dpInt(requireContext(), 12f), 0, UiUtils.dpInt(requireContext(), 12f), 0);
        saveTop.setOnClickListener(v -> save());
        right.addView(saveTop);

        binding.epChangePhoto.setPaintFlags(binding.epChangePhoto.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.epChangePhoto.setOnClickListener(v ->
                photoPicker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        binding.epBio.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.epBioCount.setText(s.length() + "/160");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.epSaveBtn.setOnClickListener(v -> save());

        UserProfile cur = vm().getProfileValue();
        if (cur != null) {
            profile = cur;
            oldHandle = cur.handle != null ? cur.handle : "";
            binding.epAvatar.bind(cur.name, cur.tone, cur.photoUrl);
            binding.epName.setText(cur.name);
            binding.epHandle.setText(cur.handle);
            binding.epBio.setText(cur.bio);
            binding.epBioCount.setText((cur.bio != null ? cur.bio.length() : 0) + "/160");
            binding.epLocation.setText(cur.location);
            if (cur.favoriteGenres != null) selectedGenres.addAll(cur.favoriteGenres);
        }

        for (String g : new String[]{"Classics", "Fiction", "Poetry", "Mystery", "Fantasy", "Philosophy", "Horror"}) {
            Chip c = new Chip(requireContext(), null, R.style.Widget_Shelfy_Chip);
            c.setText(g);
            c.setCheckable(true);
            c.setChecked(selectedGenres.contains(g));
            c.setOnClickListener(v -> {
                if (selectedGenres.contains(g)) selectedGenres.remove(g);
                else selectedGenres.add(g);
            });
            binding.epGenresGroup.addView(c);
        }
    }

    private void save() {
        String uid = vm().authRepo.getCurrentUid();
        if (uid == null) return;
        profile.uid = uid;
        profile.name = binding.epName.getText().toString().trim();
        profile.handle = binding.epHandle.getText().toString().trim();
        profile.bio = binding.epBio.getText().toString().trim();
        profile.location = binding.epLocation.getText().toString().trim();
        profile.favoriteGenres = new ArrayList<>(selectedGenres);

        binding.epSaveBtn.setEnabled(false);
        vm().socialRepo.updateProfile(uid, oldHandle, profile,
                () -> {
                    if (!isAdded()) return;
                    nav().popBackStack();
                    showToast("Portrait updated");
                },
                err -> {
                    if (!isAdded() || binding == null) return;
                    binding.epSaveBtn.setEnabled(true);
                    showErrorToast(err);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
