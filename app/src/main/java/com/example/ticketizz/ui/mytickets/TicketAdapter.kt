package com.example.ticketizz.ui.mytickets

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import com.example.ticketizz.model.TransportTicket

class TicketAdapter(
    private var tickets: List<Ticket>,
    private val onItemClick: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = tickets[position]
        holder.bind(ticket)
        holder.itemView.setOnClickListener { onItemClick(ticket) }
    }

    override fun getItemCount(): Int = tickets.size

    fun updateTickets(newTickets: List<Ticket>) {
        this.tickets = newTickets
        notifyDataSetChanged()
    }

    class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ticketType: TextView = itemView.findViewById(R.id.tvTicketType)
        private val ticketId: TextView = itemView.findViewById(R.id.tvTicketId)
        private val ticketDetails: TextView = itemView.findViewById(R.id.tvTicketDetails)
        private val ticketTitle: TextView = itemView.findViewById(R.id.tvTicketTitle)
        private val ticketDate: TextView = itemView.findViewById(R.id.tvDate)
        private val eventPoster: ImageView = itemView.findViewById(R.id.ivPoster)

        fun bind(ticket: Ticket) {
            ticketType.text = ticket.getTicketType()
            ticketId.text = "ID: ${ticket.ticketId}"

            // This is polymorphism in action. It calls the correct getDetails()
            // implementation based on the actual object type.
            ticketDetails.text = ticket.getDetails()

            // Handle different ticket types for images and titles
            when (ticket) {
                is EventTicket -> {
                    // Set event title
                    ticketTitle.text = ticket.event.title
                    
                    // Set event date
                    ticketDate.text = "${ticket.event.date} at ${ticket.event.time}"
                    
                    // Load event poster image
                    val context = itemView.context
                    val resourceId = context.resources.getIdentifier(
                        ticket.event.posterImage, 
                        "drawable", 
                        context.packageName
                    )
                    if (resourceId != 0) {
                        eventPoster.setImageResource(resourceId)
                    } else {
                        eventPoster.setImageResource(R.drawable.ic_ticket)
                    }
                    
                    // Update details to show seat info
                    ticketDetails.text = "Seat: ${ticket.seatInfo}"
                }
                is TransportTicket -> {
                    // Set transport title
                    ticketTitle.text = "${ticket.transportType} Ticket"
                    
                    // Set route info
                    ticketDate.text = "${ticket.from} → ${ticket.to}"
                    
                    // Use transport icon
                    eventPoster.setImageResource(R.drawable.ic_ticket)
                    
                    // Update details to show route
                    ticketDetails.text = "${ticket.from} to ${ticket.to}"
                }
            }
        }
    }
}
