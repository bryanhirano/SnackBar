package com.hirano.snackbar;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/** Details of one transaction: customer, time, items and total. */
public class TransactionDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        String user = getIntent().getStringExtra(Nav.EXTRA_USER);
        String date = getIntent().getStringExtra(Nav.EXTRA_DATE);
        String id = getIntent().getStringExtra(Nav.EXTRA_PUSH);
        if (!Nav.ensureUser(this, user) || date == null || id == null) {
            finish();
            return;
        }

        ListView list = findViewById(R.id.list);
        TextView textName = findViewById(R.id.name);
        TextView textTime = findViewById(R.id.time);
        TextView textTotal = findViewById(R.id.total);
        ((TextView) findViewById(R.id.date)).setText(Format.displayDate(date));

        FirebaseDatabase.getInstance().getReference("transactions").child(date).child(id)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        textName.setText(Db.text(snapshot, "customer"));
                        textTime.setText(Db.text(snapshot, "time"));

                        List<CartItem> items = new ArrayList<>();
                        float total = 0;
                        for (DataSnapshot line : snapshot.child("items").getChildren()) {
                            float lineTotal = Db.decimal(line, "total");
                            int bought = Math.max(1, Db.integer(line, "bought"));
                            items.add(new CartItem(line.getKey(), lineTotal / bought, bought,
                                    Db.text(line, "img"), 0));
                            total += lineTotal;
                        }
                        list.setAdapter(new ItemSummaryAdapter(items));
                        ViewUtils.fitListHeight(list, 120, items.size());
                        textTotal.setText(Format.price(total));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(TransactionDetailActivity.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /** Back arrow. */
    public void onBackClick(View view) {
        finish();
    }
}
