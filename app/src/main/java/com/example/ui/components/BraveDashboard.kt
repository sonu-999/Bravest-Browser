package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.downloads.backend.DownloadEngineState
import com.example.downloads.util.ByteFormatter
import com.example.model.BraveStats
import com.example.model.SearchEngine
import com.example.model.TopSite
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

/**
 * Pure AMOLED Black AETHER Home Dashboard:
 * Zero telemetry, zero sponsored images, zero Rewards/Wallet/News/VPN/Leo bloat.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BraveDashboard(
    isPrivate: Boolean,
    stats: BraveStats,
    topSites: List<TopSite>,
    searchEngine: SearchEngine,
    downloadState: DownloadEngineState,
    onNavigate: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var searchInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Editorial Brand Masthead (AETHER Monument + Aside)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_bravest_logo),
                    contentDescription = "Bravest liquid glass emblem",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(AetherCorners.Medium)
                        .border(1.dp, AetherInk.BraveFlame.copy(alpha = 0.5f), AetherCorners.Medium)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isPrivate) "Private" else "Bravest",
                    style = AetherType.Monument
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isPrivate) "ephemeral session · zero traces" else "liquid glass privacy · pure browsing",
                    style = AetherType.Aside.copy(
                        color = if (isPrivate) AetherInk.PrivatePurple else AetherInk.Grey
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Search Capsule (AETHER SearchField styling)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(AetherCorners.Pill)
                .background(AetherInk.Charcoal)
                .border(1.dp, AetherInk.Edge, AetherCorners.Pill)
                .padding(horizontal = 18.dp)
        ) {
            Icon(
                imageVector = if (isPrivate) Icons.Default.VisibilityOff else Icons.Default.Search,
                contentDescription = "Search",
                tint = if (isPrivate) AetherInk.PrivatePurple else AetherInk.Grey,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            BasicTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                singleLine = true,
                textStyle = AetherType.Body.copy(color = AetherInk.White, fontSize = 14.sp),
                cursorBrush = SolidColor(AetherInk.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        if (searchInput.isNotBlank()) onNavigate(searchInput)
                    }
                ),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (searchInput.isEmpty()) {
                            Text(
                                text = "Search with ${searchEngine.name}, URL, or magnet",
                                style = AetherType.Meta.copy(color = AetherInk.Dim, fontSize = 13.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("dashboard_search_input")
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // On-Device Shields Telemetry (Strict Local Counters Only)
        AetherStatBar(
            stats = listOf(
                Triple("Blocked", "${stats.trackersBlocked}", AetherInk.White),
                Triple("Data Saved", stats.bandwidthFormatted, AetherInk.Teal),
                Triple("Time Saved", stats.timeFormatted, AetherInk.OffWhite)
            )
        )

        // Active Sonu-Merger Transfer Pill (if downloading or queued)
        val activeDl = downloadState.activeItem
        if (activeDl != null) {
            Spacer(modifier = Modifier.height(16.dp))
            val totalSpeed = downloadState.wifiSpeedMBps + downloadState.cellularSpeedMBps
            val pct = if (activeDl.totalBytes > 0L) {
                ((activeDl.downloadedBytes.toFloat() / activeDl.totalBytes) * 100f).toInt().coerceIn(0, 100)
            } else 0
            AetherCard(
                litRim = downloadState.isDownloading,
                padding = 14.dp,
                modifier = Modifier.clickable { onOpenDownloads() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = if (downloadState.isDownloading) AetherInk.BraveFlame else AetherInk.Grey,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = activeDl.fileName,
                                style = AetherType.TitleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (downloadState.isDownloading) {
                                    "${ByteFormatter.formatSpeedText(totalSpeed)} · $pct%"
                                } else {
                                    "Paused · $pct%"
                                },
                                style = AetherType.MonoMeta
                            )
                        }
                    }
                    Text(
                        text = "SONU-MERGER",
                        style = AetherType.Label.copy(fontSize = 9.sp, color = AetherInk.BraveFlame)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Favorites / Quick Launch Grid
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = "BOOKMARKS",
                style = AetherType.Label.copy(color = AetherInk.Dim)
            )
            Text(
                text = "ON-DEVICE",
                style = AetherType.MonoMeta.copy(fontSize = 10.sp, color = AetherInk.Dim)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            maxItemsInEachRow = 4,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            topSites.forEach { site ->
                TopSiteItem(
                    site = site,
                    onClick = { onNavigate(site.url) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun TopSiteItem(
    site: TopSite,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(AetherCorners.Medium)
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(AetherInk.Charcoal)
                .border(1.dp, AetherInk.Edge, CircleShape)
        ) {
            Text(
                text = site.iconLetter,
                style = AetherType.Title.copy(color = AetherInk.White)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = site.title,
            style = AetherType.Meta.copy(color = AetherInk.Grey, fontSize = 11.5.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
