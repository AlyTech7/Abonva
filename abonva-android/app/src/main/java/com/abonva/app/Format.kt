package com.abonva.app

import android.content.Context
import java.util.Locale

fun formatEuro(value: Double): String =
    String.format(Locale.GERMANY, "%.2f €", value)

fun formatEuro(context: Context, value: Double): String =
    if (SessionStore.hideAmounts(context)) "••• €" else formatEuro(value)

fun severityEs(raw: String): String = when (raw.uppercase(Locale.ROOT)) {
    "CRITICAL" -> "Crítica"
    "HIGH" -> "Alta"
    "MEDIUM" -> "Media"
    "LOW" -> "Baja"
    "INFO" -> "Info"
    else -> raw
}

fun statusEs(raw: String): String = when (raw.uppercase(Locale.ROOT)) {
    "SAFE" -> "Seguro"
    "TIGHT" -> "Ajustado"
    "DANGER" -> "Peligro"
    else -> raw
}

fun statusLabel(raw: String): String = when (raw.uppercase(Locale.ROOT)) {
    "ACTIVE" -> "Activa"
    "PAUSED" -> "Pausada"
    "CANCELLED", "CANCELED" -> "Cancelada"
    "TRIAL" -> "Prueba"
    else -> raw
}
