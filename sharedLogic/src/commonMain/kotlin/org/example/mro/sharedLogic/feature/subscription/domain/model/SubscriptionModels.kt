package org.example.mro.sharedLogic.feature.subscription.domain.model

data class SubscriptionPlan(
    val planId: String,
    val planName: String,
    val planDetail: String,
    val planValidity: String,
    val currency: String,
    val planAmount: Double,
    val discountPercentage: Double,
    val discountAmount: Double,
    val taxPercentage: Double
) {
    val isFree: Boolean
        get() = planAmount <= 0.0
}

data class ActiveSubscriptionDetail(
    val subscriptionId: String = "",
    val planId: String = "",
    val currency: String = "",
    val amountPaid: Double = 0.0,
    val planStartDate: String = "",
    val planEndDate: String = "",
    val validUntilDate: String = "",
    val paidDays: Int = 0,
    val status: String = ""
)
