# Mock API Setup Documentation

## Overview

This document describes the mock API service implementation that allows the Ticketizz app to work with test data without requiring a real REST API endpoint.

## Changes Made

### 1. Created MockEventsApiService.kt

**File:** `app/src/main/java/com/example/ticketizz/api/MockEventsApiService.kt`

**Purpose:** Implements the `EventsApiService` interface with hardcoded event data for testing and development.

**Key Features:**
- Returns 5 sample events covering different categories (Music, Football, Theatre, Basketball, Sports)
- Simulates real API behavior with delay (500ms for getAllEvents, 300ms for getEventById)
- Returns proper Retrofit `Response` objects matching the API interface
- Handles 404 errors for non-existent event IDs

**Mock Events Included:**
1. International Music Concert (Music)
2. City Football Derby (Football)
3. Shakespeare in the Park: Hamlet (Theatre)
4. Basketball Championship Finals (Basketball)
5. Summer Sports Festival (Sports)

### 2. Updated EventsApiClient.kt

**File:** `app/src/main/java/com/example/ticketizz/api/EventsApiClient.kt`

**Changes:**
- Added `USE_MOCK` flag (set to `true` by default)
- Modified `apiService` property to conditionally return either:
  - `MockEventsApiService()` when `USE_MOCK = true`
  - Real Retrofit service when `USE_MOCK = false`

**Code Change:**
```kotlin
private const val USE_MOCK = true

val apiService: EventsApiService = if (USE_MOCK) {
    MockEventsApiService()
} else {
    retrofit.create(EventsApiService::class.java)
}
```

### 3. Updated build.gradle.kts

**File:** `app/build.gradle.kts`

**Changes:**
- Added explicit okhttp dependency:
  ```kotlin
  implementation("com.squareup.okhttp3:okhttp:4.12.0")
  ```

**Reason:** Required for `ResponseBody` and `toResponseBody()` used in mock error responses.

## How It Works

1. **HomeFragment** calls `EventsApiClient.apiService.getAllEvents()`
2. **EventsApiClient** checks the `USE_MOCK` flag
3. If `USE_MOCK = true`, returns `MockEventsApiService` instance
4. **MockEventsApiService** returns hardcoded `EventDto` objects wrapped in Retrofit `Response`
5. Events are mapped to domain models using `EventMapper`
6. UI displays events normally

## Switching Between Mock and Real API

### Using Mock API (Current Setup)
```kotlin
private const val USE_MOCK = true
```

### Using Real API
1. Set `USE_MOCK = false` in `EventsApiClient.kt`
2. Update `BASE_URL` with your actual API endpoint:
   ```kotlin
   private const val BASE_URL = "https://your-api-domain.com/api/"
   ```
3. Ensure your API returns JSON matching the `EventDto` structure

## Architecture Benefits

- **Clean Separation:** Mock service implements the same interface as real API
- **Easy Testing:** No external dependencies required
- **Production Ready:** Simply flip a flag to switch to real API
- **Type Safe:** Uses same DTOs and models as real API integration

## File Structure

```
app/src/main/java/com/example/ticketizz/api/
├── EventDto.kt                 # Data Transfer Object
├── EventsApiService.kt         # API interface
├── EventsApiClient.kt          # Client configuration (updated)
└── MockEventsApiService.kt     # Mock implementation (new)
```

## Testing

The mock API service:
- ✅ Returns events successfully
- ✅ Simulates network delay
- ✅ Handles error cases (404 for missing events)
- ✅ Works with existing `HomeFragment` and `CartFragment`
- ✅ Compatible with `EventMapper` for DTO-to-domain conversion

## Dependencies Added

- `com.squareup.okhttp3:okhttp:4.12.0` - Required for ResponseBody in error handling

## Notes

- Mock service uses the same `EventDto` structure as real API
- Events match the original `FakeDataStore` data for consistency
- Delay simulation (500ms) mimics real network latency
- All events include proper categories for filtering functionality

## Future Improvements

- Add more mock events for better testing coverage
- Implement configurable delay times
- Add error scenario simulation (network failures, timeouts)
- Support for different response scenarios (empty list, pagination)

