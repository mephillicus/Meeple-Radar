package com.meepleradar.ui.incoming

import com.meepleradar.data.model.Action
import com.meepleradar.data.model.AvailabilityStatus
import com.meepleradar.data.model.GameSavePreview
import com.meepleradar.data.model.IncomingItem
import com.meepleradar.data.model.ItemKind
import com.meepleradar.data.model.Offer
import com.meepleradar.data.model.Price
import com.meepleradar.data.model.Source
import com.meepleradar.data.model.SourceAdditionCount
import com.meepleradar.data.model.SyncMode
import com.meepleradar.data.model.SyncReport
import com.meepleradar.data.repo.ListingRepository
import com.meepleradar.ui.components.SyncProgressState
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
class IncomingViewModelTest {

    private val today = LocalDate.of(2026, 10, 17)
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeRepo(
        private val incomingItems: List<IncomingItem> = emptyList(),
        private val favoriteItems: List<IncomingItem> = emptyList(),
        private val failure: Throwable? = null,
        private val actionFailure: Throwable? = null,
        private var pendingSyncReport: SyncReport? = null,
    ) : ListingRepository {
        val actions = mutableListOf<Pair<String, Action>>()

        override suspend fun incoming(today: LocalDate, sourceIds: Set<String>?, includeUndated: Boolean, includePriceless: Boolean, forceRefresh: Boolean, onProgress: ((Int, String) -> Unit)?): List<IncomingItem> {
            failure?.let { throw it }
            if (forceRefresh) {
                onProgress?.invoke(40, "Connessione a Supabase…")
                onProgress?.invoke(100, "Sincronizzazione completata!")
            }
            return incomingItems
        }

        override fun consumeLastSyncReport(): SyncReport? {
            val report = pendingSyncReport
            pendingSyncReport = null
            return report
        }

        override suspend fun favorites(today: LocalDate, sourceIds: Set<String>?, includeUndated: Boolean, includePriceless: Boolean, forceRefresh: Boolean, onProgress: ((Int, String) -> Unit)?): List<IncomingItem> {
            failure?.let { throw it }
            return favoriteItems
        }

        override suspend fun sources(): List<Source> = emptyList()

        override suspend fun setAction(key: String, action: Action) {
            actionFailure?.let { throw it }
            actions += key to action
        }

        override suspend fun previewGameSave(item: IncomingItem): GameSavePreview = GameSavePreview()

        override suspend fun saveGameToDatabase(item: IncomingItem, selectedListingIdsToLink: List<Long>): Long? {
            // No-op per test
            return null
        }

        override fun lastDbModifiedTimestamp(): Long = 0L

        override fun newlyAddedCount(): Int = 0

        override fun newlyAddedCountFlow(): StateFlow<Int> = MutableStateFlow(0)

        override fun preorderCount(): Int = 0

        override suspend fun newsItems(today: LocalDate): List<IncomingItem> = emptyList()

        override suspend fun preorderItems(today: LocalDate): List<IncomingItem> = emptyList()

        override suspend fun findItem(key: String, today: LocalDate): IncomingItem? = (incomingItems + favoriteItems).firstOrNull { it.key == key }
    }

    private fun item(key: String, title: String) = IncomingItem(
        key = key,
        title = title,
        imageUrl = null,
        releaseDate = null,
        kind = ItemKind.NEW_UNDATED,
        game = null,
        offers = emptyList(),
    )

    @Test
    fun `refresh passa da Loading a Content con gli item`() = runTest(dispatcher) {
        val item = item("game:5", "Catan")
        val viewModel = IncomingViewModel(
            repo = FakeRepo(incomingItems = listOf(item), favoriteItems = listOf(item)),
            today = today,
        )

        viewModel.refresh()
        assertEquals(IncomingUiState.Loading, viewModel.state.value)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is IncomingUiState.Content)
        state as IncomingUiState.Content
        assertEquals(listOf("game:5"), state.items.map { it.key })
        assertEquals(setOf("game:5"), state.favorites)

        viewModel.refresh()
        assertEquals(IncomingUiState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertTrue(viewModel.state.value is IncomingUiState.Content)
    }

    @Test
    fun `errore della repository produce Error con messaggio leggibile`() = runTest(dispatcher) {
        val viewModel = IncomingViewModel(
            repo = FakeRepo(failure = IOException("connessione assente")),
            today = today,
        )

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is IncomingUiState.Error)
        assertEquals("connessione assente", (state as IncomingUiState.Error).message)
    }

    @Test
    fun `errore senza messaggio produce Error con messaggio di default`() = runTest(dispatcher) {
        val viewModel = IncomingViewModel(repo = FakeRepo(failure = RuntimeException()), today = today)

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals("Errore di rete", (viewModel.state.value as IncomingUiState.Error).message)
    }

    @Test
    fun `toggleFavorite chiama setAction FAVORITE e aggiorna favorites`() = runTest(dispatcher) {
        val item = item("game:5", "Catan")
        val repo = FakeRepo(incomingItems = listOf(item), favoriteItems = emptyList())
        val viewModel = IncomingViewModel(repo, today)
        viewModel.refresh()
        advanceUntilIdle()

        viewModel.toggleFavorite(item)
        advanceUntilIdle()

        assertEquals(listOf("game:5" to Action.FAVORITE), repo.actions)
        assertEquals(setOf("game:5"), (viewModel.state.value as IncomingUiState.Content).favorites)

        viewModel.toggleFavorite(item)
        advanceUntilIdle()

        assertEquals(
            listOf("game:5" to Action.FAVORITE, "game:5" to Action.UNFAVORITED),
            repo.actions,
        )
        assertTrue((viewModel.state.value as IncomingUiState.Content).favorites.isEmpty())
    }

    @Test
    fun `errore nel salvataggio preferito viene mostrato`() = runTest(dispatcher) {
        val item = item("game:5", "Catan")
        val viewModel = IncomingViewModel(
            repo = FakeRepo(incomingItems = listOf(item), actionFailure = IOException("salvataggio fallito")),
            today = today,
        )
        viewModel.refresh()
        advanceUntilIdle()

        viewModel.toggleFavorite(item)
        advanceUntilIdle()

        assertEquals(IncomingUiState.Error("salvataggio fallito"), viewModel.state.value)
    }

    @Test
    fun `ignore chiama setAction IGNORED e rimuove l item`() = runTest(dispatcher) {
        val item = item("game:5", "Catan")
        val repo = FakeRepo(incomingItems = listOf(item))
        val viewModel = IncomingViewModel(repo, today)
        viewModel.refresh()
        advanceUntilIdle()

        viewModel.ignore(item)
        advanceUntilIdle()

        assertEquals(listOf("game:5" to Action.IGNORED), repo.actions)
        assertTrue((viewModel.state.value as IncomingUiState.Content).items.isEmpty())
    }

    @Test
    fun `applyFilters e resetFilters aggiornano lo stato dei filtri e fanno il refresh`() = runTest(dispatcher) {
        val viewModel = IncomingViewModel(repo = FakeRepo(), today = today)
        assertEquals(false, viewModel.hideUndated.value)
        assertEquals(null, viewModel.selectedSources.value)

        viewModel.applyFilters(sourceIds = setOf("s1"), hideUndated = true)
        assertEquals(true, viewModel.hideUndated.value)
        assertEquals(setOf("s1"), viewModel.selectedSources.value)

        viewModel.resetFilters()
        assertEquals(false, viewModel.hideUndated.value)
        assertEquals(null, viewModel.selectedSources.value)
        assertEquals(AvailabilityStatus.entries.toSet(), viewModel.selectedAvailability.value)
    }

    @Test
    fun `filtro disponibilita mostra solo i giochi con un offerta dello stato selezionato`() = runTest(dispatcher) {
        val available = item("game:1", "Disponibile").copy(
            offers = listOf(Offer("s1", "Store", Price(20.0, "EUR"), "url1", "InStock")),
        )
        val preorder = item("game:2", "Preordine").copy(
            offers = listOf(Offer("s2", "Store", Price(30.0, "EUR"), "url2", "http://schema.org/PreOrder")),
        )
        val viewModel = IncomingViewModel(repo = FakeRepo(incomingItems = listOf(available, preorder)), today = today)
        advanceUntilIdle()

        viewModel.applyFilters(
            sourceIds = null,
            hideUndated = false,
            availability = setOf(AvailabilityStatus.PREORDER),
        )

        val state = viewModel.state.value as IncomingUiState.Content
        assertEquals(listOf("game:2"), state.items.map { it.key })
    }

    @Test
    fun `refresh espone il riepilogo delle aggiunte per fonte e dismissSyncSummary lo chiude`() = runTest(dispatcher) {
        val report = SyncReport(
            totalAdded = 3,
            addedBySource = listOf(
                SourceAdditionCount("s1", "DungeonDice", 2),
                SourceAdditionCount("s2", "MagicMerchant", 1),
            ),
            updatedCount = 1,
            syncMode = SyncMode.INCREMENTAL,
            timestampMs = 1_776_672_000_000L,
        )
        val viewModel = IncomingViewModel(
            repo = FakeRepo(
                incomingItems = listOf(item("game:1", "Catan")),
                pendingSyncReport = report,
            ),
            today = today,
        )
        advanceUntilIdle()
        assertEquals(null, viewModel.syncSummary.value)

        viewModel.refresh(showLoadingState = false)
        advanceUntilIdle()

        assertEquals(SyncProgressState.Finished, viewModel.syncProgress.value)
        assertEquals(report, viewModel.syncSummary.value)
        assertEquals(report, viewModel.latestSyncSummary.value)

        viewModel.dismissSyncSummary()
        assertEquals(null, viewModel.syncSummary.value)
        assertEquals(report, viewModel.latestSyncSummary.value)

        viewModel.showLatestSyncSummary()
        assertEquals(report, viewModel.syncSummary.value)

        viewModel.dismissSyncSummary()
        assertEquals(null, viewModel.syncSummary.value)
        assertEquals(report, viewModel.latestSyncSummary.value)
    }
}
