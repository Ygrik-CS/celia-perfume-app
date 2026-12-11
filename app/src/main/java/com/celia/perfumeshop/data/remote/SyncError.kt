package com.celia.perfumeshop.data.remote

import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.ktor.client.plugins.HttpRequestTimeoutException

/**
 * Безопасная классификация ошибок Supabase/Ktor.
 *
 * Exception.message у supabase-kt содержит URL и заголовки запроса,
 * включая Bearer-токен, поэтому его нельзя показывать пользователю.
 */
enum class SyncErrorKind {
    NETWORK,
    UNAUTHORIZED,
    FORBIDDEN,
    RATE_LIMIT,
    SERVER,
    UNKNOWN
}

fun Throwable.toSyncErrorKind(): SyncErrorKind = when (this) {
    is HttpRequestTimeoutException -> SyncErrorKind.NETWORK
    is HttpRequestException -> SyncErrorKind.NETWORK
    is RestException -> when (statusCode) {
        401 -> SyncErrorKind.UNAUTHORIZED
        403 -> SyncErrorKind.FORBIDDEN
        429 -> SyncErrorKind.RATE_LIMIT
        in 500..599 -> SyncErrorKind.SERVER
        else -> SyncErrorKind.UNKNOWN
    }
    else -> SyncErrorKind.UNKNOWN
}

private val TECHNICAL_MESSAGE_MARKERS = listOf(
    "permission denied",
    "row-level security",
    "duplicate key",
    "violates",
    "null value",
    "syntax error",
    "does not exist",
    "constraint"
)

/**
 * Текст бизнес-ошибки, поднятой на сервере через RPC (например, «Недостаточно товара на складе»).
 * Технические сообщения PostgreSQL и тексты Auth наружу не отдаём.
 */
fun Throwable.safeServerMessage(): String? {
    val raw = (this as? PostgrestRestException)?.error?.trim().orEmpty()
    if (raw.isEmpty() || raw.length > 160) return null
    val lower = raw.lowercase()
    val looksTechnical = TECHNICAL_MESSAGE_MARKERS.any { marker -> marker in lower }
    return raw.takeIf { !looksTechnical }
}
