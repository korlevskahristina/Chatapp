package com.example.chatapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chatapp.R;
import com.example.chatapp.models.ChatMessage;
import com.example.chatapp.models.User;
import com.example.chatapp.util.Avatars;
import com.example.chatapp.util.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Map;

/** Chat bubbles: my messages on the right, everyone else's on the left with name and avatar. */
public class ChatMessageRecyclerAdapter extends RecyclerView.Adapter<ChatMessageRecyclerAdapter.ViewHolder> {

    private static final int TYPE_MINE = 1;
    private static final int TYPE_THEIRS = 2;

    private final ArrayList<ChatMessage> mMessages;
    private final Map<String, User> mProfiles;
    private final Context mContext;

    /**
     * @param profiles current profiles by user id. Messages keep a copy of the author as they were
     *                 when they wrote it; the current profile wins so new names/avatars show everywhere.
     */
    public ChatMessageRecyclerAdapter(ArrayList<ChatMessage> messages, Map<String, User> profiles, Context context) {
        this.mMessages = messages;
        this.mProfiles = profiles;
        this.mContext = context;
    }

    private User authorOf(ChatMessage message) {
        User stored = message.getUser();
        if (stored == null || stored.getUser_id() == null) return stored;
        User current = mProfiles.get(stored.getUser_id());
        return current != null ? current : stored;
    }

    @Override
    public int getItemViewType(int position) {
        User author = mMessages.get(position).getUser();
        String myId = FirebaseAuth.getInstance().getUid();
        boolean mine = author != null && myId != null && myId.equals(author.getUser_id());
        return mine ? TYPE_MINE : TYPE_THEIRS;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_MINE
                ? R.layout.layout_chat_message_mine
                : R.layout.layout_chat_message_list_item;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage message = mMessages.get(position);
        User author = authorOf(message);

        holder.message.setText(message.getMessage());
        // A message that hasn't reached the server yet has no timestamp.
        holder.time.setText(message.getTimestamp() == null
                ? mContext.getString(R.string.sending)
                : TimeFormat.format(message.getTimestamp()));

        if (holder.username != null) {
            holder.username.setText(author == null ? "?" : author.getUsername());
        }
        if (holder.avatar != null) {
            Glide.with(mContext)
                    .load(Avatars.resolve(mContext, author == null ? null : author.getAvatar()))
                    .into(holder.avatar);
        }
    }

    @Override
    public int getItemCount() {
        return mMessages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView message, username, time;
        final ImageView avatar;

        public ViewHolder(View itemView) {
            super(itemView);
            message = itemView.findViewById(R.id.chat_message_message);
            username = itemView.findViewById(R.id.chat_message_username);
            time = itemView.findViewById(R.id.chat_message_time);
            avatar = itemView.findViewById(R.id.chat_message_avatar);
        }
    }
}
