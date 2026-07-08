package com.example.tc_11.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.tc_11.data.Cita
import com.example.tc_11.data.EstadoCita
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

class AppointmentNotificationScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(cita: Cita): Boolean {
        if (cita.id.isBlank() || cita.estado != EstadoCita.PROGRAMADA.valor) return false

        val triggerAtMillis = cita.fechaHora.toAppointmentMillis() ?: return false
        if (triggerAtMillis <= System.currentTimeMillis()) return false

        return runCatching {
            alarmManager.scheduleReminder(triggerAtMillis, pendingIntentFor(cita))
            true
        }.getOrDefault(false)
    }

    fun scheduleAll(citas: List<Cita>) {
        citas.forEach { cita -> schedule(cita) }
    }

    fun cancel(citaId: String) {
        if (citaId.isBlank()) return

        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            citaId.toNotificationId(),
            baseIntent(),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        runCatching {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun AlarmManager.scheduleReminder(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || canScheduleExactAlarms()) {
            runCatching {
                setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }.onFailure {
                setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } else {
            setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun pendingIntentFor(cita: Cita): PendingIntent {
        val intent = baseIntent().apply {
            putExtra(EXTRA_APPOINTMENT_ID, cita.id)
            putExtra(EXTRA_PET_NAME, cita.nombreMascota)
            putExtra(EXTRA_APPOINTMENT_TIME, cita.fechaHora)
            putExtra(EXTRA_APPOINTMENT_REASON, cita.motivo)
        }

        return PendingIntent.getBroadcast(
            appContext,
            cita.id.toNotificationId(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun baseIntent(): Intent {
        return Intent(appContext, AppointmentReminderReceiver::class.java).apply {
            action = ACTION_SHOW_APPOINTMENT_REMINDER
        }
    }
}

internal const val ACTION_SHOW_APPOINTMENT_REMINDER =
    "com.example.tc_11.action.SHOW_APPOINTMENT_REMINDER"
internal const val EXTRA_APPOINTMENT_ID = "extra_appointment_id"
internal const val EXTRA_PET_NAME = "extra_pet_name"
internal const val EXTRA_APPOINTMENT_TIME = "extra_appointment_time"
internal const val EXTRA_APPOINTMENT_REASON = "extra_appointment_reason"

internal fun String.toNotificationId(): Int {
    val hash = hashCode()
    return if (hash == Int.MIN_VALUE) 0 else abs(hash)
}

private fun String.toAppointmentMillis(): Long? {
    val parser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).apply {
        isLenient = false
    }

    return try {
        parser.parse(this)?.time
    } catch (_: ParseException) {
        null
    }
}
