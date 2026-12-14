package com.hirano.snackbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private DatabaseReference usersRef;
    private EditText userInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Bluetooth.setEnabled(this, false);

        userInput = findViewById(R.id.user_id_input);
        passwordInput = findViewById(R.id.password_input);

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.keepSynced(true);

        passwordInput.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                onLoginClick(v);
                return true;
            }
            return false;
        });
    }

    /** "Login" button. */
    public void onLoginClick(View view) {
        String user = userInput.getText().toString().trim();
        if (user.isEmpty()) {
            Toast.makeText(this, "Please fill all the boxes", Toast.LENGTH_SHORT).show();
            return;
        }

        usersRef.child(user).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                checkPassword(user, snapshot.hasChild("pass") ? Db.text(snapshot, "pass") : null);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkPassword(String user, String storedPassword) {
        hideKeyboard();

        if (storedPassword == null || !storedPassword.equals(passwordInput.getText().toString())) {
            Toast.makeText(this, "Wrong password or man number", Toast.LENGTH_SHORT).show();
            return;
        }

        passwordInput.setText("");
        Intent intent = Nav.to(this, MainActivity.class, user);
        finishAffinity();
        startActivity(intent);
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    /** "Create account" button. */
    public void onCreateAccountClick(View view) {
        startActivity(new Intent(this, SignUpActivity.class));
    }

    @Override
    public void onBackPressed() {
        // Kiosk: there is nothing to go back to from the login screen.
    }
}
