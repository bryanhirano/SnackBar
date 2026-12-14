package com.hirano.snackbar;

import com.google.firebase.database.DataSnapshot;

/** Null-safe readers for Realtime Database values (they are stored as strings or numbers). */
final class Db {

    private Db() {
    }

    static String text(DataSnapshot snapshot, String key) {
        Object value = snapshot.child(key).getValue();
        return value == null ? "" : value.toString();
    }

    static float decimal(DataSnapshot snapshot, String key) {
        try {
            return Float.parseFloat(text(snapshot, key));
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    static int integer(DataSnapshot snapshot, String key) {
        try {
            return Math.round(Float.parseFloat(text(snapshot, key)));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
