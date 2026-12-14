package com.hirano.snackbar;

import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.ListView;

final class ViewUtils {

    private ViewUtils() {
    }

    /**
     * Lists sit inside a scrolling screen, so they are given the full height of their rows
     * instead of scrolling on their own.
     */
    static void fitListHeight(ListView list, int rowHeightDp, int rows) {
        int rowHeightPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, rowHeightDp, list.getResources().getDisplayMetrics());
        ViewGroup.LayoutParams params = list.getLayoutParams();
        params.height = rowHeightPx * rows + 5;
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        list.setLayoutParams(params);
    }
}
