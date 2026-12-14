package com.hirano.snackbar;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.sumup.merchant.reader.api.SumUpLogin;
import com.sumup.merchant.reader.api.SumUpLoginContract;
import com.sumup.reader.sdk.api.SumUpState;

import java.util.ArrayList;
import java.util.List;

/** Asks for Bluetooth permissions, signs in to SumUp and then opens the shop. */
public class SplashActivity extends AppCompatActivity {

    private ActivityResultLauncher<SumUpLogin> sumUpLoginLauncher;
    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SumUpState.init(this);

        // The shop opens whether or not the SumUp login succeeded; card payments simply
        // fail until the reader is logged in.
        sumUpLoginLauncher = registerForActivityResult(new SumUpLoginContract(), result -> openShop());
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), result -> startSumUpLogin());

        requestPermissionsThenLogin();
    }

    private void requestPermissionsThenLogin() {
        List<String> required = new ArrayList<>();
        required.add(Manifest.permission.ACCESS_FINE_LOCATION);
        required.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            required.add(Manifest.permission.BLUETOOTH_CONNECT);
            required.add(Manifest.permission.BLUETOOTH_SCAN);
        }

        List<String> missing = new ArrayList<>();
        for (String permission : required) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission);
            }
        }

        if (missing.isEmpty()) {
            startSumUpLogin();
        } else {
            permissionLauncher.launch(missing.toArray(new String[0]));
        }
    }

    private void startSumUpLogin() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        sumUpLoginLauncher.launch(SumUpLogin.builder(BuildConfig.SUMUP_AFFILIATE_KEY).build());
    }

    private void openShop() {
        if (isFinishing()) {
            return;
        }
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    /** "Skip" button on the splash screen. */
    public void onSkipClick(View view) {
        openShop();
    }

    @Override
    public void onBackPressed() {
        openShop();
    }
}
