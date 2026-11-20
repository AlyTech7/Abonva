package com.abonva.app.notify

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.abonva.app.MainActivity
import com.abonva.app.R

class ChargeReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val name = inputData.getString(KEY_NAME) ?: return Result.failure()
        val price = inputData.getDouble(KEY_PRICE, 0.0)
        val date = inputData.getString(KEY_DATE) ?: ""
        val days = inputData.getInt(KEY_DAYS, 3)
        val subId = inputData.getLong(KEY_SUB_ID, 0L).toInt()

        ChargeReminderScheduler.ensureChannel(applicationContext)
        if (!ChargeReminderScheduler.canPostNotifications(applicationContext)) {
            return Result.success()
        }

        val open = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("tab", "radar")
        }
        val pending = PendingIntent.getActivity(
            applicationContext,
            subId,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (days <= 0) "Cobro hoy: $name" else "En $days días: $name"
        val body = String.format("Te cobrarán %.2f € el %s. Abre Abonva para pausar o confirmar.", price, date)

        val notification = NotificationCompat.Builder(applicationContext, ChargeReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_abonva_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(2000 + subId, notification)
        if (date.isNotBlank()) {
            ChargeReminderScheduler.markNotified(applicationContext, subId.toLong(), date)
        }
        return Result.success()
    }

    companion object {
        const val KEY_SUB_ID = "sub_id"
        const val KEY_NAME = "name"
        const val KEY_PRICE = "price"
        const val KEY_DATE = "date"
        const val KEY_DAYS = "days"
    }
}
