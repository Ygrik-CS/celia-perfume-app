package com.celia.perfumeshop.data.remote

import com.celia.perfumeshop.data.ChatMessage
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.AppLanguage

data class AiSommelierResult(
    val reply: String,
    val recommendedPerfumes: List<Perfume>,
    val followUpSuggestions: List<String>
)

enum class AiErrorKind {
    UNAUTHORIZED,
    RATE_LIMITED,
    INVALID_RESPONSE
}

sealed interface AiSommelierOutcome {
    data class Success(
        val result: AiSommelierResult,
        val isOfflineFallback: Boolean = false
    ) : AiSommelierOutcome

    data class Error(
        val kind: AiErrorKind,
        val message: String
    ) : AiSommelierOutcome
}

object CeliaAiService {

    suspend fun askSommelier(
        prompt: String,
        catalog: List<Perfume>,
        userAllergies: Set<String>,
        recentMessages: List<ChatMessage>,
        appLanguage: AppLanguage = AppLanguage.RU
    ): AiSommelierOutcome {
        val availableCatalog = catalog.filter { it.isActive && it.stock > 0 }
        if (availableCatalog.isEmpty()) {
            return AiSommelierOutcome.Success(
                result = AiSommelierResult(
                    reply = when (appLanguage) {
                        AppLanguage.KZ -> "Қазір қоймада қолжетімді хош иістер жоқ."
                        AppLanguage.EN -> "There are currently no fragrances in stock."
                        AppLanguage.RU -> "Подходящих ароматов в наличии сейчас нет."
                    },
                    recommendedPerfumes = emptyList(),
                    followUpSuggestions = emptyList()
                )
            )
        }

        val safeCatalogForUser = OfflinePerfumeMatcher.filterSafeForPrompt(
            items = availableCatalog,
            prompt = prompt,
            userAllergies = userAllergies
        )
        if (safeCatalogForUser.isEmpty()) {
            return AiSommelierOutcome.Success(
                result = OfflinePerfumeMatcher.match(
                    prompt = prompt,
                    availableCatalog = availableCatalog,
                    userAllergies = userAllergies,
                    appLanguage = appLanguage
                )
            )
        }

        return when (val edgeResp = CeliaAiEdgeClient.invoke(prompt, recentMessages, appLanguage)) {
            is AiEdgeResponse.Success -> {
                val safeById = safeCatalogForUser.associateBy { it.id }
                val matchedPerfumes = edgeResp.recommendedProductIds
                    .distinct()
                    .mapNotNull { id -> safeById[id] }
                    .take(3)

                AiSommelierOutcome.Success(
                    result = AiSommelierResult(
                        reply = edgeResp.reply,
                        recommendedPerfumes = matchedPerfumes,
                        followUpSuggestions = edgeResp.followUpSuggestions
                    ),
                    isOfflineFallback = false
                )
            }

            AiEdgeResponse.Unauthorized -> AiSommelierOutcome.Error(
                kind = AiErrorKind.UNAUTHORIZED,
                message = when (appLanguage) {
                    AppLanguage.KZ -> "Celia AI қолдану үшін аккаунтқа қайта кіріңіз."
                    AppLanguage.EN -> "Session expired or missing. Please log in again to use Celia AI."
                    AppLanguage.RU -> "Сессия истекла или требуется вход. Пожалуйста, войдите в аккаунт заново."
                }
            )

            AiEdgeResponse.RateLimited -> AiSommelierOutcome.Error(
                kind = AiErrorKind.RATE_LIMITED,
                message = when (appLanguage) {
                    AppLanguage.KZ -> "Сұраныстар шегі асып кетті. Кейінірек қайталап көріңіз."
                    AppLanguage.EN -> "Too many requests to Celia AI. Please try again later."
                    AppLanguage.RU -> "Превышен лимит запросов к Celia AI. Попробуйте немного позже."
                }
            )

            is AiEdgeResponse.InvalidResponse -> AiSommelierOutcome.Error(
                kind = AiErrorKind.INVALID_RESPONSE,
                message = when (appLanguage) {
                    AppLanguage.KZ -> "Серверден дұрыс емес жауап келді. Қайталап көріңіз."
                    AppLanguage.EN -> "Received an unexpected response format from the server. Please try again."
                    AppLanguage.RU -> "Сервер вернул некорректный ответ. Попробуйте повторить запрос."
                }
            )

            is AiEdgeResponse.TemporaryUnavailable -> {
                val offlineResult = OfflinePerfumeMatcher.match(
                    prompt = prompt,
                    availableCatalog = availableCatalog,
                    userAllergies = userAllergies,
                    appLanguage = appLanguage
                )
                AiSommelierOutcome.Success(
                    result = offlineResult,
                    isOfflineFallback = true
                )
            }
        }
    }
}
