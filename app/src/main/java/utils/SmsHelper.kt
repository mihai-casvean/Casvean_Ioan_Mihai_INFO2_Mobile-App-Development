package utils

import android.content.Context
import android.telephony.SmsManager
import android.util.Log

class SmsHelper(private val context: Context){

    fun trimiteSms(numereTelefon: List<String>,linkGPS: String,motiv: String){
        val mesaj ="URGENTA! Am nevoie de ajutor! Locatia: $linkGPS";
        val smsManager : SmsManager = if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S){
            context.getSystemService(SmsManager::class.java)
        }else{
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
        for (numar in numereTelefon){
            try{
                val partMesaj = smsManager.divideMessage(mesaj)
                if(partMesaj.size > 1){
                    smsManager.sendMultipartTextMessage(numar, null,partMesaj,null,null)
                }else{
                    smsManager.sendTextMessage(numar,null,mesaj,null,null)
                }
                Log.d("SmsHelper", "SMS trimis cu succes la numar: $numar")
            }catch (e: Exception){
                Log.e("SmsHelper","Eroare la trimitere catre $numar: ${e.message}")
            }
        }
    }
}