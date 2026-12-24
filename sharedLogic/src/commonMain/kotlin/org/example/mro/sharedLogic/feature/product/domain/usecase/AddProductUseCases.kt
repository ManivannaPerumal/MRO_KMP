package org.example.mro.sharedLogic.feature.product.domain.usecase

import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.feature.product.data.model.AddProductRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.AddServiceRequestDto
import org.example.mro.sharedLogic.feature.product.domain.model.DeliveryOption
import org.example.mro.sharedLogic.feature.product.domain.model.ServiceCategory
import org.example.mro.sharedLogic.feature.product.domain.repository.AddProductRepository

class GetDeliveryMasterUseCase(
    private val repository: AddProductRepository
) {
    suspend operator fun invoke(authToken: String?): NetworkResult<List<DeliveryOption>> {
        return repository.getDeliveryMaster(authToken)
    }
}

class GetServiceMasterUseCase(
    private val repository: AddProductRepository
) {
    suspend operator fun invoke(authToken: String?): NetworkResult<List<ServiceCategory>> {
        return repository.getServiceMaster(authToken)
    }
}

class UploadProductImageUseCase(
    private val repository: AddProductRepository
) {
    suspend operator fun invoke(
        byteArray: ByteArray,
        fileName: String,
        isProduct: Boolean,
        authToken: String?
    ): NetworkResult<String> {
        return repository.uploadImage(byteArray, fileName, isProduct, authToken)
    }
}

class AddProductUseCase(
    private val repository: AddProductRepository
) {
    suspend operator fun invoke(
        request: AddProductRequestDto,
        authToken: String?
    ): NetworkResult<String> {
        if (request.productName.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter product name (at least 2 characters)")
        }
        if (request.parentCategoryId.isBlank()) {
            return NetworkResult.Error(message = "Please select category")
        }
        if (request.deliveryId == null) {
            return NetworkResult.Error(message = "Please select delivery option")
        }
        if (request.price.trim().isBlank()) {
            return NetworkResult.Error(message = "Please enter product price")
        }
        val minQtyInt = request.minQty.trim().toIntOrNull() ?: 0
        if (minQtyInt < 1) {
            return NetworkResult.Error(message = "Minimum quantity must be at least 1")
        }
        if (request.productDescription.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter product description")
        }

        return repository.addProduct(request, authToken)
    }
}

class AddServiceUseCase(
    private val repository: AddProductRepository
) {
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

    suspend operator fun invoke(
        request: AddServiceRequestDto,
        authToken: String?
    ): NetworkResult<String> {
        if (request.companyName.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter company name")
        }
        if (request.serviceTitle.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter service title")
        }
        if (request.serviceTypeId.isBlank()) {
            return NetworkResult.Error(message = "Please select service type")
        }
        if (request.contactName.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter contact name")
        }
        if (request.contactNumber.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter contact phone number")
        }
        if (request.emailId.trim().isEmpty()) {
            return NetworkResult.Error(message = "Please enter email address")
        }
        if (!emailRegex.matches(request.emailId.trim())) {
            return NetworkResult.Error(message = "Please enter a valid email address")
        }
        if (request.address.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter address")
        }
        if (request.city.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter city")
        }
        if (request.pincode.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter pincode")
        }
        if (request.country.trim().isBlank()) {
            return NetworkResult.Error(message = "Please select country")
        }
        if (request.serviceDescription.trim().length < 2) {
            return NetworkResult.Error(message = "Please enter service description")
        }

        return repository.addService(request, authToken)
    }
}
