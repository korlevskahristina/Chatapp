package com.example.chatapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatapp.Constants;
import com.example.chatapp.R;
import com.example.chatapp.UserClient;
import com.example.chatapp.adapters.ChatroomRecyclerAdapter;
import com.example.chatapp.models.Chatroom;
import com.example.chatapp.util.Check;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity implements
        ChatroomRecyclerAdapter.ChatroomRecyclerClickListener {

    private ProgressBar mProgressBar;
    private TextView mEmptyView;

    private final ArrayList<Chatroom> mChatrooms = new ArrayList<>();
    private ChatroomRecyclerAdapter mChatroomRecyclerAdapter;
    private ListenerRegistration mChatroomEventListener;
    private FirebaseFirestore mDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Android may restart the app straight onto this screen: send signed-out users to login.
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            goToLogin();
            return;
        }

        setContentView(R.layout.activity_main);
        setTitle(R.string.title_chatrooms);
        mProgressBar = findViewById(R.id.progressBar);
        mEmptyView = findViewById(R.id.empty_view);
        findViewById(R.id.fab_create_chatroom).setOnClickListener(v -> newChatroomDialog());

        mDb = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = findViewById(R.id.chatrooms_recycler_view);
        mChatroomRecyclerAdapter = new ChatroomRecyclerAdapter(mChatrooms, this);
        recyclerView.setAdapter(mChatroomRecyclerAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        // Make sure the profile is loaded (needed to send messages).
        ((UserClient) getApplicationContext()).ensureUser(user -> { });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mDb != null) listenForChatrooms();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // The old version added a new listener on every resume and never removed them.
        if (mChatroomEventListener != null) {
            mChatroomEventListener.remove();
            mChatroomEventListener = null;
        }
    }

    private void listenForChatrooms() {
        showProgress(mChatrooms.isEmpty());
        mChatroomEventListener = mDb.collection(getString(R.string.collection_chatrooms))
                .addSnapshotListener((snapshots, e) -> {
                    showProgress(false);
                    if (e != null) {
                        Snackbar.make(findViewById(android.R.id.content),
                                R.string.error_loading_chatrooms, Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshots == null) return;

                    // Rebuild the list each time, so renamed/deleted rooms are reflected too.
                    mChatrooms.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Chatroom chatroom = doc.toObject(Chatroom.class);
                        if (chatroom.getChatroom_id() == null) chatroom.setChatroom_id(doc.getId());
                        mChatrooms.add(chatroom);
                    }
                    // Newest activity first. Sorted here because old rooms have no timestamp
                    // and Firestore's orderBy would hide them.
                    Collections.sort(mChatrooms, (a, b) -> Long.compare(b.activityTime(), a.activityTime()));
                    mChatroomRecyclerAdapter.notifyDataSetChanged();
                    mEmptyView.setVisibility(mChatrooms.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    private void buildNewChatroom(String chatroomName) {
        final Chatroom chatroom = new Chatroom();
        chatroom.setTitle(chatroomName);
        chatroom.setCreated_by(FirebaseAuth.getInstance().getUid());

        DocumentReference newChatroomRef = mDb
                .collection(getString(R.string.collection_chatrooms))
                .document();
        chatroom.setChatroom_id(newChatroomRef.getId());

        showProgress(true);
        newChatroomRef.set(chatroom).addOnCompleteListener(task -> {
            showProgress(false);
            if (task.isSuccessful()) {
                navChatroomActivity(chatroom);
            } else {
                Snackbar.make(findViewById(android.R.id.content),
                        R.string.error_generic, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void navChatroomActivity(Chatroom chatroom) {
        Intent intent = new Intent(this, ChatroomActivity.class);
        intent.putExtra(getString(R.string.intent_chatroom), chatroom);
        startActivity(intent);
    }

    private void newChatroomDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setHint(R.string.chatroom_name_hint);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Constants.MAX_CHATROOM_NAME_LENGTH)});
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        new AlertDialog.Builder(this)
                .setTitle(R.string.action_create_chatroom)
                .setView(input, pad, pad / 2, pad, 0)
                .setPositiveButton(R.string.create, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!Check.isEmpty(name)) {
                        buildNewChatroom(name);
                    } else {
                        Toast.makeText(this, R.string.chatroom_name_hint, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onChatroomSelected(int position) {
        navChatroomActivity(mChatrooms.get(position));
    }

    private void signOut() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.sign_out_confirm)
                .setPositiveButton(R.string.action_sign_out, (d, w) -> {
                    FirebaseAuth.getInstance().signOut();
                    ((UserClient) getApplicationContext()).setUser(null);
                    goToLogin();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sign_out) {
            signOut();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showProgress(boolean show) {
        mProgressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
