package utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class LocationHelper(private val context: Context){
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun obtineLink(onResult: (String?)->Unit){
        if(!arePermisiuneLocatie()){
            onResult(null)
            return
        }
        val cancellationTokenSource = CancellationTokenSource()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                val linkMaps =
                    "https://www.google.com/maps/search/?api=1&query=${location.latitude},${location.longitude}"
                onResult(linkMaps)
            } else {
                onResult("Locatia nu a putut fi determinata exact")
            }
        }.addOnFailureListener { exception ->
            onResult("Eroare la determinarea locatiei: ${exception.message}")
        }
    }
    private fun arePermisiuneLocatie(): Boolean{
        val permFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val permCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return permFine == PackageManager.PERMISSION_GRANTED || permCoarse == PackageManager.PERMISSION_GRANTED

    }
}