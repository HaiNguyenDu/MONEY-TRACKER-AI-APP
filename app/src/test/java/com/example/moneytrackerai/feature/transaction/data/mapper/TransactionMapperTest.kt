package com.example.moneytrackerai.feature.transaction.data.mapper

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionMapperTest {

    @Test
    fun `transaction maps nested category display name as visible category label`() {
        val json = JsonParser.parseString(
            """
            {
              "data": [
                {
                  "id": "transaction-1",
                  "amount": "120000",
                  "currencyCode": "VND",
                  "type": "expense",
                  "category": {
                    "id": "category-1",
                    "name": "food_and_drinks",
                    "displayName": "An uong",
                    "icon": "food_and_drinks"
                  },
                  "wallet": { "id": "wallet-1", "name": "Cash" },
                  "items": [
                    {
                      "id": "item-1",
                      "name": "Coffee",
                      "amount": "30000",
                      "category": {
                        "id": "category-2",
                        "name": "coffee",
                        "displayName": "Ca phe",
                        "icon": "coffee"
                      }
                    }
                  ]
                }
              ]
            }
            """.trimIndent()
        )

        val transaction = json.toTransactionList().single().toDomain()

        assertEquals("An uong", transaction.title)
        assertEquals("An uong", transaction.categoryName)
        assertEquals("Ca phe", transaction.items.single().categoryName)
    }
}
