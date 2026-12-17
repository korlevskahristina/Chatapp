package com.example.chatapp;

import android.app.Application;

import androidx.annotation.Nullable;

import com.example.chatapp.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Keeps the signed-in user's profile in memory so every screen can use it.
 * Call {@link #ensureUser} instead of {@link #getUser} when the profile may not be loaded
 * yet (right after login, or after Android restarted the app in the background).
 */
public class UserClient extends Application {

    public interface UserCallback {
        void onUser(@Nullable User user);
    }

    private User user = null;

    @Override
    public void onCreate() {
        super.onCreate();
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            // 10.0.2.2 is the host computer as seen from the Android emulator.
            FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099);
            FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080);
        }
    }

    @Nullable
    public User getUser() {
        return user;
    }

    public void setUser(@Nullable User user) {
        this.user = user;
    }

    /** Loads the profile from Firestore (creating it if missing) and hands it to the callback. */
    public void ensureUser(final UserCallback callback) {
        final FirebaseUser authUser = FirebaseAuth.getInstance().getCurrentUser();
        if (authUser == null) {
            user = null;
            callback.onUser(null);
            return;
        }
        if (user != null && authUser.getUid().equals(user.getUser_id())) {
            callback.onUser(user);
            return;
        }

        final DocumentReference ref = FirebaseFirestore.getInstance()
                .collection(getString(R.string.collection_users))
                .document(authUser.getUid());

        ref.get().addOnCompleteListener(task -> {
            User loaded = null;
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                loaded = task.getResult().toObject(User.class);
            }
            if (loaded == null) {
                // Account exists in Auth but its profile was never written: create it now.
                String email = authUser.getEmail() == null ? "" : authUser.getEmail();
                loaded = new User(email, authUser.getUid(), User.usernameFromEmail(email), null);
                ref.set(loaded);
            }
            user = loaded;
            callback.onUser(loaded);
        });
    }
}
