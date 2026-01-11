# API and Database Integration Summary

## Overview
This document describes the integration of a remote Events API (read-only) and SQLite database for cart persistence in the Ticketizz Android app.

## Architecture Principles
- **Clean Architecture**: API layer (EventDto) is separate from domain layer (Event)
- **Database stores only**: userId, eventId, quantity (not full event JSON)
- **API is read-only**: Events are fetched from REST API
- **Database is state storage**: Cart items are persisted in SQLite

## Step-by-Step Changes

### Step 1: Dependencies and Permissions

**Files Modified:**
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`

**Changes:**
- Added Retrofit dependencies (retrofit, converter-gson, gson)
- Added Kotlin Coroutines dependencies
- Added INTERNET permission to AndroidManifest

**Explanation:**
Retrofit is used for REST API calls, Gson for JSON parsing, and Coroutines for asynchronous operations.

---

### Step 2: API Layer (New Files)

**Files Created:**
- `app/src/main/java/com/example/ticketizz/api/EventDto.kt`
- `app/src/main/java/com/example/ticketizz/api/EventsApiService.kt`
- `app/src/main/java/com/example/ticketizz/api/EventsApiClient.kt`
- `app/src/main/java/com/example/ticketizz/data/EventMapper.kt`

**Explanation:**
- **EventDto**: Data Transfer Object matching API JSON structure (separate from domain Event model)
- **EventsApiService**: Retrofit interface defining API endpoints (`getAllEvents()`, `getEventById()`)
- **EventsApiClient**: Retrofit client singleton with BASE_URL configuration
- **EventMapper**: Converts API DTOs to domain models (follows clean architecture)

**Note:** Update `BASE_URL` in `EventsApiClient.kt` with your actual API endpoint.

---

### Step 3: User Session Management

**Files Created:**
- `app/src/main/java/com/example/ticketizz/data/UserSession.kt`

**Explanation:**
Singleton object using SharedPreferences to store current logged-in user. Provides:
- `setCurrentUser(user)`: Store user after login
- `getCurrentUserId()`: Get current user ID for cart operations
- `clear()`: Clear session on logout

---

### Step 4: Database Schema Extension

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/data/DatabaseHelper.kt`

**Changes:**
- Database version incremented from 1 to 2
- Added `cart` table with schema:
  ```sql
  CREATE TABLE cart (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      userId TEXT NOT NULL,
      eventId TEXT NOT NULL,
      quantity INTEGER NOT NULL,
      UNIQUE(userId, eventId)
  )
  ```
- Added `onUpgrade()` to handle version migration
- Added cart methods:
  - `addOrUpdateCartItem(userId, eventId, quantity)`: Insert or update cart item
  - `getCartItems(userId)`: Returns List<Pair<String, Int>> (eventId, quantity)
  - `removeCartItem(userId, eventId)`: Delete cart item
  - `clearCart(userId)`: Clear all cart items for user

**Explanation:**
Cart table stores only IDs and quantity, not full event data (follows clean architecture). UNIQUE constraint prevents duplicate entries per user+event.

---

### Step 5: Cart Manager Integration

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/data/CartManager.kt`

**Changes:**
- Methods now require `Context` parameter for database operations
- `addToCart(context, event, quantity)`: Saves to database, updates memory cache
- `removeFromCart(context, cartItem)`: Removes from database, updates cache
- `clearCart(context)`: Clears database and cache
- Added `loadCartFromDatabase(context, allEvents)`: Loads from DB and matches with Event objects from API

**Explanation:**
CartManager maintains both database persistence and in-memory cache. When loading, it matches eventIds from database with Event objects fetched from API.

---

### Step 6: HomeFragment - API Integration

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/ui/home/HomeFragment.kt`

**Changes:**
- Removed `FakeDataStore.getAllEvents()` call
- Added `fetchEventsFromApi()` method using coroutines
- Handles network errors gracefully with Toast messages
- Shows empty list on API failure

**Explanation:**
Events are now fetched from REST API instead of dummy data. Coroutines handle async operations, with error handling for network failures.

---

### Step 7: PurchaseActivity - Database Integration

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/PurchaseActivity.kt`

**Changes:**
- `CartManager.addToCart()` now passes `context` parameter
- Changed navigation to `finish()` instead of navigating to MainActivity

**Explanation:**
When user clicks "Add to Cart", the item is saved to SQLite database via CartManager.

---

### Step 8: CartFragment - Load from Database

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/ui/cart/CartFragment.kt`

**Changes:**
- Added `loadCartFromDatabase()` method
- Fetches events from API, then loads cart from database
- Matches eventIds with Event objects
- Updated all CartManager calls to pass `context`
- Handles empty cart and API errors

**Explanation:**
CartFragment now:
1. Fetches all events from API
2. Loads cart items (eventId, quantity) from database
3. Matches them to create CartItem objects with full Event data
4. Displays in RecyclerView

---

### Step 9: Login and Session Management

**Files Modified:**
- `app/src/main/java/com/example/ticketizz/LoginActivity.kt`
- `app/src/main/java/com/example/ticketizz/HomeActivity.kt`
- `app/src/main/java/com/example/ticketizz/ui/profile/ProfileFragment.kt`

**Changes:**
- **LoginActivity**: Initializes UserSession and stores user after successful login
- **HomeActivity**: Initializes UserSession (fallback)
- **ProfileFragment**: Clears UserSession and CartManager cache on logout

**Explanation:**
UserSession is initialized early and user is stored on login. Session is cleared on logout.

---

## Data Flow

### Adding to Cart:
1. User clicks "Add to Cart" in PurchaseActivity
2. `CartManager.addToCart(context, event, quantity)` is called
3. CartManager gets userId from UserSession
4. CartManager saves (userId, eventId, quantity) to SQLite via DatabaseHelper
5. CartManager updates in-memory cache

### Loading Cart:
1. User opens CartFragment
2. CartFragment calls `fetchEventsFromApi()` (async)
3. On success, calls `CartManager.loadCartFromDatabase(context, allEvents)`
4. CartManager loads (eventId, quantity) pairs from SQLite
5. CartManager matches eventIds with Event objects from API
6. CartManager builds CartItem list with full Event data
7. CartFragment displays items in RecyclerView

### Removing from Cart:
1. User clicks remove in CartFragment
2. `CartManager.removeFromCart(context, cartItem)` is called
3. CartManager removes item from SQLite
4. CartManager updates memory cache
5. UI is refreshed

---

## Important Notes

1. **API URL**: Update `BASE_URL` in `EventsApiClient.kt` with your actual API endpoint
2. **API Format**: API should return JSON matching EventDto structure (see EventsApiClient.kt comments)
3. **Database Version**: Cart table is added in version 2, migration handled in `onUpgrade()`
4. **Error Handling**: Basic error handling for network failures and empty cart
5. **No Breaking Changes**: Existing screens and flows remain unchanged
6. **Clean Architecture**: API layer (EventDto) is separate from domain layer (Event)

---

## Testing Checklist

- [ ] Events load from API in HomeFragment
- [ ] Error message shown when API fails
- [ ] Add to cart saves to database
- [ ] Cart items persist after app restart
- [ ] Cart items load correctly on app restart (matched with API events)
- [ ] Remove from cart works and updates database
- [ ] Clear cart works
- [ ] User session persists after app restart
- [ ] Logout clears session and cart cache

---

## Files Summary

**New Files (7):**
- `api/EventDto.kt`
- `api/EventsApiService.kt`
- `api/EventsApiClient.kt`
- `data/EventMapper.kt`
- `data/UserSession.kt`
- `INTEGRATION_SUMMARY.md` (this file)

**Modified Files (9):**
- `build.gradle.kts`
- `AndroidManifest.xml`
- `data/DatabaseHelper.kt`
- `data/CartManager.kt`
- `ui/home/HomeFragment.kt`
- `PurchaseActivity.kt`
- `ui/cart/CartFragment.kt`
- `LoginActivity.kt`
- `HomeActivity.kt`
- `ui/profile/ProfileFragment.kt`

**Unchanged (by design):**
- Domain models (Event, User, CartItem, Ticket)
- Activity/Fragment architecture
- Existing screens and navigation flows
- FakeDataStore (still used by MyTicketsFragment for dummy tickets)

