package com.celia.perfumeshop.ui.theme

import com.celia.perfumeshop.data.remote.SyncErrorKind
import com.celia.perfumeshop.data.remote.safeServerMessage
import com.celia.perfumeshop.data.remote.toSyncErrorKind

/** Локализованный текст безопасной ошибки (без URL, заголовков и токенов). */
fun AppStrings.syncErrorText(kind: SyncErrorKind): String = when (kind) {
    SyncErrorKind.NETWORK -> syncErrNetwork
    SyncErrorKind.UNAUTHORIZED -> syncErrAuth
    SyncErrorKind.FORBIDDEN -> syncErrAccess
    SyncErrorKind.RATE_LIMIT -> syncErrRateLimit
    SyncErrorKind.SERVER -> syncErrServer
    SyncErrorKind.UNKNOWN -> syncErrUnknown
}

/**
 * Для бизнес-ошибок из RPC (промокод, остатки) показываем серверный текст,
 * для всего остального — нейтральное сообщение по типу ошибки.
 */
fun AppStrings.syncErrorText(err: Throwable): String {
    val kind = err.toSyncErrorKind()
    return if (kind == SyncErrorKind.UNKNOWN) {
        err.safeServerMessage() ?: syncErrUnknown
    } else {
        syncErrorText(kind)
    }
}
