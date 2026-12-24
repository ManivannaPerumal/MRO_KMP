package org.example.mro.sharedLogic.feature.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddProductRequestDto(
    @SerialName("partyId") val partyId: String,
    @SerialName("productName") val productName: String,
    @SerialName("parentCategoryId") val parentCategoryId: String,
    @SerialName("subCategoryId") val subCategoryId: String = "",
    @SerialName("price") val price: String,
    @SerialName("currency") val currency: String,
    @SerialName("productType") val productType: String,
    @SerialName("productImage") val productImage: String,
    @SerialName("productSubImage") val productSubImage: String = "",
    @SerialName("productDescription") val productDescription: String,
    @SerialName("serialModelNumber") val serialModelNumber: String = "",
    @SerialName("industrialType") val industrialType: String = "",
    @SerialName("deliveryId") val deliveryId: Int? = null,
    @SerialName("minQty") val minQty: String = "1"
)

@Serializable
data class AddServiceRequestDto(
    @SerialName("partyId") val partyId: Long,
    @SerialName("serviceTypeId") val serviceTypeId: String,
    @SerialName("serviceTitle") val serviceTitle: String,
    @SerialName("companyName") val companyName: String,
    @SerialName("contactName") val contactName: String,
    @SerialName("contactNumber") val contactNumber: String,
    @SerialName("emailId") val emailId: String,
    @SerialName("price") val price: String,
    @SerialName("currency") val currency: String,
    @SerialName("serviceImageUrl") val serviceImageUrl: String,
    @SerialName("serviceDescription") val serviceDescription: String,
    @SerialName("address") val address: String,
    @SerialName("city") val city: String,
    @SerialName("pincode") val pincode: String,
    @SerialName("country") val country: String,
    @SerialName("serviceAvailable") val serviceAvailable: String = "Y"
)

@Serializable
data class DeliveryMasterResponseDto(
    @SerialName("content") val content: DeliveryMasterContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class DeliveryMasterContentDto(
    @SerialName("deliveryList") val deliveryList: List<DeliveryListDto>? = null
)

@Serializable
data class DeliveryListDto(
    @SerialName("deliveryId") val deliveryId: Int? = null,
    @SerialName("deliveryLabel") val deliveryLabel: String? = null
)

@Serializable
data class ServiceMasterResponseDto(
    @SerialName("content") val content: ServiceMasterContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ServiceMasterContentDto(
    @SerialName("serviceMasterList") val serviceMasterList: List<ServiceListDto>? = null
)

@Serializable
data class ServiceListDto(
    @SerialName("serviceTypeId") val serviceTypeId: String? = null,
    @SerialName("serviceName") val serviceName: String? = null,
    @SerialName("serviceDescription") val serviceDescription: String? = null
)

@Serializable
data class AddProductResponseDto(
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ImageUploadResponseDto(
    @SerialName("content") val content: ImageUploadContentDto? = null,
    @SerialName("responseMsg") val responseMsg: String? = null,
    @SerialName("responseCode") val responseCode: Int? = null
)

@Serializable
data class ImageUploadContentDto(
    @SerialName("imagePath") val imagePath: String? = null
)
