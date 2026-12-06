package com.meepleradar.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meepleradar.data.model.AvailabilityStatus
import com.meepleradar.data.model.Game
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.model.ItemKind
import com.meepleradar.data.model.Offer
import com.meepleradar.data.model.Price
import com.meepleradar.data.model.availabilityStatus
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.data.repo.ListingRelationKind
import com.meepleradar.ui.incoming.availabilityColor
import com.meepleradar.ui.incoming.bestPriceLabel
import com.meepleradar.ui.incoming.bestPricedOffer
import com.meepleradar.ui.incoming.dateLabel
import com.meepleradar.ui.incoming.offerPriceColor
import com.meepleradar.ui.incoming.orderedOffersForDisplay
import com.meepleradar.ui.incoming.reprintLabel
import com.meepleradar.ui.theme.MeepleRadarTheme
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingCard(
    item: IncomingItem,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    imageLookup: BoardGameImageLookup,
    modifier: Modifier = Modifier,
    relation: ListingRelationKind = ListingRelationKind.NONE,
    showFavoriteAction: Boolean = true,
) {
    val bgColors = MaterialTheme.boardGameColors
    val bestOfferForDisplay = bestPricedOffer(item.offers)
    val maxPriceDropPct = item.offers
        .mapNotNull { it.priceDropPct }
        .filter { it >= 5.0 }
        .maxOrNull()

    val cardBorderColor = when {
        maxPriceDropPct != null -> MaterialTheme.colorScheme.tertiary.copy(
            alpha = if (bgColors.isDark) 0.58f else 0.48f,
        )
        relation == ListingRelationKind.OWNED_EXPANSION -> bgColors.ownedExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.62f else 0.52f,
        )
        relation == ListingRelationKind.FAVORITE_EXPANSION -> bgColors.favoriteExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.62f else 0.52f,
        )
        isFavorite -> bgColors.favoriteBorder.copy(
            alpha = if (bgColors.isDark) 0.58f else 0.48f,
        )
        !item.isSeen -> bgColors.goldAccent.copy(
            alpha = if (bgColors.isDark) 0.48f else 0.40f,
        )
        else -> bgColors.cardBorderSubtle
    }
    val cardGlowColor = when {
        maxPriceDropPct != null -> MaterialTheme.colorScheme.tertiary.copy(
            alpha = if (bgColors.isDark) 0.14f else 0.08f,
        )
        relation == ListingRelationKind.OWNED_EXPANSION -> bgColors.ownedExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.14f else 0.08f,
        )
        relation == ListingRelationKind.FAVORITE_EXPANSION -> bgColors.favoriteExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.14f else 0.08f,
        )
        isFavorite -> bgColors.favoriteBorder.copy(
            alpha = if (bgColors.isDark) 0.13f else 0.08f,
        )
        !item.isSeen -> bgColors.goldAccent.copy(
            alpha = if (bgColors.isDark) 0.11f else 0.07f,
        )
        else -> null
    }

    BoardGameCardFrame(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = cardBorderColor,
        accentGlowColor = cardGlowColor,
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameCover(
                imageUrl = item.imageUrl,
                title = item.title,
                bggId = item.game?.bggId,
                imageLookup = imageLookup,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(76.dp),
            )

            Spacer(Modifier.width(12.dp))

            // Details Column (Center)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                // Date Chip & Unseen Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = dateLabel(item),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (!item.isSeen) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = bgColors.goldAccent,
                            modifier = Modifier.size(6.dp),
                        ) {}
                    }
                }

                val showReprint = item.shouldShowReprintBadge()
                if (showReprint || relation != ListingRelationKind.NONE) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (showReprint) {
                            ReprintBadge(reprintDate = item.reprintDate)
                        }
                        if (relation != ListingRelationKind.NONE) {
                            RelationBadge(relation = relation)
                        }
                    }
                }

                // Price, Price-Drop Badge, Rating Badge, and Favorite Heart
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = bestPriceLabel(item.offers),
                        style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                        color = bestOfferForDisplay?.let { offerPriceColor(it, item.offers) }
                            ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.ExtraBold,
                    )

                    maxPriceDropPct?.let { pct ->
                        PriceDropBadge(pct)
                    }

                    item.game?.bggRating?.let { RatingBadge(it) }

                    Spacer(Modifier.weight(1f))

                    if (showFavoriteAction) {
                        AnimatedFavoriteIconButton(
                            isFavorite = isFavorite,
                            onToggle = onToggleFavorite,
                            modifier = Modifier.size(28.dp),
                            iconSize = 16.dp,
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Right Column: Shopping Cart + Sources
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.width(96.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (item.isExpansionGame()) {
                            Surface(
                                shape = CircleShape,
                                color = bgColors.expansionBadgeContainer,
                                modifier = Modifier.size(13.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Espansione",
                                        tint = bgColors.expansionBadgeContent,
                                        modifier = Modifier.size(10.dp),
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(11.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "${item.offers.size} store",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                val displayedOffers = orderedOffersForDisplay(item.offers).take(2)
                displayedOffers.forEach { offer ->
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = offer.sourceName,
                            style = MaterialTheme.typography.labelSmall,
                            color = availabilityColor(offer),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (item.offers.size > displayedOffers.size) {
                    Text(
                        text = "+${item.offers.size - displayedOffers.size} altri",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
fun RelationBadge(
    relation: ListingRelationKind,
    modifier: Modifier = Modifier,
) {
    if (relation == ListingRelationKind.NONE) return
    val bgColors = MaterialTheme.boardGameColors
    val container = when (relation) {
        ListingRelationKind.OWNED_EXPANSION -> bgColors.ownedExpansionContainer
        ListingRelationKind.FAVORITE_EXPANSION -> bgColors.favoriteExpansionContainer
        ListingRelationKind.NONE -> return
    }
    val border = when (relation) {
        ListingRelationKind.OWNED_EXPANSION -> bgColors.ownedExpansionBorder
        ListingRelationKind.FAVORITE_EXPANSION -> bgColors.favoriteExpansionBorder
        ListingRelationKind.NONE -> return
    }
    val content = when (relation) {
        ListingRelationKind.OWNED_EXPANSION -> bgColors.ownedExpansionContent
        ListingRelationKind.FAVORITE_EXPANSION -> bgColors.favoriteExpansionContent
        ListingRelationKind.NONE -> return
    }
    val label = when (relation) {
        ListingRelationKind.OWNED_EXPANSION -> "+ Per la tua collezione"
        ListingRelationKind.FAVORITE_EXPANSION -> "+ Esp. Preferito"
        ListingRelationKind.NONE -> return
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = container,
        border = BorderStroke(0.75.dp, border.copy(alpha = 0.5f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = content,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    val bgColors = MaterialTheme.boardGameColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColors.goldContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = bgColors.goldAccent,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "%.1f".format(Locale.US, rating),
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = bgColors.goldAccent,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun PriceDropBadge(dropPct: Double, modifier: Modifier = Modifier) {
    val bgColors = MaterialTheme.boardGameColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bgColors.priceDropContainer,
    ) {
        Text(
            text = "-${dropPct.roundToInt()}%",
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            fontSize = 10.sp,
            color = bgColors.priceDropContent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun ReprintBadge(reprintDate: LocalDate?, modifier: Modifier = Modifier) {
    val bgColors = MaterialTheme.boardGameColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColors.reprintContainer,
    ) {
        Text(
            text = reprintLabel(reprintDate),
            style = MaterialTheme.typography.labelSmall,
            color = bgColors.reprintContent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

internal fun IncomingItem.shouldShowReprintBadge(today: LocalDate = LocalDate.now()): Boolean =
    reprintDate != null || offers.any {
        availabilityStatus(it.availability, it.releaseDate, today, it.reprintDate) == AvailabilityStatus.REPRINT
    }

private fun IncomingItem.isExpansionGame(): Boolean =
    game?.kind?.contains("expansion", ignoreCase = true) == true ||
        title.contains("espansione", ignoreCase = true) ||
        title.contains("expansion", ignoreCase = true)

private object PreviewImageLookup : BoardGameImageLookup {
    override suspend fun findImage(title: String, bggId: Int?): String? = null
}

@Preview(name = "ListingCard — Light", showBackground = true)
@Preview(
    name = "ListingCard — Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun ListingCardPreview() {
    val sampleItem = IncomingItem(
        key = "game:42",
        title = "Ark Nova: Marine Worlds",
        imageUrl = null,
        releaseDate = LocalDate.of(2026, 5, 15),
        kind = ItemKind.UPCOMING,
        game = Game(
            id = 42L,
            name = "Ark Nova: Marine Worlds",
            kind = "expansion",
            bggId = 368966,
            bggRating = 8.7,
            bggRank = 12,
            imageUrl = null,
        ),
        offers = listOf(
            Offer(
                sourceId = "dungeondice",
                sourceName = "DungeonDice",
                price = Price(34.90, "EUR"),
                url = "https://example.com/1",
                availability = "Disponibile",
                listingId = 1001L,
                priceDropPct = 15.0,
            ),
            Offer(
                sourceId = "fantasia",
                sourceName = "Fantasia Store",
                price = Price(39.90, "EUR"),
                url = "https://example.com/2",
                availability = "Preordine",
                listingId = 1002L,
            ),
        ),
        isSeen = false,
    )
    MeepleRadarTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(12.dp)) {
                ListingCard(
                    item = sampleItem,
                    isFavorite = true,
                    relation = ListingRelationKind.OWNED_EXPANSION,
                    onOpen = {},
                    onToggleFavorite = {},
                    imageLookup = PreviewImageLookup,
                )
            }
        }
    }
}
