package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class Review {
    @DocumentId
    public String id = "";
    public String uid = "";
    public String authorName = "";
    public String authorHandle = "";
    public String authorTone = "#713b42";
    public String authorPhotoUrl = "";
    public String bookId = "";
    public double rating = 0.0;
    public String text = "";
    public boolean spoiler = false;
    public boolean isPublic = true;
    public int likesCount = 0;
    public int commentsCount = 0;
    public long createdAt = 0L;
    public long updatedAt = 0L;

    public Review() {}
}
