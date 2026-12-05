package com.lechixy.resiscik.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.BodyStyle
import com.lechixy.resiscik.data.HistoryRepository
import com.lechixy.resiscik.data.LocalAppSettings
import com.lechixy.resiscik.data.encodeSpec
import com.lechixy.resiscik.resistor.ResistorSpec
import com.lechixy.resiscik.resistor.formatPercent
import com.lechixy.resiscik.resistor.formatResistance
import com.lechixy.resiscik.ui.components.settings.SettingsTopBar
import com.lechixy.resiscik.ui.resistor.ResistorView
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(
    repository: HistoryRepository,
    onOpen: (ResistorSpec) -> Unit,
    onBack: () -> Unit,
) {
    val recent by repository.recent.collectAsStateWithLifecycle(emptyList())
    val mostUsed by repository.mostUsed.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val bodyStyle = LocalAppSettings.current.bodyStyle

    Scaffold(
        topBar = {
            SettingsTopBar(stringResource(R.string.history), onBack) {
                if (recent.isNotEmpty()) {
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.history_clear))
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            if (recent.isEmpty()) {
                EmptyHistory()
                return@Box
            }
            // One column on phones, more on tablets and landscape.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                modifier = Modifier.widthIn(max = 1200.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (mostUsed.isNotEmpty()) {
                    item(key = "most-used-header", span = { GridItemSpan(maxLineSpan) }) {
                        Header(R.drawable.ic_trending_up, stringResource(R.string.history_most_used))
                    }
                    items(mostUsed, key = { "used-" + encodeSpec(it.spec) }) { used ->
                        HistoryCard(
                            spec = used.spec,
                            bodyStyle = bodyStyle,
                            detail = pluralStringResource(R.plurals.history_times_used, used.count, used.count),
                            onClick = { onOpen(used.spec) },
                        )
                    }
                }
                item(key = "recent-header", span = { GridItemSpan(maxLineSpan) }) {
                    Header(R.drawable.ic_schedule, stringResource(R.string.history_recent))
                }
                items(recent, key = { "recent-" + it.key }) { entry ->
                    HistoryCard(
                        spec = entry.spec,
                        bodyStyle = bodyStyle,
                        detail = relativeTime(entry.time),
                        onClick = { onOpen(entry.spec) },
                        onRemove = { scope.launch { repository.remove(entry.spec) } },
                    )
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            icon = { Icon(painterResource(R.drawable.ic_delete), null) },
            title = { Text(stringResource(R.string.history_clear)) },
            text = { Text(stringResource(R.string.history_clear_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    scope.launch { repository.clear() }
                }) { Text(stringResource(R.string.history_clear_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Header(icon: Int, title: String) {
    Row(Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HistoryCard(
    spec: ResistorSpec,
    bodyStyle: BodyStyle,
    detail: String,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            ResistorView(
                bands = spec.bands,
                selectedIndex = null,
                bodyStyle = bodyStyle,
                onBandClick = {},
                interactive = false,
                modifier = Modifier.width(112.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(formatResistance(spec.value), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    "±${formatPercent(spec.tolerancePercent)} % · " + stringResource(R.string.bands_n, spec.bandCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.history_remove))
                }
            }
        }
    }
}

@Composable
private fun EmptyHistory() {
    Column(
        Modifier.fillMaxWidth().padding(32.dp).padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(R.drawable.ic_history), null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.history_empty_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.history_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun relativeTime(time: Long): String {
    val now = System.currentTimeMillis()
    return if (now - time < DateUtils.MINUTE_IN_MILLIS) stringResource(R.string.history_just_now)
    else DateUtils.getRelativeTimeSpanString(time, now, DateUtils.MINUTE_IN_MILLIS).toString()
}
