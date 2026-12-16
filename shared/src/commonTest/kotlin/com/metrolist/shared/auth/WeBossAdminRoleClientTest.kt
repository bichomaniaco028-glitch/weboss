package com.metrolist.shared.auth

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WeBossAdminRoleClientTest {
    @Test
    fun sendsTheSupabaseSessionTokenAndPublishableKeyToTheRoleEndpoint() =
        runTest {
            val httpClient =
                HttpClient(
                    MockEngine { request ->
                        assertEquals("https://project.supabase.co/functions/v1/admin-role-check", request.url.toString())
                        assertEquals("Bearer session-token", request.headers[HttpHeaders.Authorization])
                        assertEquals("sb_publishable_test", request.headers["apikey"])
                        respond(
                            content = """{"isAdmin":true}""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, "application/json"),
                        )
                    },
                )
            try {
                val roleClient = WeBossAdminRoleClient(httpClient, "https://project.supabase.co/", "sb_publishable_test")
                assertTrue(roleClient.isAdmin("session-token"))
            } finally {
                httpClient.close()
            }
        }

    @Test
    fun returnsFalseForAnAuthenticatedRegularAccount() =
        runTest {
            val httpClient = HttpClient(MockEngine { respond("""{"isAdmin":false}""") })
            try {
                val roleClient = WeBossAdminRoleClient(httpClient, "https://project.supabase.co", "sb_publishable_test")
                assertFalse(roleClient.isAdmin("session-token"))
            } finally {
                httpClient.close()
            }
        }

    @Test
    fun reportsRejectedSessionWithoutTreatingItAsARegularAccount() =
        runTest {
            val httpClient = HttpClient(MockEngine { respond("{}", status = HttpStatusCode.Unauthorized) })
            try {
                val roleClient = WeBossAdminRoleClient(httpClient, "https://project.supabase.co", "sb_publishable_test")
                val error = assertFailsWith<WeBossAdminRoleException> { roleClient.isAdmin("expired-token") }
                assertEquals(HttpStatusCode.Unauthorized, error.status)
            } finally {
                httpClient.close()
            }
        }

    @Test
    fun refusesToCallSupabaseWithoutConfigurationOrSession() =
        runTest {
            val httpClient = HttpClient(MockEngine { error("Request should not be issued") })
            try {
                val unconfigured = WeBossAdminRoleClient(httpClient, "", "")
                assertFalse(unconfigured.isConfigured)
                assertFailsWith<IllegalStateException> { unconfigured.isAdmin("session-token") }

                val configured = WeBossAdminRoleClient(httpClient, "https://project.supabase.co", "sb_publishable_test")
                assertFailsWith<IllegalArgumentException> { configured.isAdmin("") }
            } finally {
                httpClient.close()
            }
        }
}
