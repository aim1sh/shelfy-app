package com.shelfy.app.data.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShelfRepository {

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<Resource<Map<String, ShelfItem>>> shelfLive = new MutableLiveData<>();
    private ListenerRegistration shelfReg;
    private String listeningUid;

    public LiveData<Resource<Map<String, ShelfItem>>> observeShelf(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) {
            shelfLive.setValue(Resource.success(new LinkedHashMap<>()));
            return shelfLive;
        }
        if (uid.equals(listeningUid) && shelfReg != null) {
            return shelfLive;
        }
        dispose();
        listeningUid = uid;
        shelfLive.setValue(Resource.loading(new LinkedHashMap<>()));
        shelfReg = db.collection("users").document(uid).collection("shelf")
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        shelfLive.postValue(Resource.error(
                                err.getLocalizedMessage() != null ? err.getLocalizedMessage() : "Could not load shelf",
                                new LinkedHashMap<>()));
                        return;
                    }
                    Map<String, ShelfItem> map = new LinkedHashMap<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            ShelfItem item = doc.toObject(ShelfItem.class);
                            if (item != null) {
                                item.bookId = doc.getId();
                                map.put(item.bookId, item);
                            }
                        }
                    }
                    shelfLive.postValue(Resource.success(map));
                });
        return shelfLive;
    }

    public void setStatus(String uid, @Nullable UserProfile user, Book book, @Nullable String status,
                          @Nullable Runnable onSuccess, @Nullable java.util.function.Consumer<String> onError) {
        if (uid == null || uid.isEmpty()) return;
        DocumentReference ref = db.collection("users").document(uid).collection("shelf").document(book.id);
        long now = System.currentTimeMillis();

        if (status == null) {
            ref.delete()
                    .addOnSuccessListener(unused -> { if (onSuccess != null) onSuccess.run(); })
                    .addOnFailureListener(e -> { if (onError != null) onError.accept(e.getLocalizedMessage()); });
            return;
        }

        WriteBatch batch = db.batch();
        Map<String, ShelfItem> currentMap = shelfLive.getValue() != null && shelfLive.getValue().data != null
                ? shelfLive.getValue().data : null;
        ShelfItem existing = currentMap != null ? currentMap.get(book.id) : null;

        ShelfItem item = existing != null ? existing : new ShelfItem();
        item.bookId = book.id;
        item.status = status;
        if ("reading".equals(status) && existing == null) {
            item.currentPage = 0;
        }
        if (item.addedAt == 0L) item.addedAt = now;
        item.updatedAt = now;
        if ("read".equals(status)) item.finishedAt = now;

        batch.set(ref, item);

        boolean hideActivity = user != null && user.settings != null && user.settings.hideActivity;
        if (!hideActivity && user != null) {
            ActivityItem act = new ActivityItem();
            act.uid = uid;
            act.authorName = user.name;
            act.authorHandle = user.handle;
            act.authorTone = user.tone;
            act.authorPhotoUrl = user.photoUrl;
            act.bookId = book.id;
            act.createdAt = now;
            if ("reading".equals(status)) {
                act.kind = "started";
                act.meta = "Page " + item.currentPage + " of " + book.pages + ".";
            } else if ("read".equals(status)) {
                act.kind = "finished";
            } else {
                act.kind = "shelved";
                act.meta = "Shelved under " + statusLabel(status);
            }
            DocumentReference actRef = db.collection("activity").document();
            act.id = actRef.getId();
            batch.set(actRef, act);
        }

        batch.commit()
                .addOnSuccessListener(unused -> { if (onSuccess != null) onSuccess.run(); })
                .addOnFailureListener(e -> { if (onError != null) onError.accept(e.getLocalizedMessage()); });
    }

    public void setProgress(String uid, @Nullable UserProfile user, Book book, int page,
                            @Nullable Runnable onSuccess, @Nullable java.util.function.Consumer<String> onError) {
        if (uid == null || uid.isEmpty()) return;
        int clamped = Math.max(0, Math.min(book.pages, page));
        long now = System.currentTimeMillis();
        boolean finished = clamped >= book.pages;

        DocumentReference ref = db.collection("users").document(uid).collection("shelf").document(book.id);
        WriteBatch batch = db.batch();

        Map<String, ShelfItem> currentMap = shelfLive.getValue() != null && shelfLive.getValue().data != null
                ? shelfLive.getValue().data : null;
        ShelfItem existing = currentMap != null ? currentMap.get(book.id) : null;
        ShelfItem item = existing != null ? existing : new ShelfItem();
        item.bookId = book.id;
        item.currentPage = clamped;
        item.status = finished ? "read" : "reading";
        if (item.addedAt == 0L) item.addedAt = now;
        item.updatedAt = now;
        if (finished) item.finishedAt = now;
        batch.set(ref, item);

        boolean hideActivity = user != null && user.settings != null && user.settings.hideActivity;
        if (finished && !hideActivity && user != null) {
            ActivityItem act = new ActivityItem();
            act.uid = uid;
            act.authorName = user.name;
            act.authorHandle = user.handle;
            act.authorTone = user.tone;
            act.authorPhotoUrl = user.photoUrl;
            act.kind = "finished";
            act.bookId = book.id;
            act.createdAt = now;
            DocumentReference actRef = db.collection("activity").document();
            act.id = actRef.getId();
            batch.set(actRef, act);
        }

        batch.commit()
                .addOnSuccessListener(unused -> { if (onSuccess != null) onSuccess.run(); })
                .addOnFailureListener(e -> { if (onError != null) onError.accept(e.getLocalizedMessage()); });
    }

    public void setRating(String uid, String bookId, double rating) {
        if (uid == null || uid.isEmpty()) return;
        DocumentReference ref = db.collection("users").document(uid).collection("shelf").document(bookId);
        Map<String, Object> updates = new LinkedHashMap<>();
        updates.put("bookId", bookId);
        updates.put("rating", rating);
        updates.put("updatedAt", System.currentTimeMillis());
        ref.set(updates, com.google.firebase.firestore.SetOptions.merge());
    }

    public static String statusLabel(String status) {
        if (status == null) return "";
        switch (status) {
            case "want": return "Want to Read";
            case "reading": return "Currently Reading";
            case "read": return "Read";
            case "dnf": return "Did Not Finish";
            default: return status;
        }
    }

    public static int calculateMinutesLeft(int currentPage, int totalPages) {
        int left = Math.max(0, totalPages - currentPage);
        return Math.round(left * 1.6f);
    }

    public void dispose() {
        if (shelfReg != null) {
            shelfReg.remove();
            shelfReg = null;
        }
        listeningUid = null;
    }
}
