package com.meepleradar.data.repo

import com.meepleradar.data.local.BggCollectionStore
import com.meepleradar.data.local.CachedBggCollection
import com.meepleradar.data.local.CachedFavoriteExpansions
import com.meepleradar.data.local.FavoriteExpansionsStore
import com.meepleradar.data.model.BggCollectionGame
import com.meepleradar.data.model.BggExpansion
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.remote.BggCollectionApi
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class ListingRelationKind {
    NONE,
    OWNED_EXPANSION,
    FAVORITE_EXPANSION,
}

data class ExpansionHighlightIndex(
    val ownedExpansionBggIds: Set<Int> = emptySet(),
    val ownedBaseTitlesNormalized: Set<String> = emptySet(),
    val ownedAllBggIds: Set<Int> = emptySet(),
    val favoriteExpansionBggIds: Set<Int> = emptySet(),
    val favoriteBaseTitlesNormalized: Set<String> = emptySet(),
    val favoriteItemKeys: Set<String> = emptySet(),
) {
    fun resolveRelation(item: IncomingItem): ListingRelationKind {
        val itemBggIds = item.extractBggIds()
        if (itemBggIds.any { it in ownedExpansionBggIds }) {
            return ListingRelationKind.OWNED_EXPANSION
        }
        val isExpansion = item.isExpansionCandidate()
        if (isExpansion && itemBggIds.none { it in ownedAllBggIds } &&
            matchesBaseTitlePrefix(item.title, ownedBaseTitlesNormalized)
        ) {
            return ListingRelationKind.OWNED_EXPANSION
        }
        if (item.key !in favoriteItemKeys) {
            if (itemBggIds.any { it in favoriteExpansionBggIds }) {
                return ListingRelationKind.FAVORITE_EXPANSION
            }
            if (isExpansion && matchesBaseTitlePrefix(item.title, favoriteBaseTitlesNormalized)) {
                return ListingRelationKind.FAVORITE_EXPANSION
            }
        }
        return ListingRelationKind.NONE
    }
}

class ExpansionHighlightTracker(
    private val repository: ListingRepository,
    private val bggCollectionStore: BggCollectionStore,
    private val bggCollectionApi: BggCollectionApi,
    private val favoriteExpansionsStore: FavoriteExpansionsStore,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    autoStart: Boolean = true,
) {
    private val refreshMutex = Mutex()
    private val _indexFlow = MutableStateFlow(
        buildIndex(
            cachedCollection = bggCollectionStore.load(),
            favoriteExpansions = favoriteExpansionsStore.load().expansions,
            favorites = emptyList(),
        ),
    )
    val indexFlow: StateFlow<ExpansionHighlightIndex> = _indexFlow.asStateFlow()

    init {
        if (autoStart) {
            refreshAsync()
            scope.launch {
                repository.catalogRevisionFlow()
                    .drop(1)
                    .collect { refresh() }
            }
        }
    }

    fun refreshAsync() {
        scope.launch { refresh() }
    }

    suspend fun refresh() {
        refreshMutex.withLock {
            val cachedCollection = bggCollectionStore.load()
            val favorites = try {
                repository.favorites(
                    today = todayProvider(),
                    includeUndated = true,
                    includePriceless = true,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }

            var favCache = favoriteExpansionsStore.load()
            _indexFlow.value = buildIndex(
                cachedCollection = cachedCollection,
                favoriteExpansions = favCache.expansions,
                favorites = favorites,
            )

            val token = cachedCollection?.apiToken?.trim()?.takeIf(String::isNotEmpty)
            if (token != null && favorites.isNotEmpty()) {
                val favoriteBggIds = favorites.flatMap { it.extractBggIds() }.toSet()
                val alreadyFetchedInCollection = if (cachedCollection.expansionsLoaded) {
                    cachedCollection.games.filterNot { it.isCollectionExpansion() }.map { it.bggId }.toSet()
                } else {
                    emptySet()
                }
                val missingIds = favoriteBggIds - favCache.fetchedBaseIds - alreadyFetchedInCollection
                if (missingIds.isNotEmpty()) {
                    val fetched = try {
                        bggCollectionApi.expansions(missingIds.toList().sorted(), token)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                    if (fetched != null) {
                        val mergedExpansions = (favCache.expansions + fetched)
                            .distinctBy { it.expandsBggId to it.bggId }
                        favCache = CachedFavoriteExpansions(
                            expansions = mergedExpansions,
                            fetchedBaseIds = favCache.fetchedBaseIds + missingIds,
                        )
                        favoriteExpansionsStore.save(favCache)
                        _indexFlow.value = buildIndex(
                            cachedCollection = cachedCollection,
                            favoriteExpansions = favCache.expansions,
                            favorites = favorites,
                        )
                    }
                }
            }
        }
    }

    private fun buildIndex(
        cachedCollection: CachedBggCollection?,
        favoriteExpansions: List<BggExpansion>,
        favorites: List<IncomingItem>,
    ): ExpansionHighlightIndex {
        val ownedGames = cachedCollection?.games.orEmpty()
        val ownedBaseGames = ownedGames.filterNot { it.isCollectionExpansion() }
        val ownedBaseIds = ownedBaseGames.map { it.bggId }.toSet()
        val ownedAllIds = ownedGames.map { it.bggId }.toSet()
        val ownedBaseTitles = ownedBaseGames
            .map { normalizeBaseTitle(it.name) }
            .filter { it.length >= MIN_TITLE_PREFIX_LENGTH }
            .toSet()

        val allKnownExpansions = (cachedCollection?.expansions.orEmpty() + favoriteExpansions)
            .distinctBy { it.expandsBggId to it.bggId }

        val ownedExpansionBggIds = allKnownExpansions
            .filter { it.expandsBggId in ownedBaseIds && it.bggId !in ownedAllIds }
            .map { it.bggId }
            .toSet()

        val favoriteKeys = favorites.map { it.key }.toSet()
        val favoriteBggIds = favorites.flatMap { it.extractBggIds() }.toSet()
        val favoriteBaseTitles = favorites
            .map { normalizeBaseTitle(it.title) }
            .filter { it.length >= MIN_TITLE_PREFIX_LENGTH }
            .toSet()

        val favoriteExpansionBggIds = allKnownExpansions
            .filter { it.expandsBggId in favoriteBggIds && it.bggId !in favoriteBggIds }
            .map { it.bggId }
            .toSet()

        return ExpansionHighlightIndex(
            ownedExpansionBggIds = ownedExpansionBggIds,
            ownedBaseTitlesNormalized = ownedBaseTitles,
            ownedAllBggIds = ownedAllIds,
            favoriteExpansionBggIds = favoriteExpansionBggIds,
            favoriteBaseTitlesNormalized = favoriteBaseTitles,
            favoriteItemKeys = favoriteKeys,
        )
    }

    private companion object {
        const val MIN_TITLE_PREFIX_LENGTH = 4
    }
}

private fun BggCollectionGame.isCollectionExpansion(): Boolean =
    kind.equals("expansion", ignoreCase = true) ||
        kind.equals("boardgameexpansion", ignoreCase = true) ||
        expandsBggId != null

private fun IncomingItem.extractBggIds(): List<Int> = buildList {
    game?.bggId?.takeIf { it > 0 }?.let { add(it) }
    bggSelectionKeys.forEach { key ->
        if (key.startsWith("bgg:")) {
            key.removePrefix("bgg:").toIntOrNull()?.takeIf { it > 0 }?.let { add(it) }
        }
    }
}.distinct()

private fun IncomingItem.isExpansionCandidate(): Boolean {
    val kindLower = game?.kind?.lowercase(Locale.ROOT).orEmpty()
    if ("expansion" in kindLower) return true
    val titleLower = title.lowercase(Locale.ROOT)
    return "espansione" in titleLower || "expansion" in titleLower || "exp." in titleLower
}

private fun normalizeBaseTitle(raw: String): String =
    raw.trim()
        .lowercase(Locale.ROOT)
        .replace(WHITESPACE_REGEX, " ")

private fun matchesBaseTitlePrefix(itemTitle: String, baseTitles: Set<String>): Boolean {
    if (baseTitles.isEmpty()) return false
    val normalized = normalizeBaseTitle(itemTitle)
    return baseTitles.any { base ->
        normalized != base && (
            normalized.startsWith("$base:") ||
                normalized.startsWith("$base -") ||
                normalized.startsWith("$base (") ||
                normalized.startsWith("$base —")
            )
    }
}

private val WHITESPACE_REGEX = Regex("\\s+")
