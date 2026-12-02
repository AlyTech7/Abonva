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
import com.abonva.app.databinding.SheetPlanBinding
import com.abonva.app.formatEuro
import kotlinx.coroutines.launch

class RadarFragment : Fragment() {
    private var _binding: FragmentRadarBinding? = null
    private val binding get() = _binding!!
    private val upcomingAdapter = UpcomingChargeAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRadarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.upcomingChargesList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.upcomingChargesList.adapter = upcomingAdapter
        binding.openPlanButton.setOnClickListener { openPlanSheet() }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        val name = SessionStore.displayName(requireContext())
        binding.textGreeting.text = "Hola, $name"
        val dash = host.dashboard
        if (dash == null) {
            binding.monthlyForecast.text = "…"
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

        upcomingAdapter.submit(
            dash.upcoming.take(8).map { u ->
                Triple("${u.daysUntil}d", u.name, formatEuro(requireContext(), u.price))
            },
        )
    }

    private fun openPlanSheet() {
        val host = activity as? MainActivity ?: return
        val sheetBinding = SheetPlanBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheetBinding.root)
        sheetBinding.completePlanButton.setOnClickListener { dialog.dismiss() }
        dialog.show()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val plan = NetworkModule.api.crisisPlan(host.authHeader)
                // Layout is mostly static; toast confirms live data loaded.
                Toast.makeText(
                    requireContext(),
                    "Ahorro potencial ${formatEuro(requireContext(), plan.totalSaving)}/mes",
                    Toast.LENGTH_SHORT,
                ).show()
            } catch (_: Exception) {
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
