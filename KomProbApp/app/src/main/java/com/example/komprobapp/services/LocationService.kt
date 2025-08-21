package com.example.komprobapp.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import com.example.komprobapp.MainActivity
import com.example.komprobapp.R
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.type.LatLng
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LocationService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var locationClient: LocationClient
    private val seenProblems = mutableSetOf<String>()

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        locationClient = LocationClient(
            applicationContext,
            LocationServices.getFusedLocationProviderClient(applicationContext)
        )
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when(intent?.action){
            START ->start(nearby = true)
            STOP -> stopSelf()

        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun start (
        nearby: Boolean = false
    ){
        val notification = createNotification(
            title = "Location tracking",
            text =  "Location tracking service has been started",
            iconResource = R.drawable.sahta,
            isOnGoing = true,
        )
        startForeground(1, notification)

        locationClient.getLocationUpdates(500L)
            .catch { e -> e.printStackTrace() }
            .onEach { location ->
                Log.d("Location", "${location.latitude} ${location.longitude}")
                if(nearby){
                    checkDistance(location.latitude, location.longitude)
                }

            }.launchIn(serviceScope)

    }

    private fun createNotification(
        title: String,
        text: String,
        @DrawableRes iconResource: Int,
        isOnGoing: Boolean = false,
        isAutoCancel: Boolean = false,
        problemId: String?=null
    ): android.app.Notification {
        val notificationChannelId = "LOCATION_SERVICE_CHANNEL"

        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if(problemId!=null)
            {
                putExtra("problemid", problemId)

            }

        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            problemId?.hashCode() ?: 0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, notificationChannelId)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(iconResource)
            .setContentIntent(pendingIntent)
            .setOngoing(isOnGoing)
            .setAutoCancel(isAutoCancel)
            .build()
    }



    private fun createNotificationChannel() {
        val notificationChannelId = "LOCATION_SERVICE_CHANNEL"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                notificationChannelId,
                "Lokacija",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Your location is being tracked"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun checkDistance(latitude: Double, longitude: Double) {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Log.w("LocationService", "checkDistance: nema ulogovanog korisnika, preskačem proveru")
            return
        }
        val currentUid = currentUser.uid

        serviceScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                val querySnapshot = db.collection("problems")
                    .whereEqualTo("solved", false)
                    .get()
                    .await()

                for (document in querySnapshot.documents) {
                    val problemUid = document.getString("uid") ?: continue

                    if (problemUid == currentUid) continue

                    val location = document.getGeoPoint("location")
                    if (location != null) {
                        val distance = calculateDistance(
                            latitude,
                            longitude,
                            location.latitude,
                            location.longitude
                        )
                        if (distance <= 100 && !seenProblems.contains(document.id)) {
                            sendCloseProblemNotification(document.id,document.getString("title")?:"Local Issue Detected",document.getString("category")?:"Check out a nearby report. Say thanks if it's useful to you.")
                            seenProblems.add(document.id)
                            Log.d("CHECK", document.toString())
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("LocationService", "Error fetching problems", e)
            }
        }
    }
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371000.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }

    private fun sendCloseProblemNotification(problemId: String, title:String,category: String) {

        val notification = createNotification(
            title = title,
            text = category,
            iconResource = R.drawable.sahta,
            isAutoCancel = true,
            problemId = problemId
        )
        val uniqueId = (problemId.hashCode() and 0x7fffffff)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(uniqueId, notification)
    }

    companion object {

        const val STOP = "ACTION_STOP"
        const val START = "ACTION_CHECK"


    }
}



