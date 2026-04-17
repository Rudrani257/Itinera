package com.example.itinera.domain.models

enum class PlaceCategory {
    SIGHTSEEING, DINING, RELAXATION, SHOPPING, VIEWPOINT, CULTURE, TEMPLE, NATURE, HIDDEN_GEM
}

data class PlaceEntity(
    val id: String,
    val name: String,
    val description: String,
    val category: PlaceCategory,
    val lat: Double,
    val lng: Double,
    val state: String,
    val city: String,
    val clusterRegion: String, // e.g., "South Mumbai", "Amer Area"
    val timeRequiredMins: Int = 90,
    val rating: Double = 4.5,
    val nearbySuggestions: List<String> = emptyList()
) {
    val imageUrl: String
        get() = com.example.itinera.data.local.OfflineImageDatabase.placeImages[id].orEmpty()
}
