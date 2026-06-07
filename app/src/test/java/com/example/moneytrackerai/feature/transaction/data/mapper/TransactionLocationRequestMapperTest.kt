package com.example.moneytrackerai.feature.transaction.data.mapper

import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocationSource
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.google.gson.JsonNull
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionLocationRequestMapperTest {
    @Test
    fun `create mode with location maps location object in request`() {
        val request = createDraft(location = location()).toRequestDto()

        val locationJson = request.location?.asJsonObject
        assertNull(request.placeId)
        assertEquals(16.0471, locationJson?.get("latitude")?.asDouble ?: 0.0, 0.0001)
        assertEquals(108.2068, locationJson?.get("longitude")?.asDouble ?: 0.0, 0.0001)
        assertEquals("place-1", locationJson?.get("externalPlaceId")?.asString)
        assertEquals("MANUAL_SEARCH", locationJson?.get("source")?.asString)
    }

    @Test
    fun `edit mode untouched location omits location from patch`() {
        val request = updateDraft(location = location(), touched = false).toRequestDto()

        assertNull(request.location)
        assertNull(request.locationId)
        assertNull(request.placeId)
    }

    @Test
    fun `edit mode changed location sends location object`() {
        val request = updateDraft(location = location(), touched = true).toRequestDto()

        assertTrue(request.location?.isJsonObject == true)
        assertNull(request.placeId)
        assertEquals("place-1", request.location?.asJsonObject?.get("externalPlaceId")?.asString)
    }

    @Test
    fun `edit mode cleared location sends location null`() {
        val request = updateDraft(location = null, touched = true).toRequestDto()

        assertEquals(JsonNull.INSTANCE, request.location)
    }

    private fun createDraft(location: TransactionLocation?): CreateTransactionDraft {
        return CreateTransactionDraft(
            title = "Coffee",
            description = null,
            type = TransactionType.Expense,
            amount = BigDecimal("50000"),
            currencyCode = "VND",
            date = "2026-06-04T00:00:00.000Z",
            note = null,
            imageUrls = emptyList(),
            isAiDetection = false,
            isExcludedFromReport = false,
            exchangeRate = null,
            rawAmount = null,
            rawCurrencyCode = null,
            walletId = "wallet-1",
            categoryId = "category-1",
            locationId = null,
            placeId = null,
            location = location,
            items = emptyList(),
        )
    }

    private fun updateDraft(
        location: TransactionLocation?,
        touched: Boolean,
    ): UpdateTransactionDraft {
        return UpdateTransactionDraft(
            transactionId = "transaction-1",
            title = "Coffee",
            description = null,
            type = TransactionType.Expense,
            amount = BigDecimal("50000"),
            currencyCode = "VND",
            date = "2026-06-04T00:00:00.000Z",
            note = null,
            imageUrls = emptyList(),
            uploadIds = emptyList(),
            isAiDetection = false,
            isExcludedFromReport = false,
            walletId = "wallet-1",
            categoryId = "category-1",
            locationId = "location-1",
            placeId = "place-1",
            location = location,
            isLocationTouched = touched,
            items = emptyList(),
        )
    }

    private fun location(): TransactionLocation {
        return TransactionLocation(
            latitude = 16.0471,
            longitude = 108.2068,
            placeName = "WinMart",
            address = "Đà Nẵng",
            externalPlaceId = "place-1",
            provider = "goong",
            source = TransactionLocationSource.MANUAL_SEARCH,
        )
    }
}
