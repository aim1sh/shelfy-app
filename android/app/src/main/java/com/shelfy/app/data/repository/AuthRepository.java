package com.shelfy.app.data.repository;

import android.content.Context;
import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.ReadingList;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

public class AuthRepository {

    public interface Callback<T> {
        void onResult(Resource<T> result);
    }

    private final FirebaseAuth auth = FirebaseProvider.auth();
    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<FirebaseUser> authState = new MutableLiveData<>(auth.getCurrentUser());

    public AuthRepository() {
        auth.addAuthStateListener(firebaseAuth -> authState.postValue(firebaseAuth.getCurrentUser()));
    }

    public LiveData<FirebaseUser> getAuthState() {
        return authState;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    @Nullable
    public String getCurrentUid() {
        FirebaseUser u = auth.getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    public void signUp(String email, String password, Callback<FirebaseUser> callback) {
        callback.onResult(Resource.loading(null));
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(res -> {
                    FirebaseUser user = res.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Could not create account.", null));
                        return;
                    }
                    ensureUserProfile(user, () -> callback.onResult(Resource.success(user)),
                            err -> callback.onResult(Resource.error(err, null)));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void signIn(String email, String password, Callback<FirebaseUser> callback) {
        callback.onResult(Resource.loading(null));
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(res -> {
                    FirebaseUser user = res.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Could not sign in.", null));
                        return;
                    }
                    ensureUserProfile(user, () -> callback.onResult(Resource.success(user)),
                            err -> callback.onResult(Resource.error(err, null)));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void signInWithGoogleToken(String idToken, Callback<FirebaseUser> callback) {
        callback.onResult(Resource.loading(null));
        AuthCredential cred = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(cred)
                .addOnSuccessListener(res -> {
                    FirebaseUser user = res.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Google sign-in failed.", null));
                        return;
                    }
                    ensureUserProfile(user, () -> callback.onResult(Resource.success(user)),
                            err -> callback.onResult(Resource.error(err, null)));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void sendPasswordReset(String email, Callback<Void> callback) {
        callback.onResult(Resource.loading(null));
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> callback.onResult(Resource.success(null)))
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void signOut(Context context, Runnable onDone) {
        auth.signOut();
        try {
            CredentialManager cm = CredentialManager.create(context);
            cm.clearCredentialStateAsync(
                    new ClearCredentialStateRequest(),
                    new CancellationSignal(),
                    Executors.newSingleThreadExecutor(),
                    new CredentialManagerCallback<Void, ClearCredentialException>() {
                        @Override
                        public void onResult(Void result) {
                            onDone.run();
                        }

                        @Override
                        public void onError(@NonNull ClearCredentialException e) {
                            onDone.run();
                        }
                    }
            );
        } catch (Exception e) {
            onDone.run();
        }
    }

    private void ensureUserProfile(FirebaseUser user, Runnable onSuccess, java.util.function.Consumer<String> onError) {
        DocumentReference userRef = db.collection("users").document(user.getUid());
        userRef.get().addOnSuccessListener(snap -> {
            if (snap.exists()) {
                onSuccess.run();
                return;
            }
            String email = user.getEmail() != null ? user.getEmail() : "reader";
            String baseHandle = deriveHandle(email);
            reserveUniqueHandleAndCreateProfile(user, baseHandle, 0, onSuccess, onError);
        }).addOnFailureListener(e -> onError.accept(mapAuthError(e)));
    }

    private void reserveUniqueHandleAndCreateProfile(FirebaseUser user, String baseHandle, int attempt,
                                                      Runnable onSuccess, java.util.function.Consumer<String> onError) {
        String candidate = attempt == 0 ? baseHandle : baseHandle + attempt;
        DocumentReference handleRef = db.collection("usernames").document(candidate);
        DocumentReference userRef = db.collection("users").document(user.getUid());

        db.runTransaction(tx -> {
            if (tx.get(handleRef).exists()) {
                return false;
            }
            Map<String, Object> handleData = new HashMap<>();
            handleData.put("uid", user.getUid());
            tx.set(handleRef, handleData);

            UserProfile p = new UserProfile();
            p.uid = user.getUid();
            p.name = user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                    ? user.getDisplayName() : "Eleanor Marsh";
            p.handle = candidate;
            p.bio = "Reader of long Victorian novels and short Sunday poems. Collecting marginalia since 2009.";
            p.location = "Edinburgh";
            p.photoUrl = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";
            p.tone = "#713b42";
            p.favoriteGenres = Arrays.asList("Classics", "Fiction", "Poetry", "Mystery");
            p.favoriteAuthors = Arrays.asList("George Eliot", "Kazuo Ishiguro", "Ursula K. Le Guin");
            p.favoriteBooks = Arrays.asList("middlemarch", "remains", "piranesi", "stoner");
            p.followersCount = 348;
            p.followingCount = 4;
            p.booksReadCount = 10;
            p.yearlyGoal = 52;
            p.createdAt = System.currentTimeMillis();
            tx.set(userRef, p);
            return true;
        }).addOnSuccessListener(created -> {
            if (Boolean.TRUE.equals(created)) {
                seedInitialUserContent(user.getUid(), onSuccess);
            } else if (attempt < 10) {
                reserveUniqueHandleAndCreateProfile(user, baseHandle, attempt + 1, onSuccess, onError);
            } else {
                onError.accept("Could not reserve a unique username.");
            }
        }).addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
    }

    private void seedInitialUserContent(String uid, Runnable onDone) {
        WriteBatch batch = db.batch();
        for (String rId : Arrays.asList("iris", "dan", "mei", "tomas")) {
            Map<String, Object> f = new HashMap<>();
            f.put("follower", uid);
            f.put("followed", rId);
            f.put("createdAt", System.currentTimeMillis());
            batch.set(db.collection("follows").document(uid + "_" + rId), f);
        }
        batch.commit().addOnCompleteListener(t -> onDone.run());
    }

    public static String deriveHandle(String email) {
        int at = email.indexOf('@');
        String raw = at > 0 ? email.substring(0, at) : email;
        String clean = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._]", "");
        return clean.isEmpty() ? "reader" : clean.substring(0, Math.min(20, clean.length()));
    }

    public static String mapAuthError(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists in the reading room.";
        } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "That email or password does not match our records.";
        } else if (e instanceof FirebaseAuthInvalidUserException) {
            return "No library card found for this email address.";
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Please choose a stronger password (at least 6 characters).";
        } else if (e instanceof FirebaseNetworkException) {
            return "Network unavailable. Please check your connection.";
        }
        String msg = e.getLocalizedMessage();
        if (msg != null && (msg.contains("API key") || msg.contains("internal error"))) {
            return "Firebase is not configured yet: replace android/app/google-services.json with your Firebase project config, or enable USE_FIREBASE_EMULATOR with the local Firebase Emulator Suite.";
        }
        return msg != null ? msg : "Authentication failed.";
    }

    /**
     * Debug-only helper to seed the 23 books, sample readers, activity, and user demo library.
     */
    public void seedDemoData(String uid, Callback<Void> callback) {
        callback.onResult(Resource.loading(null));
        WriteBatch batch = db.batch();
        for (Book b : SeedData.getBooks()) {
            batch.set(db.collection("books").document(b.id), b);
        }
        for (UserProfile r : SeedData.getReaders()) {
            batch.set(db.collection("users").document(r.uid), r);
        }
        for (ActivityItem a : SeedData.getActivity()) {
            batch.set(db.collection("activity").document(a.id), a);
        }
        if (uid != null) {
            for (ShelfItem s : SeedData.getDemoShelf()) {
                batch.set(db.collection("users").document(uid).collection("shelf").document(s.bookId), s);
            }
            for (JournalEntry e : SeedData.getDemoEntries()) {
                batch.set(db.collection("users").document(uid).collection("journal").document(e.id), e);
            }
            for (SavedQuote q : SeedData.getDemoQuotes()) {
                batch.set(db.collection("users").document(uid).collection("savedQuotes").document(q.id), q);
            }
            for (ReadingList l : SeedData.getDemoLists()) {
                batch.set(db.collection("users").document(uid).collection("lists").document(l.id), l);
            }
            for (NotificationItem n : SeedData.getDemoNotices()) {
                batch.set(db.collection("users").document(uid).collection("notifications").document(n.id), n);
            }
        }
        batch.commit()
                .addOnSuccessListener(unused -> callback.onResult(Resource.success(null)))
                .addOnFailureListener(e -> callback.onResult(Resource.error(
                        e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Seed failed", null)));
    }
}
