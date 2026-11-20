package com.valo.app.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.valo.app.data.SubscriptionDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.concurrent.TimeUnit

object ChargeReminderScheduler {
    const val CHANNEL_ID = "valo_charge_reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Avisos de cobro",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Te avisa X días antes de cada suscripción"
        }
        manager.createNotificationChannel(channel)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun schedule(context: Context, subscriptions: List<SubscriptionDto>, alertDaysBefore: Int) {
        ensureChannel(context)
        val wm = WorkManager.getInstance(context)
        val days = alertDaysBefore.coerceIn(0, 30)
        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()

        subscriptions
            .filter { it.status.equals("ACTIVE", true) || it.status.equals("TRIAL", true) || it.status.equals("PENDING_RENEWAL", true) }
            .forEach { sub ->
                val billing = parseDate(sub.nextBillingDate ?: return@forEach) ?: return@forEach
                val remindOn = billing.minusDays(days.toLong())
                val triggerAt = LocalDateTime.of(remindOn, LocalTime.of(9, 0))
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()
                var delay = triggerAt - now
                if (delay < 0 && billing >= LocalDate.now()) {
                    // Ya estamos en la ventana: avisar en ~1 minuto (demo / mismo día)
                    delay = 60_000L
                }
                if (delay < 0) return@forEach

                val workName = "valo_charge_${sub.id}_${sub.nextBillingDate}"
                val request = OneTimeWorkRequestBuilder<ChargeReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(
                        workDataOf(
                            ChargeReminderWorker.KEY_SUB_ID to sub.id,
                            ChargeReminderWorker.KEY_NAME to sub.name,
                            ChargeReminderWorker.KEY_PRICE to sub.price,
                            ChargeReminderWorker.KEY_DATE to sub.nextBillingDate,
                            ChargeReminderWorker.KEY_DAYS to days,
                        ),
                    )
                    .build()
                wm.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
            }
    }

    private fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value.take(10))
    } catch (_: DateTimeParseException) {
        null
    }
}
