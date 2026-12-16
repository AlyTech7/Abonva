package com.abonva.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abonva.app.data.AlertDto
import com.abonva.app.data.AnomalyDto
import com.abonva.app.data.BenchmarkDto
import com.abonva.app.data.CalendarDto
import com.abonva.app.data.CategoryDto
import com.abonva.app.data.CategoryShareDto
import com.abonva.app.data.ChargeDto
import com.abonva.app.data.DashboardDto
import com.abonva.app.data.DigestDto
import com.abonva.app.data.HealthBreakdownDto
import com.abonva.app.data.InsightsDto
import com.abonva.app.data.NetworkModule
import com.abonva.app.data.PreferencesDto
import com.abonva.app.data.RemindersDto
import com.abonva.app.data.RenewalsDto
import com.abonva.app.data.RunwayDto
import com.abonva.app.data.SavingsGoalDto
import com.abonva.app.data.SpaceDto
import com.abonva.app.data.SubscriptionDto
import com.abonva.app.data.TemplateDto
import com.abonva.app.data.WatchlistDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AbonvaUiState(
    val dashboard: DashboardDto? = null,
    val digest: DigestDto? = null,
    val alerts: List<AlertDto> = emptyList(),
    val reminders: RemindersDto? = null,
    val health: HealthBreakdownDto? = null,
    val templates: List<TemplateDto> = emptyList(),
    val renewals: RenewalsDto? = null,
    val categoryShare: CategoryShareDto? = null,
    val calendar: CalendarDto? = null,
    val anomalies: List<AnomalyDto> = emptyList(),
    val watchlist: WatchlistDto? = null,
    val insights: InsightsDto? = null,
    val spaces: List<SpaceDto> = emptyList(),
    val runway: RunwayDto? = null,
    val benchmark: BenchmarkDto? = null,
    val savingsGoal: SavingsGoalDto? = null,
    val charges: List<ChargeDto> = emptyList(),
    val subscriptions: List<SubscriptionDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val preferences: PreferencesDto? = null,
)

sealed class SubscriptionActionOutcome {
    data class ToggledPause(val label: String, val reactivated: Boolean) : SubscriptionActionOutcome()
    data class Cancelled(val label: String) : SubscriptionActionOutcome()
    data class Failed(val message: String) : SubscriptionActionOutcome()
}

class AbonvaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AbonvaUiState())
    val uiState: StateFlow<AbonvaUiState> = _uiState.asStateFlow()

    suspend fun refreshAll(authHeader: String): Int {
        if (authHeader.isBlank()) return 0
        var failures = 0
        suspend fun <T> safe(block: suspend () -> T): T? = try {
            block()
        } catch (_: Exception) {
            failures++
            null
        }

        val previous = _uiState.value
        coroutineScope {
            val dashJob = async { safe { NetworkModule.api.dashboard(authHeader) } }
            val digestJob = async { safe { NetworkModule.api.digest(authHeader) } }
            val alertsJob = async { safe { NetworkModule.api.alerts(authHeader) } }
            val remindersJob = async { safe { NetworkModule.api.reminders(authHeader) } }
            val healthJob = async { safe { NetworkModule.api.healthBreakdown(authHeader) } }
            val templatesJob = async { safe { NetworkModule.api.templates(authHeader) } }
            val renewalsJob = async { safe { NetworkModule.api.renewals(authHeader) } }
            val categoryShareJob = async { safe { NetworkModule.api.categoryShare(authHeader) } }
            val calendarJob = async { safe { NetworkModule.api.calendar(authHeader) } }
            val anomaliesJob = async { safe { NetworkModule.api.anomalies(authHeader) } }
            val watchlistJob = async { safe { NetworkModule.api.watchlist(authHeader) } }
            val insightsJob = async { safe { NetworkModule.api.insights(authHeader) } }
            val spacesJob = async { safe { NetworkModule.api.spaces(authHeader) } }
            val runwayJob = async { safe { NetworkModule.api.runway(authHeader) } }
            val benchmarkJob = async { safe { NetworkModule.api.benchmark(authHeader) } }
            val savingsJob = async { safe { NetworkModule.api.savingsGoal(authHeader) } }
            val subsJob = async { safe { NetworkModule.api.subscriptions(authHeader) } }
            val chargesJob = async { safe { NetworkModule.api.charges(authHeader) } }
            val catsJob = async { safe { NetworkModule.api.categories(authHeader) } }
            val prefsJob = async { safe { NetworkModule.api.preferences(authHeader) } }

            _uiState.update {
                it.copy(
                    dashboard = dashJob.await() ?: previous.dashboard,
                    digest = digestJob.await() ?: previous.digest,
                    alerts = alertsJob.await() ?: previous.alerts,
                    reminders = remindersJob.await() ?: previous.reminders,
                    health = healthJob.await() ?: previous.health,
                    templates = templatesJob.await() ?: previous.templates,
                    renewals = renewalsJob.await() ?: previous.renewals,
                    categoryShare = categoryShareJob.await() ?: previous.categoryShare,
                    calendar = calendarJob.await() ?: previous.calendar,
                    anomalies = anomaliesJob.await() ?: previous.anomalies,
                    watchlist = watchlistJob.await() ?: previous.watchlist,
                    insights = insightsJob.await() ?: previous.insights,
                    spaces = spacesJob.await() ?: previous.spaces,
                    runway = runwayJob.await() ?: previous.runway,
                    benchmark = benchmarkJob.await() ?: previous.benchmark,
                    savingsGoal = savingsJob.await() ?: previous.savingsGoal,
                    subscriptions = subsJob.await() ?: previous.subscriptions,
                    charges = chargesJob.await() ?: previous.charges,
                    categories = catsJob.await() ?: previous.categories,
                    preferences = prefsJob.await() ?: previous.preferences,
                )
            }
        }
        return failures
    }

    fun runSubscriptionPause(
        authHeader: String,
        subId: Long,
        nameHint: String? = null,
        onDone: (SubscriptionActionOutcome) -> Unit,
    ) {
        if (authHeader.isBlank()) return
        val subs = _uiState.value.subscriptions
        val sub = subs.firstOrNull { it.id == subId }
        val label = nameHint ?: sub?.name ?: "Suscripción"
        viewModelScope.launch {
            try {
                if (sub?.status.equals("PAUSED", true)) {
                    NetworkModule.api.activate(authHeader, subId)
                    onDone(SubscriptionActionOutcome.ToggledPause(label, reactivated = true))
                } else {
                    NetworkModule.api.pause(authHeader, subId)
                    onDone(SubscriptionActionOutcome.ToggledPause(label, reactivated = false))
                }
            } catch (e: Exception) {
                onDone(SubscriptionActionOutcome.Failed(e.message ?: "Acción fallida"))
            }
        }
    }

    fun runSubscriptionCancel(
        authHeader: String,
        subId: Long,
        nameHint: String? = null,
        onDone: (SubscriptionActionOutcome) -> Unit,
    ) {
        if (authHeader.isBlank()) return
        val label = nameHint ?: _uiState.value.subscriptions.firstOrNull { it.id == subId }?.name ?: "Suscripción"
        viewModelScope.launch {
            try {
                NetworkModule.api.cancel(authHeader, subId)
                onDone(SubscriptionActionOutcome.Cancelled(label))
            } catch (e: Exception) {
                onDone(SubscriptionActionOutcome.Failed(e.message ?: "Error"))
            }
        }
    }
}