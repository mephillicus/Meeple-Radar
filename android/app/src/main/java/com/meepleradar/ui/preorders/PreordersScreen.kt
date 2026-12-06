package com.meepleradar.ui.preorders

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meepleradar.data.model.AvailabilityStatus
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.data.repo.ListingRelationKind
import com.meepleradar.ui.alerts.AlertsViewModel
import com.meepleradar.ui.components.AlphabetFastScroller
import com.meepleradar.ui.components.BoardGameTopBarPanel
import com.meepleradar.ui.components.CompactSearchBar
import com.meepleradar.ui.components.EmptyView
import com.meepleradar.ui.components.EnglishFilterPill
import com.meepleradar.ui.components.ErrorView
import com.meepleradar.ui.components.HeaderActionCapsule
import com.meepleradar.ui.components.ListingCard
import com.meepleradar.ui.components.ListingFilterDrawerOverlay
import com.meepleradar.ui.components.ListingSortOption
import com.meepleradar.ui.components.LoadingView
import com.meepleradar.ui.components.MarkAllSeenButton
import com.meepleradar.ui.components.MarkAllSeenConfirmDialog
import com.meepleradar.ui.components.ScreenContentInsets
import com.meepleradar.ui.components.ScreenHeader
import com.meepleradar.ui.components.SettingsOrAlertsIconButton
import com.meepleradar.ui.components.SyncProgressCard
import com.meepleradar.ui.components.SyncProgressState
import com.meepleradar.ui.components.SyncSummaryDialog
import com.meepleradar.ui.components.UnseenFilterPill
import com.meepleradar.ui.components.isAlphabetical
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreordersScreen(
    vm: PreordersViewModel,
    onOpen: (IncomingItem) -> Unit,
    imageLookup: BoardGameImageLookup,
    modifier: Modifier = Modifier,
    unreadAlertCount: Int = 0,
    alertsVm: AlertsViewModel? = null,
    onOpenAlertItem: ((String) -> Unit)? = null,
    relationOf: (IncomingItem) -> ListingRelationKind = { ListingRelationKind.NONE },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val isRefreshing by vm.isRefreshing.collectAsStateWithLifecycle()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val selectedSources by vm.selectedSources.collectAsStateWithLifecycle()
    val hideUndated by vm.hideUndated.collectAsStateWithLifecycle()
    val hidePriceless by vm.hidePriceless.collectAsStateWithLifecycle()
    val hideSeen by vm.hideSeen.collectAsStateWithLifecycle()
    val hideEnglish by vm.hideEnglish.collectAsStateWithLifecycle()
    val onlyDiscounted by vm.onlyDiscounted.collectAsStateWithLifecycle()
    val selectedAvailability by vm.selectedAvailability.collectAsStateWithLifecycle()
    val sortOption by vm.sortOption.collectAsStateWithLifecycle()
    val searchQueryState by vm.searchQuery.collectAsStateWithLifecycle()
    val showOnlyNewlyAdded by vm.showOnlyNewlyAdded.collectAsStateWithLifecycle()
    val newlyAddedCount by vm.newlyAddedCount.collectAsStateWithLifecycle()
    val unseenCount by vm.unseenCount.collectAsStateWithLifecycle()
    val syncProgress by vm.syncProgress.collectAsStateWithLifecycle()
    val syncSummary by vm.syncSummary.collectAsStateWithLifecycle()

    var openDrawerTab by remember { mutableStateOf<Int?>(null) }
    var showMarkAllSeenDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.refreshSeenStatus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = ScreenContentInsets,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            val selSources = selectedSources
            val hasActiveFilters = hideUndated || hidePriceless || hideSeen || hideEnglish || onlyDiscounted ||
                sortOption != ListingSortOption.DEFAULT ||
                (selSources != null && selSources.size < sources.size) ||
                selectedAvailability.size < AvailabilityStatus.entries.size

            BoardGameTopBarPanel {
                ScreenHeader(
                    title = "Preordini",
                    onRefresh = { vm.refresh(showLoadingState = state !is PreordersUiState.Content) },
                    countBadge = (state as? PreordersUiState.Content)?.items?.size,
                    trailingContent = {
                        val bgColors = MaterialTheme.boardGameColors
                        val newBg by animateColorAsState(
                            targetValue = if (showOnlyNewlyAdded) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f)
                            },
                            animationSpec = tween(180),
                            label = "PreordersNewPillBg",
                        )
                    val newBorder by animateColorAsState(
                        targetValue = if (showOnlyNewlyAdded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            bgColors.cardBorderSubtle
                        },
                        animationSpec = tween(180),
                        label = "PreordersNewPillBorder",
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = newBg,
                            border = BorderStroke(1.dp, newBorder),
                            modifier = Modifier
                                .height(34.dp)
                                .clip(CircleShape)
                                .clickable { vm.toggleNewlyAddedFilter() },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = if (newlyAddedCount > 0) "✨ +$newlyAddedCount" else "✨ 0",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (showOnlyNewlyAdded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        EnglishFilterPill(
                            hideEnglish = hideEnglish,
                            onToggle = { vm.toggleHideEnglish() },
                        )

                        UnseenFilterPill(
                            unseenCount = unseenCount,
                            hideSeen = hideSeen,
                            onToggle = { vm.toggleHideSeen() },
                        )

                        MarkAllSeenButton(
                            unseenCount = unseenCount,
                            onClick = { showMarkAllSeenDialog = true },
                        )
                    }
                },
            )

            CompactSearchBar(
                query = searchQueryState,
                placeholder = "Cerca nei preordini...",
                onQueryChange = vm::setSearchQuery,
                trailingContent = {
                    HeaderActionCapsule(
                        highlighted = hasActiveFilters,
                        height = 40.dp,
                    ) {
                        IconButton(
                            onClick = { vm.refresh(showLoadingState = state !is PreordersUiState.Content) },
                            enabled = !isRefreshing,
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Aggiorna",
                                tint = (if (hasActiveFilters) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    .copy(alpha = if (isRefreshing) 0.45f else 1f),
                                modifier = Modifier.size(15.dp),
                            )
                        }

                        SettingsOrAlertsIconButton(
                            unreadAlertCount = unreadAlertCount,
                            hasActiveFilters = hasActiveFilters,
                            onClick = {
                                openDrawerTab = if (unreadAlertCount > 0 && alertsVm != null) 1 else 0
                            },
                        )
                    }
                },
            )
            }

            if (syncProgress is SyncProgressState.Progress) {
                SyncProgressCard(progress = syncProgress as SyncProgressState.Progress)
            }

            when (val current = state) {
                PreordersUiState.Loading -> LoadingView()
                is PreordersUiState.Error -> ErrorView(message = current.message, onRetry = { vm.refresh() })
                is PreordersUiState.Content -> PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { vm.refresh(showLoadingState = false) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    if (current.items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            EmptyView("Nessun preordine con i filtri selezionati")
                        }
                    } else {
                        val lazyListState = rememberLazyListState()
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = lazyListState,
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(current.items.size, key = { current.items[it].key }) { index ->
                                    val item = current.items[index]
                                    ListingCard(
                                        item = item,
                                        isFavorite = item.key in current.favorites,
                                        relation = relationOf(item),
                                        onOpen = { onOpen(item) },
                                        onToggleFavorite = { vm.toggleFavorite(item) },
                                        imageLookup = imageLookup,
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }

                            if (sortOption.isAlphabetical) {
                                AlphabetFastScroller(
                                    items = current.items,
                                    lazyListState = lazyListState,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    openDrawerTab?.let { initialTab ->
        ListingFilterDrawerOverlay(
            sources = sources,
            selectedSources = selectedSources,
            hideUndated = hideUndated,
            hidePriceless = hidePriceless,
            hideSeen = hideSeen,
            hideEnglish = hideEnglish,
            onlyDiscounted = onlyDiscounted,
            selectedAvailability = selectedAvailability,
            sortOption = sortOption,
            onSortOptionChange = vm::setSortOption,
            onHideEnglishChange = vm::setHideEnglish,
            unreadAlertCount = unreadAlertCount,
            alertsVm = alertsVm,
            onOpenAlertItem = onOpenAlertItem,
            initialTab = initialTab,
            onApply = { newSources, newHideUndated, newHidePriceless, newHideSeen, newOnlyDiscounted, newAvail, newSort ->
                vm.applyFilters(
                    sourceIds = newSources,
                    hideUndated = newHideUndated,
                    hidePriceless = newHidePriceless,
                    hideSeen = newHideSeen,
                    availability = newAvail,
                    sortOption = newSort,
                    onlyDiscounted = newOnlyDiscounted,
                )
                openDrawerTab = null
            },
            onReset = {
                vm.resetFilters()
                openDrawerTab = null
            },
            onClose = { openDrawerTab = null },
        )
    }

    if (showMarkAllSeenDialog) {
        MarkAllSeenConfirmDialog(
            unseenCount = unseenCount,
            onConfirm = {
                showMarkAllSeenDialog = false
                vm.markAllAsSeen()
            },
            onDismiss = { showMarkAllSeenDialog = false },
        )
    }

    syncSummary?.let { report ->
        SyncSummaryDialog(
            report = report,
            onDismiss = vm::dismissSyncSummary,
            onOpenItem = onOpenAlertItem,
            imageLookup = imageLookup,
        )
    }
}
