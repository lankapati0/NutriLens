package com.akhilav.nutrilens.domain

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class RunningLocationTracker @Inject constructor(
    @ApplicationContext context: Context) {
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun trackLocation(): Flow<Location> = callbackFlow {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateDistanceMeters(3f)
            .setWaitForAccurateLocation(true)
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                Log.e(
                    "RunningGPS",
                    "Callback received: ${result.locations.size} locations"
                )

                result.locations.forEach { location ->
                    Log.e("RunningGPS",
                        "Lat=${location.latitude}, " + "Lon=${location.longitude}, " + "Accuracy=${location.accuracy}")

                    trySend(location)
                }
            }
        }
        fusedLocationClient.requestLocationUpdates(request, callback, android.os.Looper.getMainLooper()).addOnSuccessListener {
            Log.e("RunningGPS", "Location updates registered successfully")
        }.addOnFailureListener { exception ->
            Log.e("RunningGPS", "Location request failed: ${exception.message}", exception)
            close(exception)
        }

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }


    fun checkLocationSettings(
        activity: android.app.Activity,
        onEnabled: () -> Unit,
        onResolutionRequired: (com.google.android.gms.common.api.ResolvableApiException) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000L
        ).build()

        val settingsRequest =
            com.google.android.gms.location.LocationSettingsRequest.Builder()
                .addLocationRequest(request)
                .setAlwaysShow(true)
                .build()

        LocationServices.getSettingsClient(activity)
            .checkLocationSettings(settingsRequest)
            .addOnSuccessListener {
                onEnabled()
            }
            .addOnFailureListener { exception ->
                if (exception is com.google.android.gms.common.api.ResolvableApiException) {
                    onResolutionRequired(exception)
                } else {
                    onFailure(exception)
                }
            }
    }

}