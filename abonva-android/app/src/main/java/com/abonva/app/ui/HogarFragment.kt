package com.abonva.app.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.abonva.app.MainActivity
import com.abonva.app.data.MemberRequest
import com.abonva.app.data.NetworkModule
import com.abonva.app.data.PendingInviteDto
import com.abonva.app.data.SpaceDto
import com.abonva.app.data.SpaceRequest
import com.abonva.app.databinding.FragmentHogarBinding
import com.abonva.app.databinding.SheetInviteBinding
import com.abonva.app.formatEuro
import kotlinx.coroutines.launch

class HogarFragment : Fragment() {
    private var _binding: FragmentHogarBinding? = null
    private val binding get() = _binding!!
    private val membersAdapter = HouseMemberAdapter()
    private lateinit var invitesAdapter: PendingInviteAdapter
    private var showHome = true
    private var pendingInvites: List<PendingInviteDto> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHogarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AbonvaSafeArea.protectTop(binding.headerRail)
        invitesAdapter = PendingInviteAdapter(
            onAccept = { invite -> respondInvite(invite, accept = true) },
            onDecline = { invite -> respondInvite(invite, accept = false) },
        )
        binding.houseMembersList.layoutManager = LinearLayoutManager(requireContext())
        binding.houseMembersList.adapter = membersAdapter
        binding.pendingInvitesList.layoutManager = LinearLayoutManager(requireContext())
        binding.pendingInvitesList.adapter = invitesAdapter

        binding.spaceToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            showHome = checkedId == binding.homeSpaceButton.id
            bindData()
        }
        binding.createSpaceButton.setOnClickListener { createHomeSpace() }
        binding.inviteMemberButton.setOnClickListener { openInvite() }
        binding.settleButton.setOnClickListener { settle() }
        bindData()
        loadInvites()
    }

    fun bindData() {
        val host = activity as? MainActivity ?: return
        if (_binding == null) return

        val space = selectedSpace(host.spaces)
        binding.hogarSubtitle.text = if (showHome) {
            "Espacios compartidos · liquidaciones claras"
        } else {
            "Tu espacio personal y suscripciones propias"
        }

        val homeMissing = showHome && host.spaces.none { it.kind.equals("HOME", ignoreCase = true) }
        binding.hogarWizardCard.visibility =
            if (homeMissing && pendingInvites.isEmpty()) View.VISIBLE else View.GONE
        binding.wizardPrimaryButton.text =
            if (pendingInvites.isNotEmpty()) "Revisar invitaciones" else "Crear espacio HOME"
        binding.wizardPrimaryButton.setOnClickListener {
            if (pendingInvites.isNotEmpty()) {
                binding.invitesCard.visibility = View.VISIBLE
            } else {
                createHomeSpace()
            }
        }

        if (space == null) {
            binding.spaceBalanceAmount.text = "— €"
            binding.spaceBalanceHint.text = if (showHome) {
                "Crea un espacio HOME o acepta una invitación para empezar."
            } else {
                "No hay espacio personal visible todavía."
            }
            membersAdapter.submit(emptyList())
            binding.membersEmpty.visibility = View.VISIBLE
            binding.houseMembersList.visibility = View.GONE
            binding.inviteMemberButton.isEnabled = false
            binding.settleButton.isEnabled = false
            binding.createSpaceButton.isEnabled = showHome
            binding.settlementCard.visibility = View.GONE
        } else {
            binding.hogarWizardCard.visibility = View.GONE
            binding.spaceBalanceAmount.text = formatEuro(requireContext(), space.sharedMonthlyEstimate)
            binding.spaceBalanceHint.text = "${space.name} · ${space.kind} · owner ${space.ownerName}"
            val activeMembers = space.members.filter { it.status.equals("ACTIVE", ignoreCase = true) }
            membersAdapter.submit(
                activeMembers.map { m ->
                    Triple(
                        m.displayName,
                        "${m.role} · ${m.email}",
                        "${m.sharePercent.toInt()} %\n${formatEuro(requireContext(), space.sharedMonthlyEstimate * m.sharePercent / 100.0)}",
                    )
                },
            )
            binding.membersEmpty.visibility = if (activeMembers.isEmpty()) View.VISIBLE else View.GONE
            binding.houseMembersList.visibility = if (activeMembers.isEmpty()) View.GONE else View.VISIBLE
            binding.inviteMemberButton.isEnabled = showHome && space.kind.equals("HOME", ignoreCase = true)
            binding.settleButton.isEnabled = showHome && space.kind.equals("HOME", ignoreCase = true)
            binding.createSpaceButton.isEnabled = showHome && host.spaces.none { it.kind.equals("HOME", ignoreCase = true) }
        }

        invitesAdapter.submit(pendingInvites)
        binding.invitesCard.visibility = if (pendingInvites.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun selectedSpace(spaces: List<SpaceDto>): SpaceDto? {
        return if (showHome) {
            spaces.firstOrNull { it.kind.equals("HOME", ignoreCase = true) }
                ?: spaces.firstOrNull { !it.kind.equals("PERSONAL", ignoreCase = true) }
        } else {
            spaces.firstOrNull { it.kind.equals("PERSONAL", ignoreCase = true) }
                ?: spaces.firstOrNull()
        }
    }

    private fun loadInvites() {
        val host = activity as? MainActivity ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                pendingInvites = NetworkModule.api.spaceInvites(host.authHeader)
                bindData()
            } catch (_: Exception) {
                pendingInvites = emptyList()
                bindData()
            }
        }
    }

    private fun createHomeSpace() {
        val host = activity as? MainActivity ?: return
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Nombre del hogar"
            setText("Mi hogar")
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Crear espacio HOME")
            .setView(input)
            .setPositiveButton("Crear") { _, _ ->
                val name = input.text?.toString()?.trim().orEmpty().ifBlank { "Mi hogar" }
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        NetworkModule.api.createSpace(host.authHeader, SpaceRequest(name, "HOME"))
                        host.refreshAll {
                            Toast.makeText(requireContext(), "Espacio creado", Toast.LENGTH_SHORT).show()
                            bindData()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), e.message ?: "No se pudo crear", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun openInvite() {
        val host = activity as? MainActivity ?: return
        val space = selectedSpace(host.spaces)
        if (space == null || !space.kind.equals("HOME", ignoreCase = true)) {
            Toast.makeText(requireContext(), "Crea un espacio HOME primero", Toast.LENGTH_SHORT).show()
            return
        }
        val sheet = SheetInviteBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheet.root)

        fun refreshEnabled() {
            val email = sheet.inviteEmailInput.text?.toString().orEmpty()
            sheet.sendInviteButton.isEnabled = email.contains("@") && email.length > 4
        }
        refreshEnabled()
        sheet.inviteEmailInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = refreshEnabled()
            override fun afterTextChanged(s: Editable?) = Unit
        })

        sheet.sendInviteButton.setOnClickListener {
            val email = sheet.inviteEmailInput.text?.toString()?.trim().orEmpty()
            if (!email.contains("@")) return@setOnClickListener
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    NetworkModule.api.addSpaceMember(
                        host.authHeader,
                        space.id,
                        MemberRequest(email = email, role = "EDITOR", sharePercent = 50.0),
                    )
                    dialog.dismiss()
                    host.refreshAll {
                        Toast.makeText(requireContext(), "Invitación enviada a $email", Toast.LENGTH_SHORT).show()
                        bindData()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), e.message ?: "No se pudo invitar", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun respondInvite(invite: PendingInviteDto, accept: Boolean) {
        val host = activity as? MainActivity ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (accept) {
                    NetworkModule.api.acceptSpaceInvite(host.authHeader, invite.spaceId)
                } else {
                    NetworkModule.api.declineSpaceInvite(host.authHeader, invite.spaceId)
                }
                host.refreshAll {
                    loadInvites()
                    Toast.makeText(
                        requireContext(),
                        if (accept) "Invitación aceptada" else "Invitación rechazada",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "No se pudo responder", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun settle() {
        val host = activity as? MainActivity ?: return
        val space = selectedSpace(host.spaces)
        if (space == null || !space.kind.equals("HOME", ignoreCase = true)) {
            Toast.makeText(requireContext(), "No hay hogar compartido", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = NetworkModule.api.settlement(host.authHeader, space.id)
                binding.settlementCard.visibility = View.VISIBLE
                binding.settlementNarrative.text = result.narrative.ifBlank { "Sin transferencias pendientes" }
                binding.settlementTransfers.text = if (result.transfers.isEmpty()) {
                    "Todo equilibrado este mes."
                } else {
                    result.transfers.joinToString("\n") {
                        "${it.fromMember} → ${it.toMember}: ${formatEuro(requireContext(), it.amount)}"
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.message ?: "Liquidación fallida", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
