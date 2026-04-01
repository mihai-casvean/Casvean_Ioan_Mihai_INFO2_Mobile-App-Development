package ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import data.DbHelper
import utils.LocationHelper
import utils.SmsHelper

class WarningActivity : AppCompatActivity() {
    private var cronometru: CountDownTimer? = null

    override fun onCreate(settingsActivity: Bundle?) {
        super.onCreate(settingsActivity)
        val builder = AlertDialog.Builder(this)
        builder.setTitle("SOS Alerta de Inactivitate")
        builder.setMessage("Telefonul a fost inactiv! Se apeleaza contactul de urgenta!")
        builder.setCancelable(false)

        builder.setPositiveButton("Sunt Bine!(Anuleaza)") { dialog, _ ->
            cronometru?.cancel()
            dialog.dismiss()
            finish()
        }
        val dialog = builder.create()
        dialog.show()
        cronometru = object : CountDownTimer(20000, 1000) {
            override fun onFinish() {
                if (dialog.isShowing) {
                    dialog.dismiss()
                    declanseazaAlerta()
                }
            }
            override fun onTick(p0: Long) {
                dialog.setMessage("Telefonul a fost inactiv! Se apeleaza contactul de urgenta!")
            }
        }.start()
    }
    private fun declanseazaAlerta(){
        val dbHelper = DbHelper(this)
        val numere = dbHelper.obtineNumere()

        if(numere.isNotEmpty()){
            val numerDeApelat = numere[0]

            try{
                val intentApel = Intent(Intent.ACTION_CALL)
                intentApel.data = Uri.parse("tel:$numerDeApelat")
                startActivity(intentApel)
            }catch(e: SecurityException){
                Toast.makeText(this, "Eroare la apelarea numarului de contact", Toast.LENGTH_SHORT).show()
            }
            val locationHelper = LocationHelper(this)
            val smsHelper = SmsHelper(this)

            locationHelper.obtineLink { linkLocatie ->
                val mesajLocatie = linkLocatie ?: "Locatia nu a putut fi determinata"
                smsHelper.trimiteSms(numere, mesajLocatie, "Alerta de inactivitate")
                finish()
            }
        }else{
            Toast.makeText(this, "Nu exista numere de contact", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cronometru?.cancel()
    }
}