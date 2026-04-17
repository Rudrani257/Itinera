package com.example.itinera.domain.Logic

import com.example.itinera.data.local.OfflinePlacesProvider
import com.example.itinera.domain.models.PlaceCategory
import com.example.itinera.domain.models.PlaceEntity
import kotlin.random.Random

object StateItineraryBalancer {

    /**
     * Generates a balanced, repetition-free itinerary for a specific state.
     * @param stateName The target state
     * @param days Total duration of the trip
     * @return A map of Day Number to List of Places
     */
    fun generateBalancedItinerary(stateName: String, days: Int): Map<Int, List<PlaceEntity>> {
        val allPool = OfflinePlacesProvider.getPlacesForState(stateName).toMutableList()
        val itinerary = mutableMapOf<Int, List<PlaceEntity>>()
        
        if (allPool.isEmpty()) return emptyMap()

        // Track used IDs to ensure zero repetition
        val usedIds = mutableSetOf<String>()

        for (day in 1..days) {
            val dayPlan = mutableListOf<PlaceEntity>()
            
            // 1. Pick 2 SIGHTSEEING or NATURE spots as anchors
            val anchors = allPool.filter { 
                (it.category == PlaceCategory.SIGHTSEEING || it.category == PlaceCategory.NATURE) && !usedIds.contains(it.id) 
            }.shuffled().take(2)
            dayPlan.addAll(anchors)
            usedIds.addAll(anchors.map { it.id })

            // 2. Pick 1 CULTURE or TEMPLE spot
            val culture = allPool.filter { 
                (it.category == PlaceCategory.CULTURE || it.category == PlaceCategory.TEMPLE) && !usedIds.contains(it.id) 
            }.shuffled().take(1).firstOrNull()
            culture?.let {
                dayPlan.add(it)
                usedIds.add(it.id)
            }

            // 3. Pick 1 DINING spot
            val dining = allPool.filter { 
                it.category == PlaceCategory.DINING && !usedIds.contains(it.id) 
            }.shuffled().take(1).firstOrNull()
            dining?.let {
                dayPlan.add(it)
                usedIds.add(it.id)
            }

            // 4. Fill to 5-6 spots with HIDDEN_GEM, SHOPPING, or VIEWPOINT
            val extrasCount = 5 - dayPlan.size
            if (extrasCount > 0) {
                val extras = allPool.filter { 
                    !usedIds.contains(it.id) 
                }.shuffled().take(extrasCount)
                dayPlan.addAll(extras)
                usedIds.addAll(extras.map { it.id })
            }

            itinerary[day] = dayPlan.sortedBy { it.rating }.reversed()
        }

        return itinerary
    }
}
