# Ticketizz App - Final Exam Questions & Answers

This document covers all OOP concepts, polymorphism, database usage, API integration, enum constants, and related topics used in the Ticketizz Android application.

---

## 📚 TABLE OF CONTENTS

1. [Object-Oriented Programming (OOP) Concepts](#1-object-oriented-programming-oop-concepts)
2. [Polymorphism](#2-polymorphism)
3. [Database (SQLite)](#3-database-sqlite)
4. [API Integration](#4-api-integration)
5. [Enum Constants](#5-enum-constants)
6. [Design Patterns](#6-design-patterns)
7. [Data Classes and Sealed Classes](#7-data-classes-and-sealed-classes)
8. [Error Handling](#8-error-handling)

---

## 1. OBJECT-ORIENTED PROGRAMMING (OOP) CONCEPTS

### Q1.1: What OOP concepts are used in this app? List and explain each.

**Answer:**

The Ticketizz app uses the following OOP concepts:

1. **Classes**: The app defines multiple classes:
   - `Event` - Represents an event with properties (id, title, date, location, price, etc.)
   - `User` - Represents a user with properties (id, name, email, password)
   - `CartItem` - Represents an item in the shopping cart
   - `DatabaseHelper` - Manages SQLite database operations
   - Activities (`MainActivity`, `LoginActivity`, `HomeActivity`, etc.)
   - Fragments (`HomeFragment`, `CartFragment`, `MyTicketsFragment`, etc.)

2. **Inheritance**: 
   - `Ticket` is a sealed class (superclass)
   - `EventTicket` extends `Ticket`
   - `TransportTicket` extends `Ticket`
   - Activities extend `AppCompatActivity`
   - Fragments extend `Fragment`

3. **Encapsulation**:
   - Private fields in classes (e.g., `private val cartItems` in `CartManager`)
   - Public methods to access/modify data (getters/setters)
   - Data hiding through access modifiers

4. **Polymorphism**: (See detailed section below)

5. **Abstraction**:
   - Abstract methods in `Ticket` class (`getTicketType()`, `getDetails()`)
   - Interface `EventsApiService` defines contract without implementation

6. **Data Classes**:
   - `Event`, `User`, `CartItem`, `EventTicket`, `TransportTicket` are data classes
   - Automatically provide `equals()`, `hashCode()`, `toString()`, `copy()`

---

### Q1.2: Where is inheritance used in this app?

**Answer:**

Inheritance is used in the following places:

1. **Ticket Hierarchy** (`app/src/main/java/com/example/ticketizz/model/Models.kt`):
   ```kotlin
   sealed class Ticket(...) : Parcelable {
       // Superclass
   }
   
   data class EventTicket(...) : Ticket(...) {
       // Subclass 1
   }
   
   data class TransportTicket(...) : Ticket(...) {
       // Subclass 2
   }
   ```

2. **Android Components**:
   - All Activities extend `AppCompatActivity`
   - All Fragments extend `Fragment`
   - `DatabaseHelper` extends `SQLiteOpenHelper`

3. **Adapter Classes**:
   - `EventAdapter`, `TicketAdapter`, `CartAdapter` extend `RecyclerView.Adapter`

**Location in code:**
- `Models.kt` - Ticket class hierarchy
- All Activity files (e.g., `MainActivity.kt`, `LoginActivity.kt`)
- All Fragment files (e.g., `HomeFragment.kt`, `CartFragment.kt`)

---

### Q1.3: Where is encapsulation used in this app?

**Answer:**

Encapsulation is used throughout the app:

1. **CartManager** (`app/src/main/java/com/example/ticketizz/data/CartManager.kt`):
   ```kotlin
   object CartManager {
       private val cartItems = mutableListOf<CartItem>()  // Private field
       
       fun getCartItems(): List<CartItem> {  // Public getter
           return cartItems.toList()
       }
   }
   ```

2. **UserSession** (`app/src/main/java/com/example/ticketizz/data/UserSession.kt`):
   ```kotlin
   object UserSession {
       private lateinit var prefs: SharedPreferences  // Private field
       
       fun getCurrentUserId(): String? {  // Public method
           return prefs.getString(KEY_USER_ID, null)
       }
   }
   ```

3. **DatabaseHelper**:
   - Private constants for table/column names
   - Public methods for database operations

**Benefits:**
- Data protection (cart items can't be directly modified)
- Controlled access through methods
- Maintainability and flexibility

---

### Q1.4: What are the main classes in this app and their purposes?

**Answer:**

| Class | Purpose | Location |
|-------|---------|----------|
| `Event` | Represents an event (concerts, sports, etc.) | `Models.kt` |
| `User` | Represents a user account | `Models.kt` |
| `Ticket` | Base class for all ticket types | `Models.kt` |
| `EventTicket` | Ticket for events with seat info | `Models.kt` |
| `TransportTicket` | Ticket for transportation | `Models.kt` |
| `CartItem` | Item in shopping cart | `Models.kt` |
| `DatabaseHelper` | Manages SQLite database | `DatabaseHelper.kt` |
| `CartManager` | Manages shopping cart state | `CartManager.kt` |
| `TicketManager` | Manages purchased tickets | `TicketManager.kt` |
| `UserSession` | Manages user session | `UserSession.kt` |
| `EventsApiService` | API interface for fetching events | `EventsApiService.kt` |
| `EventsApiClient` | Retrofit client for API calls | `EventsApiClient.kt` |

---

## 2. POLYMORPHISM

### Q2.1: What is polymorphism? Explain in simple terms.

**Answer:**

Polymorphism means "many forms." In OOP, it allows objects of different classes to be treated as objects of a common superclass. The specific method that gets executed depends on the actual type of the object at runtime, not the type of the reference variable.

**Simple Example:**
- You have a `List<Ticket>` that contains both `EventTicket` and `TransportTicket` objects
- All objects are stored using the common superclass reference (`Ticket`)
- When you call `getTicketDescription()` on each ticket in a loop, the correct version is automatically called based on the actual object type
- At compile time, it's not known which class each object belongs to
- At runtime, the correct overridden method is executed based on the actual type
- No need to check "if it's EventTicket do this, if TransportTicket do that"

**Standard Pattern:**
Using overridden methods inside a loop is a standard and practical way to apply polymorphism. When objects of different subclasses are stored in the same list and accessed using a loop, the program calls the same method on each object, and the correct implementation is automatically selected at runtime.

---

### Q2.2: What type of polymorphism is used in this app?

**Answer:**

**Runtime Polymorphism (Method Overriding)** is used in this app.

**How it works:**
1. A method is declared in the superclass (`Ticket`)
2. The same method is overridden in subclasses (`EventTicket` and `TransportTicket`)
3. Objects are referenced using the superclass type (`Ticket`)
4. The actual behavior depends on the runtime (subclass) type

---

### Q2.3: Where is polymorphism implemented in this app?

**Answer:**

Polymorphism is implemented in the **Ticket class hierarchy**:

**Location:** `app/src/main/java/com/example/ticketizz/model/Models.kt`

**Superclass:**
```kotlin
sealed class Ticket(
    open val ticketId: String,
    open val purchaseDate: String
) : Parcelable {
    // Polymorphic method declared as open
    open fun getTicketDescription(): String {
        return "Ticket ID: $ticketId, Purchased: $purchaseDate"
    }
}
```

**Subclass 1 - EventTicket:**
```kotlin
data class EventTicket(...) : Ticket(...) {
    // Override the polymorphic method
    override fun getTicketDescription(): String {
        return "Event Ticket for ${event.title} on ${event.date}. Seat: $seatInfo. QR Code: $qrCodeText"
    }
}
```

**Subclass 2 - TransportTicket:**
```kotlin
data class TransportTicket(...) : Ticket(...) {
    // Override the polymorphic method
    override fun getTicketDescription(): String {
        return "Transport Ticket: $transportType from $from to $to. Ticket ID: $ticketId"
    }
}
```

---

### Q2.4: Where is the polymorphic method used in this app?

**Answer:**

The polymorphic method `getTicketDescription()` is used in two places:

1. **TicketAdapter** (`app/src/main/java/com/example/ticketizz/adapter/TicketAdapter.kt`):
   ```kotlin
   fun bind(ticket: Ticket) {
       // Calls getTicketDescription() on Ticket reference
       // Automatically calls EventTicket or TransportTicket version
       ticketDetails.text = ticket.getTicketDescription()
   }
   ```

2. **MyTicketsFragment** (`app/src/main/java/com/example/ticketizz/ui/tickets/MyTicketsFragment.kt`) - **PRIMARY DEMONSTRATION WITH LOOP**:
   ```kotlin
   // List contains Ticket references, but actual objects are EventTicket and TransportTicket
   val allTickets: List<Ticket> = listOf(
       EventTicket(...),      // Stored as Ticket reference, actual type is EventTicket
       TransportTicket(...)   // Stored as Ticket reference, actual type is TransportTicket
   )
   
   // POLYMORPHISM IN LOOP - Standard and practical way to apply polymorphism
   // At compile time, it is not known which class each object belongs to
   // At runtime, the correct overridden method is executed based on the actual type
   allTickets.forEach { ticket ->  // Loop through list of Ticket references
       val description = ticket.getTicketDescription()  // Same method call on each object
       // For EventTicket objects, EventTicket's version is called
       // For TransportTicket objects, TransportTicket's version is called
       android.util.Log.d("Polymorphism", description)
   }
   ```

**Key Points:**
- **Loop Usage**: Polymorphism is demonstrated using a loop (`forEach`), which is the standard and practical way to apply polymorphism
- **Common Superclass Reference**: All objects are accessed through `Ticket` reference type in the list
- **Runtime Behavior**: At compile time, it's not known which class each object belongs to. At runtime, the correct overridden method is executed based on the actual type
- **No Type Checking**: The code doesn't use `when`, `if`, or type casting (`is EventTicket`). The correct method is automatically called based on the object's actual type at runtime

---

### Q2.5: Explain how polymorphism works at runtime in this app, especially in a loop.

**Answer:**

**Runtime Behavior with Loop (Standard Polymorphism Pattern):**

1. **Creating a list with different subclasses:**
   ```kotlin
   val allTickets: List<Ticket> = listOf(
       EventTicket(...),      // Stored as Ticket reference, actual object is EventTicket
       TransportTicket(...),  // Stored as Ticket reference, actual object is TransportTicket
       EventTicket(...)       // Another EventTicket, also stored as Ticket reference
   )
   ```
   - All objects are stored in a list using the **common superclass reference** (`Ticket`)
   - The list contains objects of different subclasses (`EventTicket`, `TransportTicket`)

2. **Calling the polymorphic method in a loop:**
   ```kotlin
   allTickets.forEach { ticket ->  // Loop through each Ticket reference
       ticket.getTicketDescription()  // Same method call on Ticket reference
   }
   ```
   - The same method `getTicketDescription()` is called on each object
   - All objects are accessed through the **common superclass reference** (`Ticket`)

3. **What happens at runtime:**
   - **At compile time**: The compiler only knows that `ticket` is of type `Ticket`. It doesn't know which subclass each object belongs to.
   - **At runtime**: The JVM checks the actual type of each object and calls the correct overridden method:
     - For `EventTicket` objects → `EventTicket.getTicketDescription()` is called
     - For `TransportTicket` objects → `TransportTicket.getTicketDescription()` is called
   - **Example execution:**
     ```kotlin
     // First iteration: ticket is actually EventTicket
     ticket.getTicketDescription()  // Calls EventTicket's version
     // Output: "Event Ticket for Concert on 25 Dec 2025. Seat: A12. QR Code: ABC123"
     
     // Second iteration: ticket is actually TransportTicket
     ticket.getTicketDescription()  // Calls TransportTicket's version
     // Output: "Transport Ticket: Bus from City A to City B. Ticket ID: TCK-456"
     
     // Third iteration: ticket is actually EventTicket
     ticket.getTicketDescription()  // Calls EventTicket's version again
     // Output: "Event Ticket for Game on 30 Dec 2025. Seat: B5. QR Code: XYZ789"
     ```

**Why using a loop is the standard way to demonstrate polymorphism:**
- **Practical Application**: In real applications, you often process collections of objects with different types
- **Single Code Path**: One loop handles all subclasses without conditional checks
- **Extensibility**: Adding new ticket types doesn't require changing the loop code
- **Clean Code**: No need for `when` or `if` statements to check object types
- **Runtime Flexibility**: The correct method is automatically selected based on actual object type

**Why this is powerful:**
- You can write code that works with `Ticket` references
- Each subclass provides its own implementation
- No need for conditional checks (`if ticket is EventTicket`)
- Easy to add new ticket types without changing existing code
- The loop code remains unchanged even when new subclasses are added

---

### Q2.6: Why is using polymorphism in a loop important? Show the actual code.

**Answer:**

**Using polymorphism in a loop is the standard and practical way to demonstrate polymorphism effectively.**

**Actual Code from MyTicketsFragment.kt (lines 294-302):**
```kotlin
// List contains Ticket references, but actual objects are EventTicket and TransportTicket
val allTickets: List<Ticket> = TicketManager.loadTicketsFromDatabase(ctx, allEvents)

// POLYMORPHISM DEMONSTRATION IN LOOP:
// Objects of different subclasses stored in same list, accessed using common superclass reference
if (allTickets.isNotEmpty()) {
    allTickets.forEach { ticket ->  // Loop through Ticket references
        // At compile time: compiler only knows ticket is of type Ticket
        // At runtime: JVM determines actual type and calls correct method
        val description = ticket.getTicketDescription()  // Same method call
        // For EventTicket objects → EventTicket.getTicketDescription() is called
        // For TransportTicket objects → TransportTicket.getTicketDescription() is called
        android.util.Log.d("Polymorphism", description)
    }
}
```

**Why this is important:**
1. **Standard Pattern**: This is how polymorphism is typically used in real applications
2. **Common Superclass Reference**: All objects accessed through `Ticket` type in the loop
3. **Runtime Decision**: At compile time, it's unknown which class each object belongs to
4. **Automatic Selection**: The correct overridden method is automatically called based on actual object type
5. **No Type Checking**: No need for `when`, `if`, or type casting inside the loop
6. **Practical Application**: Represents real-world scenarios where you process collections of different object types

**Key Concept:**
- When you call `ticket.getTicketDescription()` inside the loop, you're calling the same method on each object
- The program doesn't know at compile time which class the object belongs to
- At runtime, the correct overridden method is executed based on the actual type of the object
- This is the essence of runtime polymorphism

---

### Q2.7: What is the difference between compile-time and runtime polymorphism?

**Answer:**

**Runtime Polymorphism (Used in this app):**
- Method overriding
- Decision made at runtime
- Same method name, different implementations in subclasses
- Example: `getTicketDescription()` in `Ticket`, `EventTicket`, `TransportTicket`
- Demonstrated in a loop where objects of different subclasses are processed

**Compile-time Polymorphism:**
- Method overloading
- Decision made at compile time
- Same method name, different parameters
- Not used in this app

---

## 3. DATABASE (SQLite)

### Q3.1: What database is used in this app?

**Answer:**

**SQLite** is used in this app. SQLite is a lightweight, embedded database that comes with Android.

**Location:** `app/src/main/java/com/example/ticketizz/data/DatabaseHelper.kt`

**Class:** `DatabaseHelper extends SQLiteOpenHelper`

---

### Q3.2: Where is the database used in this app?

**Answer:**

The database is used in the following places:

1. **User Registration** (`RegisterActivity.kt`):
   - Stores new user accounts in `users` table
   - Method: `DatabaseHelper.addUser()`

2. **User Login** (`LoginActivity.kt`):
   - Validates user credentials from `users` table
   - Method: `DatabaseHelper.checkUser()`

3. **Shopping Cart** (`CartFragment.kt`, `CartManager.kt`):
   - Stores cart items in `cart` table
   - Methods: `addOrUpdateCartItem()`, `getCartItems()`, `removeCartItem()`, `clearCart()`

4. **Ticket Storage** (`TicketManager.kt`, `CartFragment.kt`):
   - Stores purchased tickets in `tickets` table
   - Method: `DatabaseHelper.saveTicket()`

5. **Loading Tickets** (`MyTicketsFragment.kt`):
   - Retrieves user's purchased tickets from `tickets` table
   - Method: `DatabaseHelper.getUserTickets()`

---

### Q3.3: What tables exist in the database? Describe their structure.

**Answer:**

The database has **3 tables**:

#### 1. **users** Table
```sql
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL
);
```
**Purpose:** Stores user account information for registration and login.

#### 2. **cart** Table
```sql
CREATE TABLE cart (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    userId TEXT NOT NULL,
    eventId TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    UNIQUE(userId, eventId)
);
```
**Purpose:** Stores shopping cart items. Only stores `userId`, `eventId`, and `quantity` (not full event data).

#### 3. **tickets** Table
```sql
CREATE TABLE tickets (
    ticketId TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    ticketType TEXT NOT NULL,  -- "EVENT" or "TRANSPORT"
    eventId TEXT,              -- For EventTicket
    seatInfo TEXT,             -- For EventTicket
    qrCodeText TEXT,           -- For EventTicket
    fromLocation TEXT,         -- For TransportTicket
    toLocation TEXT,           -- For TransportTicket
    transportType TEXT,        -- For TransportTicket
    purchaseDate TEXT NOT NULL
);
```
**Purpose:** Stores purchased tickets for each user.

---

### Q3.4: What CRUD operations are performed on the database?

**Answer:**

**CREATE (Insert):**
- `addUser()` - Insert new user
- `addOrUpdateCartItem()` - Insert/update cart item
- `saveTicket()` - Insert purchased ticket

**READ (Select):**
- `checkUser()` - Read user by email/password
- `getUserById()` - Read user by ID
- `getCartItems()` - Read all cart items for user
- `getUserTickets()` - Read all tickets for user

**UPDATE:**
- `updateUser()` - Update user name/email
- `updatePassword()` - Update user password
- `addOrUpdateCartItem()` - Update cart item quantity

**DELETE:**
- `removeCartItem()` - Delete cart item
- `clearCart()` - Delete all cart items for user
- (No explicit delete for users or tickets in current implementation)

---

### Q3.5: How does the database interact with the API?

**Answer:**

**Separation of Concerns:**

1. **API (Read-only):**
   - Fetches event data from remote server
   - Returns `EventDto` objects
   - Location: `EventsApiService`, `EventsApiClient`

2. **Database (State Storage):**
   - Stores user data, cart items, tickets
   - Does NOT store full event JSON
   - Only stores references (eventId) to events

3. **Integration:**
   - When loading cart: Fetch events from API, match with cart data from database
   - When loading tickets: Fetch events from API, reconstruct `EventTicket` objects from database data
   - Example in `CartFragment.kt`:
     ```kotlin
     // 1. Fetch events from API
     val events = EventsApiClient.apiService.getAllEvents()
     // 2. Load cart from database
     val cartData = DatabaseHelper.getCartItems(userId)
     // 3. Match eventIds with Event objects
     ```

---

### Q3.6: What is the database version? Why is it important?

**Answer:**

**Current Version:** `DATABASE_VERSION = 3`

**Location:** `DatabaseHelper.kt` companion object

**Why it's important:**
- When you change the database schema (add/remove tables, columns), increment the version
- `onUpgrade()` method is called automatically
- Allows migration of existing data to new schema
- Prevents app crashes when database structure changes

**Version History:**
- Version 1: Initial database with `users` table
- Version 2: Added `cart` table
- Version 3: Added `tickets` table

---

## 4. API INTEGRATION

### Q4.1: What API technology is used in this app?

**Answer:**

**Retrofit** is used for API integration. Retrofit is a type-safe HTTP client for Android and Java.

**Dependencies:**
- `retrofit2:retrofit`
- `retrofit2:converter-gson` (for JSON parsing)
- `com.google.code.gson:gson`

---

### Q4.2: Where is the API used in this app?

**Answer:**

The API is used in the following places:

1. **HomeFragment** (`app/src/main/java/com/example/ticketizz/ui/home/HomeFragment.kt`):
   - Fetches all events to display on home screen
   - Method: `EventsApiClient.apiService.getAllEvents()`

2. **CartFragment** (`app/src/main/java/com/example/ticketizz/ui/cart/CartFragment.kt`):
   - Fetches events to match with cart items from database
   - Method: `EventsApiClient.apiService.getAllEvents()`

3. **MyTicketsFragment** (`app/src/main/java/com/example/ticketizz/ui/tickets/MyTicketsFragment.kt`):
   - Fetches events to reconstruct `EventTicket` objects from database
   - Method: `EventsApiClient.apiService.getAllEvents()`

---

### Q4.3: What is the API structure? Describe the endpoints.

**Answer:**

**API Interface:** `EventsApiService.kt`

**Base URL:** Configured in `EventsApiClient.kt`

**Endpoints:**

1. **Get All Events:**
   ```kotlin
   @GET("events")
   suspend fun getAllEvents(): Response<List<EventDto>>
   ```
   - Returns list of all events
   - Used in: HomeFragment, CartFragment, MyTicketsFragment

2. **Get Event by ID:**
   ```kotlin
   @GET("events/{id}")
   suspend fun getEventById(@Path("id") id: String): Response<EventDto>
   ```
   - Returns single event by ID
   - Can be used for event details

---

### Q4.4: What is EventDto? Why is it separate from Event?

**Answer:**

**EventDto** (Data Transfer Object) is the API response model.

**Location:** `app/src/main/java/com/example/ticketizz/api/EventDto.kt`

**Why separate from Event:**
- **Clean Architecture**: API layer is separate from domain layer
- **Flexibility**: API structure can change without affecting domain models
- **Mapping**: `EventMapper` converts `EventDto` → `Event`
- **Separation of Concerns**: API data structure vs. app data structure

**Example:**
- API might return `category` as String ("Music")
- Domain model uses `EventCategory` enum
- Mapper handles the conversion

---

### Q4.5: How are API calls made asynchronously?

**Answer:**

**Kotlin Coroutines** are used for asynchronous API calls.

**Example from HomeFragment:**
```kotlin
CoroutineScope(Dispatchers.IO).launch {
    // Network call on background thread
    val response = EventsApiClient.apiService.getAllEvents()
    
    withContext(Dispatchers.Main) {
        // Update UI on main thread
        if (response.isSuccessful) {
            // Process data and update UI
        }
    }
}
```

**Why:**
- Network calls must not block the UI thread
- `Dispatchers.IO` - for network/disk operations
- `Dispatchers.Main` - for UI updates
- `suspend` functions in API service allow coroutine usage

---

### Q4.6: What is MockEventsApiService? Why is it used?

**Answer:**

**MockEventsApiService** is a mock implementation of `EventsApiService` that returns hardcoded data instead of making real HTTP calls.

**Location:** `app/src/main/java/com/example/ticketizz/api/MockEventsApiService.kt`

**Why used:**
- **Testing/Development**: No need for real API server during development
- **Offline Development**: Works without internet connection
- **Consistent Data**: Returns same data every time for testing
- **Configuration**: Controlled by `USE_MOCK = true` in `EventsApiClient.kt`

**How it works:**
```kotlin
class MockEventsApiService : EventsApiService {
    private val mockEvents = listOf(...)  // Hardcoded data
    
    override suspend fun getAllEvents(): Response<List<EventDto>> {
        return Response.success(mockEvents)
    }
}
```

---

## 5. ENUM CONSTANTS

### Q5.1: What enum is used in this app?

**Answer:**

**EventCategory** enum is used in this app.

**Location:** `app/src/main/java/com/example/ticketizz/model/Models.kt`

**Definition:**
```kotlin
enum class EventCategory {
    MUSIC, FOOTBALL, BASKETBALL, THEATRE, SPORTS
}
```

---

### Q5.2: Where is the EventCategory enum used?

**Answer:**

The `EventCategory` enum is used in:

1. **Event Model** (`Models.kt`):
   ```kotlin
   data class Event(
       ...
       val category: EventCategory,  // Enum type
       ...
   )
   ```

2. **Event Filtering** (`HomeFragment.kt`):
   - Filtering events by category
   - Category buttons (Music, Football, Basketball, etc.)

3. **Event Display** (`EventDetailsActivity.kt`):
   - Displaying event category badge
   - Category-based styling

4. **FakeDataStore** (`FakeDataStore.kt`):
   - Creating dummy events with categories
   - Example: `Event(..., category = EventCategory.FOOTBALL, ...)`

---

### Q5.3: What is an enum constant? Explain with example.

**Answer:**

An **enum constant** is a predefined, fixed value that belongs to an enum type.

**Example from this app:**
```kotlin
enum class EventCategory {
    MUSIC,        // Enum constant 1
    FOOTBALL,     // Enum constant 2
    BASKETBALL,   // Enum constant 3
    THEATRE,      // Enum constant 4
    SPORTS        // Enum constant 5
}
```

**Usage:**
```kotlin
val event = Event(
    id = "1",
    title = "Concert",
    category = EventCategory.MUSIC  // Using enum constant
)
```

**Benefits:**
- Type safety (can't use invalid category)
- Compile-time checking
- Autocomplete in IDE
- Prevents typos (can't write "Musik" instead of "MUSIC")

---

### Q5.4: Why use enum instead of String for categories?

**Answer:**

**Advantages of enum:**

1. **Type Safety:**
   - Can't accidentally use invalid category
   - Compiler catches errors

2. **No Typos:**
   - `EventCategory.MUSIC` is checked at compile time
   - String "music" or "Music" could have typos

3. **IDE Support:**
   - Autocomplete shows all available categories
   - Refactoring is easier

4. **Performance:**
   - Enum comparison is faster than string comparison

**Example Problem with String:**
```kotlin
// BAD - Can have typos
category = "Musik"  // Typo! Should be "Music"

// GOOD - Compiler catches error
category = EventCategory.MUSIK  // Compile error!
```

---

## 6. DESIGN PATTERNS

### Q6.1: What design patterns are used in this app?

**Answer:**

1. **Singleton Pattern:**
   - `CartManager` - Single instance manages cart state
   - `UserSession` - Single instance manages user session
   - `TicketManager` - Single instance manages tickets
   - `EventsApiClient` - Single Retrofit client instance

2. **Adapter Pattern:**
   - `EventAdapter` - Adapts Event data for RecyclerView
   - `TicketAdapter` - Adapts Ticket data for RecyclerView
   - `CartAdapter` - Adapts CartItem data for RecyclerView

3. **Repository Pattern (Partial):**
   - `DatabaseHelper` - Encapsulates database operations
   - `FakeDataStore` - Provides data access

---

### Q6.2: Where is the Singleton pattern used? Explain with example.

**Answer:**

**Singleton pattern** ensures only one instance of a class exists.

**Examples in this app:**

1. **CartManager** (`CartManager.kt`):
   ```kotlin
   object CartManager {  // 'object' keyword creates singleton
       private val cartItems = mutableListOf<CartItem>()
       
       fun getCartItems(): List<CartItem> {
           return cartItems.toList()
       }
   }
   ```
   **Usage:** `CartManager.getCartItems()` - Same instance everywhere

2. **UserSession** (`UserSession.kt`):
   ```kotlin
   object UserSession {
       fun getCurrentUserId(): String? { ... }
   }
   ```
   **Usage:** `UserSession.getCurrentUserId()` - Single session state

3. **EventsApiClient** (`EventsApiClient.kt`):
   ```kotlin
   object EventsApiClient {
       val apiService: EventsApiService = ...
   }
   ```
   **Usage:** `EventsApiClient.apiService.getAllEvents()` - Single API client

**Why Singleton:**
- Shared state across app (cart, session)
- Avoids creating multiple instances
- Centralized management

---

## 7. DATA CLASSES AND SEALED CLASSES

### Q7.1: What are data classes? Where are they used?

**Answer:**

**Data classes** automatically provide:
- `equals()`, `hashCode()`, `toString()`, `copy()`
- Component functions for destructuring

**Used in this app:**

1. **Event** (`Models.kt`):
   ```kotlin
   @Parcelize
   data class Event(...) : Parcelable
   ```

2. **User** (`Models.kt`):
   ```kotlin
   @Parcelize
   data class User(...) : Parcelable
   ```

3. **CartItem** (`Models.kt`):
   ```kotlin
   @Parcelize
   data class CartItem(...) : Parcelable
   ```

4. **EventTicket** (`Models.kt`):
   ```kotlin
   @Parcelize
   data class EventTicket(...) : Ticket(...)
   ```

5. **TransportTicket** (`Models.kt`):
   ```kotlin
   @Parcelize
   data class TransportTicket(...) : Ticket(...)
   ```

**Benefits:**
- Less boilerplate code
- Automatic value equality
- Easy copying with modified values
- Destructuring support

---

### Q7.2: What is a sealed class? Where is it used?

**Answer:**

A **sealed class** is a class that restricts which classes can inherit from it. All subclasses must be declared in the same file or module.

**Used in this app:**

**Ticket** sealed class (`Models.kt`):
```kotlin
@Parcelize
sealed class Ticket(
    open val ticketId: String,
    open val purchaseDate: String
) : Parcelable {
    abstract fun getTicketType(): String
    abstract fun getDetails(): String
    open fun getTicketDescription(): String { ... }
}
```

**Subclasses (must be in same file):**
- `EventTicket` extends `Ticket`
- `TransportTicket` extends `Ticket`

**Benefits:**
- Type safety: Compiler knows all possible subclasses
- Exhaustive `when` expressions (no need for `else`)
- Prevents adding new ticket types accidentally
- Better for polymorphism

**Example:**
```kotlin
when (ticket) {
    is EventTicket -> { ... }      // Compiler knows all cases
    is TransportTicket -> { ... }  // No else needed
}
```

---

## 8. ERROR HANDLING

### Q8.1: What is error handling? Why is it important?

**Answer:**

**Error handling** is the practice of anticipating and gracefully managing errors that may occur during program execution, preventing the app from crashing and providing a better user experience.

**Why it's important:**
- **Prevents crashes**: App doesn't close unexpectedly
- **User experience**: Users see helpful error messages instead of crashes
- **Data integrity**: Prevents data corruption when operations fail
- **Debugging**: Error logs help identify issues
- **Reliability**: App continues working even when some operations fail

---

### Q8.2: Where is error handling implemented in this app?

**Answer:**

Error handling is implemented in multiple places:

1. **Database Operations** (`DatabaseHelper.kt`):
   - All database methods wrapped in try-catch blocks
   - Methods: `addUser()`, `checkUser()`, `addOrUpdateCartItem()`, `getCartItems()`, `removeCartItem()`, `clearCart()`, `saveTicket()`, `getUserTickets()`

2. **API Calls** (`HomeFragment.kt`, `CartFragment.kt`, `MyTicketsFragment.kt`):
   - Network calls wrapped in try-catch
   - Handles network failures, timeouts, parsing errors

3. **Cart Management** (`CartManager.kt`):
   - Database operations wrapped in try-catch
   - Validates success before updating cache

4. **Ticket Management** (`TicketManager.kt`):
   - Ticket saving and loading wrapped in try-catch
   - Handles missing data gracefully

5. **User Authentication** (`LoginActivity.kt`, `RegisterActivity.kt`):
   - Database calls wrapped in try-catch
   - Shows user-friendly error messages

6. **Parcelable Handling** (`EventDetailsActivity.kt`, `PurchaseActivity.kt`):
   - Try-catch for Parcelable deserialization
   - Fallback mechanisms for event data retrieval

---

### Q8.3: Show examples of error handling in database operations.

**Answer:**

**Example 1: Adding User (DatabaseHelper.kt)**
```kotlin
fun addUser(name: String, email: String, password: String): Boolean {
    return try {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_ID, UUID.randomUUID().toString())
            put(COLUMN_USER_NAME, name)
            put(COLUMN_USER_EMAIL, email)
            put(COLUMN_USER_PASSWORD, password)
        }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        result != -1L
    } catch (e: Exception) {
        Log.e("DatabaseHelper", "Error adding user: ${e.message}", e)
        false  // Return false on error
    }
}
```

**Example 2: Getting Cart Items (DatabaseHelper.kt)**
```kotlin
fun getCartItems(userId: String): List<Pair<String, Int>> {
    return try {
        val db = this.readableDatabase
        val cartItems = mutableListOf<Pair<String, Int>>()
        // ... database query ...
        cartItems
    } catch (e: Exception) {
        Log.e("DatabaseHelper", "Error getting cart items: ${e.message}", e)
        emptyList()  // Return empty list on error
    }
}
```

**Key Points:**
- All database operations wrapped in `try-catch`
- Errors logged with `Log.e()` for debugging
- Safe return values (false, null, emptyList) on error
- Database connection always closed properly

---

### Q8.4: Show examples of error handling in API calls.

**Answer:**

**Example from HomeFragment.kt:**
```kotlin
private fun fetchEventsFromApi() {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            // Make API call on background thread
            val response = EventsApiClient.apiService.getAllEvents()
            
            // Switch to main thread for UI updates
            withContext(Dispatchers.Main) {
                if (response.isSuccessful && response.body() != null) {
                    // Success: Process data
                    val eventDtos = response.body()!!
                    allEvents = EventMapper.toEventList(eventDtos)
                    eventAdapter.updateEvents(allEvents)
                } else {
                    // API returned error response
                    showError("Failed to load events. Please try again.")
                    allEvents = emptyList()
                    eventAdapter.updateEvents(emptyList())
                }
            }
        } catch (e: Exception) {
            // Network error or exception
            withContext(Dispatchers.Main) {
                showError("No internet connection. Please check your network.")
                allEvents = emptyList()
                eventAdapter.updateEvents(emptyList())
            }
        }
    }
}
```

**Key Points:**
- Try-catch around entire API call
- Checks `response.isSuccessful` before processing
- Handles both API errors and network exceptions
- Shows user-friendly error messages
- Provides fallback (empty list) to prevent crashes

---

### Q8.5: Show examples of error handling in CartManager.

**Answer:**

**Example: Adding to Cart (CartManager.kt)**
```kotlin
fun addToCart(context: Context, event: Event, quantity: Int) {
    val userId = UserSession.getCurrentUserId() ?: return
    
    try {
        val dbHelper = DatabaseHelper(context)
        
        // Calculate new quantity
        val existingItem = cartItems.find { it.event.id == event.id }
        val newQuantity = if (existingItem != null) {
            existingItem.quantity + quantity
        } else {
            quantity
        }
        
        // Save to database (source of truth)
        val success = dbHelper.addOrUpdateCartItem(userId, event.id, newQuantity)
        if (!success) {
            android.util.Log.e("CartManager", "Failed to save cart item to database")
            return  // Don't update cache if DB operation failed
        }
        
        // Update memory cache only if DB operation succeeded
        if (existingItem != null) {
            existingItem.quantity = newQuantity
        } else {
            cartItems.add(CartItem(event, newQuantity))
        }
    } catch (e: Exception) {
        android.util.Log.e("CartManager", "Error adding to cart: ${e.message}", e)
    }
}
```

**Key Points:**
- Try-catch around entire operation
- Validates database success before updating cache
- Prevents cache/database inconsistency
- Logs errors for debugging
- Graceful failure (doesn't crash)

---

### Q8.6: How does error handling prevent app crashes?

**Answer:**

**Without Error Handling:**
```kotlin
// BAD - Will crash if database operation fails
fun addUser(name: String, email: String, password: String): Boolean {
    val db = this.writableDatabase
    val values = ContentValues().apply { ... }
    val result = db.insert(TABLE_USERS, null, values)  // Crashes if error!
    return result != -1L
}
```

**With Error Handling:**
```kotlin
// GOOD - Handles errors gracefully
fun addUser(name: String, email: String, password: String): Boolean {
    return try {
        val db = this.writableDatabase
        val values = ContentValues().apply { ... }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        result != -1L
    } catch (e: Exception) {
        Log.e("DatabaseHelper", "Error adding user: ${e.message}", e)
        false  // Returns false instead of crashing
    }
}
```

**Benefits:**
- App continues running even when operations fail
- User sees error message instead of crash
- Errors logged for debugging
- Safe return values prevent null pointer exceptions

---

### Q8.7: What error handling techniques are used?

**Answer:**

1. **Try-Catch Blocks:**
   - Wraps risky operations (database, network, file I/O)
   - Catches exceptions and handles them gracefully

2. **Null Safety:**
   - Null checks before using objects
   - Safe call operator (`?.`)
   - Elvis operator (`?:`)

3. **Validation:**
   - Input validation (email format, password length)
   - Data validation before database operations

4. **Fallback Mechanisms:**
   - Fallback to default data when API fails
   - Fallback to cached data when network unavailable
   - Fallback event retrieval in EventDetailsActivity

5. **Error Logging:**
   - `Log.e()` for error logging
   - Helps identify issues during development

6. **User Feedback:**
   - Toast messages for user-friendly errors
   - Error messages in UI

---

### Q8.8: Where is error handling used for Parcelable operations?

**Answer:**

**Example from EventDetailsActivity.kt:**
```kotlin
// Get Event from Intent with error handling
val eventId = intent.getStringExtra("EVENT_ID")
currentEvent = if (eventId != null) {
    // Legacy: fetch from FakeDataStore by ID
    FakeDataStore.getEventById(eventId)
} else {
    // New: get Parcelable Event from Intent
    try {
        @SuppressLint("NewApi")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("EVENT_EXTRA", Event::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Event>("EVENT_EXTRA")
        }
    } catch (e: Exception) {
        // If Parcelable fails, try to get event ID from extras
        val fallbackId = intent.getStringExtra("eventId") ?: intent.getStringExtra("EVENT_ID")
        fallbackId?.let { FakeDataStore.getEventById(it) }
    }
}

// Validate event exists - if not, try to get first event as fallback
if (currentEvent == null) {
    val allEvents = FakeDataStore.getAllEvents()
    if (allEvents.isNotEmpty()) {
        currentEvent = allEvents.first()
        Toast.makeText(this, "Using default event", Toast.LENGTH_SHORT).show()
    } else {
        Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show()
        finish()
        return
    }
}
```

**Key Points:**
- Try-catch for Parcelable deserialization
- Multiple fallback mechanisms
- API level compatibility handling
- Graceful degradation (uses default event if needed)
- Prevents "event not found" crashes

---

## 📝 SUMMARY CHECKLIST FOR EXAM

### OOP Concepts:
- ✅ Classes (Event, User, Ticket, etc.)
- ✅ Inheritance (Ticket → EventTicket, TransportTicket)
- ✅ Encapsulation (private fields, public methods)
- ✅ Polymorphism (method overriding)
- ✅ Abstraction (abstract methods, interfaces)
- ✅ Data classes (automatic methods)
- ✅ Sealed classes (restricted inheritance)

### Polymorphism:
- ✅ Superclass: `Ticket`
- ✅ Subclasses: `EventTicket`, `TransportTicket`
- ✅ Overridden method: `getTicketDescription()`
- ✅ Used in: `TicketAdapter`, `MyTicketsFragment`
- ✅ **Loop Usage**: Polymorphism demonstrated in loop (`forEach`) - standard pattern
- ✅ **Common Superclass Reference**: Objects accessed through `Ticket` type in list
- ✅ Runtime behavior: Method called based on actual object type
- ✅ **Compile-time vs Runtime**: At compile time, class type is unknown; at runtime, correct method is called

### Database:
- ✅ Technology: SQLite
- ✅ Helper class: `DatabaseHelper`
- ✅ Tables: `users`, `cart`, `tickets`
- ✅ CRUD operations: Create, Read, Update, Delete
- ✅ Used in: Registration, Login, Cart, Tickets

### API:
- ✅ Technology: Retrofit
- ✅ Interface: `EventsApiService`
- ✅ Client: `EventsApiClient`
- ✅ DTO: `EventDto` (separate from domain model)
- ✅ Async: Kotlin Coroutines
- ✅ Used in: HomeFragment, CartFragment, MyTicketsFragment

### Enum:
- ✅ `EventCategory` enum
- ✅ Constants: MUSIC, FOOTBALL, BASKETBALL, THEATRE, SPORTS
- ✅ Used in: Event model, filtering, display

### Design Patterns:
- ✅ Singleton: CartManager, UserSession, TicketManager
- ✅ Adapter: EventAdapter, TicketAdapter, CartAdapter

### Error Handling:
- ✅ Database operations: All methods wrapped in try-catch
- ✅ API calls: Network errors handled with try-catch
- ✅ Cart operations: Error handling in CartManager
- ✅ Ticket operations: Error handling in TicketManager
- ✅ User authentication: Error handling in Login/Register
- ✅ Parcelable handling: Try-catch with fallbacks
- ✅ Error logging: Log.e() for debugging
- ✅ User feedback: Toast messages for errors

---

## 🎯 QUICK REFERENCE

**Polymorphism Location:**
- File: `app/src/main/java/com/example/ticketizz/model/Models.kt`
- Method: `getTicketDescription()`
- Used in: `TicketAdapter.kt`, `MyTicketsFragment.kt`
- **Loop Implementation**: `MyTicketsFragment.kt` lines 298-301 - `allTickets.forEach { ticket.getTicketDescription() }`
- **Pattern**: Objects of different subclasses stored in `List<Ticket>`, accessed through common superclass reference in loop

**Database Location:**
- File: `app/src/main/java/com/example/ticketizz/data/DatabaseHelper.kt`
- Tables: users, cart, tickets
- Used in: All activities and fragments for data persistence

**API Location:**
- Interface: `app/src/main/java/com/example/ticketizz/api/EventsApiService.kt`
- Client: `app/src/main/java/com/example/ticketizz/api/EventsApiClient.kt`
- Used in: HomeFragment, CartFragment, MyTicketsFragment

**Enum Location:**
- File: `app/src/main/java/com/example/ticketizz/model/Models.kt`
- Name: `EventCategory`
- Used in: Event model, filtering, display

**Error Handling Location:**
- Database: `app/src/main/java/com/example/ticketizz/data/DatabaseHelper.kt` (all methods)
- API: `HomeFragment.kt`, `CartFragment.kt`, `MyTicketsFragment.kt`
- Cart: `app/src/main/java/com/example/ticketizz/data/CartManager.kt`
- Tickets: `app/src/main/java/com/example/ticketizz/data/TicketManager.kt`
- Authentication: `LoginActivity.kt`, `RegisterActivity.kt`
- Parcelable: `EventDetailsActivity.kt`, `PurchaseActivity.kt`

---

**Good luck with your exam! 🎓**

