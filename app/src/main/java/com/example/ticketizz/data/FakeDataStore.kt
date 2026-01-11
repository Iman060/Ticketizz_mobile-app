package com.example.ticketizz.data

import com.example.ticketizz.model.Event
import com.example.ticketizz.model.EventCategory

/**
 * A singleton object to provide dummy data for the application.
 * This acts as a fake local data source.
 */
object FakeDataStore {

    private val events = listOf(
        // Football Events (using football1-4 images)
        Event(
            id = "1",
            title = "City Football Derby",
            date = "2024-08-20",
            time = "19:00",
            location = "National Stadium",
            description = "The most anticipated match of the season.",
            category = EventCategory.FOOTBALL,
            posterImage = "football1",
            price = 75.50
        ),
        Event(
            id = "2",
            title = "Champions League Quarter Final",
            date = "2024-08-22",
            time = "20:30",
            location = "Olympic Stadium",
            description = "Top European teams battle for glory.",
            category = EventCategory.FOOTBALL,
            posterImage = "football2",
            price = 85.00
        ),
        Event(
            id = "3",
            title = "Local League Championship",
            date = "2024-08-28",
            time = "18:00",
            location = "City Arena",
            description = "The final match of the local league season.",
            category = EventCategory.FOOTBALL,
            posterImage = "footbal3",
            price = 45.00
        ),
        Event(
            id = "4",
            title = "International Friendly Match",
            date = "2024-09-05",
            time = "19:30",
            location = "International Stadium",
            description = "National teams face off in a friendly match.",
            category = EventCategory.FOOTBALL,
            posterImage = "football4",
            price = 60.00
        ),
        // Basketball Events (using basketball1-4 images)
        Event(
            id = "5",
            title = "Basketball Championship Finals",
            date = "2024-08-25",
            time = "21:00",
            location = "Arena Center",
            description = "Watch the best teams compete for the championship title.",
            category = EventCategory.BASKETBALL,
            posterImage = "basketball1",
            price = 65.00
        ),
        Event(
            id = "6",
            title = "NBA All-Star Game",
            date = "2024-08-27",
            time = "20:00",
            location = "Basketball Arena",
            description = "The best players showcase their skills.",
            category = EventCategory.BASKETBALL,
            posterImage = "basketball2",
            price = 90.00
        ),
        Event(
            id = "7",
            title = "College Basketball Tournament",
            date = "2024-09-02",
            time = "19:00",
            location = "University Sports Center",
            description = "Top college teams compete for the title.",
            category = EventCategory.BASKETBALL,
            posterImage = "basketball3",
            price = 35.00
        ),
        Event(
            id = "8",
            title = "3x3 Street Basketball Championship",
            date = "2024-09-08",
            time = "17:00",
            location = "Downtown Court",
            description = "Fast-paced street basketball action.",
            category = EventCategory.BASKETBALL,
            posterImage = "basketball4",
            price = 25.00
        ),
        // Other Events (using poster images)
        Event(
            id = "9",
            title = "International Music Concert",
            date = "2024-08-15",
            time = "20:00",
            location = "Grand Hall, City Center",
            description = "A spectacular night with world-renowned artists.",
            category = EventCategory.MUSIC,
            posterImage = "poster",
            price = 50.00
        ),
        Event(
            id = "10",
            title = "Jazz Night Festival",
            date = "2024-08-18",
            time = "21:00",
            location = "Blue Note Club",
            description = "An evening of smooth jazz and great vibes.",
            category = EventCategory.MUSIC,
            posterImage = "poster2",
            price = 40.00
        ),
        Event(
            id = "11",
            title = "Shakespeare in the Park: Hamlet",
            date = "2024-09-01",
            time = "18:30",
            location = "Central Park Amphitheatre",
            description = "A modern adaptation of the classic tragedy.",
            category = EventCategory.THEATRE,
            posterImage = "poster3",
            price = 25.00
        ),
        Event(
            id = "12",
            title = "Broadway Musical: The Phantom",
            date = "2024-09-03",
            time = "19:30",
            location = "Grand Theatre",
            description = "A mesmerizing musical experience.",
            category = EventCategory.THEATRE,
            posterImage = "poster4",
            price = 55.00
        ),
        Event(
            id = "13",
            title = "Summer Sports Festival",
            date = "2024-08-30",
            time = "14:00",
            location = "Sports Complex",
            description = "A day full of exciting sports activities and competitions.",
            category = EventCategory.SPORTS,
            posterImage = "poster5",
            price = 40.00
        ),
        Event(
            id = "14",
            title = "Comedy Night Special",
            date = "2024-09-06",
            time = "20:00",
            location = "Laugh Factory",
            description = "Top comedians bring the laughs.",
            category = EventCategory.THEATRE,
            posterImage = "poster6",
            price = 30.00
        ),
        Event(
            id = "15",
            title = "Classical Orchestra Performance",
            date = "2024-09-10",
            time = "19:00",
            location = "Symphony Hall",
            description = "An evening of classical masterpieces.",
            category = EventCategory.MUSIC,
            posterImage = "poster7",
            price = 45.00
        )
    )

    fun getAllEvents(): List<Event> {
        return events
    }

    fun getEventById(id: String): Event? {
        return events.find { it.id == id }
    }
}
