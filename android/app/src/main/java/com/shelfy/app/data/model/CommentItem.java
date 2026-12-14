package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class CommentItem {
    @DocumentId
    public String id = "";
    public String uid = "";
    public String authorName = "";
    public String authorHandle = "";
    public String authorTone = "#713b42";
    public String authorPhotoUrl = "";
    public String text = "";
    public long createdAt = 0L;

    public CommentItem() {}
}
