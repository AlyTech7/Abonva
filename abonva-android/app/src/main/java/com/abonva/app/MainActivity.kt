package com.abonva.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.abonva.app.notify.ChargeReminderScheduler
import com.abonva.app.data.AlertDto
import com.abonva.app.data.AnomalyDto
import com.abonva.app.data.BenchmarkDto
import com.abonva.app.data.CalendarDto
import com.abonva.app.data.CategoryDto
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

        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemInsets(binding.root, binding.bottomNavigationContainer)
        ChargeReminderScheduler.ensureChannel(this)
        requestNotificationPermissionIfNeeded()

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_radar -> show(RadarFragment())
                R.id.nav_subs -> show(SubsFragment())
                R.id.nav_intel -> show(IntelFragment())
                R.id.nav_hogar -> show(HogarFragment())
                R.id.nav_settings -> show(SettingsFragment())
                else -> false
            }
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_radar
        }
        if (BuildConfig.DEBUG) {
            applyDebugTab(intent)
        }

        refreshAll()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (BuildConfig.DEBUG && ::binding.isInitialized) {
            applyDebugTab(intent)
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
        binding.bottomNavigation.selectedItemId = id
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
                categories = catsJob.await() ?: categories
                preferences = prefsJob.await() ?: preferences
            }

            notifyActiveFragment()
            val days = preferences?.alertDaysBefore ?: 3
            ChargeReminderScheduler.schedule(this@MainActivity, subscriptions, days)
            val next = dashboard?.upcoming?.firstOrNull()
            com.abonva.app.widget.AbonvaGlanceWidget.saveSnapshot(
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
            onDone?.invoke()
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
        com.abonva.app.widget.AbonvaGlanceWidget.clear(this)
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

    private fun applySystemInsets(root: View, navContainer: View) {
        val basePad = resources.getDimensionPixelSize(R.dimen.abonva_nav_inset_pad)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            navContainer.updatePadding(bottom = bars.bottom + basePad)
            insets
        }
        root.requestApplyInsets()
    }
}
