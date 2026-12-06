package com.meepleradar.ui.nav

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.meepleradar.AppContainer
import com.meepleradar.ui.alerts.AlertsAndSettingsSheet
import com.meepleradar.ui.alerts.AlertsViewModel
import com.meepleradar.ui.components.MeepleVector
import com.meepleradar.ui.detail.DetailScreen
import com.meepleradar.ui.detail.DetailViewModel
import com.meepleradar.ui.favorites.FavoritesScreen
import com.meepleradar.ui.favorites.FavoritesViewModel
import com.meepleradar.ui.incoming.IncomingScreen
import com.meepleradar.ui.incoming.IncomingViewModel
import com.meepleradar.ui.news.NewsScreen
import com.meepleradar.ui.news.NewsViewModel
import com.meepleradar.ui.preorders.PreordersScreen
import com.meepleradar.ui.preorders.PreordersViewModel
import com.meepleradar.ui.mycollection.BggCollectionViewModel
import com.meepleradar.ui.mycollection.MyCollectionScreen
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers

const val ROUTE_INCOMING = "incoming"
const val ROUTE_NEWS = "news"
const val ROUTE_PREORDERS = "preorders"
const val ROUTE_FAVORITES = "favorites"
const val ROUTE_MY_COLLECTION = "my_collection"
const val ROUTE_DETAIL = "detail/{key}"

private const val ARG_KEY = "key"
private const val ROUTE_TABS = "tabs"

private fun detailRoute(key: String): String = "detail/${Uri.encode(key)}"

@Composable
fun MeepleRadarNav(
    container: AppContainer,
    modifier: Modifier = Modifier,
    pendingDetailKey: String? = null,
    onDetailKeyConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var selectedTab by rememberSaveable { mutableStateOf(ROUTE_INCOMING) }
    val tabStateHolder = rememberSaveableStateHolder()

    val alertsVm: AlertsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                AlertsViewModel(
                    repository = container.repository,
                    preferencesStore = container.notificationPreferencesStore,
                    syncWorkScheduler = container.syncWorkScheduler,
                    bggCollectionStore = container.bggCollectionStore,
                    cacheMaintenance = container.cacheMaintenance,
                )
            }
        },
    )
    val incomingVm: IncomingViewModel = viewModel(
        factory = viewModelFactory {
            initializer { IncomingViewModel(container.repository) }
        },
    )
    val newsVm: NewsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { NewsViewModel(container.repository) }
        },
    )
    val preordersVm: PreordersViewModel = viewModel(
        factory = viewModelFactory {
            initializer { PreordersViewModel(container.repository) }
        },
    )
    val favoritesVm: FavoritesViewModel = viewModel(
        factory = viewModelFactory {
            initializer { FavoritesViewModel(container.repository) }
        },
    )
    val myCollectionVm: BggCollectionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                BggCollectionViewModel(
                    api = container.bggCollectionApi,
                    store = container.bggCollectionStore,
                    repository = container.repository,
                )
            }
        },
    )
    val unreadAlertCount by alertsVm.unreadCount.collectAsStateWithLifecycle()
    val expansionHighlightIndex by container.expansionHighlightTracker.indexFlow.collectAsStateWithLifecycle()
    val myCollectionState by myCollectionVm.state.collectAsStateWithLifecycle()
    var showAlertsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        alertsVm.refresh()
        alertsVm.refreshDiagnostics()
        favoritesVm.refreshIfNeeded()
    }

    LaunchedEffect(myCollectionState) {
        container.expansionHighlightTracker.refreshAsync()
    }

    LaunchedEffect(pendingDetailKey) {
        val targetKey = pendingDetailKey?.takeIf(String::isNotBlank) ?: return@LaunchedEffect
        navController.navigate(detailRoute(targetKey)) {
            launchSingleTop = true
        }
        onDetailKeyConsumed()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = currentRoute != ROUTE_DETAIL,
                enter = slideInVertically(
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                ) { it } + fadeIn(animationSpec = tween(durationMillis = 220)),
                exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                ) { it } + fadeOut(animationSpec = tween(durationMillis = 180)),
            ) {
                val bgColors = MaterialTheme.boardGameColors
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = if (bgColors.isDark) 0.22f else 0.14f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface,
                                    MaterialTheme.colorScheme.background,
                                ),
                            ),
                        )
                        .navigationBarsPadding(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                        bgColors.goldAccent.copy(alpha = 0.72f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0),
                    ) {
                        val isIncoming = selectedTab == ROUTE_INCOMING
                        val isNews = selectedTab == ROUTE_NEWS
                        val isPreorders = selectedTab == ROUTE_PREORDERS
                        val isFavorites = selectedTab == ROUTE_FAVORITES
                        val isMyCollection = selectedTab == ROUTE_MY_COLLECTION

                        NavigationBarItem(
                            selected = isIncoming,
                            onClick = { selectedTab = ROUTE_INCOMING },
                            colors = navItemColors,
                            icon = {
                                AnimatedNavTabIcon(selected = isIncoming) {
                                    Icon(Icons.Filled.Home, contentDescription = null)
                                }
                            },
                            label = { Text("Lista", maxLines = 1, softWrap = false) },
                        )
                        val newlyAddedCount by container.repository.newlyAddedCountFlow().collectAsStateWithLifecycle()
                        val preorderCount by container.repository.preorderCountFlow().collectAsStateWithLifecycle()
                        NavigationBarItem(
                            selected = isNews,
                            onClick = { selectedTab = ROUTE_NEWS },
                            colors = navItemColors,
                            icon = {
                                AnimatedNavTabIcon(selected = isNews) {
                                    Box {
                                        Icon(MeepleVector, contentDescription = null, modifier = Modifier.size(24.dp))
                                        if (newlyAddedCount > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 10.dp, y = (-4).dp),
                                            ) {
                                                AnimatedContent(
                                                    targetState = newlyAddedCount,
                                                    transitionSpec = {
                                                        (fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.8f)) togetherWith
                                                            fadeOut(tween(120))
                                                    },
                                                    label = "NewsNavBadge",
                                                ) { count ->
                                                    Text(
                                                        text = "$count",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        fontSize = 9.sp,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        color = MaterialTheme.colorScheme.onTertiary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            label = { Text("Novità", maxLines = 1, softWrap = false) },
                        )
                        NavigationBarItem(
                            selected = isPreorders,
                            onClick = { selectedTab = ROUTE_PREORDERS },
                            colors = navItemColors,
                            icon = {
                                AnimatedNavTabIcon(selected = isPreorders) {
                                    Box {
                                        Icon(
                                            imageVector = MeepleVector,
                                            contentDescription = null,
                                            tint = if (bgColors.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                                            modifier = Modifier.size(24.dp),
                                        )
                                        if (preorderCount > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 10.dp, y = (-4).dp),
                                            ) {
                                                AnimatedContent(
                                                    targetState = preorderCount,
                                                    transitionSpec = {
                                                        (fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.8f)) togetherWith
                                                            fadeOut(tween(120))
                                                    },
                                                    label = "PreordersNavBadge",
                                                ) { count ->
                                                    Text(
                                                        text = "$count",
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        fontSize = 9.sp,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            label = { Text("Preordini", maxLines = 1, softWrap = false) },
                        )
                        NavigationBarItem(
                            selected = isFavorites,
                            onClick = { selectedTab = ROUTE_FAVORITES },
                            colors = navItemColors,
                            icon = {
                                AnimatedNavTabIcon(selected = isFavorites) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null)
                                }
                            },
                            label = { Text("Preferiti", maxLines = 1, softWrap = false) },
                        )
                        NavigationBarItem(
                            selected = isMyCollection,
                            onClick = { selectedTab = ROUTE_MY_COLLECTION },
                            colors = navItemColors,
                            icon = {
                                AnimatedNavTabIcon(selected = isMyCollection) {
                                    Icon(Icons.Filled.Person, contentDescription = null)
                                }
                            },
                            label = { Text("Miei", maxLines = 1, softWrap = false) },
                        )
                    }

                    val lastDbModifiedTimestamp by container.repository.lastDbModifiedTimestampFlow().collectAsStateWithLifecycle()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(0.75.dp, bgColors.cardBorderSubtle.copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = "• Aggiornato: ${formatTimestamp(lastDbModifiedTimestamp)} •",
                                style = MaterialTheme.typography.labelSmall.tabularNumbers().copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_TABS,
            modifier = Modifier.fillMaxSize().padding(padding),
            enterTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                when {
                    toRoute == ROUTE_DETAIL -> {
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        ) { it } +
                            scaleIn(
                                initialScale = 0.97f,
                                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                            ) +
                            fadeIn(animationSpec = tween(durationMillis = 220))
                    }
                    else -> {
                        val fromIdx = tabIndexForRoute(fromRoute)
                        val toIdx = tabIndexForRoute(toRoute)
                        if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) 1 else -1
                            slideInHorizontally(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                            ) { fullWidth -> fullWidth * dir } +
                                fadeIn(animationSpec = tween(durationMillis = 220))
                        } else {
                            fadeIn(animationSpec = tween(durationMillis = 220))
                        }
                    }
                }
            },
            exitTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                when {
                    toRoute == ROUTE_DETAIL -> {
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        ) { (-it * 0.22f).toInt() } +
                            fadeOut(animationSpec = tween(durationMillis = 240))
                    }
                    else -> {
                        val fromIdx = tabIndexForRoute(fromRoute)
                        val toIdx = tabIndexForRoute(toRoute)
                        if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) -1 else 1
                            slideOutHorizontally(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                            ) { fullWidth -> fullWidth * dir } +
                                fadeOut(animationSpec = tween(durationMillis = 220))
                        } else {
                            fadeOut(animationSpec = tween(durationMillis = 180))
                        }
                    }
                }
            },
            popEnterTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                when {
                    fromRoute == ROUTE_DETAIL -> {
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        ) { (-it * 0.22f).toInt() } +
                            fadeIn(animationSpec = tween(durationMillis = 220))
                    }
                    else -> {
                        val fromIdx = tabIndexForRoute(fromRoute)
                        val toIdx = tabIndexForRoute(toRoute)
                        if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) 1 else -1
                            slideInHorizontally(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                            ) { fullWidth -> fullWidth * dir } +
                                fadeIn(animationSpec = tween(durationMillis = 220))
                        } else {
                            fadeIn(animationSpec = tween(durationMillis = 220))
                        }
                    }
                }
            },
            popExitTransition = {
                val fromRoute = initialState.destination.route
                val toRoute = targetState.destination.route
                when {
                    fromRoute == ROUTE_DETAIL -> {
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        ) { it } +
                            fadeOut(animationSpec = tween(durationMillis = 220))
                    }
                    else -> {
                        val fromIdx = tabIndexForRoute(fromRoute)
                        val toIdx = tabIndexForRoute(toRoute)
                        if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                            val dir = if (toIdx > fromIdx) -1 else 1
                            slideOutHorizontally(
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                            ) { fullWidth -> fullWidth * dir } +
                                fadeOut(animationSpec = tween(durationMillis = 220))
                        } else {
                            fadeOut(animationSpec = tween(durationMillis = 180))
                        }
                    }
                }
            },
        ) {
            composable(ROUTE_TABS) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val direction = if (tabIndexForRoute(targetState) > tabIndexForRoute(initialState)) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                        ) { width -> width * direction } +
                            fadeIn(animationSpec = tween(durationMillis = 140))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                            ) { width -> -width * direction } +
                                fadeOut(animationSpec = tween(durationMillis = 140)))
                    },
                    label = "MainTabPager",
                    modifier = Modifier.fillMaxSize(),
                ) { tabRoute ->
                    tabStateHolder.SaveableStateProvider(tabRoute) {
                        when (tabRoute) {
                            ROUTE_INCOMING -> IncomingScreen(
                                vm = incomingVm,
                                onOpen = { item -> navController.navigate(detailRoute(item.key)) },
                                imageLookup = container.boardGameImageLookup,
                                unreadAlertCount = unreadAlertCount,
                                onOpenAlerts = {
                                    alertsVm.refresh()
                                    showAlertsSheet = true
                                },
                                alertsVm = alertsVm,
                                onOpenAlertItem = { itemKey -> navController.navigate(detailRoute(itemKey)) },
                                relationOf = expansionHighlightIndex::resolveRelation,
                            )

                            ROUTE_NEWS -> NewsScreen(
                                vm = newsVm,
                                onOpen = { item -> navController.navigate(detailRoute(item.key)) },
                                imageLookup = container.boardGameImageLookup,
                                unreadAlertCount = unreadAlertCount,
                                alertsVm = alertsVm,
                                onOpenAlertItem = { itemKey -> navController.navigate(detailRoute(itemKey)) },
                                relationOf = expansionHighlightIndex::resolveRelation,
                            )

                            ROUTE_PREORDERS -> PreordersScreen(
                                vm = preordersVm,
                                onOpen = { item -> navController.navigate(detailRoute(item.key)) },
                                imageLookup = container.boardGameImageLookup,
                                unreadAlertCount = unreadAlertCount,
                                alertsVm = alertsVm,
                                onOpenAlertItem = { itemKey -> navController.navigate(detailRoute(itemKey)) },
                                relationOf = expansionHighlightIndex::resolveRelation,
                            )

                            ROUTE_FAVORITES -> FavoritesScreen(
                                vm = favoritesVm,
                                onOpen = { item -> navController.navigate(detailRoute(item.key)) },
                                imageLookup = container.boardGameImageLookup,
                                unreadAlertCount = unreadAlertCount,
                                onOpenAlerts = {
                                    alertsVm.refresh()
                                    showAlertsSheet = true
                                },
                                relationOf = expansionHighlightIndex::resolveRelation,
                            )

                            ROUTE_MY_COLLECTION -> MyCollectionScreen(
                                vm = myCollectionVm,
                                imageLookup = container.boardGameImageLookup,
                                onOpen = { item -> navController.navigate(detailRoute(item.key)) },
                            )
                        }
                    }
                }
            }

            composable(
                route = ROUTE_DETAIL,
                arguments = listOf(navArgument(ARG_KEY) { type = NavType.StringType }),
            ) { entry ->
                val key = entry.arguments?.getString(ARG_KEY).orEmpty()
                val vm: DetailViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            DetailViewModel(
                                repo = container.repository,
                                key = key,
                                imageLookup = container.boardGameImageLookup,
                                bggSelectionStore = container.bggSelectionStore,
                            )
                        }
                    },
                )
                DetailScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    imageLookup = container.boardGameImageLookup,
                )
            }
        }
    }

    if (showAlertsSheet) {
        AlertsAndSettingsSheet(
            vm = alertsVm,
            onOpenItem = { itemKey -> navController.navigate(detailRoute(itemKey)) },
            onDismiss = { showAlertsSheet = false },
        )
    }
}

@Composable
private fun AnimatedNavTabIcon(
    selected: Boolean,
    content: @Composable () -> Unit,
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            scale.animateTo(
                targetValue = 1.15f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        } else {
            scale.snapTo(1f)
        }
    }
    Box(
        modifier = Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
    ) {
        content()
    }
}

private fun tabIndexForRoute(route: String?): Int = when (route) {
    ROUTE_INCOMING -> 0
    ROUTE_NEWS -> 1
    ROUTE_PREORDERS -> 2
    ROUTE_FAVORITES -> 3
    ROUTE_MY_COLLECTION -> 4
    else -> -1
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "in attesa..."
    val instant = java.time.Instant.ofEpochMilli(timestamp)
    val localDateTime = java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault())
    val formatter = java.time.format.DateTimeFormatter.ofPattern("d MMM, HH:mm", java.util.Locale.ITALIAN)
    return localDateTime.format(formatter)
}
