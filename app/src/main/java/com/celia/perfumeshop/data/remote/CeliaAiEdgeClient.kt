package com.celia.perfumeshop.data.remote

import android.util.Log
import com.celia.perfumeshop.BuildConfig
import com.celia.perfumeshop.data.ChatMessage
import com.celia.perfumeshop.ui.theme.AppLanguage
import io.github.jan.supabase.auth.auth
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AiEdgeResponse {
    data class Success(
        val reply: String,
        val recommendedProductIds: List<String>,
        val followUpSuggestions: List<String>
    ) : AiEdgeResponse

    data object Unauthorized : AiEdgeResponse
    data object RateLimited : AiEdgeResponse
    data class TemporaryUnavailable(val httpStatus: Int? = null) : AiEdgeResponse
    data class InvalidResponse(val reason: String) : AiEdgeResponse
}

@Serializable
private data class AiHistoryPromptItem(
    @SerialName("is_from_user") val isFromUser: Boolean,
    val text: String
)

@Serializable
private data class EdgeFunctionAiRequest(
    val prompt: String,
    @SerialName("recent_messages") val recentMessages: List<AiHistoryPromptItem>,
    @SerialName("app_language") val appLanguage: String
)

@Serializable
private data class StructuredSommelierJson(
    val reply: String = "",
    @SerialName("recommended_product_ids") val recommendedProductIds: List<String> = emptyList(),
    @SerialName("follow_up_suggestions") val followUpSuggestions: List<String> = emptyList()
)

object CeliaAiEdgeClient {

    private const val TAG = "CeliaAiEdgeClient"
    private val json get() = CeliaSupabaseClient.jsonSerializer
    private val httpClient get() = CeliaSupabaseClient.httpClient

    suspend fun invoke(
        prompt: String,
        recentMessages: List<ChatMessage>,
        appLanguage: AppLanguage
    ): AiEdgeResponse {
        val accessToken = CeliaSupabaseClient.supabase.auth.currentAccessTokenOrNull()?.trim()
        if (accessToken.isNullOrBlank()) {
            Log.w(TAG, "Edge call aborted: missing user access token")
            return AiEdgeResponse.Unauthorized
        }

        val requestPayload = EdgeFunctionAiRequest(
            prompt = prompt.take(600),
            recentMessages = recentMessages.takeLast(6).map { msg ->
                AiHistoryPromptItem(
                    isFromUser = msg.isFromUser,
                    text = msg.text.take(400)
                )
            },
            appLanguage = appLanguage.code
        )

        val endpoint = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/functions/v1/celia-ai"

        val response = try {
            httpClient.post(endpoint) {
                timeout {
                    requestTimeoutMillis = 30_000
                }
                header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                header("Authorization", "Bearer $accessToken")
                contentType(ContentType.Application.Json)
                setBody(requestPayload)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (err: Exception) {
            Log.w(TAG, "Network error calling celia-ai: ${err::class.simpleName}")
            return AiEdgeResponse.TemporaryUnavailable(null)
        }

        val statusCode = response.status.value
        return when (statusCode) {
            401, 403 -> {
                Log.w(TAG, "Edge function rejected auth: HTTP $statusCode")
                AiEdgeResponse.Unauthorized
            }
            429 -> {
                Log.w(TAG, "Edge function rate limited: HTTP 429")
                AiEdgeResponse.RateLimited
            }
            in 500..599 -> {
                Log.w(TAG, "Edge function temporary server error: HTTP $statusCode")
                AiEdgeResponse.TemporaryUnavailable(statusCode)
            }
            in 200..299 -> {
                val bodyText = try {
                    response.bodyAsText()
                } catch (ce: CancellationException) {
                    throw ce
                } catch (err: Exception) {
                    Log.w(TAG, "Failed reading response body: ${err::class.simpleName}")
                    return AiEdgeResponse.InvalidResponse("read_failed")
                }

                val structured = try {
                    json.decodeFromString<StructuredSommelierJson>(bodyText)
                } catch (_: Exception) {
                    Log.w(TAG, "Invalid JSON from celia-ai (HTTP $statusCode)")
                    return AiEdgeResponse.InvalidResponse("invalid_json")
                }

                val cleanReply = structured.reply.trim()
                if (cleanReply.isEmpty()) {
                    Log.w(TAG, "Empty reply field from celia-ai (HTTP $statusCode)")
                    return AiEdgeResponse.InvalidResponse("empty_reply")
                }

                AiEdgeResponse.Success(
                    reply = cleanReply,
                    recommendedProductIds = structured.recommendedProductIds
                        .map { it.trim() }
                        .filter { it.isNotEmpty() },
                    followUpSuggestions = structured.followUpSuggestions
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .take(3)
                )
            }
            else -> {
                Log.w(TAG, "Unexpected client error from celia-ai: HTTP $statusCode")
                AiEdgeResponse.InvalidResponse("http_$statusCode")
            }
        }
    }
}
