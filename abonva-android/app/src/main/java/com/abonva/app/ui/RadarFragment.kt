package com.abonva.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.abonva.app.MainActivity
import com.abonva.app.SessionStore
import com.abonva.app.data.NetworkModule
import com.abonva.app.databinding.FragmentRadarBinding
import com.abonva.app.databinding.SheetAlertsBinding
import com.abonva.app.databinding.SheetPlanBinding
import com.abonva.app.formatEuro
import com.abonva.app.notify.ChargeReminderScheduler
import kotlinx.coroutines.launch

class RadarFragment : Fragment() {
    private var _binding: FragmentRadarBinding? = null
    private val binding get() = _binding!!
    private val upcomingAdapter = UpcomingChargeAdapter()
    private var decisionSubId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRadarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AbonvaSafeArea.protectTop(binding.headerRail)
        binding.upcomingChargesList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.upcomingChargesList.adapter = upcomingAdapter
        binding.openPlanButton.setOnClickListener { openPlanSheet() }
        binding.notificationsButton.setOnClickListener { openAlertsSheet() }
        binding.decisionPauseButton.setOnClickListener { onDecisionPause() }
        binding.decisionPaidButton.setOnClickListener { onDecisionPaid() }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        binding.textGreeting.text = "Hola, ${SessionStore.displayName(requireContext())}"
        val dash = host.dashboard
        if (dash == null) {
            binding.monthlyForecast.text = "…"
            binding.decisionCard.visibility = View.GONE
            return
        }
        binding.monthlyForecast.text = formatEuro(requireContext(), dash.monthlySpend)
        binding.textYearlyMeta.text =
            "${formatEuro(requireContext(), dash.yearlySpend)} / año · presupuesto ${dash.budgetUsagePercent}%"
        binding.textHealth.text = dash.healthScore.toString()
        binding.textHealthLabel.text = if (dash.healthScore >= 70) "Bajo control" else "Atención"
        binding.textHealthMeta.text = "Salud financiera · ${dash.healthScore}/100"
        binding.textHealthTip.text = host.health?.tip.orEmpty()

        val digest = host.digest
        if (digest != null) {
            binding.textDigestTitle.text = digest.headline
            binding.textDigestBody.text = digest.action
        }

        val next = dash.upcoming.firstOrNull()
        if (next != null) {
            decisionSubId = next.subscriptionId
            binding.decisionCard.visibility = View.VISIBLE
            binding.decisionTitle.text = next.name
            val whenLabel = if (next.daysUntil <= 0) "hoy" else "en ${next.daysUntil}d"
            binding.decisionMeta.text =
                "$whenLabel · ${formatEuro(requireContext(), next.price)} · ${next.categoryName}"
        } else {
            decisionSubId = null
            binding.decisionCard.visibility = View.GONE
        }

        upcomingAdapter.submit(
            dash.upcoming.take(8).map { u ->
                Triple("${u.daysUntil}d", u.name, formatEuro(requireContext(), u.price))
            },
        )
    }

    private fun onDecisionPause() {
        val host = activity as? MainActivity ?: return
        val id = decisionSubId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                NetworkModule.api.pause(host.authHeader, id)
                ChargeReminderScheduler.cancel(requireContext(), id)
                host.refreshAll {
                    host.toastSavingsGoal()
                    bindData()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "No se pudo pausar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun onDecisionPaid() {
        val host = activity as? MainActivity ?: return
        val id = decisionSubId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                NetworkModule.api.markNextPaid(host.authHeader, id)
                host.refreshAll {
                    host.toastSavingsGoal()
                    bindData()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "No se pudo marcar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openAlertsSheet() {
        val host = activity as? MainActivity ?: return
        val sheetBinding = SheetAlertsBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheetBinding.root)
        val adapter = AlertAdapter()
        sheetBinding.alertsList.layoutManager = LinearLayoutManager(requireContext())
        sheetBinding.alertsList.adapter = adapter
        val list = host.alerts
        adapter.submit(list)
        val count = list.size
        sheetBinding.alertsSummary.text = if (count == 0) {
            "Sin alertas en ventana"
        } else {
            "$count alerta${if (count == 1) "" else "s"} en horizonte"
        }
        sheetBinding.alertsEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        sheetBinding.alertsList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        SessionStore.setSetupAlertsDone(requireContext())
        dialog.show()
    }

    private fun openPlanSheet() {
        val host = activity as? MainActivity ?: return
        val sheetBinding = SheetPlanBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheetBinding.root)
        sheetBinding.planSummary.text = "Calculando plan…"
        sheetBinding.completePlanButton.setOnClickListener { dialog.dismiss() }
        dialog.show()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val plan = NetworkModule.api.crisisPlan(host.authHeader)
                CrisisPlanBinder.bind(
                    requireContext(),
                    sheetBinding,
                    plan,
                    onPause = { subId -> host.runSubscriptionPause(subId) { host.toastSavingsGoal() } },
                    onCancel = { subId -> host.runSubscriptionCancel(subId) { host.toastSavingsGoal() } },
                )
            } catch (e: Exception) {
                sheetBinding.planSummary.text = e.message ?: "No se pudo calcular el plan"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}