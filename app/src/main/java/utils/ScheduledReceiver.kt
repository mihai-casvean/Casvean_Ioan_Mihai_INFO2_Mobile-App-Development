package utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import data.DbHelper

class ScheduledReceiver : BroadcastReceiver(){
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("ScheduledReceiver", "Se trimite mesajul")
        val sharedPrefs = context.getSharedPreferences("SetariSafeAlert", Context.MODE_PRIVATE)
        val mesajPersonalizat = sharedPrefs.getString("mesaj_personalizat", "Am plecat la X...")
        val dbHelper = DbHelper(context)
        val numere = dbHelper.obtineNumere()
        if (numere.isNotEmpty()) {
            val locationHelper = LocationHelper(context)
            val smsHelper = SmsHelper(context)

            locationHelper.obtineLink { linkLocatie ->
                val mesajFinal = "$mesajPersonalizat Locatia: $linkLocatie"
                smsHelper.trimiteSms(numere, mesajFinal, "Mesaj personalizat")
                Toast.makeText(context, "Mesaj programat trimis", Toast.LENGTH_SHORT).show()
            }
        }
    }
}