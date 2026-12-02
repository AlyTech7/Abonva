package com.abonva.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.abonva.app.data.PendingInviteDto
import com.abonva.app.data.SubscriptionDto
import com.abonva.app.databinding.ItemCopilotMessageBinding
import com.abonva.app.databinding.ItemHouseMemberBinding
import com.abonva.app.databinding.ItemIntelScoreBinding
import com.abonva.app.databinding.ItemPendingInviteBinding
import com.abonva.app.databinding.ItemSubscriptionBinding
import com.abonva.app.databinding.ItemUpcomingChargeBinding

data class SubRow(
    val sub: SubscriptionDto,
    val name: String,
    val meta: String,
    val price: String,
)

class SubscriptionAdapter(
    private var items: List<SubRow> = emptyList(),
    private val onClick: (SubscriptionDto) -> Unit = {},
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
