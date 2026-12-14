package com.hirano.snackbar;

import com.google.firebase.database.DataSnapshot;

/** An item from the {@code items} node: what is for sale and how many are in stock. */
final class Product {

    static final String DEFAULT_CATEGORY = "Others";

    final String name;
    final String place;
    final String category;
    final float price;
    final int stock;
    final String img;

    Product(String name, String place, String category, float price, int stock, String img) {
        this.name = name;
        this.place = place;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.img = img;
    }

    static Product from(DataSnapshot snapshot) {
        String category = Db.text(snapshot, "category");
        return new Product(
                snapshot.getKey(),
                Db.text(snapshot, "place"),
                category.isEmpty() ? DEFAULT_CATEGORY : category,
                Db.decimal(snapshot, "price"),
                Db.integer(snapshot, "quantity"),
                Db.text(snapshot, "img"));
    }

    boolean inStock() {
        return stock > 0;
    }
}
