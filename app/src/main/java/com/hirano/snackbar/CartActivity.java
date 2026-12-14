package com.hirano.snackbar;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.sumup.merchant.reader.api.SumUpAPI;
import com.sumup.merchant.reader.api.SumUpCheckoutContract;
import com.sumup.merchant.reader.api.SumUpPayment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/** Shows the cart and takes the payment by card (SumUp), cash or account balance. */
public class CartActivity extends AppCompatActivity implements OnItemRemovedListener {

    /** Card payments carry a 20% surcharge to cover the reader fees. */
    private static final float CARD_FEE_MULTIPLIER = 1.20f;

    private static final String METHOD_CARD = "Card";
    private static final String METHOD_CASH = "Cash";
    private static final String METHOD_BALANCE = "Balance";

    private DatabaseReference userRef, itemsRef, transactionsRef;
    private ArrayList<CartItem> cart;
    private String user, customerName;
    private float balance, moneySpent;
    private int itemsBought;
    private boolean paying;

    private Button btnCard, btnCash, btnBalance;
    private TextView total, newBalance;
    private ListView cartList;
    private ProgressDialog progress;
    private ActivityResultLauncher<SumUpPayment> checkoutLauncher;

    @Override
    @SuppressWarnings({"unchecked", "deprecation"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        user = getIntent().getStringExtra(Nav.EXTRA_USER);
        cart = (ArrayList<CartItem>) getIntent().getSerializableExtra(Nav.EXTRA_CART);
        if (!Nav.ensureUser(this, user)) {
            return;
        }
        if (cart == null) {
            cart = new ArrayList<>();
        }

        btnCard = findViewById(R.id.btn_pay_card);
        btnCash = findViewById(R.id.btn_pay_cash);
        btnBalance = findViewById(R.id.btn_pay_balance);
        total = findViewById(R.id.total);
        newBalance = findViewById(R.id.new_balance);
        cartList = findViewById(R.id.cart_list);
        findViewById(R.id.back).setOnClickListener(v -> returnToShop());

        checkoutLauncher = registerForActivityResult(new SumUpCheckoutContract(), response -> {
            if (response != null && response.getResultCode() == SumUpAPI.Response.ResultCode.SUCCESSFUL) {
                completePurchase(METHOD_CARD, totalAmount() * CARD_FEE_MULTIPLIER);
                return;
            }
            if (response != null) {
                Toast.makeText(this, "Payment failed (code " + response.getResultCode() + ")",
                        Toast.LENGTH_LONG).show();
            }
            setPaying(false);
        });
        SumUpAPI.prepareForCheckout();

        FirebaseDatabase db = FirebaseDatabase.getInstance();
        userRef = db.getReference("users").child(user);
        itemsRef = db.getReference("items");
        transactionsRef = db.getReference("transactions");
        userRef.keepSynced(true);
        itemsRef.keepSynced(true);
        transactionsRef.keepSynced(true);

        progress = new ProgressDialog(this);
        progress.setMessage("Loading");
        progress.setCancelable(false);
        progress.show();

        loadUser();
    }

    @Override
    protected void onDestroy() {
        if (progress != null) {
            progress.dismiss();
        }
        super.onDestroy();
    }

    private void loadUser() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                balance = Db.decimal(snapshot, "balance");
                moneySpent = Db.decimal(snapshot, "money_spent");
                customerName = Db.text(snapshot, "name");
                itemsBought = Db.integer(snapshot, "items_bought");
                progress.dismiss();
                showCart();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progress.dismiss();
                Toast.makeText(CartActivity.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCart() {
        if (cart.isEmpty()) {
            returnToShop();
            return;
        }
        cartList.setAdapter(new CartAdapter(cart, this));
        ViewUtils.fitListHeight(cartList, 120, cart.size());

        total.setText(Format.price(totalAmount()));
        float remaining = remainingBalance();
        if (remaining < 0) {
            btnBalance.setVisibility(View.INVISIBLE);
            newBalance.setText("Not enough funds to pay with balance!");
            newBalance.setTextColor(getColor(R.color.error));
        } else {
            newBalance.setText(Format.price(remaining));
        }
    }

    private float totalAmount() {
        float amount = 0;
        for (CartItem item : cart) {
            amount += item.total();
        }
        return amount;
    }

    private int totalQuantity() {
        int quantity = 0;
        for (CartItem item : cart) {
            quantity += item.quantity;
        }
        return quantity;
    }

    private float remainingBalance() {
        return balance - totalAmount();
    }

    @Override
    public void onItemRemoved(String name) {
        Iterator<CartItem> it = cart.iterator();
        while (it.hasNext()) {
            if (it.next().name.equals(name)) {
                it.remove();
            }
        }
        showCart();
    }

    public void payWithBalance(View view) {
        if (paying) {
            return;
        }
        if (remainingBalance() < 0) {
            Toast.makeText(this, "You don't have enough funds, please add credit to your balance!",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        completePurchase(METHOD_BALANCE, totalAmount());
    }

    public void payWithCash(View view) {
        if (!paying) {
            completePurchase(METHOD_CASH, totalAmount());
        }
    }

    public void payWithCard(View view) {
        if (paying) {
            return;
        }
        setPaying(true);
        Bluetooth.setEnabled(this, true);

        BigDecimal amount = new BigDecimal(Float.toString(totalAmount() * CARD_FEE_MULTIPLIER))
                .setScale(2, RoundingMode.HALF_UP);
        SumUpPayment payment = SumUpPayment.builder()
                .total(amount)
                .currency(SumUpPayment.Currency.EUR)
                .title("Snackbar Purchase")
                .build();
        checkoutLauncher.launch(payment);
    }

    private void setPaying(boolean paying) {
        this.paying = paying;
        btnCard.setEnabled(!paying);
        btnCash.setEnabled(!paying);
        btnBalance.setEnabled(!paying);
    }

    /** Records the sale, updates the stock and the customer's totals, then shows the receipt. */
    private void completePurchase(String method, float amountPaid) {
        setPaying(true);

        if (METHOD_BALANCE.equals(method)) {
            userRef.child("balance").setValue(String.format(Locale.US, "%.02f", remainingBalance()));
            userRef.child("money_spent").setValue(moneySpent + totalAmount());
        }
        userRef.child("items_bought").setValue(itemsBought + totalQuantity());

        DatabaseReference transaction = transactionsRef.child(Format.today()).push();
        float fee = METHOD_CARD.equals(method) ? CARD_FEE_MULTIPLIER : 1f;
        for (CartItem item : cart) {
            Map<String, String> line = new HashMap<>();
            line.put("img", item.img);
            line.put("bought", String.valueOf(item.quantity));
            line.put("total", String.valueOf(item.total() * fee));
            transaction.child("items").child(item.name).setValue(line);
            itemsRef.child(item.name).child("quantity").setValue(item.stock - item.quantity);
        }
        transaction.child("customer").setValue(customerName);
        transaction.child("time").setValue(Format.now());
        transaction.child("payment_method").setValue(method);
        transaction.child("total_paid").setValue(String.valueOf(amountPaid));

        startActivity(Nav.to(this, ReceiptActivity.class, user).putExtra(Nav.EXTRA_CART, cart));
        finish();
    }

    private void returnToShop() {
        startActivity(Nav.to(this, MainActivity.class, user));
        finish();
    }

    @Override
    public void onBackPressed() {
        returnToShop();
    }
}
