package com.lechixy.resiscik.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lechixy.resiscik.resistor.BandColor
import com.lechixy.resiscik.resistor.ResistorSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** One resistor the user looked at. */
data class HistoryEntry(val spec: ResistorSpec, val time: Long) {
    /** Same resistor, ignoring when it was seen. */
    val key: String get() = encodeSpec(spec)
}

data class UsedValue(val spec: ResistorSpec, val count: Int, val lastTime: Long)

private const val MAX_ENTRIES = 200
private const val MAX_RECENT = 30
private const val SAME_VISIT_MS = 5 * 60 * 1000L

internal fun encodeSpec(s: ResistorSpec): String =
    "${s.bandCount},${s.digits.joinToString("")},${s.exponent},${s.tolerance.name},${s.tempco.name}"

internal fun decodeEntry(raw: String): HistoryEntry? = runCatching {
    val p = raw.split(',')
    val spec = ResistorSpec(
        bandCount = p[0].toInt(),
        digits = p[1].map { it - '0' },
        exponent = p[2].toInt(),
        tolerance = BandColor.valueOf(p[3]),
        tempco = BandColor.valueOf(p[4]),
    )
    HistoryEntry(spec, p[5].toLong())
}.getOrNull()

/** Every visit is kept (up to [MAX_ENTRIES]) so we can count the most used values. */
class HistoryRepository(context: Context) {
    private val store = context.applicationContext.dataStore
    private val key = stringPreferencesKey("history")

    private val entries: Flow<List<HistoryEntry>> = store.data.map { p ->
        p[key].orEmpty().split(';').filter { it.isNotBlank() }.mapNotNull(::decodeEntry)
    }

    /** Newest first, one row per resistor. */
    val recent: Flow<List<HistoryEntry>> = entries.map { list ->
        list.sortedByDescending { it.time }.distinctBy { it.key }.take(MAX_RECENT)
    }

    /** Values looked at more than once, most used first. */
    val mostUsed: Flow<List<UsedValue>> = entries.map { list ->
        list.groupBy { it.key }
            .map { (_, group) -> UsedValue(group.first().spec, group.size, group.maxOf { it.time }) }
            .filter { it.count > 1 }
            .sortedWith(compareByDescending<UsedValue> { it.count }.thenByDescending { it.lastTime })
            .take(8)
    }

    suspend fun add(spec: ResistorSpec, time: Long = System.currentTimeMillis()) = store.edit { p ->
        val list = p[key].orEmpty().split(';').filter { it.isNotBlank() }
        val last = list.lastOrNull()?.let(::decodeEntry)
        // Settling on the same value again within a few minutes is one visit, not two.
        val kept = if (last != null && last.key == encodeSpec(spec) && time - last.time < SAME_VISIT_MS) list.dropLast(1) else list
        p[key] = (kept + "${encodeSpec(spec)},$time").takeLast(MAX_ENTRIES).joinToString(";")
    }

    suspend fun remove(spec: ResistorSpec) = store.edit { p ->
        val target = encodeSpec(spec)
        p[key] = p[key].orEmpty().split(';').filter { it.isNotBlank() && !it.startsWith("$target,") }.joinToString(";")
    }

    suspend fun clear() = store.edit { it.remove(key) }
}
