package com.medremind.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object ReminderScheduler {
    fun scheduleAlarm(context: Context, obatId: String, namaObat: String, triggerTimeMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("TITLE", "Waktunya Minum Obat!")
            putExtra("MESSAGE", "Sudah waktunya minum $namaObat. Jangan lupa konfirmasi dan ambil foto bukti.")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            obatId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
        }
    }

    fun scheduleAppointmentReminder(context: Context, appointmentId: String, tanggalKontrol: Long, lokasi: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        // H-3 (3 days before) & H-1 (1 day before)
        val h3Time = tanggalKontrol - (3L * 24 * 60 * 60 * 1000)
        val h1Time = tanggalKontrol - (1L * 24 * 60 * 60 * 1000)
        val currentTime = System.currentTimeMillis()

        if (h3Time > currentTime) {
            val intentH3 = Intent(context, ReminderReceiver::class.java).apply {
                putExtra("TITLE", "Pengingat Jadwal Kontrol (H-3)")
                putExtra("MESSAGE", "Jadwal kontrol Anda ke $lokasi tinggal 3 hari lagi.")
            }
            val pendingH3 = PendingIntent.getBroadcast(
                context,
                (appointmentId + "_h3").hashCode(),
                intentH3,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, h3Time, pendingH3)
            } catch (e: Exception) {}
        }

        if (h1Time > currentTime) {
            val intentH1 = Intent(context, ReminderReceiver::class.java).apply {
                putExtra("TITLE", "Pengingat Jadwal Kontrol (H-1)")
                putExtra("MESSAGE", "Jadwal kontrol Anda ke $lokasi besok! Mohon persiapkan diri.")
            }
            val pendingH1 = PendingIntent.getBroadcast(
                context,
                (appointmentId + "_h1").hashCode(),
                intentH1,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, h1Time, pendingH1)
            } catch (e: Exception) {}
        }
    }
}
