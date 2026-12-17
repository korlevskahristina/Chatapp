package com.example.chatapp.util;

import android.content.Context;

import com.example.chatapp.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/** Turns Firebase exceptions into short messages a user can act on. */
public class Errors {
    public static String friendly(Context context, Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return context.getString(R.string.error_network);
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            return context.getString(R.string.error_invalid_password);
        } else if (e instanceof FirebaseAuthUserCollisionException) {
            return context.getString(R.string.error_email_taken);
        } else if (e instanceof FirebaseAuthInvalidUserException
                || e instanceof FirebaseAuthInvalidCredentialsException) {
            return context.getString(R.string.error_wrong_login);
        }
        String message = e.getLocalizedMessage();
        return message == null ? context.getString(R.string.error_generic) : message;
    }
}
