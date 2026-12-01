package com.sakib.mymoviehouse.data.remote

import com.sakib.mymoviehouse.data.model.Stream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

/**
 * Custom FTP / file server source (native Kotlin; NO backend, NO hardcoded URLs).
 * Fetches HTML directory listings (Apache/Nginx "Index of /") and returns .mp4/.mkv links as Streams.
 * FTP servers are added manually in the Addons screen and persisted in SharedPreferences.
 */
class CustomFtpManager {

    val mediaExtensions = listOf(".mp4", ".mkv")

    /** Fetch + parse one base directory listing. */
    suspend fun fetchStreams(baseUrl: String): List<Stream> = withContext(Dispatchers.IO) {
        val streams = mutableListOf<Stream>()
        runCatching {
            val doc = Jsoup.connect(baseUrl)
                .userAgent("Mozilla/5.0 (Linux; Android) MyMovieHouse/1.0")
                .timeout(8000)
                .followRedirects(true)
                .get()
            for (a in doc.select("a[href]")) {
                val href = a.attr("href")
                if (href.isBlank()) continue
                val pathOnly = href.substringBefore("?").substringBefore("#")
                if (mediaExtensions.none { pathOnly.lowercase().endsWith(it) }) continue
                val absUrl = a.absUrl("href").ifBlank { resolve(baseUrl, href) }
                if (!absUrl.startsWith("http://", true) && !absUrl.startsWith("https://", true) && !absUrl.startsWith("ftp://", true)) continue
                val label = a.text().trim().ifBlank { pathOnly.substringAfterLast('/').ifBlank { absUrl } }
                streams.add(
                    Stream(
                        name = "[FTP] $label",
                        title = label,
                        url = absUrl,
                        externalUrl = absUrl,
                        addonName = "Custom FTP",
                        addonId = "custom-ftp",
                    )
                )
            }
        }
        // de-dup
        streams.distinctBy { it.url ?: it.externalUrl }
    }

    /** Fetch streams from ALL manually added FTP servers in parallel-ish. */
    suspend fun fetchAll(ftpServers: List<String>): List<Stream> =
        ftpServers.flatMap { runCatching { fetchStreams(it) }.getOrElse { emptyList() } }

    private fun resolve(base: String, href: String): String =
        runCatching { java.net.URI(base).resolve(href).toString() }.getOrElse { href }
}
