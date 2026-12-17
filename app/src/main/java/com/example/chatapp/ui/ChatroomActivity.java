package com.example.chatapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatapp.Constants;
import com.example.chatapp.R;
import com.example.chatapp.UserClient;
import com.example.chatapp.adapters.ChatMessageRecyclerAdapter;
import com.example.chatapp.models.ChatMessage;
import com.example.chatapp.models.Chatroom;
import com.example.chatapp.models.User;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ChatroomActivity extends AppCompatActivity {

    private Chatroom mChatroom;
    private User mUser;
    private EditText mMessage;
    private ImageButton mSendButton;
    private TextView mEmptyView;

    private ListenerRegistration mChatMessageEventListener, mUserListEventListener;
    private RecyclerView mChatMessageRecyclerView;
    private ChatMessageRecyclerAdapter mChatMessageRecyclerAdapter;
    private FirebaseFirestore mDb;
    private final ArrayList<ChatMessage> mMessages = new ArrayList<>();
    private final ArrayList<User> mUserList = new ArrayList<>();
    /** Current profiles (name, avatar) by user id, fetched from the Users collection. */
    private final Map<String, User> mProfiles = new HashMap<>();
    private final Set<String> mRequestedProfiles = new HashSet<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mChatroom = getIntent().getParcelableExtra(getString(R.string.intent_chatroom));
        if (mChatroom == null || mChatroom.getChatroom_id() == null) {
            finish();
            return;
        }

        setContentView(R.layout.activity_chatroom);
        mMessage = findViewById(R.id.input_message);
        mSendButton = findViewById(R.id.checkmark);
        mEmptyView = findViewById(R.id.empty_view);
        mChatMessageRecyclerView = findViewById(R.id.chatmessage_recycler_view);
        mDb = FirebaseFirestore.getInstance();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(mChatroom.getTitle());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mMessage.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constants.MAX_MESSAGE_LENGTH)});
        mSendButton.setOnClickListener(v -> insertNewMessage());
        mSendButton.setEnabled(false);
        mMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                insertNewMessage();
                return true;
            }
            return false;
        });
        mMessage.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updateSendButton(); }
        });

        initChatroomRecyclerView();

        // Wait for the profile before joining or sending: the old version crashed when it wasn't loaded.
        ((UserClient) getApplicationContext()).ensureUser(user -> {
            if (user == null) {
                finish();
                return;
            }
            mUser = user;
            mProfiles.put(user.getUser_id(), user);
            mRequestedProfiles.add(user.getUser_id());
            joinChatroom();
            updateSendButton();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mDb == null) return;
        getChatMessages();
        getChatroomUsers();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // The old version added a new message listener on every resume and kept them all.
        if (mChatMessageEventListener != null) {
            mChatMessageEventListener.remove();
            mChatMessageEventListener = null;
        }
        if (mUserListEventListener != null) {
            mUserListEventListener.remove();
            mUserListEventListener = null;
        }
    }

    private DocumentReference chatroomRef() {
        return mDb.collection(getString(R.string.collection_chatrooms)).document(mChatroom.getChatroom_id());
    }

    private void updateSendButton() {
        boolean canSend = mUser != null && mMessage.getText().toString().trim().length() > 0;
        mSendButton.setEnabled(canSend);
        mSendButton.setAlpha(canSend ? 1f : 0.4f);
    }

    private void getChatMessages() {
        mChatMessageEventListener = chatroomRef()
                .collection(getString(R.string.collection_chat_messages))
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Snackbar.make(mChatMessageRecyclerView, R.string.error_loading_messages,
                                Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshots == null) return;

                    boolean wasAtBottom = !mChatMessageRecyclerView.canScrollVertically(1);
                    int oldSize = mMessages.size();
                    mMessages.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        ChatMessage message = doc.toObject(ChatMessage.class);
                        mMessages.add(message);
                        if (message.getUser() != null) loadProfile(message.getUser().getUser_id());
                    }
                    mChatMessageRecyclerAdapter.notifyDataSetChanged();
                    mEmptyView.setVisibility(mMessages.isEmpty() ? View.VISIBLE : View.GONE);

                    // Jump to the newest message when it arrives, unless the user scrolled up to read.
                    if (!mMessages.isEmpty() && (wasAtBottom || oldSize == 0)) {
                        mChatMessageRecyclerView.scrollToPosition(mMessages.size() - 1);
                    }
                });
    }

    private void getChatroomUsers() {
        mUserListEventListener = chatroomRef()
                .collection(getString(R.string.collection_chatroom_user_list))
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    mUserList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        User member = doc.toObject(User.class);
                        mUserList.add(member);
                        loadProfile(member.getUser_id());
                    }
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setSubtitle(getResources().getQuantityString(
                                R.plurals.member_count, mUserList.size(), mUserList.size()));
                    }
                });
    }

    /** Fetches a user's current profile once, so renamed users and new avatars show correctly. */
    private void loadProfile(String userId) {
        if (userId == null || !mRequestedProfiles.add(userId)) return;
        mDb.collection(getString(R.string.collection_users)).document(userId).get()
                .addOnSuccessListener(doc -> {
                    User profile = doc.toObject(User.class);
                    if (profile == null || isFinishing()) return;
                    mProfiles.put(userId, profile);
                    mChatMessageRecyclerAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> mRequestedProfiles.remove(userId));
    }

    private void initChatroomRecyclerView() {
        mChatMessageRecyclerAdapter = new ChatMessageRecyclerAdapter(mMessages, mProfiles, this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        mChatMessageRecyclerView.setLayoutManager(layoutManager);
        mChatMessageRecyclerView.setAdapter(mChatMessageRecyclerAdapter);

        // Keep the last message visible when the keyboard opens.
        mChatMessageRecyclerView.addOnLayoutChangeListener((v, l, top, r, bottom, ol, oldTop, or, oldBottom) -> {
            if (bottom < oldBottom && !mMessages.isEmpty()) {
                mChatMessageRecyclerView.post(() ->
                        mChatMessageRecyclerView.scrollToPosition(mMessages.size() - 1));
            }
        });
    }

    private void insertNewMessage() {
        String text = mMessage.getText().toString().trim();
        if (text.isEmpty() || mUser == null) return;

        DocumentReference newMessageDoc = chatroomRef()
                .collection(getString(R.string.collection_chat_messages))
                .document();

        ChatMessage newChatMessage = new ChatMessage();
        newChatMessage.setMessage(text);
        newChatMessage.setMessage_id(newMessageDoc.getId());
        newChatMessage.setUser(mUser);

        // Save the message and update the room's preview in one go.
        Map<String, Object> preview = new HashMap<>();
        preview.put("last_message", mUser.getUsername() + ": " + text);
        preview.put("last_message_at", FieldValue.serverTimestamp());

        WriteBatch batch = mDb.batch();
        batch.set(newMessageDoc, newChatMessage);
        batch.update(chatroomRef(), preview);

        // Clear right away: Firestore shows the message instantly (offline-first) and syncs it.
        mMessage.setText("");
        batch.commit().addOnFailureListener(e -> {
            mMessage.setText(text);
            Snackbar.make(mChatMessageRecyclerView, R.string.error_sending, Snackbar.LENGTH_LONG).show();
        });
    }

    private void inflateUserListFragment() {
        hideSoftKeyboard();

        ArrayList<User> members = new ArrayList<>();
        for (User member : mUserList) {
            User current = mProfiles.get(member.getUser_id());
            members.add(current != null ? current : member);
        }
        UserListFragment fragment = UserListFragment.newInstance(members);
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(R.anim.slide_in_up, R.anim.slide_out_up, R.anim.slide_in_down, R.anim.slide_out_down);
        transaction.replace(R.id.user_list_container, fragment, getString(R.string.fragment_user_list));
        transaction.addToBackStack(getString(R.string.fragment_user_list));
        transaction.commit();
    }

    private void hideSoftKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(mMessage.getWindowToken(), 0);
    }

    private void joinChatroom() {
        chatroomRef()
                .collection(getString(R.string.collection_chatroom_user_list))
                .document(mUser.getUser_id())
                .set(mUser);
    }

    private void leaveChatroom() {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.leave_chatroom_confirm, mChatroom.getTitle()))
                .setPositiveButton(R.string.action_leave_chatroom, (d, w) -> {
                    String uid = FirebaseAuth.getInstance().getUid();
                    if (uid != null) {
                        chatroomRef()
                                .collection(getString(R.string.collection_chatroom_user_list))
                                .document(uid)
                                .delete();
                    }
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.chatroom_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack();
            } else {
                finish();
            }
            return true;
        } else if (id == R.id.action_chatroom_user_list) {
            inflateUserListFragment();
            return true;
        } else if (id == R.id.action_chatroom_leave) {
            leaveChatroom();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
