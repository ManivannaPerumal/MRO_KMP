package org.example.mro.sharedLogic.feature.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MyServiceListResponseDto(
    @SerialName("content") val content: MyServiceContentContainerDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class MyServiceContentContainerDto(
    @SerialName("serviceInfo") val serviceInfo: List<ServiceInfoItemDto>? = null
)

@Serializable
data class ServiceInfoItemDto(
    @SerialName("serviceId") val serviceId: Long? = null,
    @SerialName("serviceTitle") val serviceTitle: String? = null,
    @SerialName("companyName") val companyName: String? = null,
    @SerialName("contactName") val contactName: String? = null,
    @SerialName("contactNumber") val contactNumber: String? = null,
    @SerialName("emailId") val emailId: String? = null,
    @SerialName("price") val price: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("serviceImageUrl") val serviceImageUrl: String? = null,
    @SerialName("serviceDescription") val serviceDescription: String? = null,
    @SerialName("serviceTypeId") val serviceTypeId: String? = null,
    @SerialName("serviceTypeName") val serviceTypeName: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("serviceAvailable") val serviceAvailable: String? = null
)
