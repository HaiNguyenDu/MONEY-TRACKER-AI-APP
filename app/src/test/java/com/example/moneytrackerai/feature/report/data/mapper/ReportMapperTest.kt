package com.example.moneytrackerai.feature.report.data.mapper

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportMapperTest {

    @Test
    fun `report overview maps localized top expense category display name`() {
        val json = JsonParser.parseString(
            """
            {
              "data": {
                "currencyCode": "VND",
                "totalExpense": "500000",
                "topExpenseCategory": {
                  "id": "food",
                  "name": "food_and_drinks",
                  "displayName": "An uong",
                  "amount": "500000"
                }
              }
            }
            """.trimIndent()
        )

        val overview = json.toReportOverviewResponseDto().toDomain()

        assertEquals("An uong", overview.topExpenseCategory?.name)
    }

    @Test
    fun `report category list maps category display name`() {
        val json = JsonParser.parseString(
            """
            {
              "data": [
                {
                  "categoryName": "coffee",
                  "categoryDisplayName": "Ca phe",
                  "amount": "80000",
                  "percent": 40
                }
              ]
            }
            """.trimIndent()
        )

        val category = json.toReportCategoryListDto().single().toDomain()

        assertEquals("Ca phe", category.name)
    }
}
