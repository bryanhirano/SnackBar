package com.hirano.snackbar;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.robinhood.ticker.TickerUtils;
import com.robinhood.ticker.TickerView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The shop: the user's profile at the top and the products grouped by category. */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    /** Account used when the shop is opened without anyone logging in (e.g. from the splash). */
    private static final String DEFAULT_USER = "03260";

    private static final String BLOCKED_SHIFT = "Blocked";

    private DatabaseReference userRef, itemsRef;
    private ValueEventListener userListener;
    private String user;

    /** Products grouped by category, in database order. */
    private final Map<String, List<Product>> categories = new LinkedHashMap<>();
    /** Items picked so far, keyed by product name. */
    private final Map<String, CartItem> cart = new LinkedHashMap<>();

    private TextView textName, textBought, textSpent;
    private TickerView textBalance;
    private FloatingActionButton cartButton;
    private LinearLayout productList;
    private DrawerLayout drawer;
    private ProgressDialog progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        String extraUser = getIntent().getStringExtra(Nav.EXTRA_USER);
        user = TextUtils.isEmpty(extraUser) ? DEFAULT_USER : extraUser;

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        cartButton = findViewById(R.id.cart_button);
        productList = findViewById(R.id.list);
        textName = findViewById(R.id.name);
        textBought = findViewById(R.id.bought);
        textSpent = findViewById(R.id.spent);
        textBalance = findViewById(R.id.balance);
        textBalance.setCharacterLists(TickerUtils.provideNumberList());

        // Bluetooth is only needed while paying by card.
        Bluetooth.setEnabled(this, false);

        FirebaseDatabase db = FirebaseDatabase.getInstance();
        userRef = db.getReference("users").child(user);
        itemsRef = db.getReference("items");
        userRef.keepSynced(true);
        itemsRef.keepSynced(true);

        progress = new ProgressDialog(this);
        progress.setMessage("Loading");
        progress.show();

        listenToUser();
        loadProducts();
    }

    @Override
    protected void onDestroy() {
        if (userListener != null) {
            userRef.removeEventListener(userListener);
        }
        if (progress != null) {
            progress.dismiss();
        }
        super.onDestroy();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        drawer.closeDrawer(GravityCompat.START);
        if (item.getItemId() == R.id.nav_transactions) {
            startActivity(Nav.to(this, TransactionsActivity.class, user));
        } else {
            // "Logout" restarts the shop with an empty cart.
            startActivity(Nav.to(this, MainActivity.class, user));
            finish();
        }
        return true;
    }

    /** Keeps the profile card up to date and applies balance top-ups made by an admin. */
    private void listenToUser() {
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                float balance = Db.decimal(snapshot, "balance");
                if (BLOCKED_SHIFT.equals(Db.text(snapshot, "shift"))) {
                    Toast.makeText(MainActivity.this, "You are blocked", Toast.LENGTH_LONG).show();
                    logOut();
                    return;
                }

                if (snapshot.hasChild("add_balance")) {
                    balance += Db.decimal(snapshot, "add_balance");
                    userRef.child("add_balance").removeValue();
                    userRef.child("balance").setValue(balance);
                }

                textName.setText(Db.text(snapshot, "name"));
                textSpent.setText(Format.price(Db.decimal(snapshot, "money_spent")) + " spent");
                textBalance.setText(Format.price(balance));
                textBought.setText(Db.integer(snapshot, "items_bought") + " items bought");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        userRef.addValueEventListener(userListener);
    }

    private void loadProducts() {
        itemsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categories.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = Product.from(child);
                    List<Product> list = categories.get(product.category);
                    if (list == null) {
                        list = new ArrayList<>();
                        categories.put(product.category, list);
                    }
                    list.add(product);
                }
                showProducts();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progress.dismiss();
                Toast.makeText(MainActivity.this, "Could not load the items, try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Adds one titled, horizontally scrolling row per category that has something in stock. */
    private void showProducts() {
        productList.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        Random random = new Random();

        for (Map.Entry<String, List<Product>> category : categories.entrySet()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (Product product : category.getValue()) {
                if (product.inStock()) {
                    View card = inflater.inflate(R.layout.item_product, row, false);
                    bindProduct(card, product);
                    row.addView(card);
                }
            }
            if (row.getChildCount() == 0) {
                continue;
            }

            productList.addView(categoryTitle(category.getKey()));

            HorizontalScrollView scroll = new HorizontalScrollView(this);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scroll.setScrollbarFadingEnabled(false);
            scroll.addView(row);
            productList.addView(scroll);

            // Start slightly scrolled so it is obvious the row can be swiped.
            int offset = random.nextInt(200) + 50;
            scroll.post(() -> scroll.scrollTo(offset, 0));
        }
        progress.dismiss();
    }

    private TextView categoryTitle(String text) {
        TextView title = new TextView(this);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        title.setText(text);
        title.setPadding(24, 0, 0, 0);
        title.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
        title.setTextAppearance(android.R.style.TextAppearance_Material_SearchResult_Title);
        title.setTextColor(getColor(R.color.text_secondary));
        title.setTextSize(20);
        return title;
    }

    private void bindProduct(View card, Product product) {
        ImageView image = card.findViewById(R.id.product_image);
        TextView quantity = card.findViewById(R.id.product_quantity);
        ImageButton subtract = card.findViewById(R.id.subtract_button);
        ImageButton add = card.findViewById(R.id.add_button);

        Images.load(product.img, image);
        ((TextView) card.findViewById(R.id.product_name)).setText(product.name);
        ((TextView) card.findViewById(R.id.product_place)).setText(product.place);
        ((TextView) card.findViewById(R.id.product_price)).setText(Format.price(product.price));

        Runnable refresh = () -> {
            int inCart = quantityInCart(product.name);
            quantity.setText(String.valueOf(inCart));
            subtract.setVisibility(inCart > 0 ? View.VISIBLE : View.INVISIBLE);
            add.setVisibility(inCart < product.stock ? View.VISIBLE : View.INVISIBLE);
        };
        refresh.run();

        add.setOnClickListener(v -> {
            setQuantity(product, Math.min(quantityInCart(product.name) + 1, product.stock));
            refresh.run();
        });
        subtract.setOnClickListener(v -> {
            setQuantity(product, quantityInCart(product.name) - 1);
            refresh.run();
        });
    }

    private int quantityInCart(String name) {
        CartItem item = cart.get(name);
        return item == null ? 0 : item.quantity;
    }

    private void setQuantity(Product product, int quantity) {
        if (quantity <= 0) {
            cart.remove(product.name);
        } else {
            cart.put(product.name,
                    new CartItem(product.name, product.price, quantity, product.img, product.stock));
        }
        cartButton.setVisibility(cart.isEmpty() ? View.INVISIBLE : View.VISIBLE);
    }

    /** Floating cart button. */
    public void onCartClick(View view) {
        if (cart.isEmpty()) {
            Toast.makeText(this, "You need to select an item", Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(Nav.to(this, CartActivity.class, user)
                .putExtra(Nav.EXTRA_CART, new ArrayList<>(cart.values())));
        finish();
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setMessage("Do you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logOut())
                .setNegativeButton("No", null)
                .show();
    }

    private void logOut() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
