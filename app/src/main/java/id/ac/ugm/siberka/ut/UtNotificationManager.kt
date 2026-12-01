package id.ac.ugm.siberka.ut

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.ac.ugm.siberka.MainActivity
import id.ac.ugm.siberka.R

/**
 * Mengelola notifikasi kontrol sesi Usability Testing (Android 13+ compliant).
 * Mengizinkan fasilitator menutup mode uji coba atau melewati misi langsung dari panel notifikasi.
 */
class UtNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "siberka_ut_control"
        const val NOTIFICATION_ID = 9101
        const val ACTION_END_SESSION = "id.ac.ugm.siberka.ut.ACTION_END_SESSION"
        const val ACTION_SKIP_MISSION = "id.ac.ugm.siberka.ut.ACTION_SKIP_MISSION"
    }

    private var onEndSession: (() -> Unit)? = null
    private var onSkipMission: (() -> Unit)? = null
    private var receiverRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_END_SESSION -> {
                    onEndSession?.invoke()
                    bringAppToFront()
                }
                ACTION_SKIP_MISSION -> {
                    onSkipMission?.invoke()
                    bringAppToFront()
                }
            }
        }
    }

    fun registerCallbacks(onEnd: () -> Unit, onSkip: () -> Unit) {
        onEndSession = onEnd
        onSkipMission = onSkip
        ensureChannel()
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(ACTION_END_SESSION)
                addAction(ACTION_SKIP_MISSION)
            }
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            receiverRegistered = true
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showOrUpdate(
        respondentId: String,
        iterationTag: String,
        statusLine: String,
        canSkipMission: Boolean,
    ) {
        if (!hasNotificationPermission()) return
        ensureChannel()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 100, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val endIntent = Intent(ACTION_END_SESSION).setPackage(context.packageName)
        val endPi = PendingIntent.getBroadcast(
            context, 101, endIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("UT Aktif: $respondentId ($iterationTag)")
            .setContentText(statusLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$statusLine\nTarik notifikasi untuk melewati misi atau mengakhiri sesi uji coba."))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(contentPi)

        if (canSkipMission) {
            val skipIntent = Intent(ACTION_SKIP_MISSION).setPackage(context.packageName)
            val skipPi = PendingIntent.getBroadcast(
                context, 102, skipIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, "Lewati Misi", skipPi)
        }
        builder.addAction(0, "Akhiri & Simpan", endPi)

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
            // Izin notifikasi dicabut saat runtime
        }
    }

    fun cancel() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    private fun bringAppToFront() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }
        runCatching { context.startActivity(intent) }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Kontrol Sesi Usability Testing",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Notifikasi senyap untuk keluar atau melewati misi selama Usability Testing berlangsung."
                    setShowBadge(false)
                    enableVibration(false)
                    setSound(null, null)
                }
                mgr.createNotificationChannel(ch)
            }
        }
    }
}
