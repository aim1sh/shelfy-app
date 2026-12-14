package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Keep
public class UserProfile {
    @DocumentId
    public String uid = "";
    public String name = "";
    public String handle = "";
    public String bio = "";
    public String location = "";
    public String photoUrl = "";
    public String tone = "#713b42";
    public List<String> favoriteGenres = new ArrayList<>(Arrays.asList("Classics", "Fiction", "Poetry", "Mystery"));
    public List<String> favoriteAuthors = new ArrayList<>();
    public List<String> favoriteBooks = new ArrayList<>();
    public int followersCount = 0;
    public int followingCount = 0;
    public int booksReadCount = 0;
    public int yearlyGoal = 52;
    public UserSettings settings = new UserSettings();
    public List<String> fcmTokens = new ArrayList<>();
    public long createdAt = 0L;

    public UserProfile() {}

    @Keep
    public static class UserSettings {
        public boolean privateProfile = false;
        public boolean hideActivity = false;
        public boolean blurSpoilers = true;
        public String theme = "Parchment";
        public boolean trackPages = true;
        public NotifSettings notif = new NotifSettings();

        public UserSettings() {}
    }

    @Keep
    public static class NotifSettings {
        public boolean likes = true;
        public boolean comments = true;
        public boolean follows = true;
        public boolean friends = false;
        public boolean digest = true;

        public NotifSettings() {}
    }
}
