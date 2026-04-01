package services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import data.DbHelper

class GeofenceReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        if (geofencingEvent == null || geofencingEvent.hasError()) {
            Log.e("GeofenceReceiver", "Eroare la preluarea evenimentului Geofencing")
            return
        }
        val transitionType = geofencingEvent.geofenceTransition
        if (transitionType == Geofence.GEOFENCE_TRANSITION_EXIT) {
            Log.d("GeofenceReceiver", "Utilizatorul a parasit un geofence")
            val dbHelper = DbHelper(context)
            val numer = dbHelper.obtineNumere()
            if (numer.isNotEmpty()) {
                val locationHelper = utils.LocationHelper(context)
                val smsHelper = utils.SmsHelper(context)

                locationHelper.obtineLink { linkLocatie ->
                    val mesajLocatie = linkLocatie ?: "Locatia nu a putut fi determinata"
                    val textSMS = "Alerta perimteru! Am iesit din zona sigura"
                    smsHelper.trimiteSms(numer, mesajLocatie, textSMS)
                    Toast.makeText(context, "Alerta Geofence trimisa automat!", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }
}