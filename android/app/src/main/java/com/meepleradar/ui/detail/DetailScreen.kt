package com.meepleradar.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meepleradar.data.remote.BoardGameDetails
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.components.AnimatedFavoriteIconButton
import com.meepleradar.ui.components.BoardGameOrnamentDivider
import com.meepleradar.ui.components.EmptyView
import com.meepleradar.ui.components.ErrorView
import com.meepleradar.ui.components.HeaderActionCapsule
import com.meepleradar.ui.components.HeaderCountPill
import com.meepleradar.ui.components.LoadingView
import com.meepleradar.ui.components.ShimmerBox
import com.meepleradar.ui.incoming.bestComparableEuroOffers
import com.meepleradar.ui.theme.boardGameColors

@Composable
fun DetailScreen(
    vm: DetailViewModel,
    onBack: () -> Unit,
    imageLookup: BoardGameImageLookup,
    modifier: Modifier = Modifier,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val bgColors = MaterialTheme.boardGameColors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(38.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = bgColors.cardGradientTop,
                        border = BorderStroke(1.dp, bgColors.cardBorderSubtle),
                        shadowElevation = if (bgColors.isDark) 2.dp else 1.dp,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Indietro",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "✦ SCHEDA GIOCO",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = bgColors.goldAccent,
                    )
                    Text(
                        text = "Dettaglio Gioco",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.weight(1f))
                (state as? DetailUiState.Content)?.let { content ->
                    HeaderActionCapsule {
                        AnimatedFavoriteIconButton(
                            isFavorite = content.isFavorite,
                            onToggle = { vm.toggleFavorite() },
                            modifier = Modifier.size(30.dp),
                            iconSize = 17.dp,
                            contentDescription = if (content.isFavorite) "Rimuovi dai preferiti" else "Aggiungi ai preferiti",
                        )
                        IconButton(
                            onClick = { vm.ignore(onBack) },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Ignora gioco",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            when (val current = state) {
                DetailUiState.Loading -> LoadingView()

                DetailUiState.NotFound -> EmptyView("Gioco non trovato")

                is DetailUiState.Error -> ErrorView(
                    message = current.message,
                    onRetry = { vm.refresh() },
                )

                is DetailUiState.Content -> DetailContent(
                    content = current,
                    imageLookup = imageLookup,
                    onSelectBggCandidate = vm::selectBggCandidate,
                    onRemoveManualBggSelection = vm::removeManualBggSelection,
                    onSearchBggCandidates = vm::searchBggCandidates,
                    onSaveToDb = vm::saveToDatabase,
                    onUpdateMissingBggStats = vm::updateMissingBggStats,
                    onToggleManualProductEditing = vm::toggleManualProductEditing,
                    onSaveManualProduct = vm::saveManualProduct,
                    onUpdateManualProductField = vm::updateManualProductField,
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    content: DetailUiState.Content,
    imageLookup: BoardGameImageLookup,
    onSelectBggCandidate: (BoardGameDetails) -> Unit,
    onRemoveManualBggSelection: () -> Unit,
    onSearchBggCandidates: (String) -> Unit,
    onSaveToDb: () -> Unit,
    onUpdateMissingBggStats: () -> Unit,
    onToggleManualProductEditing: () -> Unit,
    onSaveManualProduct: () -> Unit,
    onUpdateManualProductField: (
        title: String?,
        url: String?,
        price: Double?,
        currency: String?,
    ) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val bestOffers = remember(content.offers) { bestComparableEuroOffers(content.offers) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        content.actionError?.let { error ->
            item {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        item {
            DetailHeader(content, imageLookup)
        }

        item {
            BoardGameSpecs(
                content = content,
                onSelectBggCandidate = onSelectBggCandidate,
                onRemoveManualBggSelection = onRemoveManualBggSelection,
                onSearchBggCandidates = onSearchBggCandidates,
                onAddToDatabase = onSaveToDb,
            )
        }

        item {
            SeriesCard(content)
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BoardGameOrnamentDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Offerte negli Store",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderCountPill(count = content.offers.size)
                }
            }
        }

        items(content.offers) { offer ->
            OfferRow(
                offer = offer,
                allOffers = content.offers,
                isBestOffer = offer in bestOffers,
                bestPrice = offer.listingId?.let { content.bestPricesByListingId[it] },
                onOpen = { runCatching { uriHandler.openUri(offer.url) } },
            )
        }

        item {
            ExternalPriceCompareCard(
                title = content.item.title,
                fallbackTitle = content.item.game?.name ?: content.boardGameDetails?.primaryName,
                onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
            )
        }

        if (content.priceHistory.size >= 2) {
            item {
                PriceHistoryCard(
                    entries = content.priceHistory,
                    offers = content.offers,
                    bestPrices = content.bestPricesByListingId,
                )
            }
        }

        val game = content.item.game
        val bggId = game?.bggId ?: content.boardGameDetails?.bggId
        if (content.isFromDatabase && game?.bggId != null && bggId != null &&
            (game.bggRating == null || game.bggRank == null || game.description.isNullOrBlank())
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onUpdateMissingBggStats,
                        enabled = !content.isUpdatingBggStats,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (content.isUpdatingBggStats) {
                            ShimmerBox(
                                modifier = Modifier.size(width = 24.dp, height = 14.dp),
                                shape = RoundedCornerShape(7.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Aggiornamento dati BGG…")
                        } else {
                            Text("Aggiorna voto, rank e descrizione BGG")
                        }
                    }
                    content.updateBggStatsError?.let { error ->
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        if (!content.isFromDatabase && content.boardGameDetails == null) {
            item {
                BggAssociationCard(
                    content = content,
                    onSearch = onSearchBggCandidates,
                    onSelect = onSelectBggCandidate,
                    onSaveToDb = onSaveToDb,
                )
            }
        } else if (!content.isFromDatabase || content.isPendingDbSave || content.saveToDbSuccess || content.saveToDbError != null) {
            item {
                SaveToDatabaseCard(
                    isPending = content.isPendingDbSave,
                    isSaving = content.isSavingToDb,
                    saveSuccess = content.saveToDbSuccess,
                    saveError = content.saveToDbError,
                    onSaveToDb = onSaveToDb,
                )
            }
        }

        if (content.isEditingManualProduct) {
            item {
                ManualProductForm(
                    content = content,
                    onToggleEditing = onToggleManualProductEditing,
                    onUpdateField = onUpdateManualProductField,
                    onSave = onSaveManualProduct,
                )
            }
        }
    }
}
