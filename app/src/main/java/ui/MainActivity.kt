package ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.sosalert.R
import utils.LocationHelper
import utils.SmsHelper
import kotlin.jvm.java
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import androidx.appcompat.app.AlertDialog
import data.DbHelper
import services.InactivityService
import utils.GeofenceHelper

class MainActivity : AppCompatActivity() {
    private lateinit var butonSos: Button
    private lateinit var btnSetari: Button

    private lateinit var locationHelper: LocationHelper
    private lateinit var smsHelper: SmsHelper
    private lateinit var switchInactivitate: Switch
    private lateinit var butonGeofence: Button
    private lateinit var butonMesajProgramat : Button
    private val cerePerimisiuni = registerForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perimisiuni ->
        val toateAcordate = perimisiuni.entries.all { it.value }
        if (toateAcordate) {
            Toast.makeText(this, "Permisiuni acceptate", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permisiuni respinse", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        butonSos = findViewById(R.id.butonSos)
        btnSetari = findViewById(R.id.butonSetari)
        smsHelper = SmsHelper(this)
        locationHelper = LocationHelper(this)
        switchInactivitate = findViewById(R.id.Inactivitate)
        butonGeofence = findViewById(R.id.butonGeofence)
        butonMesajProgramat = findViewById(R.id.butonMesajProgramat)

        cerePerimisiuni.launch(
            arrayOf(
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CALL_PHONE
            )
        )

        butonSos.setOnClickListener {
            Toast.makeText(this, "Se preia locatia si se trimit SMS-urile", Toast.LENGTH_SHORT)
                .show()

            locationHelper.obtineLink { linkLocatie ->
                val mesajLocatie = linkLocatie ?: "Locatia este indisponibila"

                val dbHelper = DbHelper(this)
                val numereTelefon = dbHelper.obtineNumere()

                if (numereTelefon.isEmpty()) {
                    Toast.makeText(this, "Nu exista numere de contact", Toast.LENGTH_SHORT).show()
                } else {
                    smsHelper.trimiteSms(numereTelefon, mesajLocatie, "Buton Sos Apasat")
                    Toast.makeText(
                        this,
                        "SMS-uri trimis catre ${numereTelefon.size} contacte ",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        btnSetari.setOnClickListener {
            val intentSetari = Intent(this, SettingsActivity::class.java)
            startActivity(intentSetari)
        }
        switchInactivitate.setOnCheckedChangeListener { _, isChecked ->
            val intentInactivitate = Intent(this, InactivityService::class.java)
            if (isChecked) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    startForegroundService(intentInactivitate)
                } else
                    startService(intentInactivitate)
            } else {
                stopService(intentInactivitate)
                Toast.makeText(this, "Inactivitate dezactivata", Toast.LENGTH_SHORT).show()

            }
        }
        butonGeofence.setOnClickListener {
            val geofenceHelper = GeofenceHelper(this)
            val lat = 46.54733101650002
            val lng = 24.568280032414346
            val raza = 100.0f
            geofenceHelper.seteazaZona(lat, lng,raza)
            Toast.makeText(this, "Zona sigura activata! Raza: $raza metri", Toast.LENGTH_SHORT).show()
        }
        butonMesajProgramat.setOnClickListener {
            deschideMeniuMesaj()
        }
    }
    private fun deschideMeniuMesaj(){
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Mesaj personalizat")
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        val editText = android.widget.EditText(this)
        editText.hint = "Scrie un mesaj personalizat"
        layout.addView(editText)
        builder.setView(layout)
        val minute = EditText(this)
        minute.hint = "Scrie numarul de minute"
        minute.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        layout.addView(minute)

        builder.setView(layout)

        builder.setPositiveButton("Porneste cronometrul") { _, _ ->
            val mesaj = editText.text.toString().trim()
            val minuteStr = minute.text.toString().trim()
            if (mesaj.isNotEmpty() && minuteStr.isNotEmpty()) {
                programeazaAlarma(mesaj,minuteStr.toInt())
            }else{
                Toast.makeText(this, "Completati campurile", Toast.LENGTH_SHORT).show()
            }
        }

        builder.setNegativeButton("Anuleaza", null)
        builder.show()
    }
    private fun programeazaAlarma(mesaj: String, minute: Int){
        val sharedPrefs = getSharedPreferences("SetariSafeAlert", MODE_PRIVATE)
        sharedPrefs.edit().putString("mesaj_programat",mesaj).apply()

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this,utils.ScheduledReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            this,100,intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val timpDeclansare = System.currentTimeMillis() + (minute * 60 * 1000)

        try{
            alarmManager.setExact(AlarmManager.RTC_WAKEUP,timpDeclansare,pendingIntent)
            Toast.makeText(this, "Mesajul se va trimite peste $minute minute", Toast.LENGTH_SHORT).show()
        }catch (e: SecurityException){
            alarmManager.set(AlarmManager.RTC_WAKEUP,timpDeclansare,pendingIntent)
            Toast.makeText(this, "Cronometrul a fost pornit", Toast.LENGTH_SHORT).show()
        }
    }
    private fun anuleazaAlarma(){
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this,utils.ScheduledReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,100,intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pendingIntent)
        Toast.makeText(this, "Cronometrul a fost anulat", Toast.LENGTH_SHORT).show()
    }
}