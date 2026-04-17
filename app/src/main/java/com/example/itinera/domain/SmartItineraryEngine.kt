package com.example.itinera.domain

import com.example.itinera.data.ActivityStatus
import com.example.itinera.domain.models.PlaceCategory
import com.example.itinera.domain.models.PlaceEntity
import kotlin.math.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class SmartItineraryEngine {

    suspend fun fetchDynamicPlaces(targetDestination: String, apiKey: String, numDays: Int): List<PlaceEntity> {
        // If no API key is provided, try to fallback to our mock database to prevent crashing
        if (apiKey.isBlank() || apiKey == "YOUR_GOOGLE_MAPS_KEY_HERE") {
            val dest = targetDestination.lowercase()
            return com.example.itinera.data.local.OfflinePlacesProvider.allPlaces.filter { place -> 
                place.state.lowercase().contains(dest) || place.city.lowercase().contains(dest) 
            }
        }

        return coroutineScope {
            // Base queries suitable for 1-2 days
            val baseQueries = mutableListOf(
                "Top famous tourist attractions in $targetDestination" to PlaceCategory.SIGHTSEEING,
                "Best viewpoints and natural scenic spots in $targetDestination" to PlaceCategory.VIEWPOINT,
                "Famous local restaurants and cafes in $targetDestination" to PlaceCategory.DINING,
                "Best shopping markets and heritage spots in $targetDestination" to PlaceCategory.SHOPPING,
                "Popular relaxing spots or beaches in $targetDestination" to PlaceCategory.RELAXATION
            )
            
            // Broader queries for 3-5 days
            if (numDays >= 3) {
                baseQueries.addAll(listOf(
                    "Historical museums, forts, and architecture in $targetDestination" to PlaceCategory.CULTURE,
                    "Popular street food and night markets in $targetDestination" to PlaceCategory.DINING,
                    "Famous temples, churches, and spiritual sites in $targetDestination" to PlaceCategory.CULTURE,
                    "Large shopping malls and lifestyle centers in $targetDestination" to PlaceCategory.SHOPPING,
                    "City parks, gardens, and botanical reserves in $targetDestination" to PlaceCategory.RELAXATION
                ))
            }
            
            // Extremely broad expansion for 6+ days
            if (numDays >= 6) {
                baseQueries.addAll(listOf(
                    "Hidden gems and offbeat local spots in $targetDestination" to PlaceCategory.CULTURE,
                    "Fine dining and highly rated exotic restaurants in $targetDestination" to PlaceCategory.DINING,
                    "Boutique shopping and artisan craft stores in $targetDestination" to PlaceCategory.SHOPPING,
                    "Lakes, waterfronts, or surrounding nature trails near $targetDestination" to PlaceCategory.RELAXATION,
                    "Cultural centers and art galleries in $targetDestination" to PlaceCategory.CULTURE
                ))
            }
            
            val deferredResults = baseQueries.map { (query, category) ->
                async {
                    try {
                        val response = com.example.itinera.data.network.RetrofitClient.instance.searchText(
                            com.example.itinera.data.network.TextSearchRequest(query),
                            apiKey
                        )
                        response.places?.map { googlePlace ->
                            val lat = googlePlace.location?.latitude ?: 0.0
                            val lng = googlePlace.location?.longitude ?: 0.0
                            // Round lat/lng to 2 decimal places to cluster nearby places together (approx 1.11km radius)
                            val clusterProxy = "Region_${(lat * 100).toInt()}_${(lng * 100).toInt()}"
                            
                            PlaceEntity(
                                id = googlePlace.id ?: java.util.UUID.randomUUID().toString(),
                                name = googlePlace.displayName?.text ?: "Unknown Place",
                                description = googlePlace.formattedAddress ?: "Local destination in $targetDestination",
                                category = category,
                                lat = lat,
                                lng = lng,
                                state = targetDestination,
                                city = targetDestination,
                                clusterRegion = clusterProxy,
                                timeRequiredMins = if (category == PlaceCategory.DINING) 60 else 120,
                                rating = googlePlace.rating ?: 4.0,
                                nearbySuggestions = emptyList()
                            )
                        } ?: emptyList()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        emptyList()
                    }
                }
            }
            
            deferredResults.awaitAll().flatten().distinctBy { it.id }.filter { it.lat != 0.0 }
        }
    }

    /**
     * Dynamically generates a chronological, proximity-sorted multi-day timeline where places 
     * are strictly consumed without repetition, adhering to geographic constraints.
     */
    fun generateMultiDayTimeline(
        allDestPlaces: List<PlaceEntity>,
        numDays: Int,
        preferences: Set<String>
    ): List<List<TimelineActivityData>> {
        if (allDestPlaces.isEmpty() || numDays <= 0) return emptyList()

        // Preference -> category matching. If nothing is selected, treat everything as preferred.
        val preferredCategories: Set<PlaceCategory> = preferredCategoriesFromInterests(preferences)

        // Enforce 4–5 places/day and spread extras evenly across days.
        // NOTE: PlannerViewModel should cap numDays so totalMin fits availablePlaces.
        val dailyCounts = computeDailyCounts(allDestPlaces.size, numDays)

        val remainingPlaces = allDestPlaces.toMutableList()

        val resultDays = mutableListOf<MutableList<TimelineActivityData>>()

        for (dayIndex in 0 until numDays) {
            val daySize = dailyCounts[dayIndex]

            if (remainingPlaces.isEmpty()) {
                resultDays.add(mutableListOf())
                continue
            }

            val anchorCityKey = remainingPlaces.firstOrNull()?.city?.ifBlank { remainingPlaces.first().clusterRegion } ?: ""

            val anchor = remainingPlaces
                .filter { it.category in preferredCategories }
                .maxByOrNull { it.rating }
                ?: remainingPlaces.maxByOrNull { it.rating }

            if (anchor == null) {
                resultDays.add(mutableListOf())
                continue
            }

            val anchorAreaKey = anchor.city.ifBlank { anchor.clusterRegion.ifBlank { anchor.state } }
            val ordered = mutableListOf<PlaceEntity>()
            ordered.add(anchor)
            remainingPlaces.removeAll { it.id == anchor.id }

            // Build a proximity chain so all day stops are "nearby" (even if city boundaries shift slightly).
            while (ordered.size < daySize && remainingPlaces.isNotEmpty()) {
                val preferredCandidates = remainingPlaces.filter { it.category in preferredCategories }
                val candidatesBase = if (preferredCandidates.isNotEmpty()) preferredCandidates else remainingPlaces

                val candidatesSameArea = candidatesBase.filter { (it.city.ifBlank { it.clusterRegion.ifBlank { it.state } }) == anchorAreaKey }
                val candidates = if (candidatesSameArea.isNotEmpty()) candidatesSameArea else candidatesBase

                val current = ordered.last()
                val next = candidates.minByOrNull { place ->
                    val dist = calculateDistanceKm(current.lat, current.lng, place.lat, place.lng)
                    val catPenalty = if (ordered.lastOrNull()?.category == place.category) 3.0 else 0.0
                    dist + catPenalty
                } ?: break

                ordered.add(next)
                remainingPlaces.removeAll { it.id == next.id }
            }

            val dayTimeline = mutableListOf<TimelineActivityData>()
            ordered.forEachIndexed { index, place ->
                val transitMins = if (index < ordered.lastIndex) {
                    val nextPlace = ordered[index + 1]
                    val distKm = calculateDistanceKm(place.lat, place.lng, nextPlace.lat, nextPlace.lng)
                    max(10, (distKm * 5).toInt())
                } else 0

                // Remove fixed time ranges. UI still shows "Est. X mins" separately.
                dayTimeline.add(
                    TimelineActivityData(
                        arrivalTime = "",
                        departureTime = "",
                        transitTimeToNextMins = transitMins,
                        place = place,
                        status = if (place.category in preferredCategories) ActivityStatus.PENDING else ActivityStatus.SKIPPED
                    )
                )
            }

            resultDays.add(dayTimeline)
        }

        // 2) Re-optimize: refill SKIPPED items using any remaining unvisited preferred places (no API calls).
        val remainingByArea = remainingPlaces
            .groupBy { it.city.ifBlank { it.clusterRegion.ifBlank { it.state } } }
            .mapValues { (_, v) -> v.sortedByDescending { it.rating }.toMutableList() }
            .toMutableMap()

        refillSkippedPlaces(resultDays, remainingByArea, preferredCategories)
        return resultDays
    }

    private fun preferredCategoriesFromInterests(interests: Set<String>): Set<PlaceCategory> {
        if (interests.isEmpty()) return PlaceCategory.values().toSet()

        val normalized = interests.map { it.lowercase().trim() }.toSet()

        val wantsRelax = normalized.any { it in setOf("relax", "beach", "wildlife", "nature", "leisure") }
        val wantsCulture = normalized.any { it in setOf("culture", "history", "heritage", "food", "temple", "nightlife") }
        val wantsAdventure = normalized.any { it in setOf("adventure", "mountains", "trek", "outdoors", "scenic") }

        val cats = mutableSetOf<PlaceCategory>()
        if (wantsRelax) cats.addAll(listOf(PlaceCategory.RELAXATION, PlaceCategory.NATURE, PlaceCategory.VIEWPOINT))
        if (wantsCulture) cats.addAll(listOf(PlaceCategory.CULTURE, PlaceCategory.TEMPLE, PlaceCategory.SIGHTSEEING))
        if (wantsAdventure) cats.addAll(listOf(PlaceCategory.HIDDEN_GEM, PlaceCategory.NATURE, PlaceCategory.VIEWPOINT))

        // If interests didn't map cleanly, fall back to "everything is acceptable".
        return if (cats.isEmpty()) PlaceCategory.values().toSet() else cats
    }

    private fun computeDailyCounts(totalPlaces: Int, numDays: Int): List<Int> {
        val minTotal = numDays * 4
        val maxTotal = numDays * 5

        // Defensive: if the caller didn't cap numDays, ensure we don't exceed available data.
        val targetTotal = totalPlaces.coerceIn(minTotal, maxTotal)

        val base = 4
        val daily = MutableList(numDays) { base }
        val extras = targetTotal - (numDays * base) // each extra adds +1 place/day
        if (extras <= 0) return daily

        // Round-robin distribution for even spread.
        for (i in 0 until extras) {
            daily[i % numDays] = daily[i % numDays] + 1
        }
        return daily
    }

    private fun orderByProximity(selected: List<PlaceEntity>): List<PlaceEntity> {
        if (selected.size <= 1) return selected

        val remaining = selected.toMutableList()
        val ordered = mutableListOf<PlaceEntity>()

        // Start from the highest-rated, which typically yields a good local ordering anchor.
        var current = remaining.maxByOrNull { it.rating } ?: remaining.first()
        ordered.add(current)
        remaining.remove(current)

        while (remaining.isNotEmpty()) {
            val next = remaining.minByOrNull { place ->
                val dist = calculateDistanceKm(current.lat, current.lng, place.lat, place.lng)
                // Tiny penalty if the category repeats to keep variety within the day.
                val catPenalty = if (ordered.lastOrNull()?.category == place.category) 3.0 else 0.0
                dist + catPenalty
            } ?: break

            ordered.add(next)
            remaining.remove(next)
            current = next
        }

        return ordered
    }

    private fun refillSkippedPlaces(
        days: MutableList<MutableList<TimelineActivityData>>,
        remainingByArea: MutableMap<String, MutableList<PlaceEntity>>,
        preferredCategories: Set<PlaceCategory>
    ) {
        for (dayIdx in days.indices) {
            val day = days[dayIdx]
            for (pos in day.indices) {
                val activity = day[pos]
                if (activity.status != ActivityStatus.SKIPPED) continue

                val areaKey = activity.place.city.ifBlank { activity.place.clusterRegion.ifBlank { activity.place.state } }
                val remainingInArea = remainingByArea[areaKey].orEmpty()

                val replacement = remainingInArea
                    .filter { it.category in preferredCategories }
                    .maxByOrNull { it.rating }

                if (replacement != null) {
                    // Mark it preferred and swap in the replacement.
                    days[dayIdx][pos] = activity.copy(
                        place = replacement,
                        status = ActivityStatus.PENDING
                    )
                    // Consume from remaining pool.
                    remainingByArea[areaKey]?.removeAll { it.id == replacement.id }
                }
            }

            // Recompute transit times for the updated day order/placements.
            for (i in 0 until day.size) {
                val nextTransit = if (i < day.lastIndex) {
                    val cur = day[i].place
                    val nxt = day[i + 1].place
                    val distKm = calculateDistanceKm(cur.lat, cur.lng, nxt.lat, nxt.lng)
                    max(10, (distKm * 5).toInt())
                } else 0

                days[dayIdx][i] = day[i].copy(transitTimeToNextMins = nextTransit)
            }
        }
    }

    private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }


}

data class TimelineActivityData(
    val arrivalTime: String,
    val departureTime: String,
    val transitTimeToNextMins: Int,
    val place: PlaceEntity,
    val status: ActivityStatus = ActivityStatus.PENDING
)
