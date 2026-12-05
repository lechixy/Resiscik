package com.lechixy.resiscik.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lechixy.resiscik.BuildConfig
import com.lechixy.resiscik.R
import com.lechixy.resiscik.data.releases.GitHubRelease
import com.lechixy.resiscik.data.releases.ReleaseConfig
import com.lechixy.resiscik.data.releases.ReleaseHistoryState
import com.lechixy.resiscik.data.releases.normalizeVersion
import com.lechixy.resiscik.ui.components.ColoredAppText
import com.lechixy.resiscik.ui.components.animatedCreatorCard
import com.lechixy.resiscik.ui.components.releaseDateLabel
import com.lechixy.resiscik.ui.components.settings.SettingCard
import java.time.Instant

/** About, update and changelog, laid out like Kick's about page. */
internal fun LazyListScope.aboutSection(
    state: ReleaseHistoryState,
    onRetry: () -> Unit,
    onSelect: (GitHubRelease) -> Unit,
) {
    item("about-header") { SectionTitle(stringResource(R.string.about)) }
    item("about-summary") { AboutSummary(state.latestPublicationTime) }
    state.update?.let { update ->
        item("about-update") {
            SettingCard(
                title = stringResource(R.string.release_update_available),
                description = "v${normalizeVersion(BuildConfig.VERSION_NAME)} → v${normalizeVersion(update.tagName)}",
                icon = R.drawable.ic_download,
                onClick = { onSelect(update) },
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
    item("releases-header") { SectionTitle(stringResource(R.string.settings_changelog), stringResource(R.string.settings_changelog_description)) }
    if (state.loading) item("releases-loading") {
        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
    if (state.failed) item("releases-error") {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(stringResource(R.string.changelog_failed), color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
    if (state.loaded && state.releases.isEmpty()) item("releases-empty") {
        Text(
            stringResource(R.string.changelog_empty),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
    items(state.releases, key = { "release:${it.tagName}" }) { release ->
        SettingCard(
            title = release.title,
            description = release.body.orEmpty().lineSequence().firstOrNull { it.isNotBlank() }
                ?.trim()?.trimStart('#', '*', ' ')?.take(160),
            onClick = { onSelect(release) },
            modifier = Modifier.padding(vertical = 2.dp),
        )
    }
    item("releases-github") {
        val uri = LocalUriHandler.current
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center) {
            FilledTonalButton(onClick = { runCatching { uri.openUri(ReleaseConfig.RELEASES_URL) } }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_github), null)
                    Text(stringResource(R.string.github_label))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, description: String? = null) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (description != null) {
            Text(description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AboutSummary(latestPublicationTime: Instant?) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(8.dp))
        ColoredAppText(fontSize = 32.sp)
        Spacer(Modifier.height(24.dp))
        // Version & GitHub
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .clickable { runCatching { uriHandler.openUri(ReleaseConfig.REPOSITORY_URL) } }
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME), color = MaterialTheme.colorScheme.onSecondaryContainer)
            latestPublicationTime?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.settings_updated, releaseDateLabel(it)),
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(stringResource(R.string.settings_github), color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(16.dp))
        // Made by
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .animatedCreatorCard()
                .clickable { Toast.makeText(context, "💖", Toast.LENGTH_SHORT).show() }
                .padding(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.settings_made_by), color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(2.dp))
            Text(stringResource(R.string.settings_for_you), color = MaterialTheme.colorScheme.primary)
        }
    }
}
