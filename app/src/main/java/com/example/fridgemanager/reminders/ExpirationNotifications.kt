package com.example.fridgemanager.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.fridgemanager.MainActivity
import com.example.fridgemanager.R
import com.example.fridgemanager.food.ExpirationReminder
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.expirationReminder
import java.util.Calendar
import java.util.concurrent.TimeUnit

internal object ExpirationNotifications {
    const val CHANNEL_ID = "food_expiration"
    private const val JOB_ID = 28
    private const val NOTIFICATION_ID = 1
    private const val TAG_PREFIX = "expiration:"

    fun isEnabled(context: Context): Boolean {
        val allowed = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        val manager = context.getSystemService(NotificationManager::class.java)
        return allowed && manager.areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 26 ||
                manager.getNotificationChannel(CHANNEL_ID)?.importance != NotificationManager.IMPORTANCE_NONE)
    }

    fun start(context: Context) {
        val scheduler = context.getSystemService(JobScheduler::class.java)
        if (scheduler.getPendingJob(JOB_ID) != null) return
        val service = ComponentName(context, ExpirationReminderJob::class.java)
        scheduler.schedule(
            JobInfo.Builder(JOB_ID, service)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(TimeUnit.HOURS.toMillis(6))
                .setPersisted(true)
                .build()
        )
    }

    fun stop(context: Context) {
        context.getSystemService(JobScheduler::class.java).cancel(JOB_ID)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.activeNotifications.filter { it.tag?.startsWith(TAG_PREFIX) == true }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    fun show(context: Context, uid: String, foods: List<Food>, today: Calendar) {
        if (!isEnabled(context)) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val alerts = foods.mapNotNull { food -> expirationReminder(food, today)?.let { food to it } }
        val currentTags = alerts.mapTo(mutableSetOf()) { tag(uid, it.first.id) }
        manager.activeNotifications
            .filter { it.tag?.startsWith(TAG_PREFIX) == true && it.tag !in currentTags }
            .forEach { manager.cancel(it.tag, it.id) }

        // Solo se conservan los ID avisados hoy, para no repetirlos al volver a abrir la app.
        val preferences = context.getSharedPreferences("expiration_reminders", Context.MODE_PRIVATE)
        val day = "${today.get(Calendar.YEAR)}-${today.get(Calendar.DAY_OF_YEAR)}"
        val sent = if (preferences.getString("day:$uid", null) == day) {
            preferences.getStringSet("sent:$uid", emptySet()).orEmpty().toMutableSet()
        } else {
            mutableSetOf()
        }
        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        for ((food, reminder) in alerts) {
            if (!sent.add(food.id)) continue
            val message = when (reminder) {
                ExpirationReminder.TODAY -> R.string.reminder_expires_today
                ExpirationReminder.TOMORROW -> R.string.reminder_expires_tomorrow
                ExpirationReminder.IN_THREE_DAYS -> R.string.reminder_expires_in_three_days
            }
            manager.notify(
                tag(uid, food.id), NOTIFICATION_ID,
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_reminder)
                    .setContentTitle(context.getString(R.string.reminder_channel))
                    .setContentText(context.getString(message, food.name))
                    .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(message, food.name)))
                    .setContentIntent(openApp)
                    .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                    .setAutoCancel(true)
                    .build()
            )
        }
        preferences.edit().putString("day:$uid", day).putStringSet("sent:$uid", sent).apply()
    }

    private fun tag(uid: String, foodId: String) = "$TAG_PREFIX$uid:$foodId"
}
