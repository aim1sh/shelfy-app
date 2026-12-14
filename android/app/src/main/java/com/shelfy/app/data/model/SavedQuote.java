package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class SavedQuote {
    @DocumentId
    public String id = "";
    public String text = "";
    public String bookId = "";
    public int page = 0;
    public long createdAt = 0L;

    public SavedQuote() {}

    public SavedQuote(String id, String text, String bookId, int page, long createdAt) {
        this.id = id;
        this.text = text;
        this.bookId = bookId;
        this.page = page;
        this.createdAt = createdAt;
    }
}
