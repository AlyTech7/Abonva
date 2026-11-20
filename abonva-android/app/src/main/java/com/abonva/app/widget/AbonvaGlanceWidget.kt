package com.abonva.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.abonva.app.R
import com.abonva.app.SessionStore
import org.json.JSONObject
import java.util.Locale

/**
 * Widget del próximo cobro + total mensual.
 * Lee un snapshot escrito por MainActivity en SharedPreferences.
 */
class AbonvaGlanceWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> update(context, manager, id) }
    }

    companion object {
        private const val PREFS = "abonva_widget"
        private const val KEY_SNAPSHOT = "snapshot"

        fun saveSnapshot(context: Context, nextName: String?, nextAmount: Double?, monthly: Double) {
            val json = JSONObject()
                .put("nextName", nextName)
                .put("nextAmount", nextAmount)
                .put("monthly", monthly)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SNAPSHOT, json.toString())
                .apply()
            val mgr = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, AbonvaGlanceWidget::class.java)
            mgr.getAppWidgetIds(component).forEach { update(context, mgr, it) }
        }

        fun clear(context: Context) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_abonva)
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_SNAPSHOT, null)
            if (raw == null || SessionStore.token(context) == null) {
                views.setTextViewText(R.id.widgetNextName, context.getString(R.string.widget_empty))
                views.setTextViewText(R.id.widgetNextAmount, "—")
                views.setTextViewText(R.id.widgetMonthly, "—")
            } else {
                val o = JSONObject(raw)
                val name = o.optString("nextName").ifBlank { context.getString(R.string.widget_empty) }
                val amount = if (o.isNull("nextAmount")) null else o.optDouble("nextAmount")
                val monthly = o.optDouble("monthly", 0.0)
                views.setTextViewText(R.id.widgetNextName, name)
                views.setTextViewText(
                    R.id.widgetNextAmount,
                    amount?.let { String.format(Locale.US, "%.2f €", it) } ?: "—",
                )
                views.setTextViewText(
                    R.id.widgetMonthly,
                    String.format(Locale.US, "%.2f €", monthly),
                )
            }
            manager.updateAppWidget(id, views)
        }
    }
}
