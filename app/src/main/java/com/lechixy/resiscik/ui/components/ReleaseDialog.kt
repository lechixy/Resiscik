package com.lechixy.resiscik.ui.components

import android.net.Uri
import android.icu.text.RelativeDateTimeFormatter
import android.icu.util.ULocale
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.widget.TextView
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lechixy.resiscik.BuildConfig
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.releases.ReleaseConfig
import com.lechixy.resiscik.data.releases.ReleaseDialogMode
import com.lechixy.resiscik.data.releases.ReleaseDialogRequest
import com.lechixy.resiscik.data.releases.normalizeVersion
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.linkify.LinkifyPlugin
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.util.Locale
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Only https links from release notes are opened. */
internal fun httpsLink(url: String): String? =
    runCatching { Uri.parse(url) }.getOrNull()?.takeIf { it.scheme.equals("https", ignoreCase = true) && !it.host.isNullOrBlank() }
        ?.toString()

/** "What's new" after an update, or "Update available" when GitHub has a newer release. Same as Kick. */
@Composable
fun ReleaseDialog(request: ReleaseDialogRequest, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val release = request.release
    val update = request.mode == ReleaseDialogMode.UpdateAvailable
    fun open(url: String) {
        httpsLink(url)?.let { runCatching { uriHandler.openUri(it) } }
    }

    val date = release.publicationTime?.let { releaseDateLabel(it) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(if (update) R.drawable.ic_download else R.drawable.ic_wand_stars), null) },
        title = { Text(release.title, maxLines = 3) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    date?.let { label ->
                        Surface(shape = AssistChipDefaults.shape, border = AssistChipDefaults.assistChipBorder(enabled = true)) {
                            Row(
                                modifier = Modifier.height(AssistChipDefaults.Height).padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(painterResource(R.drawable.ic_calendar), null, Modifier.size(AssistChipDefaults.IconSize))
                                Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(stringResource(if (update) R.string.release_update_available else R.string.release_whats_new), maxLines = 1)
                        },
                        leadingIcon = {
                            Icon(painterResource(R.drawable.ic_wand_stars), null, Modifier.size(AssistChipDefaults.IconSize))
                        },
                    )
                    if (update) {
                        SuggestionChip(onClick = {}, label = {
                            Text("v${normalizeVersion(BuildConfig.VERSION_NAME)} → v${normalizeVersion(release.tagName)}", maxLines = 1)
                        })
                    }
                    AssistChip(
                        onClick = { open(release.htmlUrl) },
                        label = { Text(stringResource(R.string.github_label), maxLines = 1) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_github), null, Modifier.size(AssistChipDefaults.IconSize)) },
                    )
                }

                val body = release.body?.takeIf { it.isNotBlank() } ?: stringResource(R.string.release_no_notes)
                val foreground = MaterialTheme.colorScheme.onSurface.toArgb()
                val accent = MaterialTheme.colorScheme.primary.toArgb()
                val markwon = remember(context, uriHandler) {
                    Markwon.builder(context)
                        .usePlugin(LinkifyPlugin.create(Linkify.WEB_URLS))
                        .usePlugin(object : AbstractMarkwonPlugin() {
                            override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                                builder.linkResolver { _, link -> httpsLink(link)?.let { runCatching { uriHandler.openUri(it) } } }
                            }
                        })
                        .build()
                }
                val notes = remember(markwon, body) { markwon.toMarkdown(body) }
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = {
                        TextView(it).apply {
                            textSize = 14f
                            setLineSpacing(0f, 1.15f)
                            setHorizontallyScrolling(false)
                            movementMethod = LinkMovementMethod.getInstance()
                        }
                    },
                    update = {
                        it.setTextColor(foreground)
                        it.setLinkTextColor(accent)
                        markwon.setParsedMarkdown(it, notes)
                    },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (update) open(ReleaseConfig.STORE_URL.ifBlank { release.htmlUrl })
                onDismiss()
            }) { Text(stringResource(if (update) R.string.release_update else android.R.string.ok)) }
        },
        dismissButton = {
            if (update) TextButton(onClick = onDismiss) { Text(stringResource(R.string.release_later)) }
        },
    )
}

/** "5 Dec 2026, 14:30 (2 days ago)", refreshed every minute. */
@Composable
fun releaseDateLabel(publicationTime: Instant): String {
    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val date = remember(publicationTime, locale, zone) {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale).withZone(zone).format(publicationTime)
    }
    val relativeTime by produceState(relative(publicationTime, locale), publicationTime, locale) {
        while (true) {
            value = relative(publicationTime, locale)
            delay(60_000)
        }
    }
    return stringResource(R.string.release_publication_date, date, relativeTime)
}

/** "3 minutes ago", "12 days ago", "2 months ago" in the app language, like Kick's relative times. */
private fun relative(time: Instant, locale: Locale): String {
    val minutes = Duration.between(time, Instant.now()).toMinutes().coerceAtLeast(0)
    val formatter = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale))
    val (amount, unit) = when {
        minutes < 1 -> return formatter.format(RelativeDateTimeFormatter.Direction.PLAIN, RelativeDateTimeFormatter.AbsoluteUnit.NOW)
        minutes < 60 -> minutes to RelativeDateTimeFormatter.RelativeUnit.MINUTES
        minutes < 60 * 24 -> minutes / 60 to RelativeDateTimeFormatter.RelativeUnit.HOURS
        minutes < 60 * 24 * 7 -> minutes / (60 * 24) to RelativeDateTimeFormatter.RelativeUnit.DAYS
        minutes < 60 * 24 * 30 -> minutes / (60 * 24 * 7) to RelativeDateTimeFormatter.RelativeUnit.WEEKS
        minutes < 60 * 24 * 365 -> minutes / (60 * 24 * 30) to RelativeDateTimeFormatter.RelativeUnit.MONTHS
        else -> minutes / (60 * 24 * 365) to RelativeDateTimeFormatter.RelativeUnit.YEARS
    }
    return formatter.format(amount.toDouble(), RelativeDateTimeFormatter.Direction.LAST, unit)
}
