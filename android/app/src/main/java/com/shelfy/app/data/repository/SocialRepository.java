package com.shelfy.app.data.repository;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.storage.StorageReference;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;

public class SocialRepository {

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<Resource<UserProfile>> myProfileLive = new MutableLiveData<>();
    private final MutableLiveData<Set<String>> followingLive = new MutableLiveData<>(new HashSet<>());
    private ListenerRegistration profileReg;
    private ListenerRegistration followingReg;
    private String listeningUid;

    public LiveData<Resource<UserProfile>> observeMyProfile(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) {
            myProfileLive.setValue(Resource.success(new UserProfile()));
            return myProfileLive;
        }
        if (uid.equals(listeningUid) && profileReg != null) {
            return myProfileLive;
        }
        dispose();
        listeningUid = uid;
        myProfileLive.setValue(Resource.loading(null));
        profileReg = db.collection("users").document(uid)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        myProfileLive.postValue(Resource.error("Could not load profile", null));
                        return;
                    }
                    if (snap != null && snap.exists()) {
                        UserProfile p = snap.toObject(UserProfile.class);
                        if (p != null) {
                            p.uid = snap.getId();
                            myProfileLive.postValue(Resource.success(p));
                            return;
                        }
                    }
                    myProfileLive.postValue(Resource.success(new UserProfile()));
                });

        followingReg = db.collection("follows").whereEqualTo("follower", uid)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null) return;
                    Set<String> set = new HashSet<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        String followed = doc.getString("followed");
                        if (followed != null) set.add(followed);
                    }
                    followingLive.postValue(set);
                });
        return myProfileLive;
    }

    public LiveData<Set<String>> observeFollowing() {
        return followingLive;
    }

    public void loadUserProfile(String uid, java.util.function.Consumer<Resource<UserProfile>> callback) {
        callback.accept(Resource.loading(null));
        db.collection("users").document(uid).get()
                .addOnSuccessListener(snap -> {
                    if (snap.exists()) {
                        UserProfile p = snap.toObject(UserProfile.class);
                        if (p != null) {
                            p.uid = snap.getId();
                            callback.accept(Resource.success(p));
                            return;
                        }
                    }
                    for (UserProfile r : SeedData.getReaders()) {
                        if (r.uid.equals(uid)) {
                            callback.accept(Resource.success(r));
                            return;
                        }
                    }
                    callback.accept(Resource.error("Reader not found", null));
                })
                .addOnFailureListener(e -> {
                    for (UserProfile r : SeedData.getReaders()) {
                        if (r.uid.equals(uid)) {
                            callback.accept(Resource.success(r));
                            return;
                        }
                    }
                    callback.accept(Resource.error("Could not load reader", null));
                });
    }

    public void updateProfile(String uid, String oldHandle, UserProfile updated,
                              Runnable onSuccess, java.util.function.Consumer<String> onError) {
        String newHandle = updated.handle != null ? updated.handle.trim().toLowerCase(java.util.Locale.ROOT) : "";
        if (newHandle.isEmpty()) {
            onError.accept("Username cannot be empty.");
            return;
        }
        updated.handle = newHandle;
        DocumentReference userRef = db.collection("users").document(uid);
        DocumentReference newHandleRef = db.collection("usernames").document(newHandle);
        DocumentReference oldHandleRef = (oldHandle != null && !oldHandle.isEmpty())
                ? db.collection("usernames").document(oldHandle) : null;

        db.runTransaction(tx -> {
            if (!newHandle.equals(oldHandle)) {
                DocumentSnapshot snap = tx.get(newHandleRef);
                if (snap.exists() && !uid.equals(snap.getString("uid"))) {
                    throw new IllegalStateException("That username is already taken.");
                }
                Map<String, Object> h = new HashMap<>();
                h.put("uid", uid);
                tx.set(newHandleRef, h);
                if (oldHandleRef != null) {
                    tx.delete(oldHandleRef);
                }
            }
            tx.set(userRef, updated);
            return null;
        }).addOnSuccessListener(unused -> onSuccess.run())
          .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Update failed"));
    }

    public void updateSettings(String uid, UserProfile.UserSettings settings, int yearlyGoal) {
        if (uid == null || uid.isEmpty()) return;
        Map<String, Object> updates = new HashMap<>();
        updates.put("settings", settings);
        updates.put("yearlyGoal", yearlyGoal);
        db.collection("users").document(uid).update(updates);
    }

    public void uploadAvatar(Context context, String uid, Uri imageUri,
                             java.util.function.Consumer<Resource<String>> callback) {
        callback.accept(Resource.loading(null));
        Executors.newSingleThreadExecutor().execute(() -> {
            try (InputStream is = context.getContentResolver().openInputStream(imageUri)) {
                if (is == null) {
                    callback.accept(Resource.error("Could not read image", null));
                    return;
                }
                Bitmap raw = BitmapFactory.decodeStream(is);
                if (raw == null) {
                    callback.accept(Resource.error("Invalid image", null));
                    return;
                }
                int maxDim = 512;
                float scale = Math.min(1f, Math.min((float) maxDim / raw.getWidth(), (float) maxDim / raw.getHeight()));
                int tw = Math.max(1, Math.round(raw.getWidth() * scale));
                int th = Math.max(1, Math.round(raw.getHeight() * scale));
                Bitmap scaled = (scale < 1f) ? Bitmap.createScaledBitmap(raw, tw, th, true) : raw;

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos);
                byte[] bytes = baos.toByteArray();

                StorageReference ref = FirebaseProvider.storage().getReference().child("avatars/" + uid + ".jpg");
                ref.putBytes(bytes)
                        .continueWithTask(task -> {
                            if (!task.isSuccessful() && task.getException() != null) {
                                throw task.getException();
                            }
                            return ref.getDownloadUrl();
                        })
                        .addOnSuccessListener(uri -> {
                            String url = uri.toString();
                            db.collection("users").document(uid).update("photoUrl", url);
                            callback.accept(Resource.success(url));
                        })
                        .addOnFailureListener(e -> callback.accept(Resource.error(
                                e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Upload failed", null)));
            } catch (Exception e) {
                callback.accept(Resource.error(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Upload failed", null));
            }
        });
    }

    public void toggleFollow(String myUid, @Nullable UserProfile me, String targetUid,
                             Runnable onSuccess, java.util.function.Consumer<String> onError) {
        if (myUid == null || myUid.isEmpty() || myUid.equals(targetUid)) return;
        Set<String> cur = followingLive.getValue() != null ? followingLive.getValue() : Collections.emptySet();
        boolean currentlyFollowing = cur.contains(targetUid);
        DocumentReference followRef = db.collection("follows").document(myUid + "_" + targetUid);
        DocumentReference myRef = db.collection("users").document(myUid);
        DocumentReference targetRef = db.collection("users").document(targetUid);

        WriteBatch batch = db.batch();
        if (currentlyFollowing) {
            batch.delete(followRef);
            batch.update(myRef, "followingCount", FieldValue.increment(-1));
            batch.update(targetRef, "followersCount", FieldValue.increment(-1));
        } else {
            long now = System.currentTimeMillis();
            Map<String, Object> f = new HashMap<>();
            f.put("follower", myUid);
            f.put("followed", targetUid);
            f.put("createdAt", now);
            batch.set(followRef, f);
            batch.update(myRef, "followingCount", FieldValue.increment(1));
            batch.update(targetRef, "followersCount", FieldValue.increment(1));

            if (me != null) {
                DocumentReference notifRef = targetRef.collection("notifications").document();
                NotificationItem n = new NotificationItem();
                n.id = notifRef.getId();
                n.fromUid = myUid;
                n.fromName = me.name;
                n.fromHandle = me.handle;
                n.fromTone = me.tone;
                n.fromPhotoUrl = me.photoUrl;
                n.kind = "follow";
                n.text = "started following you";
                n.read = false;
                n.createdAt = now;
                batch.set(notifRef, n);
            }
        }
        batch.commit()
                .addOnSuccessListener(unused -> onSuccess.run())
                .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
    }

    /**
     * Loads activity for followed users, chunking into groups of 30 (Firestore whereIn limit),
     * merging by createdAt descending, and paginating with lastCreatedAt.
     */
    public void loadFollowingFeed(List<String> followingUids, @Nullable String kindFilter,
                                  @Nullable Long lastCreatedAt, int pageSize,
                                  java.util.function.Consumer<Resource<List<ActivityItem>>> callback) {
        if (followingUids == null || followingUids.isEmpty()) {
            callback.accept(Resource.success(filterSeedActivity(kindFilter)));
            return;
        }
        List<Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (int i = 0; i < followingUids.size(); i += 30) {
            List<String> chunk = followingUids.subList(i, Math.min(followingUids.size(), i + 30));
            Query q = db.collection("activity")
                    .whereIn("uid", chunk)
                    .orderBy("createdAt", Query.Direction.DESCENDING);
            if (lastCreatedAt != null) {
                q = q.startAfter(lastCreatedAt);
            }
            tasks.add(q.limit(pageSize).get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(results -> {
            Map<String, ActivityItem> merged = new LinkedHashMap<>();
            for (Object res : results) {
                if (res instanceof QuerySnapshot) {
                    for (DocumentSnapshot doc : ((QuerySnapshot) res).getDocuments()) {
                        ActivityItem a = doc.toObject(ActivityItem.class);
                        if (a != null) {
                            a.id = doc.getId();
                            if (matchesKind(a, kindFilter)) {
                                merged.put(a.id, a);
                            }
                        }
                    }
                }
            }
            List<ActivityItem> out = new ArrayList<>(merged.values());
            out.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
            if (out.size() > pageSize) out = new ArrayList<>(out.subList(0, pageSize));
            if (out.isEmpty() && lastCreatedAt == null) {
                out = filterSeedActivity(kindFilter);
            }
            callback.accept(Resource.success(out));
        }).addOnFailureListener(e -> callback.accept(Resource.success(filterSeedActivity(kindFilter))));
    }

    private boolean matchesKind(ActivityItem a, @Nullable String kindFilter) {
        if (kindFilter == null || "all".equals(kindFilter)) return true;
        if ("finished".equals(kindFilter)) {
            return "finished".equals(a.kind) || "started".equals(a.kind);
        }
        return kindFilter.equals(a.kind);
    }

    private List<ActivityItem> filterSeedActivity(@Nullable String kindFilter) {
        List<ActivityItem> out = new ArrayList<>();
        for (ActivityItem a : SeedData.getActivity()) {
            if (matchesKind(a, kindFilter)) out.add(a);
        }
        return out;
    }

    public void dispose() {
        if (profileReg != null) {
            profileReg.remove();
            profileReg = null;
        }
        if (followingReg != null) {
            followingReg.remove();
            followingReg = null;
        }
        listeningUid = null;
    }
}
