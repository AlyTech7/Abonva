package com.abonva.app.notify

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
import com.abonva.app.data.SubscriptionDto
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.concurrent.TimeUnit

object ChargeReminderScheduler {
    const val CHANNEL_ID = "abonva_charge_reminders"
    private const val PREFS = "abonva_reminders"
    private const val KEY_SNAPSHOT = "snapshot_json"
    private const val KEY_DAYS = "alert_days"
    private const val KEY_NOTIFIED_PREFIX = "notified_"

    fun workName(subscriptionId: Long): String = "abonva_charge_$subscriptionId"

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

    fun cancel(context: Context, subscriptionId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(subscriptionId))
    }

    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val snapshot = prefs.getString(KEY_SNAPSHOT, null)
        if (snapshot != null) {
            val array = JSONArray(snapshot)
            for (i in 0 until array.length()) {
                val id = array.getJSONObject(i).optLong("id", -1L)
                if (id > 0) cancel(context, id)
            }
        }
        WorkManager.getInstance(context).cancelAllWorkByTag("abonva_charge")
        prefs.edit().clear().apply()
    }

    fun markNotified(context: Context, subscriptionId: Long, billingDate: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTIFIED_PREFIX + subscriptionId, billingDate.take(10))
            .apply()
    }

    fun lastNotifiedDate(context: Context, subscriptionId: Long): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_NOTIFIED_PREFIX + subscriptionId, null)

    fun schedule(context: Context, subscriptions: List<SubscriptionDto>, alertDaysBefore: Int) {
        ensureChannel(context)
        val wm = WorkManager.getInstance(context)
        val days = alertDaysBefore.coerceIn(0, 30)
        persistSnapshot(context, subscriptions, days)

        subscriptions.forEach { sub ->
            val billable = sub.status.equals("ACTIVE", true)
                || sub.status.equals("TRIAL", true)
                || sub.status.equals("PENDING_RENEWAL", true)
            if (!billable) {
                cancel(context, sub.id)
                return@forEach
            }
            enqueueOrSkip(wm, context, sub, days)
        }
    }

    fun rescheduleFromSnapshot(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SNAPSHOT, null) ?: return
        val days = prefs.getInt(KEY_DAYS, 3)
        val array = JSONArray(json)
        val subs = buildList {
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                add(
                    SubscriptionDto(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        price = o.getDouble("price"),
                        nextBillingDate = o.optString("nextBillingDate").ifBlank { null },
                        status = o.getString("status"),
                    ),
                )
            }
        }
        schedule(context, subs, days)
    }

    private fun enqueueOrSkip(
        wm: WorkManager,
        context: Context,
        sub: SubscriptionDto,
        days: Int,
    ) {
        val billingDateRaw = sub.nextBillingDate ?: run {
            cancel(context, sub.id)
            return
        }
        val billing = parseDate(billingDateRaw) ?: run {
            cancel(context, sub.id)
            return
        }

        val alreadyNotified = lastNotifiedDate(context, sub.id) == billingDateRaw.take(10)

        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        val remindOn = billing.minusDays(days.toLong())
        val triggerAt = LocalDateTime.of(remindOn, LocalTime.of(9, 0))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
        var delay = triggerAt - now
        if (delay < 0 && billing >= LocalDate.now()) {
            if (alreadyNotified) {
                cancel(context, sub.id)
                return
            }
            delay = 60_000L
        }
        if (delay < 0) {
            cancel(context, sub.id)
            return
        }

        val request = OneTimeWorkRequestBuilder<ChargeReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag("abonva_charge")
            .setInputData(
                workDataOf(
                    ChargeReminderWorker.KEY_SUB_ID to sub.id,
                    ChargeReminderWorker.KEY_NAME to sub.name,
                    ChargeReminderWorker.KEY_PRICE to sub.price,
                    ChargeReminderWorker.KEY_DATE to billingDateRaw,
                    ChargeReminderWorker.KEY_DAYS to days,
                ),
            )
            .build()
        wm.enqueueUniqueWork(workName(sub.id), ExistingWorkPolicy.REPLACE, request)
    }

    private fun persistSnapshot(context: Context, subscriptions: List<SubscriptionDto>, days: Int) {
        val array = JSONArray()
        subscriptions.forEach { sub ->
            array.put(
                JSONObject()
                    .put("id", sub.id)
                    .put("name", sub.name)
                    .put("price", sub.price)
                    .put("nextBillingDate", sub.nextBillingDate)
                    .put("status", sub.status),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SNAPSHOT, array.toString())
            .putInt(KEY_DAYS, days)
            .apply()
    }

    private fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value.take(10))
    } catch (_: DateTimeParseException) {
        null
    }
}
