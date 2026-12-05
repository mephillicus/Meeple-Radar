package com.meepleradar.ui.components

import com.meepleradar.data.model.SyncChangeKind
import com.meepleradar.data.model.SyncChangedOffer
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncUiTest {

    @Test
    fun `filtro fonte limita entrambe le liste alla fonte scelta`() {
        val sourceOneOffer = SyncChangedOffer(
            itemKey = "game:1",
            title = "Catan",
            sourceId = "s1",
            sourceName = "Fonte Uno",
            changeSummary = "Prezzo aggiornato",
            changeKind = SyncChangeKind.PRICE_DROP,
        )
        val sourceTwoOffer = SyncChangedOffer(
            itemKey = "game:2",
            title = "Dune",
            sourceId = "s2",
            sourceName = "Fonte Due",
            changeSummary = "Disponibilità aggiornata",
            changeKind = SyncChangeKind.AVAILABILITY,
        )
        val addedItems = listOf(sourceOneOffer, sourceTwoOffer)
        val updatedItems = listOf(sourceTwoOffer, sourceOneOffer)

        assertEquals(listOf(sourceTwoOffer), filterSyncChangesBySource(addedItems, "s2"))
        assertEquals(listOf(sourceOneOffer), filterSyncChangesBySource(updatedItems, "s1"))
        assertEquals(addedItems, filterSyncChangesBySource(addedItems, null))
    }
}
