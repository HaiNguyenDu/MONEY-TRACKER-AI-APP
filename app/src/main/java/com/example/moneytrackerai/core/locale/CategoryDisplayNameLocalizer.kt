package com.example.moneytrackerai.core.locale

object CategoryDisplayNameLocalizer {
    fun localize(
        stableName: String?,
        displayName: String?,
        iconKey: String?,
        locale: String?,
    ): String {
        val fallback = displayName.takeIfNotBlank() ?: stableName.takeIfNotBlank().orEmpty()
        val backendLocale = BackendLocale.fromLanguageCode(locale)
        return when (backendLocale) {
            "vi-VN" -> vietnameseNameFor(stableName, displayName, iconKey) ?: fallback
            "en-US" -> englishNameFor(stableName, displayName, iconKey) ?: fallback
            else -> fallback
        }
    }

    private fun vietnameseNameFor(
        stableName: String?,
        displayName: String?,
        iconKey: String?,
    ): String? {
        val displayNameValue = displayName.takeIfNotBlank()
        val displayNameTranslation = displayNameValue
            ?.normalizedKey()
            ?.let(VietnameseNamesByName::get)
        if (displayNameTranslation != null) return displayNameTranslation
        if (displayNameValue != null) return displayNameValue

        val candidates = listOf(stableName).mapNotNull { it.normalizedKey() }
        return candidates.firstNotNullOfOrNull(VietnameseNamesByName::get)
            ?: iconKey.normalizedKey()?.let(VietnameseNamesByIcon::get)
    }

    private fun englishNameFor(
        stableName: String?,
        displayName: String?,
        iconKey: String?,
    ): String? {
        val displayNameValue = displayName.takeIfNotBlank()
        val displayNameTranslation = displayNameValue
            ?.normalizedKey()
            ?.let(EnglishNamesByName::get)
        if (displayNameTranslation != null) return displayNameTranslation
        if (displayNameValue != null) return displayNameValue

        val candidates = listOf(stableName).mapNotNull { it.normalizedKey() }
        return candidates.firstNotNullOfOrNull(EnglishNamesByName::get)
            ?: iconKey.normalizedKey()?.let(EnglishNamesByIcon::get)
    }

    private fun String?.takeIfNotBlank(): String? {
        return this?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun String?.normalizedKey(): String? {
        return takeIfNotBlank()
            ?.lowercase()
            ?.replace("&", "and")
            ?.replace("_", " ")
            ?.replace("-", " ")
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
    }

    private val VietnameseNamesByName = mapOf(
        "allowance" to "Trợ cấp",
        "bills" to "Hóa đơn & tiện ích",
        "bills and utilities" to "Hóa đơn & tiện ích",
        "business" to "Kinh doanh",
        "childcare" to "Chăm sóc trẻ",
        "clothes" to "Quần áo",
        "clothing" to "Quần áo",
        "collect debt" to "Thu nợ",
        "cosmetic" to "Mỹ phẩm",
        "donation" to "Quyên góp",
        "education" to "Giáo dục",
        "education and growth" to "Giáo dục & phát triển",
        "entertainment" to "Giải trí",
        "family" to "Gia đình",
        "family and pets" to "Gia đình & thú cưng",
        "family support" to "Hỗ trợ gia đình",
        "finance and obligations" to "Tài chính & nghĩa vụ",
        "fitness" to "Thể dục",
        "food" to "Ăn uống",
        "food and drinks" to "Ăn uống",
        "food and living" to "Ăn uống & sinh hoạt",
        "gift" to "Quà tặng",
        "gifts and other income" to "Quà tặng & thu nhập khác",
        "groceries" to "Đi chợ",
        "healthcare" to "Y tế",
        "home and bills" to "Nhà ở & hóa đơn",
        "housing" to "Nhà ở",
        "insurance" to "Bảo hiểm",
        "investment" to "Đầu tư",
        "investment and returns" to "Đầu tư & lợi nhuận",
        "loan" to "Khoản vay",
        "medical" to "Y tế",
        "other" to "Khác",
        "other categories" to "Danh mục khác",
        "other category" to "Danh mục khác",
        "other expense" to "Chi tiêu khác",
        "other income" to "Thu nhập khác",
        "personal care" to "Chăm sóc cá nhân",
        "pets" to "Thú cưng",
        "phone" to "Điện thoại",
        "revenue" to "Doanh thu",
        "salary" to "Lương",
        "savings" to "Tiết kiệm",
        "shopping" to "Mua sắm",
        "subscriptions" to "Đăng ký dịch vụ",
        "taxes" to "Thuế",
        "transport" to "Di chuyển",
        "transportation" to "Di chuyển",
        "travel" to "Du lịch",
        "utilities" to "Tiện ích",
        "work and business" to "Công việc & kinh doanh",
    )

    private val VietnameseNamesByIcon = mapOf(
        "allowance" to "Trợ cấp",
        "bill" to "Hóa đơn & tiện ích",
        "bills" to "Hóa đơn & tiện ích",
        "business" to "Kinh doanh",
        "childcare 2" to "Chăm sóc trẻ",
        "clothes" to "Quần áo",
        "collect debt" to "Thu nợ",
        "cosmetic" to "Mỹ phẩm",
        "donation" to "Quyên góp",
        "education" to "Giáo dục",
        "entertainment" to "Giải trí",
        "family" to "Gia đình",
        "family support" to "Hỗ trợ gia đình",
        "fit" to "Thể dục",
        "fitness" to "Thể dục",
        "food" to "Ăn uống",
        "food and drinks" to "Ăn uống",
        "gift" to "Quà tặng",
        "groceries" to "Đi chợ",
        "groceries 1" to "Ăn uống & sinh hoạt",
        "groceries 2" to "Đi chợ",
        "healthcare" to "Y tế",
        "housing" to "Nhà ở",
        "insurance" to "Bảo hiểm",
        "investment" to "Đầu tư",
        "loan" to "Khoản vay",
        "loan 2" to "Tài chính & nghĩa vụ",
        "medical" to "Y tế",
        "other" to "Khác",
        "other categories" to "Danh mục khác",
        "other expense" to "Chi tiêu khác",
        "other income" to "Thu nhập khác",
        "personal care" to "Chăm sóc cá nhân",
        "pets" to "Thú cưng",
        "pets 2" to "Gia đình & thú cưng",
        "phone" to "Điện thoại",
        "revenue" to "Doanh thu",
        "revenue 2" to "Công việc & kinh doanh",
        "salary" to "Lương",
        "savings" to "Tiết kiệm",
        "shopping" to "Mua sắm",
        "subscriptions" to "Đăng ký dịch vụ",
        "taxes" to "Thuế",
        "transportation" to "Di chuyển",
        "travel" to "Du lịch",
        "utilities" to "Tiện ích",
    )

    private val EnglishNamesByName = mapOf(
        "bill" to "Bills & Utilities",
        "bills" to "Bills & Utilities",
        "food" to "Food & Drinks",
        "food and drinks" to "Food & Drinks",
        "transport" to "Transportation",
    )

    private val EnglishNamesByIcon = mapOf(
        "bill" to "Bills & Utilities",
        "bills" to "Bills & Utilities",
        "food" to "Food & Drinks",
        "food and drinks" to "Food & Drinks",
        "transportation" to "Transportation",
    )
}
