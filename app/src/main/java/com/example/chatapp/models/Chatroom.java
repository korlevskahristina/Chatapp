package com.example.chatapp.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Chatroom implements Parcelable {

    private String title;
    private String chatroom_id;
    private String created_by;
    private @ServerTimestamp Date timestamp;
    /** Preview shown in the chatroom list, e.g. "jane: see you at 5". */
    private String last_message;
    private Date last_message_at;

    public Chatroom() {
    }

    protected Chatroom(Parcel in) {
        title = in.readString();
        chatroom_id = in.readString();
        created_by = in.readString();
    }

    public static final Creator<Chatroom> CREATOR = new Creator<Chatroom>() {
        @Override
        public Chatroom createFromParcel(Parcel in) {
            return new Chatroom(in);
        }

        @Override
        public Chatroom[] newArray(int size) {
            return new Chatroom[size];
        }
    };

    /** Time of the latest activity, used to sort the list (newest first). */
    public long activityTime() {
        if (last_message_at != null) return last_message_at.getTime();
        if (timestamp != null) return timestamp.getTime();
        return 0;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getChatroom_id() { return chatroom_id; }
    public void setChatroom_id(String chatroom_id) { this.chatroom_id = chatroom_id; }

    public String getCreated_by() { return created_by; }
    public void setCreated_by(String created_by) { this.created_by = created_by; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public String getLast_message() { return last_message; }
    public void setLast_message(String last_message) { this.last_message = last_message; }

    public Date getLast_message_at() { return last_message_at; }
    public void setLast_message_at(Date last_message_at) { this.last_message_at = last_message_at; }

    @NonNull
    @Override
    public String toString() {
        return "Chatroom{title='" + title + "', chatroom_id='" + chatroom_id + "'}";
    }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(chatroom_id);
        dest.writeString(created_by);
    }
}
