package org.example.mro.sharedLogic.feature.product.domain.model

data class SellerServiceItem(
    val serviceId: String,
    val serviceTitle: String,
    val companyName: String,
    val contactName: String = "",
    val contactNumber: String = "",
    val emailId: String = "",
    val price: String = "",
    val currency: String = "SGD",
    val serviceImageUrl: String = "",
    val serviceDescription: String = "",
    val serviceTypeId: String = "",
    val serviceTypeName: String = "",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val country: String = "",
    val isAvailable: Boolean = true
)
