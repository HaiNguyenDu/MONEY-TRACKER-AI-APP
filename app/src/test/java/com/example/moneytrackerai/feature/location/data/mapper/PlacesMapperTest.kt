package com.example.moneytrackerai.feature.location.data.mapper

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocationSource
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacesMapperTest {
    @Test
    fun `autocomplete dto maps to place suggestions`() {
        val json = JsonParser.parseString(
            """
            {
              "data": {
                "suggestions": [
                  {
                    "placeId": "place-1",
                    "name": "WinMart Nguyễn Văn Linh",
                    "address": "123 Nguyễn Văn Linh, Đà Nẵng",
                    "description": "WinMart Nguyễn Văn Linh, Đà Nẵng",
                    "provider": "goong"
                  }
                ]
              }
            }
            """.trimIndent(),
        )

        val suggestions = json.toPlaceSuggestions()

        assertEquals(1, suggestions.size)
        assertEquals("place-1", suggestions.first().placeId)
        assertEquals("WinMart Nguyễn Văn Linh", suggestions.first().name)
        assertEquals("goong", suggestions.first().provider)
    }

    @Test
    fun `detail dto maps to manual search transaction location`() {
        val json = JsonParser.parseString(
            """
            {
              "data": {
                "place": {
                  "placeId": "place-1",
                  "placeName": "WinMart",
                  "address": "Đà Nẵng",
                  "latitude": 16.0471,
                  "longitude": 108.2068,
                  "provider": "goong"
                }
              }
            }
            """.trimIndent(),
        )

        val result = json.toTransactionLocationResult()

        assertTrue(result is AppResult.Success)
        val location = (result as AppResult.Success).data
        assertEquals(TransactionLocationSource.MANUAL_SEARCH, location.source)
        assertEquals("WinMart", location.placeName)
        assertEquals(16.0471, location.latitude, 0.0001)
        assertEquals(108.2068, location.longitude, 0.0001)
    }

    @Test
    fun `invalid coordinates are rejected`() {
        val json = JsonParser.parseString(
            """
            {
              "data": {
                "place": {
                  "placeId": "place-1",
                  "name": "Invalid",
                  "latitude": 120.0,
                  "longitude": 108.0
                }
              }
            }
            """.trimIndent(),
        )

        val result = json.toTransactionLocationResult()

        assertTrue(result is AppResult.Error)
    }
}
