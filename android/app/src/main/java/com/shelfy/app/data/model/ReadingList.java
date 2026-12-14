package com.shelfy.app.data.model;

import androidx.annotation.Keep;
import com.google.firebase.firestore.DocumentId;
import java.util.ArrayList;
import java.util.List;

@Keep
public class ReadingList {
    @DocumentId
    public String id = "";
    public String title = "";
    public List<String> bookIds = new ArrayList<>();
    public boolean isPublic = true;
    public long updatedAt = 0L;

    public ReadingList() {}
}
