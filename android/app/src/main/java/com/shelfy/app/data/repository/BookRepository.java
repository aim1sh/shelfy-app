package com.shelfy.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.data.remote.FirebaseProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BookRepository {

    public enum Sort {
        POPULAR("Popular"),
        HIGHEST_RATED("Highest rated"),
        NEWEST("Newest"),
        TITLE_AZ("Title A–Z");

        public final String label;
        Sort(String label) { this.label = label; }
    }

    public enum Length {
        ANY("Any"),
        SHORT("Short"),
        MEDIUM("Medium"),
        LONG("Long");

        public final String label;
        Length(String label) { this.label = label; }
    }

    public enum Era {
        ANY("Any"),
        BEFORE_1900("Before 1900"),
        ERA_1900_1979("1900–1979"),
        ERA_1980_ONWARD("1980 onward");

        public final String label;
        Era(String label) { this.label = label; }
    }

    private static final String PREFS_SEARCH = "shelfy_recent_searches";
    private static final String KEY_RECENTS = "recents";

    private final FirebaseFirestore db = FirebaseProvider.db();
    private final MutableLiveData<Resource<List<Book>>> booksLive = new MutableLiveData<>();
    private final Map<String, Book> cache = new LinkedHashMap<>();
    private ListenerRegistration booksReg;

    public BookRepository() {
        for (Book b : SeedData.getBooks()) {
            cache.put(b.id, b);
        }
    }

    public LiveData<Resource<List<Book>>> observeBooks() {
        if (booksReg == null) {
            booksLive.setValue(Resource.loading(new ArrayList<>(cache.values())));
            booksReg = db.collection("books").addSnapshotListener((snap, err) -> {
                if (err != null) {
                    booksLive.postValue(Resource.error(
                            err.getLocalizedMessage() != null ? err.getLocalizedMessage() : "Failed to load books",
                            new ArrayList<>(cache.values())));
                    return;
                }
                if (snap == null || snap.isEmpty()) {
                    seedBooksIfEmpty();
                    booksLive.postValue(Resource.success(new ArrayList<>(cache.values())));
                    return;
                }
                List<Book> loaded = new ArrayList<>();
                cache.clear();
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    Book b = doc.toObject(Book.class);
                    if (b != null) {
                        b.id = doc.getId();
                        loaded.add(b);
                        cache.put(b.id, b);
                    }
                }
                booksLive.postValue(Resource.success(loaded));
            });
        }
        return booksLive;
    }

    private void seedBooksIfEmpty() {
        WriteBatch batch = db.batch();
        for (Book b : SeedData.getBooks()) {
            batch.set(db.collection("books").document(b.id), b);
        }
        batch.commit();
    }

    public Book getBookById(String id) {
        Book b = cache.get(id);
        if (b != null) return b;
        for (Book seed : SeedData.getBooks()) {
            if (seed.id.equals(id)) return seed;
        }
        return SeedData.getBooks().get(0);
    }

    public List<Book> getCachedBooks() {
        return new ArrayList<>(cache.values());
    }

    public void searchBooks(@NonNull String query, @NonNull java.util.function.Consumer<Resource<List<Book>>> callback) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            callback.accept(Resource.success(Collections.emptyList()));
            return;
        }
        callback.accept(Resource.loading(filterLocal(q)));

        String end = q + "\uf8ff";
        Task<QuerySnapshot> titleTask = db.collection("books")
                .whereGreaterThanOrEqualTo("titleLower", q)
                .whereLessThanOrEqualTo("titleLower", end)
                .limit(20)
                .get();
        Task<QuerySnapshot> authorTask = db.collection("books")
                .whereGreaterThanOrEqualTo("authorLower", q)
                .whereLessThanOrEqualTo("authorLower", end)
                .limit(20)
                .get();
        Task<QuerySnapshot> kwTask = db.collection("books")
                .whereArrayContains("keywords", q)
                .limit(20)
                .get();

        Tasks.whenAllSuccess(titleTask, authorTask, kwTask)
                .addOnSuccessListener(results -> {
                    Map<String, Book> merged = new LinkedHashMap<>();
                    for (Object res : results) {
                        if (res instanceof QuerySnapshot) {
                            for (DocumentSnapshot doc : ((QuerySnapshot) res).getDocuments()) {
                                Book b = doc.toObject(Book.class);
                                if (b != null) {
                                    b.id = doc.getId();
                                    merged.put(b.id, b);
                                }
                            }
                        }
                    }
                    // Also include local substring matches (e.g., partial blurb/genre)
                    for (Book b : filterLocal(q)) {
                        merged.putIfAbsent(b.id, b);
                    }
                    callback.accept(Resource.success(new ArrayList<>(merged.values())));
                })
                .addOnFailureListener(e -> callback.accept(Resource.success(filterLocal(q))));
    }

    public List<Book> filterLocal(String q) {
        String term = q.trim().toLowerCase(Locale.ROOT);
        List<Book> out = new ArrayList<>();
        for (Book b : cache.values()) {
            if (b.title.toLowerCase(Locale.ROOT).contains(term)
                    || b.author.toLowerCase(Locale.ROOT).contains(term)
                    || b.genre.toLowerCase(Locale.ROOT).contains(term)
                    || b.blurb.toLowerCase(Locale.ROOT).contains(term)) {
                out.add(b);
            }
        }
        return out;
    }

    public static boolean matchesGenre(Book b, String genre) {
        if (genre == null || genre.isEmpty()) return true;
        return genre.equals(b.genre) || ("Classics".equals(genre) && b.year < 1950);
    }

    public static List<Book> applyFilters(List<Book> list, Sort sort, Length length, Era era) {
        List<Book> out = new ArrayList<>();
        for (Book b : list) {
            if (length == Length.SHORT && b.pages >= 250) continue;
            if (length == Length.MEDIUM && (b.pages < 250 || b.pages > 450)) continue;
            if (length == Length.LONG && b.pages <= 450) continue;
            if (era == Era.BEFORE_1900 && b.year >= 1900) continue;
            if (era == Era.ERA_1900_1979 && (b.year < 1900 || b.year > 1979)) continue;
            if (era == Era.ERA_1980_ONWARD && b.year < 1980) continue;
            out.add(b);
        }
        Comparator<Book> cmp;
        switch (sort) {
            case HIGHEST_RATED:
                cmp = (a, b) -> Double.compare(b.rating, a.rating);
                break;
            case NEWEST:
                cmp = (a, b) -> Integer.compare(b.year, a.year);
                break;
            case TITLE_AZ:
                cmp = (a, b) -> a.title.compareToIgnoreCase(b.title);
                break;
            default:
                cmp = (a, b) -> Integer.compare(b.ratingsCount, a.ratingsCount);
                break;
        }
        out.sort(cmp);
        return out;
    }

    public List<String> getRecentSearches(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_SEARCH, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_RECENTS, null);
        if (raw == null) {
            return new ArrayList<>(java.util.Arrays.asList("Le Guin", "gothic novels", "Middlemarch", "books about libraries"));
        }
        if (raw.isEmpty()) return new ArrayList<>();
        List<String> out = new ArrayList<>();
        for (String s : raw.split("\n")) {
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    public List<String> addRecentSearch(Context context, String term) {
        String clean = term.trim();
        List<String> cur = getRecentSearches(context);
        cur.remove(clean);
        if (!clean.isEmpty()) {
            cur.add(0, clean);
        }
        if (cur.size() > 5) cur = new ArrayList<>(cur.subList(0, 5));
        saveRecentSearches(context, cur);
        return cur;
    }

    public List<String> removeRecentSearch(Context context, String term) {
        List<String> cur = getRecentSearches(context);
        cur.remove(term);
        saveRecentSearches(context, cur);
        return cur;
    }

    public void clearRecentSearches(Context context) {
        saveRecentSearches(context, Collections.emptyList());
    }

    private void saveRecentSearches(Context context, List<String> list) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_SEARCH, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_RECENTS, String.join("\n", list)).apply();
    }

    public void dispose() {
        if (booksReg != null) {
            booksReg.remove();
            booksReg = null;
        }
    }
}
