package com.example.ticketizz.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.TypeParceler
//                  ENUM CONSTANT
enum class EventCategory {
    MUSIC, FOOTBALL, BASKETBALL, THEATRE, SPORTS
}

object EventCategoryParceler : kotlinx.parcelize.Parceler<EventCategory> {
    override fun create(parcel: android.os.Parcel): EventCategory {
        return try {
            EventCategory.valueOf(parcel.readString() ?: "MUSIC")
        } catch (e: Exception) {
            EventCategory.MUSIC
        }
    }

    override fun EventCategory.write(parcel: android.os.Parcel, flags: Int) {
        parcel.writeString(this.name)
    }
}

@Parcelize
@TypeParceler<EventCategory, EventCategoryParceler>
data class Event(
    val id: String,
    val title: String,
    val date: String,
    val time: String,
    val location: String,
    val description: String,
    val category: EventCategory,//         ENUM
    val posterImage: String,
    val price: Double
) : Parcelable

@Parcelize
data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String
) : Parcelable

@Parcelize
sealed class Ticket( //             SUPER
    open val ticketId: String,
    open val purchaseDate: String
) : Parcelable {
    abstract fun getTicketType(): String
    abstract fun getDetails(): String
    
    // Polymorphic method: declared in superclass, overridden in subclasses
    open fun getTicketDescription(): String {//   <----------------------------OVERRIDE
        return "Ticket ID: $ticketId, Purchased: $purchaseDate"
    }
}

@Parcelize
data class EventTicket(//             SUBLASS
    override val ticketId: String,
    override val purchaseDate: String,
    val event: Event,
    val seatInfo: String,
    val qrCodeText: String
) : Ticket(ticketId, purchaseDate) {
    override fun getTicketType(): String = "Event Ticket"
    override fun getDetails(): String = "Event: ${event.title}\nSeat: $seatInfo"
    
    // Override polymorphic method - returns event-specific description
    override fun getTicketDescription(): String {//   <----------------------------OVERRIDE
        return "Event Ticket for ${event.title} on ${event.date}. Seat: $seatInfo. QR Code: $qrCodeText"
    }
}

@Parcelize
data class TransportTicket(//             SUBLASS
    override val ticketId: String,
    override val purchaseDate: String,
    val from: String,
    val to: String,
    val transportType: String
) : Ticket(ticketId, purchaseDate) {
    override fun getTicketType(): String = "Transport Ticket"
    override fun getDetails(): String = "From: $from\nTo: $to\nType: $transportType"
    
    // Override polymorphic method - returns transport-specific description
    override fun getTicketDescription(): String {//   <----------------------------OVERRIDE
        return "Transport Ticket: $transportType from $from to $to. Ticket ID: $ticketId"
    }
}

@Parcelize
data class CartItem(
    val event: Event,
    var quantity: Int
) : Parcelable {
    val totalPrice: Double
        get() = event.price * quantity
}
