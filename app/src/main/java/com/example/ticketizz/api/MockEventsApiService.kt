package com.example.ticketizz.api

import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

/**
 * Mock API service for testing/development
 * Returns hardcoded EventDto data matching the API structure
 * Simulates network delay and API responses
 */
class MockEventsApiService : EventsApiService {

    // Hardcoded mock events matching API structure
    private val mockEvents = listOf(
        // Football Events (using football1-4 images)
        EventDto(
            id = "1",
            title = "City Football Derby",
            date = "2024-08-20",
            time = "19:00",
            location = "National Stadium",
            description = "The most anticipated match of the season.",
            category = "Football",
            posterImage = "football1",
            price = 75.50
        ),
        EventDto(
            id = "2",
            title = "Champions League Quarter Final",
            date = "2024-08-22",
            time = "20:30",
            location = "Olympic Stadium",
            description = "Top European teams battle for glory.",
            category = "Football",
            posterImage = "football2",
            price = 85.00
        ),
        EventDto(
            id = "3",
            title = "Local League Championship",
            date = "2024-08-28",
            time = "18:00",
            location = "City Arena",
            description = "The final match of the local league season.",
            category = "Football",
            posterImage = "footbal3",
            price = 45.00
        ),
        EventDto(
            id = "4",
            title = "International Friendly Match",
            date = "2024-09-05",
            time = "19:30",
            location = "International Stadium",
            description = "National teams face off in a friendly match.",
            category = "Football",
            posterImage = "football4",
            price = 60.00
        ),
        // Basketball Events (using basketball1-4 images)
        EventDto(
            id = "5",
            title = "Basketball Championship Finals",
            date = "2024-08-25",
            time = "21:00",
            location = "Arena Center",
            description = "Watch the best teams compete for the championship title.",
            category = "Basketball",
            posterImage = "basketball1",
            price = 65.00
        ),
        EventDto(
            id = "6",
            title = "NBA All-Star Game",
            date = "2024-08-27",
            time = "20:00",
            location = "Basketball Arena",
            description = "The best players showcase their skills.",
            category = "Basketball",
            posterImage = "basketball2",
            price = 90.00
        ),
        EventDto(
            id = "7",
            title = "College Basketball Tournament",
            date = "2024-09-02",
            time = "19:00",
            location = "University Sports Center",
            description = "Top college teams compete for the title.",
            category = "Basketball",
            posterImage = "basketball3",
            price = 35.00
        ),
        EventDto(
            id = "8",
            title = "3x3 Street Basketball Championship",
            date = "2024-09-08",
            time = "17:00",
            location = "Downtown Court",
            description = "Fast-paced street basketball action.",
            category = "Basketball",
            posterImage = "basketball4",
            price = 25.00
        ),
        // Other Events (using poster images)
        EventDto(
            id = "9",
            title = "International Music Concert",
            date = "2024-08-15",
            time = "20:00",
            location = "Grand Hall, City Center",
            description = "A spectacular night with world-renowned artists.",
            category = "Music",
            posterImage = "poster",
            price = 50.00
        ),
        EventDto(
            id = "10",
            title = "Jazz Night Festival",
            date = "2024-08-18",
            time = "21:00",
            location = "Blue Note Club",
            description = "An evening of smooth jazz and great vibes.",
            category = "Music",
            posterImage = "poster2",
            price = 40.00
        ),
        EventDto(
            id = "11",
            title = "Shakespeare in the Park: Hamlet",
            date = "2024-09-01",
            time = "18:30",
            location = "Central Park Amphitheatre",
            description = "A modern adaptation of the classic tragedy.",
            category = "Theatre",
            posterImage = "poster3",
            price = 25.00
        ),
        EventDto(
            id = "12",
            title = "Broadway Musical: The Phantom",
            date = "2024-09-03",
            time = "19:30",
            location = "Grand Theatre",
            description = "A mesmerizing musical experience.",
            category = "Theatre",
            posterImage = "poster4",
            price = 55.00
        ),
        EventDto(
            id = "13",
            title = "Summer Sports Festival",
            date = "2024-08-30",
            time = "14:00",
            location = "Sports Complex",
            description = "A day full of exciting sports activities and competitions.",
            category = "Sports",
            posterImage = "poster5",
            price = 40.00
        ),
        EventDto(
            id = "14",
            title = "Comedy Night Special",
            date = "2024-09-06",
            time = "20:00",
            location = "Laugh Factory",
            description = "Top comedians bring the laughs.",
            category = "Theatre",
            posterImage = "poster6",
            price = 30.00
        ),
        EventDto(
            id = "15",
            title = "Classical Orchestra Performance",
            date = "2024-09-10",
            time = "19:00",
            location = "Symphony Hall",
            description = "An evening of classical masterpieces.",
            category = "Music",
            posterImage = "poster7",
            price = 45.00
        )
    )

    /**
     * Fetch all events (mock implementation)
     * Simulates network delay and returns mock data
     */
    override suspend fun getAllEvents(): Response<List<EventDto>> {
        // Simulate API network delay (500ms)
        kotlinx.coroutines.delay(500)
        // Return successful response with mock data
        return Response.success(200, mockEvents)
    }

    /**
     * Fetch event by ID (mock implementation)
     * Returns event if found, 404 error if not found
     */
    override suspend fun getEventById(id: String): Response<EventDto> {
        // Simulate API network delay (300ms)
        kotlinx.coroutines.delay(300)
        // Search for event by ID
        val event = mockEvents.find { it.id == id }
        return if (event != null) {
            // Event found - return success response
            Response.success(200, event)
        } else {
            // Event not found - return 404 error
            Response.error(404, "Event not found".toResponseBody(null))
        }
    }
}

