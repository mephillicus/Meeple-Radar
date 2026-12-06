package com.meepleradar.data.repo

import com.meepleradar.data.local.BggCollectionStore
import com.meepleradar.data.local.CachedBggCollection
import com.meepleradar.data.local.CachedFavoriteExpansions
import com.meepleradar.data.local.FavoriteExpansionsStore
import com.meepleradar.data.model.Action
import com.meepleradar.data.model.BggCollectionGame
import com.meepleradar.data.model.BggExpansion
import com.meepleradar.data.model.Game
import com.meepleradar.data.model.GameSavePreview
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.model.ItemKind
import com.meepleradar.data.model.Source
import com.meepleradar.data.remote.BggCollectionApi
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpansionHighlightTrackerTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeBggStore(var collection: CachedBggCollection? = null) : BggCollectionStore {
        override fun load(): CachedBggCollection? = collection
        override fun save(collection: CachedBggCollection) {
            this.collection = collection
        }
        override fun clear() {
            collection = null
        }
    }

    private class FakeFavExpStore(var cache: CachedFavoriteExpansions = CachedFavoriteExpansions()) : FavoriteExpansionsStore {
        override fun load(): CachedFavoriteExpansions = cache
        override fun save(cache: CachedFavoriteExpansions) {
            this.cache = cache
        }
        override fun clear() {
            cache = CachedFavoriteExpansions()
        }
    }

    private class FakeBggApi : BggCollectionApi {
        val fetchedBatches = mutableListOf<List<Int>>()
        var expansionsToReturn: List<BggExpansion> = emptyList()

        override suspend fun ownedGames(username: String, apiToken: String): List<BggCollectionGame> = emptyList()

        override suspend fun expansions(bggIds: List<Int>, apiToken: String): List<BggExpansion> {
            fetchedBatches += bggIds
            return expansionsToReturn
        }
    }

    private class FakeRepo : ListingRepository {
        var favoriteItems: List<IncomingItem> = emptyList()
        val revision = MutableStateFlow(0L)

        override suspend fun incoming(
            today: LocalDate,
            sourceIds: Set<String>?,
            includeUndated: Boolean,
            includePriceless: Boolean,
            forceRefresh: Boolean,
            onProgress: ((Int, String) -> Unit)?,
        ): List<IncomingItem> = emptyList()

        override suspend fun favorites(
            today: LocalDate,
            sourceIds: Set<String>?,
            includeUndated: Boolean,
            includePriceless: Boolean,
            forceRefresh: Boolean,
            onProgress: ((Int, String) -> Unit)?,
        ): List<IncomingItem> = favoriteItems

        override suspend fun newsItems(today: LocalDate): List<IncomingItem> = emptyList()
        override suspend fun preorderItems(today: LocalDate): List<IncomingItem> = emptyList()
        override suspend fun findItem(key: String, today: LocalDate): IncomingItem? = null
        override suspend fun sources(): List<Source> = emptyList()
        override suspend fun setAction(key: String, action: Action) = Unit
        override suspend fun previewGameSave(item: IncomingItem): GameSavePreview = GameSavePreview()
        override suspend fun saveGameToDatabase(item: IncomingItem, selectedListingIdsToLink: List<Long>): Long? = null
        override fun lastDbModifiedTimestamp(): Long = 0L
        override fun catalogRevisionFlow() = revision
        override fun newlyAddedCount(): Int = 0
        override fun newlyAddedCountFlow() = MutableStateFlow(0)
        override fun preorderCount(): Int = 0
    }

    @Test
    fun `riconosce espansioni di giochi posseduti e preferiti via BGG 1B e prefisso titolo`() = runTest(dispatcher) {
        val ownedBase = BggCollectionGame(100, "Ark Nova", "boardgame", 2021, null, 8.5)
        val ownedExp = BggExpansion(101, "Ark Nova: Marine Worlds", 100, "https://boardgamegeek.com/boardgameexpansion/101")

        val favBaseItem = IncomingItem(
            key = "game:200",
            title = "Dune: Imperium",
            imageUrl = null,
            releaseDate = null,
            kind = ItemKind.NEW_UNDATED,
            game = Game(200, "Dune: Imperium", "base", 200, 8.4, 7, null),
            offers = emptyList(),
        )
        val favExpFromBgg = BggExpansion(201, "Dune: Imperium – Rise of Ix", 200, "https://boardgamegeek.com/boardgameexpansion/201")

        val bggStore = FakeBggStore(
            CachedBggCollection(
                username = "zorak",
                games = listOf(ownedBase),
                updatedAt = 1L,
                apiToken = "token",
                expansions = listOf(ownedExp),
                expansionsLoaded = true,
            ),
        )
        val favStore = FakeFavExpStore()
        val api = FakeBggApi().apply { expansionsToReturn = listOf(favExpFromBgg) }
        val repo = FakeRepo().apply { favoriteItems = listOf(favBaseItem) }

        val tracker = ExpansionHighlightTracker(
            repository = repo,
            bggCollectionStore = bggStore,
            bggCollectionApi = api,
            favoriteExpansionsStore = favStore,
            scope = TestScope(dispatcher),
            autoStart = false,
        )

        tracker.refresh()
        advanceUntilIdle()

        assertEquals(listOf(listOf(200)), api.fetchedBatches)
        assertEquals(setOf(200), favStore.cache.fetchedBaseIds)

        val index = tracker.indexFlow.value
        val ownedExpansionListing = IncomingItem(
            key = "game:101",
            title = "Ark Nova: Marine Worlds",
            imageUrl = null,
            releaseDate = null,
            kind = ItemKind.UPCOMING,
            game = Game(101, "Ark Nova: Marine Worlds", "expansion", 101, null, null, null),
            offers = emptyList(),
        )
        val favExpansionListing = IncomingItem(
            key = "game:201",
            title = "Dune: Imperium – Rise of Ix",
            imageUrl = null,
            releaseDate = null,
            kind = ItemKind.UPCOMING,
            game = Game(201, "Dune: Imperium – Rise of Ix", "expansion", 201, null, null, null),
            offers = emptyList(),
        )
        val unrelatedListing = IncomingItem(
            key = "game:999",
            title = "Azul",
            imageUrl = null,
            releaseDate = null,
            kind = ItemKind.NEW_UNDATED,
            game = Game(999, "Azul", "base", 999, null, null, null),
            offers = emptyList(),
        )

        assertEquals(ListingRelationKind.OWNED_EXPANSION, index.resolveRelation(ownedExpansionListing))
        assertEquals(ListingRelationKind.FAVORITE_EXPANSION, index.resolveRelation(favExpansionListing))
        assertEquals(ListingRelationKind.NONE, index.resolveRelation(favBaseItem))
        assertEquals(ListingRelationKind.NONE, index.resolveRelation(unrelatedListing))
    }
}
