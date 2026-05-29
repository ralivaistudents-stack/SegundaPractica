package com.example.segundapractica.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val titulo = intent.getStringExtra("titulo") ?: "📅 Agenda Personal"
        val mensaje = intent.getStringExtra("mensaje") ?: "Tienes una actividad próximamente"
        val notifId = intent.getStringExtra("tarea_id")?.hashCode() ?: System.currentTimeMillis().toInt()
        NotificationHelper.mostrarNotificacion(context, titulo, mensaje, notifId)
    }
}
