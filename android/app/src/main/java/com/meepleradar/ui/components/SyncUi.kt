package com.meepleradar.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.meepleradar.data.model.SourceAdditionCount
import com.meepleradar.data.model.SyncChangeKind
import com.meepleradar.data.model.SyncChangedOffer
import com.meepleradar.data.model.SyncMode
import com.meepleradar.data.model.SyncReport
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.theme.BggGoldBackground
import com.meepleradar.ui.theme.BggGoldDarkBackground
import com.meepleradar.ui.theme.BggGoldDarkText
import com.meepleradar.ui.theme.BggGoldText
import com.meepleradar.ui.theme.MeepleRadarTheme
import com.meepleradar.ui.theme.Violet40
import com.meepleradar.ui.theme.Violet80
import com.meepleradar.ui.theme.VioletContainerDark
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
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
    imageLookup: BoardGameImageLookup? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val cardProgress = remember(report) { Animatable(0f) }
    val medallionScale = remember(report) { Animatable(0.55f) }
    var isDismissing by remember(report) { mutableStateOf(false) }

    LaunchedEffect(report) {
        launch {
            cardProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.76f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        launch {
            delay(75.milliseconds)
            medallionScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    fun dismissAnimated(afterDismiss: (() -> Unit)? = null) {
        if (isDismissing) return
        isDismissing = true
        coroutineScope.launch {
            launch {
                medallionScale.animateTo(
                    targetValue = 0.78f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                )
            }
            cardProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            )
            onDismiss()
            afterDismiss?.invoke()
        }
    }

    Dialog(
        onDismissRequest = { dismissAnimated() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        SyncSummaryCardContent(
            report = report,
            onDismiss = { dismissAnimated() },
            onOpenItem = onOpenItem?.let { open ->
                { itemKey -> dismissAnimated { open(itemKey) } }
            },
            imageLookup = imageLookup,
            enterProgress = cardProgress.value,
            medallionScale = medallionScale.value,
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 460.dp),
        )
    }
}

@Composable
private fun SyncSummaryCardContent(
    report: SyncReport,
    onDismiss: () -> Unit,
    onOpenItem: ((String) -> Unit)?,
    imageLookup: BoardGameImageLookup?,
    modifier: Modifier = Modifier,
    enterProgress: Float = 1f,
    medallionScale: Float = 1f,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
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

    val goldAccent = if (isDark) BggGoldDarkText else BggGoldText
    val goldBg = if (isDark) BggGoldDarkBackground else BggGoldBackground
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error

    val frameBorderBrush = if (isOffline) {
        Brush.linearGradient(
            listOf(
                errorColor.copy(alpha = 0.75f),
                errorColor.copy(alpha = 0.35f),
                errorColor.copy(alpha = 0.75f),
            ),
        )
    } else {
        Brush.linearGradient(
            listOf(
                goldAccent.copy(alpha = if (isDark) 0.85f else 0.75f),
                primaryColor.copy(alpha = if (isDark) 0.9f else 0.7f),
                goldAccent.copy(alpha = if (isDark) 0.75f else 0.65f),
            ),
        )
    }

    val topGlowColor = if (isOffline) {
        errorColor.copy(alpha = if (isDark) 0.22f else 0.12f)
    } else {
        primaryColor.copy(alpha = if (isDark) 0.22f else 0.11f)
    }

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

    Box(
        modifier = modifier.graphicsLayer {
            val clamped = enterProgress.coerceIn(0f, 1f)
            val cardScale = 0.88f + 0.12f * enterProgress
            alpha = clamped
            scaleX = cardScale
            scaleY = cardScale
            translationY = (1f - enterProgress) * 56.dp.toPx()
            rotationX = (1f - clamped) * 12f
            cameraDistance = 14f * density
        },
        contentAlignment = Alignment.TopCenter,
    ) {
        // Corpo principale della carta da gioco (inizia sotto metà gettone)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
            border = BorderStroke(1.5.dp, frameBorderBrush),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Bagliore morbido in cima per dare profondità da carta da tavolo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    topGlowColor,
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )

                // Pulsante chiusura discreto in alto a destra
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 12.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Chiudi",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 620.dp),
                ) {
                    // Header fisso della carta
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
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

                        GameCardOrnamentDivider(
                            accentColor = if (isOffline) errorColor else goldAccent,
                        )

                        if (!isOffline && hasAnyChanges) {
                            Spacer(modifier = Modifier.height(4.dp))
                            SyncTokenSummaryRow(
                                totalAdded = report.totalAdded,
                                updatedCount = effectiveUpdatedCount,
                                sourceCount = sourceOptions.size,
                                isInitial = isInitial,
                                goldAccent = goldAccent,
                                goldBg = goldBg,
                            )
                        }
                    }

                    // Corpo scorrevole (solo la lista/dettagli scorrono; header e CTA restano ancorati)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (showSourceFilter) {
                            SourceChipsStrip(
                                options = sourceOptions,
                                selectedSourceId = selectedSourceId,
                                onSelectSource = { selectedSourceId = it },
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
                                                    onClick = { selectedTab = 0 },
                                                    modifier = Modifier.weight(1f),
                                                )
                                                SyncTabPill(
                                                    label = "Aggiornati (${filteredUpdatedItems.size})",
                                                    selected = selectedTab == 1,
                                                    onClick = { selectedTab = 1 },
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
                                                        onItemClick = onOpenItem,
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
                                                    onItemClick = onOpenItem,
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
                                                    onItemClick = onOpenItem,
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
                                            onItemClick = onOpenItem,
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

                    // Bottone CTA in stile scheda gioco, ancorato in basso
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
                    ) {
                        Button(
                            onClick = onDismiss,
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
            }
        }

        // Gettone Meeple in rilievo appoggiato sul bordo superiore della carta
        SyncMeepleMedallion(
            isOffline = isOffline,
            borderColor = if (isOffline) errorColor else goldAccent,
            modifier = Modifier.graphicsLayer {
                scaleX = medallionScale
                scaleY = medallionScale
                alpha = enterProgress.coerceIn(0f, 1f)
            },
        )
    }
}

@Composable
private fun SyncMeepleMedallion(
    isOffline: Boolean,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    val badgeBrush = if (isOffline) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Violet40,
                VioletContainerDark,
            ),
        )
    }

    Surface(
        shape = CircleShape,
        shadowElevation = 10.dp,
        border = BorderStroke(2.5.dp, borderColor),
        color = Color.Transparent,
        modifier = modifier.size(60.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(badgeBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isOffline) Icons.Filled.Warning else MeepleVector,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun GameCardOrnamentDivider(accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.65f),
                        ),
                    ),
                ),
        )
        Text(
            text = "✦",
            color = accentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.65f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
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
