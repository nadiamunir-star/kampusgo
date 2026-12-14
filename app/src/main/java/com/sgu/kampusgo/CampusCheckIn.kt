package com.sgu.kampusgo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@Composable
fun CampusCheckIn(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var denied by rememberSaveable { mutableStateOf(false) }
    var reading by rememberSaveable { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            denied = false
            readFix(context) { reading = it }
        } else {
            denied = true
        }
    }

    Column(modifier) {
        Text("Campus check-in")

        if (reading.isNotEmpty()) {
            Text(reading)
        }

        if (denied) {
            Text(stringResource(R.string.location_rationale))

            Button(onClick = { openAppSettings(context) }) {
                Text("Open settings")
            }
        }

        Button(onClick = {
            val granted = hasLocationPermission(context)

            when {
                granted -> {
                    denied = false
                    readFix(context) { reading = it }
                }

                denied -> Unit

                else -> launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }) {
            Text("Check in")
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
}

private fun readFix(
    context: Context,
    onReading: (String) -> Unit
) {
    if (!hasLocationPermission(context)) {
        onReading("Location permission is missing.")
        return
    }

    val client =
        LocationServices.getFusedLocationProviderClient(context)

    try {
        client.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener(
            ContextCompat.getMainExecutor(context)
        ) { location ->
            onReading(
                if (location == null)
                    "No fix yet. Step outside and try again."
                else
                    "${location.latitude}, ${location.longitude}"
            )
        }.addOnFailureListener(
            ContextCompat.getMainExecutor(context)
        ) {
            onReading("Location was not available.")
        }
    } catch (e: SecurityException) {
        onReading("Location permission is missing.")
    }
}