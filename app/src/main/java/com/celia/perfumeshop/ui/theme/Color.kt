package com.celia.perfumeshop.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Фирменная сиренево-фиолетовая палитра из Figma (Celia)
val CeliaLavenderLight = Color(0xFFD5C1F8)   // Светлый перелив градиента
val CeliaLavenderMain = Color(0xFFB799F0)    // Основной лавандовый (шапка, нижний бар, выбранные чипы)
val CeliaVioletMedium = Color(0xFF8C64E2)    // Средний сиреневый
val CeliaVioletDeep = Color(0xFF5E35D8)      // Активная кнопка (Buy / Add to cart / Next / итог теста)
val CeliaIndigoText = Color(0xFF28194E)      // Тёмно-фиолетовый заголовок ("Celia", "Log in", "Sign up")

val CeliaBackgroundWhite = Color(0xFFFFFFFF) // Чистый белый фон экранов
val CeliaCardGray = Color(0xFFF3F3F6)        // Светло-серые карточки товаров и инпуты
val CeliaBorderLight = Color(0xFFE4E0EE)     // Тонкая обводка карточек
val CeliaTextPrimary = Color(0xFF1F1B2E)     // Основной текст
val CeliaTextSecondary = Color(0xFF7D788D)   // Вторичный текст (бренд, подписи)
val CeliaDisabledGray = Color(0xFF75757A)    // Неактивная кнопка в Figma
val CeliaOldPriceRed = Color(0xFFE53935)     // Зачёркнутая старая цена и ошибки валидации
val CeliaStarGold = Color(0xFFFFC107)        // Звёзды рейтинга
val CeliaSuccessGreen = Color(0xFF2E9E5B)    // Статус успешного входа / заказа

val CeliaHeaderGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFC8AFF5),
        Color(0xFFAE8CEB)
    )
)

val CeliaSplashGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFD2BDF7),
        Color(0xFFB392EE),
        Color(0xFF936CE3)
    )
)

val CeliaResultGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF6B42DF),
        Color(0xFF4D24C4)
    )
)