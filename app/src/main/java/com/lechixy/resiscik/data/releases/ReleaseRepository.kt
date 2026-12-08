package com.lechixy.resiscik.data.releases

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.concurrent.TimeUnit

object ReleaseConfig {
    const val OWNER = "lechixy"
    const val REPOSITORY = "Resiscik"
    const val API_URL = "https://api.github.com/repos/$OWNER/$REPOSITORY/releases?per_page=100"
    const val REPOSITORY_URL = "https://github.com/$OWNER/$REPOSITORY"
    const val RELEASES_URL = "$REPOSITORY_URL/releases"
    // Set this when a store listing exists; GitHub works for sideloaded and Obtainium builds.
    const val STORE_URL = ""
}

data class GitHubRelease(
    val tagName: String,
    val name: String? = null,
    val body: String? = null,
    val publishedAt: String? = null,
    val htmlUrl: String = ReleaseConfig.RELEASES_URL,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
) {
    val publicationTime: Instant?
        get() = try {
            publishedAt?.let(Instant::parse)
        } catch (_: DateTimeParseException) {
            null
        }

    val title: String get() = name?.takeIf { it.isNotBlank() } ?: tagName

    internal fun toJson(): JSONObject = JSONObject()
        .put("tag_name", tagName).put("name", name).put("body", body).put("published_at", publishedAt)
        .put("html_url", htmlUrl).put("draft", draft).put("prerelease", prerelease)

    internal companion object {
        fun fromJson(o: JSONObject) = GitHubRelease(
            tagName = o.getString("tag_name"),
            name = o.optStringOrNull("name"),
            body = o.optStringOrNull("body"),
            publishedAt = o.optStringOrNull("published_at"),
            htmlUrl = o.optStringOrNull("html_url") ?: ReleaseConfig.RELEASES_URL,
            draft = o.optBoolean("draft"),
            prerelease = o.optBoolean("prerelease"),
        )

        private fun JSONObject.optStringOrNull(key: String) = if (isNull(key)) null else optString(key)
    }
}

internal data class ReleaseHistoryResponse(val releases: List<GitHubRelease>, val refreshFailed: Boolean = false)

/** Releases from GitHub, cached for an hour; a failed refresh waits a few minutes before trying again. Same rules as Kick. */
class ReleaseRepository internal constructor(
    private val cache: DataStore<Preferences>,
    private val fetchReleases: suspend () -> List<GitHubRelease>,
    private val now: () -> Long = System::currentTimeMillis,
) {
    constructor(context: Context) : this(
        cache = releaseCache(context),
        fetchReleases = ::downloadReleases,
    )

    private val refreshLock = Mutex()
    private var cachedHistory: CachedReleaseHistory? = null

    internal suspend fun releases(
        retry: Boolean = false,
        versionForNotes: String? = null,
    ): ReleaseHistoryResponse = refreshLock.withLock {
        val stored = cachedHistory ?: readCache().also { cachedHistory = it }
        val requestTime = now()
        val hasRequestedNotes = versionForNotes == null ||
            stored.releases.any { compareVersions(it.tagName, versionForNotes) == 0 }
        if (hasRequestedNotes && isRecent(stored.fetchedAt, requestTime, CACHE_DURATION)) {
            return@withLock ReleaseHistoryResponse(stored.releases)
        }
        if (!retry && isRecent(stored.refreshFailedAt, requestTime, RETRY_DELAY)) {
            return@withLock ReleaseHistoryResponse(stored.releases, refreshFailed = true)
        }
        val releases = try {
            fetchReleases().filterNot { it.draft }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            writeCache(stored.copy(refreshFailedAt = now()))
            return@withLock ReleaseHistoryResponse(stored.releases, refreshFailed = true)
        }
        writeCache(CachedReleaseHistory(releases, fetchedAt = now()))
        ReleaseHistoryResponse(releases)
    }

    private suspend fun readCache(): CachedReleaseHistory = try {
        cache.data.first()[HISTORY]?.let(CachedReleaseHistory::decode) ?: CachedReleaseHistory()
    } catch (_: IOException) {
        CachedReleaseHistory()
    } catch (_: JSONException) {
        CachedReleaseHistory()
    }

    private suspend fun writeCache(history: CachedReleaseHistory) {
        cachedHistory = history
        try {
            cache.edit { it[HISTORY] = history.encode() }
        } catch (_: IOException) {
            // The in-memory copy remains available.
        }
    }

    private fun isRecent(timestamp: Long?, currentTime: Long, duration: Long): Boolean =
        timestamp != null && currentTime - timestamp in 0 until duration

    private companion object {
        val HISTORY = stringPreferencesKey("history")
        val CACHE_DURATION = TimeUnit.HOURS.toMillis(1)
        val RETRY_DELAY = TimeUnit.MINUTES.toMillis(5)
    }
}

/** DataStore allows only one instance per file in a process, and the ViewModel can be created more than once. */
@Volatile
private var releaseCacheInstance: DataStore<Preferences>? = null

private fun releaseCache(context: Context): DataStore<Preferences> =
    releaseCacheInstance ?: synchronized(ReleaseConfig) {
        releaseCacheInstance ?: PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        ) { File(context.applicationContext.cacheDir, "github-releases.preferences_pb") }
            .also { releaseCacheInstance = it }
    }

private suspend fun downloadReleases(): List<GitHubRelease> = withContext(Dispatchers.IO) {
    val connection = URL(ReleaseConfig.API_URL).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 10_000
        connection.readTimeout = 15_000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "Resiscik-Android")
        when (val code = connection.responseCode) {
            // No repository or no releases published yet: nothing to show, not an error.
            HttpURLConnection.HTTP_NOT_FOUND -> emptyList()
            in 200..299 -> {
                val text = connection.inputStream.bufferedReader().use { it.readText() }
                val array = JSONArray(text)
                List(array.length()) { GitHubRelease.fromJson(array.getJSONObject(it)) }
            }
            else -> throw IOException("GitHub responded with $code")
        }
    } finally {
        connection.disconnect()
    }
}

private data class CachedReleaseHistory(
    val releases: List<GitHubRelease> = emptyList(),
    val fetchedAt: Long? = null,
    val refreshFailedAt: Long? = null,
) {
    fun encode(): String = JSONObject()
        .put("releases", JSONArray(releases.map { it.toJson() }))
        .put("fetchedAt", fetchedAt)
        .put("refreshFailedAt", refreshFailedAt)
        .toString()

    companion object {
        fun decode(raw: String): CachedReleaseHistory {
            val o = JSONObject(raw)
            val array = o.optJSONArray("releases") ?: JSONArray()
            return CachedReleaseHistory(
                releases = List(array.length()) { GitHubRelease.fromJson(array.getJSONObject(it)) },
                fetchedAt = if (o.has("fetchedAt") && !o.isNull("fetchedAt")) o.getLong("fetchedAt") else null,
                refreshFailedAt = if (o.has("refreshFailedAt") && !o.isNull("refreshFailedAt")) o.getLong("refreshFailedAt") else null,
            )
        }
    }
}

fun normalizeVersion(value: String): String = value.trim().trimStart('v', 'V')

/** Numeric components, prerelease precedence and build metadata follow SemVer, including legacy 1.0 tags. */
fun compareVersions(left: String, right: String): Int? {
    fun parse(value: String): Pair<List<BigInteger>, List<String>>? {
        val clean = normalizeVersion(value).substringBefore('+')
        if (!Regex("[0-9]+(?:\\.[0-9]+)*(?:-[0-9A-Za-z.-]+)?").matches(clean)) return null
        val core = clean.substringBefore('-').split('.').map { it.toBigInteger() }
        val pre = clean.substringAfter('-', "").takeIf { it.isNotEmpty() }?.split('.').orEmpty()
        if (pre.any { it.isBlank() }) return null
        return core to pre
    }
    val a = parse(left) ?: return null
    val b = parse(right) ?: return null
    repeat(maxOf(a.first.size, b.first.size)) { index ->
        val compared = (a.first.getOrNull(index) ?: BigInteger.ZERO).compareTo(b.first.getOrNull(index) ?: BigInteger.ZERO)
        if (compared != 0) return compared
    }
    if (a.second.isEmpty() && b.second.isEmpty()) return 0
    if (a.second.isEmpty()) return 1
    if (b.second.isEmpty()) return -1
    repeat(minOf(a.second.size, b.second.size)) { index ->
        val x = a.second[index]
        val y = b.second[index]
        val nx = x.toBigIntegerOrNull()
        val ny = y.toBigIntegerOrNull()
        val compared = when {
            nx != null && ny != null -> nx.compareTo(ny)
            nx != null -> -1
            ny != null -> 1
            else -> x.compareTo(y)
        }
        if (compared != 0) return compared
    }
    return a.second.size.compareTo(b.second.size)
}

fun newestRelease(releases: List<GitHubRelease>, current: String): GitHubRelease? = releases
    .filter { !it.draft && (!it.prerelease || normalizeVersion(current).contains('-')) }
    .filter { (compareVersions(it.tagName, current) ?: 0) > 0 }
    .maxWithOrNull { a, b -> compareVersions(a.tagName, b.tagName) ?: 0 }

enum class ReleaseDialogMode { WhatsNew, UpdateAvailable }

data class ReleaseDialogRequest(val mode: ReleaseDialogMode, val release: GitHubRelease)
