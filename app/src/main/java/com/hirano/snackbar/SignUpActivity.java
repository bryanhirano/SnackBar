package com.hirano.snackbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private static final int MIN_LENGTH = 4;

    private DatabaseReference usersRef;
    private EditText userInput, passwordInput, nameInput;
    private Spinner shiftSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        Bluetooth.setEnabled(this, false);

        userInput = findViewById(R.id.user_id_input);
        passwordInput = findViewById(R.id.password_input);
        nameInput = findViewById(R.id.name);
        shiftSpinner = findViewById(R.id.shift_spinner);

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.keepSynced(true);

        passwordInput.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                onSignUpClick(v);
                return true;
            }
            return false;
        });
    }

    /** "Create" button. */
    public void onSignUpClick(View view) {
        String password = passwordInput.getText().toString();
        String user = userInput.getText().toString().trim();
        String name = nameInput.getText().toString().trim();

        if (password.length() < MIN_LENGTH) {
            Toast.makeText(this, "Please create a passcode with at least 4 digits", Toast.LENGTH_SHORT).show();
            return;
        }
        if (user.length() < MIN_LENGTH || name.isEmpty() || shiftSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please fill all the boxes", Toast.LENGTH_LONG).show();
            return;
        }
        String shift = shiftSpinner.getSelectedItem().toString();

        usersRef.child(user).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.hasChild("pass")) {
                    Toast.makeText(SignUpActivity.this,
                            "User already registered. If you forgot your password, contact Hirano",
                            Toast.LENGTH_LONG).show();
                } else {
                    createUser(user, name, password, shift);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SignUpActivity.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createUser(String user, String name, String password, String shift) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("pass", password);
        profile.put("shift", shift);
        profile.put("balance", 0);
        profile.put("items_bought", 0);
        profile.put("money_spent", 0);
        usersRef.child(user).setValue(profile);

        passwordInput.setText("");
        Intent intent = Nav.to(this, MainActivity.class, user);
        finishAffinity();
        startActivity(intent);
    }

    /** Back arrow. */
    public void onBackClick(View view) {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    public void onBackPressed() {
        onBackClick(null);
    }
}
