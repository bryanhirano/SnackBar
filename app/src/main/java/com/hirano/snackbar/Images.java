package com.hirano.snackbar;

import android.widget.ImageView;

import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

/** Loads product pictures from Picasso's cache first and falls back to the network. */
final class Images {

    private Images() {
    }

    static void load(String url, ImageView target) {
        if (url == null || url.isEmpty()) {
            return;
        }
        Picasso.get()
                .load(url)
                .networkPolicy(NetworkPolicy.OFFLINE)
                .fit()
                .into(target, new Callback() {
                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(Exception e) {
                        Picasso.get().load(url).fit().into(target);
                    }
                });
    }
}
