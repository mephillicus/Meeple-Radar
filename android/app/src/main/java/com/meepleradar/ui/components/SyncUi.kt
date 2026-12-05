package com.meepleradar.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.meepleradar.data.model.SourceAdditionCount
import com.meepleradar.data.model.SyncChangeKind
import com.meepleradar.data.model.SyncChangedOffer
import com.meepleradar.data.model.SyncMode
import com.meepleradar.data.model.SyncReport
import com.meepleradar.ui.theme.MeepleRadarTheme
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MAX_VISIBLE_SYNC_CHANGES = 30

sealed interface SyncProgressState {
    object Idle : SyncProgressState
    data class Progress(val percent: Int, val message: String) : SyncProgressState
    object Finished : SyncProgressState
}

@Composable
fun SyncProgressCard(
    progress: SyncProgressState.Progress,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = progress.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = "${progress.percent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (progress.percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
            )
        }
    }
}

@Composable
fun SyncSummaryDialog(
    report: SyncReport,
    onDismiss: () -> Unit,
    onOpenItem: ((String) -> Unit)? = null,
) {
    val isOffline = report.syncMode == SyncMode.OFFLINE_FALLBACK
    val isInitial = report.syncMode == SyncMode.INITIAL
    val hasAdditions = report.totalAdded > 0
    val hasUpdates = report.updatedCount > 0 || report.updatedItems.isNotEmpty()
    val effectiveUpdatedCount = maxOf(report.updatedCount, report.updatedItems.size)

    var selectedTab by remember(report) { mutableIntStateOf(0) }

    val titleText = when {
        isOffline -> "Connessione a Supabase non riuscita"
        isInitial -> "Catalogo sincronizzato"
        hasAdditions -> "Aggiornamento completato"
        hasUpdates -> "Offerte aggiornate"
        else -> "Database già aggiornato"
    }

    val subtitleText = when (report.syncMode) {
        SyncMode.OFFLINE_FALLBACK -> null
        SyncMode.INCREMENTAL -> formatSubtitle("Sync incrementale", report.timestampMs)
        SyncMode.FULL -> formatSubtitle("Sync completo", report.timestampMs)
        SyncMode.INITIAL -> formatSubtitle("Prima sincronizzazione", report.timestampMs)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isOffline) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isOffline) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isOffline) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (subtitleText != null) {
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    isOffline -> {
                        Text(
                            text = "Impossibile scaricare gli aggiornamenti da Supabase. Sono stati mantenuti i dati locali salvati sul dispositivo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    hasAdditions -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = if (isInitial) {
                                        if (report.totalAdded == 1) {
                                            "1 offerta caricata"
                                        } else {
                                            "${report.totalAdded} offerte caricate"
                                        }
                                    } else {
                                        if (report.totalAdded == 1) {
                                            "+1 nuova aggiunta"
                                        } else {
                                            "+${report.totalAdded} nuove aggiunte"
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                if (effectiveUpdatedCount > 0) {
                                    Text(
                                        text = formatUpdatedCountLabel(effectiveUpdatedCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }

                        if (report.addedBySource.isNotEmpty()) {
                            SourceAdditionsSection(
                                title = if (isInitial) "OFFERTE PER FONTE" else "AGGIUNTE PER FONTE",
                                addedBySource = report.addedBySource,
                                isInitial = isInitial,
                            )
                        }

                        if (!isInitial) {
                            val hasAddedDetail = report.addedItems.isNotEmpty()
                            val hasUpdatedDetail = report.updatedItems.isNotEmpty()
                            when {
                                hasAddedDetail && hasUpdatedDetail -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        SyncTabPill(
                                            label = "Nuove (${report.addedItems.size})",
                                            selected = selectedTab == 0,
                                            onClick = { selectedTab = 0 },
                                            modifier = Modifier.weight(1f),
                                        )
                                        SyncTabPill(
                                            label = "Aggiornate (${report.updatedItems.size})",
                                            selected = selectedTab == 1,
                                            onClick = { selectedTab = 1 },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    SyncChangedOffersList(
                                        items = if (selectedTab == 0) report.addedItems else report.updatedItems,
                                        onItemClick = onOpenItem?.let { open ->
                                            { itemKey ->
                                                onDismiss()
                                                open(itemKey)
                                            }
                                        },
                                    )
                                }
                                hasAddedDetail -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "GIOCHI AGGIUNTI (${report.addedItems.size})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        SyncChangedOffersList(
                                            items = report.addedItems,
                                            onItemClick = onOpenItem?.let { open ->
                                                { itemKey ->
                                                    onDismiss()
                                                    open(itemKey)
                                                }
                                            },
                                        )
                                    }
                                }
                                hasUpdatedDetail -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "OFFERTE AGGIORNATE (${report.updatedItems.size})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        SyncChangedOffersList(
                                            items = report.updatedItems,
                                            onItemClick = onOpenItem?.let { open ->
                                                { itemKey ->
                                                    onDismiss()
                                                    open(itemKey)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    hasUpdates -> {
                        Text(
                            text = if (effectiveUpdatedCount == 1) {
                                "Nessuna nuova aggiunta, ma 1 offerta esistente è stata aggiornata."
                            } else {
                                "Nessuna nuova aggiunta, ma $effectiveUpdatedCount offerte esistenti sono state aggiornate."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (report.updatedItems.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "OFFERTE AGGIORNATE (${report.updatedItems.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                SyncChangedOffersList(
                                    items = report.updatedItems,
                                    onItemClick = onOpenItem?.let { open ->
                                        { itemKey ->
                                            onDismiss()
                                            open(itemKey)
                                        }
                                    },
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = formatUpdatedCountLabel(effectiveUpdatedCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Nessuna nuova voce o modifica su Supabase rispetto all'ultimo controllo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi")
            }
        },
    )
}

@Composable
private fun SourceAdditionsSection(
    title: String,
    addedBySource: List<SourceAdditionCount>,
    isInitial: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                addedBySource.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = entry.sourceName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = if (isInitial) "${entry.addedCount}" else "+${entry.addedCount}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (index < addedBySource.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = modifier
            .height(34.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SyncChangedOffersList(
    items: List<SyncChangedOffer>,
    onItemClick: ((String) -> Unit)?,
) {
    val visibleItems = items.take(MAX_VISIBLE_SYNC_CHANGES)
    val hiddenCount = (items.size - visibleItems.size).coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                visibleItems.forEachIndexed { index, entry ->
                    val rowModifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (onItemClick != null) {
                                Modifier.clickable { onItemClick(entry.itemKey) }
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp)

                    Row(
                        modifier = rowModifier,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = if (onItemClick != null) 6.dp else 0.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${entry.sourceName} • ${entry.changeSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = changeKindColor(entry.changeKind),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (onItemClick != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Apri dettaglio",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    if (index < visibleItems.lastIndex || hiddenCount > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )
                    }
                }

                if (hiddenCount > 0) {
                    Text(
                        text = if (hiddenCount == 1) {
                            "+ 1 altra modifica"
                        } else {
                            "+ altre $hiddenCount modifiche"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        if (onItemClick != null) {
            Text(
                text = "Tocca un gioco per aprire il dettaglio",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun changeKindColor(kind: SyncChangeKind): Color = when (kind) {
    SyncChangeKind.PRICE_DROP -> MaterialTheme.colorScheme.tertiary
    SyncChangeKind.PRICE_INCREASE -> MaterialTheme.colorScheme.secondary
    SyncChangeKind.AVAILABILITY, SyncChangeKind.DATE, SyncChangeKind.ADDED -> MaterialTheme.colorScheme.primary
    SyncChangeKind.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun formatUpdatedCountLabel(updatedCount: Int): String =
    if (updatedCount == 1) {
        "1 offerta esistente aggiornata"
    } else {
        "$updatedCount offerte esistenti aggiornate"
    }

private fun formatSubtitle(modeLabel: String, timestampMs: Long): String {
    val formattedTime = formatSyncTime(timestampMs)
    return if (formattedTime != null) "$modeLabel • $formattedTime" else modeLabel
}

private fun formatSyncTime(timestampMs: Long): String? {
    if (timestampMs <= 0L) return null
    return runCatching {
        val localDateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(timestampMs),
            ZoneId.systemDefault(),
        )
        DateTimeFormatter.ofPattern("HH:mm", Locale.ITALIAN).format(localDateTime)
    }.getOrNull()
}

@Preview(name = "Sync Summary With Additions — Light", showBackground = true)
@Preview(
    name = "Sync Summary With Additions — Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SyncSummaryWithAdditionsPreview() {
    MeepleRadarTheme {
        SyncSummaryDialog(
            report = SyncReport(
                totalAdded = 3,
                addedBySource = listOf(
                    SourceAdditionCount("dungeondice", "DungeonDice", 2),
                    SourceAdditionCount("magicmerchant", "MagicMerchant", 1),
                ),
                updatedCount = 2,
                syncMode = SyncMode.INCREMENTAL,
                timestampMs = 1_776_672_000_000L,
                addedItems = listOf(
                    SyncChangedOffer(
                        itemKey = "game:10",
                        title = "Heat: Tunnel Vision",
                        sourceId = "dungeondice",
                        sourceName = "DungeonDice",
                        changeSummary = "34,90 € • In preordine",
                        changeKind = SyncChangeKind.ADDED,
                    ),
                    SyncChangedOffer(
                        itemKey = "game:11",
                        title = "Wyrmspan",
                        sourceId = "dungeondice",
                        sourceName = "DungeonDice",
                        changeSummary = "59,90 € • Disponibile",
                        changeKind = SyncChangeKind.ADDED,
                    ),
                ),
                updatedItems = listOf(
                    SyncChangedOffer(
                        itemKey = "game:12",
                        title = "Brass: Birmingham",
                        sourceId = "dungeondice",
                        sourceName = "DungeonDice",
                        changeSummary = "64,90 € → 54,90 €",
                        changeKind = SyncChangeKind.PRICE_DROP,
                    ),
                ),
            ),
            onDismiss = {},
            onOpenItem = {},
        )
    }
}

@Preview(name = "Sync Summary Updates Only — Light", showBackground = true)
@Composable
private fun SyncSummaryUpdatesOnlyPreview() {
    MeepleRadarTheme {
        SyncSummaryDialog(
            report = SyncReport(
                totalAdded = 0,
                addedBySource = emptyList(),
                updatedCount = 2,
                syncMode = SyncMode.INCREMENTAL,
                timestampMs = 1_776_672_000_000L,
                updatedItems = listOf(
                    SyncChangedOffer(
                        itemKey = "game:12",
                        title = "Brass: Birmingham",
                        sourceId = "dungeondice",
                        sourceName = "DungeonDice",
                        changeSummary = "64,90 € → 54,90 €",
                        changeKind = SyncChangeKind.PRICE_DROP,
                    ),
                    SyncChangedOffer(
                        itemKey = "game:13",
                        title = "Dune: Imperium - Rivolta",
                        sourceId = "magicmerchant",
                        sourceName = "MagicMerchant",
                        changeSummary = "Non disponibile → Disponibile",
                        changeKind = SyncChangeKind.AVAILABILITY,
                    ),
                ),
            ),
            onDismiss = {},
            onOpenItem = {},
        )
    }
}
