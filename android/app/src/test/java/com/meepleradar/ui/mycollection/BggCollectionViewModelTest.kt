package com.meepleradar.ui.mycollection

import com.meepleradar.data.local.BggCollectionStore
import com.meepleradar.data.local.CachedBggCollection
import com.meepleradar.data.model.Action
import com.meepleradar.data.model.BggCollectionGame
import com.meepleradar.data.model.BggExpansion
import com.meepleradar.data.model.Game
import com.meepleradar.data.model.GameSavePreview
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.model.ItemKind
import com.meepleradar.data.model.Offer
import com.meepleradar.data.model.Price
import com.meepleradar.data.model.Source
import com.meepleradar.data.remote.BggCollectionApi
import com.meepleradar.data.remote.BggLink
import com.meepleradar.data.repo.ListingRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BggCollectionViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeStore(var cached: CachedBggCollection? = null) : BggCollectionStore {
        var cleared = false

        override fun load(): CachedBggCollection? = cached
        override fun save(collection: CachedBggCollection) {
            cached = collection
        }
        override fun clear() {
            cached = null
            cleared = true
        }
    }

    private class FakeApi(var result: Result<List<BggCollectionGame>>) : BggCollectionApi {
        val usernames = mutableListOf<String>()
        var expansionsResult: Result<List<BggExpansion>> = Result.success(emptyList())

        override suspend fun ownedGames(username: String, apiToken: String): List<BggCollectionGame> {
            usernames += username
            return result.getOrThrow()
        }

        override suspend fun expansions(bggIds: List<Int>, apiToken: String): List<BggExpansion> =
            expansionsResult.getOrThrow()
    }

    private class FakeListingRepository : ListingRepository {
        var news = emptyList<IncomingItem>()
        var preorders = emptyList<IncomingItem>()
        val dbTimestampFlow = kotlinx.coroutines.flow.MutableStateFlow(100L)
        val catalogRevision = kotlinx.coroutines.flow.MutableStateFlow(0L)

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
        ): List<IncomingItem> = emptyList()

        override suspend fun newsItems(today: LocalDate): List<IncomingItem> = news
        override suspend fun preorderItems(today: LocalDate): List<IncomingItem> = preorders
        override suspend fun findItem(key: String, today: LocalDate): IncomingItem? = null
        override suspend fun sources(): List<Source> = emptyList()
        override suspend fun setAction(key: String, action: Action) = Unit
        override suspend fun previewGameSave(item: IncomingItem): GameSavePreview = GameSavePreview()

        override suspend fun saveGameToDatabase(item: IncomingItem, selectedListingIdsToLink: List<Long>): Long? {
            // No-op per test
            return null
        }
        override fun lastDbModifiedTimestamp(): Long = dbTimestampFlow.value
        override fun lastDbModifiedTimestampFlow() = dbTimestampFlow
        override fun catalogRevisionFlow() = catalogRevision
        override fun newlyAddedCount(): Int = 0
        override fun newlyAddedCountFlow() = kotlinx.coroutines.flow.MutableStateFlow(0)
        override fun preorderCount(): Int = 0
    }

    private val game = BggCollectionGame(42, "The Old King's Crown", "boardgame", 2024, null, 7.8)

    @Test
    fun `connessione salva utente e collezione`() = runTest(dispatcher) {
        val store = FakeStore()
        val api = FakeApi(Result.success(listOf(game)))
        val viewModel = BggCollectionViewModel(api, store, FakeListingRepository())

        viewModel.connect("  username  ", "token")
        advanceUntilIdle()

        assertEquals(listOf("username"), api.usernames)
        assertEquals("username", store.cached?.username)
        assertEquals(listOf(game), store.cached?.games)
        assertTrue(viewModel.state.value is BggCollectionUiState.Content)
    }

    @Test
    fun `errore aggiornamento mantiene cache e logout la rimuove`() = runTest(dispatcher) {
        val cached = CachedBggCollection("username", listOf(game), 123L, "token")
        val store = FakeStore(cached)
        val api = FakeApi(Result.failure(IllegalStateException("BGG non disponibile")))
        val viewModel = BggCollectionViewModel(api, store, FakeListingRepository())

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(listOf(game), state.games)
        assertEquals("BGG non disponibile", state.error)

        viewModel.logout()

        assertTrue(store.cleared)
        assertTrue(viewModel.state.value is BggCollectionUiState.Setup)
    }

    @Test
    fun `carica espansioni solo quando si apre una sotto-pillola`() = runTest(dispatcher) {
        val ownedExpansion = game.copy(
            bggId = 501,
            name = "Prima espansione",
            kind = "boardgameexpansion",
            expandsBggId = 42,
        )
        val cachedExpansions = listOf(
            BggExpansion(501, "Prima espansione", 42, "https://boardgamegeek.com/boardgameexpansion/501"),
            BggExpansion(502, "Seconda espansione", 42, "https://boardgamegeek.com/boardgameexpansion/502"),
        )
        val store = FakeStore(
            CachedBggCollection("username", listOf(game, ownedExpansion), 123L, "token", cachedExpansions, true),
        )
        val api = FakeApi(Result.success(listOf(game)))
        val viewModel = BggCollectionViewModel(api, store, FakeListingRepository())

        advanceUntilIdle()
        viewModel.toggleExpansionSection(game.bggId, ExpansionOwnership.OWNED)
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        val loadedExpansions = state.expansionsByGame[game.bggId] as ExpansionLoadState.Loaded
        assertEquals(listOf(501, 502), loadedExpansions.items.map { it.bggId })
        assertEquals(setOf(501), state.games.filter { it.expandsBggId != null }.map { it.bggId }.toSet())
        assertEquals(setOf(ExpansionOwnership.OWNED), state.expandedSections[game.bggId])
    }

    @Test
    fun `classifica Agora come espansione tramite relazione BGG`() = runTest(dispatcher) {
        val baseGame = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val agora = game.copy(bggId = 309116, name = "7 Wonders Duel: Agora", kind = "boardgame")
        val store = FakeStore()
        val api = FakeApi(Result.success(listOf(baseGame, agora)))
        api.expansionsResult = Result.success(
            listOf(
                BggExpansion(
                    bggId = 309116,
                    name = "7 Wonders Duel: Agora",
                    expandsBggId = 173346,
                    url = "https://boardgamegeek.com/boardgameexpansion/309116",
                ),
            ),
        )
        val viewModel = BggCollectionViewModel(api, store, FakeListingRepository())

        viewModel.connect("username", "token")
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        assertEquals("boardgameexpansion", state.games.single { it.bggId == 309116 }.kind)
        assertEquals(173346, state.games.single { it.bggId == 309116 }.expandsBggId)
        assertEquals(api.expansionsResult.getOrThrow(), store.cached?.expansions)
        assertTrue(store.cached?.expansionsLoaded == true)
    }

    @Test
    fun `associa espansione ai preordini e alle novita per il pallino di apertura`() = runTest(dispatcher) {
        val base = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val agora = game.copy(bggId = 309116, name = "7 Wonders Duel: Agora", kind = "boardgame")
        val api = FakeApi(Result.success(listOf(base, agora))).apply {
            expansionsResult = Result.success(
                listOf(BggExpansion(309116, agora.name, base.bggId, "https://boardgamegeek.com/boardgameexpansion/309116")),
            )
        }
        val repository = FakeListingRepository().apply {
            preorders = listOf(
                IncomingItem(
                    key = "game:309116",
                    title = agora.name,
                    imageUrl = null,
                    releaseDate = LocalDate.now().plusDays(10),
                    kind = ItemKind.UPCOMING,
                    game = Game(309116, agora.name, "expansion", 309116, null, null, null),
                    offers = emptyList(),
                ),
            )
            news = listOf(
                IncomingItem(
                    key = "game:501",
                    title = "Novità",
                    imageUrl = null,
                    releaseDate = null,
                    kind = ItemKind.NEW_UNDATED,
                    game = Game(501, "Novità", "expansion", 501, null, null, null),
                    offers = emptyList(),
                ),
            )
        }
        val viewModel = BggCollectionViewModel(api, FakeStore(), repository)

        viewModel.connect("username", "token")
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(ExpansionAvailabilityType.PREORDER, state.expansionAvailabilityById[309116]?.type)
        assertEquals(ExpansionAvailabilityType.NEWS, state.expansionAvailabilityById[501]?.type)
    }

    @Test
    fun `filtro giochi con pallino conta e identifica solo i giochi base con espansioni in lista`() = runTest(dispatcher) {
        val baseWithDot = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val baseWithoutDot = game.copy(bggId = 42, name = "The Old King's Crown")
        val api = FakeApi(Result.success(listOf(baseWithDot, baseWithoutDot))).apply {
            expansionsResult = Result.success(
                listOf(
                    BggExpansion(309116, "Agora", baseWithDot.bggId, "https://boardgamegeek.com/boardgameexpansion/309116"),
                    BggExpansion(999, "Altra Espansione", baseWithoutDot.bggId, "https://boardgamegeek.com/boardgameexpansion/999"),
                ),
            )
        }
        val repository = FakeListingRepository().apply {
            preorders = listOf(
                IncomingItem(
                    key = "game:309116",
                    title = "Agora",
                    imageUrl = null,
                    releaseDate = LocalDate.now().plusDays(10),
                    kind = ItemKind.UPCOMING,
                    game = Game(309116, "Agora", "expansion", 309116, null, null, null),
                    offers = emptyList(),
                ),
            )
        }
        val viewModel = BggCollectionViewModel(api, FakeStore(), repository)

        viewModel.connect("username", "token")
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        assertTrue(state.hasAvailableExpansion(baseWithDot.bggId))
        assertTrue(!state.hasAvailableExpansion(baseWithoutDot.bggId))
        assertEquals(1, state.gamesWithAvailableExpansionsCount)

        assertTrue(!viewModel.onlyWithExpansionDot.value)
        viewModel.toggleOnlyWithExpansionDot()
        assertTrue(viewModel.onlyWithExpansionDot.value)

        viewModel.logout()
        assertTrue(!viewModel.onlyWithExpansionDot.value)
    }

    @Test
    fun `si sincronizza reattivamente quando cambia lastDbModifiedTimestampFlow e persiste i filtri`() = runTest(dispatcher) {
        val base = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val cachedExpansions = listOf(
            BggExpansion(309116, "Agora", base.bggId, "https://boardgamegeek.com/boardgameexpansion/309116"),
        )
        val store = FakeStore(
            CachedBggCollection("username", listOf(base), 123L, "token", cachedExpansions, true),
        )
        val repository = FakeListingRepository()
        val viewModel = BggCollectionViewModel(FakeApi(Result.success(listOf(base))), store, repository)
        advanceUntilIdle()

        assertEquals(0, (viewModel.state.value as BggCollectionUiState.Content).gamesWithAvailableExpansionsCount)

        // Simula aggiornamento cache DB da un altro tab
        repository.preorders = listOf(
            IncomingItem(
                key = "game:309116",
                title = "Agora",
                imageUrl = null,
                releaseDate = LocalDate.now().plusDays(10),
                kind = ItemKind.UPCOMING,
                game = Game(309116, "Agora", "expansion", 309116, null, null, null),
                offers = emptyList(),
            ),
        )
        repository.dbTimestampFlow.value = 200L
        advanceUntilIdle()

        val updated = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(1, updated.gamesWithAvailableExpansionsCount)
        assertEquals(ExpansionAvailabilityType.PREORDER, updated.expansionAvailabilityById[309116]?.type)

        // Verifica persistenza e reset filtri nel ViewModel
        viewModel.setSearchQuery("wonders")
        viewModel.setShowBaseGames(false)
        viewModel.setShowExpansionPills(false)
        assertEquals("wonders", viewModel.searchQuery.value)
        assertEquals(false, viewModel.showBaseGames.value)
        assertEquals(false, viewModel.showExpansionPills.value)

        viewModel.resetFilters()
        assertEquals(true, viewModel.showBaseGames.value)
        assertEquals(true, viewModel.showExpansionPills.value)
        assertEquals(false, viewModel.onlyWithExpansionDot.value)

        viewModel.logout()
        assertEquals("", viewModel.searchQuery.value)
    }

    @Test
    fun `espansioni possedute in lista non attivano il pallino ne il contatore filtro`() = runTest(dispatcher) {
        val baseWithOwnedOnly = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val ownedAgora = game.copy(
            bggId = 309116,
            name = "7 Wonders Duel: Agora",
            kind = "boardgameexpansion",
            expandsBggId = baseWithOwnedOnly.bggId,
        )
        val baseWithUnowned = game.copy(bggId = 42, name = "The Old King's Crown")
        val api = FakeApi(Result.success(listOf(baseWithOwnedOnly, ownedAgora, baseWithUnowned))).apply {
            expansionsResult = Result.success(
                listOf(
                    BggExpansion(309116, "7 Wonders Duel: Agora", baseWithOwnedOnly.bggId, "https://boardgamegeek.com/boardgameexpansion/309116"),
                    BggExpansion(999, "Nuova Espansione Non Posseduta", baseWithUnowned.bggId, "https://boardgamegeek.com/boardgameexpansion/999"),
                ),
            )
        }
        val repository = FakeListingRepository().apply {
            preorders = listOf(
                IncomingItem(
                    key = "game:309116",
                    title = "7 Wonders Duel: Agora",
                    imageUrl = null,
                    releaseDate = LocalDate.now().plusDays(10),
                    kind = ItemKind.UPCOMING,
                    game = Game(309116, "7 Wonders Duel: Agora", "expansion", 309116, null, null, null),
                    offers = emptyList(),
                ),
            )
            news = listOf(
                IncomingItem(
                    key = "game:999",
                    title = "Nuova Espansione Non Posseduta",
                    imageUrl = null,
                    releaseDate = null,
                    kind = ItemKind.NEW_UNDATED,
                    game = Game(999, "Nuova Espansione Non Posseduta", "expansion", 999, null, null, null),
                    offers = emptyList(),
                ),
            )
        }
        val viewModel = BggCollectionViewModel(api, FakeStore(), repository)

        viewModel.connect("username", "token")
        advanceUntilIdle()

        val state = viewModel.state.value as BggCollectionUiState.Content
        assertTrue(!state.hasAvailableExpansion(baseWithOwnedOnly.bggId))
        assertTrue(state.hasAvailableExpansion(baseWithUnowned.bggId))
        assertEquals(1, state.gamesWithAvailableExpansionsCount)
    }

    @Test
    fun `si sincronizza reattivamente quando cambia catalogRevisionFlow`() = runTest(dispatcher) {
        val base = game.copy(bggId = 173346, name = "7 Wonders Duel")
        val cachedExpansions = listOf(
            BggExpansion(309116, "Agora", base.bggId, "https://boardgamegeek.com/boardgameexpansion/309116"),
        )
        val store = FakeStore(
            CachedBggCollection("username", listOf(base), 123L, "token", cachedExpansions, true),
        )
        val repository = FakeListingRepository()
        val viewModel = BggCollectionViewModel(FakeApi(Result.success(listOf(base))), store, repository)
        advanceUntilIdle()

        assertEquals(0, (viewModel.state.value as BggCollectionUiState.Content).gamesWithAvailableExpansionsCount)

        repository.news = listOf(
            IncomingItem(
                key = "game:309116",
                title = "Agora",
                imageUrl = null,
                releaseDate = null,
                kind = ItemKind.NEW_UNDATED,
                game = Game(309116, "Agora", "expansion", 309116, null, null, null),
                offers = emptyList(),
            ),
        )
        repository.catalogRevision.value = 1L
        advanceUntilIdle()

        val updated = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(1, updated.gamesWithAvailableExpansionsCount)
        assertEquals(ExpansionAvailabilityType.NEWS, updated.expansionAvailabilityById[309116]?.type)
    }

    @Test
    fun `ordinamento e toggle drawer espansioni aggiornano lo stato`() = runTest(dispatcher) {
        val base = game.copy(bggId = 42, name = "Ark Nova")
        val cachedExpansions = listOf(
            BggExpansion(501, "Marine Worlds", 42, "https://boardgamegeek.com/boardgameexpansion/501"),
        )
        val store = FakeStore(
            CachedBggCollection("username", listOf(base), 123L, "token", cachedExpansions, true),
        )
        val viewModel = BggCollectionViewModel(FakeApi(Result.success(listOf(base))), store, FakeListingRepository())
        advanceUntilIdle()

        assertEquals(CollectionSortOption.EXPANSIONS_FIRST, viewModel.sortOption.value)
        viewModel.setSortOption(CollectionSortOption.RATING_DESC)
        assertEquals(CollectionSortOption.RATING_DESC, viewModel.sortOption.value)

        viewModel.toggleGameExpansions(base.bggId, ExpansionOwnership.NOT_OWNED)
        var content = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(setOf(ExpansionOwnership.NOT_OWNED), content.expandedSections[base.bggId])

        viewModel.selectExpansionTab(base.bggId, ExpansionOwnership.OWNED)
        content = viewModel.state.value as BggCollectionUiState.Content
        assertEquals(setOf(ExpansionOwnership.OWNED), content.expandedSections[base.bggId])

        viewModel.toggleGameExpansions(base.bggId, ExpansionOwnership.NOT_OWNED)
        content = viewModel.state.value as BggCollectionUiState.Content
        assertTrue(content.expandedSections[base.bggId].orEmpty().isEmpty())

        viewModel.resetFilters()
        assertEquals(CollectionSortOption.EXPANSIONS_FIRST, viewModel.sortOption.value)
    }

    @Test
    fun `sortExpansionsForDrawer mette in cima le espansioni presenti in store prima dell ordine alfabetico`() {
        val alphaNotInStore = BggLink(1, "Alpha Expansion", null)
        val deltaNotInStore = BggLink(2, "Delta Expansion", null)
        val zetaInStore = BggLink(3, "Zeta Expansion", null)
        val omegaInStoreDiscount = BggLink(4, "Omega Expansion", null)
        val betaPreorder = BggLink(5, "Beta Preorder", null)
        val gammaNews = BggLink(6, "Gamma News", null)

        fun item(bggId: Int, title: String, dropPct: Double? = null) = IncomingItem(
            key = "game:$bggId",
            title = title,
            imageUrl = null,
            releaseDate = null,
            kind = ItemKind.NEW_UNDATED,
            game = Game(bggId.toLong(), title, "boardgameexpansion", bggId, null, null, null),
            offers = listOf(
                Offer(
                    sourceId = "s1",
                    sourceName = "Store",
                    price = Price(19.90, "EUR"),
                    url = "https://example.com/$bggId",
                    availability = "Disponibile",
                    releaseDate = null,
                    listingId = bggId.toLong(),
                    priceDropPct = dropPct,
                ),
            ),
        )

        val newsItem = item(6, "Gamma News")
        val preorderItem = item(5, "Beta Preorder")
        val zetaItem = item(3, "Zeta Expansion")
        val omegaItem = item(4, "Omega Expansion", dropPct = 15.0)

        val sorted = sortExpansionsForDrawer(
            expansions = listOf(alphaNotInStore, betaPreorder, deltaNotInStore, gammaNews, omegaInStoreDiscount, zetaInStore),
            expansionAvailabilityById = mapOf(
                6 to ExpansionAvailability(newsItem, ExpansionAvailabilityType.NEWS),
                5 to ExpansionAvailability(preorderItem, ExpansionAvailabilityType.PREORDER),
            ),
            listingsByBggId = mapOf(
                3 to zetaItem,
                4 to omegaItem,
                5 to preorderItem,
                6 to newsItem,
            ),
        )

        assertEquals(
            listOf(6, 5, 4, 3, 1, 2),
            sorted.map { it.bggId },
        )
    }
}
