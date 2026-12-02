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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentIntelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.intelScoresList.layoutManager = LinearLayoutManager(requireContext())
        binding.intelScoresList.adapter = scoresAdapter
        binding.prepareCutButton.setOnClickListener { openPlan() }
        binding.openCopilotButton.setOnClickListener { openCopilot() }
        bindData()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return
        val watch = host.watchlist?.items.orEmpty()
        if (watch.isNotEmpty()) {
            scoresAdapter.submit(
                watch.take(6).map { w ->
                    Triple(
                        w.cancelScore.toString(),
                        w.name,
                        "${w.recommendation} · ${formatEuro(requireContext(), w.monthly)}/mes",
                    )
                },
            )
        } else {
            scoresAdapter.submit(
                host.anomalies.take(5).map { a ->
                    Triple(a.severity.take(3), a.label, a.message)
                },
            )
        }
    }

    private fun openPlan() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetPlanBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)
        sheet.completePlanButton.setOnClickListener { dialog.dismiss() }
        dialog.show()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val plan = NetworkModule.api.crisisPlan(host.authHeader)
                Toast.makeText(requireContext(), plan.summary, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCopilot() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetCopilotBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)
        dialog.show()

        fun send() {
            val input = sheet.copilotInput.text?.toString()?.trim().orEmpty()
            if (input.isBlank()) return
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val res = NetworkModule.api.chat(host.authHeader, ChatRequest(input))
                    Toast.makeText(requireContext(), res.reply, Toast.LENGTH_LONG).show()
                    sheet.copilotInput.setText("")
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "Error", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // sheet may only have input; send on IME action or long-press primary area
        sheet.copilotInput.setOnEditorActionListener { _, _, _ ->
            send()
            true
        }
        sheet.root.setOnLongClickListener {
            send()
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
