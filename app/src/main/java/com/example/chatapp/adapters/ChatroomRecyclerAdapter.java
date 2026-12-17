package com.example.chatapp.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatapp.R;
import com.example.chatapp.models.Chatroom;
import com.example.chatapp.util.TimeFormat;

import java.util.ArrayList;

public class ChatroomRecyclerAdapter extends RecyclerView.Adapter<ChatroomRecyclerAdapter.ViewHolder> {

    private final ArrayList<Chatroom> mChatrooms;
    private final ChatroomRecyclerClickListener mClickListener;

    public ChatroomRecyclerAdapter(ArrayList<Chatroom> chatrooms, ChatroomRecyclerClickListener clickListener) {
        this.mChatrooms = chatrooms;
        this.mClickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_chatroom_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Chatroom room = mChatrooms.get(position);
        String title = TextUtils.isEmpty(room.getTitle()) ? "?" : room.getTitle();
        holder.title.setText(title);
        holder.initial.setText(title.substring(0, 1).toUpperCase());

        if (TextUtils.isEmpty(room.getLast_message())) {
            holder.preview.setText(R.string.no_messages_yet);
            holder.time.setText("");
        } else {
            holder.preview.setText(room.getLast_message());
            holder.time.setText(TimeFormat.format(room.getLast_message_at()));
        }
    }

    @Override
    public int getItemCount() {
        return mChatrooms.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title, preview, time, initial;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.chatroom_title);
            preview = itemView.findViewById(R.id.chatroom_preview);
            time = itemView.findViewById(R.id.chatroom_time);
            initial = itemView.findViewById(R.id.chatroom_initial);
            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    mClickListener.onChatroomSelected(position);
                }
            });
        }
    }

    public interface ChatroomRecyclerClickListener {
        void onChatroomSelected(int position);
    }
}
