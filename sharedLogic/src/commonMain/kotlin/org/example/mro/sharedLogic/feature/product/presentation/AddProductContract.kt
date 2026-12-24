package org.example.mro.sharedLogic.feature.product.presentation

import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.home.domain.model.Category
import org.example.mro.sharedLogic.feature.product.domain.model.DeliveryOption
import org.example.mro.sharedLogic.feature.product.domain.model.ServiceCategory

enum class ImageSlot {
    MAIN_PRODUCT,
    SUB_PRODUCT_1,
    SUB_PRODUCT_2,
    SERVICE_IMAGE
}

data class AddProductUiState(
    val isProductMode: Boolean = true,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isUploadingImage: Boolean = false,
    val activeUploadingSlot: ImageSlot? = null,
    val isSubscribed: Boolean = false,
    // Product Mode Fields
    val productName: String = "",
    val productPrice: String = "",
    val minQty: String = "1",
    val productDescription: String = "",
    val serialModelNumber: String = "",
    val industrialType: String = "",
    val selectedProductType: String = "New",
    val selectedCategory: Category? = null,
    val selectedDeliveryOption: DeliveryOption? = null,
    val productImagePath: String = "",
    val productSubImagePaths: List<String> = listOf("", ""),
    // Service Mode Fields
    val serviceTitle: String = "",
    val companyName: String = "",
    val contactName: String = "",
    val contactNumber: String = "",
    val serviceEmail: String = "",
    val servicePrice: String = "",
    val address: String = "",
    val city: String = "",
    val pincode: String = "",
    val country: String = "",
    val serviceDescription: String = "",
    val selectedServiceCategory: ServiceCategory? = null,
    val serviceImagePath: String = "",
    // Masters Data
    val categories: List<Category> = emptyList(),
    val deliveryOptions: List<DeliveryOption> = emptyList(),
    val serviceCategories: List<ServiceCategory> = emptyList(),
    val countryCodes: List<CountryCode> = emptyList(),
    val selectedCountry: CountryCode? = null,
    val productTypes: List<String> = listOf("New", "Used"),
    val error: String? = null
)

sealed interface AddProductUiIntent {
    data class InitMode(val isProduct: Boolean) : AddProductUiIntent
    // Product Intents
    data class OnProductNameChanged(val value: String) : AddProductUiIntent
    data class OnProductPriceChanged(val value: String) : AddProductUiIntent
    data class OnMinQtyChanged(val value: String) : AddProductUiIntent
    data class OnProductDescriptionChanged(val value: String) : AddProductUiIntent
    data class OnSerialModelNumberChanged(val value: String) : AddProductUiIntent
    data class OnIndustrialTypeChanged(val value: String) : AddProductUiIntent
    data class OnProductTypeSelected(val value: String) : AddProductUiIntent
    data class OnCategorySelected(val category: Category) : AddProductUiIntent
    data class OnDeliverySelected(val delivery: DeliveryOption) : AddProductUiIntent
    data class OnProductImageUploaded(val imagePath: String) : AddProductUiIntent
    data class UploadImage(
        val byteArray: ByteArray,
        val fileName: String,
        val slot: ImageSlot,
        val localUri: String = ""
    ) : AddProductUiIntent
    // Service Intents
    data class OnServiceTitleChanged(val value: String) : AddProductUiIntent
    data class OnCompanyNameChanged(val value: String) : AddProductUiIntent
    data class OnContactNameChanged(val value: String) : AddProductUiIntent
    data class OnContactNumberChanged(val value: String) : AddProductUiIntent
    data class OnServiceEmailChanged(val value: String) : AddProductUiIntent
    data class OnServicePriceChanged(val value: String) : AddProductUiIntent
    data class OnAddressChanged(val value: String) : AddProductUiIntent
    data class OnCityChanged(val value: String) : AddProductUiIntent
    data class OnPincodeChanged(val value: String) : AddProductUiIntent
    data class SelectCountry(val country: CountryCode) : AddProductUiIntent
    data class OnServiceDescriptionChanged(val value: String) : AddProductUiIntent
    data class OnServiceCategorySelected(val category: ServiceCategory) : AddProductUiIntent
    data class OnServiceImageUploaded(val imagePath: String) : AddProductUiIntent
    data object Submit : AddProductUiIntent
    data object ResetForm : AddProductUiIntent
    data object ClearError : AddProductUiIntent
}

sealed interface AddProductUiEffect {
    data class ShowToast(val message: String) : AddProductUiEffect
    data object FormSubmitSuccess : AddProductUiEffect
}
