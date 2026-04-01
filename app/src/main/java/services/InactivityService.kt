package services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.sosalert.R
import data.DbHelper
import ui.WarningActivity
import kotlin.math.sqrt


class InactivityService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometru: Sensor? = null
    private var ultimulTimpMiscare: Long = 0L
    private var timpInactivitate: Long = 0L

    private val handlerVerificare = Handler(Looper.getMainLooper())

    private var numarApasari = 0
    private var timpApasari = 0L
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_ON || intent?.action == Intent.ACTION_SCREEN_OFF) {
                val timpCurent = System.currentTimeMillis()
                if (timpCurent - timpApasari > 3000) {
                    numarApasari = 1
                    timpApasari = System.currentTimeMillis()
                } else {
                    numarApasari++
                }
                Log.d("InactivityService", "Numar apasari: $numarApasari")
                if (numarApasari >= 4) {
                    trimiteAlerta("Alerta Panica!Butonul de power a fost apasat!")
                    numarApasari = 0
                }
            }
        }
    }

    private val runnableVerificare = object : Runnable {
        override fun run() {
            verificaDacaInactiv()
            handlerVerificare.postDelayed(this, 6000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometru = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val sharedPref = getSharedPreferences("SetariSafeAlert", Context.MODE_PRIVATE)
        val minuteSetate = sharedPref.getInt("timp_inactivitate_minute", 15)

        timpInactivitate = minuteSetate * 60 * 1000L
        ultimulTimpMiscare = System.currentTimeMillis()
        val filtru = IntentFilter().apply{
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenReceiver, filtru)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        pornesteNotificare()

        accelerometru?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        handlerVerificare.postDelayed(runnableVerificare, 6000)

        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val acceleratie = sqrt((x * x + y * y + z * z).toDouble())

            if (acceleratie > 10.5) {
                ultimulTimpMiscare = System.currentTimeMillis()
            }
        }
    }

    private fun verificaDacaInactiv() {
        val timpTrecut = System.currentTimeMillis() - ultimulTimpMiscare

        if (timpTrecut >= timpInactivitate) {
            Log.d("InactivityService", "Utilizatorul este inactiv!")
            val intentWaring = Intent(this, WarningActivity::class.java)
            intentWaring.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intentWaring)

            ultimulTimpMiscare = System.currentTimeMillis()
        }
    }
    private fun trimiteAlerta(motiv: String){
        val dbHelper = DbHelper(this)
        val locationHelper = utils.LocationHelper(this)
        val smsHelper = utils.SmsHelper(this)
        val numereTelefon = dbHelper.obtineNumere()

        if(numereTelefon.isNotEmpty()){
            locationHelper.obtineLink { linkGPS ->
                val mesajLocatie = linkGPS?: "Locatia nu a putut fi determinata"
                smsHelper.trimiteSms(numereTelefon, mesajLocatie, motiv)
                Log.d("InactivityService","SMS trimis automat!")
            }
        }
    }
    private fun pornesteNotificare() {
        val channelID = "SafeAlert_Canal_Senzor"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                channelID,
                "Monitorizare Senzor",
                NotificationManager.IMPORTANCE_LOW
            )
            val notificareManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificareManager.createNotificationChannel(canal)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelID)
            .setContentTitle("SafeAlert activ")
            .setContentText("Senzorul de miscare este in fundal")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        try {
            unregisterReceiver(screenReceiver)
        }catch (e : Exception){
            e.printStackTrace()
        }
    }
}