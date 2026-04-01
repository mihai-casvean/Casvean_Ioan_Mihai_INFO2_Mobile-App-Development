package utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.Log.e
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.Geofence.NEVER_EXPIRE
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import services.GeofenceReceiver
import kotlin.jvm.java

class GeofenceHelper(private val context: Context) {
    private val geofencingClient = LocationServices.getGeofencingClient(context)

    fun seteazaZona(latitudine: Double, longitudine: Double, raza: Float) {
        val geofence = Geofence.Builder()
            .setRequestId("zona_sigura")
            .setCircularRegion(latitudine, longitudine, raza)
            .setExpirationDuration(NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val geofenceRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_EXIT)
            .addGeofence(geofence)
            .build()
        val intent = Intent(context, GeofenceReceiver::class.java)
        val geofencePendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)

        try{
            geofencingClient.addGeofences(geofenceRequest, geofencePendingIntent)
                .addOnSuccessListener {
                    Log.d("GeofenceHelper", "Zona sigura adaugata cu succes")
                }
                .addOnFailureListener { e ->
                    Log.e("GeofenceHelper", "Eroare la adaugarea zonei sigure: ${e.message}")
            }
        }catch(e: SecurityException){
            Log.e("GeofenceHelper", "Eroare la adaugarea zonei sigure", e)
        }
    }
}