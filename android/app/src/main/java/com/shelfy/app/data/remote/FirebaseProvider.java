package com.shelfy.app.data.remote;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.shelfy.app.BuildConfig;

/**
 * Centralized singleton providing configured Firebase instances with offline persistence.
 */
public final class FirebaseProvider {

    private static volatile boolean initialized = false;

    private FirebaseProvider() {}

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build();
        db.setFirestoreSettings(settings);

        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            String host = BuildConfig.EMULATOR_HOST;
            FirebaseAuth.getInstance().useEmulator(host, 9099);
            db.useEmulator(host, 8080);
            FirebaseStorage.getInstance().useEmulator(host, 9199);
        }
    }

    public static FirebaseAuth auth() {
        init();
        return FirebaseAuth.getInstance();
    }

    public static FirebaseFirestore db() {
        init();
        return FirebaseFirestore.getInstance();
    }

    public static FirebaseStorage storage() {
        init();
        return FirebaseStorage.getInstance();
    }

    public static FirebaseMessaging messaging() {
        init();
        return FirebaseMessaging.getInstance();
    }
}
