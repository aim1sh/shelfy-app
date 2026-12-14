package com.shelfy.app.ui;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseUser;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.repository.AuthRepository;
import com.shelfy.app.data.repository.BookRepository;
import com.shelfy.app.data.repository.JournalRepository;
import com.shelfy.app.data.repository.NotificationRepository;
import com.shelfy.app.data.repository.ReviewRepository;
import com.shelfy.app.data.repository.ShelfRepository;
import com.shelfy.app.data.repository.SocialRepository;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared Activity-scoped ViewModel coordinating repositories and live user state.
 */
public class ShelfyViewModel extends AndroidViewModel {

    private static final String PREFS_APP = "shelfy_app_prefs";
    private static final String KEY_ONBOARDING = "onboarding_seen";
    private static final String KEY_THEME = "theme_name";

    public final AuthRepository authRepo = new AuthRepository();
    public final BookRepository bookRepo = new BookRepository();
    public final ShelfRepository shelfRepo = new ShelfRepository();
    public final ReviewRepository reviewRepo = new ReviewRepository();
    public final JournalRepository journalRepo = new JournalRepository();
    public final SocialRepository socialRepo = new SocialRepository();
    public final NotificationRepository notificationRepo = new NotificationRepository();

    private final MediatorLiveData<Resource<Map<String, ShelfItem>>> shelfLive = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<JournalEntry>>> entriesLive = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<SavedQuote>>> quotesLive = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<UserProfile>> profileLive = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<NotificationItem>>> noticesLive = new MediatorLiveData<>();

    private final MutableLiveData<String> themeLive = new MutableLiveData<>("Parchment");
    private String boundUid = null;

    public ShelfyViewModel(@NonNull Application application) {
        super(application);
        SharedPreferences prefs = application.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE);
        themeLive.setValue(prefs.getString(KEY_THEME, "Parchment"));

        bookRepo.observeBooks();
        authRepo.getAuthState().observeForever(this::onAuthChanged);
        onAuthChanged(authRepo.getCurrentUser());
    }

    private void onAuthChanged(@Nullable FirebaseUser user) {
        String uid = user != null ? user.getUid() : null;
        if (uid == null && boundUid == null) return;
        if (uid != null && uid.equals(boundUid)) return;
        boundUid = uid;

        attachSource(shelfLive, shelfRepo.observeShelf(uid));
        attachSource(entriesLive, journalRepo.observeEntries(uid));
        attachSource(quotesLive, journalRepo.observeSavedQuotes(uid));
        attachSource(profileLive, socialRepo.observeMyProfile(uid));
        attachSource(noticesLive, notificationRepo.observeNotifications(uid));
    }

    private <T> void attachSource(MediatorLiveData<T> target, LiveData<T> source) {
        target.removeSource(source);
        target.addSource(source, target::setValue);
    }

    public LiveData<Resource<List<Book>>> getBooks() {
        return bookRepo.observeBooks();
    }

    public LiveData<Resource<Map<String, ShelfItem>>> getShelf() {
        return shelfLive;
    }

    public LiveData<Resource<List<JournalEntry>>> getEntries() {
        return entriesLive;
    }

    public LiveData<Resource<List<SavedQuote>>> getSavedQuotes() {
        return quotesLive;
    }

    public LiveData<Resource<UserProfile>> getMyProfile() {
        return profileLive;
    }

    public LiveData<Set<String>> getFollowing() {
        return socialRepo.observeFollowing();
    }

    public LiveData<Resource<List<NotificationItem>>> getNotifications() {
        return noticesLive;
    }

    public LiveData<Integer> getUnreadCount() {
        return notificationRepo.observeUnreadCount();
    }

    public LiveData<String> getTheme() {
        return themeLive;
    }

    @Nullable
    public UserProfile getProfileValue() {
        Resource<UserProfile> res = profileLive.getValue();
        return res != null ? res.data : null;
    }

    public boolean isOnboardingSeen() {
        return getApplication().getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)
                .getBoolean(KEY_ONBOARDING, false);
    }

    public void setOnboardingSeen() {
        getApplication().getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ONBOARDING, true).apply();
    }

    public void setTheme(String themeName) {
        getApplication().getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)
                .edit().putString(KEY_THEME, themeName).apply();
        themeLive.setValue(themeName);
        String uid = authRepo.getCurrentUid();
        UserProfile p = getProfileValue();
        if (uid != null && p != null) {
            if (p.settings == null) p.settings = new UserProfile.UserSettings();
            p.settings.theme = themeName;
            socialRepo.updateSettings(uid, p.settings, p.yearlyGoal);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        bookRepo.dispose();
        shelfRepo.dispose();
        journalRepo.dispose();
        socialRepo.dispose();
        notificationRepo.dispose();
    }
}
