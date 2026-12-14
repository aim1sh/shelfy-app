package com.shelfy.app.data.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<Resource<List<NotificationItem>>> noticesLive = new MutableLiveData<>();
    private final MutableLiveData<Integer> unreadCountLive = new MutableLiveData<>(0);
    private ListenerRegistration reg;
    private String listeningUid;

    public LiveData<Resource<List<NotificationItem>>> observeNotifications(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) {
            noticesLive.setValue(Resource.success(new ArrayList<>()));
            unreadCountLive.setValue(0);
            return noticesLive;
        }
        if (uid.equals(listeningUid) && reg != null) {
            return noticesLive;
        }
        dispose();
        listeningUid = uid;
        noticesLive.setValue(Resource.loading(new ArrayList<>()));
        reg = db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        noticesLive.postValue(Resource.error("Could not load notifications", new ArrayList<>()));
                        return;
                    }
                    List<NotificationItem> list = new ArrayList<>();
                    int unread = 0;
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            NotificationItem n = doc.toObject(NotificationItem.class);
                            if (n != null) {
                                n.id = doc.getId();
                                list.add(n);
                                if (!n.read) unread++;
                            }
                        }
                    }
                    unreadCountLive.postValue(unread);
                    noticesLive.postValue(Resource.success(list));
                });
        return noticesLive;
    }

    public LiveData<Integer> observeUnreadCount() {
        return unreadCountLive;
    }

    public void markAllRead(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) return;
        Resource<List<NotificationItem>> cur = noticesLive.getValue();
        if (cur == null || cur.data == null) return;
        WriteBatch batch = db.batch();
        boolean any = false;
        for (NotificationItem n : cur.data) {
            if (!n.read) {
                any = true;
                batch.update(db.collection("users").document(uid)
                        .collection("notifications").document(n.id), "read", true);
            }
        }
        if (any) {
            batch.commit();
        }
    }

    public void dispose() {
        if (reg != null) {
            reg.remove();
            reg = null;
        }
        listeningUid = null;
    }
}
