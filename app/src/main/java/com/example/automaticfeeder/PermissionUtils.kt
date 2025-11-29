package com.example.automaticfeeder

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

const val RUNTIME_PERMISSION_REQUEST_CODE = 2

fun Activity.requestRelevantRuntimePermissions() {
    if (hasRequiredRuntimePermissions()) { return }
    when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> {
            runOnUiThread {
                val builder = AlertDialog.Builder(this)
                builder.setTitle("Location permission required")
                    .setMessage("Starting from Android M (6.0), the system requires apps to be granted " +
                            "location access in order to scan for BLE devices.")
                    .setCancelable(false)
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                            RUNTIME_PERMISSION_REQUEST_CODE
                        )
                    }
                builder.show()
            }
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                ),
                RUNTIME_PERMISSION_REQUEST_CODE
            )
        }
    }
}

fun Context.hasPermission(permissionType: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permissionType) ==
            PackageManager.PERMISSION_GRANTED
}
fun Context.hasRequiredRuntimePermissions(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        hasPermission(Manifest.permission.BLUETOOTH_SCAN) &&
                hasPermission(Manifest.permission.BLUETOOTH_CONNECT)
    }
    else {
        hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
    }
}