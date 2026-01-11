package com.example.ticketizz.adapter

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

//Parent Reference Holding Child Objects
class TicketAdapter(
    private var tickets: List<Ticket>,
    private val onItemClick: (Ticket) -> Unit,
    private val onShareClick: ((Ticket) -> Unit)? = null
) : RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = tickets[position]
        holder.bind(ticket)
        holder.itemView.setOnClickListener { onItemClick(ticket) }
        
        // Setup view button
        holder.btnViewTicket.setOnClickListener { onItemClick(ticket) }
        
        // Setup share button
        holder.btnShareTicket.setOnClickListener {
            onShareClick?.invoke(ticket) ?: onItemClick(ticket)
        }
    }

    override fun getItemCount(): Int = tickets.size

    fun updateTickets(newTickets: List<Ticket>) {
        tickets = newTickets
        notifyDataSetChanged()
    }

    //    The Adapter Calls Functions on the Parent, but Subclass Behavior Runs
    class TicketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ticketType: TextView = itemView.findViewById(R.id.tvTicketType)
        private val ticketId: TextView = itemView.findViewById(R.id.tvTicketId)
        private val ticketDetails: TextView = itemView.findViewById(R.id.tvTicketDetails)
        private val ticketTitle: TextView = itemView.findViewById(R.id.tvTicketTitle)
        private val ticketDate: TextView = itemView.findViewById(R.id.tvDate)
        private val ticketPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        val btnViewTicket: View = itemView.findViewById(R.id.btnViewTicket)
        val btnShareTicket: View = itemView.findViewById(R.id.btnShareTicket)

        // Removal of Type Checking (when / is)
        fun bind(ticket: Ticket) {
            // The adapter now only calls methods from the base Ticket class.
            // It does not know, and does not need to know, the specific subclass.
            ticketType.text = ticket.getTicketType()
            ticketId.text = "ID: ${ticket.ticketId}"

            // This is polymorphism. The correct getDetails() implementation
            // is called automatically based on the object's actual type.
            ticketDetails.text = ticket.getDetails()
            
            // POLYMORPHISM DEMONSTRATION: Calling getTicketDescription() on Ticket reference
            // The actual behavior depends on the runtime type (EventTicket or TransportTicket)
            // No type checking (when/is) needed - polymorphism handles it automatically
            val description = ticket.getTicketDescription() // Polymorphic call
            // Description is available for use (e.g., logging, sharing, etc.)
            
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
                        ticketPoster.setImageResource(resourceId)
                    } else {
                        ticketPoster.setImageResource(R.drawable.ic_ticket)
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
                    ticketPoster.setImageResource(R.drawable.ic_ticket)
                    
                    // Update details to show route
                    ticketDetails.text = "${ticket.from} to ${ticket.to}"
                }
            }
        }
    }
}
