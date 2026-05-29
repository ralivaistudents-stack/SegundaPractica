package com.example.segundapractica.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.segundapractica.MainActivity

object NotificationHelper {

    const val CHANNEL_ID = "agenda_personal_channel"
    const val CHANNEL_NAME = "Agenda Personal"
    const val CHANNEL_DESC = "Notificaciones de actividades programadas"

    fun crearCanalNotificacion(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableLights(true)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    fun mostrarNotificacion(
        context: Context,
        titulo: String,
        mensaje: String,
        notifId: Int = System.currentTimeMillis().toInt()
    ) {
        crearCanalNotificacion(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notifId, notificacion)
    }

    fun programarNotificacionesActividad(
        context: Context,
        tareaId: String,
        tituloTarea: String,
        fechaHoraMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intervalos = mapOf(
            "1_DIA"  to (24 * 60 * 60 * 1000L),
            "1_HORA" to (60 * 60 * 1000L),
            "30_MIN" to (30 * 60 * 1000L),
            "10_MIN" to (10 * 60 * 1000L)
        )
        val mensajes = mapOf(
            "1_DIA"  to "Tienes una actividad mañana: $tituloTarea",
            "1_HORA" to "En 1 hora: $tituloTarea",
            "30_MIN" to "En 30 minutos: $tituloTarea",
            "10_MIN" to "¡En 10 minutos!: $tituloTarea"
        )

        intervalos.forEach { (clave, intervalo) ->
            val tiempoNotif = fechaHoraMillis - intervalo
            if (tiempoNotif > System.currentTimeMillis()) {
                val intent = Intent(context, AlarmReceiver::class.java).apply {
                    action = "com.example.segundapractica.ALARM_ACTION"
                    putExtra("titulo", "📅 Recordatorio")
                    putExtra("mensaje", mensajes[clave] ?: "Recordatorio de actividad")
                    putExtra("tarea_id", tareaId)
                    putExtra("clave", clave)
                }
                val requestCode = "${tareaId}_${clave}".hashCode()
                val pendingIntent = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, tiempoNotif, pendingIntent)
                        } else {
                            alarmManager.set(AlarmManager.RTC_WAKEUP, tiempoNotif, pendingIntent)
                        }
                    } else {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, tiempoNotif, pendingIntent)
                    }
                } catch (e: SecurityException) {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, tiempoNotif, pendingIntent)
                }
            }
        }
    }

    fun cancelarNotificacionesActividad(context: Context, tareaId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf("1_DIA", "1_HORA", "30_MIN", "10_MIN").forEach { clave ->
            val intent = Intent(context, AlarmReceiver::class.java)
            val requestCode = "${tareaId}_${clave}".hashCode()
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }
}
