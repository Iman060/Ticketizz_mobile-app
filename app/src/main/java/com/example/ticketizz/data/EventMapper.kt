package com.example.ticketizz.data

import com.example.ticketizz.api.EventDto
import com.example.ticketizz.model.Event
import com.example.ticketizz.model.EventCategory

/**
 * Mapper to convert API DTOs to domain models
 * Follows clean architecture (API layer ≠ Domain layer)
 */
object EventMapper {
    
    /**
     * Convert EventDto (from API) to Event (domain model)
     * Maps String category from API to EventCategory enum
     */
    fun toEvent(dto: EventDto): Event {
        return Event(
            id = dto.id,
            title = dto.title,
            date = dto.date,
            time = dto.time,
            location = dto.location,
            description = dto.description,
            category = mapCategoryStringToEnum(dto.category),
            posterImage = dto.posterImage,
            price = dto.price
        )
    }
    
    /**
     * Convert list of EventDtos to list of Events
     */
    fun toEventList(dtos: List<EventDto>): List<Event> {
        return dtos.map { toEvent(it) }
    }
    
    /**
     * Map category string from API to EventCategory enum
     */
    private fun mapCategoryStringToEnum(categoryString: String): EventCategory {
        return when (categoryString.uppercase()) {
            "MUSIC" -> EventCategory.MUSIC
            "FOOTBALL" -> EventCategory.FOOTBALL
            "BASKETBALL" -> EventCategory.BASKETBALL
            "THEATRE" -> EventCategory.THEATRE
            "SPORTS" -> EventCategory.SPORTS
            else -> EventCategory.MUSIC
        }
    }
}
