package tg.oualoumi.djeupisne.bumayeapp.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import tg.oualoumi.djeupisne.bumayeapp.R
import tg.oualoumi.djeupisne.bumayeapp.models.Client
import tg.oualoumi.djeupisne.bumayeapp.utils.Validator
import java.text.NumberFormat
import java.util.Locale

class ClientAdapter(
    private var clients: List<Client>,
    private val onItemClick: (Client) -> Unit,
    private val onItemLongClick: (Client) -> Unit
) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    private val currencyFormat = NumberFormat.getNumberInstance(Locale.FRANCE)
    private var selectedClient: Client? = null
    private lateinit var context: Context

    private val avatarColors = listOf(
        "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
        "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"
    )

    inner class ClientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNom: TextView = itemView.findViewById(R.id.tvNom)
        val tvTelephone: TextView = itemView.findViewById(R.id.tvTelephone)
        val tvDateCommande: TextView = itemView.findViewById(R.id.tvDateCommande)
        val tvDateLivraison: TextView = itemView.findViewById(R.id.tvDateLivraison)
        val tvAvance: TextView = itemView.findViewById(R.id.tvAvance)
        val tvReste: TextView = itemView.findViewById(R.id.tvReste)
        val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
        val tvAvatar: TextView = itemView.findViewById(R.id.tvAvatar)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val cardView: View = itemView.findViewById(R.id.cardClient)

        init {
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(clients[position])
                }
            }

            itemView.setOnLongClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemLongClick(clients[position])
                    true
                } else {
                    false
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        context = parent.context
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val client = clients[position]
        val isSelected = selectedClient?.id == client.id

        holder.tvNom.text = client.nomPrenoms
        holder.tvTelephone.text = client.telephone
        holder.tvDateCommande.text = formatDate(client.dateCommande)
        holder.tvDateLivraison.text = formatDate(client.dateLivraison)

        holder.tvAvance.text = "${currencyFormat.format(client.avance)} FCFA"
        holder.tvReste.text = "${currencyFormat.format(client.reste)} FCFA"
        holder.tvTotal.text = "${currencyFormat.format(client.sommeTotale)} FCFA"

        holder.tvAvatar.text = getInitials(client.nomPrenoms)

        val colorIndex = client.id % avatarColors.size
        val avatarColor = Color.parseColor(avatarColors[colorIndex])
        holder.tvAvatar.setBackgroundColor(avatarColor)

        val (statusText, _) = getClientStatus(client)
        holder.tvStatus.text = statusText
        holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.white))

        val badgeColor = when {
            client.reste == 0.0 -> ContextCompat.getColor(context, R.color.status_paid)
            client.reste > 0 && Validator.isPastDate(client.dateLivraison) ->
                ContextCompat.getColor(context, R.color.status_overdue)
            client.reste > 0 -> ContextCompat.getColor(context, R.color.status_pending)
            else -> ContextCompat.getColor(context, R.color.status_unknown)
        }

        holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rounded)
        holder.tvStatus.background.setTint(badgeColor)

        if (isSelected) {
            holder.cardView.setBackgroundColor(
                ContextCompat.getColor(context, R.color.selected_item_background)
            )
            holder.cardView.elevation = 8f
        } else {
            holder.cardView.setBackgroundColor(Color.TRANSPARENT)
            holder.cardView.elevation = 2f
        }

        updateAmountColors(holder, client)
    }

    override fun getItemCount(): Int = clients.size

    fun updateData(newClients: List<Client>) {
        clients = newClients
        notifyDataSetChanged()
    }

    fun setSelectedClient(client: Client?) {
        val previousSelected = selectedClient
        selectedClient = client

        previousSelected?.let { oldClient ->
            val oldPosition = clients.indexOfFirst { it.id == oldClient.id }
            if (oldPosition != -1) notifyItemChanged(oldPosition)
        }

        selectedClient?.let { newClient ->
            val newPosition = clients.indexOfFirst { it.id == newClient.id }
            if (newPosition != -1) notifyItemChanged(newPosition)
        }
    }

    fun clearSelection() {
        selectedClient?.let { client ->
            val position = clients.indexOfFirst { it.id == client.id }
            selectedClient = null
            if (position != -1) notifyItemChanged(position)
        }
    }

    fun getSelectedClient(): Client? = selectedClient

    private fun getInitials(fullName: String): String {
        return fullName.split(" ")
            .filter { it.isNotBlank() }
            .mapNotNull { it.firstOrNull()?.toString() }
            .take(2)
            .joinToString("")
            .uppercase()
    }

    private fun formatDate(date: String): String {
        return if (date.isBlank()) "Non définie" else date
    }

    private fun getClientStatus(client: Client): Pair<String, Int> {
        return when {
            client.reste == 0.0 -> Pair("Payé", R.color.status_paid)
            client.reste > 0 && Validator.isPastDate(client.dateLivraison) ->
                Pair("En retard", R.color.status_overdue)
            client.reste > 0 -> Pair("En attente", R.color.status_pending)
            else -> Pair("Inconnu", R.color.status_unknown)
        }
    }

    private fun updateAmountColors(holder: ClientViewHolder, client: Client) {
        val resteColor = when {
            client.reste == 0.0 -> R.color.green_500
            client.reste > 0 && Validator.isPastDate(client.dateLivraison) -> R.color.red_500
            client.reste > 0 -> R.color.orange_500
            else -> R.color.gray_500
        }
        holder.tvReste.setTextColor(ContextCompat.getColor(context, resteColor))

        if (Validator.isPastDate(client.dateLivraison)) {
            holder.tvDateLivraison.setTextColor(ContextCompat.getColor(context, R.color.red_500))
        }
    }

    fun getCurrentList(): List<Client> = clients
}