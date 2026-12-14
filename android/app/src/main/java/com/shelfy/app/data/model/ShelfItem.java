package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class ShelfItem {
    @DocumentId
    public String bookId = "";
    public String status = "want"; // want | reading | read | dnf
    public int currentPage = 0;
    public double rating = 0.0;
    public long addedAt = 0L;
    public long updatedAt = 0L;
    public long finishedAt = 0L;

    public ShelfItem() {}

    public ShelfItem(String bookId, String status, int currentPage, double rating, long now) {
        this.bookId = bookId;
        this.status = status;
        this.currentPage = currentPage;
        this.rating = rating;
        this.addedAt = now;
        this.updatedAt = now;
        this.finishedAt = "read".equals(status) ? now : 0L;
    }
}
