package com.hirano.snackbar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/** Cart rows with a "remove" action. */
class CartAdapter extends BaseAdapter {

    private final List<CartItem> items;
    private final OnItemRemovedListener listener;

    CartAdapter(List<CartItem> items, OnItemRemovedListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public CartItem getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        CartItem item = getItem(position);

        ((TextView) row.findViewById(R.id.item)).setText(item.name);
        ((TextView) row.findViewById(R.id.price)).setText(Format.price(item.price));
        ((TextView) row.findViewById(R.id.qty)).setText("Qty: " + item.quantity);
        ((TextView) row.findViewById(R.id.total)).setText(Format.price(item.total()));
        Images.load(item.img, (ImageView) row.findViewById(R.id.img));
        row.findViewById(R.id.remove).setOnClickListener(v -> listener.onItemRemoved(item.name));
        return row;
    }
}
