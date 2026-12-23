package org.example.mro.sharedLogic.feature.profile.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.mro.sharedLogic.core.network.ApiConstants
import org.example.mro.sharedLogic.feature.profile.data.model.ProfileResponseDto
import org.example.mro.sharedLogic.feature.profile.data.model.UpdateProfileRequestDto
import org.example.mro.sharedLogic.feature.profile.data.model.UpdateProfileResponseDto

class ProfileRemoteDataSource(private val client: HttpClient) {

    suspend fun getProfile(
        partyId: String,
        authToken: String
    ): ProfileResponseDto {
        return client.get(ApiConstants.GET_PROFILE) {
            url.parameters.append("partyId", partyId)
            if (authToken.isNotBlank()) {
                header("Authorization", "Bearer $authToken")
            }
        }.body()
    }

    suspend fun updateProfile(
        request: UpdateProfileRequestDto,
        authToken: String
    ): UpdateProfileResponseDto {
        return client.put(ApiConstants.UPDATE_PROFILE) {
            contentType(ContentType.Application.Json)
            if (authToken.isNotBlank()) {
                header("Authorization", "Bearer $authToken")
            }
            setBody(request)
        }.body()
    }
}
