package com.hirano.snackbar;

import java.io.Serializable;

/** One line of a cart, a transaction or a discrepancy report. */
final class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    final String name;
    final float price;
    final int quantity;
    final String img;
    /** Units in stock before this purchase. */
    final int stock;

    CartItem(String name, float price, int quantity, String img, int stock) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.img = img;
        this.stock = stock;
    }

    float total() {
        return price * quantity;
    }
}
