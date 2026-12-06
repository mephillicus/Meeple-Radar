package com.meepleradar.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.components.BlockVector
import com.meepleradar.ui.components.BoardGameCardFrame
import com.meepleradar.ui.components.BoardGameOrnamentDivider
import com.meepleradar.ui.components.GameCover
import com.meepleradar.ui.components.MeepleVector
import com.meepleradar.ui.components.PriceDropBadge
import com.meepleradar.ui.components.RatingBadge
import com.meepleradar.ui.components.ReprintBadge
import com.meepleradar.ui.components.shouldShowReprintBadge
import com.meepleradar.ui.incoming.bestPriceLabel
import com.meepleradar.ui.incoming.bestPricedOffer
import com.meepleradar.ui.incoming.dateLabel
import com.meepleradar.ui.incoming.offerPriceColor
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers

@Composable
internal fun DetailHeader(
    content: DetailUiState.Content,
    imageLookup: BoardGameImageLookup,
    onToggleFavorite: () -> Unit,
    onIgnore: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val bgColors = MaterialTheme.boardGameColors
    val game = content.item.game
    val details = content.boardGameDetails
    val bggId = details?.bggId ?: game?.bggId
    val bestOffer = bestPricedOffer(content.offers)
    val maxPriceDropPct = content.offers
        .mapNotNull { it.priceDropPct }
        .filter { it >= 5.0 }
        .maxOrNull()

    BoardGameCardFrame(
        shape = RoundedCornerShape(24.dp),
        borderColor = bgColors.goldAccent.copy(alpha = if (bgColors.isDark) 0.42f else 0.34f),
        accentGlowColor = bgColors.heroGlowPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                GameCover(
                    imageUrl = content.item.imageUrl,
                    title = content.item.title,
                    bggId = bggId,
                    imageLookup = imageLookup,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(108.dp),
                )

                Spacer(Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = content.item.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = dateLabel(content.item),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (content.item.shouldShowReprintBadge()) {
                        ReprintBadge(reprintDate = content.item.reprintDate)
                    }

                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        game?.bggRating?.let { RatingBadge(it) }

                        game?.bggRank?.let { rank ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                ),
                            ) {
                                Text(
                                    text = "Rank #$rank",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }

                        bggId?.let { id ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = bgColors.goldContainer,
                                border = BorderStroke(
                                    1.dp,
                                    bgColors.goldAccent.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        uriHandler.openUri("https://boardgamegeek.com/boardgame/$id")
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = MeepleVector,
                                        contentDescription = null,
                                        tint = bgColors.goldAccent,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "BGG #$id ↗",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = bgColors.goldAccent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            BoardGameOrnamentDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (content.isFavorite) {
                        bgColors.favoriteContainer
                    } else {
                        bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.85f else 0.96f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (content.isFavorite) {
                            bgColors.favoriteBorder.copy(alpha = 0.65f)
                        } else {
                            bgColors.cardBorderSubtle
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleFavorite),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = if (content.isFavorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = if (content.isFavorite) {
                                "Rimuovi dai preferiti"
                            } else {
                                "Aggiungi ai preferiti"
                            },
                            tint = if (content.isFavorite) {
                                bgColors.favoriteBorder
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (content.isFavorite) "Nei preferiti" else "Preferito",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (content.isFavorite) {
                                bgColors.favoriteContent
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(
                        alpha = if (bgColors.isDark) 0.38f else 0.45f,
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onIgnore),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = BlockVector,
                            contentDescription = "Ignora gioco",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Ignora gioco",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (content.offers.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(
                        alpha = if (bgColors.isDark) 0.45f else 0.55f,
                    ),
                    border = BorderStroke(1.dp, bgColors.cardBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "MIGLIOR PREZZO ATTUALE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = bestOffer?.sourceName ?: "${content.offers.size} store monitorati",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        maxPriceDropPct?.let { pct ->
                            PriceDropBadge(pct)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = bestPriceLabel(content.offers),
                                style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                                fontWeight = FontWeight.ExtraBold,
                                color = bestOffer?.let { offerPriceColor(it, content.offers) }
                                    ?: MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${content.offers.size} store",
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun NotInDatabaseCard(
    item: IncomingItem,
    onAddToDatabase: () -> Unit,
) {
    BoardGameCardFrame(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Questo gioco non è ancora nel Database.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Vuoi aggiungerlo permanentemente al Database MeepleRadar?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onAddToDatabase,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Aggiungi al Database")
            }
        }
    }
}

@Composable
internal fun SaveToDatabaseCard(
    isPending: Boolean,
    isSaving: Boolean,
    saveSuccess: Boolean,
    saveError: String?,
    onSaveToDb: () -> Unit,
) {
    BoardGameCardFrame(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = when {
                    saveSuccess -> "Salvataggio completato"
                    isSaving -> "Salvataggio in corso…"
                    isPending -> "Riprendi e salva su database"
                    else -> "Salva sul database"
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (saveError != null) {
                Text(saveError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = onSaveToDb,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        saveSuccess -> "Salvato"
                        isSaving -> "Salvataggio…"
                        isPending -> "Salva associazione"
                        else -> "Salva su database"
                    },
                )
            }
        }
    }
}
