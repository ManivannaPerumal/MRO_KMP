package org.example.mro.sharedLogic.core

import io.ktor.client.HttpClient

expect fun createPlatformHttpClient(): HttpClient

object NetworkClientFactory {
    fun createHttpClient(): HttpClient {
        return createPlatformHttpClient()
    }
}
