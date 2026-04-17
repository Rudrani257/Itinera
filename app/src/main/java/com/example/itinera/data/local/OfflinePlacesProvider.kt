package com.example.itinera.data.local

import com.example.itinera.domain.models.PlaceCategory
import com.example.itinera.domain.models.PlaceEntity

/**
 * A comprehensive offline database to power Itinera when live Google Places API is unavailable.
 * Contains 30-50 diverse places per major state (Rajasthan, Goa, Kerala, Kashmir, Delhi)
 * ensuring zero starvation for multi-day trips.
 */
object OfflinePlacesProvider {

    val placeImages = mapOf(
        // Rajasthan
        "Amer Fort" to "https://images.unsplash.com/photo-1477587458883-47145ed94245?q=80&w=800",
        "Jal Mahal" to "https://images.unsplash.com/photo-1605629713998-167cdc70fa6e?q=80&w=800",
        "City Palace" to "https://images.unsplash.com/photo-1599661555350-a50d2e82506e?q=80&w=800",
        "Hawa Mahal" to "https://images.unsplash.com/photo-1557690756-62754e561982?q=80&w=800",
        "City Palace Udaipur" to "https://images.unsplash.com/photo-1588616428751-249ee82a60e0?q=80&w=800",
        "Mehrangarh Fort" to "https://images.unsplash.com/photo-1570168007204-dfb528c6858f?q=80&w=800",
        "Jaisalmer Fort" to "https://images.unsplash.com/photo-1628126235206-5260b9ebef0e?q=80&w=800",

        // Maharashtra
        "Gateway of India" to "https://images.unsplash.com/photo-1570168007204-dfb528c6858f?q=80&w=800",
        "Marine Drive" to "https://images.unsplash.com/photo-1567157577867-05ccb134000f?q=80&w=800",
        "Ajanta & Ellora" to "https://images.unsplash.com/photo-1521651201144-634f700b36ef?q=80&w=800",
        "Mahabaleshwar Hills" to "https://images.unsplash.com/photo-1569941199346-6088eabeb8c8?q=80&w=800",

        // Tamil Nadu
        "Meenakshi Amman Temple" to "https://images.unsplash.com/photo-1616429598205-d143bea4db46?q=80&w=800",
        "Brihadeeswara Temple" to "https://images.unsplash.com/photo-1582510003544-4d00b1f74d6f?q=80&w=800",
        "Mahabalipuram Shore Temple" to "https://images.unsplash.com/photo-1610488656608-f463375ea451?q=80&w=800",

        // Gujarat
        "Statue of Unity" to "https://images.unsplash.com/photo-1628126235206-5260b9ebef0e?q=80&w=800",
        "Rann of Kutch" to "https://images.unsplash.com/photo-1588616428751-249ee82a60e0?q=80&w=800",
        "Gir National Park" to "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?q=80&w=800",

        // Karnataka
        "Hampi Ruins" to "https://images.unsplash.com/photo-1600100397608-f010f41cb839?q=80&w=800",
        "Mysore Palace" to "https://images.unsplash.com/photo-1625488191295-a1c626cb3c82?q=80&w=800",
        "Jog Falls" to "https://images.unsplash.com/photo-1588710321262-6718aabcdcb0?q=80&w=800",

        // Assam
        "Kaziranga National Park" to "https://images.unsplash.com/photo-1582293041079-6816ea570992?q=80&w=800",
        "Kamakhya Temple" to "https://images.unsplash.com/photo-1542152862-2736b432a5ec?q=80&w=800",
        "Majuli Island" to "https://images.unsplash.com/photo-1533166946011-8fe754a1be70?q=80&w=800"
    )

    val allPlaces: List<PlaceEntity> by lazy {
        rajasthanPlaces() + goaPlaces() + keralaPlaces() + kashmirPlaces() +
                delhiPlaces() + maharashtraPlaces() + gujaratPlaces() + assamPlaces() +
                himachalPlaces() + tamilNaduPlaces() + karnatakaPlaces() + meghalayaPlaces()
    }

    fun getPlacesForState(stateName: String): List<PlaceEntity> {
        return when (stateName.lowercase()) {
            "rajasthan" -> rajasthanPlaces()
            "goa" -> goaPlaces()
            "kerala" -> keralaPlaces()
            "kashmir" -> kashmirPlaces()
            "delhi" -> delhiPlaces()
            "maharashtra" -> maharashtraPlaces()
            "gujarat" -> gujaratPlaces()
            "assam" -> assamPlaces()
            "himachal pradesh" -> himachalPlaces()
            "tamil nadu" -> tamilNaduPlaces()
            "karnataka" -> karnatakaPlaces()
            "meghalaya" -> meghalayaPlaces()
            else -> emptyList()
        }
    }

    private fun rajasthanPlaces() = listOf(
        // Jaipur - Sightseeing & Iconic
        PlaceEntity("rj_1", "Amer Fort", "Majestic hilltop fort with royal palaces and elephant rides.", PlaceCategory.SIGHTSEEING, 26.9855, 75.8513, "Rajasthan", "Jaipur", "Amer Route", 180, 4.8),
        PlaceEntity("rj_2", "Jal Mahal", "Palace sitting in the middle of Man Sagar Lake.", PlaceCategory.VIEWPOINT, 26.9536, 75.8459, "Rajasthan", "Jaipur", "Amer Route", 60, 4.6),
        PlaceEntity("rj_4", "City Palace", "Grand complex of courtyards, gardens, and buildings.", PlaceCategory.SIGHTSEEING, 26.9255, 75.8236, "Rajasthan", "Jaipur", "Pink City", 120, 4.7),
        PlaceEntity("rj_5", "Hawa Mahal", "The Palace of Winds, an iconic 5-story facade.", PlaceCategory.SIGHTSEEING, 26.9239, 75.8267, "Rajasthan", "Jaipur", "Pink City", 60, 4.6),
        PlaceEntity("rj_10", "Albert Hall Museum", "State museum with Indo-Saracenic architecture.", PlaceCategory.CULTURE, 26.9116, 75.8195, "Rajasthan", "Jaipur", "Central", 120, 4.5),
        PlaceEntity("rj_18", "Raj Mandir Cinema", "Famous meringue-shaped cinema landmark.", PlaceCategory.CULTURE, 26.9149, 75.8093, "Rajasthan", "Jaipur", "C-Scheme", 180, 4.5),
        PlaceEntity("rj_24", "Jantar Mantar", "UNESCO astronomical observatory.", PlaceCategory.SIGHTSEEING, 26.9248, 75.8245, "Rajasthan", "Jaipur", "Pink City", 90, 4.7),

        // Jaipur - Nature & Temples
        PlaceEntity("rj_11", "Birla Mandir", "Modern Hindu temple built of white marble.", PlaceCategory.TEMPLE, 26.8837, 75.8136, "Rajasthan", "Jaipur", "Central", 60, 4.6),
        PlaceEntity("rj_14", "Galtaji (Monkey Temple)", "Ancient Hindu pilgrimage site with natural springs.", PlaceCategory.TEMPLE, 26.9189, 75.8566, "Rajasthan", "Jaipur", "Eastern Outskirts", 120, 4.5),
        PlaceEntity("rj_13", "Sisodia Rani Garden", "Palace garden with tiered multi-level layouts.", PlaceCategory.NATURE, 26.9038, 75.8569, "Rajasthan", "Jaipur", "Eastern Outskirts", 90, 4.3),
        PlaceEntity("rj_25", "Central Park", "Largest city park with a musical fountain.", PlaceCategory.NATURE, 26.9015, 75.8055, "Rajasthan", "Jaipur", "Central", 60, 4.6),
        PlaceEntity("rj_26", "Kanak Vrindavan", "Ancient valley garden near Amer.", PlaceCategory.NATURE, 26.9538, 75.8520, "Rajasthan", "Jaipur", "Amer Route", 90, 4.4),

        // Jaipur - Food & Shopping
        PlaceEntity("rj_6", "Bapu Bazaar", "Vibrant market famous for textiles and jutis.", PlaceCategory.SHOPPING, 26.9174, 75.8243, "Rajasthan", "Jaipur", "Pink City", 120, 4.5),
        PlaceEntity("rj_7", "Baradari", "Modern Indian dining in a royal setting.", PlaceCategory.DINING, 26.9252, 75.8235, "Rajasthan", "Jaipur", "Pink City", 90, 4.6),
        PlaceEntity("rj_20", "Tapri Central", "Eclectic cafe overlooking Central Park.", PlaceCategory.DINING, 26.9031, 75.8062, "Rajasthan", "Jaipur", "C-Scheme", 90, 4.6),
        PlaceEntity("rj_15", "Masala Chowk", "Open-air food court with 21 local vendors.", PlaceCategory.DINING, 26.9110, 75.8157, "Rajasthan", "Jaipur", "Central", 90, 4.6),
        PlaceEntity("rj_27", "Rawat Mishtan Bhandar", "Legendary spot for Pyaaz Kachori.", PlaceCategory.DINING, 26.9220, 75.7980, "Rajasthan", "Jaipur", "Sindhi Camp", 45, 4.7),
        PlaceEntity("rj_17", "World Trade Park", "Massive modern shopping mall.", PlaceCategory.SHOPPING, 26.8509, 75.8051, "Rajasthan", "Jaipur", "Airport Area", 120, 4.6),

        // Udaipur - Lakeside & Royal
        PlaceEntity("ud_1", "City Palace Udaipur", "Stunning lakefront palace complex.", PlaceCategory.SIGHTSEEING, 24.5764, 73.6835, "Rajasthan", "Udaipur", "Lakeside", 150, 4.8),
        PlaceEntity("ud_2", "Lake Pichola Boat Ride", "Scenic boat ride passing Lake Palace.", PlaceCategory.SIGHTSEEING, 24.5724, 73.6784, "Rajasthan", "Udaipur", "Lakeside", 90, 4.9),
        PlaceEntity("ud_4", "Monsoon Palace", "Hilltop residence with panoramic views.", PlaceCategory.VIEWPOINT, 24.5828, 73.6441, "Rajasthan", "Udaipur", "Hills", 120, 4.6),
        PlaceEntity("ud_7", "Bagore Ki Haveli", "Museum with evening cultural shows.", PlaceCategory.CULTURE, 24.5794, 73.6811, "Rajasthan", "Udaipur", "Lakeside", 120, 4.7),

        // Udaipur - Nature & Hidden Gems
        PlaceEntity("ud_5", "Fateh Sagar Lake", "Serene lake with three small islands.", PlaceCategory.NATURE, 24.6022, 73.6749, "Rajasthan", "Udaipur", "Fateh Sagar", 120, 4.7),
        PlaceEntity("ud_6", "Saheliyon-ki-Bari", "Garden with lotus pools and marble elephants.", PlaceCategory.NATURE, 24.6033, 73.6853, "Rajasthan", "Udaipur", "North Udaipur", 90, 4.5),
        PlaceEntity("ud_11", "Jagdish Temple", "Large Hindu temple with Aryan architecture.", PlaceCategory.TEMPLE, 24.5800, 73.6830, "Rajasthan", "Udaipur", "Lakeside", 45, 4.6),
        PlaceEntity("ud_12", "Bahubali Hills", "Hidden gem viewpoint overlooking Badi Lake.", PlaceCategory.HIDDEN_GEM, 24.6150, 73.6050, "Rajasthan", "Udaipur", "Badi", 120, 4.7),
        PlaceEntity("ud_13", "Ambrai Ghat", "Peaceful lakeside step for sunset views.", PlaceCategory.HIDDEN_GEM, 24.5780, 73.6795, "Rajasthan", "Udaipur", "Lakeside", 60, 4.8),

        // Udaipur - Food & Shopping
        PlaceEntity("ud_3", "Ambrai Restaurant", "High-end lakeside dining.", PlaceCategory.DINING, 24.5786, 73.6791, "Rajasthan", "Udaipur", "Lakeside", 90, 4.7),
        PlaceEntity("ud_9", "Hathi Pol Bazaar", "Market known for miniature paintings.", PlaceCategory.SHOPPING, 24.5888, 73.6865, "Rajasthan", "Udaipur", "Central", 120, 4.3),
        PlaceEntity("ud_14", "Natraj Thali", "Best spot for authentic Rajasthani food.", PlaceCategory.DINING, 24.5850, 73.6930, "Rajasthan", "Udaipur", "City Center", 90, 4.5),

        // Jodhpur & Desert Gems
        PlaceEntity("jd_1", "Mehrangarh Fort", "Massive fort looming over Blue City.", PlaceCategory.SIGHTSEEING, 26.2978, 73.0186, "Rajasthan", "Jodhpur", "Fort Road", 180, 4.8),
        PlaceEntity("jd_3", "Umaid Bhawan Palace", "Palace, luxury hotel and museum.", PlaceCategory.SIGHTSEEING, 26.2801, 73.0470, "Rajasthan", "Jodhpur", "City Center", 150, 4.7),
        PlaceEntity("js_1", "Jaisalmer Fort", "The 'Golden Fort' made of yellow sandstone.", PlaceCategory.SIGHTSEEING, 26.9124, 70.9130, "Rajasthan", "Jaisalmer", "Fort Area", 180, 4.7),
        PlaceEntity("js_2", "Sam Sand Dunes", "Desert safari and sunset rides.", PlaceCategory.NATURE, 26.8247, 70.5146, "Rajasthan", "Jaisalmer", "Desert", 240, 4.6),
        PlaceEntity("js_6", "Tanot Mata Temple", "Miraculous temple near Pak border.", PlaceCategory.TEMPLE, 27.8000, 70.5000, "Rajasthan", "Jaisalmer", "Desert Outskirts", 120, 4.8),
        PlaceEntity("js_7", "Kuldhara Village", "Mystery-shrouded abandoned ghost village.", PlaceCategory.HIDDEN_GEM, 26.8680, 70.7850, "Rajasthan", "Jaisalmer", "Desert", 90, 4.4),
        PlaceEntity("js_8", "Gadisar Lake", "Historical man-made tank with ghats.", PlaceCategory.NATURE, 26.9077, 70.9239, "Rajasthan", "Jaisalmer", "City Center", 90, 4.5),
        PlaceEntity("rj_28", "Mount Abu Lake", "Only hill station scenery in Rajasthan.", PlaceCategory.NATURE, 24.5925, 72.7150, "Rajasthan", "Mount Abu", "Hills", 120, 4.6),
        PlaceEntity("rj_29", "Dilwara Temples", "Incredibly intricate marble carvings.", PlaceCategory.TEMPLE, 24.6100, 72.7210, "Rajasthan", "Mount Abu", "Hills", 90, 4.9)
    )

    private fun goaPlaces() = listOf(
        // North Goa shacks and beaches
        PlaceEntity("goa_1", "Aguada Fort", "17th-century Portuguese lighthouse and fort.", PlaceCategory.SIGHTSEEING, 15.4989, 73.7667, "Goa", "North Goa", "Coastal", 90, 4.5),
        PlaceEntity("goa_2", "Baga Beach", "Known for shacks, water sports and Tito's lane.", PlaceCategory.NATURE, 15.5553, 73.7517, "Goa", "North Goa", "Coastal", 180, 4.4),
        PlaceEntity("goa_3", "Thalassa", "Famous sunset Greek tavern.", PlaceCategory.DINING, 15.6179, 73.7381, "Goa", "Vagator", "Hills", 120, 4.7),
        PlaceEntity("goa_6", "Chapora Fort", "Iconic 'Dil Chahta Hai' sunset point.", PlaceCategory.VIEWPOINT, 15.6057, 73.7346, "Goa", "Vagator", "Hills", 90, 4.5),
        PlaceEntity("goa_26", "Arambol Sweet Water Lake", "Hidden lake at the end of the beach.", PlaceCategory.HIDDEN_GEM, 15.6880, 73.7050, "Goa", "North Goa", "Coastal", 120, 4.6),

        // Old Goa Heritage
        PlaceEntity("goa_7", "Basilica of Bom Jesus", "UNESCO world heritage cathedral.", PlaceCategory.CULTURE, 15.5009, 73.9116, "Goa", "Old Goa", "Heritage", 120, 4.7),
        PlaceEntity("goa_22", "Mangeshi Temple", "Stunning 450-year-old Hindu temple.", PlaceCategory.TEMPLE, 15.4393, 73.9785, "Goa", "Ponda", "Inland", 60, 4.7),
        PlaceEntity("goa_4", "Fontainhas", "Latin Quarter with colorful houses.", PlaceCategory.CULTURE, 15.4950, 73.8300, "Goa", "Panjim", "Heritage", 120, 4.6),

        // South Goa Serenity
        PlaceEntity("goa_16", "Palolem Beach", "Pristine crescent beach with silent discos.", PlaceCategory.NATURE, 15.0100, 74.0232, "Goa", "South Goa", "Coastal", 240, 4.7),
        PlaceEntity("goa_20", "Dudhsagar Falls", "Majestic four-tiered waterfall.", PlaceCategory.NATURE, 15.3144, 74.3143, "Goa", "South Goa", "Jungle", 240, 4.8),
        PlaceEntity("goa_18", "Cabo de Rama", "Cliffside fort overlooking the sea.", PlaceCategory.HIDDEN_GEM, 15.0886, 73.9198, "Goa", "South Goa", "Cliff", 90, 4.5),
        PlaceEntity("goa_27", "Cola Beach", "Private lagoon beach experience.", PlaceCategory.HIDDEN_GEM, 15.0580, 73.9650, "Goa", "South Goa", "Coastal", 180, 4.8),

        // Additional Goa stops to ensure 30+ places
        PlaceEntity("goa_28", "Vagator Beach", "Clifftop views and lively shacks along the Arabian Sea.", PlaceCategory.RELAXATION, 15.5695, 73.7470, "Goa", "North Goa", "Coastal", 180, 4.6),
        PlaceEntity("goa_29", "Calangute Beach", "Popular beach stretch known for watersports and sunsets.", PlaceCategory.RELAXATION, 15.5450, 73.7530, "Goa", "North Goa", "Coastal", 180, 4.5),
        PlaceEntity("goa_30", "Anjuna Beach", "Breezy sands with beach parties and music nights.", PlaceCategory.RELAXATION, 15.5780, 73.7478, "Goa", "North Goa", "Coastal", 180, 4.5),
        PlaceEntity("goa_31", "Anjuna Flea Market", "Flea market for crafts, clothing, and local souvenirs.", PlaceCategory.SHOPPING, 15.5750, 73.7480, "Goa", "North Goa", "Market", 120, 4.6),
        PlaceEntity("goa_32", "Mapusa Market", "Busy market in Mapusa for spices, produce, and street shopping.", PlaceCategory.SHOPPING, 15.4970, 73.8323, "Goa", "North Goa", "Market", 120, 4.5),
        PlaceEntity("goa_33", "Se Cathedral", "Grand 16th-century cathedral complex in Old Goa.", PlaceCategory.CULTURE, 15.4906, 73.8169, "Goa", "Old Goa", "Heritage", 120, 4.8),
        PlaceEntity("goa_34", "Reis Magos Fort", "Riverside fort with panoramic views of the Mandovi.", PlaceCategory.SIGHTSEEING, 15.5330, 73.7858, "Goa", "Panjim", "Riverside", 90, 4.6),
        PlaceEntity("goa_35", "Tiracol Fort", "Hilltop Portuguese fort overlooking the Tiracol River.", PlaceCategory.SIGHTSEEING, 15.7130, 74.1450, "Goa", "North Goa", "Fort", 120, 4.7),
        PlaceEntity("goa_36", "Salim Ali Bird Sanctuary", "A peaceful birding zone along the Mandovi River.", PlaceCategory.NATURE, 15.5130, 73.7970, "Goa", "Panjim", "Wetlands", 120, 4.6),
        PlaceEntity("goa_37", "Tambdi Surla Temple", "Ancient temple surrounded by greenery in Goa's interior.", PlaceCategory.TEMPLE, 15.7211, 74.1267, "Goa", "North Goa", "Heritage", 90, 4.6),
        PlaceEntity("goa_38", "Bondla Wildlife Sanctuary", "Forest sanctuary home to deer and many bird species.", PlaceCategory.NATURE, 15.3240, 74.0172, "Goa", "Ponda", "Jungle", 180, 4.5),
        PlaceEntity("goa_39", "Dona Paula Beach", "Sunset beach near the mouth of the Zuari River.", PlaceCategory.RELAXATION, 15.4457, 73.7984, "Goa", "Panjim", "Coastal", 150, 4.6),
        PlaceEntity("goa_40", "Curlies Beach Shack", "Known beach shack and dining spot at Anjuna.", PlaceCategory.DINING, 15.5717, 73.7478, "Goa", "North Goa", "Coastal", 120, 4.7),
        PlaceEntity("goa_41", "Fisherman's Wharf", "Seafood dining destination along the riverfront.", PlaceCategory.DINING, 15.5149, 73.8198, "Goa", "Panjim", "Riverside", 90, 4.6),
        PlaceEntity("goa_42", "Tito's Lane", "Famous nightlife lane lined with restaurants and bars.", PlaceCategory.DINING, 15.5520, 73.7569, "Goa", "North Goa", "Nightlife", 120, 4.5),
        PlaceEntity("goa_43", "Goa State Museum", "Museum showcasing Goan history, art, and artifacts.", PlaceCategory.CULTURE, 15.4902, 73.8277, "Goa", "Panjim", "Museum", 90, 4.4),
        PlaceEntity("goa_44", "St. Francis of Assisi Church", "Historic church known for its Portuguese-era architecture.", PlaceCategory.CULTURE, 15.4930, 73.8260, "Goa", "Old Goa", "Heritage", 60, 4.5),
        PlaceEntity("goa_45", "Miramar Beach", "Calm stretch of beach popular with morning walkers.", PlaceCategory.RELAXATION, 15.4700, 73.8390, "Goa", "Panjim", "Coastal", 180, 4.6)
    )

    private fun keralaPlaces() = listOf(
        PlaceEntity("kl_1", "Munnar Tea Gardens", "Rolling hills of emerald tea plantations.", PlaceCategory.NATURE, 10.0889, 77.0595, "Kerala", "Munnar", "Hills", 180, 4.7),
        PlaceEntity("kl_2", "Eravikulam National Park", "Home to the endangered Nilgiri Tahr.", PlaceCategory.NATURE, 10.1444, 77.0270, "Kerala", "Munnar", "Hills", 180, 4.6),
        PlaceEntity("kl_12", "Alleppey Backwaters", "Houseboat cruising through palm-fringed canals.", PlaceCategory.NATURE, 9.4981, 76.3388, "Kerala", "Alleppey", "Backwaters", 240, 4.8),
        PlaceEntity("kl_15", "Fort Kochi", "Historical town with Chinese fishing nets.", PlaceCategory.CULTURE, 9.9658, 76.2421, "Kerala", "Kochi", "Coastal", 150, 4.7),
        PlaceEntity("kl_24", "Edakkal Caves", "Prehistoric rock carvings in Wayanad.", PlaceCategory.CULTURE, 11.6277, 76.2361, "Kerala", "Wayanad", "Hills", 150, 4.5),
        PlaceEntity("kl_31", "Padmanabhaswamy Temple", "Richest temple in the world, stunning architecture.", PlaceCategory.TEMPLE, 8.4831, 76.9436, "Kerala", "Trivandrum", "City", 90, 4.8),
        PlaceEntity("kl_32", "Athirappilly Falls", "The 'Niagara of India', majestic waterfall.", PlaceCategory.NATURE, 10.2851, 76.5698, "Kerala", "Thrissur", "Jungle", 150, 4.7),
        PlaceEntity("kl_33", "Varkala Cliff", "Unique red sandstone cliffs by the Arabian Sea.", PlaceCategory.VIEWPOINT, 8.7331, 76.7070, "Kerala", "Varkala", "Coastal", 120, 4.6),
        PlaceEntity("kl_34", "Jatayu Earth's Center", "World's largest bird sculpture and adventure park.", PlaceCategory.SIGHTSEEING, 8.8617, 76.8660, "Kerala", "Kollam", "Hills", 180, 4.8),
        PlaceEntity("kl_35", "Muzhappilangad Drive-in Beach", "Asia's longest drive-in beach.", PlaceCategory.HIDDEN_GEM, 11.7925, 75.4544, "Kerala", "Kannur", "Coastal", 90, 4.5),

        // Additional Kerala stops to ensure 30+ places
        PlaceEntity("kl_36", "Top Station, Munnar", "Scenic viewpoint over rolling tea estates and valleys.", PlaceCategory.SIGHTSEEING, 10.0942, 77.0433, "Kerala", "Munnar", "Viewpoint", 90, 4.6),
        PlaceEntity("kl_37", "Mattupetty Dam", "Beautiful reservoir surrounded by hills and cattle pastures.", PlaceCategory.NATURE, 10.0926, 77.2172, "Kerala", "Munnar", "Backwaters", 120, 4.5),
        PlaceEntity("kl_38", "Echo Point, Munnar", "Waterfall area known for natural echoes and viewpoints.", PlaceCategory.VIEWPOINT, 10.0885, 77.0520, "Kerala", "Munnar", "Waterfalls", 90, 4.6),
        PlaceEntity("kl_39", "Tea Museum, Munnar", "Museum showing the history and craft of Kerala tea.", PlaceCategory.CULTURE, 10.0760, 77.0480, "Kerala", "Munnar", "Tea Heritage", 90, 4.4),
        PlaceEntity("kl_40", "Lakkam Waterfalls", "Waterfalls with a short trekking trail and cool mist.", PlaceCategory.NATURE, 10.0510, 77.0510, "Kerala", "Munnar", "Waterfalls", 120, 4.5),
        PlaceEntity("kl_41", "Marari Beach", "Relaxing coastal stretch ideal for sunset walks.", PlaceCategory.RELAXATION, 9.5850, 76.2920, "Kerala", "Alleppey", "Coastal", 180, 4.6),
        PlaceEntity("kl_42", "Alappuzha Beach", "Classic beach promenade in Kerala's backwater heartland.", PlaceCategory.RELAXATION, 9.4980, 76.3390, "Kerala", "Alleppey", "Coastal", 150, 4.4),
        PlaceEntity("kl_43", "Alappuzha Lighthouse", "Old lighthouse landmark overlooking the Arabian Sea.", PlaceCategory.SIGHTSEEING, 9.4980, 76.3330, "Kerala", "Alleppey", "Coastal", 60, 4.5),
        PlaceEntity("kl_44", "Kuttanad Backwaters", "Low-lying backwaters with boat rides and paddy landscapes.", PlaceCategory.NATURE, 9.4600, 76.3400, "Kerala", "Alleppey", "Backwaters", 240, 4.7),
        PlaceEntity("kl_45", "Kumarakom Bird Sanctuary", "Birdwatching paradise with serene lake edges.", PlaceCategory.NATURE, 9.5910, 76.5310, "Kerala", "Kottayam", "Birdlife", 150, 4.7),
        PlaceEntity("kl_46", "Periyar Tiger Reserve", "Famous wildlife reserve with boat rides and safari trails.", PlaceCategory.NATURE, 9.4940, 77.1370, "Kerala", "Thekkady", "Jungle", 240, 4.8),
        PlaceEntity("kl_47", "Periyar Lake", "Calm lake views and optional boat rides within the reserve.", PlaceCategory.RELAXATION, 9.4450, 77.1410, "Kerala", "Thekkady", "Lake", 120, 4.6),
        PlaceEntity("kl_48", "Thekkady Spice Garden", "Walk through spice plantations with local processing stories.", PlaceCategory.RELAXATION, 9.4420, 77.0640, "Kerala", "Thekkady", "Spice Farms", 90, 4.5),
        PlaceEntity("kl_49", "Guruvayur Temple", "Famed Krishna temple with grand architecture and rituals.", PlaceCategory.TEMPLE, 10.6070, 76.0350, "Kerala", "Guruvayur", "Temple Town", 120, 4.8),
        PlaceEntity("kl_50", "Chottanikkara Temple", "Temple complex known for the revered spirit of Amman.", PlaceCategory.TEMPLE, 9.9310, 76.3500, "Kerala", "Kochi", "Temple Town", 90, 4.6),
        PlaceEntity("kl_51", "Hill Palace Museum", "Museum showcasing royal artifacts and Kerala heritage.", PlaceCategory.CULTURE, 9.9630, 76.3310, "Kerala", "Kochi", "Museum", 120, 4.6),
        PlaceEntity("kl_52", "Chinese Fishing Nets", "Iconic nets along the coast at Fort Kochi.", PlaceCategory.SIGHTSEEING, 9.9650, 76.2400, "Kerala", "Kochi", "Coastal", 90, 4.5),
        PlaceEntity("kl_53", "Kashi Art Cafe", "Art-filled cafe and coffee stop in Fort Kochi.", PlaceCategory.DINING, 9.9640, 76.2440, "Kerala", "Kochi", "Cafe", 90, 4.6),
        PlaceEntity("kl_54", "LuLu Mall, Kochi", "Shopping and entertainment hub with modern stores.", PlaceCategory.SHOPPING, 10.0110, 76.3000, "Kerala", "Kochi", "Mall", 120, 4.5),
        PlaceEntity("kl_55", "Pathiramanal Island", "Tiny island in the backwaters known for birdlife.", PlaceCategory.HIDDEN_GEM, 9.7350, 76.3350, "Kerala", "Alleppey", "Backwaters", 150, 4.7)
    )

    private fun kashmirPlaces() = listOf(
        PlaceEntity("ks_1", "Dal Lake", "Iconic urban lake with houseboats.", PlaceCategory.NATURE, 34.1130, 74.8767, "Kashmir", "Srinagar", "Lake Area", 180, 4.9),
        PlaceEntity("ks_16", "Gulmarg Gondola", "One of the world's highest cable cars.", PlaceCategory.SIGHTSEEING, 34.0483, 74.3804, "Kashmir", "Gulmarg", "Mountains", 180, 4.9),
        PlaceEntity("ks_21", "Betaab Valley", "Lush valley made famous by Bollywood.", PlaceCategory.NATURE, 34.0450, 75.3344, "Kashmir", "Pahalgam", "Valley", 120, 4.7),
        PlaceEntity("ks_4", "Shankaracharya Temple", "Ancient hilltop temple overlooking Srinagar.", PlaceCategory.TEMPLE, 34.0782, 74.8519, "Kashmir", "Srinagar", "Hills", 120, 4.7),
        PlaceEntity("ks_26", "Martand Sun Temple", "Majestic 8th-century ruins.", PlaceCategory.TEMPLE, 33.7460, 75.2200, "Kashmir", "Anantnag", "Rural", 90, 4.6),
        PlaceEntity("ks_27", "Doodhpathri", "The 'Valley of Milk', untouched meadows.", PlaceCategory.HIDDEN_GEM, 33.8800, 74.5800, "Kashmir", "Budgam", "Mountains", 180, 4.7),
        PlaceEntity("ks_28", "Tulip Garden", "Largest tulip garden in Asia.", PlaceCategory.NATURE, 34.1250, 74.8750, "Kashmir", "Srinagar", "Gardens", 120, 4.8),
        PlaceEntity("ks_29", "Sonamarg glaciers", "Gateway to Ladakh with stunning glaciers.", PlaceCategory.NATURE, 34.3000, 75.3000, "Kashmir", "Sonamarg", "High Altitude", 240, 4.8),

        // Additional Kashmir stops to ensure 30+ places
        PlaceEntity("ks_30", "Nishat Bagh", "Mughal garden with terraced lawns along Dal Lake views.", PlaceCategory.RELAXATION, 34.1160, 74.3260, "Kashmir", "Srinagar", "Gardens", 120, 4.8),
        PlaceEntity("ks_31", "Shalimar Bagh", "Another iconic Mughal garden known for its canals and views.", PlaceCategory.RELAXATION, 34.0965, 74.3025, "Kashmir", "Srinagar", "Gardens", 120, 4.7),
        PlaceEntity("ks_32", "Chashme Shahi", "Historic spring garden with beautiful cascades.", PlaceCategory.RELAXATION, 34.1200, 74.3070, "Kashmir", "Srinagar", "Gardens", 90, 4.6),
        PlaceEntity("ks_33", "Pari Mahal", "Terraced garden with magnificent views and historic links.", PlaceCategory.CULTURE, 34.1400, 74.3120, "Kashmir", "Srinagar", "Heritage", 90, 4.6),
        PlaceEntity("ks_34", "Hazratbal Shrine", "Important shrine near Dal Lake with peaceful surroundings.", PlaceCategory.CULTURE, 34.0860, 74.7990, "Kashmir", "Srinagar", "Lakeside", 90, 4.7),
        PlaceEntity("ks_35", "Jama Masjid, Srinagar", "Historic mosque in Srinagar's old quarters.", PlaceCategory.CULTURE, 34.0930, 74.7850, "Kashmir", "Srinagar", "Old City", 60, 4.6),
        PlaceEntity("ks_36", "Dachigam National Park", "Forest reserve known for wildlife and scenic trails.", PlaceCategory.NATURE, 34.1060, 74.6970, "Kashmir", "Srinagar", "National Park", 180, 4.7),
        PlaceEntity("ks_37", "Achabal Gardens", "Ancient Persian garden near Srinagar with quiet pathways.", PlaceCategory.NATURE, 33.9880, 74.7150, "Kashmir", "Srinagar", "Gardens", 90, 4.6),
        PlaceEntity("ks_38", "Avantipora Ruins", "Ancient temple ruins with archaeological heritage.", PlaceCategory.CULTURE, 33.9870, 74.7780, "Kashmir", "Anantnag", "Ruins", 90, 4.6),
        PlaceEntity("ks_39", "Dal Lake Houseboats", "Classic houseboat stays and lake views across Dal Lake.", PlaceCategory.RELAXATION, 34.1130, 74.8767, "Kashmir", "Srinagar", "Lake Area", 120, 4.8),
        PlaceEntity("ks_40", "Shikara Ride on Dal Lake", "Traditional shikara boat ride for close lake sightseeing.", PlaceCategory.SIGHTSEEING, 34.1130, 74.8767, "Kashmir", "Srinagar", "Lakeside", 90, 4.7),
        PlaceEntity("ks_41", "Zero Point, Gulmarg", "High-altitude viewpoint near Gulmarg with panoramic vistas.", PlaceCategory.VIEWPOINT, 34.0430, 74.3800, "Kashmir", "Gulmarg", "Viewpoint", 120, 4.7),
        PlaceEntity("ks_42", "Alpather Lake", "Alpine lake often visited on scenic treks from Gulmarg.", PlaceCategory.NATURE, 34.0800, 74.3600, "Kashmir", "Gulmarg", "Alpine Lake", 180, 4.6),
        PlaceEntity("ks_43", "Apharwat Peak", "Popular snow peak viewpoint above Gulmarg with cable access.", PlaceCategory.VIEWPOINT, 34.0300, 74.3800, "Kashmir", "Gulmarg", "Mountains", 180, 4.8),
        PlaceEntity("ks_44", "St. Mary's Church, Gulmarg", "Historic church landmark in Gulmarg.", PlaceCategory.CULTURE, 34.0350, 74.3660, "Kashmir", "Gulmarg", "Heritage", 60, 4.5),
        PlaceEntity("ks_45", "Baba Reshi Shrine", "Shrine at Gulmarg associated with local pilgrimage traditions.", PlaceCategory.CULTURE, 33.9800, 74.3300, "Kashmir", "Gulmarg", "Shrine", 90, 4.6),
        PlaceEntity("ks_46", "Aru Valley", "Scenic valley near Pahalgam with rivers and viewpoints.", PlaceCategory.NATURE, 34.0010, 75.4290, "Kashmir", "Pahalgam", "Valley", 180, 4.7),
        PlaceEntity("ks_47", "Baisaran Valley", "Meadow valley reached via scenic treks and pony rides.", PlaceCategory.VIEWPOINT, 34.0110, 75.4140, "Kashmir", "Pahalgam", "Valley", 120, 4.6),
        PlaceEntity("ks_48", "Chandanwari", "Base area for trekking with beautiful valley views from Pahalgam.", PlaceCategory.SIGHTSEEING, 34.0250, 75.3820, "Kashmir", "Pahalgam", "Valley", 90, 4.5),
        PlaceEntity("ks_49", "Thajiwas Glacier, Sonamarg", "Glacier area with trekking paths and snow landscapes.", PlaceCategory.NATURE, 34.3650, 75.1100, "Kashmir", "Sonamarg", "High Altitude", 240, 4.8),
        PlaceEntity("ks_50", "Ahdoos Restaurant", "Famous local eatery known for warm Kashmiri meals.", PlaceCategory.DINING, 34.0830, 74.8060, "Kashmir", "Srinagar", "Old City", 60, 4.6),
        PlaceEntity("ks_51", "Lal Chowk Market", "Busy central market square in Srinagar for shopping.", PlaceCategory.SHOPPING, 34.0840, 74.8060, "Kashmir", "Srinagar", "Market", 120, 4.5)
    )

    private fun delhiPlaces() = listOf(
        PlaceEntity("dl_1", "Qutub Minar", "UNESCO site, victory monument.", PlaceCategory.SIGHTSEEING, 28.5244, 77.1855, "Delhi", "Delhi", "South Delhi", 120, 4.7),
        PlaceEntity("dl_4", "India Gate", "War memorial and iconic boulevard.", PlaceCategory.VIEWPOINT, 28.6129, 77.2295, "Delhi", "Delhi", "Central", 90, 4.8),
        PlaceEntity("dl_6", "Red Fort", "Historic Mughal fortress.", PlaceCategory.SIGHTSEEING, 28.6562, 77.2410, "Delhi", "Delhi", "Old Delhi", 180, 4.6),
        PlaceEntity("dl_7", "Jama Masjid", "One of India's largest mosques.", PlaceCategory.CULTURE, 28.6507, 77.2334, "Delhi", "Delhi", "Old Delhi", 90, 4.6),
        PlaceEntity("dl_10", "Lotus Temple", "Flowerlike Baha'i house of worship.", PlaceCategory.TEMPLE, 28.5535, 77.2588, "Delhi", "Delhi", "South Delhi", 60, 4.7),
        PlaceEntity("dl_15", "Akshardham", "Grand spiritual-cultural campus.", PlaceCategory.TEMPLE, 28.6127, 77.2773, "Delhi", "Delhi", "East Delhi", 240, 4.8),
        PlaceEntity("dl_16", "Dilli Haat", "Craft bazaar and food plaza.", PlaceCategory.SHOPPING, 28.5727, 77.2075, "Delhi", "Delhi", "South Delhi", 120, 4.5),
        PlaceEntity("dl_17", "Agrasen ki Baoli", "Ancient hidden stepwell in the city center.", PlaceCategory.HIDDEN_GEM, 28.6261, 77.2250, "Delhi", "Delhi", "Central", 60, 4.4),

        // Additional Delhi stops to ensure 30+ places
        PlaceEntity("dl_18", "Humayun's Tomb", "Mughal mausoleum with elegant Persian garden design.", PlaceCategory.CULTURE, 28.5931, 77.2504, "Delhi", "Delhi", "Nizamuddin", 150, 4.8),
        PlaceEntity("dl_19", "Purana Qila", "Old fort complex with historical layers and archaeology.", PlaceCategory.SIGHTSEEING, 28.6079, 77.2630, "Delhi", "Delhi", "Old Fort", 120, 4.5),
        PlaceEntity("dl_20", "Feroz Shah Kotla", "Historic fort with forts, gardens, and stepwells nearby.", PlaceCategory.SIGHTSEEING, 28.6431, 77.2425, "Delhi", "Delhi", "Kotla", 90, 4.4),
        PlaceEntity("dl_21", "Jantar Mantar", "Ancient astronomical observatory with giant instruments.", PlaceCategory.SIGHTSEEING, 28.6206, 77.1721, "Delhi", "Delhi", "Connaught Place", 120, 4.7),
        PlaceEntity("dl_22", "Rashtrapati Bhavan", "President's residence and monumental neoclassical complex.", PlaceCategory.CULTURE, 28.6129, 77.2009, "Delhi", "Delhi", "Central Vista", 90, 4.5),
        PlaceEntity("dl_23", "Raj Ghat", "Memorial site dedicated to Mahatma Gandhi by the Yamuna.", PlaceCategory.RELAXATION, 28.6211, 77.2642, "Delhi", "Delhi", "Yamuna", 60, 4.6),
        PlaceEntity("dl_24", "Lodhi Gardens", "Gardens around ancient tombs with relaxing walking paths.", PlaceCategory.RELAXATION, 28.5938, 77.2325, "Delhi", "Delhi", "Lodhi Estate", 120, 4.7),
        PlaceEntity("dl_25", "Sunder Nursery", "Garden complex created around the former Mughal tombs.", PlaceCategory.NATURE, 28.5859, 77.2595, "Delhi", "Delhi", "Botanical", 120, 4.4),
        PlaceEntity("dl_26", "Okhla Bird Sanctuary", "Bird sanctuary known for migratory species in Delhi.", PlaceCategory.NATURE, 28.5445, 77.2870, "Delhi", "Delhi", "Okhla", 90, 4.5),
        PlaceEntity("dl_27", "Hauz Khas Village", "Village market with cafes, boutiques, and old-era vibes.", PlaceCategory.SHOPPING, 28.5569, 77.1916, "Delhi", "Delhi", "Hauz Khas", 90, 4.5),
        PlaceEntity("dl_28", "Chandni Chowk", "Historic marketplace with streets packed with shops.", PlaceCategory.SHOPPING, 28.6519, 77.2267, "Delhi", "Delhi", "Old Delhi", 150, 4.6),
        PlaceEntity("dl_29", "Daryaganj Books Market", "Book market famous for browsing rare and new titles.", PlaceCategory.SHOPPING, 28.6442, 77.2395, "Delhi", "Delhi", "Daryaganj", 90, 4.4),
        PlaceEntity("dl_30", "Karol Bagh Market", "Shopping hub for brands, street vendors, and markets.", PlaceCategory.SHOPPING, 28.6517, 77.1922, "Delhi", "Delhi", "Karol Bagh", 120, 4.5),
        PlaceEntity("dl_31", "Paranthe Wali Gali", "Famous lane for parathas and Delhi street food.", PlaceCategory.DINING, 28.6560, 77.2250, "Delhi", "Delhi", "Old Delhi", 90, 4.6),
        PlaceEntity("dl_32", "Karim's", "Legendary kebab restaurant in Old Delhi.", PlaceCategory.DINING, 28.6561, 77.2251, "Delhi", "Delhi", "Old Delhi", 90, 4.7),
        PlaceEntity("dl_33", "Bukhara (ITC Maurya)", "Famous North-West frontier restaurant at ITC Maurya.", PlaceCategory.DINING, 28.6156, 77.2140, "Delhi", "Delhi", "Chanakyapuri", 120, 4.7),
        PlaceEntity("dl_34", "National Museum", "Major museum of Indian art and culture.", PlaceCategory.CULTURE, 28.6142, 77.2166, "Delhi", "Delhi", "Central", 120, 4.6),
        PlaceEntity("dl_35", "India Habitat Centre", "Conference and arts center with scenic grounds and events.", PlaceCategory.CULTURE, 28.5517, 77.2548, "Delhi", "Delhi", "Lodhi Road", 90, 4.5),
        PlaceEntity("dl_36", "Nizamuddin Dargah", "Historic Sufi shrine complex in South Delhi.", PlaceCategory.CULTURE, 28.5938, 77.2560, "Delhi", "Delhi", "Nizamuddin", 120, 4.7),
        PlaceEntity("dl_37", "Dhobi Ghat", "Laundry ghat area on the Yamuna with historic character.", PlaceCategory.CULTURE, 28.5847, 77.2510, "Delhi", "Delhi", "Yamuna", 60, 4.4),
        PlaceEntity("dl_38", "Nehru Place", "Commercial district known for electronics and offices.", PlaceCategory.SHOPPING, 28.5490, 77.2600, "Delhi", "Delhi", "South Delhi", 90, 4.3),
        PlaceEntity("dl_39", "Teen Murti Bhavan", "Memorial and museum complex honoring India's legacy.", PlaceCategory.CULTURE, 28.5989, 77.2140, "Delhi", "Delhi", "Central", 90, 4.5)
    )

    private fun maharashtraPlaces() = listOf(
        PlaceEntity("mh_1", "Gateway of India", "Colonial landmark at Mumbai harbor.", PlaceCategory.SIGHTSEEING, 18.9220, 72.8347, "Maharashtra", "Mumbai", "South Mumbai", 60, 4.6),
        PlaceEntity("mh_2", "Marine Drive", "Famous seaside promenade.", PlaceCategory.VIEWPOINT, 18.9430, 72.8230, "Maharashtra", "Mumbai", "South Mumbai", 90, 4.8),
        PlaceEntity("mh_3", "Ajanta & Ellora", "UNESCO rock-cut cave temples.", PlaceCategory.CULTURE, 20.0268, 75.1771, "Maharashtra", "Aurangabad", "Rural", 240, 4.9),
        PlaceEntity("mh_4", "Shaniwar Wada", "Historic fortification in Pune.", PlaceCategory.SIGHTSEEING, 18.5195, 73.8553, "Maharashtra", "Pune", "City Center", 90, 4.3),
        PlaceEntity("mh_5", "Mahabaleshwar Hills", "Plateau known for strawberries and views.", PlaceCategory.NATURE, 17.9307, 73.6477, "Maharashtra", "Mahabaleshwar", "Hills", 180, 4.5),
        PlaceEntity("mh_6", "Lonar Crater", "Hyper-velocity impact meteor crater.", PlaceCategory.NATURE, 19.9760, 76.5070, "Maharashtra", "Lonar", "Rural", 120, 4.7),
        PlaceEntity("mh_7", "Siddhivinayak Temple", "Revered temple dedicated to Lord Ganesha.", PlaceCategory.TEMPLE, 19.0163, 72.8300, "Maharashtra", "Mumbai", "Prabhadevi", 90, 4.8),
        PlaceEntity("mh_8", "Kaas Plateau", "Maharashtra's Valley of Flowers.", PlaceCategory.HIDDEN_GEM, 17.7200, 73.8100, "Maharashtra", "Satara", "Hills", 150, 4.6),
        PlaceEntity("mh_9", "Elephanta Caves", "Ancient cave temples on island harbor.", PlaceCategory.TEMPLE, 18.9634, 72.9315, "Maharashtra", "Mumbai", "Island", 180, 4.5),
        PlaceEntity("mh_10", "Tadoba-Andhari Reserve", "Prime tiger sighting national park.", PlaceCategory.NATURE, 20.3000, 79.3000, "Maharashtra", "Chandrapur", "Jungle", 240, 4.7),

        // Additional Maharashtra stops to ensure 30+ places
        PlaceEntity("mh_11", "Chhatrapati Shivaji Maharaj Terminus", "Historic rail terminus and UNESCO-listed architecture.", PlaceCategory.SIGHTSEEING, 18.9402, 72.8356, "Maharashtra", "Mumbai", "Central", 90, 4.6),
        PlaceEntity("mh_12", "Crawford Market", "Old market building known for produce and street shopping.", PlaceCategory.SHOPPING, 18.9727, 72.8258, "Maharashtra", "Mumbai", "South Mumbai", 120, 4.5),
        PlaceEntity("mh_13", "Colaba Causeway", "Shopping street lined with boutiques and souvenir stores.", PlaceCategory.SHOPPING, 18.9060, 72.8200, "Maharashtra", "Mumbai", "Colaba", 120, 4.6),
        PlaceEntity("mh_14", "Bandra Fort", "Portuguese-era fort with sea views and hilltop walks.", PlaceCategory.SIGHTSEEING, 19.0550, 72.8320, "Maharashtra", "Mumbai", "Bandra", 90, 4.5),
        PlaceEntity("mh_15", "Juhu Beach", "Broad shoreline popular for evening strolls and snacks.", PlaceCategory.RELAXATION, 19.1160, 72.8250, "Maharashtra", "Mumbai", "Coastal", 180, 4.6),
        PlaceEntity("mh_16", "Bademiya", "Iconic Mumbai burger and fast-food stop.", PlaceCategory.DINING, 18.9660, 72.8240, "Maharashtra", "Mumbai", "Food Streets", 60, 4.6),
        PlaceEntity("mh_17", "Girgaum Chowpatty", "Beach promenade in Mumbai known for evening crowds.", PlaceCategory.RELAXATION, 18.9550, 72.8100, "Maharashtra", "Mumbai", "Coastal", 150, 4.5),
        PlaceEntity("mh_18", "Worli Sea Face", "Seafront promenade with skyline views and relaxing walks.", PlaceCategory.VIEWPOINT, 18.9950, 72.8050, "Maharashtra", "Mumbai", "Worli", 120, 4.7),
        PlaceEntity("mh_19", "Aga Khan Palace", "Peaceful palace complex in Pune with historic ties.", PlaceCategory.CULTURE, 18.5349, 73.8865, "Maharashtra", "Pune", "Central", 90, 4.7),
        PlaceEntity("mh_20", "Dagadusheth Halwai Ganapati Temple", "Famous Ganesh temple with ornate architecture.", PlaceCategory.TEMPLE, 18.5169, 73.8553, "Maharashtra", "Pune", "Ganesh Temple", 120, 4.8),
        PlaceEntity("mh_21", "Pataleshwar Cave Temple", "Rock-cut Shiva cave temple near Pune.", PlaceCategory.TEMPLE, 18.5138, 73.8622, "Maharashtra", "Pune", "Cave Temple", 90, 4.5),
        PlaceEntity("mh_22", "Lonavala", "Hill station known for greenery, lakes, and viewpoints.", PlaceCategory.RELAXATION, 18.7490, 72.3964, "Maharashtra", "Lonavala", "Hills", 180, 4.6),
        PlaceEntity("mh_23", "Khandala", "Popular hill stop famous for viewpoints and waterfalls.", PlaceCategory.RELAXATION, 18.7499, 72.3097, "Maharashtra", "Khandala", "Hills", 180, 4.6),
        PlaceEntity("mh_24", "Bhimashankar Wildlife Sanctuary", "Sanctuary for forests, waterfalls, and wildlife sightings.", PlaceCategory.NATURE, 19.0530, 73.7020, "Maharashtra", "Bhimashankar", "Jungle", 180, 4.6),
        PlaceEntity("mh_25", "Bhandardara Dam", "Scenic reservoir with lakeside views and hiking trails.", PlaceCategory.NATURE, 19.2230, 73.5200, "Maharashtra", "Bhandardara", "Riverside", 120, 4.5),
        PlaceEntity("mh_26", "Sula Vineyards", "Winery experience with tastings and vineyard strolls.", PlaceCategory.RELAXATION, 19.96, 73.82, "Maharashtra", "Nashik", "Vineyards", 120, 4.7),
        PlaceEntity("mh_27", "Trimbakeshwar Temple", "Temple complex near Nashik with sacred atmosphere.", PlaceCategory.TEMPLE, 19.9320, 73.7750, "Maharashtra", "Nashik", "Temple", 90, 4.8),
        PlaceEntity("mh_28", "Shirdi Sai Baba Temple", "Spiritual complex and pilgrimage destination.", PlaceCategory.TEMPLE, 19.7676, 74.4703, "Maharashtra", "Shirdi", "Temple Town", 120, 4.7),
        PlaceEntity("mh_29", "Daulatabad Fort", "Historic fort ruins with dramatic walls and views.", PlaceCategory.SIGHTSEEING, 19.9260, 75.3260, "Maharashtra", "Aurangabad", "Fort", 180, 4.6),
        PlaceEntity("mh_30", "Pench National Park", "Wildlife reserve known for tigers and forest safaris.", PlaceCategory.NATURE, 21.7, 79.28, "Maharashtra", "Seoni", "Jungle", 240, 4.7)
    )
    private fun gujaratPlaces() = listOf(
        PlaceEntity("gj_1", "Statue of Unity", "World's tallest statue overlooking Narmada.", PlaceCategory.SIGHTSEEING, 21.8380, 73.7191, "Gujarat", "Kevadia", "Riverside", 180, 4.8),
        PlaceEntity("gj_2", "Rann of Kutch", "Massive white salt desert.", PlaceCategory.NATURE, 23.8000, 69.5000, "Gujarat", "Kutch", "Desert", 240, 4.7),
        PlaceEntity("gj_3", "Gir National Park", "Only natural habitat of Asiatic lions.", PlaceCategory.NATURE, 21.1243, 70.8242, "Gujarat", "Junagadh", "Jungle", 240, 4.6),
        PlaceEntity("gj_4", "Somnath Temple", "First among the twelve Jyotirlinga shrines.", PlaceCategory.TEMPLE, 20.8880, 70.4012, "Gujarat", "Somnath", "Coastal", 90, 4.9),
        PlaceEntity("gj_5", "Dwarkadhish Temple", "Ancient temple dedicated to Lord Krishna.", PlaceCategory.TEMPLE, 22.2376, 68.9674, "Gujarat", "Dwarka", "Coastal", 90, 4.8),
        PlaceEntity("gj_6", "Sabarmati Ashram", "Gandhi's humble residence and museum.", PlaceCategory.CULTURE, 23.0605, 72.5808, "Gujarat", "Ahmedabad", "City Center", 120, 4.7),
        PlaceEntity("gj_7", "Laxmi Vilas Palace", "Indo-Saracenic royal residence, 4x size of Buckingham.", PlaceCategory.SIGHTSEEING, 22.2934, 73.1912, "Gujarat", "Vadodara", "City", 150, 4.7),
        PlaceEntity("gj_8", "Saputara Hills", "Gujarat's only hill station.", PlaceCategory.NATURE, 20.5768, 73.7543, "Gujarat", "Saputara", "Hills", 180, 4.4),

        // Additional Gujarat stops to ensure 30+ places
        PlaceEntity("gj_9", "Sabarmati Riverfront", "Riverside promenade with gardens and evening vibes.", PlaceCategory.RELAXATION, 23.0490, 72.5610, "Gujarat", "Ahmedabad", "Riverfront", 120, 4.7),
        PlaceEntity("gj_10", "Kankaria Lake", "Popular lakefront with boating and family-friendly attractions.", PlaceCategory.RELAXATION, 22.9960, 72.5710, "Gujarat", "Ahmedabad", "Lakeside", 150, 4.6),
        PlaceEntity("gj_11", "Law Garden Night Market", "Night market known for food stalls and street shopping.", PlaceCategory.SHOPPING, 23.0050, 72.5630, "Gujarat", "Ahmedabad", "Night Market", 120, 4.5),
        PlaceEntity("gj_12", "Manek Chowk", "Historic square famous for street snacks and food stalls.", PlaceCategory.DINING, 23.0267, 72.5892, "Gujarat", "Ahmedabad", "Food Square", 90, 4.6),
        PlaceEntity("gj_13", "Calico Museum of Textiles", "Museum highlighting India's textile heritage.", PlaceCategory.CULTURE, 23.0290, 72.5610, "Gujarat", "Ahmedabad", "Museum", 120, 4.6),
        PlaceEntity("gj_14", "Hutheesing Jain Temple", "Grand Jain temple with intricate carvings and halls.", PlaceCategory.TEMPLE, 23.0160, 72.5720, "Gujarat", "Ahmedabad", "Heritage", 90, 4.7),
        PlaceEntity("gj_15", "Swaminarayan Akshardham, Gandhinagar", "Modern temple complex known for exhibits and fountains.", PlaceCategory.TEMPLE, 23.2210, 72.6830, "Gujarat", "Gandhinagar", "Temple Complex", 180, 4.8),
        PlaceEntity("gj_16", "Adalaj Stepwell", "Stepwell with ornate architecture near Ahmedabad.", PlaceCategory.SIGHTSEEING, 23.1460, 72.4700, "Gujarat", "Gandhinagar", "Stepwell", 90, 4.6),
        PlaceEntity("gj_17", "Modhera Sun Temple", "Ancient sun temple known for its symmetry and carvings.", PlaceCategory.CULTURE, 23.6030, 72.2950, "Gujarat", "Modhera", "Heritage", 120, 4.7),
        PlaceEntity("gj_18", "Rani ki Vav", "Historic stepwell with detailed sculptures and underground chambers.", PlaceCategory.SIGHTSEEING, 23.8710, 72.1180, "Gujarat", "Patan", "Heritage", 150, 4.7),
        PlaceEntity("gj_19", "Sidi Saiyyed Mosque", "Famous mosque known for its stone jali work.", PlaceCategory.CULTURE, 23.0580, 72.5950, "Gujarat", "Ahmedabad", "Heritage", 60, 4.6),
        PlaceEntity("gj_20", "Dumas Beach", "Relaxing coastal beach near Surat with sea breeze.", PlaceCategory.RELAXATION, 21.1960, 72.7680, "Gujarat", "Surat", "Coastal", 150, 4.5),
        PlaceEntity("gj_21", "Science Centre, Vadodara", "Interactive science museum for families and curious minds.", PlaceCategory.CULTURE, 22.3040, 73.1790, "Gujarat", "Vadodara", "Museum", 90, 4.6),
        PlaceEntity("gj_22", "Sayaji Baug (Kamati Baug)", "Large garden park with lakes, zoo area, and leisure spaces.", PlaceCategory.NATURE, 22.3080, 73.2000, "Gujarat", "Vadodara", "Garden Park", 150, 4.5),
        PlaceEntity("gj_23", "Bet Dwarka", "Island of ancient ruins across the Arabian Sea.", PlaceCategory.NATURE, 22.43, 68.97, "Gujarat", "Dwarka", "Coastal", 180, 4.6),
        PlaceEntity("gj_24", "Gomti Ghats, Dwarka", "Ghats for worship and scenic riverside evening walks.", PlaceCategory.SIGHTSEEING, 22.2400, 68.9670, "Gujarat", "Dwarka", "Ghats", 120, 4.6),
        PlaceEntity("gj_25", "Pavagadh Hill", "Sacred hill with trekking paths and panoramic views.", PlaceCategory.SIGHTSEEING, 22.8000, 73.6200, "Gujarat", "Pavagadh", "Hill", 150, 4.6),
        PlaceEntity("gj_26", "Kalika Mata Temple, Pavagadh", "Renowned temple atop Pavagadh hill.", PlaceCategory.TEMPLE, 22.8030, 73.6210, "Gujarat", "Pavagadh", "Temple", 120, 4.8),
        PlaceEntity("gj_27", "Champaner-Pavagadh Archaeological Park", "UNESCO heritage site with forts, temples, and ruins.", PlaceCategory.CULTURE, 22.7110, 73.4910, "Gujarat", "Champaner", "UNESCO", 240, 4.7),
        PlaceEntity("gj_28", "Girnar", "Hills and pilgrim sites with temple trails in Junagadh.", PlaceCategory.SIGHTSEEING, 21.5200, 70.4300, "Gujarat", "Junagadh", "Pilgrimage Hills", 240, 4.6),
        PlaceEntity("gj_29", "Little Rann of Kutch", "Salt marsh landscape with wildlife sightings.", PlaceCategory.NATURE, 23.70, 70.00, "Gujarat", "Kutch", "Wildlife", 240, 4.5),
        PlaceEntity("gj_30", "Tithal Beach", "Coastal beach near Daman border with calm waters.", PlaceCategory.RELAXATION, 20.40, 72.90, "Gujarat", "Valsad", "Coastal", 150, 4.5)
    )

    private fun assamPlaces() = listOf(
        PlaceEntity("as_1", "Kaziranga National Park", "Home to two-thirds of the world's one-horned rhinos.", PlaceCategory.NATURE, 26.5775, 93.1711, "Assam", "Kaziranga", "Hills", 240, 4.9),
        PlaceEntity("as_2", "Kamakhya Temple", "Revered pilgrimage site atop Nilachal Hill.", PlaceCategory.TEMPLE, 26.1661, 91.7066, "Assam", "Guwahati", "Hills", 120, 4.7),
        PlaceEntity("as_3", "Majuli Island", "World's largest river island and cultural hub.", PlaceCategory.HIDDEN_GEM, 26.9631, 94.1802, "Assam", "Majuli", "Riverine", 180, 4.6),
        PlaceEntity("as_4", "Manas National Park", "UNESCO site known for tigers and pygmy hogs.", PlaceCategory.NATURE, 26.7300, 90.9500, "Assam", "Barpeta", "Jungle", 240, 4.5),
        PlaceEntity("as_5", "Hajo Temples", "Unique meeting point of Hinduism, Buddhism, and Islam.", PlaceCategory.TEMPLE, 26.2400, 91.5300, "Assam", "Hajo", "Hills", 120, 4.4),
        PlaceEntity("as_6", "Sivasagar Ahom Palaces", "Monuments of the 600-year Ahom kingdom.", PlaceCategory.CULTURE, 26.9800, 94.6400, "Assam", "Sivasagar", "City", 120, 4.6),

        // Additional Assam stops to ensure 30+ places
        PlaceEntity("as_7", "Umananda Temple", "Temple on Umananda Island in the middle of Brahmaputra.", PlaceCategory.TEMPLE, 26.2030, 91.6840, "Assam", "Guwahati", "River Island", 60, 4.7),
        PlaceEntity("as_8", "Assam State Museum", "Museum dedicated to Assam's culture, history, and heritage.", PlaceCategory.CULTURE, 26.1440, 91.7540, "Assam", "Guwahati", "Museum", 90, 4.4),
        PlaceEntity("as_9", "Basistha Temple", "Ancient temple complex known for its peaceful surroundings.", PlaceCategory.TEMPLE, 26.1600, 91.7650, "Assam", "Guwahati", "Hills", 60, 4.6),
        PlaceEntity("as_10", "Assam State Zoo cum Botanical Garden", "Botanical garden with wildlife and green walking areas.", PlaceCategory.NATURE, 26.1640, 91.6900, "Assam", "Guwahati", "Botanical Garden", 120, 4.4),
        PlaceEntity("as_11", "Brahmaputra River Cruise", "Scenic river cruise with sunset views and local life.", PlaceCategory.RELAXATION, 26.1440, 91.7760, "Assam", "Guwahati", "Riverfront", 120, 4.6),
        PlaceEntity("as_12", "Pobitora Wildlife Sanctuary", "Wetland sanctuary famed for tigers and rhino sightings.", PlaceCategory.NATURE, 26.4200, 91.6300, "Assam", "Kaziranga", "Wetlands", 180, 4.6),
        PlaceEntity("as_13", "Hoollongapar Gibbon Sanctuary", "Sanctuary protecting rare hoolock gibbons.", PlaceCategory.NATURE, 26.8000, 93.7000, "Assam", "Jorhat", "Forest", 180, 4.5),
        PlaceEntity("as_14", "Nameri National Park", "Riverside park with birdlife, tigers, and rainforest trails.", PlaceCategory.NATURE, 26.84, 92.68, "Assam", "Nameri", "River Jungle", 240, 4.6),
        PlaceEntity("as_15", "Elephant Point, Kaziranga", "Famous viewpoint area for wildlife watching in Kaziranga.", PlaceCategory.VIEWPOINT, 26.6570, 93.7700, "Assam", "Kaziranga", "Safari Point", 90, 4.6),
        PlaceEntity("as_16", "Agnigarh Hill", "Hill viewpoint near Tezpur with panoramic river views.", PlaceCategory.VIEWPOINT, 26.6300, 92.8100, "Assam", "Tezpur", "Hill View", 90, 4.5),
        PlaceEntity("as_17", "Mahabhairab Temple, Tezpur", "Temple on a hill offering views over the Brahmaputra bend.", PlaceCategory.TEMPLE, 26.6400, 92.7800, "Assam", "Tezpur", "Temple Hills", 90, 4.6),
        PlaceEntity("as_18", "Shilpgram, Guwahati", "Craft village showcasing local art, culture, and traditions.", PlaceCategory.CULTURE, 26.1450, 91.8050, "Assam", "Guwahati", "Craft Village", 120, 4.5),
        PlaceEntity("as_19", "Talatal Ghar", "Ahom-era palace building known for its unique structure.", PlaceCategory.CULTURE, 26.9890, 94.6430, "Assam", "Sivasagar", "Ahom Heritage", 90, 4.6),
        PlaceEntity("as_20", "Rang Ghar", "Amphitheatre built by Ahom kings, now a heritage landmark.", PlaceCategory.CULTURE, 26.9840, 94.6360, "Assam", "Sivasagar", "Ahom Heritage", 60, 4.5),
        PlaceEntity("as_21", "Charaideo Maidams", "Historic burial mounds belonging to the Ahom royalty.", PlaceCategory.CULTURE, 26.9890, 94.5950, "Assam", "Sivasagar", "Heritage", 120, 4.7),
        PlaceEntity("as_22", "Auniati Satra", "Satra monastery complex known for Vaishnav traditions.", PlaceCategory.CULTURE, 26.9540, 94.1710, "Assam", "Majuli", "Satra", 90, 4.6),
        PlaceEntity("as_23", "Samaguri Satra", "Satra monastery on Majuli reflecting traditional culture.", PlaceCategory.CULTURE, 26.9500, 94.1800, "Assam", "Majuli", "Satra", 90, 4.5),
        PlaceEntity("as_24", "Kamalabari Satra", "Satra monastery known for cultural performances and craft.", PlaceCategory.CULTURE, 26.9200, 94.1700, "Assam", "Majuli", "Satra", 90, 4.5),
        PlaceEntity("as_25", "Orang National Park", "Biodiverse park on the Brahmaputra floodplains.", PlaceCategory.NATURE, 26.68, 92.79, "Assam", "Orang", "Wildlife", 240, 4.6),
        PlaceEntity("as_26", "Joysagar Tank", "Historic tank complex with temple heritage around it.", PlaceCategory.RELAXATION, 26.9880, 94.6500, "Assam", "Sivasagar", "Heritage Water", 60, 4.6),
        PlaceEntity("as_27", "Fancy Bazaar, Guwahati", "Market street known for clothes, crafts, and street shopping.", PlaceCategory.SHOPPING, 26.1440, 91.7510, "Assam", "Guwahati", "Market", 120, 4.4),
        PlaceEntity("as_28", "Machkhowa Fish Market", "Famous fish market district known for local Assam produce.", PlaceCategory.DINING, 26.1420, 91.7800, "Assam", "Guwahati", "Market Street", 60, 4.5),
        PlaceEntity("as_29", "Dibru-Saikhowa National Park", "Wildlife-rich national park with riverine ecosystems.", PlaceCategory.NATURE, 27.1600, 95.4200, "Assam", "Tinsukia", "Jungle", 240, 4.6),
        PlaceEntity("as_30", "Sualkuchi Silk Village", "Sericulture hub famous for Assamese silk production.", PlaceCategory.SHOPPING, 26.2000, 91.6600, "Assam", "Sualkuchi", "Silk Village", 120, 4.5)
    )

    private fun himachalPlaces() = listOf(
        PlaceEntity("hp_1", "Rohtang Pass", "High mountain pass with year-round snow.", PlaceCategory.NATURE, 32.3700, 77.2400, "Himachal Pradesh", "Manali", "Mountains", 240, 4.7),
        PlaceEntity("hp_2", "Jakhoo Temple", "Ancient temple dedicated to Hanuman with giant statue.", PlaceCategory.TEMPLE, 31.1009, 77.1852, "Himachal Pradesh", "Shimla", "Hills", 60, 4.5),
        PlaceEntity("hp_3", "Spiti Valley", "Cold desert mountain valley akin to Tibet.", PlaceCategory.NATURE, 32.2461, 78.0349, "Himachal Pradesh", "Kaza", "High Altitude", 300, 4.9),
        PlaceEntity("hp_4", "Hadimba Devi Temple", "Wooden temple in the middle of cedar forests.", PlaceCategory.TEMPLE, 32.2483, 77.1770, "Himachal Pradesh", "Manali", "Forest", 60, 4.6),
        PlaceEntity("hp_5", "Khajjiar", "The 'Mini Switzerland' of India.", PlaceCategory.NATURE, 32.5400, 76.0600, "Himachal Pradesh", "Dalhousie", "Hills", 180, 4.5),
        PlaceEntity("hp_6", "Chitkul", "The last inhabited village near Indo-Tibet border.", PlaceCategory.HIDDEN_GEM, 31.3500, 78.4300, "Himachal Pradesh", "Kinnaur", "Mountains", 240, 4.8),

        // Additional Himachal Pradesh stops to ensure 30+ places
        PlaceEntity("hp_7", "Lakkar Bazaar, Shimla", "Historic timber bazaar for souvenirs and crafts.", PlaceCategory.SHOPPING, 31.1048, 77.1673, "Himachal Pradesh", "Shimla", "Bazaar", 90, 4.5),
        PlaceEntity("hp_8", "Mall Road, Shimla", "Promenade with shops, cafes, and colonial-era charm.", PlaceCategory.SHOPPING, 31.1049, 77.1652, "Himachal Pradesh", "Shimla", "Promenade", 120, 4.6),
        PlaceEntity("hp_9", "The Ridge, Shimla", "Central open space with views and lively evenings.", PlaceCategory.RELAXATION, 31.1040, 77.1720, "Himachal Pradesh", "Shimla", "Town Center", 90, 4.7),
        PlaceEntity("hp_10", "Christ Church, Shimla", "Heritage church and landmark on the Ridge.", PlaceCategory.CULTURE, 31.1039, 77.1750, "Himachal Pradesh", "Shimla", "Heritage", 60, 4.6),
        PlaceEntity("hp_11", "Viceregal Lodge", "Colonial mansion with panoramic views across Shimla.", PlaceCategory.CULTURE, 31.1040, 77.1730, "Himachal Pradesh", "Shimla", "Heritage", 90, 4.5),
        PlaceEntity("hp_12", "Kufri", "Hill resort known for Himalayan viewpoints and snow play.", PlaceCategory.NATURE, 31.08, 77.33, "Himachal Pradesh", "Kufri", "Hills", 120, 4.6),
        PlaceEntity("hp_13", "Naldehra Golf Course", "Scenic golf course surrounded by pine forests near Shimla.", PlaceCategory.RELAXATION, 31.9520, 76.96, "Himachal Pradesh", "Naldehra", "Golf", 90, 4.4),
        PlaceEntity("hp_14", "Solang Valley", "Valley known for adventure sports and mountain scenery.", PlaceCategory.SIGHTSEEING, 32.2400, 77.1280, "Himachal Pradesh", "Manali", "Valley", 180, 4.6),
        PlaceEntity("hp_15", "Vashisht Village", "Hot springs and temple village near Manali.", PlaceCategory.RELAXATION, 32.2550, 77.1910, "Himachal Pradesh", "Manali", "Hot Springs", 90, 4.6),
        PlaceEntity("hp_16", "Old Manali", "Quaint old market area with cafes and riverside walks.", PlaceCategory.HIDDEN_GEM, 32.2600, 77.1900, "Himachal Pradesh", "Manali", "Old Town", 120, 4.5),
        PlaceEntity("hp_17", "Jogini Falls", "Falls near Manali with scenic views and trekking trails.", PlaceCategory.NATURE, 32.1600, 77.3050, "Himachal Pradesh", "Manali", "Waterfalls", 150, 4.5),
        PlaceEntity("hp_18", "Gulaba", "Mountain village with viewpoints and access to Solang routes.", PlaceCategory.SIGHTSEEING, 32.2900, 77.2660, "Himachal Pradesh", "Manali", "Valley", 120, 4.4),
        PlaceEntity("hp_19", "Manikaran Sahib", "Historic temple town known for hot springs and devotion.", PlaceCategory.TEMPLE, 31.7210, 77.1900, "Himachal Pradesh", "Kullu", "Temple Town", 120, 4.6),
        PlaceEntity("hp_20", "Johnson's Cafe, McLeod Ganj", "Popular cafe stop in McLeod Ganj with Himalayan vibes.", PlaceCategory.DINING, 32.2290, 76.3220, "Himachal Pradesh", "McLeod Ganj", "Cafe", 60, 4.6),
        PlaceEntity("hp_21", "Bir Billing", "Paragliding destination with expansive valley views.", PlaceCategory.VIEWPOINT, 32.0120, 76.7880, "Himachal Pradesh", "Bir", "Paragliding", 120, 4.8),
        PlaceEntity("hp_22", "Bhagsu Falls", "Falls near McLeod Ganj offering misty, scenic walks.", PlaceCategory.NATURE, 32.2330, 76.3260, "Himachal Pradesh", "McLeod Ganj", "Waterfalls", 120, 4.6),
        PlaceEntity("hp_23", "Tsuglagkhang, McLeod Ganj", "Dalai Lama temple complex and cultural center.", PlaceCategory.CULTURE, 32.2370, 76.3150, "Himachal Pradesh", "McLeod Ganj", "Temple Complex", 120, 4.7),
        PlaceEntity("hp_24", "Bhagsunath Temple", "Ancient temple near Bhagsu with quiet shrine atmosphere.", PlaceCategory.TEMPLE, 32.2400, 76.3250, "Himachal Pradesh", "McLeod Ganj", "Temple", 90, 4.5),
        PlaceEntity("hp_25", "Triund Hill", "Trek route with wide views of the Dhauladhar range.", PlaceCategory.VIEWPOINT, 32.2090, 76.3450, "Himachal Pradesh", "Dharamshala", "Trek", 150, 4.7),
        PlaceEntity("hp_26", "Kangra Fort", "Historic hill fort with ancient temples and fort ruins.", PlaceCategory.SIGHTSEEING, 32.0950, 76.2290, "Himachal Pradesh", "Kangra", "Fort", 180, 4.6),
        PlaceEntity("hp_27", "Masrur Temples", "Rock-cut temples known for detailed architectural carvings.", PlaceCategory.CULTURE, 31.7860, 76.5880, "Himachal Pradesh", "Kangra", "Rock Temples", 120, 4.5),
        PlaceEntity("hp_28", "Chail Palace", "Historic palace retreat in Chail with mountain ambience.", PlaceCategory.SIGHTSEEING, 30.8530, 77.1520, "Himachal Pradesh", "Chail", "Palace", 120, 4.5),
        PlaceEntity("hp_29", "Kali Bari Temple, Chail", "Temple complex for worship and peaceful hill walks.", PlaceCategory.TEMPLE, 30.8600, 77.1500, "Himachal Pradesh", "Chail", "Temple", 60, 4.4),
        PlaceEntity("hp_30", "Bhimakali Temple, Sarahan", "Prominent temple in Sarahan with scenic setting.", PlaceCategory.TEMPLE, 30.7240, 77.3950, "Himachal Pradesh", "Sarahan", "Temple", 120, 4.6)
    )

    private fun tamilNaduPlaces() = listOf(
        PlaceEntity("tn_1", "Meenakshi Amman Temple", "Dazzling historic Hindu temple complex.", PlaceCategory.TEMPLE, 9.9195, 78.1193, "Tamil Nadu", "Madurai", "City Center", 120, 4.9),
        PlaceEntity("tn_2", "Brihadeeswara Temple", "UNESCO 11th-century Chola architectural wonder.", PlaceCategory.TEMPLE, 10.7828, 79.1318, "Tamil Nadu", "Thanjavur", "City", 120, 4.8),
        PlaceEntity("tn_3", "Mahabalipuram Shore Temple", "Iconic coastal rock-cut architecture.", PlaceCategory.CULTURE, 12.6167, 80.1928, "Tamil Nadu", "Mahabalipuram", "Coastal", 120, 4.7),
        PlaceEntity("tn_4", "Nilgiri Mountain Railway", "Toy train through Nilgiri hills.", PlaceCategory.NATURE, 11.3300, 76.8100, "Tamil Nadu", "Ooty", "Hills", 240, 4.8),
        PlaceEntity("tn_5", "Dhanushkodi", "Abandoned ghost town at the edge of India.", PlaceCategory.HIDDEN_GEM, 9.1550, 79.4440, "Tamil Nadu", "Rameswaram", "Coastal", 150, 4.7),
        PlaceEntity("tn_6", "Marina Beach", "Longest natural urban beach in India.", PlaceCategory.NATURE, 13.0418, 80.2850, "Tamil Nadu", "Chennai", "Coastal", 90, 4.4),

        // Additional Tamil Nadu stops to ensure 30+ places
        PlaceEntity("tn_7", "Arunachaleswarar Temple, Thiruvannamalai", "Major Shiva temple and spiritual hill experience.", PlaceCategory.TEMPLE, 12.2270, 79.0850, "Tamil Nadu", "Thiruvannamalai", "Temple", 120, 4.8),
        PlaceEntity("tn_8", "Dhandayuthapani Temple, Palani", "Murugan temple known for festivals and architecture.", PlaceCategory.TEMPLE, 10.4480, 77.5190, "Tamil Nadu", "Palani", "Temple", 90, 4.7),
        PlaceEntity("tn_9", "Ramanathaswamy Temple, Rameswaram", "Iconic temple of the Ramanathaswamy tradition.", PlaceCategory.TEMPLE, 9.2870, 79.3120, "Tamil Nadu", "Rameswaram", "Temple", 120, 4.8),
        PlaceEntity("tn_10", "Ranganathaswamy Temple, Srirangam", "Grand temple complex in Srirangam island.", PlaceCategory.TEMPLE, 10.8570, 78.6880, "Tamil Nadu", "Srirangam", "Temple Complex", 120, 4.8),
        PlaceEntity("tn_11", "Ekambareswarar Temple, Kanchipuram", "Temple dedicated to Shiva in Kanchipuram.", PlaceCategory.TEMPLE, 12.8410, 79.7080, "Tamil Nadu", "Kanchipuram", "Temple", 90, 4.7),
        PlaceEntity("tn_12", "Kailasanathar Temple, Kanchipuram", "Stone temple known for ancient Dravidian style.", PlaceCategory.CULTURE, 12.8370, 79.7080, "Tamil Nadu", "Kanchipuram", "Heritage", 90, 4.6),
        PlaceEntity("tn_13", "Varadaraja Perumal Temple, Kanchipuram", "Vaishnav temple with ornate gopurams and halls.", PlaceCategory.TEMPLE, 12.8360, 79.7050, "Tamil Nadu", "Kanchipuram", "Temple", 90, 4.6),
        PlaceEntity("tn_14", "Airavatesvara Temple, Darasuram", "UNESCO Chola temple with intricate carvings.", PlaceCategory.CULTURE, 10.9780, 79.4770, "Tamil Nadu", "Darasuram", "UNESCO Temple", 120, 4.8),
        PlaceEntity("tn_15", "Rockfort, Tiruchirappalli", "Temple and fort complex on a hill near Trichy.", PlaceCategory.SIGHTSEEING, 10.7910, 78.6930, "Tamil Nadu", "Tiruchirappalli", "Fort Hill", 90, 4.5),
        PlaceEntity("tn_16", "San Thome Basilica, Chennai", "Catholic basilica on Marina Coast area.", PlaceCategory.CULTURE, 13.0350, 80.2790, "Tamil Nadu", "Chennai", "Heritage", 90, 4.6),
        PlaceEntity("tn_17", "Government Museum, Chennai", "Museum collection showcasing art, archaeology, and history.", PlaceCategory.CULTURE, 13.0700, 80.2640, "Tamil Nadu", "Chennai", "Museum", 120, 4.6),
        PlaceEntity("tn_18", "Elliot's Beach", "Popular beach in Besant Nagar area near Chennai.", PlaceCategory.RELAXATION, 12.9880, 80.2510, "Tamil Nadu", "Chennai", "Coastal", 120, 4.5),
        PlaceEntity("tn_19", "Besant Nagar Beach", "Beach stretch known for families and sea breeze.", PlaceCategory.RELAXATION, 12.9920, 80.2570, "Tamil Nadu", "Chennai", "Coastal", 120, 4.5),
        PlaceEntity("tn_20", "Covelong Beach", "Secluded beach known for surf and relaxed vibes.", PlaceCategory.RELAXATION, 12.7160, 80.2380, "Tamil Nadu", "Covelong", "Coastal", 150, 4.5),
        PlaceEntity("tn_21", "Doddabetta Peak, Ooty", "Highest peak in the Nilgiris offering clear views.", PlaceCategory.VIEWPOINT, 11.4120, 76.7060, "Tamil Nadu", "Ooty", "Peak", 120, 4.7),
        PlaceEntity("tn_22", "Ooty Lake", "Boating and calm lake views in Ooty.", PlaceCategory.RELAXATION, 11.4120, 76.6950, "Tamil Nadu", "Ooty", "Lake", 120, 4.6),
        PlaceEntity("tn_23", "Emerald Lake, Ooty", "Picturesque lake near Emerald area with greenery.", PlaceCategory.RELAXATION, 11.4090, 76.7050, "Tamil Nadu", "Ooty", "Lake", 90, 4.6),
        PlaceEntity("tn_24", "Mudumalai National Park", "Wildlife reserve with elephants, deer, and tigers.", PlaceCategory.NATURE, 11.5380, 76.5860, "Tamil Nadu", "Mudumalai", "Jungle", 240, 4.7),
        PlaceEntity("tn_25", "Hogenakkal Falls", "Niagara-like waterfall on the Kaveri with scenic viewpoints.", PlaceCategory.NATURE, 12.1650, 78.1650, "Tamil Nadu", "Hogenakkal", "Waterfalls", 180, 4.6),
        PlaceEntity("tn_26", "Yelagiri Hills", "Cool hill getaway with viewpoints and pleasant weather.", PlaceCategory.VIEWPOINT, 12.6800, 78.5350, "Tamil Nadu", "Yelagiri", "Hills", 150, 4.6),
        PlaceEntity("tn_27", "Saravana Bhavan", "Iconic South Indian vegetarian restaurant chain.", PlaceCategory.DINING, 13.0320, 80.2700, "Tamil Nadu", "Chennai", "Restaurant", 60, 4.5),
        PlaceEntity("tn_28", "Murugan Idli Shop", "Popular idli and dosa spot in Chennai.", PlaceCategory.DINING, 13.0260, 80.2620, "Tamil Nadu", "Chennai", "Restaurant", 45, 4.5),
        PlaceEntity("tn_29", "Ranganathan Street, T Nagar", "Shopping street lined with stores and boutiques.", PlaceCategory.SHOPPING, 13.0350, 80.2360, "Tamil Nadu", "Chennai", "Shopping District", 120, 4.6),
        PlaceEntity("tn_30", "Fort St. George", "Historic fort complex and British-era landmark.", PlaceCategory.CULTURE, 13.0870, 80.2870, "Tamil Nadu", "Chennai", "Fort", 90, 4.6)
    )

    private fun karnatakaPlaces() = listOf(
        PlaceEntity("ka_1", "Hampi Ruins", "Massive UNESCO complex of 14th-century Vijayanagara.", PlaceCategory.SIGHTSEEING, 15.3350, 76.4600, "Karnataka", "Hampi", "Hills", 300, 4.9),
        PlaceEntity("ka_2", "Mysore Palace", "Opulent royal residence of the Wadiyar dynasty.", PlaceCategory.SIGHTSEEING, 12.3051, 76.6552, "Karnataka", "Mysore", "City", 150, 4.8),
        PlaceEntity("ka_3", "Jog Falls", "Second-highest plunge waterfall in India.", PlaceCategory.NATURE, 14.2285, 74.8118, "Karnataka", "Shimoga", "Falls", 120, 4.6),
        PlaceEntity("ka_4", "Coorg Coffee Estates", "Mist-covered hills and coffee plantations.", PlaceCategory.NATURE, 12.4244, 75.7382, "Karnataka", "Madikeri", "Hills", 180, 4.7),
        PlaceEntity("ka_5", "Gokarna Beaches", "Trek-accessible beaches like Om and Half Moon.", PlaceCategory.NATURE, 14.5448, 74.3180, "Karnataka", "Gokarna", "Coastal", 180, 4.7),
        PlaceEntity("ka_6", "Murudeshwar Temple", "World's second-tallest Shiva statue beside the sea.", PlaceCategory.TEMPLE, 14.0940, 74.4850, "Karnataka", "Murudeshwar", "Coastal", 90, 4.7),

        // Additional Karnataka stops to ensure 30+ places
        PlaceEntity("ka_7", "Bangalore Palace", "Royal palace with Tudor-style architecture and gardens.", PlaceCategory.SIGHTSEEING, 12.9780, 77.5730, "Karnataka", "Bengaluru", "Palace", 150, 4.7),
        PlaceEntity("ka_8", "Tipu Sultan's Summer Palace", "Historic palace showcasing Islamic-inspired designs.", PlaceCategory.CULTURE, 12.9380, 77.5920, "Karnataka", "Bengaluru", "Heritage", 90, 4.6),
        PlaceEntity("ka_9", "Cubbon Park", "Green park in the city with walking paths and greenery.", PlaceCategory.RELAXATION, 12.9760, 77.5940, "Karnataka", "Bengaluru", "Park", 120, 4.6),
        PlaceEntity("ka_10", "Lalbagh Botanical Garden", "Botanical garden known for seasonal flowers and glasshouse.", PlaceCategory.NATURE, 12.9470, 77.5760, "Karnataka", "Bengaluru", "Garden", 150, 4.7),
        PlaceEntity("ka_11", "Vidhana Soudha", "Legislative building and iconic Bengaluru landmark.", PlaceCategory.CULTURE, 12.9760, 77.5950, "Karnataka", "Bengaluru", "Landmark", 90, 4.7),
        PlaceEntity("ka_12", "ISKCON Temple, Bengaluru", "Hare Krishna temple complex and daily cultural programs.", PlaceCategory.TEMPLE, 12.9930, 77.6500, "Karnataka", "Bengaluru", "Temple", 120, 4.6),
        PlaceEntity("ka_13", "Commercial Street, Bengaluru", "Shopping street known for fashion, electronics, and street markets.", PlaceCategory.SHOPPING, 12.9760, 77.6110, "Karnataka", "Bengaluru", "Shopping District", 120, 4.5),
        PlaceEntity("ka_14", "MTR", "Classic Bangalore restaurant famous for South Indian thalis.", PlaceCategory.DINING, 12.9710, 77.5710, "Karnataka", "Bengaluru", "Restaurant", 60, 4.6),
        PlaceEntity("ka_15", "Bannerghatta Biological Park", "Zoo and safari park with nature trails near Bengaluru.", PlaceCategory.NATURE, 12.8020, 77.5790, "Karnataka", "Bengaluru", "Wildlife", 180, 4.5),
        PlaceEntity("ka_16", "Brindavan Gardens, Mysore", "Terraced gardens and musical fountains near Krishna Raja Sagara.", PlaceCategory.RELAXATION, 12.3890, 76.6250, "Karnataka", "Mysore", "Gardens", 150, 4.8),
        PlaceEntity("ka_17", "Mysore Zoo", "Zoological park near Chamundi Hills with family-friendly areas.", PlaceCategory.NATURE, 12.2850, 76.6560, "Karnataka", "Mysore", "Zoo", 120, 4.4),
        PlaceEntity("ka_18", "St. Philomena's Church", "Historic cathedral in Mysore known for Gothic architecture.", PlaceCategory.CULTURE, 12.3090, 76.6430, "Karnataka", "Mysore", "Heritage", 90, 4.6),
        PlaceEntity("ka_19", "Chamundi Hill", "Viewpoint hill with temple and panoramic city views.", PlaceCategory.VIEWPOINT, 12.2750, 76.6540, "Karnataka", "Mysore", "Hill View", 120, 4.7),
        PlaceEntity("ka_20", "Abbey Falls, Coorg", "Waterfalls surrounded by lush forests near Madikeri.", PlaceCategory.NATURE, 12.4240, 75.7710, "Karnataka", "Madikeri", "Waterfalls", 120, 4.6),
        PlaceEntity("ka_21", "Raja's Seat, Coorg", "Sunset viewpoint with scenic coffee estate surroundings.", PlaceCategory.VIEWPOINT, 12.4230, 75.7460, "Karnataka", "Madikeri", "Viewpoint", 90, 4.5),
        PlaceEntity("ka_22", "Dubare Elephant Camp", "Elephant camp experience with river-view nature trails.", PlaceCategory.NATURE, 12.3600, 75.9200, "Karnataka", "Coorg", "Elephants", 180, 4.6),
        PlaceEntity("ka_23", "Bandipur National Park", "Wildlife reserve with safari experiences in the Western Ghats.", PlaceCategory.NATURE, 11.6570, 76.6220, "Karnataka", "Bandipur", "Jungle", 240, 4.7),
        PlaceEntity("ka_24", "Kudle Beach, Gokarna", "Soft sands and relaxed vibe for beach lovers.", PlaceCategory.RELAXATION, 14.5170, 74.2920, "Karnataka", "Gokarna", "Coastal", 150, 4.6),
        PlaceEntity("ka_25", "Half Moon Beach, Gokarna", "Trek-accessible bay with a quiet, adventurous feel.", PlaceCategory.RELAXATION, 14.5310, 74.3120, "Karnataka", "Gokarna", "Coastal", 180, 4.7),
        PlaceEntity("ka_26", "Mahabaleshwar Temple, Gokarna", "Famous Shiva temple at the base of the Gokarna beaches.", PlaceCategory.TEMPLE, 14.5980, 74.3320, "Karnataka", "Gokarna", "Temple", 90, 4.7),
        PlaceEntity("ka_27", "Nandi Hills", "High-altitude viewpoint and old fort area near Bengaluru.", PlaceCategory.VIEWPOINT, 13.3350, 77.4630, "Karnataka", "Nandi Hills", "Hills", 150, 4.6),
        PlaceEntity("ka_28", "Shivanasamudra Falls", "Waterfalls where the river plunges over rocky cliffs.", PlaceCategory.NATURE, 12.5220, 77.1430, "Karnataka", "Shivanasamudra", "Falls", 120, 4.6),
        PlaceEntity("ka_29", "Murudeshwar Beach", "Coastal beach stretch with views of the sea and statue area.", PlaceCategory.RELAXATION, 14.0940, 74.4850, "Karnataka", "Murudeshwar", "Coastal", 120, 4.5),
        PlaceEntity("ka_30", "Kudremukh National Park", "Forest-rich protected area with scenic viewpoints.", PlaceCategory.NATURE, 13.1610, 75.2230, "Karnataka", "Kudremukh", "Jungle", 240, 4.6)
    )

    private fun meghalayaPlaces() = listOf(
        PlaceEntity("mg_1", "Living Root Bridges", "Ancient sustainable architecture grown by locals.", PlaceCategory.NATURE, 25.2100, 91.7200, "Meghalaya", "Cherrapunji", "Jungle", 240, 4.9),
        PlaceEntity("mg_2", "Dawki (Umngot River)", "Crystal clear river where boats look afloat in air.", PlaceCategory.NATURE, 25.1850, 92.0150, "Meghalaya", "Dawki", "River", 120, 4.8),
        PlaceEntity("mg_3", "Shillong Peak", "Highest point offering panoramic city views.", PlaceCategory.VIEWPOINT, 25.5300, 91.8500, "Meghalaya", "Shillong", "Hills", 60, 4.5),
        PlaceEntity("mg_4", "Mawsynram Caves", "In the wettest place on Earth, incredible stalagmites.", PlaceCategory.NATURE, 25.2970, 91.5830, "Meghalaya", "Mawsynram", "Caves", 150, 4.6),
        PlaceEntity("mg_5", "Krang Suri Falls", "The bluest waterfall in the Jaintia hills.", PlaceCategory.HIDDEN_GEM, 25.3500, 92.5300, "Meghalaya", "Jowai", "Hills", 120, 4.7),
        PlaceEntity("mg_6", "Mawlynnong", "Cleanest village in Asia.", PlaceCategory.HIDDEN_GEM, 25.1990, 91.9180, "Meghalaya", "Pynursla", "Valley", 120, 4.7),

        // Additional Meghalaya stops to ensure 30+ places
        PlaceEntity("mg_7", "Umiam Lake", "Scenic lake surrounded by hills and boating spots.", PlaceCategory.RELAXATION, 25.3390, 91.6320, "Meghalaya", "Shillong", "Lakeside", 150, 4.6),
        PlaceEntity("mg_8", "Ward's Lake", "Popular lake near Shillong for relaxing walks and views.", PlaceCategory.RELAXATION, 25.5720, 91.8760, "Meghalaya", "Shillong", "Lakeside", 90, 4.5),
        PlaceEntity("mg_9", "Elephant Falls", "Waterfalls named after elephant-like stone formations.", PlaceCategory.SIGHTSEEING, 25.3290, 91.9380, "Meghalaya", "Shillong", "Waterfalls", 120, 4.6),
        PlaceEntity("mg_10", "Nohkalikai Falls", "Tall waterfall in Cherrapunji with dramatic plunge views.", PlaceCategory.NATURE, 25.2830, 91.7060, "Meghalaya", "Cherrapunji", "Waterfalls", 180, 4.8),
        PlaceEntity("mg_11", "Seven Sisters Falls", "Multiple waterfalls that fan out in the monsoon season.", PlaceCategory.NATURE, 25.2880, 91.6900, "Meghalaya", "Cherrapunji", "Waterfalls", 180, 4.7),
        PlaceEntity("mg_12", "Shillong Cathedral", "Iconic cathedral in Shillong with heritage architecture.", PlaceCategory.CULTURE, 25.5740, 91.8760, "Meghalaya", "Shillong", "Heritage", 60, 4.5),
        PlaceEntity("mg_13", "Don Bosco Museum", "Museum in Shillong showcasing local heritage and artifacts.", PlaceCategory.CULTURE, 25.5770, 91.8680, "Meghalaya", "Shillong", "Museum", 90, 4.5),
        PlaceEntity("mg_14", "Mawsmai Cave", "Cave system near Mawsmai known for unique formations.", PlaceCategory.CULTURE, 25.2930, 91.7180, "Meghalaya", "Cherrapunji", "Caves", 90, 4.6),
        PlaceEntity("mg_15", "Mawphlang Sacred Forest", "Sacred forest with living traditions and quiet trails.", PlaceCategory.NATURE, 25.5750, 91.8060, "Meghalaya", "Shillong", "Sacred Forest", 120, 4.7),
        PlaceEntity("mg_16", "Laitlum Canyons", "Striking viewpoint canyon lands near Cherrapunji.", PlaceCategory.VIEWPOINT, 25.5000, 91.7350, "Meghalaya", "Cherrapunji", "Canyons", 90, 4.6),
        PlaceEntity("mg_17", "Kynrem Falls", "Waterfall near Shillong reached through scenic routes.", PlaceCategory.NATURE, 25.3000, 91.9200, "Meghalaya", "Shillong", "Waterfalls", 120, 4.5),
        PlaceEntity("mg_18", "Dainthlen Falls", "Waterfall in the Cherrapunji region surrounded by forest.", PlaceCategory.NATURE, 25.2900, 91.6400, "Meghalaya", "Cherrapunji", "Waterfalls", 150, 4.5),
        PlaceEntity("mg_19", "Nohsngithiang Falls", "Another spectacular Cherrapunji waterfall with monsoon energy.", PlaceCategory.NATURE, 25.3050, 91.6800, "Meghalaya", "Cherrapunji", "Waterfalls", 150, 4.6),
        PlaceEntity("mg_20", "Balpakram National Park", "National park known for wildlife and limestone landscapes.", PlaceCategory.NATURE, 25.2200, 90.6300, "Meghalaya", "Tura", "National Park", 240, 4.7),
        PlaceEntity("mg_21", "Nokrek National Park", "Biodiverse park with views from the Nokrek hills.", PlaceCategory.NATURE, 25.5000, 90.5500, "Meghalaya", "Garo Hills", "National Park", 240, 4.6),
        PlaceEntity("mg_22", "Tura Peak", "High hill viewpoint for panoramic vistas in the Garo region.", PlaceCategory.VIEWPOINT, 25.5000, 90.2800, "Meghalaya", "Garo Hills", "Peak", 120, 4.5),
        PlaceEntity("mg_23", "Cherapunji Eco Park", "Eco park area for walking, viewpoints, and nature learning.", PlaceCategory.RELAXATION, 25.2890, 91.6800, "Meghalaya", "Cherrapunji", "Eco Park", 120, 4.6),
        PlaceEntity("mg_24", "Police Bazar, Shillong", "Central market area in Shillong for quick shopping stops.", PlaceCategory.SHOPPING, 25.5800, 91.8820, "Meghalaya", "Shillong", "Market", 90, 4.5),
        PlaceEntity("mg_25", "Nongriat Double Decker Living Root Bridge", "Famous living root bridge route for adventurous walkers.", PlaceCategory.HIDDEN_GEM, 25.2600, 91.6900, "Meghalaya", "Cherrapunji", "Root Bridge", 180, 4.8),
        PlaceEntity("mg_26", "Krem Mawmluh Cave", "Limestone cave known for deep chambers in Meghalaya.", PlaceCategory.HIDDEN_GEM, 25.2900, 91.7700, "Meghalaya", "Cherrapunji", "Cave", 150, 4.6),
        PlaceEntity("mg_27", "Cafe Shillong", "Popular cafe and dining stop in Shillong for local flavors.", PlaceCategory.DINING, 25.5800, 91.8800, "Meghalaya", "Shillong", "Cafe", 60, 4.5),
        PlaceEntity("mg_28", "The Wok, Shillong", "Well-known dining venue serving Chinese and Asian cuisine.", PlaceCategory.DINING, 25.5750, 91.8780, "Meghalaya", "Shillong", "Restaurant", 60, 4.5),
        PlaceEntity("mg_29", "All Saints Church, Shillong", "Historic landmark church in Shillong with heritage significance.", PlaceCategory.CULTURE, 25.5790, 91.8700, "Meghalaya", "Shillong", "Heritage", 60, 4.5),
        PlaceEntity("mg_30", "Shillong War Memorial", "Memorial site honoring soldiers with a quiet viewpoint atmosphere.", PlaceCategory.SIGHTSEEING, 25.5750, 91.8600, "Meghalaya", "Shillong", "Memorial", 60, 4.4)
    )
}
