package com.shelfy.app.ui.screens.intro;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.navigation.NavOptions;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.shelfy.app.R;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.databinding.FragmentAuthBinding;
import com.shelfy.app.ui.BaseFragment;
import com.shelfy.app.util.UiUtils;

import java.util.concurrent.Executors;

public class AuthFragment extends BaseFragment {

    private FragmentAuthBinding binding;
    private boolean isSignup = true;
    private boolean showPassword = false;
    private boolean triedSubmit = false;
    private boolean busy = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.authForgot.setPaintFlags(binding.authForgot.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        setupFocusStyling();
        setupLegalLinks();
        updateModeUi(false);

        binding.authTabSignup.setOnClickListener(v -> {
            if (!isSignup) {
                isSignup = true;
                triedSubmit = false;
                clearErrors();
                updateModeUi(true);
            }
        });
        binding.authTabLogin.setOnClickListener(v -> {
            if (isSignup) {
                isSignup = false;
                triedSubmit = false;
                clearErrors();
                updateModeUi(true);
            }
        });

        binding.authPwToggle.setOnClickListener(v -> {
            showPassword = !showPassword;
            int sel = binding.authPwInput.getSelectionEnd();
            binding.authPwInput.setInputType(showPassword
                    ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            binding.authPwInput.setSelection(Math.max(0, sel));
            binding.authPwToggle.setText(showPassword ? "Hide" : "Show");
        });

        binding.authPwInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitEmailAuth();
                return true;
            }
            return false;
        });

        binding.authForgot.setOnClickListener(v -> {
            String email = binding.authEmailInput.getText().toString().trim();
            if (email.isEmpty()) {
                showToast("Enter your email first, then tap again.");
                return;
            }
            vm().authRepo.sendPasswordReset(email, res -> {
                if (res.status == Resource.Status.SUCCESS) {
                    showToast("Reset link sent to " + email);
                } else if (res.status == Resource.Status.ERROR) {
                    showErrorToast(res.message);
                }
            });
        });

        binding.authSubmit.setOnClickListener(v -> submitEmailAuth());
        binding.authGoogleBtn.setOnClickListener(v -> startGoogleSignIn());
    }

    private void setupFocusStyling() {
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);
        int idleLine = ContextCompat.getColor(requireContext(), R.color.ink_40);

        binding.authEmailInput.setOnFocusChangeListener((v, hasFocus) -> {
            binding.authEmailIcon.setColorFilter(hasFocus ? burgundy : sepia);
            binding.authEmailLine.setBackgroundColor(hasFocus ? burgundy : idleLine);
        });
        binding.authPwInput.setOnFocusChangeListener((v, hasFocus) -> {
            binding.authPwIcon.setColorFilter(hasFocus ? burgundy : sepia);
            binding.authPwLine.setBackgroundColor(hasFocus ? burgundy : idleLine);
        });
    }

    private void setupLegalLinks() {
        String text = "By continuing you agree to Shelfy's Terms and Privacy Policy.";
        SpannableString ss = new SpannableString(text);
        int tStart = text.indexOf("Terms");
        int pStart = text.indexOf("Privacy Policy");
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);

        ss.setSpan(new ClickableSpan() {
            @Override public void onClick(@NonNull View widget) { showToast("Terms of Service opened"); }
        }, tStart, tStart + 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ink), tStart, tStart + 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ss.setSpan(new ClickableSpan() {
            @Override public void onClick(@NonNull View widget) { showToast("Privacy Policy opened"); }
        }, pStart, pStart + 14, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(ink), pStart, pStart + 14, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        binding.authLegal.setText(ss);
        binding.authLegal.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void updateModeUi(boolean animate) {
        int burgundy = ContextCompat.getColor(requireContext(), R.color.burgundy);
        int ink = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextPrimary);
        int sepia = UiUtils.resolveColor(requireContext(), R.attr.shelfyTextSecondary);

        String heading = isSignup ? "Take a card for the reading room." : "Welcome back, reader.";
        String italicWord = isSignup ? "reading room." : "reader.";
        SpannableString ss = new SpannableString(heading);
        int idx = heading.indexOf(italicWord);
        if (idx >= 0) {
            ss.setSpan(new StyleSpan(Typeface.ITALIC), idx, idx + italicWord.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new ForegroundColorSpan(burgundy), idx, idx + italicWord.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        binding.authHeading.setText(ss);
        if (animate) UiUtils.animateRise(binding.authHeading, 0L);

        binding.authSubtitle.setText(isSignup ? R.string.auth_signup_sub : R.string.auth_login_sub);
        binding.authTabSignup.setTextColor(isSignup ? ink : sepia);
        binding.authTabLogin.setTextColor(isSignup ? sepia : ink);
        binding.authForgot.setVisibility(isSignup ? View.GONE : View.VISIBLE);
        binding.authSubmit.setText(busy ? getString(R.string.auth_busy)
                : (isSignup ? getString(R.string.auth_create_account) : getString(R.string.continue_label)));

        binding.authTabSignup.post(() -> {
            if (binding == null) return;
            float tabW = binding.authTabSignup.getWidth();
            float indW = Math.max(1f, tabW - UiUtils.dp(requireContext(), 48f));
            ViewGroup.LayoutParams lp = binding.authTabIndicator.getLayoutParams();
            lp.width = Math.round(indW);
            binding.authTabIndicator.setLayoutParams(lp);
            float targetX = (isSignup ? 0f : tabW) + UiUtils.dp(requireContext(), 24f);
            if (animate && UiUtils.animationsEnabled(requireContext())) {
                binding.authTabIndicator.animate().translationX(targetX).setDuration(220L).start();
            } else {
                binding.authTabIndicator.setTranslationX(targetX);
            }
        });
    }

    private void clearErrors() {
        binding.authEmailError.setVisibility(View.GONE);
        binding.authPwError.setVisibility(View.GONE);
        binding.authServerError.setVisibility(View.GONE);
    }

    private void submitEmailAuth() {
        if (busy) return;
        triedSubmit = true;
        String email = binding.authEmailInput.getText().toString().trim();
        String pw = binding.authPwInput.getText().toString();

        boolean validEmail = Patterns.EMAIL_ADDRESS.matcher(email).matches();
        boolean validPw = pw.length() >= 6;

        binding.authEmailError.setText(R.string.auth_err_email);
        binding.authEmailError.setVisibility(validEmail ? View.GONE : View.VISIBLE);
        binding.authPwError.setText(R.string.auth_err_pw);
        binding.authPwError.setVisibility(validPw ? View.GONE : View.VISIBLE);
        binding.authServerError.setVisibility(View.GONE);

        if (!validEmail || !validPw) return;

        setBusy(true);
        if (isSignup) {
            vm().authRepo.signUp(email, pw, this::handleAuthResult);
        } else {
            vm().authRepo.signIn(email, pw, this::handleAuthResult);
        }
    }

    private void startGoogleSignIn() {
        if (busy) return;
        setBusy(true);
        CredentialManager cm = CredentialManager.create(requireContext());
        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(getString(R.string.app_name)) // Replace with Web Client ID in real project
                .build();
        GetCredentialRequest req = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        cm.getCredentialAsync(
                requireContext(),
                req,
                new CancellationSignal(),
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        Credential cred = result.getCredential();
                        if (cred instanceof CustomCredential && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(cred.getType())) {
                            GoogleIdTokenCredential googleCred = GoogleIdTokenCredential.createFrom(cred.getData());
                            requireActivity().runOnUiThread(() ->
                                    vm().authRepo.signInWithGoogleToken(googleCred.getIdToken(), AuthFragment.this::handleAuthResult));
                        } else {
                            requireActivity().runOnUiThread(() -> {
                                setBusy(false);
                                showErrorToast("Unexpected Google credential.");
                            });
                        }
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        requireActivity().runOnUiThread(() -> {
                            setBusy(false);
                            showErrorToast(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Google sign-in cancelled.");
                        });
                    }
                }
        );
    }

    private void handleAuthResult(Resource<?> res) {
        if (!isAdded() || binding == null) return;
        if (res.status == Resource.Status.LOADING) return;
        setBusy(false);
        if (res.status == Resource.Status.SUCCESS) {
            NavOptions opts = new NavOptions.Builder()
                    .setPopUpTo(R.id.authFragment, true)
                    .setEnterAnim(R.animator.fade_in)
                    .setExitAnim(R.animator.fade_out)
                    .build();
            nav().navigate(R.id.homeFragment, null, opts);
            showToast(isSignup ? "Welcome to Shelfy. Your library awaits." : "Welcome back, reader.");
        } else if (res.status == Resource.Status.ERROR) {
            binding.authServerError.setText(res.message);
            binding.authServerError.setVisibility(View.VISIBLE);
        }
    }

    private void setBusy(boolean b) {
        busy = b;
        binding.authSubmit.setEnabled(!b);
        binding.authGoogleBtn.setEnabled(!b);
        binding.authSubmit.setText(b ? getString(R.string.auth_busy)
                : (isSignup ? getString(R.string.auth_create_account) : getString(R.string.continue_label)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
