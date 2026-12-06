package com.meepleradar.ui.mycollection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meepleradar.data.model.BggCollectionGame
import com.meepleradar.data.model.Game
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.model.ItemKind
import com.meepleradar.data.remote.BggLink
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.components.AnimatedFavoriteIconButton
import com.meepleradar.ui.components.BoardGameCardFrame
import com.meepleradar.ui.components.BoardGameDialogShell
import com.meepleradar.ui.components.BoardGameMedallion
import com.meepleradar.ui.components.BoardGameOrnamentDivider
import com.meepleradar.ui.components.BoardGameTopBarPanel
import com.meepleradar.ui.components.CompactSearchBar
import com.meepleradar.ui.components.EmptyView
import com.meepleradar.ui.components.GameCover
import com.meepleradar.ui.components.HeaderActionCapsule
import com.meepleradar.ui.components.LoadingView
import com.meepleradar.ui.components.MeepleVector
import com.meepleradar.ui.components.PriceDropBadge
import com.meepleradar.ui.components.RatingBadge
import com.meepleradar.ui.components.ScreenContentInsets
import com.meepleradar.ui.components.ScreenHeader
import com.meepleradar.ui.components.ShimmerBox
import com.meepleradar.ui.incoming.bestPriceLabel
import com.meepleradar.ui.incoming.bestPricedOffer
import com.meepleradar.ui.incoming.offerPriceColor
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCollectionScreen(
    vm: BggCollectionViewModel,
    imageLookup: BoardGameImageLookup,
    onOpen: (IncomingItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val onlyWithExpansionDot by vm.onlyWithExpansionDot.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val showBaseGames by vm.showBaseGames.collectAsStateWithLifecycle()
    val showExpansionPills by vm.showExpansionPills.collectAsStateWithLifecycle()
    val sortOption by vm.sortOption.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    val contentState = state as? BggCollectionUiState.Content
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase(Locale.ROOT) }
    val visibleGames = remember(
        contentState,
        showBaseGames,
        onlyWithExpansionDot,
        normalizedQuery,
        sortOption,
    ) {
        if (contentState == null) {
            emptyList()
        } else {
            val filtered = contentState.games.filter { game ->
                !game.isExpansionGame() &&
                    showBaseGames &&
                    (!onlyWithExpansionDot || contentState.hasAvailableExpansion(game.bggId)) &&
                    (normalizedQuery.isEmpty() || game.name.lowercase(Locale.ROOT).contains(normalizedQuery))
            }
            when (sortOption) {
                CollectionSortOption.EXPANSIONS_FIRST -> filtered.sortedWith(
                    compareByDescending<BggCollectionGame> { contentState.hasAvailableExpansion(it.bggId) }
                        .thenByDescending { contentState.listingsByBggId[it.bggId] != null }
                        .thenBy { it.name.lowercase(Locale.ROOT) },
                )
                CollectionSortOption.TITLE_ASC -> filtered.sortedBy { it.name.lowercase(Locale.ROOT) }
                CollectionSortOption.RATING_DESC -> filtered.sortedWith(
                    compareByDescending<BggCollectionGame> {
                        contentState.listingsByBggId[it.bggId]?.game?.bggRating ?: it.rating ?: -1.0
                    }.thenBy { it.name.lowercase(Locale.ROOT) },
                )
                CollectionSortOption.YEAR_DESC -> filtered.sortedWith(
                    compareByDescending<BggCollectionGame> { it.yearPublished ?: Int.MIN_VALUE }
                        .thenBy { it.name.lowercase(Locale.ROOT) },
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = ScreenContentInsets,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            val hasActiveFilters = !showBaseGames || !showExpansionPills || onlyWithExpansionDot
            val gamesWithDotCount = contentState?.gamesWithAvailableExpansionsCount ?: 0

            BoardGameTopBarPanel {
                ScreenHeader(
                    title = "Miei",
                    onRefresh = { vm.refresh() },
                    countBadge = if (contentState != null) visibleGames.size else null,
                    trailingContent = {
                        if (contentState != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ExpansionDotFilterPill(
                                    count = gamesWithDotCount,
                                    active = onlyWithExpansionDot,
                                    onToggle = { vm.toggleOnlyWithExpansionDot() },
                                )
                            }
                        }
                    },
                )

                if (contentState != null) {
                    CompactSearchBar(
                        query = searchQuery,
                        placeholder = "Cerca nella collezione...",
                        onQueryChange = vm::setSearchQuery,
                        trailingContent = {
                            HeaderActionCapsule(
                                highlighted = hasActiveFilters,
                                height = 40.dp,
                            ) {
                                IconButton(
                                    onClick = { vm.refresh() },
                                    enabled = !contentState.refreshing,
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Refresh,
                                        contentDescription = "Aggiorna collezione BGG",
                                        tint = (if (hasActiveFilters) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }).copy(alpha = if (contentState.refreshing) 0.45f else 1f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { showFilters = true },
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Settings,
                                        contentDescription = "Filtri collezione",
                                        tint = if (hasActiveFilters) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        },
                    )
                }
            }

            when (val current = state) {
                is BggCollectionUiState.Setup -> SetupContent(
                    username = current.username,
                    apiToken = current.apiToken,
                    error = current.error,
                    onConnect = vm::connect,
                )

                is BggCollectionUiState.Loading -> LoadingView()

                is BggCollectionUiState.Content -> {
                    val ownedBaseCount = remember(current.games) {
                        current.games.count { !it.isExpansionGame() }
                    }
                    val ownedExpansionIds = remember(current.games) {
                        current.games
                            .filter { it.isExpansionGame() }
                            .map { it.bggId }
                            .toSet()
                    }

                    AnimatedVisibility(
                        visible = current.refreshing || current.syncMessage != null,
                        enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ShimmerBox(
                                    modifier = Modifier.size(12.dp),
                                    shape = CircleShape,
                                )
                                Text(
                                    text = current.syncMessage ?: "Sincronizzazione collezione BGG…",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    PullToRefreshBox(
                        isRefreshing = current.refreshing,
                        onRefresh = vm::refresh,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            current.error?.let { message ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            if (visibleGames.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(top = 10.dp),
                                ) {
                                    CollectionSummaryBoard(
                                        username = current.username,
                                        updatedAt = current.updatedAt,
                                        baseCount = ownedBaseCount,
                                        ownedExpCount = ownedExpansionIds.size,
                                        storeAvailableCount = gamesWithDotCount,
                                        onlyWithExpansionDot = onlyWithExpansionDot,
                                        onToggleStoreFilter = vm::toggleOnlyWithExpansionDot,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    )
                                    Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                        EmptyView(
                                            when {
                                                current.games.none { !it.isExpansionGame() } ->
                                                    "La collezione BGG non contiene giochi base posseduti"
                                                onlyWithExpansionDot && gamesWithDotCount == 0 ->
                                                    "Nessun gioco nella collezione ha espansioni in novità o preordine"
                                                else ->
                                                    "Nessun gioco corrisponde alla ricerca o ai filtri"
                                            },
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                ) {
                                    item(key = "summary_board") {
                                        CollectionSummaryBoard(
                                            username = current.username,
                                            updatedAt = current.updatedAt,
                                            baseCount = ownedBaseCount,
                                            ownedExpCount = ownedExpansionIds.size,
                                            storeAvailableCount = gamesWithDotCount,
                                            onlyWithExpansionDot = onlyWithExpansionDot,
                                            onToggleStoreFilter = vm::toggleOnlyWithExpansionDot,
                                        )
                                    }

                                    item(key = "sort_chips") {
                                        CollectionSortRow(
                                            selected = sortOption,
                                            onSelect = vm::setSortOption,
                                        )
                                    }

                                    items(visibleGames, key = { it.bggId }) { game ->
                                        CollectionShelfCard(
                                            game = game,
                                            listing = current.listingsByBggId[game.bggId],
                                            isFavorite = current.favoriteActionKeysByBggId[game.bggId]
                                                .orEmpty().any { it in current.favoriteKeys },
                                            imageLookup = imageLookup,
                                            onOpen = onOpen,
                                            onToggleFavorite = { vm.toggleFavorite(game.bggId) },
                                            showExpansionPills = showExpansionPills,
                                            ownedExpansionIds = ownedExpansionIds,
                                            listingsByBggId = current.listingsByBggId,
                                            expansionAvailabilityById = current.expansionAvailabilityById,
                                            expansionState = current.expansionsByGame[game.bggId],
                                            expandedSections = current.expandedSections[game.bggId].orEmpty(),
                                            onToggleDrawer = { defaultTab ->
                                                vm.toggleGameExpansions(game.bggId, defaultTab)
                                            },
                                            onSelectExpansionTab = { tab ->
                                                vm.selectExpansionTab(game.bggId, tab)
                                            },
                                            onRetryExpansions = { vm.retryExpansions(game.bggId) },
                                            onOpenExpansion = onOpen,
                                            modifier = Modifier.animateItem(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilters) {
        CollectionFilterDialog(
            username = contentState?.username,
            showBaseGames = showBaseGames,
            showExpansionPills = showExpansionPills,
            onlyWithExpansionDot = onlyWithExpansionDot,
            onShowBaseGamesChange = vm::setShowBaseGames,
            onShowExpansionPillsChange = vm::setShowExpansionPills,
            onOnlyWithExpansionDotChange = vm::setOnlyWithExpansionDot,
            onReset = vm::resetFilters,
            onRequestLogout = {
                showFilters = false
                showLogoutConfirmation = true
            },
            onDismiss = { showFilters = false },
        )
    }

    if (showLogoutConfirmation) {
        BggLogoutConfirmDialog(
            onConfirm = {
                showLogoutConfirmation = false
                vm.logout()
            },
            onDismiss = { showLogoutConfirmation = false },
        )
    }
}

@Composable
private fun CollectionSummaryBoard(
    username: String,
    updatedAt: Long,
    baseCount: Int,
    ownedExpCount: Int,
    storeAvailableCount: Int,
    onlyWithExpansionDot: Boolean,
    onToggleStoreFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    BoardGameCardFrame(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        borderColor = bgColors.goldAccent.copy(alpha = if (bgColors.isDark) 0.40f else 0.32f),
        accentGlowColor = bgColors.heroGlowGold,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = bgColors.goldContainer,
                    border = BorderStroke(1.dp, bgColors.goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(26.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MeepleVector,
                            contentDescription = null,
                            tint = bgColors.goldAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Text(
                    text = "@$username",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = "· Agg. ${formatTimestamp(updatedAt)}",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SummaryStatChip(
                    label = "$baseCount Base",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatChip(
                    label = "$ownedExpCount Esp.",
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatChip(
                    label = "$storeAvailableCount in store",
                    highlighted = onlyWithExpansionDot || storeAvailableCount > 0,
                    active = onlyWithExpansionDot,
                    leadingIcon = Icons.Filled.ShoppingCart,
                    onClick = onToggleStoreFilter,
                    modifier = Modifier.weight(1.15f),
                )
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val bgColors = MaterialTheme.boardGameColors
    val containerColor = when {
        active -> MaterialTheme.colorScheme.primary
        highlighted -> bgColors.ownedExpansionContainer
        else -> bgColors.topBarInsetFieldBg
    }
    val borderColor = when {
        active -> MaterialTheme.colorScheme.primary
        highlighted -> bgColors.ownedExpansionBorder.copy(alpha = 0.55f)
        else -> bgColors.cardBorderSubtle
    }
    val contentColor = when {
        active -> MaterialTheme.colorScheme.onPrimary
        highlighted -> bgColors.ownedExpansionContent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CollectionSortRow(
    selected: CollectionSortOption,
    onSelect: (CollectionSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CollectionSortOption.entries.forEach { option ->
            val isSelected = option == selected
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.86f else 0.96f)
                },
                animationSpec = tween(160),
                label = "CollectionSortBg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                } else {
                    bgColors.cardBorderSubtle
                },
                animationSpec = tween(160),
                label = "CollectionSortBorder",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(160),
                label = "CollectionSortText",
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(option) },
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionShelfCard(
    game: BggCollectionGame,
    listing: IncomingItem?,
    isFavorite: Boolean,
    imageLookup: BoardGameImageLookup,
    onOpen: (IncomingItem) -> Unit,
    onToggleFavorite: () -> Unit,
    showExpansionPills: Boolean,
    ownedExpansionIds: Set<Int>,
    listingsByBggId: Map<Int, IncomingItem>,
    expansionAvailabilityById: Map<Int, ExpansionAvailability>,
    expansionState: ExpansionLoadState?,
    expandedSections: Set<ExpansionOwnership>,
    onToggleDrawer: (ExpansionOwnership) -> Unit,
    onSelectExpansionTab: (ExpansionOwnership) -> Unit,
    onRetryExpansions: () -> Unit,
    onOpenExpansion: (IncomingItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    val expansions = (expansionState as? ExpansionLoadState.Loaded)?.items.orEmpty()
    val ownedExpansions = remember(expansions, ownedExpansionIds) {
        expansions
            .filter { it.bggId in ownedExpansionIds }
            .sortedBy { it.name.lowercase(Locale.ROOT) }
    }
    val notOwnedExpansions = remember(
        expansions,
        ownedExpansionIds,
        expansionAvailabilityById,
        listingsByBggId,
    ) {
        sortExpansionsForDrawer(
            expansions = expansions.filterNot { it.bggId in ownedExpansionIds },
            expansionAvailabilityById = expansionAvailabilityById,
            listingsByBggId = listingsByBggId,
        )
    }
    val notOwnedAvailabilities = remember(notOwnedExpansions, expansionAvailabilityById) {
        notOwnedExpansions.mapNotNull { expansionAvailabilityById[it.bggId] }
    }
    val newsAvailCount = notOwnedAvailabilities.count { it.type == ExpansionAvailabilityType.NEWS }
    val preorderAvailCount = notOwnedAvailabilities.count { it.type == ExpansionAvailabilityType.PREORDER }

    val maxPriceDropPct = listing?.offers
        ?.mapNotNull { it.priceDropPct }
        ?.filter { it >= 5.0 }
        ?.maxOrNull()

    val cardBorderColor = when {
        maxPriceDropPct != null -> MaterialTheme.colorScheme.tertiary.copy(
            alpha = if (bgColors.isDark) 0.58f else 0.48f,
        )
        notOwnedAvailabilities.isNotEmpty() -> bgColors.ownedExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.56f else 0.46f,
        )
        isFavorite -> bgColors.favoriteBorder.copy(
            alpha = if (bgColors.isDark) 0.55f else 0.45f,
        )
        else -> bgColors.cardBorderSubtle
    }
    val cardGlowColor = when {
        maxPriceDropPct != null -> MaterialTheme.colorScheme.tertiary.copy(
            alpha = if (bgColors.isDark) 0.14f else 0.08f,
        )
        notOwnedAvailabilities.isNotEmpty() -> bgColors.ownedExpansionBorder.copy(
            alpha = if (bgColors.isDark) 0.12f else 0.07f,
        )
        isFavorite -> bgColors.favoriteBorder.copy(
            alpha = if (bgColors.isDark) 0.12f else 0.07f,
        )
        else -> null
    }

    val openDetailItem = remember(game, listing) {
        listing ?: IncomingItem(
            key = "bgg:${game.bggId}",
            title = game.name,
            imageUrl = game.imageUrl,
            releaseDate = null,
            kind = ItemKind.NEW_UNDATED,
            game = Game(
                id = game.bggId.toLong(),
                name = game.name,
                kind = game.kind,
                bggId = game.bggId,
                imageUrl = game.imageUrl,
                bggRating = game.rating?.takeIf { it > 0.0 },
                bggRank = null,
            ),
            offers = emptyList(),
            customDescription = null,
            lookupTitle = null,
            bggSelectionKeys = emptyList(),
        )
    }

    val shouldShowDrawer = showExpansionPills && (
        expansionState !is ExpansionLoadState.Loaded || expansions.isNotEmpty()
        )
    val isExpanded = expandedSections.isNotEmpty()
    val defaultTab = if (notOwnedExpansions.isNotEmpty() || ownedExpansions.isEmpty()) {
        ExpansionOwnership.NOT_OWNED
    } else {
        ExpansionOwnership.OWNED
    }
    val activeTab = when {
        ExpansionOwnership.NOT_OWNED in expandedSections && ExpansionOwnership.OWNED !in expandedSections ->
            ExpansionOwnership.NOT_OWNED
        ExpansionOwnership.OWNED in expandedSections && ExpansionOwnership.NOT_OWNED !in expandedSections ->
            ExpansionOwnership.OWNED
        else -> defaultTab
    }

    BoardGameCardFrame(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = cardBorderColor,
        accentGlowColor = cardGlowColor,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(openDetailItem) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GameCover(
                    imageUrl = listing?.imageUrl ?: game.imageUrl,
                    title = game.name,
                    bggId = game.bggId,
                    imageLookup = imageLookup,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(72.dp),
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = listing?.title ?: game.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    val metaLine = listOfNotNull(
                        game.yearPublished?.toString(),
                        if (listing != null && listing.offers.isNotEmpty()) {
                            "${listing.offers.size} store"
                        } else {
                            "In collezione"
                        },
                    ).joinToString(" · ")

                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (listing != null && listing.offers.isNotEmpty()) {
                            val bestOffer = bestPricedOffer(listing.offers)
                            Text(
                                text = bestPriceLabel(listing.offers),
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                fontWeight = FontWeight.ExtraBold,
                                color = bestOffer?.let { offerPriceColor(it, listing.offers) }
                                    ?: MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            maxPriceDropPct?.let { pct ->
                                PriceDropBadge(pct)
                            }
                        }

                        val displayRating = listing?.game?.bggRating ?: game.rating?.takeIf { it > 0.0 }
                        displayRating?.let { RatingBadge(it) }

                        Spacer(Modifier.weight(1f))

                        if (listing != null) {
                            AnimatedFavoriteIconButton(
                                isFavorite = isFavorite,
                                onToggle = onToggleFavorite,
                                modifier = Modifier.size(28.dp),
                                iconSize = 16.dp,
                            )
                        }
                    }
                }
            }

            if (shouldShowDrawer) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = bgColors.cardBorderSubtle.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )

                val chevronRotation by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    animationSpec = tween(180),
                    label = "CollectionExpansionChevron",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleDrawer(defaultTab) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = bgColors.expansionBadgeContainer.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = bgColors.expansionBadgeContent,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }

                    Text(
                        text = when (expansionState) {
                            is ExpansionLoadState.Loaded ->
                                "${ownedExpansions.size}/${expansions.size} espansioni"
                            is ExpansionLoadState.Error -> "Espansioni non disponibili"
                            ExpansionLoadState.Loading, null -> "Espansioni"
                        },
                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )

                    if (newsAvailCount > 0) {
                        StoreAvailabilityMiniBadge(
                            count = newsAvailCount,
                            label = "Novità",
                            type = ExpansionAvailabilityType.NEWS,
                        )
                    }
                    if (preorderAvailCount > 0) {
                        StoreAvailabilityMiniBadge(
                            count = preorderAvailCount,
                            label = "Preord.",
                            type = ExpansionAvailabilityType.PREORDER,
                        )
                    }

                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Chiudi espansioni" else "Mostra espansioni",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation },
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        when (expansionState) {
                            null, ExpansionLoadState.Loading -> Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                repeat(2) {
                                    ShimmerBox(
                                        modifier = Modifier.weight(1f).height(38.dp),
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                }
                            }

                            is ExpansionLoadState.Error -> Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onRetryExpansions),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = expansionState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "Riprova",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }

                            is ExpansionLoadState.Loaded -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            bgColors.topBarInsetFieldBg,
                                            RoundedCornerShape(11.dp),
                                        )
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ExpansionSwitcherTab(
                                        label = "Da prendere (${notOwnedExpansions.size})",
                                        selected = activeTab == ExpansionOwnership.NOT_OWNED,
                                        onClick = {
                                            onSelectExpansionTab(ExpansionOwnership.NOT_OWNED)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    ExpansionSwitcherTab(
                                        label = "Possedute (${ownedExpansions.size})",
                                        selected = activeTab == ExpansionOwnership.OWNED,
                                        onClick = {
                                            onSelectExpansionTab(ExpansionOwnership.OWNED)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                val shownList = if (activeTab == ExpansionOwnership.NOT_OWNED) {
                                    notOwnedExpansions
                                } else {
                                    ownedExpansions
                                }
                                if (shownList.isEmpty()) {
                                    Text(
                                        text = if (activeTab == ExpansionOwnership.NOT_OWNED) {
                                            "Possiedi già tutte le espansioni catalogate."
                                        } else {
                                            "Nessuna espansione ancora posseduta."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                    )
                                } else {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        shownList.forEach { expansion ->
                                            FullWidthExpansionRow(
                                                expansion = expansion,
                                                availability = if (activeTab == ExpansionOwnership.NOT_OWNED) {
                                                    expansionAvailabilityById[expansion.bggId]
                                                } else {
                                                    null
                                                },
                                                storeListing = if (activeTab == ExpansionOwnership.NOT_OWNED) {
                                                    listingsByBggId[expansion.bggId]
                                                } else {
                                                    null
                                                },
                                                onOpenExpansion = onOpenExpansion,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreAvailabilityMiniBadge(
    count: Int,
    label: String,
    type: ExpansionAvailabilityType,
) {
    val isDark = MaterialTheme.boardGameColors.isDark
    val dotColor = when (type) {
        ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFF90CAF9) else Color(0xFF1976D2)
    }
    val containerColor = when (type) {
        ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFF14532D) else Color(0xFFDCFCE7)
        ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFF1E3A8A) else Color(0xFFDBEAFE)
    }
    val contentColor = when (type) {
        ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFFBBF7D0) else Color(0xFF166534)
        ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFFBFDBFE) else Color(0xFF1E40AF)
    }

    Surface(
        shape = CircleShape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(shape = CircleShape, color = dotColor, modifier = Modifier.size(6.dp)) {}
            Text(
                text = "$count $label",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun ExpansionSwitcherTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(160),
        label = "ExpTabBg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(160),
        label = "ExpTabText",
    )

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = containerColor,
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun sortExpansionsForDrawer(
    expansions: List<BggLink>,
    expansionAvailabilityById: Map<Int, ExpansionAvailability>,
    listingsByBggId: Map<Int, IncomingItem>,
): List<BggLink> =
    expansions.sortedWith(
        compareBy<BggLink> { expansion ->
            val availability = expansionAvailabilityById[expansion.bggId]
            val storeListing = availability?.item ?: listingsByBggId[expansion.bggId]
            when {
                availability?.type == ExpansionAvailabilityType.NEWS -> 0
                availability?.type == ExpansionAvailabilityType.PREORDER -> 1
                storeListing != null -> 2
                else -> 3
            }
        }.thenByDescending { expansion ->
            val storeListing = expansionAvailabilityById[expansion.bggId]?.item
                ?: listingsByBggId[expansion.bggId]
            storeListing?.offers
                ?.mapNotNull { it.priceDropPct }
                ?.filter { it >= 5.0 }
                ?.maxOrNull()
                ?: 0.0
        }.thenBy { it.name.lowercase(Locale.ROOT) },
    )

@Composable
private fun FullWidthExpansionRow(
    expansion: BggLink,
    availability: ExpansionAvailability?,
    storeListing: IncomingItem?,
    onOpenExpansion: (IncomingItem) -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    val uriHandler = LocalUriHandler.current
    val isDark = bgColors.isDark
    val resolvedItem = availability?.item ?: storeListing

    val rowBg = when {
        availability != null -> when (availability.type) {
            ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFF14532D).copy(alpha = 0.55f) else Color(0xFFDCFCE7).copy(alpha = 0.65f)
            ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.55f) else Color(0xFFDBEAFE).copy(alpha = 0.65f)
        }
        storeListing != null -> bgColors.ownedExpansionContainer.copy(alpha = if (isDark) 0.55f else 0.72f)
        else -> bgColors.topBarInsetFieldBg.copy(alpha = 0.75f)
    }

    val rowBorder = when {
        availability != null -> when (availability.type) {
            ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFF4ADE80).copy(alpha = 0.45f) else Color(0xFF16A34A).copy(alpha = 0.40f)
            ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFF60A5FA).copy(alpha = 0.45f) else Color(0xFF2563EB).copy(alpha = 0.40f)
        }
        storeListing != null -> bgColors.ownedExpansionBorder.copy(alpha = if (isDark) 0.50f else 0.42f)
        else -> bgColors.cardBorderSubtle.copy(alpha = 0.7f)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = rowBg,
        border = BorderStroke(1.dp, rowBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                if (resolvedItem != null) {
                    onOpenExpansion(resolvedItem)
                } else {
                    uriHandler.openUri(
                        expansion.url ?: "https://boardgamegeek.com/boardgameexpansion/${expansion.bggId}",
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (resolvedItem != null) {
                val dotColor = when {
                    availability?.type == ExpansionAvailabilityType.NEWS ->
                        if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                    availability?.type == ExpansionAvailabilityType.PREORDER ->
                        if (isDark) Color(0xFF90CAF9) else Color(0xFF1976D2)
                    else -> bgColors.ownedExpansionBorder
                }
                Surface(shape = CircleShape, color = dotColor, modifier = Modifier.size(8.dp)) {}
            }

            Text(
                text = expansion.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (resolvedItem != null) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            if (resolvedItem != null) {
                val tag = when (availability?.type) {
                    ExpansionAvailabilityType.NEWS -> "Novità"
                    ExpansionAvailabilityType.PREORDER -> "Preordine"
                    null -> "In store"
                }
                val priceText = bestPriceLabel(resolvedItem.offers)
                val pillText = if (priceText != "N/D") "$tag · $priceText" else tag
                val accentColor = if (availability != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    bgColors.ownedExpansionContent
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp),
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = bgColors.goldContainer.copy(alpha = 0.85f),
                ) {
                    Text(
                        text = "BGG ↗",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = bgColors.goldAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpansionDotFilterPill(
    count: Int,
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    val isDark = bgColors.isDark
    val newsDotColor = when {
        active -> Color(0xFFA5D6A7)
        count > 0 -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }
    val preorderDotColor = when {
        active -> Color(0xFFBBDEFB)
        count > 0 -> if (isDark) Color(0xFF90CAF9) else Color(0xFF1976D2)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }
    val bgColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpDotPillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpDotPillBorder",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            active -> MaterialTheme.colorScheme.onPrimary
            count > 0 -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpDotPillText",
    )

    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .semantics {
                contentDescription = if (active) {
                    "Mostra tutti i giochi della collezione"
                } else {
                    "Mostra solo giochi con espansioni in lista ($count)"
                }
            }
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(shape = CircleShape, color = newsDotColor, modifier = Modifier.size(6.dp)) {}
            Surface(shape = CircleShape, color = preorderDotColor, modifier = Modifier.size(6.dp)) {}
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                color = textColor,
            )
        }
    }
}

@Composable
private fun SetupContent(
    username: String,
    apiToken: String,
    error: String?,
    onConnect: (String, String) -> Unit,
) {
    var input by remember(username) { mutableStateOf(username) }
    var tokenInput by remember(apiToken) { mutableStateOf(apiToken) }
    val uriHandler = LocalUriHandler.current
    val bgColors = MaterialTheme.boardGameColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoardGameCardFrame(
            shape = RoundedCornerShape(24.dp),
            borderColor = bgColors.goldAccent.copy(alpha = if (bgColors.isDark) 0.42f else 0.34f),
            accentGlowColor = bgColors.heroGlowPrimary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BoardGameMedallion(
                    icon = MeepleVector,
                    borderColor = bgColors.goldAccent,
                    size = 56.dp,
                    iconSize = 28.dp,
                )
                Text(
                    text = "✦ BOARDGAMEGEEK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = bgColors.goldAccent,
                )
                Text(
                    text = "Collega la tua collezione BGG",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                BoardGameOrnamentDivider()
                Text(
                    "BGG richiede un token applicazione per accedere all'API. Non inserire la password del tuo account. " +
                        "La collezione deve essere pubblica.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Nome utente BGG") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("Token applicazione BGG") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { uriHandler.openUri("https://boardgamegeek.com/applications") }) {
                    Text("Ottieni un token su BoardGameGeek")
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { onConnect(input, tokenInput) },
                    enabled = input.isNotBlank() && tokenInput.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Collega collezione")
                }
            }
        }
    }
}

@Composable
private fun CollectionFilterDialog(
    username: String?,
    showBaseGames: Boolean,
    showExpansionPills: Boolean,
    onlyWithExpansionDot: Boolean,
    onShowBaseGamesChange: (Boolean) -> Unit,
    onShowExpansionPillsChange: (Boolean) -> Unit,
    onOnlyWithExpansionDotChange: (Boolean) -> Unit,
    onReset: () -> Unit,
    onRequestLogout: () -> Unit,
    onDismiss: () -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    BoardGameDialogShell(
        animationKey = "bgg_collection_filters",
        onDismiss = onDismiss,
        medallionIcon = Icons.Filled.Settings,
        headerContent = {
            Text(
                text = "✦ COLLEZIONE BGG",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = bgColors.goldAccent,
            )
            Text(
                text = "Filtri e Account",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        bodyContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BoardGameOrnamentDivider()
                FilterChip(
                    selected = showBaseGames,
                    onClick = { onShowBaseGamesChange(!showBaseGames) },
                    label = { Text("Giochi base posseduti") },
                    modifier = Modifier.fillMaxWidth(),
                )
                FilterChip(
                    selected = showExpansionPills,
                    onClick = { onShowExpansionPillsChange(!showExpansionPills) },
                    label = { Text("Espansioni integrate nelle card") },
                    modifier = Modifier.fillMaxWidth(),
                )
                FilterChip(
                    selected = onlyWithExpansionDot,
                    onClick = { onOnlyWithExpansionDotChange(!onlyWithExpansionDot) },
                    label = { Text("Solo con espansioni in store") },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!username.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    BoardGameOrnamentDivider()
                    OutlinedButton(
                        onClick = onRequestLogout,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Disconnetti BGG (@$username)")
                    }
                }
            }
        },
        footerContent = { dismissAnimated ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { dismissAnimated(onReset) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Azzera")
                }
                Button(
                    onClick = { dismissAnimated(null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Applica")
                }
            }
        },
    )
}

@Composable
private fun BggLogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    BoardGameDialogShell(
        animationKey = "bgg_logout",
        onDismiss = onDismiss,
        isErrorTone = true,
        medallionIcon = Icons.AutoMirrored.Filled.ExitToApp,
        headerContent = {
            Text(
                text = "✦ COLLEZIONE BGG",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = "Disconnettere BGG?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        },
        bodyContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BoardGameOrnamentDivider(accentColor = bgColors.goldAccent)
                Text(
                    text = "Il nome utente e la copia locale della collezione verranno rimossi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        footerContent = { dismissAnimated ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { dismissAnimated(null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Annulla")
                }
                Button(
                    onClick = { dismissAnimated(onConfirm) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Esci")
                }
            }
        },
    )
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "mai"
    val dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
    return dateTime.format(DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ITALIAN))
}
