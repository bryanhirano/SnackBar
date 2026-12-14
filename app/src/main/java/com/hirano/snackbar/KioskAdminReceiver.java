package com.hirano.snackbar;

import android.app.admin.DeviceAdminReceiver;

/**
 * Device admin receiver used to run the tablet as a kiosk (see {@code res/xml/device_admin.xml}).
 * It needs no code of its own; it only has to be declared in the manifest.
 */
public class KioskAdminReceiver extends DeviceAdminReceiver {
}
