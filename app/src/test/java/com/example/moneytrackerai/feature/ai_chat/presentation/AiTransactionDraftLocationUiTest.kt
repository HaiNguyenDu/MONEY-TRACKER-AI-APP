package com.example.moneytrackerai.feature.ai_chat.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTransactionDraftLocationUiTest {

    @Test
    fun hasValidCoordinates_returnsFalseWhenLatitudeIsNull() {
        val location = location(latitude = null, longitude = 108.2208)

        assertFalse(location.hasValidCoordinates())
    }

    @Test
    fun hasValidCoordinates_returnsFalseWhenLongitudeIsNull() {
        val location = location(latitude = 16.0471, longitude = null)

        assertFalse(location.hasValidCoordinates())
    }

    @Test
    fun hasValidCoordinates_returnsFalseWhenLatitudeIsOutOfRange() {
        val location = location(latitude = 91.0, longitude = 108.2208)

        assertFalse(location.hasValidCoordinates())
    }

    @Test
    fun hasValidCoordinates_returnsFalseWhenLongitudeIsOutOfRange() {
        val location = location(latitude = 16.0471, longitude = 181.0)

        assertFalse(location.hasValidCoordinates())
    }

    @Test
    fun hasValidCoordinates_returnsTrueForValidDaNangCoordinates() {
        val location = location(latitude = 16.0471, longitude = 108.2208)

        assertTrue(location.hasValidCoordinates())
    }

    @Test
    fun displayLabel_mapsKnownSources() {
        assertEquals("Selected manually", TransactionLocationSourceUi.MANUAL_SEARCH.displayLabel())
        assertEquals("From AI message", TransactionLocationSourceUi.AI_TEXT_EXTRACTED.displayLabel())
        assertEquals("From bill", TransactionLocationSourceUi.BILL_EXTRACTED.displayLabel())
        assertEquals("Location", (null as TransactionLocationSourceUi?).displayLabel())
    }

    @Test
    fun transactionDraftLocationVisibility_expandedWithValidLocationShowsMap() {
        val draft = draft(location = location(latitude = 16.0471, longitude = 108.2208))

        val visibility = transactionDraftLocationVisibility(
            expanded = true,
            draft = draft,
            showLocation = true,
        )

        assertFalse(visibility.showCollapsedLine)
        assertTrue(visibility.showExpandedSection)
        assertTrue(visibility.showMapPreview)
    }

    @Test
    fun transactionDraftLocationVisibility_collapsedWithValidLocationHidesMap() {
        val draft = draft(location = location(latitude = 16.0471, longitude = 108.2208))

        val visibility = transactionDraftLocationVisibility(
            expanded = false,
            draft = draft,
            showLocation = true,
        )

        assertTrue(visibility.showCollapsedLine)
        assertFalse(visibility.showExpandedSection)
        assertFalse(visibility.showMapPreview)
    }

    @Test
    fun transactionDraftLocationVisibility_expandedWithNullLocationHidesMap() {
        val visibility = transactionDraftLocationVisibility(
            expanded = true,
            draft = draft(location = null),
            showLocation = true,
        )

        assertFalse(visibility.showCollapsedLine)
        assertFalse(visibility.showExpandedSection)
        assertFalse(visibility.showMapPreview)
    }

    private fun location(
        latitude: Double?,
        longitude: Double?,
        source: TransactionLocationSourceUi? = TransactionLocationSourceUi.BILL_EXTRACTED,
    ): AiTransactionDraftLocationUiModel {
        return AiTransactionDraftLocationUiModel(
            placeName = "WinMart Da Nang",
            address = "Da Nang",
            latitude = latitude,
            longitude = longitude,
            source = source,
        )
    }

    private fun draft(
        location: AiTransactionDraftLocationUiModel?,
    ): AiTransactionDraftUiModel {
        return AiTransactionDraftUiModel(
            id = "draft-1",
            title = "Receipt draft",
            merchantName = "WinMart",
            type = "expense",
            amount = "120000",
            amountText = "120,000 VND",
            currencyCode = "VND",
            dateText = "31/05/2026",
            walletId = "wallet-1",
            walletName = "Cash",
            categoryId = "category-1",
            categoryName = "Food",
            categoryDisplayName = "Food",
            note = null,
            imageUrls = emptyList(),
            itemCount = 0,
            itemsTotalText = null,
            items = emptyList(),
            needsReview = false,
            confidence = 0.92,
            placeName = location?.placeName,
            address = location?.address,
            source = "scan_bill",
            uploadId = null,
            imageUrl = null,
            location = location,
        )
    }
}
