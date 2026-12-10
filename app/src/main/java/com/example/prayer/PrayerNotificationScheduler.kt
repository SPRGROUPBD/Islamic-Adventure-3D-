package com.example.prayer

import android.app.AlarmManager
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
import com.example.R
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class PrayerReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Prayer"
        val city = intent.getStringExtra("city_name") ?: ""
        PrayerNotificationScheduler.ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notification = NotificationCompat.Builder(context, PrayerNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$prayerName Time")
            .setContentText(if (city.isNotBlank()) "Time for $prayerName prayer in $city" else "Time for $prayerName prayer")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(prayerName.hashCode(), notification)
    }
}

object PrayerNotificationScheduler {
    const val CHANNEL_ID = "prayer_reminders_channel"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Prayer Time Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily Salah and Adhan reminders"
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyReminders(
        context: Context,
        times: DailyPrayerTimes,
        cityLabel: String,
        enabled: Boolean
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val entries = listOf(
            "Fajr" to times.fajr,
            "Dhuhr" to times.dhuhr,
            "Asr" to times.asr,
            "Maghrib" to times.maghrib,
            "Isha" to times.isha
        )

        entries.forEachIndexed { idx, (name, time) ->
            val intent = Intent(context, PrayerReminderReceiver::class.java).apply {
                putExtra("prayer_name", name)
                putExtra("city_name", cityLabel)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (!enabled) {
                alarmManager.cancel(pi)
            } else {
                val triggerAt = nextTriggerMillis(time)
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    AlarmManager.INTERVAL_DAY,
                    pi
                )
            }
        }
    }

    private fun nextTriggerMillis(time: LocalTime): Long {
        val zone = ZoneId.systemDefault()
        var target = ZonedDateTime.now(zone).withHour(time.hour).withMinute(time.minute).withSecond(0)
        if (target.isBefore(ZonedDateTime.now(zone))) {
            target = target.plusDays(1)
        }
        return target.toInstant().toEpochMilli()
    }
}
