package com.meepleradar.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.meepleradar.data.model.SourceAdditionCount
import com.meepleradar.data.model.SyncChangeKind
import com.meepleradar.data.model.SyncChangedOffer
import com.meepleradar.data.model.SyncMode
import com.meepleradar.data.model.SyncReport
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.theme.MeepleRadarTheme
import com.meepleradar.ui.theme.Violet40
import com.meepleradar.ui.theme.Violet80
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MAX_VISIBLE_SYNC_CHANGES = 30

private data class SyncSourceFilterOption(
    val sourceId: String,
    val sourceName: String,
    val addedCount: Int = 0,
    val updatedCount: Int = 0,
)

internal fun filterSyncChangesBySource(
    items: List<SyncChangedOffer>,
    sourceId: String?,
): List<SyncChangedOffer> = if (sourceId == null) items else items.filter { it.sourceId == sourceId }

private fun buildSyncSourceFilterOptions(report: SyncReport): List<SyncSourceFilterOption> {
    val options = linkedMapOf<String, SyncSourceFilterOption>()
    report.addedBySource.forEach { entry ->
        options[entry.sourceId] = SyncSourceFilterOption(
            sourceId = entry.sourceId,
            sourceName = entry.sourceName,
            addedCount = entry.addedCount,
        )
    }
    report.addedItems.groupBy { it.sourceId }.forEach { (sourceId, items) ->
        val existing = options[sourceId]
        options[sourceId] = SyncSourceFilterOption(
            sourceId = sourceId,
            sourceName = existing?.sourceName ?: items.first().sourceName,
            addedCount = maxOf(existing?.addedCount ?: 0, items.size),
            updatedCount = existing?.updatedCount ?: 0,
        )
    }
    report.updatedItems.groupBy { it.sourceId }.forEach { (sourceId, items) ->
        val existing = options[sourceId]
        options[sourceId] = SyncSourceFilterOption(
            sourceId = sourceId,
            sourceName = existing?.sourceName ?: items.first().sourceName,
            addedCount = existing?.addedCount ?: 0,
            updatedCount = items.size,
        )
    }
    return options.values.toList()
}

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
    val bgColors = MaterialTheme.boardGameColors
    val animatedFraction by animateFloatAsState(
        targetValue = (progress.percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "SyncProgressFraction",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    bgColors.goldAccent.copy(alpha = 0.55f),
                ),
            ),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (bgColors.isDark) 0.42f else 0.55f),
                            bgColors.cardGradientBottom,
                        ),
                    ),
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "✦",
                        color = bgColors.goldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = progress.message,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = bgColors.goldContainer,
                    border = BorderStroke(0.75.dp, bgColors.goldAccent.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "${progress.percent}%",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = bgColors.goldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    bgColors.goldAccent,
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
fun SyncSummaryDialog(
    report: SyncReport,
    onDismiss: () -> Unit,
    onOpenItem: ((String) -> Unit)? = null,
    imageLookup: BoardGameImageLookup? = null,
) {
    val bgColors = MaterialTheme.boardGameColors
    val isOffline = report.syncMode == SyncMode.OFFLINE_FALLBACK
    val isInitial = report.syncMode == SyncMode.INITIAL
    val hasAdditions = report.totalAdded > 0
    val hasUpdates = report.updatedCount > 0 || report.updatedItems.isNotEmpty()
    val effectiveUpdatedCount = maxOf(report.updatedCount, report.updatedItems.size)
    val hasAnyChanges = hasAdditions || hasUpdates

    var selectedTab by remember(report) { mutableIntStateOf(0) }
    var selectedSourceId by remember(report) { mutableStateOf<String?>(null) }
    val sourceOptions = remember(report) { buildSyncSourceFilterOptions(report) }
    val filteredAddedItems = filterSyncChangesBySource(report.addedItems, selectedSourceId)
    val filteredUpdatedItems = filterSyncChangesBySource(report.updatedItems, selectedSourceId)
    val showSourceFilter = !isOffline && !isInitial && sourceOptions.isNotEmpty() &&
        (report.addedItems.isNotEmpty() || report.updatedItems.isNotEmpty())

    val goldAccent = bgColors.goldAccent
    val goldBg = bgColors.goldContainer
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error

    val titleText = when {
        isOffline -> "Connessione non riuscita"
        isInitial -> "Catalogo sincronizzato"
        hasAdditions -> "Radar aggiornato"
        hasUpdates -> "Offerte aggiornate"
        else -> "Tutto aggiornato"
    }

    val subtitleText = when (report.syncMode) {
        SyncMode.OFFLINE_FALLBACK -> "Modalità offline attiva"
        SyncMode.INCREMENTAL -> formatSubtitle("Sync incrementale", report.timestampMs)
        SyncMode.FULL -> formatSubtitle("Sync completo", report.timestampMs)
        SyncMode.INITIAL -> formatSubtitle("Prima sincronizzazione", report.timestampMs)
    }

    val ctaLabel = when {
        isOffline || !hasAnyChanges -> "Chiudi"
        else -> "Torna al catalogo"
    }

    BoardGameDialogShell(
        animationKey = report,
        onDismiss = onDismiss,
        isErrorTone = isOffline,
        medallionIcon = if (isOffline) Icons.Filled.Warning else MeepleVector,
        headerContent = {
            SyncSummaryHeaderContent(
                titleText = titleText,
                subtitleText = subtitleText,
                isOffline = isOffline,
                hasAnyChanges = hasAnyChanges,
                totalAdded = report.totalAdded,
                updatedCount = effectiveUpdatedCount,
                sourceCount = sourceOptions.size,
                isInitial = isInitial,
                goldAccent = goldAccent,
                goldBg = goldBg,
                errorColor = errorColor,
            )
        },
        bodyContent = { dismissAnimated ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SyncSummaryBodyContent(
                    report = report,
                    isOffline = isOffline,
                    isInitial = isInitial,
                    hasAdditions = hasAdditions,
                    hasUpdates = hasUpdates,
                    effectiveUpdatedCount = effectiveUpdatedCount,
                    showSourceFilter = showSourceFilter,
                    sourceOptions = sourceOptions,
                    selectedSourceId = selectedSourceId,
                    onSelectSource = { selectedSourceId = it },
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    filteredAddedItems = filteredAddedItems,
                    filteredUpdatedItems = filteredUpdatedItems,
                    goldAccent = goldAccent,
                    goldBg = goldBg,
                    errorColor = errorColor,
                    imageLookup = imageLookup,
                    onOpenItem = onOpenItem?.let { open ->
                        { itemKey -> dismissAnimated { open(itemKey) } }
                    },
                )
            }
        },
        footerContent = { dismissAnimated ->
            SyncSummaryCtaFooter(
                ctaLabel = ctaLabel,
                isOffline = isOffline,
                primaryColor = primaryColor,
                errorColor = errorColor,
                onClick = { dismissAnimated(null) },
            )
        },
    )
}

@Composable
private fun SyncSummaryCardContent(
    report: SyncReport,
    onDismiss: () -> Unit,
    onOpenItem: ((String) -> Unit)?,
    imageLookup: BoardGameImageLookup?,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    val isOffline = report.syncMode == SyncMode.OFFLINE_FALLBACK
    val isInitial = report.syncMode == SyncMode.INITIAL
    val hasAdditions = report.totalAdded > 0
    val hasUpdates = report.updatedCount > 0 || report.updatedItems.isNotEmpty()
    val effectiveUpdatedCount = maxOf(report.updatedCount, report.updatedItems.size)
    val hasAnyChanges = hasAdditions || hasUpdates

    var selectedTab by remember(report) { mutableIntStateOf(0) }
    var selectedSourceId by remember(report) { mutableStateOf<String?>(null) }
    val sourceOptions = remember(report) { buildSyncSourceFilterOptions(report) }
    val filteredAddedItems = filterSyncChangesBySource(report.addedItems, selectedSourceId)
    val filteredUpdatedItems = filterSyncChangesBySource(report.updatedItems, selectedSourceId)
    val showSourceFilter = !isOffline && !isInitial && sourceOptions.isNotEmpty() &&
        (report.addedItems.isNotEmpty() || report.updatedItems.isNotEmpty())

    val goldAccent = bgColors.goldAccent
    val goldBg = bgColors.goldContainer
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error

    val titleText = when {
        isOffline -> "Connessione non riuscita"
        isInitial -> "Catalogo sincronizzato"
        hasAdditions -> "Radar aggiornato"
        hasUpdates -> "Offerte aggiornate"
        else -> "Tutto aggiornato"
    }

    val subtitleText = when (report.syncMode) {
        SyncMode.OFFLINE_FALLBACK -> "Modalità offline attiva"
        SyncMode.INCREMENTAL -> formatSubtitle("Sync incrementale", report.timestampMs)
        SyncMode.FULL -> formatSubtitle("Sync completo", report.timestampMs)
        SyncMode.INITIAL -> formatSubtitle("Prima sincronizzazione", report.timestampMs)
    }

    val ctaLabel = when {
        isOffline || !hasAnyChanges -> "Chiudi"
        else -> "Torna al catalogo"
    }

    BoardGameDialogSurface(
        isErrorTone = isOffline,
        medallionIcon = if (isOffline) Icons.Filled.Warning else MeepleVector,
        showCloseButton = true,
        maxHeight = 620.dp,
        onCloseClick = onDismiss,
        modifier = modifier,
        headerContent = {
            SyncSummaryHeaderContent(
                titleText = titleText,
                subtitleText = subtitleText,
                isOffline = isOffline,
                hasAnyChanges = hasAnyChanges,
                totalAdded = report.totalAdded,
                updatedCount = effectiveUpdatedCount,
                sourceCount = sourceOptions.size,
                isInitial = isInitial,
                goldAccent = goldAccent,
                goldBg = goldBg,
                errorColor = errorColor,
            )
        },
        bodyContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SyncSummaryBodyContent(
                    report = report,
                    isOffline = isOffline,
                    isInitial = isInitial,
                    hasAdditions = hasAdditions,
                    hasUpdates = hasUpdates,
                    effectiveUpdatedCount = effectiveUpdatedCount,
                    showSourceFilter = showSourceFilter,
                    sourceOptions = sourceOptions,
                    selectedSourceId = selectedSourceId,
                    onSelectSource = { selectedSourceId = it },
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    filteredAddedItems = filteredAddedItems,
                    filteredUpdatedItems = filteredUpdatedItems,
                    goldAccent = goldAccent,
                    goldBg = goldBg,
                    errorColor = errorColor,
                    imageLookup = imageLookup,
                    onOpenItem = onOpenItem,
                )
            }
        },
        footerContent = {
            SyncSummaryCtaFooter(
                ctaLabel = ctaLabel,
                isOffline = isOffline,
                primaryColor = primaryColor,
                errorColor = errorColor,
                onClick = onDismiss,
            )
        },
    )
}

@Composable
private fun SyncSummaryHeaderContent(
    titleText: String,
    subtitleText: String,
    isOffline: Boolean,
    hasAnyChanges: Boolean,
    totalAdded: Int,
    updatedCount: Int,
    sourceCount: Int,
    isInitial: Boolean,
    goldAccent: Color,
    goldBg: Color,
    errorColor: Color,
) {
    Text(
        text = titleText,
        style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
    Text(
        text = subtitleText,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(4.dp))

    BoardGameOrnamentDivider(
        accentColor = if (isOffline) errorColor else goldAccent,
    )

    if (!isOffline && hasAnyChanges) {
        Spacer(modifier = Modifier.height(4.dp))
        SyncTokenSummaryRow(
            totalAdded = totalAdded,
            updatedCount = updatedCount,
            sourceCount = sourceCount,
            isInitial = isInitial,
            goldAccent = goldAccent,
            goldBg = goldBg,
        )
    }
}

@Composable
private fun SyncSummaryCtaFooter(
    ctaLabel: String,
    isOffline: Boolean,
    primaryColor: Color,
    errorColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
    ) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isOffline) errorColor else primaryColor,
                contentColor = if (isOffline) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = ctaLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                ),
            )
        }
    }
}

@Composable
private fun SyncSummaryBodyContent(
    report: SyncReport,
    isOffline: Boolean,
    isInitial: Boolean,
    hasAdditions: Boolean,
    hasUpdates: Boolean,
    effectiveUpdatedCount: Int,
    showSourceFilter: Boolean,
    sourceOptions: List<SyncSourceFilterOption>,
    selectedSourceId: String?,
    onSelectSource: (String?) -> Unit,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    filteredAddedItems: List<SyncChangedOffer>,
    filteredUpdatedItems: List<SyncChangedOffer>,
    goldAccent: Color,
    goldBg: Color,
    errorColor: Color,
    imageLookup: BoardGameImageLookup?,
    onOpenItem: ((String) -> Unit)?,
) {
    val itemClickHandler = onOpenItem

    if (showSourceFilter) {
        SourceChipsStrip(
            options = sourceOptions,
            selectedSourceId = selectedSourceId,
            onSelectSource = onSelectSource,
            goldAccent = goldAccent,
            goldBg = goldBg,
        )
    }

    when {
        isOffline -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                border = BorderStroke(
                    1.dp,
                    errorColor.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Impossibile scaricare gli aggiornamenti da Supabase. Sono stati mantenuti i dati locali salvati sul dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        hasAdditions -> {
            if (isInitial) {
                if (report.addedBySource.isNotEmpty()) {
                    InitialSourcesSection(
                        addedBySource = report.addedBySource,
                    )
                }
            } else {
                val hasAddedDetail = report.addedItems.isNotEmpty()
                val hasUpdatedDetail = report.updatedItems.isNotEmpty()
                when {
                    hasAddedDetail && hasUpdatedDetail -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SyncTabPill(
                                label = "Nuovi (${filteredAddedItems.size})",
                                selected = selectedTab == 0,
                                onClick = { onSelectTab(0) },
                                modifier = Modifier.weight(1f),
                            )
                            SyncTabPill(
                                label = "Aggiornati (${filteredUpdatedItems.size})",
                                selected = selectedTab == 1,
                                onClick = { onSelectTab(1) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val dir = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { (it * 0.14f * dir).toInt() } +
                                    fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { (-it * 0.14f * dir).toInt() } +
                                        fadeOut(tween(140)))
                            },
                            label = "SyncSummaryTabContent",
                        ) { activeTab ->
                            val activeItems = if (activeTab == 0) {
                                filteredAddedItems
                            } else {
                                filteredUpdatedItems
                            }
                            if (activeItems.isEmpty()) {
                                SyncSourceEmptyState()
                            } else {
                                SyncChangedOffersList(
                                    items = activeItems,
                                    imageLookup = imageLookup,
                                    onItemClick = itemClickHandler,
                                )
                            }
                        }
                    }
                    hasAddedDetail -> {
                        SectionHeading("GIOCHI AGGIUNTI (${filteredAddedItems.size})")
                        if (filteredAddedItems.isEmpty()) {
                            SyncSourceEmptyState()
                        } else {
                            SyncChangedOffersList(
                                items = filteredAddedItems,
                                imageLookup = imageLookup,
                                onItemClick = itemClickHandler,
                            )
                        }
                    }
                    hasUpdatedDetail -> {
                        SectionHeading("OFFERTE AGGIORNATE (${filteredUpdatedItems.size})")
                        if (filteredUpdatedItems.isEmpty()) {
                            SyncSourceEmptyState()
                        } else {
                            SyncChangedOffersList(
                                items = filteredUpdatedItems,
                                imageLookup = imageLookup,
                                onItemClick = itemClickHandler,
                            )
                        }
                    }
                }
            }
        }

        hasUpdates -> {
            if (report.updatedItems.isNotEmpty()) {
                SectionHeading("COSA È CAMBIATO (${filteredUpdatedItems.size})")
                if (filteredUpdatedItems.isEmpty()) {
                    SyncSourceEmptyState()
                } else {
                    SyncChangedOffersList(
                        items = filteredUpdatedItems,
                        imageLookup = imageLookup,
                        onItemClick = itemClickHandler,
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formatUpdatedCountLabel(effectiveUpdatedCount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        else -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Nessuna nuova offerta o variazione su Supabase rispetto all'ultimo controllo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                )
            }
        }
    }
}

@Composable
private fun SyncTokenSummaryRow(
    totalAdded: Int,
    updatedCount: Int,
    sourceCount: Int,
    isInitial: Boolean,
    goldAccent: Color,
    goldBg: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (totalAdded > 0) {
            val label = when {
                isInitial && totalAdded == 1 -> "1 Offerta"
                isInitial -> "$totalAdded Offerte"
                totalAdded == 1 -> "+1 Nuovo"
                else -> "+$totalAdded Nuovi"
            }
            GameTokenPill(
                text = label,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            )
        }
        if (updatedCount > 0) {
            val label = if (updatedCount == 1) "1 Aggiornata" else "$updatedCount Aggiornate"
            GameTokenPill(
                text = label,
                containerColor = goldBg,
                contentColor = goldAccent,
                borderColor = goldAccent.copy(alpha = 0.45f),
            )
        }
        if (sourceCount > 0) {
            val label = if (sourceCount == 1) "1 Fonte" else "$sourceCount Fonti"
            GameTokenPill(
                text = label,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
private fun GameTokenPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun SourceChipsStrip(
    options: List<SyncSourceFilterOption>,
    selectedSourceId: String?,
    onSelectSource: (String?) -> Unit,
    goldAccent: Color,
    goldBg: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionHeading("FILTRA PER FONTE")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val allShape = RoundedCornerShape(12.dp)
            Surface(
                shape = allShape,
                color = if (selectedSourceId == null) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    1.dp,
                    if (selectedSourceId == null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
                    },
                ),
                modifier = Modifier
                    .clip(allShape)
                    .clickable { onSelectSource(null) },
            ) {
                Text(
                    text = "Tutte",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedSourceId == null) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }

            options.forEach { option ->
                val isSelected = selectedSourceId == option.sourceId
                val shape = RoundedCornerShape(12.dp)
                Surface(
                    shape = shape,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
                        },
                    ),
                    modifier = Modifier
                        .clip(shape)
                        .clickable { onSelectSource(option.sourceId) },
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = option.sourceName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                        )
                        if (option.addedCount > 0) {
                            SourceCountBadge(
                                text = "+${option.addedCount}",
                                containerColor = goldBg,
                                contentColor = goldAccent,
                            )
                        }
                        if (option.updatedCount > 0) {
                            SourceCountBadge(
                                text = "${option.updatedCount} mod.",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceCountBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun SyncSourceEmptyState() {
    Text(
        text = "Nessuna modifica per questa fonte in questa sezione.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    )
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
        ),
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun InitialSourcesSection(
    addedBySource: List<SourceAdditionCount>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionHeading("OFFERTE PER FONTE")
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                addedBySource.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = entry.sourceName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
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
                                text = "${entry.addedCount}",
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
        shape = RoundedCornerShape(12.dp),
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
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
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
    imageLookup: BoardGameImageLookup?,
    onItemClick: ((String) -> Unit)?,
) {
    val visibleItems = items.take(MAX_VISIBLE_SYNC_CHANGES)
    val hiddenCount = (items.size - visibleItems.size).coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        visibleItems.forEach { entry ->
            SyncChangedOfferCard(
                entry = entry,
                imageLookup = imageLookup,
                onClick = onItemClick?.let { open -> { open(entry.itemKey) } },
            )
        }

        if (hiddenCount > 0) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (hiddenCount == 1) {
                        "+ 1 altra modifica"
                    } else {
                        "+ altre $hiddenCount modifiche"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        if (onItemClick != null) {
            Text(
                text = "Tocca una carta per aprire la scheda del gioco",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SyncChangedOfferCard(
    entry: SyncChangedOffer,
    imageLookup: BoardGameImageLookup?,
    onClick: (() -> Unit)?,
) {
    val accentColor = changeKindColor(entry.changeKind)
    val cardShape = RoundedCornerShape(14.dp)

    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SyncOfferThumbnail(
                entry = entry,
                imageLookup = imageLookup,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.sourceName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = entry.changeSummary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Apri scheda gioco",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun SyncOfferThumbnail(
    entry: SyncChangedOffer,
    imageLookup: BoardGameImageLookup?,
) {
    val thumbShape = RoundedCornerShape(10.dp)
    val thumbModifier = Modifier
        .size(50.dp)
        .clip(thumbShape)
        .border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
            shape = thumbShape,
        )

    when {
        imageLookup != null -> {
            GameCover(
                imageUrl = entry.imageUrl,
                title = entry.title,
                bggId = entry.bggId,
                imageLookup = imageLookup,
                modifier = thumbModifier,
            )
        }
        !entry.imageUrl.isNullOrBlank() -> {
            AsyncImage(
                model = entry.imageUrl,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = thumbModifier.background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
        else -> {
            Box(
                modifier = thumbModifier.background(
                    Brush.verticalGradient(
                        listOf(
                            Violet80.copy(alpha = 0.28f),
                            Violet40.copy(alpha = 0.32f),
                        ),
                    ),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MeepleVector,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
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

@Preview(name = "Sync Summary Card — Light", showBackground = true, widthDp = 400)
@Preview(
    name = "Sync Summary Card — Dark",
    showBackground = true,
    widthDp = 400,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SyncSummaryWithAdditionsPreview() {
    MeepleRadarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            SyncSummaryCardContent(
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
                imageLookup = null,
            )
        }
    }
}

@Preview(name = "Sync Summary Updates Only — Dark", showBackground = true, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SyncSummaryUpdatesOnlyPreview() {
    MeepleRadarTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            SyncSummaryCardContent(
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
                imageLookup = null,
            )
        }
    }
}
