package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;
import java.util.ArrayList;
import java.util.List;

@Keep
public class JournalEntry {
    @DocumentId
    public String id = "";
    public String title = "";
    public String body = "";
    public String date = ""; // YYYY-MM-DD
    public String bookId = null;
    public List<String> tags = new ArrayList<>();
    public String kind = "reflection"; // reflection | note
    public boolean draft = false;
    public long createdAt = 0L;
    public long updatedAt = 0L;

    public JournalEntry() {}
}
