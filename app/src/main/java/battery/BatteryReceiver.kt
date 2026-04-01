package battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import data.DbHelper
import utils.LocationHelper
import utils.SmsHelper

class BatteryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if(intent.action == Intent.ACTION_BATTERY_LOW) {
            Log.d("BatteryReceiver", "Nivelul bateriei scazut!")
            Toast.makeText(context, "Nivel baterie scazut", Toast.LENGTH_SHORT).show()

            val dbHelper = DbHelper(context)
            val locationHelper = LocationHelper(context)
            val smsHelper = SmsHelper(context)
            val numereTelefon = dbHelper.obtineNumere()

            if (numereTelefon.isNotEmpty()) {
                locationHelper.obtineLink { linkGPS ->
                    val mesajLocatie = linkGPS ?: "Locatia nu a putut fi determinata"
                    val mesajAlerta = "Alerta! Baterie Scazuta! Locatia: $linkGPS"
                    smsHelper.trimiteSms(numereTelefon, mesajAlerta, "Nivel Baterie Scazuta")
                }
            }
        }
    }
}