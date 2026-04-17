package com.example.itinera.data.local

import com.example.itinera.domain.models.PlaceEntity

object StateImageRepository {
    private val fallbackStateImages = mapOf(
        "rajasthan" to listOf(
            "file:///android_asset/place_images/rj_1.jpg",
            "file:///android_asset/place_images/rj_5.jpg",
            "file:///android_asset/place_images/rj_4.jpg"
        ),
        "goa" to listOf(
            "file:///android_asset/place_images/goa_7.jpg",
            "file:///android_asset/place_images/goa_16.jpg",
            "file:///android_asset/place_images/goa_2.jpg"
        ),
        "kerala" to listOf(
            "file:///android_asset/place_images/kl_15.jpg",
            "file:///android_asset/place_images/kl_31.jpg",
            "file:///android_asset/place_images/kl_15.jpg"
        ),
        "kashmir" to listOf(
            "file:///android_asset/place_images/ks_1.jpg",
            "file:///android_asset/place_images/ks_27.jpg",
            "file:///android_asset/place_images/ks_1.jpg"
        ),
        "delhi" to listOf(
            "file:///android_asset/place_images/dl_1.jpg",
            "file:///android_asset/place_images/dl_6.jpg",
            "file:///android_asset/place_images/dl_1.jpg"
        ),
        "maharashtra" to listOf(
            "file:///android_asset/place_images/mh_8.jpg",
            "file:///android_asset/place_images/mh_6.jpg",
            "file:///android_asset/place_images/mh_8.jpg"
        ),
        "gujarat" to listOf(
            "file:///android_asset/place_images/gj_1.jpg",
            "file:///android_asset/place_images/gj_1.jpg",
            "file:///android_asset/place_images/gj_1.jpg"
        ),
        "assam" to listOf(
            "file:///android_asset/place_images/as_2.jpg",
            "file:///android_asset/place_images/as_1.jpg",
            "file:///android_asset/place_images/as_2.jpg"
        ),
        "himachal pradesh" to listOf(
            "file:///android_asset/place_images/hp_1.jpg",
            "file:///android_asset/place_images/hp_4.jpg",
            "file:///android_asset/place_images/hp_5.jpg"
        ),
        "tamil nadu" to listOf(
            "file:///android_asset/place_images/tn_6.jpg",
            "file:///android_asset/place_images/tn_6.jpg",
            "file:///android_asset/place_images/tn_6.jpg"
        ),
        "karnataka" to listOf(
            "file:///android_asset/place_images/ka_1.jpg",
            "file:///android_asset/place_images/ka_2.jpg",
            "file:///android_asset/place_images/ka_3.jpg"
        ),
        "meghalaya" to listOf(
            "file:///android_asset/place_images/mg_2.jpg",
            "file:///android_asset/place_images/mg_6.jpg",
            "file:///android_asset/place_images/mg_2.jpg"
        )
    )

    private val resolvedStateImages = linkedMapOf<String, List<String>>()

    suspend fun resolveImagesFor(stateName: String, limit: Int = 3): List<String> {
        val normalizedState = normalize(stateName)
        resolvedStateImages[normalizedState]?.takeIf { it.isNotEmpty() }?.let { return it.take(limit) }

        val candidatePlaces = OfflinePlacesProvider.getPlacesForState(stateName)
            .sortedWith(
                compareByDescending<PlaceEntity> { it.rating }
                    .thenBy { it.name }
            )
            .distinctBy { "${normalize(it.name)}|${normalize(it.city)}" }
            .take(limit * 4)

        val resolved = buildList {
            for (place in candidatePlaces) {
                val imageUrl = PlaceImageResolver.resolve(place)
                    ?: place.imageUrl.takeIf { it.isNotBlank() }
                if (!imageUrl.isNullOrBlank() && imageUrl !in this) {
                    add(imageUrl)
                }
                if (size >= limit) break
            }
        }

        val finalImages = if (resolved.isNotEmpty()) {
            resolved
        } else {
            fallbackStateImages[normalizedState].orEmpty().distinct().take(limit)
        }

        if (finalImages.isNotEmpty()) {
            resolvedStateImages[normalizedState] = finalImages
        }

        return finalImages
    }

    fun headerImagesFor(stateName: String): List<String> =
        resolvedStateImages[normalize(stateName)]
            ?: fallbackStateImages[normalize(stateName)].orEmpty()

    fun imagesFor(stateName: String): List<String> = headerImagesFor(stateName)

    private fun normalize(value: String): String =
        value.lowercase().trim()
}
