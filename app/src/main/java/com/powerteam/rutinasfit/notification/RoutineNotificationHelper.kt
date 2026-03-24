package com.powerteam.rutinasfit.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.powerteam.rutinasfit.MainActivity
import com.powerteam.rutinasfit.R
import java.util.Calendar

/**
 * Helper para programar y disparar notificaciones diarias de entrenamiento.
 */
object RoutineNotificationHelper {

    private const val CHANNEL_ID = "rutina_channel"
    private const val CHANNEL_NAME = "Recordatorio de Rutina"
    private const val NOTIFICATION_ID = 1001
    private const val ALARM_REQUEST_CODE = 2001

    /* ── Crear canal (obligatorio Android 8+) ── */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones diarias para recordarte tu rutina de entrenamiento"
                enableVibration(true)
            }
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            mgr.createNotificationChannel(channel)
        }
    }

    /* ── Programar alarma diaria a la hora elegida ── */
    fun scheduleDailyReminder(context: Context, hour: Int = 7, minute: Int = 0) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RoutineAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            // Si la hora ya pasó hoy, programar para mañana
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Repetir cada día
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )

        // Guardar preferencia de que están activas
        context.getSharedPreferences("rutina_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("notifications_enabled", true)
            .putInt("notification_hour", hour)
            .putInt("notification_minute", minute)
            .apply()
    }

    /* ── Cancelar la alarma ── */
    fun cancelReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RoutineAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)

        context.getSharedPreferences("rutina_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("notifications_enabled", false)
            .apply()
    }

    /* ── Consultar si están activadas ── */
    fun areNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences("rutina_prefs", Context.MODE_PRIVATE)
            .getBoolean("notifications_enabled", false)
    }

    fun getSavedHour(context: Context): Int {
        return context.getSharedPreferences("rutina_prefs", Context.MODE_PRIVATE)
            .getInt("notification_hour", 7)
    }

    fun getSavedMinute(context: Context): Int {
        return context.getSharedPreferences("rutina_prefs", Context.MODE_PRIVATE)
            .getInt("notification_minute", 0)
    }

    /* ── Disparar la notificación ── */
    fun showNotification(context: Context) {
        createNotificationChannel(context)

        val dayName = getDayName()
        val (title, body) = getNotificationContent(dayName)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val tapPending = PendingIntent.getActivity(
            context, 0, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permiso POST_NOTIFICATIONS no concedido
        }
    }

    private fun getDayName(): String {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Lunes"
            Calendar.TUESDAY -> "Martes"
            Calendar.WEDNESDAY -> "Miércoles"
            Calendar.THURSDAY -> "Jueves"
            Calendar.FRIDAY -> "Viernes"
            Calendar.SATURDAY -> "Sábado"
            Calendar.SUNDAY -> "Domingo"
            else -> ""
        }
    }

    private fun getNotificationContent(day: String): Pair<String, String> {
        return when (day) {
            "Lunes" -> "💪 ¡Es día de Pecho y Tríceps!" to "Hoy toca entrenar pecho y tríceps. ¡Vamos a darle con todo! 🔥"
            "Martes" -> "🦵 ¡Es día de Piernas!" to "Hoy toca entrenar piernas y femorales. ¡No te saltes el leg day! 💥"
            "Miércoles" -> "💪 ¡Es día de Espalda y Bíceps!" to "Hoy toca entrenar espalda y bíceps. ¡A construir esa espalda ancha! 🏋️"
            "Jueves" -> "🏋️ ¡Pecho, Tríceps y Hombros!" to "Hoy toca pecho, tríceps y hombros. ¡Dale con fuerza! 💪"
            "Viernes" -> "🦵 ¡Piernas, Femorales y Aductores!" to "Hoy toca la rutina completa de piernas: 5 de cuádriceps, 3 de femoral y 1 de aductores. ¡Vamos! 🔥"
            "Sábado" -> "💪 ¡Bíceps, Tríceps y Abdominales!" to "Hoy toca brazos y abdomen. ¡Último empujón de la semana! 🏆"
            "Domingo" -> "🧘 Día de Descanso" to "Hoy es tu día de recuperación. Descansa bien para volver más fuerte mañana. 😌"
            else -> "🏋️ ¡Hora de entrenar!" to "Abre RutinasFit y empieza tu rutina del día."
        }
    }
}

/* ── BroadcastReceiver que recibe la alarma ── */
class RoutineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        RoutineNotificationHelper.showNotification(context)
    }
}

/* ── Receiver para reactivar alarmas después de reiniciar el dispositivo ── */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            if (RoutineNotificationHelper.areNotificationsEnabled(context)) {
                val hour = RoutineNotificationHelper.getSavedHour(context)
                val minute = RoutineNotificationHelper.getSavedMinute(context)
                RoutineNotificationHelper.scheduleDailyReminder(context, hour, minute)
            }
        }
    }
}
