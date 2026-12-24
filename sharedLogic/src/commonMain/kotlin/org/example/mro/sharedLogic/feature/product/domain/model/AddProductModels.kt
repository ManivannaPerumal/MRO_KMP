package org.example.mro.sharedLogic.feature.product.domain.model

data class DeliveryOption(
    val deliveryId: Int,
    val deliveryLabel: String
)

data class ServiceCategory(
    val serviceTypeId: String,
    val serviceName: String,
    val serviceDescription: String = ""
)
