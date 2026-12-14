package com.shelfy.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.ListenerRegistration;
import com.shelfy.app.MainActivity;
import com.shelfy.app.R;
import com.shelfy.app.data.model.CommentItem;
import com.shelfy.app.data.model.Resource;
import com.shelfy.app.ui.designsystem.AvatarView;
import com.shelfy.app.ui.designsystem.ShelfyBottomSheet;

import java.util.List;

public class CommentsSheet extends ShelfyBottomSheet {

    private static final String ARG_COL = "col";
    private static final String ARG_DOC_ID = "doc_id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_OWNER_UID = "owner_uid";
    private static final String ARG_BOOK_ID = "book_id";

    public static CommentsSheet newInstance(String collection, String docId, String title, @Nullable String ownerUid, @Nullable String bookId) {
        CommentsSheet s = new CommentsSheet();
        Bundle b = new Bundle();
        b.putString(ARG_COL, collection);
        b.putString(ARG_DOC_ID, docId);
        b.putString(ARG_TITLE, title);
        b.putString(ARG_OWNER_UID, ownerUid);
        b.putString(ARG_BOOK_ID, bookId);
        s.setArguments(b);
        return s;
    }

    private ShelfyViewModel vm;
    private ListenerRegistration reg;
    private final MutableLiveData<Resource<List<CommentItem>>> commentsLive = new MutableLiveData<>();

    @Override
    protected String getSheetTitle() {
        return "Marginalia";
    }

    @Nullable
    @Override
    protected String getSheetKicker() {
        String title = getArguments() != null ? getArguments().getString(ARG_TITLE, "") : "";
        return "Comments · " + title;
    }

    @Nullable
    @Override
    protected View onCreateSheetContent(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(ShelfyViewModel.class);
        View v = inflater.inflate(R.layout.sheet_comments, container, false);
        RecyclerView rv = v.findViewById(R.id.comments_recycler);
        EditText input = v.findViewById(R.id.comment_input);
        MaterialButton postBtn = v.findViewById(R.id.comment_post);

        CommentAdapter adapter = new CommentAdapter();
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        String col = getArguments() != null ? getArguments().getString(ARG_COL, "activity") : "activity";
        String docId = getArguments() != null ? getArguments().getString(ARG_DOC_ID, "") : "";
        String ownerUid = getArguments() != null ? getArguments().getString(ARG_OWNER_UID) : null;
        String bookId = getArguments() != null ? getArguments().getString(ARG_BOOK_ID) : null;

        reg = vm.reviewRepo.observeComments(col, docId, commentsLive);
        commentsLive.observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.data != null) {
                adapter.submitList(res.data);
            }
        });

        postBtn.setEnabled(false);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                postBtn.setEnabled(s.toString().trim().length() > 0);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        postBtn.setOnClickListener(btn -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;
            String uid = vm.authRepo.getCurrentUid();
            if (uid == null) return;
            postBtn.setEnabled(false);
            vm.reviewRepo.addComment(col, docId, ownerUid, bookId, uid, vm.getProfileValue(), text,
                    () -> {
                        input.setText("");
                        rv.scrollToPosition(Math.max(0, adapter.getItemCount() - 1));
                    },
                    err -> {
                        postBtn.setEnabled(true);
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).showErrorToast(err);
                        }
                    });
        });

        return v;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) {
            reg.remove();
            reg = null;
        }
    }

    private static class CommentAdapter extends ListAdapter<CommentItem, CommentAdapter.VH> {
        CommentAdapter() {
            super(new DiffUtil.ItemCallback<CommentItem>() {
                @Override public boolean areItemsTheSame(@NonNull CommentItem a, @NonNull CommentItem b) { return a.id.equals(b.id); }
                @Override public boolean areContentsTheSame(@NonNull CommentItem a, @NonNull CommentItem b) { return a.text.equals(b.text) && a.createdAt == b.createdAt; }
            });
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            CommentItem c = getItem(position);
            holder.avatar.bind(c.authorName, c.authorTone, c.authorPhotoUrl);
            holder.name.setText(c.authorName);
            holder.text.setText(c.text);
        }

        static class VH extends RecyclerView.ViewHolder {
            final AvatarView avatar;
            final TextView name;
            final TextView text;
            VH(View v) {
                super(v);
                avatar = v.findViewById(R.id.comment_avatar);
                name = v.findViewById(R.id.comment_author);
                text = v.findViewById(R.id.comment_text);
            }
        }
    }
}
