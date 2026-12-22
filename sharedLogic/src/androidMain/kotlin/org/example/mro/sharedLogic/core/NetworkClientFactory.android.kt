package org.example.mro.sharedLogic.core

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Dns
import java.net.Inet4Address
import java.net.InetAddress
import java.net.UnknownHostException

actual fun createPlatformHttpClient(): HttpClient {
    return HttpClient(OkHttp) {
        engine {
            config {
                dns(object : Dns {
                    override fun lookup(hostname: String): List<InetAddress> {
                        return try {
                            val addresses = Dns.SYSTEM.lookup(hostname)
                            val ipv4 = addresses.filterIsInstance<Inet4Address>()
                            if (ipv4.isNotEmpty()) ipv4 else addresses
                        } catch (e: UnknownHostException) {
                            if (hostname == "api.mroonhand.com") {
                                listOf(InetAddress.getByName("72.60.222.211"))
                            } else {
                                throw e
                            }
                        }
                    }
                })
            }
        }

        defaultRequest {
            contentType(ContentType.Application.Json)
            header("Accept", "application/json")
            header("User-Agent", "MRO-AndroidApp/1.0")
        }

        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                    encodeDefaults = true
                }
            )
        }

        install(WebSockets)

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("[KtorDevLog] $message")
                }
            }
            level = LogLevel.ALL
        }
    }
}
