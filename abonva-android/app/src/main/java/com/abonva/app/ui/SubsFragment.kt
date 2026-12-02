package com.abonva.app.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.abonva.app.MainActivity
import com.abonva.app.SessionStore
import com.abonva.app.data.CsvBody
import com.abonva.app.data.NetworkModule
import com.abonva.app.data.SubscriptionDto
import com.abonva.app.data.SubscriptionRequest
import com.abonva.app.databinding.FragmentSubsBinding
import com.abonva.app.databinding.SheetAddSubscriptionBinding
import com.abonva.app.databinding.SheetBankCsvBinding
import com.abonva.app.formatEuro
import com.abonva.app.statusLabel
import kotlinx.coroutines.launch
import java.time.LocalDate

class SubsFragment : Fragment() {
    private var _binding: FragmentSubsBinding? = null
    private val binding get() = _binding!!
    private val adapter = SubscriptionAdapter(
        onClick = { sub -> togglePause(sub) },
        onPauseClick = { sub -> togglePause(sub) },
        onLongClick = { sub -> confirmCancel(sub) },
    )
    private var filter: Filter = Filter.ACTIVE
    private var query: String = ""
    private var showAddPanel = false
    private var previewReady = false

    private enum class Filter { ACTIVE, PAUSED, TRIAL }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSubsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AbonvaSafeArea.protectTop(binding.headerSubs.root)
        binding.subscriptionsList.layoutManager = LinearLayoutManager(requireContext())
        binding.subscriptionsList.adapter = adapter
        binding.addNetflixButton.setOnClickListener { applyNamedTemplate("Netflix") }
        binding.addSpotifyButton.setOnClickListener { applyNamedTemplate("Spotify") }
        binding.headerSubs.addSubscriptionButton.setOnClickListener { showAddTab() }
        binding.importCsvButton.setOnClickListener { openCsvSheet() }
        binding.emptySubsCta.setOnClickListener { showAddTab() }

        binding.subsModeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            showAddPanel = checkedId == binding.subsModeAdd.id
            binding.listPanel.visibility = if (showAddPanel) View.GONE else View.VISIBLE
            binding.addPanel.visibility = if (showAddPanel) View.VISIBLE else View.GONE
        }

        binding.filterGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            filter = when {
                checkedIds.contains(binding.filterPaused.id) -> Filter.PAUSED
                checkedIds.contains(binding.filterTrial.id) -> Filter.TRIAL
                else -> Filter.ACTIVE
            }
            renderList()
        }

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim().orEmpty()
                renderList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        bindData()
    }

    private fun showAddTab() {
        binding.subsModeToggle.check(binding.subsModeAdd.id)
    }

    fun bindData() {
        if (_binding == null) return
        renderList()
    }

    private fun renderList() {
        val host = activity as? MainActivity ?: return
        val all = host.subscriptions
        val filtered = all.filter { sub ->
            val status = sub.status.uppercase()
            val matchesFilter = when (filter) {
                Filter.ACTIVE -> status == "ACTIVE"
                Filter.PAUSED -> status == "PAUSED"
                Filter.TRIAL -> status == "TRIAL" || status.contains("TRIAL")
            }
            val matchesQuery = query.isBlank() ||
                sub.name.contains(query, ignoreCase = true) ||
                (sub.categoryName?.contains(query, ignoreCase = true) == true)
            matchesFilter && matchesQuery
        }

        val empty = all.isEmpty()
        binding.emptySubsState.visibility = if (empty) View.VISIBLE else View.GONE
        binding.subscriptionsList.visibility = if (empty) View.GONE else View.VISIBLE
        if (empty) {
            binding.filterGroup.visibility = View.GONE
            binding.searchInputLayoutVisibility(false)
        } else {
            binding.filterGroup.visibility = View.VISIBLE
            binding.searchInputLayoutVisibility(true)
        }

        if (all.isNotEmpty()) {
            SessionStore.setSetupSubsDone(requireContext())
        }

        adapter.submit(
            filtered.map { sub ->
                SubRow(
                    sub = sub,
                    name = sub.name,
                    meta = listOfNotNull(
                        sub.categoryName,
                        statusLabel(sub.status),
                        sub.nextBillingDate,
                    ).joinToString(" · "),
                    price = formatEuro(requireContext(), sub.monthlyEquivalent.takeIf { it > 0 } ?: sub.price),
                )
            },
        )

        val activeCount = all.count { it.status.equals("ACTIVE", true) }
        val pausedCount = all.count { it.status.equals("PAUSED", true) }
        val trialCount = all.count { it.status.uppercase().contains("TRIAL") }
        binding.filterActive.text = "Activas $activeCount"
        binding.filterPaused.text = "Pausadas $pausedCount"
        binding.filterTrial.text = "Prueba $trialCount"
    }

    private fun FragmentSubsBinding.searchInputLayoutVisibility(visible: Boolean) {
        (searchInput.parent.parent as? View)?.visibility = if (visible) View.VISIBLE else View.GONE
    }

    private fun openAddSheet() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetAddSubscriptionBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)

        val cats = host.categories
        if (cats.isNotEmpty()) {
            sheet.categoryInput.setAdapter(
                ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    cats.map { it.name },
                ),
            )
            sheet.categoryInput.setText(cats.first().name, false)
        }

        fun refreshEnabled() {
            val nameOk = !sheet.serviceNameInput.text.isNullOrBlank()
            val amountOk = sheet.amountInput.text?.toString()?.replace(',', '.')?.toDoubleOrNull() != null
            sheet.saveSubscriptionButton.isEnabled = nameOk && amountOk
        }
        sheet.serviceNameInput.addTextChangedListener(SimpleWatcher { refreshEnabled() })
        sheet.amountInput.addTextChangedListener(SimpleWatcher { refreshEnabled() })

        sheet.saveSubscriptionButton.setOnClickListener {
            val name = sheet.serviceNameInput.text?.toString()?.trim().orEmpty()
            val amount = sheet.amountInput.text?.toString()?.replace(',', '.')?.toDoubleOrNull()
            if (name.isBlank() || amount == null) return@setOnClickListener
            val categoryName = sheet.categoryInput.text?.toString()?.trim().orEmpty()
            val categoryId = cats.firstOrNull { it.name.equals(categoryName, true) }?.id
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    NetworkModule.api.createSubscription(
                        host.authHeader,
                        SubscriptionRequest(
                            name = name,
                            price = amount,
                            billingPeriod = "MONTHLY",
                            nextBillingDate = LocalDate.now().plusMonths(1).toString(),
                            categoryId = categoryId,
                            status = "ACTIVE",
                        ),
                    )
                    dialog.dismiss()
                    SessionStore.setSetupSubsDone(requireContext())
                    host.refreshAll {
                        Toast.makeText(requireContext(), "$name añadida", Toast.LENGTH_SHORT).show()
                        binding.subsModeToggle.check(binding.subsModeList.id)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "No se pudo crear", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun openCsvSheet() {
        val host = activity as? MainActivity ?: return
        val sheet = SheetBankCsvBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)
        val previewAdapter = BankDetectedAdapter()
        sheet.csvPreviewList.layoutManager = LinearLayoutManager(requireContext())
        sheet.csvPreviewList.adapter = previewAdapter
        previewReady = false
        sheet.csvImportButton.isEnabled = false

        sheet.csvPreviewButton.setOnClickListener {
            val csv = sheet.csvInput.text?.toString().orEmpty()
            if (csv.isBlank()) return@setOnClickListener
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val found = NetworkModule.api.previewBankCsv(host.authHeader, CsvBody(csv))
                    previewAdapter.submit(found)
                    sheet.csvPreviewList.visibility = if (found.isEmpty()) View.GONE else View.VISIBLE
                    previewReady = found.isNotEmpty()
                    sheet.csvImportButton.isEnabled = previewReady
                    if (found.isEmpty()) {
                        Toast.makeText(requireContext(), "No se detectaron recurrentes", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "Vista previa fallida", Toast.LENGTH_SHORT).show()
                }
            }
        }

        sheet.csvImportButton.setOnClickListener {
            val csv = sheet.csvInput.text?.toString().orEmpty()
            if (csv.isBlank() || !previewReady) return@setOnClickListener
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val imported = NetworkModule.api.importBankCsv(host.authHeader, CsvBody(csv))
                    dialog.dismiss()
                    SessionStore.setSetupSubsDone(requireContext())
                    host.refreshAll {
                        Toast.makeText(
                            requireContext(),
                            "${imported.size} suscripciones importadas",
                            Toast.LENGTH_SHORT,
                        ).show()
                        binding.subsModeToggle.check(binding.subsModeList.id)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "Importación fallida", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun applyNamedTemplate(name: String) {
        val host = activity as? MainActivity ?: return
        val code = host.templates.firstOrNull { it.name.contains(name, ignoreCase = true) }?.code
        if (code == null) {
            openAddSheet()
            Toast.makeText(requireContext(), "Sin plantilla $name; completa el formulario", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                NetworkModule.api.applyTemplate(host.authHeader, code)
                SessionStore.setSetupSubsDone(requireContext())
                host.refreshAll {
                    Toast.makeText(requireContext(), "$name añadido", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun togglePause(sub: SubscriptionDto) {
        val host = activity as? MainActivity ?: return
        host.runSubscriptionPause(sub.id, nameHint = sub.name) {
            host.toastSavingsGoal()
        }
    }

    private fun confirmCancel(sub: SubscriptionDto): Boolean {
        val host = activity as? MainActivity ?: return true
        AlertDialog.Builder(requireContext())
            .setTitle(sub.name)
            .setMessage("¿Cancelar en el radar o borrar del todo?")
            .setPositiveButton("Cancelar") { _, _ ->
                host.runSubscriptionCancel(sub.id, nameHint = sub.name) {
                    host.toastSavingsGoal()
                }
            }
            .setNeutralButton("Borrar") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        NetworkModule.api.deleteSubscription(host.authHeader, sub.id)
                        com.abonva.app.notify.ChargeReminderScheduler.cancel(requireContext(), sub.id)
                        host.refreshAll {
                            Toast.makeText(requireContext(), "${sub.name} borrada", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), e.message ?: "Error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Volver", null)
            .show()
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

private class SimpleWatcher(private val onChange: () -> Unit) : TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = onChange()
    override fun afterTextChanged(s: Editable?) = Unit
}