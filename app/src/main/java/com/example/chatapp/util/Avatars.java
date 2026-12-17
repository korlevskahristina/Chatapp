package com.example.chatapp.util;

import android.content.Context;
import android.text.TextUtils;

import com.example.chatapp.R;

/**
 * Avatars are stored in Firestore by drawable name (e.g. "kyle").
 * The first version stored the numeric resource id, which changes on every build,
 * so old numeric values fall back to the default picture.
 */
public class Avatars {

    public static final String[] NAMES = {
            "cwm_logo", "cartman_cop", "eric_cartman", "ike", "kyle", "satan", "chef", "tweek"
    };

    public static int resolve(Context context, String avatar) {
        if (TextUtils.isEmpty(avatar) || TextUtils.isDigitsOnly(avatar)) {
            return R.drawable.cwm_logo;
        }
        int id = context.getResources().getIdentifier(avatar, "drawable", context.getPackageName());
        return id == 0 ? R.drawable.cwm_logo : id;
    }
}
