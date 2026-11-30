package com.sakib.mymoviehouse.data.model

import com.google.gson.annotations.SerializedName

/** GET /api/home single response. */
data class HomeResponse(
    val catalogs: List<Catalog> = emptyList(),
    val rows: List<Catalog> = emptyList(),
)

data class Catalog(
    @SerializedName("addonId") val addonId: String? = null,
    @SerializedName("addonName") val addonName: String? = null,
    val baseUrl: String? = null,
    val id: String = "",
    val type: String = "movie",
    val name: String = "",
    val items: List<Meta> = emptyList(),
    val extraRequired: List<String> = emptyList(),
)

/** Stremio meta item (movie/series). */
data class Meta(
    val id: String = "",
    val type: String = "movie",
    val name: String? = null,
    val title: String? = null,
    val poster: String? = null,
    val background: String? = null,
    val description: String? = null,
    val year: String? = null,
    val releaseInfo: String? = null,
    @SerializedName("imdbRating") val imdbRating: String? = null,
    val videos: List<Video> = emptyList(),
    val seasons: List<Season> = emptyList(),
) {
    val displayTitle: String get() = name ?: title ?: "Untitled"
}

data class Video(
    val id: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val number: Int? = null,
    val title: String? = null,
    val name: String? = null,
    val released: String? = null,
)

data class Season(val seasonNumber: Int = 1, val name: String? = null, val episodeCount: Int = 0)

/** Stremio stream. */
data class Stream(
    val name: String? = null,
    val title: String? = null,
    val url: String? = null,
    @SerializedName("externalUrl") val externalUrl: String? = null,
    val infoHash: String? = null,
    val quality: String? = null,
    @SerializedName("addonName") val addonName: String? = null,
    @SerializedName("addonId") val addonId: String? = null,
    val behaviorHints: BehaviorHints? = null,
)

data class BehaviorHints(
    val notWebReady: Boolean? = null,
    val filename: String? = null,
    val proxyHeaders: ProxyHeaders? = null,
)

data class ProxyHeaders(val request: Map<String, String>? = null)

data class StreamsResponse(val streams: List<Stream> = emptyList())
