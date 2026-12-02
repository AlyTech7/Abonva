package com.abonva.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.abonva.app.notify.ChargeReminderScheduler
import com.abonva.app.data.AlertDto
import com.abonva.app.data.AnomalyDto
import com.abonva.app.data.BenchmarkDto
import com.abonva.app.data.CalendarDto
import com.abonva.app.data.CategoryDto
import com.abonva.app.data.ChargeDto
import com.abonva.app.data.CategoryShareDto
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
import com.abonva.app.databinding.ActivityMainBinding
import com.abonva.app.databinding.ItemAbonvaNavBinding
import com.abonva.app.ui.AbonvaSafeArea
import com.abonva.app.ui.HogarFragment
import com.abonva.app.ui.IntelFragment
import com.abonva.app.ui.RadarFragment
import com.abonva.app.ui.SettingsFragment
import com.abonva.app.ui.SubsFragment
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var selectedNavId: Int = R.id.nav_radar
    private lateinit var navTabs: List<NavTab>

    var dashboard: DashboardDto? = null
        private set
    var digest: DigestDto? = null
        private set
    var alerts: List<AlertDto> = emptyList()
        private set
    var reminders: RemindersDto? = null
        private set
    var health: HealthBreakdownDto? = null
        private set
    var templates: List<TemplateDto> = emptyList()
        private set
    var renewals: RenewalsDto? = null
        private set
    var categoryShare: CategoryShareDto? = null
        private set
    var calendar: CalendarDto? = null
        private set
    var anomalies: List<AnomalyDto> = emptyList()
        private set
    var watchlist: WatchlistDto? = null
        private set
    var insights: InsightsDto? = null
        private set
    var spaces: List<SpaceDto> = emptyList()
        private set
    var runway: RunwayDto? = null
        private set
    var benchmark: BenchmarkDto? = null
        private set
    var savingsGoal: SavingsGoalDto? = null
        private set
    var charges: List<ChargeDto> = emptyList()
        private set
    var subscriptions: List<SubscriptionDto> = emptyList()
        private set
    var categories: List<CategoryDto> = emptyList()
        private set
    var preferences: PreferencesDto? = null
        private set

    val authHeader: String
        get() = SessionStore.bearer(this) ?: ""

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* WorkManager programará igual; sin permiso no muestra */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionStore.token(this) == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        AbonvaSafeArea.install(this, lightContent = true)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AbonvaSafeArea.protectMainShell(
            activity = this,
            root = binding.root,
            fragmentHost = binding.fragmentContainer,
            bottomBar = binding.bottomNavigationContainer,
            extraBottomDp = 8f,
        )
        ChargeReminderScheduler.ensureChannel(this)
        requestNotificationPermissionIfNeeded()
        setupBottomNav()

        if (savedInstanceState == null) {
            selectNav(R.id.nav_radar, force = true)
        } else {
            selectedNavId = savedInstanceState.getInt(STATE_NAV, R.id.nav_radar)
            paintNavSelection(selectedNavId)
        }
        if (BuildConfig.DEBUG) {
            applyDebugTab(intent)
        }

        refreshAll()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_NAV, selectedNavId)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (BuildConfig.DEBUG && ::binding.isInitialized) {
            applyDebugTab(intent)
        }
    }

    private data class NavTab(
        val id: Int,
        val binding: ItemAbonvaNavBinding,
        val iconRes: Int,
        val labelRes: Int,
        val factory: () -> Fragment,
    )

    private fun setupBottomNav() {
        navTabs = listOf(
            NavTab(R.id.nav_radar, binding.navRadar, R.drawable.ic_radar, R.string.nav_radar) { RadarFragment() },
            NavTab(R.id.nav_subs, binding.navSubs, R.drawable.ic_layers, R.string.nav_subs) { SubsFragment() },
            NavTab(R.id.nav_intel, binding.navIntel, R.drawable.ic_chart, R.string.nav_intel) { IntelFragment() },
            NavTab(R.id.nav_hogar, binding.navHogar, R.drawable.ic_users, R.string.nav_hogar) { HogarFragment() },
            NavTab(R.id.nav_settings, binding.navSettings, R.drawable.ic_sliders, R.string.nav_settings) { SettingsFragment() },
        )
        navTabs.forEach { tab ->
            tab.binding.navIcon.setImageResource(tab.iconRes)
            tab.binding.navLabel.setText(tab.labelRes)
            tab.binding.root.contentDescription = getString(tab.labelRes)
            tab.binding.root.setOnClickListener { selectNav(tab.id) }
        }
        paintNavSelection(selectedNavId)
    }

    private fun selectNav(id: Int, force: Boolean = false) {
        if (!force && id == selectedNavId) return
        val tab = navTabs.firstOrNull { it.id == id } ?: return
        selectedNavId = id
        paintNavSelection(id)
        show(tab.factory())
    }

    private fun paintNavSelection(id: Int) {
        val active = ContextCompat.getColor(this, R.color.abonva_mint)
        val inactive = ContextCompat.getColor(this, R.color.abonva_nav_inactive)
        navTabs.forEach { tab ->
            val selected = tab.id == id
            val color = if (selected) active else inactive
            tab.binding.navLabel.setTextColor(color)
            tab.binding.root.isSelected = selected
            val icon = tab.binding.navIcon.drawable?.mutate()
            if (icon != null) {
                DrawableCompat.setTint(icon, color)
                tab.binding.navIcon.setImageDrawable(icon)
            }
        }
    }

    /** Debug: adb shell am start -n com.abonva.app/.MainActivity --es tab subs */
    private fun applyDebugTab(intent: Intent) {
        val tab = intent.getStringExtra("tab") ?: return
        val id = when (tab.lowercase()) {
            "radar" -> R.id.nav_radar
            "subs" -> R.id.nav_subs
            "intel" -> R.id.nav_intel
            "hogar" -> R.id.nav_hogar
            "ajustes", "settings" -> R.id.nav_settings
            else -> return
        }
        selectNav(id, force = true)
    }

    fun refreshAll(onDone: (() -> Unit)? = null) {
        val token = authHeader
        if (token.isBlank()) return
        lifecycleScope.launch {
            var failures = 0
            suspend fun <T> safe(block: suspend () -> T): T? = try {
                block()
            } catch (_: Exception) {
                failures++
                null
            }

            coroutineScope {
                val dashJob = async { safe { NetworkModule.api.dashboard(token) } }
                val digestJob = async { safe { NetworkModule.api.digest(token) } }
                val alertsJob = async { safe { NetworkModule.api.alerts(token) } }
                val remindersJob = async { safe { NetworkModule.api.reminders(token) } }
                val healthJob = async { safe { NetworkModule.api.healthBreakdown(token) } }
                val templatesJob = async { safe { NetworkModule.api.templates(token) } }
                val renewalsJob = async { safe { NetworkModule.api.renewals(token) } }
                val categoryShareJob = async { safe { NetworkModule.api.categoryShare(token) } }
                val calendarJob = async { safe { NetworkModule.api.calendar(token) } }
                val anomaliesJob = async { safe { NetworkModule.api.anomalies(token) } }
                val watchlistJob = async { safe { NetworkModule.api.watchlist(token) } }
                val insightsJob = async { safe { NetworkModule.api.insights(token) } }
                val spacesJob = async { safe { NetworkModule.api.spaces(token) } }
                val runwayJob = async { safe { NetworkModule.api.runway(token) } }
                val benchmarkJob = async { safe { NetworkModule.api.benchmark(token) } }
                val savingsJob = async { safe { NetworkModule.api.savingsGoal(token) } }
                val subsJob = async { safe { NetworkModule.api.subscriptions(token) } }
                val chargesJob = async { safe { NetworkModule.api.charges(token) } }
                val catsJob = async { safe { NetworkModule.api.categories(token) } }
                val prefsJob = async { safe { NetworkModule.api.preferences(token) } }

                dashboard = dashJob.await() ?: dashboard
                digest = digestJob.await() ?: digest
                alerts = alertsJob.await() ?: alerts
                reminders = remindersJob.await() ?: reminders
                health = healthJob.await() ?: health
                templates = templatesJob.await() ?: templates
                renewals = renewalsJob.await() ?: renewals
                categoryShare = categoryShareJob.await() ?: categoryShare
                calendar = calendarJob.await() ?: calendar
                anomalies = anomaliesJob.await() ?: anomalies
                watchlist = watchlistJob.await() ?: watchlist
                insights = insightsJob.await() ?: insights
                spaces = spacesJob.await() ?: spaces
                runway = runwayJob.await() ?: runway
                benchmark = benchmarkJob.await() ?: benchmark
                savingsGoal = savingsJob.await() ?: savingsGoal
                subscriptions = subsJob.await() ?: subscriptions
                charges = chargesJob.await() ?: charges
                categories = catsJob.await() ?: categories
                preferences = prefsJob.await() ?: preferences
            }

            syncSetupFlags()
            notifyActiveFragment()
            val days = preferences?.alertDaysBefore ?: 3
            ChargeReminderScheduler.schedule(this@MainActivity, subscriptions, days)
            val next = dashboard?.upcoming?.firstOrNull()
            com.abonva.app.widget.AbonvaAppWidget.saveSnapshot(
                this@MainActivity,
                next?.name,
                next?.price,
                dashboard?.monthlySpend ?: 0.0,
            )
            if (failures > 0 && dashboard == null) {
                Toast.makeText(
                    this@MainActivity,
                    "Sin conexión con la API ($failures fallos). ¿Está abonva-api en :8080?",
                    Toast.LENGTH_LONG,
                ).show()
            }
            maybeShowFirstRunDialog()
            onDone?.invoke()
        }
    }

    private fun syncSetupFlags() {
        if (subscriptions.isNotEmpty()) {
            SessionStore.setSetupSubsDone(this)
        }
        val budget = preferences?.monthlyBudget ?: 0.0
        if (budget > 0) {
            SessionStore.setSetupBudgetDone(this)
        }
    }

    private fun maybeShowFirstRunDialog() {
        if (SessionStore.firstRunDialogShown(this)) return
        if (!SessionStore.shouldShowSetupChecklist(this)) {
            SessionStore.setFirstRunDialogShown(this)
            return
        }
        SessionStore.setFirstRunDialogShown(this)
        AlertDialog.Builder(this)
            .setTitle(R.string.first_run_title)
            .setMessage(R.string.first_run_body)
            .setPositiveButton(R.string.first_run_go) { _, _ -> selectNav(R.id.nav_radar, force = true) }
            .setNegativeButton(R.string.first_run_later) { _, _ ->
                SessionStore.setSetupDismissed(this)
            }
            .show()
    }

    fun toastSavingsGoal() {
        val goal = savingsGoal ?: return
        val text = getString(R.string.savings_goal_toast, goal.percent, goal.tip)
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    fun runSubscriptionPause(subId: Long, nameHint: String? = null, onDone: (() -> Unit)? = null) {
        val token = authHeader
        if (token.isBlank()) return
        val sub = subscriptions.firstOrNull { it.id == subId }
        val label = nameHint ?: sub?.name ?: "Suscripción"
        lifecycleScope.launch {
            try {
                if (sub?.status.equals("PAUSED", true)) {
                    NetworkModule.api.activate(token, subId)
                    Toast.makeText(this@MainActivity, "$label reactivada", Toast.LENGTH_SHORT).show()
                } else {
                    NetworkModule.api.pause(token, subId)
                    ChargeReminderScheduler.cancel(this@MainActivity, subId)
                    Toast.makeText(this@MainActivity, "$label pausada", Toast.LENGTH_SHORT).show()
                }
                refreshAll { onDone?.invoke() }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, e.message ?: "Acción fallida", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun runSubscriptionCancel(subId: Long, nameHint: String? = null, onDone: (() -> Unit)? = null) {
        val token = authHeader
        if (token.isBlank()) return
        val label = nameHint ?: subscriptions.firstOrNull { it.id == subId }?.name ?: "Suscripción"
        lifecycleScope.launch {
            try {
                NetworkModule.api.cancel(token, subId)
                ChargeReminderScheduler.cancel(this@MainActivity, subId)
                refreshAll {
                    Toast.makeText(this@MainActivity, "$label cancelada", Toast.LENGTH_SHORT).show()
                    onDone?.invoke()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, e.message ?: "Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun logout() {
        ChargeReminderScheduler.clearAll(this)
        com.abonva.app.widget.AbonvaAppWidget.clear(this)
        SessionStore.clear(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun show(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.abonva_fade_in,
                R.anim.abonva_fade_out,
                R.anim.abonva_fade_in,
                R.anim.abonva_fade_out,
            )
            .replace(R.id.fragmentContainer, fragment)
            .runOnCommit { AbonvaSafeArea.request(binding.fragmentContainer) }
            .commit()
        return true
    }

    private fun notifyActiveFragment() {
        val f = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        when (f) {
            is RadarFragment -> f.bindData()
            is SubsFragment -> f.bindData()
            is IntelFragment -> f.bindData()
            is HogarFragment -> f.bindData()
            is SettingsFragment -> f.bindData()
        }
    }

    companion object {
        private const val STATE_NAV = "abonva_selected_nav"
    }
}
