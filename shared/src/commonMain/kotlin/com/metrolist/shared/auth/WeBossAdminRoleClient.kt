package com.metrolist.shared.auth

import com.metrolist.shared.BuildConfig
import com.metrolist.shared.network.bodyAsTextLimited
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class WeBossAdminRoleClient(
    private val httpClient: HttpClient,
    private val supabaseUrl: String,
    private val publishableKey: String,
) {
    val isConfigured: Boolean
        get() = supabaseUrl.isNotBlank() && publishableKey.isNotBlank()

    suspend fun isAdmin(accessToken: String): Boolean {
        check(isConfigured) { "WeBoss account service is not configured" }
        require(accessToken.isNotBlank()) { "A Supabase access token is required" }

        val response =
            httpClient.get("${supabaseUrl.trimEnd('/')}/functions/v1/admin-role-check") {
                header(HttpHeaders.Authorization, "Bearer $accessToken")
                header("apikey", publishableKey)
            }
        if (!response.status.isSuccess()) {
            throw WeBossAdminRoleException(response.status)
        }

        val body = response.bodyAsTextLimited(maxBytes = 4096) ?: throw WeBossAdminRoleException(response.status)
        return Json.decodeFromString<AdminRoleResponse>(body).isAdmin
    }

    companion object {
        fun configured(httpClient: HttpClient) =
            WeBossAdminRoleClient(
                httpClient = httpClient,
                supabaseUrl = BuildConfig.WEBOSS_SUPABASE_URL,
                publishableKey = BuildConfig.WEBOSS_SUPABASE_PUBLISHABLE_KEY,
            )
    }
}

class WeBossAdminRoleException(
    val status: HttpStatusCode,
) : Exception(
        "WeBoss admin role request failed with HTTP $status",
    )

@Serializable
private data class AdminRoleResponse(
    val isAdmin: Boolean,
)
