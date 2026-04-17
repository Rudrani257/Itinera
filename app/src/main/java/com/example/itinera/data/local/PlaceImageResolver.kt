package com.example.itinera.data.local

import com.example.itinera.domain.models.PlaceEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.nio.charset.StandardCharsets

private const val API_HOST = "https://en.wikipedia.org"
private const val COUNTRY = "India"
private const val USER_AGENT = "Itinera/1.0 (place-image-resolver)"
private val resolvedPlaceImages = linkedMapOf<String, String?>()

object PlaceImageResolver {
    suspend fun resolve(place: PlaceEntity): String? {
        if (resolvedPlaceImages.containsKey(place.id)) {
            return resolvedPlaceImages[place.id]
        }

        val localAsset = OfflineImageDatabase.assetImagePaths[place.id]
        val curatedExact = OfflineImageDatabase.placeImages[place.id]
            .takeIf { !it.isNullOrBlank() }

        val resolved = localAsset ?: curatedExact ?: fetchThumbnailUrl(place)

        resolvedPlaceImages[place.id] = resolved
        return resolved
    }

}

private suspend fun fetchThumbnailUrl(place: PlaceEntity): String? = withContext(Dispatchers.IO) {
    val query = buildQuery(place)
    val selected = searchWikipedia(query)
        .filter { it.thumbnailUrl.isNotBlank() }
        .map { candidate -> candidate to score(place, candidate) }
        .sortedByDescending { it.second }
        .firstOrNull { (candidate, candidateScore) ->
            candidateScore >= 190 && isRelevant(place, candidate)
        }

    if (selected != null) {
        return@withContext fetchSummaryThumbnail(selected.first.title, place)
            ?: normalizeThumbnailUrl(selected.first.thumbnailUrl)
    }

    null
}

private fun buildQuery(place: PlaceEntity): String = listOf(
    place.name.trim(),
    place.city.trim(),
    place.state.trim(),
    COUNTRY
).joinToString(", ")

private fun searchWikipedia(query: String): List<SearchResult> {
    val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString()).replace("+", "%20")
    val connection = (URL("$API_HOST/w/rest.php/v1/search/page?q=$encodedQuery&limit=5").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 4000
        readTimeout = 4000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", USER_AGENT)
    }

    return try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val pages = JSONObject(body).optJSONArray("pages") ?: return emptyList()
        buildList {
            for (index in 0 until pages.length()) {
                val page = pages.optJSONObject(index) ?: continue
                val thumbnailUrl = page.optJSONObject("thumbnail")?.optString("url").orEmpty()
                add(
                    SearchResult(
                        title = page.optString("title"),
                        description = page.optString("description"),
                        excerpt = page.optString("excerpt"),
                        thumbnailUrl = thumbnailUrl
                    )
                )
            }
        }
    } catch (_: FileNotFoundException) {
        emptyList()
    } catch (_: Exception) {
        emptyList()
    } finally {
        connection.disconnect()
    }
}

private fun fetchSummaryThumbnail(title: String, place: PlaceEntity): String? {
    val encodedTitle = URLEncoder.encode(title.replace(' ', '_'), StandardCharsets.UTF_8.toString())
    val connection = (URL("$API_HOST/api/rest_v1/page/summary/$encodedTitle").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 4000
        readTimeout = 4000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", USER_AGENT)
    }

    return try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val summary = JSONObject(body)
        val summaryResult = SearchResult(
            title = summary.optString("title"),
            description = summary.optString("description"),
            excerpt = summary.optString("extract"),
            thumbnailUrl = summary.optJSONObject("thumbnail")?.optString("source").orEmpty()
        )
        summaryResult.thumbnailUrl
            .takeIf { it.isNotBlank() && isRelevant(place, summaryResult) }
            ?.let(::normalizeThumbnailUrl)
    } catch (_: FileNotFoundException) {
        null
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}

private fun score(place: PlaceEntity, result: SearchResult): Int {
    val placeName = normalize(place.name)
    val baseName = normalize(place.name.substringBefore("(").trim())
    val overrideTitles = OfflineImageDatabase.pageTitleOverrides[place.id].orEmpty().map(::normalize)
    val title = normalize(result.title)
    val description = normalize("${result.description} ${result.excerpt}")
    val city = normalize(place.city)
    val state = normalize(place.state)
    val country = normalize(COUNTRY)

    val exactNames = (listOf(placeName, baseName) + overrideTitles).filter { it.isNotBlank() }.distinct()
    val tokenSet = exactNames.flatMap { it.split(" ") }.filter { it.length > 2 }.toSet()

    var score = 0
    if (exactNames.any { title == it }) score += 140
    if (exactNames.any { title.contains(it) }) score += 90
    score += tokenSet.count { title.contains(it) } * 14
    score += tokenSet.count { description.contains(it) } * 8
    if (city.isNotBlank() && (title.contains(city) || description.contains(city))) score += 40
    if (state.isNotBlank() && (title.contains(state) || description.contains(state))) score += 35
    if (country.isNotBlank() && description.contains(country)) score += 10
    if (title.startsWith(baseName) || title.endsWith(baseName)) score += 20
    if (overrideTitles.any { title == it }) score += 25

    return score
}

private fun isRelevant(place: PlaceEntity, result: SearchResult): Boolean {
    val normalizedTitle = normalize(result.title)
    val normalizedDescription = normalize("${result.description} ${result.excerpt}")
    val placeNames = listOf(
        normalize(place.name),
        normalize(place.name.substringBefore("(").trim())
    ).filter { it.isNotBlank() }
    val overrideTitles = OfflineImageDatabase.pageTitleOverrides[place.id].orEmpty().map(::normalize)
    val allowedTitles = (placeNames + overrideTitles).distinct()

    if (normalizedTitle.isBlank()) return false
    if (isRejectedResult(normalizedTitle, normalizedDescription)) return false

    val nameMatches = allowedTitles.any { candidate ->
        normalizedTitle == candidate ||
            normalizedTitle.contains(candidate) ||
            candidate.contains(normalizedTitle)
    }
    if (!nameMatches) return false

    val city = normalize(place.city)
    val state = normalize(place.state)
    val cityMatches = city.isNotBlank() && (
        normalizedDescription.contains(city) || normalizedTitle.contains(city)
        )
    val stateMatches = state.isNotBlank() && (
        normalizedDescription.contains(state) || normalizedTitle.contains(state)
        )

    return cityMatches || stateMatches
}

private fun isRejectedResult(title: String, description: String): Boolean {
    val haystack = "$title $description"
    val rejectedMarkers = listOf(
        "disambiguation",
        "list of",
        "album",
        "song",
        "film",
        "tv series",
        "novel",
        "constituency"
    )
    return rejectedMarkers.any { haystack.contains(it) }
}

private fun normalize(value: String): String =
    value.lowercase()
        .replace(Regex("[^a-z0-9 ]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

private fun normalizeThumbnailUrl(url: String): String =
    url.replace(Regex("/\\d+px-"), "/640px-")

private data class SearchResult(
    val title: String,
    val description: String,
    val excerpt: String,
    val thumbnailUrl: String
)
