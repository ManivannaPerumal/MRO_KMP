package org.example.mro.sharedLogic.feature.subscription.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionPlansResponseDto(
    @SerialName("content") val content: SubscriptionPlansContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class SubscriptionPlansContentDto(
    @SerialName("sellerSubscriptionPlans") val sellerSubscriptionPlans: List<SellerSubscriptionPlanDto>? = null
)

@Serializable
data class SellerSubscriptionPlanDto(
    @SerialName("planId") val planId: String? = null,
    @SerialName("planName") val planName: String? = null,
    @SerialName("planDetail") val planDetail: String? = null,
    @SerialName("planTerm") val planTerm: String? = null,
    @SerialName("planValidity") val planValidity: String? = null,
    @SerialName("planTypeId") val planTypeId: String? = null,
    @SerialName("planCategoryId") val planCategoryId: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("planAmount") val planAmount: Double? = null,
    @SerialName("discountPercentage") val discountPercentage: Double? = null,
    @SerialName("discountAmount") val discountAmount: Double? = null,
    @SerialName("taxPercentage") val taxPercentage: Double? = null
)

@Serializable
data class ActiveSubscriptionResponseDto(
    @SerialName("content") val content: ActiveSubscriptionContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ActiveSubscriptionContentDto(
    @SerialName("activeSubscription") val activeSubscription: ActiveSubscriptionDto? = null
)

@Serializable
data class ActiveSubscriptionDto(
    @SerialName("subscription_id") val subscriptionId: String? = null,
    @SerialName("plan_id") val planId: String? = null,
    @SerialName("plan_type_id") val planTypeId: String? = null,
    @SerialName("party_id") val partyId: String? = null,
    @SerialName("subscription_status_id") val subscriptionStatusId: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("plan_amount") val planAmount: Double? = null,
    @SerialName("discount_percentage") val discountPercentage: Double? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("tax_percentage") val taxPercentage: Double? = null,
    @SerialName("amount_paid") val amountPaid: Double? = null,
    @SerialName("plan_purchase_date") val planPurchaseDate: String? = null,
    @SerialName("plan_start_date") val planStartDate: String? = null,
    @SerialName("plan_end_date") val planEndDate: String? = null,
    @SerialName("from_date") val fromDate: String? = null,
    @SerialName("thru_date") val thruDate: String? = null
)

@Serializable
data class CreateSubscriptionRequestDto(
    @SerialName("partyId") val partyId: Long,
    @SerialName("planId") val planId: String,
    @SerialName("currency") val currency: String,
    @SerialName("planAmount") val planAmount: Double,
    @SerialName("discountPercentage") val discountPercentage: Double,
    @SerialName("discountAmount") val discountAmount: Double,
    @SerialName("taxPercentage") val taxPercentage: Double,
    @SerialName("amountPaid") val amountPaid: Double,
    @SerialName("paymentId") val paymentId: String = "",
    @SerialName("paymentReferenceId") val paymentReferenceId: String = "",
    @SerialName("paymentTypeId") val paymentTypeId: String = "",
    @SerialName("paymentStatus") val paymentStatus: String = "SUCCESS"
)

@Serializable
data class CreateSubscriptionResponseDto(
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)
