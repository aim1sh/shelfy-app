package com.shelfy.app.data.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.ArrayList;
import java.util.List;

public class JournalRepository {

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<Resource<List<JournalEntry>>> entriesLive = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<SavedQuote>>> quotesLive = new MutableLiveData<>();
    private ListenerRegistration entriesReg;
    private ListenerRegistration quotesReg;
    private String listeningUid;

    public LiveData<Resource<List<JournalEntry>>> observeEntries(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) {
            entriesLive.setValue(Resource.success(new ArrayList<>()));
            return entriesLive;
        }
        if (uid.equals(listeningUid) && entriesReg != null) {
            return entriesLive;
        }
        disposeEntries();
        listeningUid = uid;
        entriesLive.setValue(Resource.loading(new ArrayList<>()));
        entriesReg = db.collection("users").document(uid).collection("journal")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        entriesLive.postValue(Resource.error("Could not load journal", new ArrayList<>()));
                        return;
                    }
                    List<JournalEntry> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            JournalEntry e = doc.toObject(JournalEntry.class);
                            if (e != null) {
                                e.id = doc.getId();
                                list.add(e);
                            }
                        }
                    }
                    entriesLive.postValue(Resource.success(list));
                });
        return entriesLive;
    }

    public LiveData<Resource<List<SavedQuote>>> observeSavedQuotes(@Nullable String uid) {
        if (uid == null || uid.isEmpty()) {
            quotesLive.setValue(Resource.success(new ArrayList<>()));
            return quotesLive;
        }
        if (uid.equals(listeningUid) && quotesReg != null) {
            return quotesLive;
        }
        disposeQuotes();
        quotesLive.setValue(Resource.loading(new ArrayList<>()));
        quotesReg = db.collection("users").document(uid).collection("savedQuotes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, err) -> {
                    if (err != null) {
                        quotesLive.postValue(Resource.error("Could not load quotes", new ArrayList<>()));
                        return;
                    }
                    List<SavedQuote> list = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            SavedQuote q = doc.toObject(SavedQuote.class);
                            if (q != null) {
                                q.id = doc.getId();
                                list.add(q);
                            }
                        }
                    }
                    quotesLive.postValue(Resource.success(list));
                });
        return quotesLive;
    }

    public void saveEntry(String uid, JournalEntry entry, Runnable onSuccess, java.util.function.Consumer<String> onError) {
        if (uid == null || uid.isEmpty()) return;
        long now = System.currentTimeMillis();
        DocumentReference ref = (entry.id != null && !entry.id.isEmpty())
                ? db.collection("users").document(uid).collection("journal").document(entry.id)
                : db.collection("users").document(uid).collection("journal").document();
        entry.id = ref.getId();
        if (entry.createdAt == 0L) entry.createdAt = now;
        entry.updatedAt = now;
        ref.set(entry)
                .addOnSuccessListener(unused -> onSuccess.run())
                .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
    }

    public void toggleSavedQuote(String uid, SavedQuote quote, boolean currentlySaved,
                                 Runnable onSuccess, java.util.function.Consumer<String> onError) {
        if (uid == null || uid.isEmpty()) return;
        DocumentReference ref = db.collection("users").document(uid).collection("savedQuotes").document(quote.id);
        if (currentlySaved) {
            ref.delete()
                    .addOnSuccessListener(unused -> onSuccess.run())
                    .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
        } else {
            quote.createdAt = System.currentTimeMillis();
            ref.set(quote)
                    .addOnSuccessListener(unused -> onSuccess.run())
                    .addOnFailureListener(e -> onError.accept(e.getLocalizedMessage()));
        }
    }

    public void dispose() {
        disposeEntries();
        disposeQuotes();
        listeningUid = null;
    }

    private void disposeEntries() {
        if (entriesReg != null) {
            entriesReg.remove();
            entriesReg = null;
        }
    }

    private void disposeQuotes() {
        if (quotesReg != null) {
            quotesReg.remove();
            quotesReg = null;
        }
    }
}
