package com.abonva.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.abonva.app.MainActivity
import com.abonva.app.data.ChatRequest
import com.abonva.app.data.NetworkModule
import com.abonva.app.databinding.FragmentIntelBinding
import com.abonva.app.databinding.SheetCopilotBinding
import com.abonva.app.databinding.SheetPlanBinding
import com.abonva.app.formatEuro
import kotlinx.coroutines.launch

class IntelFragment : Fragment() {
    private var _binding: FragmentIntelBinding? = null
    private val binding get() = _binding!!
    private val scoresAdapter = IntelScoreAdapter()
    private val exploreAdapter = IntelScoreAdapter()
    private var cachedSaving: Double? = null
    private var cachedSummary: String? = null
    private var exploreMode = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentIntelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AbonvaSafeArea.protectTop(binding.headerRail)
        binding.intelScoresList.layoutManager = LinearLayoutManager(requireContext())
        binding.intelScoresList.adapter = scoresAdapter
        binding.intelExploreList.layoutManager = LinearLayoutManager(requireContext())
        binding.intelExploreList.adapter = exploreAdapter
        binding.prepareCutButton.setOnClickListener { openPlan() }
        binding.openCopilotButton.setOnClickListener { openCopilot() }
        binding.intelModeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            exploreMode = checkedId == binding.intelModeExplore.id
            applyMode()
        }
        bindData()
        prefetchRecommend()
    }

    private fun applyMode() {
        binding.intelTodayCard.visibility = if (exploreMode) View.GONE else View.VISIBLE
        binding.intelScoresCard.visibility = if (exploreMode) View.GONE else View.VISIBLE
        binding.intelExploreCard.visibility = if (exploreMode) View.VISIBLE else View.GONE
        binding.prepareCutButton.visibility = if (exploreMode) View.GONE else View.VISIBLE
        if (exploreMode) bindExplore()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return

        val saving = cachedSaving ?: host.watchlist?.items?.maxOfOrNull { it.monthly }
        binding.intelSavingAmount.text = if (saving != null) {
            "${formatEuro(requireContext(), saving)} / mes"
        } else {
            "— € / mes"
        }
        binding.intelHeroTitle.text = "Lo que no usas,\nno tiene que pesar."
        binding.intelHeroBody.text = when {
            !cachedSummary.isNullOrBlank() -> cachedSummary
            host.watchlist?.items?.isNotEmpty() == true ->
                "Prioriza por score de cancelación. Revisa permanencias antes de cortar."
            host.anomalies.isNotEmpty() ->
                "Hay señales raras en tus cobros. Abre el plan para un recorte concreto."
            else -> "Pulsa «Preparar el recorte» para generar un plan con datos reales."
        }

        val watch = host.watchlist?.items.orEmpty()
        if (watch.isNotEmpty()) {
            scoresAdapter.submit(
                watch.take(8).map { w ->
                    Triple(
                        w.cancelScore.toString(),
                        w.name,
                        "${w.recommendation} · ${formatEuro(requireContext(), w.monthly)}/mes",
                    )
                },
            )
        } else {
            scoresAdapter.submit(
                host.anomalies.take(6).map { a ->
                    Triple(a.severity.take(3), a.label, a.message)
                },
            )
        }
        if (exploreMode) bindExplore()
    }

    private fun bindExplore() {
        val host = activity as? MainActivity ?: return
        val runway = host.runway
        val benchmark = host.benchmark
        val renewals = host.renewals
        binding.intelExploreBody.text = buildString {
            if (runway != null) {
                append("Margen del mes: ${runway.daysLeft}d · ")
                append(runway.tip)
            }
            if (benchmark != null) {
                if (isNotEmpty()) append("\n")
                append("Vs hogar típico: ${benchmark.percentVsPeer}% · ")
                append(benchmark.tip)
            }
            if (isEmpty()) append("Explora renovaciones y señales cuando la API responda.")
        }
        val rows = mutableListOf<Triple<String, String, String>>()
        renewals?.let {
            rows += Triple(
                "${it.horizonDays}d",
                "Salida prevista",
                "${formatEuro(requireContext(), it.totalOutflow)} · ${it.tip}",
            )
        }
        host.anomalies.take(6).forEach { a ->
            rows += Triple(a.severity.take(3), a.label, a.message)
        }
        host.benchmark?.let { b ->
            rows += Triple(
                "${b.percentVsPeer}%",
                "Comparativa",
                "${b.verdict} · ${formatEuro(requireContext(), b.delta)}",
            )
        }
        exploreAdapter.submit(rows.ifEmpty { listOf(Triple("—", "Sin señales", "Vuelve más tarde")) })
    }

    private fun prefetchRecommend() {
        val host = activity as? MainActivity ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val rec = NetworkModule.api.recommendCuts(host.authHeader)
                cachedSaving = rec.potentialMonthlySaving
                cachedSummary = rec.summary.ifBlank {
                    rec.cuts.firstOrNull()?.let { "Empieza por ${it.name}" }
                }
                bindData()
                if (rec.cuts.isNotEmpty() && host.watchlist?.items.isNullOrEmpty()) {
                    scoresAdapter.submit(
                        rec.cuts.take(8).map { cut ->
                            Triple(
                                cut.priority.toString(),
                                cut.name,
                                "${cut.reason} · ${formatEuro(requireContext(), cut.monthlySaving)}/mes",
                            )
                        },
                    )
                }
            } catch (_: Exception) {
                // La pantalla sigue usable con watchlist/anomalías.
            }
        }
    }

    private fun openPlan() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetPlanBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)
        sheet.planSummary.text = "Calculando plan…"
        sheet.completePlanButton.setOnClickListener { dialog.dismiss() }
        dialog.show()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val plan = NetworkModule.api.crisisPlan(host.authHeader)
                CrisisPlanBinder.bind(
                    requireContext(),
                    sheet,
                    plan,
                    onPause = { subId -> host.runSubscriptionPause(subId) { host.toastSavingsGoal(); bindData() } },
                    onCancel = { subId -> host.runSubscriptionCancel(subId) { host.toastSavingsGoal(); bindData() } },
                )
                cachedSaving = plan.totalSaving
                cachedSummary = plan.summary
                bindData()
            } catch (e: Exception) {
                sheet.planSummary.text = e.message ?: "No se pudo calcular el plan"
                sheet.planSavingAmount.text = "— € / mes"
            }
        }
    }

    private fun openCopilot() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetCopilotBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)

        val messages = mutableListOf(
            CopilotMessage(
                "Abonva",
                "Pregúntame por cortes, renovaciones o si te puedes permitir un servicio.",
            ),
        )
        val adapter = CopilotMessageAdapter(messages.toList())
        sheet.copilotMessagesList.layoutManager = LinearLayoutManager(requireContext())
        sheet.copilotMessagesList.adapter = adapter

        val consented = host.preferences?.aiConsent == true
        sheet.copilotConsentHint.visibility = if (consented) View.GONE else View.VISIBLE

        fun refreshMessages() {
            adapter.submit(messages.toList())
            sheet.copilotMessagesList.scrollToPosition(messages.lastIndex.coerceAtLeast(0))
        }

        fun send() {
            val input = sheet.copilotInput.text?.toString()?.trim().orEmpty()
            if (input.isBlank()) return
            messages += CopilotMessage("Tú", input)
            refreshMessages()
            sheet.copilotInput.setText("")
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val res = NetworkModule.api.chat(host.authHeader, ChatRequest(input))
                    val engine = res.engine.ifBlank { "local" }
                    messages += CopilotMessage("Abonva · $engine", res.reply)
                    refreshMessages()
                } catch (e: Exception) {
                    messages += CopilotMessage("Abonva", e.message ?: "No se pudo responder")
                    refreshMessages()
                }
            }
        }

        sheet.copilotInputLayout.setEndIconOnClickListener { send() }
        sheet.copilotInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE) {
                send()
                true
            } else {
                false
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}