package com.abonva.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.abonva.app.data.AlertDto
import com.abonva.app.data.BankDetectedDto
import com.abonva.app.data.CrisisStepDto
import com.abonva.app.data.PendingInviteDto
import com.abonva.app.data.SubscriptionDto
import com.abonva.app.databinding.ItemAlertBinding
import com.abonva.app.databinding.ItemBankDetectedBinding
import com.abonva.app.databinding.ItemCopilotMessageBinding
import com.abonva.app.databinding.ItemHouseMemberBinding
import com.abonva.app.databinding.ItemIntelScoreBinding
import com.abonva.app.databinding.ItemPendingInviteBinding
import com.abonva.app.databinding.ItemPlanStepBinding
import com.abonva.app.databinding.ItemSubscriptionBinding
import com.abonva.app.databinding.ItemUpcomingChargeBinding
import com.abonva.app.formatEuro

data class SubRow(
    val sub: SubscriptionDto,
    val name: String,
    val meta: String,
    val price: String,
)

class SubscriptionAdapter(
    private var items: List<SubRow> = emptyList(),
    private val onClick: (SubscriptionDto) -> Unit = {},
    private val onPauseClick: (SubscriptionDto) -> Unit = {},
    private val onLongClick: (SubscriptionDto) -> Boolean = { false },
) : RecyclerView.Adapter<SubscriptionAdapter.VH>() {
    class VH(val b: ItemSubscriptionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemSubscriptionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = items[position]
        holder.b.providerName.text = row.name
        holder.b.providerMeta.text = row.meta
        holder.b.monthlyPrice.text = row.price
        holder.b.providerInitial.text = row.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        val paused = row.sub.status.equals("PAUSED", true)
        holder.b.pauseButton.text = if (paused) "Activar" else "Pausar"
        holder.b.pauseButton.visibility =
            if (row.sub.status.equals("CANCELLED", true)) View.GONE else View.VISIBLE
        holder.b.pauseButton.setOnClickListener { onPauseClick(row.sub) }
        holder.b.root.setOnClickListener { onClick(row.sub) }
        holder.b.root.setOnLongClickListener { onLongClick(row.sub) }
    }

    fun submit(data: List<SubRow>) {
        items = data
        notifyDataSetChanged()
    }
}

class UpcomingChargeAdapter(
    private var items: List<Triple<String, String, String>> = emptyList(),
) : RecyclerView.Adapter<UpcomingChargeAdapter.VH>() {
    class VH(val b: ItemUpcomingChargeBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemUpcomingChargeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val (date, provider, amount) = items[position]
        holder.b.chargeDate.text = date
        holder.b.chargeProvider.text = provider
        holder.b.chargeAmount.text = amount
    }

    fun submit(data: List<Triple<String, String, String>>) {
        items = data
        notifyDataSetChanged()
    }
}

class IntelScoreAdapter(
    private var items: List<Triple<String, String, String>> = emptyList(),
) : RecyclerView.Adapter<IntelScoreAdapter.VH>() {
    class VH(val b: ItemIntelScoreBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemIntelScoreBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val (score, name, desc) = items[position]
        holder.b.scoreValue.text = score
        holder.b.scoreName.text = name
        holder.b.scoreDescription.text = desc
    }

    fun submit(data: List<Triple<String, String, String>>) {
        items = data
        notifyDataSetChanged()
    }
}

class HouseMemberAdapter(
    private var items: List<Triple<String, String, String>> = emptyList(),
) : RecyclerView.Adapter<HouseMemberAdapter.VH>() {
    class VH(val b: ItemHouseMemberBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemHouseMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val (name, payment, share) = items[position]
        holder.b.memberName.text = name
        holder.b.memberPayment.text = payment
        holder.b.memberShare.text = share
        holder.b.memberInitial.text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }

    fun submit(data: List<Triple<String, String, String>>) {
        items = data
        notifyDataSetChanged()
    }
}

data class CopilotMessage(val author: String, val body: String)

class CopilotMessageAdapter(
    private var items: List<CopilotMessage> = emptyList(),
) : RecyclerView.Adapter<CopilotMessageAdapter.VH>() {
    class VH(val b: ItemCopilotMessageBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCopilotMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = items[position]
        holder.b.messageAuthor.text = row.author
        holder.b.messageBody.text = row.body
    }

    fun submit(data: List<CopilotMessage>) {
        items = data
        notifyDataSetChanged()
    }
}

class AlertAdapter(
    private var items: List<AlertDto> = emptyList(),
) : RecyclerView.Adapter<AlertAdapter.VH>() {
    class VH(val b: ItemAlertBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemAlertBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = items[position]
        holder.b.alertName.text = a.name
        holder.b.alertMeta.text = "${a.severity} · ${if (a.daysUntil <= 0) "hoy" else "en ${a.daysUntil}d"}"
        holder.b.alertMessage.text = a.message
    }

    fun submit(data: List<AlertDto>) {
        items = data
        notifyDataSetChanged()
    }
}

class BankDetectedAdapter(
    private var items: List<BankDetectedDto> = emptyList(),
) : RecyclerView.Adapter<BankDetectedAdapter.VH>() {
    class VH(val b: ItemBankDetectedBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemBankDetectedBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.b.detectedMerchant.text = d.merchant
        holder.b.detectedMeta.text = buildString {
            append(formatEuro(holder.itemView.context, d.typicalAmount))
            append(" · ${d.occurrences} mov.")
            append(" · próx. ${d.nextLikelyDate}")
        }
    }

    fun submit(data: List<BankDetectedDto>) {
        items = data
        notifyDataSetChanged()
    }
}

class PlanStepAdapter(
    private val onPause: (Long) -> Unit,
    private val onCancel: (Long) -> Unit,
    private var items: List<CrisisStepDto> = emptyList(),
) : RecyclerView.Adapter<PlanStepAdapter.VH>() {
    class VH(val b: ItemPlanStepBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPlanStepBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val step = items[position]
        holder.b.stepIndex.text = String.format("%02d", position + 1)
        holder.b.stepTitle.text = "${step.name} · ${step.action}"
        holder.b.stepDetail.text = "${step.reason} · ${formatEuro(holder.itemView.context, step.monthlySaving)}/mes"
        val pauseLike = step.action.contains("pause", true) ||
            step.action.contains("paus", true)
        val cancelLike = step.action.contains("cancel", true) ||
            step.action.contains("baja", true) ||
            step.action.contains("cort", true)
        holder.b.stepPauseButton.isEnabled = pauseLike
        holder.b.stepCancelButton.isEnabled = cancelLike
        holder.b.stepPauseButton.alpha = if (pauseLike) 1f else 0.45f
        holder.b.stepCancelButton.alpha = if (cancelLike) 1f else 0.45f
        holder.b.stepPauseButton.setOnClickListener { onPause(step.subscriptionId) }
        holder.b.stepCancelButton.setOnClickListener { onCancel(step.subscriptionId) }
    }

    fun submit(data: List<CrisisStepDto>) {
        items = data
        notifyDataSetChanged()
    }
}

class PendingInviteAdapter(
    private var items: List<PendingInviteDto> = emptyList(),
    private val onAccept: (PendingInviteDto) -> Unit,
    private val onDecline: (PendingInviteDto) -> Unit,
) : RecyclerView.Adapter<PendingInviteAdapter.VH>() {
    class VH(val b: ItemPendingInviteBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPendingInviteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val invite = items[position]
        holder.b.inviteSpaceName.text = invite.spaceName
        holder.b.inviteMeta.text = "Estado: ${invite.status}"
        holder.b.acceptInviteButton.setOnClickListener { onAccept(invite) }
        holder.b.declineInviteButton.setOnClickListener { onDecline(invite) }
    }

    fun submit(data: List<PendingInviteDto>) {
        items = data
        notifyDataSetChanged()
    }
}
