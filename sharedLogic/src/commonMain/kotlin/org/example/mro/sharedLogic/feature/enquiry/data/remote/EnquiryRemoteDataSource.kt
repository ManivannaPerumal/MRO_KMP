package org.example.mro.sharedLogic.feature.enquiry.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.enquiry.data.model.EnquiryRequestDto
import org.example.mro.sharedLogic.feature.enquiry.data.model.EnquiryResponseDto

class EnquiryRemoteDataSource(private val client: HttpClient) {

    suspend fun createEnquiry(
        request: EnquiryRequestDto,
        authToken: String? = null
    ): EnquiryResponseDto {
        return client.post(ApiConstants.CREATE_ENQUIRY) {
            contentType(ContentType.Application.Json)
            authToken?.takeIf { it.isNotBlank() }?.let {
                header("Authorization", "Bearer $it")
            }
            setBody(request)
        }.body()
    }
}
