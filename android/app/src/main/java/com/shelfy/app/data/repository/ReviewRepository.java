package com.shelfy.app.data.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.CommentItem;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.Review;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ReviewRepository {

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final Set<String> localLikedIds = new HashSet<>();

    public ReviewRepository() {
        localLikedIds.add("a3");
    }

    public boolean isLikedLocally(String id) {
        return localLikedIds.contains(id);
    }

    public ListenerRegistration observeBookReviews(String bookId, MutableLiveData<Resource<List<Review>>> live) {
        live.setValue(Resource.loading(SeedData.getDefaultReviews(bookId)));
        return db.collection("reviews")
                .whereEqualTo("bookId", bookId)
                .whereEqualTo("isPublic", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null || snap == null || snap.isEmpty()) {
                        live.postValue(Resource.success(SeedData.getDefaultReviews(bookId)));
                        return;
                    }
                    List<Review> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Review r = doc.toObject(Review.class);
                        if (r != null) {
                            r.id = doc.getId();
                            list.add(r);
                        }
                    }
                    if (list.isEmpty()) list.addAll(SeedData.getDefaultReviews(bookId));
                    live.postValue(Resource.success(list));
                });
    }

    public void publishReview(String uid, @Nullable UserProfile user, Book book,
                              double rating, String text, boolean spoiler, boolean isPublic,
                              Runnable onSuccess, java.util.function.Consumer<String> onError) {
        long now = System.currentTimeMillis();
        String reviewId = uid + "_" + book.id;
        DocumentReference shelfRef = db.collection("users").document(uid).collection("shelf").document(book.id);
        DocumentReference reviewRef = db.collection("reviews").document(reviewId);
        DocumentReference bookRef = db.collection("books").document(book.id);

        db.runTransaction(tx -> {
            DocumentSnapshot bookSnap = tx.get(bookRef);
            DocumentSnapshot prevRevSnap = tx.get(reviewRef);

            Review rv = new Review();
            rv.id = reviewId;
            rv.uid = uid;
            rv.authorName = user != null ? user.name : "Reader";
            rv.authorHandle = user != null ? user.handle : "reader";
            rv.authorTone = user != null ? user.tone : "#713b42";
            rv.authorPhotoUrl = user != null ? user.photoUrl : "";
            rv.bookId = book.id;
            rv.rating = rating;
            rv.text = text.trim();
            rv.spoiler = spoiler;
            rv.isPublic = isPublic;
            rv.likesCount = prevRevSnap.exists() && prevRevSnap.getLong("likesCount") != null
                    ? prevRevSnap.getLong("likesCount").intValue() : 0;
            rv.commentsCount = prevRevSnap.exists() && prevRevSnap.getLong("commentsCount") != null
                    ? prevRevSnap.getLong("commentsCount").intValue() : 0;
            rv.createdAt = prevRevSnap.exists() && prevRevSnap.getLong("createdAt") != null
                    ? prevRevSnap.getLong("createdAt") : now;
            rv.updatedAt = now;
            tx.set(reviewRef, rv);

            ShelfItem shelfItem = new ShelfItem(book.id, "read", book.pages, rating, now);
            tx.set(shelfRef, shelfItem);

            if (bookSnap.exists() && !prevRevSnap.exists()) {
                Long rc = bookSnap.getLong("ratingsCount");
                Double avg = bookSnap.getDouble("rating");
                int oldCount = rc != null ? rc.intValue() : book.ratingsCount;
                double oldAvg = avg != null ? avg : book.rating;
                int newCount = oldCount + 1;
                double newAvg = ((oldAvg * oldCount) + rating) / newCount;
                tx.update(bookRef, "ratingsCount", newCount,
                        "rating", Math.round(newAvg * 10.0) / 10.0,
                        "reviewsCount", FieldValue.increment(1));
            }

            boolean hideActivity = user != null && user.settings != null && user.settings.hideActivity;
            if (isPublic && !hideActivity && user != null) {
                DocumentReference actRef = db.collection("activity").document();
                ActivityItem act = new ActivityItem();
                act.id = actRef.getId();
                act.uid = uid;
                act.authorName = user.name;
                act.authorHandle = user.handle;
                act.authorTone = user.tone;
                act.authorPhotoUrl = user.photoUrl;
                act.kind = "review";
                act.bookId = book.id;
                act.rating = rating;
                act.text = text.trim();
                act.createdAt = now;
                tx.set(actRef, act);
            }
            return null;
        }).addOnSuccessListener(unused -> onSuccess.run())
          .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Could not publish review"));
    }

    public boolean toggleLikeOptimistic(String collection, String docId, String uid,
                                        Runnable onRollback) {
        boolean nowLiked;
        if (localLikedIds.contains(docId)) {
            localLikedIds.remove(docId);
            nowLiked = false;
        } else {
            localLikedIds.add(docId);
            nowLiked = true;
        }
        if (uid == null || uid.isEmpty()) return nowLiked;

        DocumentReference docRef = db.collection(collection).document(docId);
        DocumentReference likeRef = docRef.collection("likes").document(uid);
        WriteBatch batch = db.batch();
        if (nowLiked) {
            Map<String, Object> data = new HashMap<>();
            data.put("createdAt", System.currentTimeMillis());
            batch.set(likeRef, data);
            batch.update(docRef, "likesCount", FieldValue.increment(1));
        } else {
            batch.delete(likeRef);
            batch.update(docRef, "likesCount", FieldValue.increment(-1));
        }
        batch.commit().addOnFailureListener(e -> {
            if (nowLiked) localLikedIds.remove(docId);
            else localLikedIds.add(docId);
            if (onRollback != null) onRollback.run();
        });
        return nowLiked;
    }

    public ListenerRegistration observeComments(String collection, String docId, MutableLiveData<Resource<List<CommentItem>>> live) {
        live.setValue(Resource.loading(new ArrayList<>()));
        return db.collection(collection).document(docId).collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        live.postValue(Resource.error("Could not load comments", new ArrayList<>()));
                        return;
                    }
                    List<CommentItem> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            CommentItem c = doc.toObject(CommentItem.class);
                            if (c != null) {
                                c.id = doc.getId();
                                list.add(c);
                            }
                        }
                    }
                    live.postValue(Resource.success(list));
                });
    }

    public void addComment(String collection, String docId, @Nullable String targetOwnerUid,
                           @Nullable String bookId, String uid, @Nullable UserProfile user, String text,
                           Runnable onSuccess, java.util.function.Consumer<String> onError) {
        long now = System.currentTimeMillis();
        DocumentReference parentRef = db.collection(collection).document(docId);
        DocumentReference commentRef = parentRef.collection("comments").document();

        CommentItem item = new CommentItem();
        item.id = commentRef.getId();
        item.uid = uid;
        item.authorName = user != null ? user.name : "Reader";
        item.authorHandle = user != null ? user.handle : "reader";
        item.authorTone = user != null ? user.tone : "#713b42";
        item.authorPhotoUrl = user != null ? user.photoUrl : "";
        item.text = text.trim();
        item.createdAt = now;

        WriteBatch batch = db.batch();
        batch.set(commentRef, item);
        batch.update(parentRef, "commentsCount", FieldValue.increment(1));

        if (targetOwnerUid != null && !targetOwnerUid.isEmpty() && !targetOwnerUid.equals(uid) && user != null) {
            DocumentReference notifRef = db.collection("users").document(targetOwnerUid)
                    .collection("notifications").document();
            NotificationItem n = new NotificationItem();
            n.id = notifRef.getId();
            n.fromUid = uid;
            n.fromName = user.name;
            n.fromHandle = user.handle;
            n.fromTone = user.tone;
            n.fromPhotoUrl = user.photoUrl;
            n.kind = "comment";
            n.text = "commented on your review of";
            n.bookId = bookId;
            n.targetId = docId;
            n.read = false;
            n.createdAt = now;
            batch.set(notifRef, n);
        }

        batch.commit()
                .addOnSuccessListener(unused -> onSuccess.run())
                .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
    }
}
