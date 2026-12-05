package com.meepleradar.ui.mycollection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.meepleradar.ui.components.BoardGameCardFrame
import com.meepleradar.ui.components.BoardGameDialogShell
import com.meepleradar.ui.components.BoardGameMedallion
import com.meepleradar.ui.components.BoardGameOrnamentDivider
import com.meepleradar.ui.components.CompactSearchBar
import com.meepleradar.ui.components.EmptyView
import com.meepleradar.ui.components.GameCover
import com.meepleradar.ui.components.HeaderActionCapsule
import com.meepleradar.ui.components.ListingCard
import com.meepleradar.ui.components.LoadingView
import com.meepleradar.ui.components.MeepleVector
import com.meepleradar.ui.components.RatingBadge
import com.meepleradar.ui.components.ScreenContentInsets
import com.meepleradar.ui.components.ScreenHeader
import com.meepleradar.ui.components.ShimmerBox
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
    var showFilters by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    val contentState = state as? BggCollectionUiState.Content
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase(Locale.ROOT) }
    val visibleGames = remember(
        contentState,
        showBaseGames,
        onlyWithExpansionDot,
        normalizedQuery,
    ) {
        if (contentState == null) {
            emptyList()
        } else {
            contentState.games.filter { game ->
                !game.isExpansionGame() &&
                    showBaseGames &&
                    (!onlyWithExpansionDot || contentState.hasAvailableExpansion(game.bggId)) &&
                    (normalizedQuery.isEmpty() || game.name.lowercase(Locale.ROOT).contains(normalizedQuery))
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
                                    contentDescription = "Filtri",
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

            when (val current = state) {
                is BggCollectionUiState.Setup -> SetupContent(
                    username = current.username,
                    apiToken = current.apiToken,
                    error = current.error,
                    onConnect = vm::connect,
                )

                is BggCollectionUiState.Loading -> LoadingView()

                is BggCollectionUiState.Content -> {
                    val ownedExpansionIds = current.games
                        .filter { it.isExpansionGame() }
                        .map { it.bggId }
                        .toSet()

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
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                ) {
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
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                ) {
                                    items(visibleGames, key = { it.bggId }) { game ->
                                        BggCollectionGameGroup(
                                            game = game,
                                            listing = current.listingsByBggId[game.bggId],
                                            isFavorite = current.favoriteActionKeysByBggId[game.bggId]
                                                .orEmpty().any { it in current.favoriteKeys },
                                            imageLookup = imageLookup,
                                            onOpen = onOpen,
                                            onToggleFavorite = { vm.toggleFavorite(game.bggId) },
                                            onIgnore = {
                                                current.listingsByBggId[game.bggId]?.let { vm.ignore(it.key) }
                                            },
                                            showExpansionPills = showExpansionPills,
                                            ownedExpansionIds = ownedExpansionIds,
                                            expansionAvailabilityById = current.expansionAvailabilityById,
                                            expansionState = current.expansionsByGame[game.bggId],
                                            expandedSections = current.expandedSections[game.bggId].orEmpty(),
                                            onToggleExpansion = { ownership -> vm.toggleExpansionSection(game.bggId, ownership) },
                                            onRetryExpansions = { vm.retryExpansions(game.bggId) },
                                            onOpenExpansion = onOpen,
                                            modifier = Modifier.animateItem(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CollectionFooter(
                        updatedAt = current.updatedAt,
                        refreshing = current.refreshing,
                        syncMessage = current.syncMessage,
                        onRefresh = vm::refresh,
                        onLogout = { showLogoutConfirmation = true },
                    )
                }
            }
        }
    }

    if (showFilters) {
        CollectionFilterDialog(
            showBaseGames = showBaseGames,
            showExpansionPills = showExpansionPills,
            onlyWithExpansionDot = onlyWithExpansionDot,
            onShowBaseGamesChange = vm::setShowBaseGames,
            onShowExpansionPillsChange = vm::setShowExpansionPills,
            onOnlyWithExpansionDotChange = vm::setOnlyWithExpansionDot,
            onReset = vm::resetFilters,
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
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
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
private fun BggCollectionGameGroup(
    game: BggCollectionGame,
    listing: IncomingItem?,
    isFavorite: Boolean,
    imageLookup: BoardGameImageLookup,
    onOpen: (IncomingItem) -> Unit,
    onToggleFavorite: () -> Unit,
    onIgnore: () -> Unit,
    showExpansionPills: Boolean,
    ownedExpansionIds: Set<Int>,
    expansionAvailabilityById: Map<Int, ExpansionAvailability>,
    expansionState: ExpansionLoadState?,
    expandedSections: Set<ExpansionOwnership>,
    onToggleExpansion: (ExpansionOwnership) -> Unit,
    onRetryExpansions: () -> Unit,
    onOpenExpansion: (IncomingItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (listing != null) {
            ListingCard(
                item = listing,
                isFavorite = isFavorite,
                onOpen = { onOpen(listing) },
                onToggleFavorite = onToggleFavorite,
                onIgnore = onIgnore,
                imageLookup = imageLookup,
                showIgnoreAction = false,
            )
        } else {
            BggCollectionCard(
                game = game,
                imageLookup = imageLookup,
                onClick = {
                    onOpen(
                        IncomingItem(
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
                                bggRating = null,
                                bggRank = null,
                            ),
                            offers = emptyList(),
                            customDescription = null,
                            lookupTitle = null,
                            bggSelectionKeys = emptyList(),
                        ),
                    )
                },
            )
        }

        if (showExpansionPills) {
            val expansions = (expansionState as? ExpansionLoadState.Loaded)?.items.orEmpty()
            val ownedCount = expansions.count { it.bggId in ownedExpansionIds }
            val notOwnedCount = expansions.size - ownedCount
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExpansionPill(
                    label = "Possedute",
                    count = ownedCount.takeIf { expansionState is ExpansionLoadState.Loaded },
                    indicators = emptyList(),
                    selected = ExpansionOwnership.OWNED in expandedSections,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggleExpansion(ExpansionOwnership.OWNED) },
                    onOpenExpansion = onOpenExpansion,
                )
                ExpansionPill(
                    label = "Non possedute",
                    count = notOwnedCount.takeIf { expansionState is ExpansionLoadState.Loaded },
                    indicators = expansions.filterNot { it.bggId in ownedExpansionIds }
                        .mapNotNull { expansionAvailabilityById[it.bggId] },
                    selected = ExpansionOwnership.NOT_OWNED in expandedSections,
                    modifier = Modifier.weight(1f),
                    onClick = { onToggleExpansion(ExpansionOwnership.NOT_OWNED) },
                    onOpenExpansion = onOpenExpansion,
                )
            }

            AnimatedVisibility(
                visible = expandedSections.isNotEmpty(),
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
            ) {
                when (val state = expansionState) {
                    null, ExpansionLoadState.Loading -> Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        repeat(2) {
                            ShimmerBox(
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    }

                    is ExpansionLoadState.Error -> Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.clickable(onClick = onRetryExpansions).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            Text("Riprova", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    is ExpansionLoadState.Loaded -> Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExpansionListColumn(
                            title = "Possedute",
                            expansions = state.items.filter { it.bggId in ownedExpansionIds },
                            expansionAvailabilityById = emptyMap(),
                            modifier = Modifier.weight(1f),
                            onOpenExpansion = onOpenExpansion,
                        )
                        ExpansionListColumn(
                            title = "Non possedute",
                            expansions = state.items.filterNot { it.bggId in ownedExpansionIds },
                            expansionAvailabilityById = expansionAvailabilityById,
                            modifier = Modifier.weight(1f),
                            onOpenExpansion = onOpenExpansion,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpansionPill(
    label: String,
    count: Int?,
    indicators: List<ExpansionAvailability>,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onOpenExpansion: (IncomingItem) -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    val displayIndicators = indicators.distinctBy { it.type }
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpansionPillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpansionPillBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 160),
        label = "ExpansionPillText",
    )

    Surface(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (count == null) label else "$label ($count)",
                style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (displayIndicators.isNotEmpty()) {
                Spacer(Modifier.width(2.dp))
                displayIndicators.forEach { indicator ->
                    ExpansionAvailabilityDot(indicator, onClick = { onOpenExpansion(indicator.item) })
                }
            }
        }
    }
}

@Composable
private fun ExpansionListColumn(
    title: String,
    expansions: List<BggLink>,
    expansionAvailabilityById: Map<Int, ExpansionAvailability>,
    modifier: Modifier = Modifier,
    onOpenExpansion: (IncomingItem) -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = if (bgColors.isDark) 0.45f else 0.55f,
        ),
        border = BorderStroke(1.dp, bgColors.cardBorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            if (expansions.isEmpty()) {
                Text("Nessuna", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val uriHandler = LocalUriHandler.current
                expansions.forEach { expansion ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        expansionAvailabilityById[expansion.bggId]?.let { availability ->
                            ExpansionAvailabilityDot(
                                availability = availability,
                                onClick = { onOpenExpansion(availability.item) },
                            )
                        }
                        Text(
                            text = expansion.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    uriHandler.openUri(
                                        expansion.url ?: "https://boardgamegeek.com/boardgameexpansion/${expansion.bggId}",
                                    )
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpansionAvailabilityDot(
    availability: ExpansionAvailability,
    onClick: () -> Unit,
) {
    val isDark = MaterialTheme.boardGameColors.isDark
    val color = when (availability.type) {
        ExpansionAvailabilityType.PREORDER -> if (isDark) Color(0xFF90CAF9) else Color(0xFF1976D2)
        ExpansionAvailabilityType.NEWS -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
    }
    Box(
        modifier = Modifier.size(22.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(modifier = Modifier.size(8.dp), shape = CircleShape, color = color) {}
    }
}

@Composable
private fun BggCollectionCard(
    game: BggCollectionGame,
    imageLookup: BoardGameImageLookup,
    onClick: () -> Unit,
) {
    BoardGameCardFrame(
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameCover(
                imageUrl = game.imageUrl,
                title = game.name,
                bggId = game.bggId,
                imageLookup = imageLookup,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(76.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    game.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(
                        if (game.isExpansionGame()) "Espansione" else "Gioco base",
                        game.yearPublished?.toString(),
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            game.rating?.takeIf { it > 0.0 }?.let { RatingBadge(it) }
        }
    }
}

@Composable
private fun CollectionFooter(
    updatedAt: Long,
    refreshing: Boolean,
    syncMessage: String?,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (refreshing || syncMessage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ShimmerBox(
                        modifier = Modifier.size(12.dp),
                        shape = CircleShape,
                    )
                    Text(
                        text = syncMessage ?: "Aggiornamento in corso...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "BGG: ${formatTimestamp(updatedAt)}",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(onClick = onRefresh, enabled = !refreshing, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Refresh, contentDescription = "Aggiorna collezione BGG")
            }
            IconButton(onClick = onLogout, modifier = Modifier.size(36.dp)) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Disconnetti BGG")
            }
        }
    }
}

@Composable
private fun CollectionFilterDialog(
    showBaseGames: Boolean,
    showExpansionPills: Boolean,
    onlyWithExpansionDot: Boolean,
    onShowBaseGamesChange: (Boolean) -> Unit,
    onShowExpansionPillsChange: (Boolean) -> Unit,
    onOnlyWithExpansionDotChange: (Boolean) -> Unit,
    onReset: () -> Unit,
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
                text = "Filtri collezione",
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
                    label = { Text("Sotto-pillole espansioni") },
                    modifier = Modifier.fillMaxWidth(),
                )
                FilterChip(
                    selected = onlyWithExpansionDot,
                    onClick = { onOnlyWithExpansionDotChange(!onlyWithExpansionDot) },
                    label = { Text("Solo con espansioni in lista") },
                    modifier = Modifier.fillMaxWidth(),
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
