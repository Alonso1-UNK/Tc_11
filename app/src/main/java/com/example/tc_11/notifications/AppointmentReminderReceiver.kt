package com.example.tc_11.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.tc_11.MainActivity
import com.example.tc_11.R

class AppointmentReminderReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SHOW_APPOINTMENT_REMINDER) return
        if (!context.canPostNotifications()) return

        ensureAppointmentChannel(context)

        val citaId = intent.getStringExtra(EXTRA_APPOINTMENT_ID).orEmpty()
        val petName = intent.getStringExtra(EXTRA_PET_NAME).orEmpty()
        val appointmentTime = intent.getStringExtra(EXTRA_APPOINTMENT_TIME).orEmpty()
        val reason = intent.getStringExtra(EXTRA_APPOINTMENT_REASON).orEmpty()
        val title = if (petName.isBlank()) "Recordatorio de cita" else "Cita de $petName"
        val content = buildContentText(appointmentTime, reason)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            citaId.toNotificationId(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, APPOINTMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        NotificationManagerCompat.from(context)
            .notify(citaId.toNotificationId(), notification)
    }
}

private const val APPOINTMENT_CHANNEL_ID = "appointment_reminders"
private const val APPOINTMENT_CHANNEL_NAME = "Recordatorios de citas"

private fun buildContentText(appointmentTime: String, reason: String): String {
    return buildString {
        append("Es la hora de la cita")
        if (appointmentTime.isNotBlank()) append(" ($appointmentTime)")
        if (reason.isNotBlank()) append(". Motivo: $reason")
    }
}

private fun ensureAppointmentChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val channel = NotificationChannel(
        APPOINTMENT_CHANNEL_ID,
        APPOINTMENT_CHANNEL_NAME,
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Notificaciones cuando llega la hora de una cita agendada."
    }

    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.createNotificationChannel(channel)
}

@SuppressLint("InlinedApi")
private fun Context.canPostNotifications(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}
