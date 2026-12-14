package com.hirano.snackbar;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

/** Intent extra keys and small navigation helpers shared by every screen. */
final class Nav {

    static final String EXTRA_USER = "user";
    static final String EXTRA_DATE = "date";
    static final String EXTRA_PUSH = "push";
    static final String EXTRA_CART = "cart";

    private Nav() {
    }

    /** Builds an intent for {@code target} that carries the current user. */
    static Intent to(Context context, Class<?> target, String user) {
        return new Intent(context, target).putExtra(EXTRA_USER, user);
    }

    /** Sends the activity back to the login screen when no user was passed to it. */
    static boolean ensureUser(Activity activity, String user) {
        if (!TextUtils.isEmpty(user)) {
            return true;
        }
        activity.startActivity(new Intent(activity, LoginActivity.class));
        activity.finish();
        return false;
    }
}
