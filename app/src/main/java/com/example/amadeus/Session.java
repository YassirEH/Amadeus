package com.example.amadeus;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers which user is signed in, so the app reopens on their task list. */
final class Session {

    private static final String FILE = "amadeus_session";
    private static final String KEY_USER_ID = "user_id";

    private Session() {
    }

    static void signIn(Context context, long userId) {
        prefs(context).edit().putLong(KEY_USER_ID, userId).apply();
    }

    /** Returns the signed-in user id, or -1 when nobody is signed in. */
    static long userId(Context context) {
        return prefs(context).getLong(KEY_USER_ID, -1);
    }

    static void signOut(Context context) {
        prefs(context).edit().remove(KEY_USER_ID).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
