package com.example.itinera.data.network

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// ------------- Retrofit Output Models -------------

data class PlacesSearchResponse(
    @SerializedName("places") val places: List<GooglePlace>?
)

data class GooglePlace(
    @SerializedName("id") val id: String?,
    @SerializedName("displayName") val displayName: DisplayName?,
    @SerializedName("formattedAddress") val formattedAddress: String?,
    @SerializedName("location") val location: PlaceLocation?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("userRatingCount") val userRatingCount: Int?
)

data class DisplayName(
    @SerializedName("text") val text: String?,
    @SerializedName("languageCode") val languageCode: String?
)

data class PlaceLocation(
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?
)

// ------------- Application Inputs -------------

data class TextSearchRequest(
    @SerializedName("textQuery") val textQuery: String
)

interface PlacesApiService {

    @POST("v1/places:searchText")
    suspend fun searchText(
        @Body request: TextSearchRequest,
        @Header("X-Goog-Api-Key") apiKey: String,
        @Header("X-Goog-FieldMask") fieldMask: String = "places.id,places.displayName,places.formattedAddress,places.location,places.rating,places.userRatingCount"
    ): PlacesSearchResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://places.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder().build()

    val instance: PlacesApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(PlacesApiService::class.java)
    }
}
