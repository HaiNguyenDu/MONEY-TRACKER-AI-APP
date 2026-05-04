package com.example.moneytrackerai.core.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.moneytrackerai.R

enum class CategoryIcon(
    val key: String,
    @DrawableRes val drawableRes: Int,
    @StringRes val labelRes: Int,
    private val aliases: Set<String> = emptySet(),
) {
    ALLOWANCE("allowance", R.drawable.ic_category_allowance, R.string.category_icon_allowance),
    BILLS("bills", R.drawable.ic_category_bills, R.string.category_icon_bills, setOf("bill")),
    BUSINESS("business", R.drawable.ic_category_business, R.string.category_icon_business),
    CHILDCARE_2("childcare_2", R.drawable.ic_category_childcare_2, R.string.category_icon_childcare_2, setOf("childcare")),
    CLOTHES("clothes", R.drawable.ic_category_clothes, R.string.category_icon_clothes, setOf("clothing")),
    COLLECT_DEBT("collect_debt", R.drawable.ic_category_collect_debt, R.string.category_icon_collect_debt),
    COSMETIC("cosmetic", R.drawable.ic_category_cosmetic, R.string.category_icon_cosmetic),
    DONATION("donation", R.drawable.ic_category_donation, R.string.category_icon_donation),
    EDUCATION("education", R.drawable.ic_category_education, R.string.category_icon_education),
    ENTERTAINMENT("entertainment", R.drawable.ic_category_entertainment, R.string.category_icon_entertainment),
    FAMILY("family", R.drawable.ic_category_family, R.string.category_icon_family),
    FAMILY_SUPPORT("family_support", R.drawable.ic_category_family_support, R.string.category_icon_family_support),
    FIT("fit", R.drawable.ic_category_fit, R.string.category_icon_fit),
    FITNESS("fitness", R.drawable.ic_category_fitness, R.string.category_icon_fitness),
    FOOD_AND_DRINKS("food_and_drinks", R.drawable.ic_category_food_and_drinks, R.string.category_icon_food_and_drinks, setOf("food", "dining")),
    GIFT("gift", R.drawable.ic_category_gift, R.string.category_icon_gift),
    GROCERIES("groceries", R.drawable.ic_category_groceries, R.string.category_icon_groceries),
    GROCERIES_1("groceries_1", R.drawable.ic_category_groceries_1, R.string.category_icon_groceries_1),
    GROCERIES_2("groceries_2", R.drawable.ic_category_groceries_2, R.string.category_icon_groceries_2),
    HEALTHCARE("healthcare", R.drawable.ic_category_healthcare, R.string.category_icon_healthcare, setOf("health")),
    HOUSING("housing", R.drawable.ic_category_housing, R.string.category_icon_housing, setOf("home", "rent")),
    INSURANCE("insurance", R.drawable.ic_category_insurance, R.string.category_icon_insurance),
    INVESTMENT("investment", R.drawable.ic_category_investment, R.string.category_icon_investment),
    LOAN("loan", R.drawable.ic_category_loan, R.string.category_icon_loan),
    LOAN_2("loan_2", R.drawable.ic_category_loan_2, R.string.category_icon_loan_2),
    LOAN_3("loan_3", R.drawable.ic_category_loan_3, R.string.category_icon_loan_3),
    LOAN_4("loan_4", R.drawable.ic_category_loan_4, R.string.category_icon_loan_4),
    LOVE("love", R.drawable.ic_category_love, R.string.category_icon_love),
    MEDICAL("medical", R.drawable.ic_category_medical, R.string.category_icon_medical),
    OTHER_CATEGORIES("other_categories", R.drawable.ic_category_other_categories, R.string.category_icon_other_categories, setOf("other", "other_category")),
    OTHER_EXPENSE("other_expense", R.drawable.ic_category_other_expense, R.string.category_icon_other_expense),
    OTHER_INCOME("other_income", R.drawable.ic_category_other_income, R.string.category_icon_other_income),
    PERSONAL_CARE("personal_care", R.drawable.ic_category_personal_care, R.string.category_icon_personal_care),
    PETS("pets", R.drawable.ic_category_pets, R.string.category_icon_pets),
    PETS_2("pets_2", R.drawable.ic_category_pets_2, R.string.category_icon_pets_2),
    PHONE("phone", R.drawable.ic_category_phone, R.string.category_icon_phone, setOf("mobile")),
    REVENUE("revenue", R.drawable.ic_category_revenue, R.string.category_icon_revenue, setOf("income")),
    REVENUE_2("revenue_2", R.drawable.ic_category_revenue_2, R.string.category_icon_revenue_2),
    SALARY("salary", R.drawable.ic_category_salary, R.string.category_icon_salary),
    SAVINGS("savings", R.drawable.ic_category_savings, R.string.category_icon_savings),
    SHOPPING("shopping", R.drawable.ic_category_shopping, R.string.category_icon_shopping),
    SHOPPING_1("shopping_1", R.drawable.ic_category_shopping_1, R.string.category_icon_shopping_1),
    SHOPPING_2("shopping_2", R.drawable.ic_category_shopping_2, R.string.category_icon_shopping_2),
    SHOPPING_3("shopping_3", R.drawable.ic_category_shopping_3, R.string.category_icon_shopping_3),
    SUBSCRIPTIONS("subscriptions", R.drawable.ic_category_subscriptions, R.string.category_icon_subscriptions),
    TAXES("taxes", R.drawable.ic_category_taxes, R.string.category_icon_taxes),
    TRANSPORTATION("transportation", R.drawable.ic_category_transportation, R.string.category_icon_transportation, setOf("transport")),
    TRAVEL("travel", R.drawable.ic_category_travel, R.string.category_icon_travel),
    UTILITIES("utilities", R.drawable.ic_category_utilities, R.string.category_icon_utilities);

    companion object {
        val all: List<CategoryIcon> = CategoryIcon.entries

        fun fromKey(key: String?): CategoryIcon {
            val normalizedKey = key
                ?.trim()
                ?.lowercase()
                ?.replace("-", "_")
                ?: return OTHER_CATEGORIES

            return values().firstOrNull { icon ->
                icon.key == normalizedKey || normalizedKey in icon.aliases
            } ?: OTHER_CATEGORIES
        }
    }
}
