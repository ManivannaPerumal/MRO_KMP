package org.example.mro.sharedLogic.feature.product.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.product.data.model.AddProductRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.AddProductResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.AddServiceRequestDto
import org.example.mro.sharedLogic.feature.product.data.model.DeliveryMasterResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.ImageUploadResponseDto
import org.example.mro.sharedLogic.feature.product.data.model.ServiceMasterResponseDto

class AddProductRemoteDataSource(private val client: HttpClient) {

    suspend fun getDeliveryMaster(authToken: String? = null): DeliveryMasterResponseDto {
        return client.get(ApiConstants.DELIVERY_MASTER) {
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun getServiceMaster(authToken: String? = null): ServiceMasterResponseDto {
        return client.get(ApiConstants.GET_SERVICE_MASTER) {
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun uploadImage(
        byteArray: ByteArray,
        fileName: String,
        isProduct: Boolean,
        authToken: String? = null
    ): ImageUploadResponseDto {
        val url = if (isProduct) ApiConstants.UPLOAD_PRODUCT_IMAGE else ApiConstants.UPLOAD_SERVICE_IMAGE
        return client.submitFormWithBinaryData(
            url = url,
            formData = formData {
                append("file", byteArray, Headers.build {
                    append(HttpHeaders.ContentType, ContentType.Image.JPEG.toString())
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                })
            }
        ) {
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
        }.body()
    }

    suspend fun addProduct(
        request: AddProductRequestDto,
        authToken: String? = null
    ): AddProductResponseDto {
        return client.post(ApiConstants.ADD_PRODUCT) {
            contentType(ContentType.Application.Json)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
            setBody(request)
        }.body()
    }

    suspend fun addService(
        request: AddServiceRequestDto,
        authToken: String? = null
    ): AddProductResponseDto {
        return client.post(ApiConstants.ADD_SERVICE) {
            contentType(ContentType.Application.Json)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
            setBody(request)
        }.body()
    }
}
