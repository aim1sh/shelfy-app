package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class ActivityItem {
    @DocumentId
    public String id = "";
    public String uid = "";
    public String authorName = "";
    public String authorHandle = "";
    public String authorTone = "#713b42";
    public String authorPhotoUrl = "";
    public String kind = "review"; // review | finished | milestone | shelved | started
    public String bookId = "";
    public Double rating = null;
    public String text = "";
    public String meta = "";
    public int likesCount = 0;
    public int commentsCount = 0;
    public long createdAt = 0L;

    public ActivityItem() {}
}
