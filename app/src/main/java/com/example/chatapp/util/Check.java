package com.example.chatapp.util;

import android.util.Patterns;

public class Check {
    public static boolean isEmpty(String string) {
        return string == null || string.trim().isEmpty();
    }

    public static boolean doStringsMatch(String s1, String s2) {
        return s1 != null && s1.equals(s2);
    }

    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }
}
