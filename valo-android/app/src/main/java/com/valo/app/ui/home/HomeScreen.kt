package com.valo.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valo.app.data.ActivityDto
import com.valo.app.data.AiRecommendDto
import com.valo.app.data.AlertDto
import com.valo.app.data.AnomalyDto
import com.valo.app.data.CalendarDto
import com.valo.app.data.CategoryShareDto
import com.valo.app.data.ChatRequest
import com.valo.app.data.CrisisPlanDto
import com.valo.app.data.DashboardDto
import com.valo.app.data.BenchmarkDto
import com.valo.app.data.DigestDto
import com.valo.app.data.HealthBreakdownDto
import com.valo.app.data.InsightsDto
import com.valo.app.data.NetworkModule
import com.valo.app.data.RemindersDto
import com.valo.app.data.RenewalsDto
import com.valo.app.data.RunwayDto
import com.valo.app.data.SavingsGoalDto
import com.valo.app.data.SpaceDto
import com.valo.app.data.TemplateDto
import com.valo.app.data.WatchlistDto
import com.valo.app.ui.theme.ValoBg
import com.valo.app.ui.theme.ValoDanger
import com.valo.app.ui.theme.ValoDim
import com.valo.app.ui.theme.ValoInfo
import com.valo.app.ui.theme.ValoLine
import com.valo.app.ui.theme.ValoSignal
import com.valo.app.ui.theme.ValoSurface
import com.valo.app.ui.theme.ValoText
import com.valo.app.ui.theme.ValoWarn
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun HomeScreen(token: String, displayName: String, onLogout: () -> Unit) {
    var dashboard by remember { mutableStateOf<DashboardDto?>(null) }
    var ai by remember { mutableStateOf<AiRecommendDto?>(null) }
    var anomalies by remember { mutableStateOf<List<AnomalyDto>>(emptyList()) }
    var alerts by remember { mutableStateOf<List<AlertDto>>(emptyList()) }
    var spaces by remember { mutableStateOf<List<SpaceDto>>(emptyList()) }
    var activity by remember { mutableStateOf<List<ActivityDto>>(emptyList()) }
    var insights by remember { mutableStateOf<InsightsDto?>(null) }
    var calendar by remember { mutableStateOf<CalendarDto?>(null) }
    var health by remember { mutableStateOf<HealthBreakdownDto?>(null) }
    var renewals by remember { mutableStateOf<RenewalsDto?>(null) }
    var categoryShare by remember { mutableStateOf<CategoryShareDto?>(null) }
    var reminders by remember { mutableStateOf<RemindersDto?>(null) }
    var digest by remember { mutableStateOf<DigestDto?>(null) }
    var watchlist by remember { mutableStateOf<WatchlistDto?>(null) }
    var savingsGoal by remember { mutableStateOf<SavingsGoalDto?>(null) }
    var runway by remember { mutableStateOf<RunwayDto?>(null) }
    var benchmark by remember { mutableStateOf<BenchmarkDto?>(null) }
    var templates by remember { mutableStateOf<List<TemplateDto>>(emptyList()) }
    var crisis by remember { mutableStateOf<CrisisPlanDto?>(null) }
    var chatInput by remember { mutableStateOf("¿cuánto gasto este mes?") }
    var chatReply by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(token) {
        try {
            dashboard = NetworkModule.api.dashboard(token)
            anomalies = NetworkModule.api.anomalies(token)
            alerts = NetworkModule.api.alerts(token)
            spaces = NetworkModule.api.spaces(token)
            activity = NetworkModule.api.activity(token)
            insights = NetworkModule.api.insights(token)
            calendar = NetworkModule.api.calendar(token)
            health = NetworkModule.api.healthBreakdown(token)
            renewals = NetworkModule.api.renewals(token)
            categoryShare = NetworkModule.api.categoryShare(token)
            reminders = NetworkModule.api.reminders(token)
            digest = NetworkModule.api.digest(token)
            watchlist = NetworkModule.api.watchlist(token)
            savingsGoal = NetworkModule.api.savingsGoal(token)
            runway = NetworkModule.api.runway(token)
            benchmark = NetworkModule.api.benchmark(token)
            templates = NetworkModule.api.templates(token)
        } catch (e: Exception) {
            error = e.message
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ValoBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("VALO", color = ValoSignal, fontSize = 18.sp)
            TextButton(onClick = onLogout) { Text("Salir", color = ValoDim) }
        }
        Text("Hola, $displayName", color = ValoDim)
        if (error != null) Text(error!!, color = ValoDanger)

        dashboard?.let { d ->
            Text("Gasto este mes", color = ValoDim)
            Text(
                text = String.format(Locale.GERMANY, "%.2f €", d.monthlySpend),
                color = ValoText,
                fontSize = 42.sp,
                fontFamily = FontFamily.Monospace,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(ValoSignal.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${d.healthScore}", color = ValoSignal, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text("Health score", color = ValoText)
                    Text("Presupuesto ${d.budgetUsagePercent}%", color = ValoDim)
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(ValoLine),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(d.budgetUsagePercent.coerceAtMost(100) / 100f)
                        .height(10.dp)
                        .background(if (d.budgetUsagePercent > 90) ValoDanger else ValoSignal),
                )
            }

            if (alerts.isNotEmpty()) {
                Text("Alertas", color = ValoText, fontSize = 18.sp)
                alerts.take(4).forEach { a ->
                    InfoCard(
                        title = a.name,
                        body = a.message,
                        accent = if (a.severity == "CRITICAL" || a.severity == "HIGH") ValoDanger else ValoWarn,
                    )
                }
            }

            Text("Próximos cobros", color = ValoText, fontSize = 18.sp)
            d.upcoming.take(5).forEach { u ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ValoSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(u.name, color = ValoText)
                        Text("${u.categoryName} · ${u.daysUntil}d", color = ValoDim, fontSize = 12.sp)
                    }
                    Text(
                        String.format(Locale.GERMANY, "%.2f €", u.price),
                        color = ValoText,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            runway?.let {
                Text("Runway", color = ValoText, fontSize = 18.sp)
                InfoCard(
                    title = "${it.daysLeft}d · ${it.status}",
                    body = it.tip,
                    accent = if (it.status == "SAFE") ValoSignal else ValoWarn,
                )
            }

            benchmark?.let {
                Text("Benchmark", color = ValoText, fontSize = 18.sp)
                InfoCard(
                    title = "${it.verdict} · ${it.percentVsPeer}%",
                    body = it.tip,
                    accent = ValoInfo,
                )
            }

            digest?.let {
                Text("Digest", color = ValoText, fontSize = 18.sp)
                InfoCard(title = it.headline, body = it.action, accent = ValoSignal)
            }

            if (templates.isNotEmpty()) {
                Text("Plantillas", color = ValoText, fontSize = 18.sp)
                templates.take(4).forEach { t ->
                    InfoCard(
                        title = t.name,
                        body = String.format(Locale.GERMANY, "%s · %.2f € · %s", t.categoryName, t.price, t.blurb),
                        accent = ValoDim,
                    )
                }
            }

            savingsGoal?.let {
                Text("Meta de ahorro", color = ValoText, fontSize = 18.sp)
                InfoCard(
                    title = "${it.percent}% · ${if (it.onTrack) "en meta" else "fuera"}",
                    body = it.tip,
                    accent = if (it.onTrack) ValoSignal else ValoWarn,
                )
            }

            health?.let {
                Text("Salud", color = ValoText, fontSize = 18.sp)
                InfoCard(title = "Score ${it.score}", body = it.tip, accent = ValoSignal)
                it.factors.take(3).forEach { f ->
                    InfoCard(title = "${f.label} (${f.impact})", body = f.detail, accent = ValoWarn)
                }
            }

            calendar?.let { cal ->
                Text("Calendario ${cal.month}", color = ValoText, fontSize = 18.sp)
                cal.days.take(5).forEach { day ->
                    InfoCard(
                        title = day.date,
                        body = day.events.joinToString { it.name } + " · " +
                            String.format(Locale.GERMANY, "%.2f €", day.total),
                        accent = ValoInfo,
                    )
                }
            }

            renewals?.let {
                Text("Renovaciones", color = ValoText, fontSize = 18.sp)
                InfoCard(
                    title = String.format(Locale.GERMANY, "%.2f € / %dd", it.totalOutflow, it.horizonDays),
                    body = it.tip,
                    accent = ValoSignal,
                )
            }

            categoryShare?.let { share ->
                Text("Categorías", color = ValoText, fontSize = 18.sp)
                share.categories.take(4).forEach { c ->
                    InfoCard(
                        title = "${c.category} · ${c.percent}%",
                        body = String.format(Locale.GERMANY, "%.2f €/mes · %d items", c.amount, c.count),
                        accent = ValoInfo,
                    )
                }
            }

            reminders?.takeIf { it.items.isNotEmpty() }?.let { rem ->
                Text("Recordatorios", color = ValoText, fontSize = 18.sp)
                InfoCard(title = "Resumen", body = rem.summary, accent = ValoWarn)
                rem.items.take(4).forEach { r ->
                    InfoCard(title = "${r.name} · ${r.severity}", body = r.message, accent = ValoDanger)
                }
            }

            watchlist?.let { wl ->
                Text("Watchlist", color = ValoText, fontSize = 18.sp)
                InfoCard(
                    title = String.format(Locale.GERMANY, "Potencial %.2f €/mes", wl.potentialMonthlySaving),
                    body = wl.summary,
                    accent = ValoSignal,
                )
                wl.items.take(4).forEach { w ->
                    InfoCard(
                        title = "${w.name} · ${w.cancelScore}",
                        body = "${w.recommendation} · ${w.reason}",
                        accent = ValoWarn,
                    )
                }
            }

            insights?.let {
                Text("Insights", color = ValoText, fontSize = 18.sp)
                InfoCard(title = "Oportunidad anual", body = it.summary, accent = ValoSignal)
            }

            if (spaces.isNotEmpty()) {
                Text("Espacios", color = ValoText, fontSize = 18.sp)
                spaces.forEach { sp ->
                    InfoCard(
                        title = "${sp.name} · ${sp.kind}",
                        body = "${sp.members.size} miembros · ${String.format(Locale.GERMANY, "%.2f €/mes", sp.sharedMonthlyEstimate)}",
                        accent = ValoInfo,
                    )
                }
            }

            if (activity.isNotEmpty()) {
                Text("Actividad", color = ValoText, fontSize = 18.sp)
                activity.take(4).forEach { ev ->
                    InfoCard(title = ev.type, body = ev.message, accent = ValoDim)
                }
            }

            if (anomalies.isNotEmpty()) {
                Text("Anomalías", color = ValoText, fontSize = 18.sp)
                anomalies.take(4).forEach { a ->
                    InfoCard(title = a.label, body = a.message, accent = ValoWarn)
                }
            }

            Text("Copiloto", color = ValoText, fontSize = 18.sp)
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ValoText,
                    unfocusedTextColor = ValoText,
                    focusedBorderColor = ValoInfo,
                    unfocusedBorderColor = ValoLine,
                    focusedContainerColor = ValoSurface,
                    unfocusedContainerColor = ValoSurface,
                ),
            )
            Button(
                onClick = {
                    scope.launch {
                        try {
                            chatReply = NetworkModule.api.chat(token, ChatRequest(chatInput)).reply
                        } catch (e: Exception) {
                            error = e.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ValoInfo, contentColor = ValoBg),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Preguntar a Valo")
            }
            chatReply?.let { InfoCard(title = "Respuesta", body = it, accent = ValoInfo) }

            Button(
                onClick = {
                    scope.launch {
                        try {
                            ai = NetworkModule.api.recommendCuts(token)
                        } catch (e: Exception) {
                            error = e.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ValoSignal, contentColor = ValoBg),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("¿Qué puedo cortar?")
            }

            Button(
                onClick = {
                    scope.launch {
                        try {
                            crisis = NetworkModule.api.crisisPlan(token)
                        } catch (e: Exception) {
                            error = e.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ValoDanger, contentColor = ValoText),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Modo crisis")
            }

            ai?.let { rec ->
                Text(rec.summary, color = ValoDim)
                rec.cuts.forEach { cut ->
                    InfoCard(
                        title = cut.name,
                        body = cut.reason + " · " + String.format(Locale.GERMANY, "%.2f €/mes", cut.monthlySaving),
                        accent = ValoSignal,
                    )
                }
            }

            crisis?.let { plan ->
                Text(plan.summary, color = ValoDim)
                Text(
                    String.format(Locale.GERMANY, "Ahorro %.2f € → %.2f €/mes", plan.totalSaving, plan.afterMonthly),
                    color = ValoSignal,
                    fontFamily = FontFamily.Monospace,
                )
                plan.steps.forEach { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoCard(
                            title = "${step.name} · ${step.action}",
                            body = step.reason,
                            accent = ValoDanger,
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        NetworkModule.api.pause(token, step.subscriptionId)
                                        dashboard = NetworkModule.api.dashboard(token)
                                        anomalies = NetworkModule.api.anomalies(token)
                                    } catch (e: Exception) {
                                        error = e.message
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ValoWarn, contentColor = ValoBg),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Pausar ${step.name}")
                        }
                    }
                }
            }
        } ?: Text("Cargando radar…", color = ValoDim)

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String, accent: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ValoSurface)
            .padding(12.dp),
    ) {
        Text(title, color = accent)
        Spacer(Modifier.height(4.dp))
        Text(body, color = ValoDim, fontSize = 13.sp)
    }
}
