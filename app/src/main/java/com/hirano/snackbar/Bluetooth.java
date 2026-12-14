package com.hirano.snackbar;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

/**
 * Turns Bluetooth on for card payments and off again afterwards.
 * Android 13+ no longer lets apps do this, so there it is a no-op.
 */
final class Bluetooth {

    private Bluetooth() {
    }

    @SuppressWarnings({"deprecation", "MissingPermission"})
    static void setEnabled(Context context, boolean enabled) {
        BluetoothManager manager = context.getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        if (adapter == null || adapter.isEnabled() == enabled) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (enabled) {
            adapter.enable();
        } else {
            adapter.disable();
        }
    }
}
