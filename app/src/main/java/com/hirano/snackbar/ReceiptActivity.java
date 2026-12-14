package com.hirano.snackbar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** Receipt shown after a purchase. */
public class ReceiptActivity extends AppCompatActivity {

    @Override
    @SuppressWarnings({"unchecked", "deprecation"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        ArrayList<CartItem> cart = (ArrayList<CartItem>) getIntent().getSerializableExtra(Nav.EXTRA_CART);
        if (cart == null) {
            cart = new ArrayList<>();
        }

        ListView list = findViewById(R.id.list);
        list.setAdapter(new ItemSummaryAdapter(cart));
        ViewUtils.fitListHeight(list, 120, cart.size());

        findViewById(R.id.done_button).setOnClickListener(v -> backToShop());
    }

    private void backToShop() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    public void onBackPressed() {
        backToShop();
    }
}
