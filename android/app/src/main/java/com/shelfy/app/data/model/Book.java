package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Keep
public class Book {
    @DocumentId
    public String id = "";
    public String title = "";
    public String author = "";
    public int year = 0;
    public String genre = "";
    public int pages = 0;
    public double rating = 0.0;
    public int ratingsCount = 0;
    public int reviewsCount = 0;
    public String publisher = "";
    public String blurb = "";
    public String description = "";
    public List<String> quotes = new ArrayList<>();
    public CoverConfig cover = new CoverConfig();
    public String titleLower = "";
    public String authorLower = "";
    public List<String> keywords = new ArrayList<>();
    public Map<String, Long> shelvedCounts = new HashMap<>();
    public Map<String, Long> ratingHistogram = new HashMap<>();

    public Book() {}

    public Book(String id, String title, String author, int year, String genre, int pages,
                double rating, int ratingsCount, String publisher, String blurb, String description,
                List<String> quotes, CoverConfig cover) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
        this.pages = pages;
        this.rating = rating;
        this.ratingsCount = ratingsCount;
        this.reviewsCount = Math.round(ratingsCount * 0.21f);
        this.publisher = publisher;
        this.blurb = blurb;
        this.description = description;
        this.quotes = quotes != null ? quotes : new ArrayList<>();
        this.cover = cover != null ? cover : new CoverConfig();
        this.titleLower = title.toLowerCase(java.util.Locale.ROOT);
        this.authorLower = author.toLowerCase(java.util.Locale.ROOT);
        this.keywords = buildKeywords(title, author, genre, blurb);
        this.shelvedCounts.put("read", Math.round(ratingsCount * 1.6));
        this.shelvedCounts.put("reading", Math.round(ratingsCount * 0.08));
        this.shelvedCounts.put("want", Math.round(ratingsCount * 2.3));
    }

    public static List<String> buildKeywords(String title, String author, String genre, String blurb) {
        java.util.Set<String> set = new java.util.LinkedHashSet<>();
        String combined = (title + " " + author + " " + genre + " " + blurb).toLowerCase(java.util.Locale.ROOT);
        for (String w : combined.split("[^a-z0-9]+")) {
            if (w.length() >= 2) set.add(w);
        }
        return new ArrayList<>(set);
    }

    public String getCallNumber() {
        String[] parts = author.trim().split("\\s+");
        String last = parts.length > 0 ? parts[parts.length - 1] : "XX";
        String prefix = last.substring(0, Math.min(2, last.length())).toUpperCase(java.util.Locale.ROOT);
        String yStr = String.valueOf(year);
        String y3 = yStr.length() > 3 ? yStr.substring(yStr.length() - 3) : yStr;
        return prefix + " " + y3 + "." + pages;
    }

    @Keep
    public static class CoverConfig {
        public String bg = "#34483b";
        public String fg = "#e6d8bd";
        public String accent = "#a4774f";
        public String pattern = "frame";
        public String serif = "display";

        public CoverConfig() {}

        public CoverConfig(String bg, String fg, String accent, String pattern, String serif) {
            this.bg = bg;
            this.fg = fg;
            this.accent = accent;
            this.pattern = pattern;
            this.serif = serif != null ? serif : "display";
        }
    }
}
