package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;

@Keep
public class NotificationItem {
    @DocumentId
    public String id = "";
    public String fromUid = "";
    public String fromName = "";
    public String fromHandle = "";
    public String fromTone = "#713b42";
    public String fromPhotoUrl = "";
    public String kind = "like"; // like | comment | follow | finished | list
    public String text = "";
    public String bookId = null;
    public String targetId = null;
    public boolean read = false;
    public long createdAt = 0L;

    public NotificationItem() {}
}
