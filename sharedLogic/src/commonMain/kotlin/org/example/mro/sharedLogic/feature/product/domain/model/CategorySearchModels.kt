package org.example.mro.sharedLogic.feature.product.domain.model

enum class ProductSortType(val label: String, val apiKey: String) {
    DATE_NEW_TO_OLD("Date Recent First", "DATE_NEW_TO_OLD"),
    DATE_OLD_TO_NEW("Date Oldest First", "DATE_OLD_TO_NEW"),
    PRICE_LOW_TO_HIGH("Price Low First", "PRICE_LOW_TO_HIGH"),
    PRICE_HIGH_TO_LOW("Price High First", "PRICE_HIGH_TO_LOW")
}
