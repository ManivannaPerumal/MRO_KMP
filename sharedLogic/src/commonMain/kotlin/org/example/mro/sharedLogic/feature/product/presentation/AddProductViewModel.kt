package org.example.mro.sharedLogic.feature.product.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.domain.usecase.GetCountryCodesUseCase
import org.example.mro.sharedLogic.feature.home.domain.usecase.GetCategoryMasterUseCase
import org.example.mro.sharedLogic.feature.product.data.model.AddProductRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.AddServiceRequestDto
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddProductUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.AddServiceUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetDeliveryMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.GetServiceMasterUseCase
import org.example.mro.sharedLogic.feature.product.domain.usecase.UploadProductImageUseCase
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetActiveSubscriptionUseCase

class AddProductViewModel(
    private val addProductUseCase: AddProductUseCase,
    private val addServiceUseCase: AddServiceUseCase,
    private val uploadProductImageUseCase: UploadProductImageUseCase,
    private val getCategoryMasterUseCase: GetCategoryMasterUseCase,
    private val getDeliveryMasterUseCase: GetDeliveryMasterUseCase,
    private val getServiceMasterUseCase: GetServiceMasterUseCase,
    private val getCountryCodesUseCase: GetCountryCodesUseCase,
    private val getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase,
    private val authLocalDataSource: AuthLocalDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddProductUiState())
    val uiState: StateFlow<AddProductUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<AddProductUiEffect>()
    val uiEffect: SharedFlow<AddProductUiEffect> = _uiEffect.asSharedFlow()

    init {
        prefillUserData()
        checkSubscriptionAndLoadMasters()
    }

    fun onIntent(intent: AddProductUiIntent) {
        when (intent) {
            is AddProductUiIntent.InitMode -> {
                _uiState.update { it.copy(isProductMode = intent.isProduct) }
            }
            is AddProductUiIntent.OnProductNameChanged -> _uiState.update { it.copy(productName = intent.value) }
            is AddProductUiIntent.OnProductPriceChanged -> _uiState.update { it.copy(productPrice = intent.value) }
            is AddProductUiIntent.OnMinQtyChanged -> _uiState.update { it.copy(minQty = intent.value) }
            is AddProductUiIntent.OnProductDescriptionChanged -> _uiState.update { it.copy(productDescription = intent.value) }
            is AddProductUiIntent.OnSerialModelNumberChanged -> _uiState.update { it.copy(serialModelNumber = intent.value) }
            is AddProductUiIntent.OnIndustrialTypeChanged -> _uiState.update { it.copy(industrialType = intent.value) }
            is AddProductUiIntent.OnProductTypeSelected -> _uiState.update { it.copy(selectedProductType = intent.value) }
            is AddProductUiIntent.OnCategorySelected -> _uiState.update { it.copy(selectedCategory = intent.category) }
            is AddProductUiIntent.OnDeliverySelected -> _uiState.update { it.copy(selectedDeliveryOption = intent.delivery) }
            is AddProductUiIntent.OnProductImageUploaded -> _uiState.update { it.copy(productImagePath = intent.imagePath) }
            is AddProductUiIntent.UploadImage -> uploadImage(intent.byteArray, intent.fileName, intent.slot, intent.localUri)
            is AddProductUiIntent.OnServiceTitleChanged -> _uiState.update { it.copy(serviceTitle = intent.value) }
            is AddProductUiIntent.OnCompanyNameChanged -> _uiState.update { it.copy(companyName = intent.value) }
            is AddProductUiIntent.OnContactNameChanged -> _uiState.update { it.copy(contactName = intent.value) }
            is AddProductUiIntent.OnContactNumberChanged -> _uiState.update { it.copy(contactNumber = intent.value) }
            is AddProductUiIntent.OnServiceEmailChanged -> _uiState.update { it.copy(serviceEmail = intent.value) }
            is AddProductUiIntent.OnServicePriceChanged -> _uiState.update { it.copy(servicePrice = intent.value) }
            is AddProductUiIntent.OnAddressChanged -> _uiState.update { it.copy(address = intent.value) }
            is AddProductUiIntent.OnCityChanged -> _uiState.update { it.copy(city = intent.value) }
            is AddProductUiIntent.OnPincodeChanged -> _uiState.update { it.copy(pincode = intent.value) }
            is AddProductUiIntent.SelectCountry -> selectCountry(intent.country)
            is AddProductUiIntent.OnServiceDescriptionChanged -> _uiState.update { it.copy(serviceDescription = intent.value) }
            is AddProductUiIntent.OnServiceCategorySelected -> _uiState.update { it.copy(selectedServiceCategory = intent.category) }
            is AddProductUiIntent.OnServiceImageUploaded -> _uiState.update { it.copy(serviceImagePath = intent.imagePath) }
            AddProductUiIntent.Submit -> submit()
            AddProductUiIntent.ResetForm -> resetForm()
            AddProductUiIntent.ClearError -> _uiState.update { it.copy(error = null) }
        }
    }

    private fun prefillUserData() {
        _uiState.update {
            it.copy(
                contactName = authLocalDataSource.userName,
                companyName = authLocalDataSource.userName,
                contactNumber = authLocalDataSource.mobileNumber,
                serviceEmail = authLocalDataSource.emailId
            )
        }
    }

    private fun resetForm() {
        val currentState = _uiState.value
        _uiState.update {
            AddProductUiState(
                isProductMode = currentState.isProductMode,
                isSubscribed = currentState.isSubscribed,
                categories = currentState.categories,
                deliveryOptions = currentState.deliveryOptions,
                serviceCategories = currentState.serviceCategories,
                countryCodes = currentState.countryCodes,
                selectedCountry = currentState.selectedCountry,
                contactName = authLocalDataSource.userName,
                companyName = authLocalDataSource.userName,
                contactNumber = authLocalDataSource.mobileNumber,
                serviceEmail = authLocalDataSource.emailId
            )
        }
    }

    private fun checkSubscriptionAndLoadMasters() {
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // 1. Check Active Subscription
            if (partyId.isNotBlank()) {
                when (val subResult = getActiveSubscriptionUseCase(partyId, authToken)) {
                    is NetworkResult.Success -> {
                        val active = subResult.data
                        val isSubscribed = active.validUntilDate.isNotBlank()
                        _uiState.update { it.copy(isSubscribed = isSubscribed) }
                    }
                    else -> {
                        _uiState.update { it.copy(isSubscribed = false) }
                    }
                }
            } else {
                _uiState.update { it.copy(isSubscribed = false) }
            }

            // 2. Fetch Categories
            when (val catResult = getCategoryMasterUseCase()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(categories = catResult.data) }
                }
                else -> {}
            }

            // 3. Fetch Delivery Master
            when (val delResult = getDeliveryMasterUseCase(authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(deliveryOptions = delResult.data) }
                }
                else -> {}
            }

            // 4. Fetch Service Master
            when (val srvResult = getServiceMasterUseCase(authToken)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(serviceCategories = srvResult.data) }
                }
                else -> {}
            }

            // 5. Fetch Country Codes
            when (val countryResult = getCountryCodesUseCase()) {
                is NetworkResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            countryCodes = countryResult.data,
                            selectedCountry = countryResult.data.firstOrNull { it.countryCode == authLocalDataSource.countryCode }
                        )
                    }
                }
                else -> {}
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun selectCountry(country: CountryCode) {
        _uiState.update {
            it.copy(
                selectedCountry = country,
                country = country.countryName
            )
        }
    }

    private fun uploadImage(byteArray: ByteArray, fileName: String, slot: ImageSlot, localUri: String = "") {
        val authToken = authLocalDataSource.authToken
        val isProduct = slot != ImageSlot.SERVICE_IMAGE

        if (localUri.isNotBlank()) {
            _uiState.update { state ->
                when (slot) {
                    ImageSlot.MAIN_PRODUCT -> state.copy(productImagePath = localUri)
                    ImageSlot.SUB_PRODUCT_1 -> {
                        val currentSubs = state.productSubImagePaths.toMutableList()
                        if (currentSubs.isEmpty()) currentSubs.add(localUri) else currentSubs[0] = localUri
                        state.copy(productSubImagePaths = currentSubs)
                    }
                    ImageSlot.SUB_PRODUCT_2 -> {
                        val currentSubs = state.productSubImagePaths.toMutableList()
                        while (currentSubs.size < 2) currentSubs.add("")
                        currentSubs[1] = localUri
                        state.copy(productSubImagePaths = currentSubs)
                    }
                    ImageSlot.SERVICE_IMAGE -> state.copy(serviceImagePath = localUri)
                }
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingImage = true, activeUploadingSlot = slot) }

            when (val result = uploadProductImageUseCase(byteArray, fileName, isProduct, authToken)) {
                is NetworkResult.Success -> {
                    val rawPath = result.data
                    val fullUrl = if (rawPath.startsWith("http")) rawPath else "${ApiConstants.BASE_URL}${if (rawPath.startsWith("/")) "" else "/"}$rawPath"
                    _uiState.update { state ->
                        when (slot) {
                            ImageSlot.MAIN_PRODUCT -> state.copy(productImagePath = fullUrl)
                            ImageSlot.SUB_PRODUCT_1 -> {
                                val currentSubs = state.productSubImagePaths.toMutableList()
                                if (currentSubs.isEmpty()) currentSubs.add(fullUrl) else currentSubs[0] = fullUrl
                                state.copy(productSubImagePaths = currentSubs)
                            }
                            ImageSlot.SUB_PRODUCT_2 -> {
                                val currentSubs = state.productSubImagePaths.toMutableList()
                                while (currentSubs.size < 2) currentSubs.add("")
                                currentSubs[1] = fullUrl
                                state.copy(productSubImagePaths = currentSubs)
                            }
                            ImageSlot.SERVICE_IMAGE -> state.copy(serviceImagePath = fullUrl)
                        }
                    }
                    _uiState.update { it.copy(isUploadingImage = false, activeUploadingSlot = null) }
                    _uiEffect.emit(AddProductUiEffect.ShowToast("Image uploaded successfully!"))
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isUploadingImage = false, activeUploadingSlot = null) }
                    _uiEffect.emit(AddProductUiEffect.ShowToast(result.message))
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    private fun submit() {
        val state = _uiState.value
        val partyId = authLocalDataSource.partyId
        val authToken = authLocalDataSource.authToken
        val currencyCode = authLocalDataSource.currencyCode.ifBlank { "INR" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }

            if (state.isProductMode) {
                val subImageStr = state.productSubImagePaths.filter { it.isNotBlank() }.joinToString(",")
                val request = AddProductRequestDto(
                    partyId = partyId,
                    productName = state.productName,
                    parentCategoryId = state.selectedCategory?.id.orEmpty(),
                    price = state.productPrice,
                    currency = currencyCode,
                    productType = state.selectedProductType,
                    productImage = state.productImagePath,
                    productSubImage = subImageStr,
                    productDescription = state.productDescription,
                    serialModelNumber = state.serialModelNumber,
                    industrialType = state.industrialType,
                    deliveryId = state.selectedDeliveryOption?.deliveryId,
                    minQty = state.minQty
                )

                when (val result = addProductUseCase(request, authToken)) {
                    is NetworkResult.Success -> {
                        resetForm()
                        _uiState.update { it.copy(isSubmitting = false) }
                        _uiEffect.emit(AddProductUiEffect.FormSubmitSuccess)
                        _uiEffect.emit(AddProductUiEffect.ShowToast(result.data))
                    }
                    is NetworkResult.Error -> {
                        _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                        _uiEffect.emit(AddProductUiEffect.ShowToast(result.message))
                    }
                    NetworkResult.Loading -> {}
                }
            } else {
                val partyIdLong = partyId.toLongOrNull() ?: 0L
                val request = AddServiceRequestDto(
                    partyId = partyIdLong,
                    serviceTypeId = state.selectedServiceCategory?.serviceTypeId.orEmpty(),
                    serviceTitle = state.serviceTitle,
                    companyName = state.companyName,
                    contactName = state.contactName,
                    contactNumber = state.contactNumber,
                    emailId = state.serviceEmail,
                    price = state.servicePrice,
                    currency = currencyCode,
                    serviceImageUrl = state.serviceImagePath,
                    serviceDescription = state.serviceDescription,
                    address = state.address,
                    city = state.city,
                    pincode = state.pincode,
                    country = state.country
                )

                when (val result = addServiceUseCase(request, authToken)) {
                    is NetworkResult.Success -> {
                        resetForm()
                        _uiState.update { it.copy(isSubmitting = false) }
                        _uiEffect.emit(AddProductUiEffect.FormSubmitSuccess)
                        _uiEffect.emit(AddProductUiEffect.ShowToast(result.data))
                    }
                    is NetworkResult.Error -> {
                        _uiState.update { it.copy(isSubmitting = false, error = result.message) }
                        _uiEffect.emit(AddProductUiEffect.ShowToast(result.message))
                    }
                    NetworkResult.Loading -> {}
                }
            }
        }
    }
}
