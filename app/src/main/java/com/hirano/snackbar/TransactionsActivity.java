package com.hirano.snackbar;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Transactions history: pick a day and see every purchase, newest first. */
public class TransactionsActivity extends AppCompatActivity {

    private DatabaseReference transactionsRef;
    private String user, selectedDate;
    private LinearLayout transactionList;
    private ProgressDialog progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        user = getIntent().getStringExtra(Nav.EXTRA_USER);
        if (!Nav.ensureUser(this, user)) {
            return;
        }

        transactionList = findViewById(R.id.transaction_list);
        CalendarView calendarView = findViewById(R.id.calendar);
        calendarView.setMaxDate(System.currentTimeMillis());
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = Format.dateKey(year, month, dayOfMonth);
            loadDay();
        });

        transactionsRef = FirebaseDatabase.getInstance().getReference("transactions");
        transactionsRef.keepSynced(true);
        progress = new ProgressDialog(this);
        progress.setMessage("Loading");

        selectedDate = Format.today();
        loadDay();
    }

    @Override
    protected void onDestroy() {
        if (progress != null) {
            progress.dismiss();
        }
        super.onDestroy();
    }

    private void loadDay() {
        progress.show();
        transactionList.removeAllViews();
        transactionsRef.child(selectedDate).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Sorted by "HH:mm:ss" + id, newest first.
                Map<String, DataSnapshot> byTime = new TreeMap<>(Collections.reverseOrder());
                for (DataSnapshot child : snapshot.getChildren()) {
                    byTime.put(Db.text(child, "time") + child.getKey(), child);
                }
                LayoutInflater inflater = getLayoutInflater();
                for (DataSnapshot transaction : byTime.values()) {
                    addRow(inflater, transaction);
                }
                progress.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progress.dismiss();
                Toast.makeText(TransactionsActivity.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addRow(LayoutInflater inflater, DataSnapshot transaction) {
        View row = inflater.inflate(R.layout.item_transaction, transactionList, false);
        ((TextView) row.findViewById(R.id.name)).setText(Db.text(transaction, "customer"));
        ((TextView) row.findViewById(R.id.time)).setText("at " + Db.text(transaction, "time"));
        String id = transaction.getKey();
        row.setOnClickListener(v -> startActivity(Nav.to(this, TransactionDetailActivity.class, user)
                .putExtra(Nav.EXTRA_PUSH, id)
                .putExtra(Nav.EXTRA_DATE, selectedDate)));
        transactionList.addView(row);
    }

    /** Back arrow. */
    public void onBackClick(View view) {
        startActivity(Nav.to(this, MainActivity.class, user));
        finish();
    }

    @Override
    public void onBackPressed() {
        onBackClick(null);
    }
}
