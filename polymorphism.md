# Polymorphism in Ticketizz

## Definition

Polymorphism is an object-oriented programming concept where a method declared in a superclass can be overridden in subclasses, and when you call that method on a superclass reference, the actual behavior depends on the runtime type of the object (which subclass it actually is). This means you can write code that works with the superclass type, but each subclass provides its own specific implementation.

## Implementation Details

### Superclass
- **Ticket** (sealed class in `com.example.ticketizz.model.Models.kt`)

### Subclasses
- **EventTicket** - Represents tickets for events (concerts, sports, etc.)
- **TransportTicket** - Represents tickets for transportation (bus, train, etc.)

### Overridden Method
- **`getTicketDescription(): String`**
  - Declared as `open` in the `Ticket` superclass
  - Overridden in `EventTicket` to return event-specific description
  - Overridden in `TransportTicket` to return transport-specific description

## Code Structure

### Superclass Declaration
```kotlin
sealed class Ticket(
    open val ticketId: String,
    open val purchaseDate: String
) : Parcelable {
    abstract fun getTicketType(): String
    abstract fun getDetails(): String
    
    open fun getTicketDescription(): String {
        return "Ticket ID: $ticketId, Purchased: $purchaseDate"
    }
}
```

### Subclass Overrides

**EventTicket:**
```kotlin
override fun getTicketDescription(): String {
    return "Event Ticket for ${event.title} on ${event.date}. Seat: $seatInfo. QR Code: $qrCodeText"
}
```

**TransportTicket:**
```kotlin
override fun getTicketDescription(): String {
    return "Transport Ticket: $transportType from $from to $to. Ticket ID: $ticketId"
}
```

## Runtime Behavior Explanation

When you have a list of `Ticket` references that actually contain `EventTicket` and `TransportTicket` objects:

```kotlin
val tickets: List<Ticket> = listOf(
    EventTicket(
        ticketId = "TICKET-001",
        purchaseDate = "2024-07-20",
        event = someEvent,
        seatInfo = "A12",
        qrCodeText = "QR-001"
    ),  // Actual object is EventTicket
    TransportTicket(
        ticketId = "TICKET-002",
        purchaseDate = "2024-07-21",
        from = "Airport",
        to = "City Center",
        transportType = "Bus"
    )  // Actual object is TransportTicket
)
```

Calling `getTicketDescription()` on each `Ticket` reference:

```kotlin
tickets.forEach { ticket ->
    val description = ticket.getTicketDescription()
}
```

**What happens:**
1. For the first ticket (which is actually an `EventTicket`), the `EventTicket`'s version of `getTicketDescription()` is called, returning the event-specific description.
2. For the second ticket (which is actually a `TransportTicket`), the `TransportTicket`'s version of `getTicketDescription()` is called, returning the transport-specific description.

**Key Point:** The code doesn't need to check the type using `when` or `if` statements. The correct method is automatically called based on the actual object type at runtime. This is polymorphism in action - one method call, different behaviors depending on the actual object type.

## Usage in Application

The polymorphic method is used in:
1. **TicketAdapter** (`com.example.ticketizz.adapter.TicketAdapter.kt`) - In the `bind()` method, `getTicketDescription()` is called on `Ticket` references without type checking.
2. **MyTicketsFragment** (`com.example.ticketizz.ui.tickets.MyTicketsFragment.kt`) - Demonstrates polymorphism by creating a list of `Ticket` objects and calling `getTicketDescription()` on each, with behavior automatically determined by the runtime type.

