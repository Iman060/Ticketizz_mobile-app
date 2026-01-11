package com.example.ticketizz.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.model.Event // Correct import

class EventAdapter(
    private var events: List<Event>,
    private val onItemClick: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        holder.bind(event)
        holder.itemView.setOnClickListener { onItemClick(event) }
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<Event>) {
        this.events = newEvents
        notifyDataSetChanged()
    }

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val eventPoster: ImageView = itemView.findViewById(R.id.ivEventImage) // Corrected ID to match XML
        private val eventTitle: TextView = itemView.findViewById(R.id.tvEventTitle) // Corrected ID to match XML
        private val eventDate: TextView = itemView.findViewById(R.id.tvEventDate) // Corrected ID to match XML
        private val eventLocation: TextView = itemView.findViewById(R.id.tvEventLocation) // Corrected ID to match XML

        fun bind(event: Event) {
            eventTitle.text = event.title
            eventDate.text = "${event.date} at ${event.time}"
            eventLocation.text = event.location

            val context = itemView.context
            val resourceId = context.resources.getIdentifier(event.posterImage, "drawable", context.packageName)
            if (resourceId != 0) {
                eventPoster.setImageResource(resourceId)
            } else {
                eventPoster.setImageResource(R.drawable.ic_lock) // Fallback image
            }
        }
    }
}
