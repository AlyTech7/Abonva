package com.valo.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valo.app.data.ActivityDto
import com.valo.app.data.AiRecommendDto
import com.valo.app.data.AlertDto
import com.valo.app.data.AnomalyDto
import com.valo.app.data.BenchmarkDto
import com.valo.app.data.CalendarDto
import com.valo.app.data.CategoryShareDto
import com.valo.app.data.ChatRequest
import com.valo.app.data.CrisisPlanDto
import com.valo.app.data.DashboardDto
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
import com.valo.app.data.UpcomingDto
import com.valo.app.data.WatchlistDto
import com.valo.app.ui.theme.ValoBg
import com.valo.app.ui.theme.ValoBgDeep
import com.valo.app.ui.theme.ValoChampagne
import com.valo.app.ui.theme.ValoDanger
import com.valo.app.ui.theme.ValoDim
import com.valo.app.ui.theme.ValoInfo
import com.valo.app.ui.theme.ValoLine
import com.valo.app.ui.theme.ValoMonoFont
import com.valo.app.ui.theme.ValoRail
import com.valo.app.ui.theme.ValoSignal
import com.valo.app.ui.theme.ValoSurface
import com.valo.app.ui.theme.ValoText
import com.valo.app.ui.theme.ValoUiFont
import com.valo.app.ui.theme.ValoWarn
import kotlinx.coroutines.launch
import java.util.Locale

private enum class HomeTab(val label: String) {
    Radar("Radar"),
    Subs("Subs"),
    Intel("Intel"),
    Hogar("Hogar"),
    Ajustes("Ajustes"),
}

@Composable
fun HomeScreen(token: String, displayName: String, onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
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
    var chatInput by remember { mutableStateOf("") }
    var chatReply by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var applyingTemplate by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val tabs = HomeTab.entries

    suspend fun refreshCore() {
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
    }

    LaunchedEffect(token) {
        try {
            refreshCore()
        } catch (e: Exception) {
            error = e.message
        }
    }

    Scaffold(
        containerColor = ValoBg,
        bottomBar = {
            NavigationBar(containerColor = ValoRail, contentColor = Color(0xFFEEF2F7)) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (selectedTab == index) ValoSignal else ValoDim.copy(alpha = 0.35f)),
                            )
                        },
                        label = {
                            Text(
                                tab.label,
                                fontFamily = ValoUiFont,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ValoSignal,
                            selectedTextColor = ValoSignal,
                            indicatorColor = ValoLine,
                            unselectedIconColor = ValoDim,
                            unselectedTextColor = ValoDim,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(ValoBg)
                .padding(padding)
                .padding(horizontal = 20.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("VALO", color = ValoSignal, style = MaterialTheme.typography.titleLarge)
                    Text("Hola, $displayName", color = ValoDim, style = MaterialTheme.typography.bodyMedium)
                }
                if (selectedTab == HomeTab.Ajustes.ordinal) {
                    TextButton(onClick = onLogout) { Text("Salir", color = ValoDim) }
                }
            }
            if (error != null) {
                Text(error!!, color = ValoDanger, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }

            when (tabs[selectedTab]) {
                HomeTab.Radar -> RadarTab(
                    dashboard = dashboard,
                    digest = digest,
                    alerts = alerts,
                    reminders = reminders,
                    health = health,
                )
                HomeTab.Subs -> SubsTab(
                    upcoming = dashboard?.upcoming.orEmpty(),
                    templates = templates,
                    renewals = renewals,
                    categoryShare = categoryShare,
                    calendar = calendar,
                    applyingCode = applyingTemplate,
                    onApply = { code ->
                        scope.launch {
                            applyingTemplate = code
                            try {
                                NetworkModule.api.applyTemplate(token, code)
                                refreshCore()
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                applyingTemplate = null
                            }
                        }
                    },
                )
                HomeTab.Intel -> IntelTab(
                    anomalies = anomalies,
                    watchlist = watchlist,
                    insights = insights,
                    activity = activity,
                    ai = ai,
                    crisis = crisis,
                    chatInput = chatInput,
                    chatReply = chatReply,
                    onChatInput = { chatInput = it },
                    onChat = {
                        scope.launch {
                            try {
                                chatReply = NetworkModule.api.chat(token, ChatRequest(chatInput)).reply
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                    onRecommend = {
                        scope.launch {
                            try {
                                ai = NetworkModule.api.recommendCuts(token)
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                    onCrisis = {
                        scope.launch {
                            try {
                                crisis = NetworkModule.api.crisisPlan(token)
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                    onPause = { id ->
                        scope.launch {
                            try {
                                NetworkModule.api.pause(token, id)
                                refreshCore()
                                crisis = NetworkModule.api.crisisPlan(token)
                            } catch (e: Exception) {
                                error = e.message
                            }
                        }
                    },
                )
                HomeTab.Hogar -> HogarTab(spaces = spaces)
                HomeTab.Ajustes -> AjustesTab(
                    runway = runway,
                    benchmark = benchmark,
                    savingsGoal = savingsGoal,
                    health = health,
                    onLogout = onLogout,
                )
            }
        }
    }
}

@Composable
private fun RadarTab(
    dashboard: DashboardDto?,
    digest: DigestDto?,
    alerts: List<AlertDto>,
    reminders: RemindersDto?,
    health: HealthBreakdownDto?,
) {
    if (dashboard == null) {
        Text("Cargando radar…", color = ValoDim, modifier = Modifier.padding(top = 24.dp))
        return
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Text("Gasto este mes", color = ValoDim, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = formatEuro(dashboard.monthlySpend),
                color = ValoChampagne,
                fontSize = 44.sp,
                fontFamily = ValoMonoFont,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HealthRing(score = dashboard.healthScore)
                Column(Modifier.weight(1f)) {
                    Text("Health score", color = ValoText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        health?.tip ?: "Presupuesto ${dashboard.budgetUsagePercent}%",
                        color = ValoDim,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Text("Presupuesto", color = ValoDim, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            SignalBar(percent = dashboard.budgetUsagePercent)
            Text(
                "${dashboard.budgetUsagePercent}% de ${formatEuro(dashboard.monthlyBudget)}",
                color = ValoDim,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        digest?.let { d ->
            item {
                InfoCard(title = d.headline, body = d.action, accent = ValoSignal)
            }
        }
        if (alerts.isNotEmpty()) {
            item { SectionTitle("Alertas") }
            items(alerts.take(3)) { a ->
                InfoCard(
                    title = "${a.name} · ${severityEs(a.severity)}",
                    body = a.message,
                    accent = severityColor(a.severity),
                )
            }
        }
        reminders?.takeIf { it.items.isNotEmpty() }?.let { rem ->
            item {
                SectionTitle("Recordatorios")
                InfoCard(title = "Resumen", body = rem.summary, accent = ValoWarn)
            }
            items(rem.items.take(3)) { r ->
                InfoCard(
                    title = "${r.name} · ${severityEs(r.severity)}",
                    body = r.message,
                    accent = severityColor(r.severity),
                )
            }
        }
        item { SectionTitle("Próximos cobros") }
        items(dashboard.upcoming.take(6)) { u ->
            UpcomingRow(u)
        }
    }
}

@Composable
private fun SubsTab(
    upcoming: List<UpcomingDto>,
    templates: List<TemplateDto>,
    renewals: RenewalsDto?,
    categoryShare: CategoryShareDto?,
    calendar: CalendarDto?,
    applyingCode: String?,
    onApply: (String) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { SectionTitle("Suscripciones") }
        if (upcoming.isEmpty()) {
            item { Text("Sin cobros próximos. Aplica una plantilla.", color = ValoDim) }
        } else {
            items(upcoming) { u -> UpcomingRow(u) }
        }
        renewals?.let {
            item {
                SectionTitle("Renovaciones")
                InfoCard(
                    title = "${formatEuro(it.totalOutflow)} / ${it.horizonDays}d",
                    body = it.tip,
                    accent = ValoSignal,
                )
            }
        }
        categoryShare?.let { share ->
            item { SectionTitle("Categorías") }
            items(share.categories.take(6)) { c ->
                InfoCard(
                    title = "${c.category} · ${c.percent}%",
                    body = "${formatEuro(c.amount)}/mes · ${c.count} items",
                    accent = ValoInfo,
                )
            }
        }
        calendar?.let { cal ->
            item { SectionTitle("Calendario ${cal.month}") }
            items(cal.days.take(5)) { day ->
                InfoCard(
                    title = day.date,
                    body = day.events.joinToString { it.name } + " · " + formatEuro(day.total),
                    accent = ValoInfo,
                )
            }
        }
        if (templates.isNotEmpty()) {
            item { SectionTitle("Plantillas") }
            items(templates) { t ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ValoSurface)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(t.name, color = ValoText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${t.categoryName} · ${formatEuro(t.price)} · ${t.billingPeriod}",
                        color = ValoDim,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(t.blurb, color = ValoDim, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = { onApply(t.code) },
                        enabled = applyingCode != t.code,
                        colors = ButtonDefaults.buttonColors(containerColor = ValoSignal, contentColor = ValoBgDeep),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (applyingCode == t.code) "Aplicando…" else "Aplicar")
                    }
                }
            }
        }
    }
}

@Composable
private fun IntelTab(
    anomalies: List<AnomalyDto>,
    watchlist: WatchlistDto?,
    insights: InsightsDto?,
    activity: List<ActivityDto>,
    ai: AiRecommendDto?,
    crisis: CrisisPlanDto?,
    chatInput: String,
    chatReply: String?,
    onChatInput: (String) -> Unit,
    onChat: () -> Unit,
    onRecommend: () -> Unit,
    onCrisis: () -> Unit,
    onPause: (Long) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { SectionTitle("Anomalías") }
        if (anomalies.isEmpty()) {
            item { Text("Sin anomalías", color = ValoDim) }
        } else {
            items(anomalies.take(8)) { a ->
                InfoCard(
                    title = "${a.label} · ${severityEs(a.severity)}",
                    body = a.message,
                    accent = severityColor(a.severity),
                )
            }
        }
        watchlist?.let { wl ->
            item {
                SectionTitle("Watchlist")
                InfoCard(
                    title = "Potencial ${formatEuro(wl.potentialMonthlySaving)}/mes",
                    body = wl.summary,
                    accent = ValoSignal,
                )
            }
            items(wl.items.take(5)) { w ->
                InfoCard(
                    title = "${w.name} · score ${w.cancelScore}",
                    body = "${w.recommendation} · ${w.reason}",
                    accent = ValoWarn,
                )
            }
        }
        insights?.let {
            item {
                SectionTitle("Insights")
                InfoCard(title = "Oportunidad anual", body = it.summary, accent = ValoSignal)
            }
        }
        if (activity.isNotEmpty()) {
            item { SectionTitle("Actividad") }
            items(activity.take(4)) { ev ->
                InfoCard(title = ev.type, body = ev.message, accent = ValoDim)
            }
        }
        item {
            SectionTitle("Copiloto")
            OutlinedTextField(
                value = chatInput,
                onValueChange = onChatInput,
                placeholder = { Text("Pregunta a Valo…", color = ValoDim) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ValoText,
                    unfocusedTextColor = ValoText,
                    focusedBorderColor = ValoInfo,
                    unfocusedBorderColor = ValoLine,
                    focusedContainerColor = ValoSurface,
                    unfocusedContainerColor = ValoSurface,
                    cursorColor = ValoInfo,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onChat,
                enabled = chatInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ValoInfo, contentColor = ValoBgDeep),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Preguntar a Valo")
            }
        }
        chatReply?.let {
            item { InfoCard(title = "Respuesta", body = it, accent = ValoInfo) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRecommend,
                    colors = ButtonDefaults.buttonColors(containerColor = ValoSignal, contentColor = ValoBgDeep),
                    modifier = Modifier.weight(1f),
                ) { Text("Cortar") }
                Button(
                    onClick = onCrisis,
                    colors = ButtonDefaults.buttonColors(containerColor = ValoDanger, contentColor = ValoText),
                    modifier = Modifier.weight(1f),
                ) { Text("Crisis") }
            }
        }
        ai?.let { rec ->
            item { Text(rec.summary, color = ValoDim, style = MaterialTheme.typography.bodyMedium) }
            items(rec.cuts) { cut ->
                InfoCard(
                    title = cut.name,
                    body = cut.reason + " · " + formatEuro(cut.monthlySaving) + "/mes",
                    accent = ValoSignal,
                )
            }
        }
        crisis?.let { plan ->
            item {
                Text(plan.summary, color = ValoDim, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Ahorro ${formatEuro(plan.totalSaving)} → ${formatEuro(plan.afterMonthly)}/mes",
                    color = ValoSignal,
                    fontFamily = ValoMonoFont,
                )
            }
            items(plan.steps) { step ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoCard(
                        title = "${step.name} · ${step.action}",
                        body = step.reason,
                        accent = ValoDanger,
                    )
                    Button(
                        onClick = { onPause(step.subscriptionId) },
                        colors = ButtonDefaults.buttonColors(containerColor = ValoWarn, contentColor = ValoBgDeep),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Pausar ${step.name}")
                    }
                }
            }
        }
    }
}

@Composable
private fun HogarTab(spaces: List<SpaceDto>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { SectionTitle("Espacios") }
        if (spaces.isEmpty()) {
            item { Text("Aún no hay espacios compartidos.", color = ValoDim) }
        } else {
            items(spaces) { sp ->
                InfoCard(
                    title = "${sp.name} · ${sp.kind}",
                    body = "${sp.members.size} miembros · ${formatEuro(sp.sharedMonthlyEstimate)}/mes",
                    accent = ValoInfo,
                )
            }
        }
    }
}

@Composable
private fun AjustesTab(
    runway: RunwayDto?,
    benchmark: BenchmarkDto?,
    savingsGoal: SavingsGoalDto?,
    health: HealthBreakdownDto?,
    onLogout: () -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        runway?.let {
            item {
                SectionTitle("Runway")
                InfoCard(
                    title = "${it.daysLeft}d · ${statusEs(it.status)}",
                    body = it.tip,
                    accent = if (it.status == "SAFE") ValoSignal else ValoWarn,
                )
            }
        }
        benchmark?.let {
            item {
                SectionTitle("Benchmark")
                InfoCard(
                    title = "${it.verdict} · ${it.percentVsPeer}%",
                    body = it.tip,
                    accent = ValoInfo,
                )
            }
        }
        savingsGoal?.let {
            item {
                SectionTitle("Meta de ahorro")
                InfoCard(
                    title = "${it.percent}% · ${if (it.onTrack) "en meta" else "fuera"}",
                    body = it.tip,
                    accent = if (it.onTrack) ValoSignal else ValoWarn,
                )
            }
        }
        health?.let {
            item {
                SectionTitle("Desglose de salud")
                InfoCard(title = "Score ${it.score}", body = it.tip, accent = ValoSignal)
            }
            items(it.factors) { f ->
                InfoCard(title = "${f.label} (${f.impact})", body = f.detail, accent = ValoWarn)
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            SectionTitle("Cuenta")
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = ValoLine, contentColor = ValoText),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}

@Composable
private fun HealthRing(score: Int, modifier: Modifier = Modifier) {
    val clamped = score.coerceIn(0, 100)
    val ringColor = when {
        clamped >= 70 -> ValoSignal
        clamped >= 40 -> ValoWarn
        else -> ValoDanger
    }
    Box(modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = ValoLine,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            "$clamped",
            color = ringColor,
            fontFamily = ValoMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
        )
    }
}

@Composable
private fun SignalBar(percent: Int) {
    val p = percent.coerceAtLeast(0)
    val fill = (p.coerceAtMost(100) / 100f)
    val color = when {
        p > 90 -> ValoDanger
        p > 75 -> ValoWarn
        else -> ValoSignal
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
                .fillMaxWidth(fill)
                .height(10.dp)
                .background(color),
        )
    }
}

@Composable
private fun UpcomingRow(u: UpcomingDto) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ValoSurface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(u.name, color = ValoText, style = MaterialTheme.typography.bodyLarge)
            Text("${u.categoryName} · ${u.daysUntil}d", color = ValoDim, style = MaterialTheme.typography.labelMedium)
        }
        Text(formatEuro(u.price), color = ValoText, fontFamily = ValoMonoFont)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = ValoText,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 4.dp),
    )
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
        Text(title, color = accent, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Text(body, color = ValoDim, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatEuro(value: Double): String =
    String.format(Locale.GERMANY, "%.2f €", value)

private fun severityEs(raw: String): String = when (raw.uppercase(Locale.ROOT)) {
    "CRITICAL" -> "Crítica"
    "HIGH" -> "Alta"
    "MEDIUM" -> "Media"
    "LOW" -> "Baja"
    "INFO" -> "Info"
    else -> raw
}

private fun severityColor(raw: String): Color = when (raw.uppercase(Locale.ROOT)) {
    "CRITICAL", "HIGH" -> ValoDanger
    "MEDIUM" -> ValoWarn
    else -> ValoInfo
}

private fun statusEs(raw: String): String = when (raw.uppercase(Locale.ROOT)) {
    "SAFE" -> "Seguro"
    "TIGHT" -> "Ajustado"
    "DANGER" -> "Peligro"
    else -> raw
}
