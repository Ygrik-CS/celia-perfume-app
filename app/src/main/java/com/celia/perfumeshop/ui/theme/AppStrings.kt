package com.celia.perfumeshop.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.celia.perfumeshop.data.CeliaCatalogData

enum class AppLanguage(val code: String, val displayName: String) {
    RU("RU", "Русский"),
    KZ("KZ", "Қазақша"),
    EN("EN", "English")
}

private const val PREFS_NAME = "celia_prefs"
private const val KEY_LANGUAGE = "app_language"

fun loadSavedLanguage(context: Context): AppLanguage {
    val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_LANGUAGE, AppLanguage.RU.code)
    return AppLanguage.entries.firstOrNull { it.code == saved } ?: AppLanguage.RU
}

fun saveLanguage(context: Context, lang: AppLanguage) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_LANGUAGE, lang.code)
        .apply()
}

@Immutable
interface AppStrings {
    // Bottom bar
    val navHome: String
    val navCatalog: String
    val navAi: String
    val navCart: String
    val navProfile: String

    // Auth
    val loginTitle: String
    val registerTitle: String
    val yourName: String
    val yourEmail: String
    val yourPassword: String
    val loginBtn: String
    val createAccountBtn: String
    val forgotPassword: String
    val restoreAction: String
    val haveAccount: String
    val noAccount: String
    val registerAction: String

    // Home
    val searchPlaceholder: String
    val specialOffers: String
    val seeAll: String
    val discountBannerTitle: String
    val discountBannerSub: String
    val categoriesTitle: String
    val catWomen: String
    val catMen: String
    val catUnisex: String
    val catFloral: String
    val catFresh: String
    val newTitle: String
    val bestSellersTitle: String
    val viewMore: String

    // Catalog
    val catalogSearchPlaceholder: String
    val showAllCatalog: String
    val discountsSection: String
    val bestSellersSection: String
    val searchResultsTitle: String
    val foundCount: String
    val budgetUpTo: String
    val hideMyAllergens: String
    val outOfStock: String

    // AI Assistant
    val aiTitle: String
    val aiSubtitle: String
    val aiInputPlaceholder: String
    val aiThinking: String
    val addToCartShort: String
    val aiWelcome: String
    val aiDefaultPrompts: List<String>

    // Detail & Reviews
    val infoTitle: String
    val notesLabel: String
    val longevityLabel: String
    val seasonLabel: String
    val allergenWarningPrefix: String
    val reviewsTitle: String
    val noReviewsYet: String
    val yourRating: String
    val writeReviewLabel: String
    val publishReview: String
    val updateReview: String
    val sending: String
    val inStockPrefix: String
    val pcsUnit: String
    val addToCart: String
    val reviewPublished: String
    val alreadyReviewedHint: String
    val verifiedPurchaseBadge: String

    // Cart
    val cartTitle: String
    val cartEmpty: String
    val deliveryAddressLabel: String
    val totalLabel: String
    val freeDeliveryProgressFormat: String
    val freeDeliveryUnlocked: String

    // CheckoutScreen
    val checkoutTitle: String
    val contactSectionTitle: String
    val proceedToCheckoutBtn: String
    val recipientNameLabel: String
    val recipientPhoneLabel: String
    val deliverySectionTitle: String
    val deliveryCourierTitle: String
    val deliveryCourierSub: String
    val deliveryPickupTitle: String
    val deliveryPickupSub: String
    val deliveryPickupAddress: String
    val deliveryKzPostTitle: String
    val deliveryKzPostSub: String
    val cityLabel: String
    val paymentSectionTitle: String
    val paymentKaspiTitle: String
    val paymentKaspiSub: String
    val paymentCardTitle: String
    val paymentCardSub: String
    val paymentCashTitle: String
    val paymentCashSub: String
    val cardNumberLabel: String
    val cardExpiryLabel: String
    val cardCvvLabel: String
    val testPaymentNote: String
    val promoCodeLabel: String
    val applyPromoBtn: String
    val promoHint: String
    val promoAppliedFormat: String
    val promoInvalid: String
    val commentLabel: String
    val commentPlaceholder: String
    val summaryItemsLabel: String
    val summaryDeliveryLabel: String
    val summaryFree: String
    val summaryDiscountLabel: String
    val confirmAndPayFormat: String
    val processingPayment: String
    val errEnterName: String
    val errEnterPhone: String
    val errEnterAddress: String
    val errEnterCard: String

    // Order Success Receipt & Tracking
    val thankYouOrder: String
    val orderSavedSub: String
    val receiptNumberLabel: String
    val receiptStatusLabel: String
    val receiptRecipientLabel: String
    val receiptDeliveryLabel: String
    val receiptPaymentLabel: String
    val receiptItemsLabel: String
    val receiptDiscountLabel: String
    val receiptTotalPaidLabel: String
    val myOrdersBtn: String
    val returnHome: String
    val cancelOrderBtn: String
    val cancelOrderDialogTitle: String
    val cancelOrderDialogMessage: String
    val cancelOrderConfirm: String
    val cancelOrderDismiss: String
    val orderCancelledMsg: String

    // Favorites
    val favoritesTitle: String
    val productsCountPrefix: String
    val favoritesEmpty: String

    // Profile
    val adminBadge: String
    val adminCardTitle: String
    val adminCardSub: String
    val favoritesMenu: String
    val allergiesEmptyMenu: String
    val allergiesSelectedPrefix: String
    val allergiesHint: String
    val myOrdersMenu: String
    val aboutMenu: String
    val logoutMenu: String
    val languageMenuLabel: String
    val deliveryCityMenu: String
    val cityPickerTitle: String
    val citySearchPlaceholder: String
    val popularCitiesHeader: String
    val allCitiesHeader: String
    val cityNoResults: String
    val cityDeliveryUnavailable: String
    val cityCapabilitiesAll: String
    val cityCapabilitiesCourierPost: String
    val cityCapabilitiesPostOnly: String
    val citySavedFormat: String
    val changeOrderCityAction: String
    val orderCityHint: String
    val methodUnavailableInCity: String
    val contactAndAddressMenu: String
    val contactEmptySub: String
    val contactDialogTitle: String
    val defaultAddressLabel: String
    val addressPlaceholder: String
    val phonePlaceholder: String
    val contactSavedMsg: String
    val darkThemeLabel: String
    val lightThemeLabel: String

    // Admin Panel
    val adminPanelTitle: String
    val adminPanelSub: String
    val tabDashboard: String
    val tabProducts: String
    val tabOrders: String
    val tabPromos: String
    val tabAudit: String
    val tabReviews: String
    val statRevenue: String
    val statOrders: String
    val statAvgOrder: String
    val statProducts: String
    val statUsers: String
    val topProductsTitle: String
    val periodAll: String
    val period30d: String
    val period7d: String
    val selectedCountFormat: String
    val searchCatalogPlaceholder: String
    val searchOrdersPlaceholder: String
    val showMoreFormat: String
    val deleteProductTitle: String
    val deleteProductMsgFormat: String
    val deleteReviewTitle: String
    val deleteReviewMsgFormat: String
    val cancelOrderAdminTitleFormat: String
    val cancelOrderAdminMsgFormat: String
    val deleteBtn: String
    val cancelBtn: String
    val closeBtn: String
    val pickFragranceHeroTitle: String
    val pickFragranceHeroSub: String
    val pickFragranceCta: String
    val collectionsByNeedTitle: String
    val needAll: String
    val needEveryday: String
    val needGift: String
    val needEvening: String
    val needFresh: String
    val emptySearchTitle: String
    val emptySearchSub: String
    val resetFiltersBtn: String
    val askAiInsteadBtn: String
    val retryBtn: String
    val cartRemovedFormat: String
    val undoAction: String
    val cartEmptyHint: String
    val goToCatalogBtn: String
    val cartStockWarningTitle: String
    val cartOutOfStockItem: String
    val cartExceedsStockFormat: String
    val cartFixStockBtn: String
    val cartSaleDiscountLabel: String
    val cartEstimatedDeliveryLabel: String
    val stepRecipient: String
    val stepDelivery: String
    val stepPayment: String
    val stepOfFormat: String
    val nextStepBtn: String
    val favoritesEmptyHint: String
    val productUnavailableTitle: String
    val productUnavailableSub: String
    val findSimilarAiBtn: String
    val productNotFoundTitle: String
    val productNotFoundSub: String
    val trustCardTitle: String
    val trustOriginText: String
    val trustDeliveryReturnText: String
    val verifiedReviewsCountFormat: String
    val verifiedOnlyChip: String
    val supportSectionTitle: String
    val supportContactsText: String
    val deliveryRulesText: String
    val returnRulesText: String
    val a11yClearChat: String
    val a11ySendMessage: String
    val a11yBrandLogo: String
    val a11yRefresh: String
    val a11yFilters: String
    val a11yAddToFavorites: String
    val a11yRemoveFromFavorites: String
    val a11yRemoveFromCart: String
    val a11yDecreaseQty: String
    val a11yIncreaseQty: String
    val a11yStarRatingFormat: String
    val saveBtn: String
    val backBtn: String
    val createPromoBtn: String
    val newPromoTitle: String
    val editPromoTitleFormat: String
    val noPromosMsg: String
    val promoCodeField: String
    val promoPercentLabel: String
    val promoFixedLabel: String
    val promoValueField: String
    val promoMinOrderField: String
    val promoMaxUsesField: String
    val promoPerUserField: String
    val promoCardInfoFormat: String
    val promoUsesInfoFormat: String
    val deletePromoTitle: String
    val deletePromoMsgFormat: String
    val auditEmptyMsg: String
    val restoreVersionTitle: String
    val restoreVersionMsgFormat: String
    val restoreBtn: String
    val restoreOldBtn: String
    val beforeLabel: String
    val afterLabel: String
    val historyTitleFormat: String
    val historyEmptyMsg: String
    val noCancelledSub: String
    val inProgressSub: String
    val lowStockSub: String
    val stockLabel: String
    val deliveryLabel: String
    val paymentLabel: String
    val addPerfumeBtn: String
    val stockControlTitle: String
    val noOrdersFilter: String
    val noReviewsAdmin: String
    val changeOrderStatusLabel: String
    val customerLabel: String

    // About
    val aboutTitle: String
    val aboutDescription: String
    val authorsLine: String

    // Snackbars
    val addedToFav: String
    val removedFromFav: String
    val addedToCartFormat: String
    val allergiesUpdated: String
    val orderCreatedFormat: String
    val dataRefreshed: String
    val homeQuickDiscounts: String
    val homeQuickBestsellers: String
    val homeQuickCatalogFormat: String
    val sectionPurchases: String
    val sectionMyData: String
    val sectionPersonalization: String
    val sectionHelpAndInfo: String
    val activeOrderTitle: String
    val expectedDeliveryFormat: String
    val noOrdersCompact: String
    val toCatalogShort: String
    val purchasedPerfumesMenu: String
    val leaveReviewShort: String
    val noPurchasedYet: String
    val addressesAndDeliveryMenu: String
    val myPreferencesMenu: String
    val settingsMenu: String
    val settingsAppearanceSection: String
    val settingsAccountSection: String
    val appThemeLabel: String
    val personalDataMenu: String
    val changePasswordMenu: String
    val changePasswordDialogTitle: String
    val changePasswordDialogMsgFormat: String
    val changePasswordSentMsg: String
    val sendBtn: String
    val logoutConfirmTitle: String
    val logoutConfirmMsg: String
    val logoutConfirmBtn: String
    val ordersTabLabel: String
    val purchasedTabLabel: String
    val profileAndContactsMenu: String
    val deliveryAddressesMenu: String
    val courierFreeUnlockedSub: String
    val courierAddMoreSubFormat: String
    val orderCompositionTitle: String
    val confirmOrderBtn: String
    val recipientAndAddressTitle: String
    val syncErrNetwork: String
    val syncErrAuth: String
    val syncErrAccess: String
    val syncErrRateLimit: String
    val syncErrServer: String
    val syncErrUnknown: String
    val syncErrPartialLoad: String
    val errAuthEnterName: String
    val errAuthInvalidEmail: String
    val errAuthShortPassword: String
    val errAuthInvalidCredentials: String
    val errAuthEmailNotConfirmed: String
    val errAuthUserExists: String
    val errAuthConnection: String
    val errAuthResetEmailRequired: String
    val authResetEmailSentFormat: String
    val errAuthResetFailedFormat: String
    val errReviewPublishFormat: String
    val errAuthRequired: String
    val adminNewPerfumeTitle: String
    val adminEditPerfumeTitle: String
    val adminUploadingPhoto: String
    val adminPhotoUploaded: String
    val adminUploadPhotoBtn: String
    val adminFieldName: String
    val adminFieldBrand: String
    val adminFieldPrice: String
    val adminFieldOldPrice: String
    val adminFieldStock: String
    val adminFieldVolume: String
    val adminFieldGender: String
    val adminFieldFamily: String
    val adminFieldSeasonIntensity: String
    val adminFieldLongevity: String
    val adminFieldNotes: String
    val adminFieldAiTags: String
    val adminFieldAllergens: String
    val adminFieldFallbackCover: String
    val adminFieldDescription: String
    val adminFlagNew: String
    val adminFlagBest: String
    val adminFlagPremium: String
    val adminErrNamePrice: String
    val adminErrOldPriceLow: String
    val adminSaving: String
    val adminProductAddedFormat: String
    val adminProductUpdatedFormat: String
    val adminReviewDeleted: String
}

fun stringsFor(lang: AppLanguage): AppStrings = when (lang) {
    AppLanguage.RU -> RuStrings
    AppLanguage.KZ -> KzStrings
    AppLanguage.EN -> EnStrings
}

private object RuStrings : AppStrings {
    override val navHome = "Главная"
    override val navCatalog = "Каталог"
    override val navAi = "Celia AI"
    override val navCart = "Корзина"
    override val navProfile = "Профиль"

    override val loginTitle = "Вход"
    override val registerTitle = "Регистрация"
    override val yourName = "Ваше имя:"
    override val yourEmail = "Ваш email:"
    override val yourPassword = "Ваш пароль:"
    override val loginBtn = "Войти"
    override val createAccountBtn = "Создать аккаунт"
    override val forgotPassword = "Забыли пароль? "
    override val restoreAction = "Восстановить"
    override val haveAccount = "Уже есть аккаунт? "
    override val noAccount = "Нет аккаунта? "
    override val registerAction = "Зарегистрироваться"

    override val searchPlaceholder = "Поиск духов или нот"
    override val specialOffers = "Спецпредложения"
    override val seeAll = "все"
    override val discountBannerTitle = "СКИДКИ\nДО 20%"
    override val discountBannerSub = "Выгодные предложения\nна любимые ароматы"
    override val categoriesTitle = "Категории:"
    override val catWomen = "Женские"
    override val catMen = "Мужские"
    override val catUnisex = "Унисекс"
    override val catFloral = "Цветочные"
    override val catFresh = "Свежие"
    override val newTitle = "Новинки:"
    override val bestSellersTitle = "ХИТЫ\nПРОДАЖ"
    override val viewMore = "Смотреть все »"

    override val catalogSearchPlaceholder = "Поиск по названию, бренду, нотам"
    override val showAllCatalog = "Показать весь каталог"
    override val discountsSection = "Акции и скидки"
    override val bestSellersSection = "Хиты продаж"
    override val searchResultsTitle = "Результаты поиска"
    override val foundCount = "Найдено:"
    override val budgetUpTo = "Бюджет до:"
    override val hideMyAllergens = "Скрыть мои аллергены"
    override val outOfStock = "Нет в наличии"

    override val aiTitle = "Celia AI • Сомелье"
    override val aiSubtitle = "Подбор духов по характеру человека, предпочтениям и бюджету"
    override val aiInputPlaceholder = "Опишите человека или желаемый аромат..."
    override val aiThinking = "Celia AI подбирает ароматы из каталога..."
    override val addToCartShort = "В корзину"
    override val aiWelcome = "Привет! Я Celia AI — ваш персональный парфюмерный сомелье.\nОпишите свои предпочтения или расскажите о человеке, которому выбираете подарок (характер, кем работает, повод и бюджет) — и я подберу лучшие духи из нашего каталога!"
    override val aiDefaultPrompts = listOf(
            "Духи в подарок брату-айтишнику",
            "Нежный аромат на каждый день",
            "Статусный парфюм до 45 000 ТГ"
    )
    override val infoTitle = "Информация"
    override val notesLabel = "Ноты:"
    override val longevityLabel = "Стойкость:"
    override val seasonLabel = "Сезон:"
    override val allergenWarningPrefix = "Внимание: аромат содержит ваши личные аллергены:"
    override val reviewsTitle = "Отзывы покупателей"
    override val noReviewsYet = "Пока нет отзывов. Будьте первым, кто оценит этот аромат!"
    override val yourRating = "Ваша оценка:"
    override val writeReviewLabel = "Ваш отзыв"
    override val publishReview = "Опубликовать отзыв"
    override val updateReview = "Обновить отзыв"
    override val sending = "Отправка..."
    override val inStockPrefix = "В наличии:"
    override val pcsUnit = "шт."
    override val addToCart = "В корзину"
    override val reviewPublished = "Отзыв сохранён"
    override val alreadyReviewedHint = "Вы уже оставили отзыв — новый текст обновит его."
    override val verifiedPurchaseBadge = "Проверенная покупка"
    override val cartTitle = "Корзина"
    override val cartEmpty = "Корзина пока пуста"
    override val deliveryAddressLabel = "Адрес доставки"
    override val totalLabel = "Итого:"
    override val freeDeliveryProgressFormat = "До бесплатной доставки курьером осталось %d ТГ"
    override val freeDeliveryUnlocked = "Бесплатная курьерская доставка разблокирована!"
    override val checkoutTitle = "Оформление заказа"
    override val contactSectionTitle = "Контактные данные"
    override val proceedToCheckoutBtn = "Перейти к оформлению"
    override val recipientNameLabel = "Имя получателя"
    override val recipientPhoneLabel = "Телефон (+7 7XX ...)"
    override val deliverySectionTitle = "Способ доставки"
    override val deliveryCourierTitle = "Курьером до двери"
    override val deliveryCourierSub = "1 500 ТГ (бесплатно от 30 000 ТГ)"
    override val deliveryPickupTitle = "Самовывоз из бутика"
    override val deliveryPickupSub = "Бесплатно • Алматы"
    override val deliveryPickupAddress = "г. Алматы, ул. Сатпаева 22 (бутик Celia)"
    override val deliveryKzPostTitle = "Казпочта по Казахстану"
    override val deliveryKzPostSub = "2 000 ТГ • 3–7 дней"
    override val cityLabel = "Город"
    override val paymentSectionTitle = "Способ оплаты"
    override val paymentKaspiTitle = "Kaspi QR / Kaspi Pay"
    override val paymentKaspiSub = "Быстрая оплата через приложение Kaspi.kz"
    override val paymentCardTitle = "Банковская карта"
    override val paymentCardSub = "Visa / Mastercard"
    override val paymentCashTitle = "Наличными курьеру"
    override val paymentCashSub = "Оплата при получении"
    override val cardNumberLabel = "Номер карты"
    override val cardExpiryLabel = "ММ/ГГ"
    override val cardCvvLabel = "CVV"
    override val testPaymentNote = "Демо-режим: данные карты не списываются"
    override val promoCodeLabel = "Промокод"
    override val applyPromoBtn = "Применить"
    override val promoHint = "Доступны: CELIA10, WELCOME, SATBAYEV"
    override val promoAppliedFormat = "Промокод %s применён (−%d ТГ)"
    override val promoInvalid = "Промокод недействителен или не выполнены условия"
    override val commentLabel = "Комментарий"
    override val commentPlaceholder = "Пожелания к доставке или упаковке..."
    override val summaryItemsLabel = "Товары"
    override val summaryDeliveryLabel = "Доставка"
    override val summaryFree = "Бесплатно"
    override val summaryDiscountLabel = "Скидка"
    override val processingPayment = "Оформляем заказ..."
    override val confirmAndPayFormat = "Подтвердить и оплатить • %d ТГ"
    override val errEnterName = "Укажите имя получателя"
    override val errEnterPhone = "Введите корректный номер телефона"
    override val errEnterAddress = "Укажите адрес доставки"
    override val errEnterCard = "Проверьте данные банковской карты"
    override val thankYouOrder = "Спасибо за заказ!"
    override val orderSavedSub = "Заказ сохранён в облачной базе и доступен в профиле."
    override val receiptNumberLabel = "Номер заказа"
    override val receiptStatusLabel = "Статус"
    override val receiptRecipientLabel = "Получатель"
    override val receiptDeliveryLabel = "Доставка"
    override val receiptPaymentLabel = "Оплата"
    override val receiptItemsLabel = "Состав"
    override val receiptDiscountLabel = "Скидка"
    override val receiptTotalPaidLabel = "Итого к оплате"
    override val myOrdersBtn = "Мои заказы"
    override val returnHome = "На главную"
    override val favoritesTitle = "Избранное"
    override val productsCountPrefix = "Товаров:"
    override val favoritesEmpty = "В избранном пока пусто"
    override val adminBadge = "АДМИН"
    override val adminPanelTitle = "Админ-панель бутика"
    override val adminPanelSub = "Товары, заказы, промокоды и аналитика"
    override val changeOrderCityAction = "Изменить"
    override val orderCityHint = "Город можно изменить только для этого заказа — профиль не изменится."
    override val cityPickerTitle = "Выберите город доставки"
    override val citySearchPlaceholder = "Поиск города..."
    override val popularCitiesHeader = "Популярные города"
    override val allCitiesHeader = "Все города"
    override val cityNoResults = "Город не найден"
    override val citySavedFormat = "Город доставки: %s"
    override val contactDialogTitle = "Контактные данные"
    override val contactSavedMsg = "Контакты сохранены"
    override val cancelOrderBtn = "Отменить заказ"
    override val orderCancelledMsg = "Заказ отменён"
    override val aboutMenu = "О приложении"
    override val logoutMenu = "Выйти из аккаунта"
    override val tabDashboard = "Обзор"
    override val tabProducts = "Товары"
    override val tabOrders = "Заказы"
    override val tabPromos = "Промокоды"
    override val tabAudit = "Журнал"
    override val tabReviews = "Отзывы"
    override val periodAll = "Всё время"
    override val period7d = "7 дней"
    override val period30d = "30 дней"
    override val topProductsTitle = "Популярные товары"
    override val searchOrdersPlaceholder = "Поиск по номеру, клиенту, телефону..."
    override val showMoreFormat = "Показать ещё (%d)"
    override val deleteProductTitle = "Удалить товар?"
    override val deleteProductMsgFormat = "Вы уверены, что хотите удалить «%s»?"
    override val deleteReviewTitle = "Удалить отзыв?"
    override val deleteReviewMsgFormat = "Удалить отзыв пользователя %s?"
    override val cancelOrderAdminTitleFormat = "Отменить заказ %s?"
    override val cancelOrderAdminMsgFormat = "Состав: %s. Остатки товаров вернутся на склад."
    override val deleteBtn = "Удалить"
    override val cancelBtn = "Отмена"
    override val closeBtn = "Закрыть"
    override val pickFragranceHeroTitle = "Подобрать аромат"
    override val pickFragranceHeroSub = "Опишите характер, повод или бюджет — Celia AI подберёт идеальный флакон"
    override val pickFragranceCta = "Открыть Celia AI"
    override val collectionsByNeedTitle = "Подборки по случаю"
    override val needAll = "Все"
    override val needEveryday = "На каждый день"
    override val needGift = "В подарок"
    override val needEvening = "Вечерние"
    override val needFresh = "Свежие"
    override val emptySearchTitle = "Ничего не найдено"
    override val emptySearchSub = "Попробуйте изменить запрос, сбросить фильтры или спросить Celia AI."
    override val resetFiltersBtn = "Сбросить фильтры"
    override val askAiInsteadBtn = "Спросить Celia AI"
    override val retryBtn = "Повторить"
    override val cartRemovedFormat = "«%s» удалён из корзины"
    override val undoAction = "Отменить"
    override val cartEmptyHint = "Добавьте любимые ароматы из каталога или воспользуйтесь подбором Celia AI."
    override val goToCatalogBtn = "Перейти в каталог"
    override val cartStockWarningTitle = "Проверьте наличие товаров"
    override val cartOutOfStockItem = "Нет в наличии — удалите из корзины"
    override val cartExceedsStockFormat = "В наличии только %d шт."
    override val cartFixStockBtn = "Исправить автоматически"
    override val cartSaleDiscountLabel = "Скидка по акциям"
    override val cartEstimatedDeliveryLabel = "Доставка (ориентировочно)"
    override val stepRecipient = "Получатель"
    override val stepDelivery = "Доставка"
    override val stepPayment = "Оплата"
    override val stepOfFormat = "Шаг %d из 3"
    override val nextStepBtn = "Далее"
    override val favoritesEmptyHint = "Нажимайте на сердечко в каталоге, чтобы сохранять и сравнивать любимые ароматы."
    override val productUnavailableTitle = "Аромат временно недоступен"
    override val productUnavailableSub = "Товара сейчас нет на складе. Celia AI подберёт похожий аромат по нотам и характеру."
    override val findSimilarAiBtn = "Подобрать похожий в Celia AI"
    override val productNotFoundTitle = "Товар не найден"
    override val productNotFoundSub = "Возможно, аромат был удалён из каталога или ссылка устарела."
    override val trustCardTitle = "Гарантии бутика Celia"
    override val trustOriginText = "Оригинальные композиции от официальных поставщиков и хранение при 18–22 °C."
    override val trustDeliveryReturnText = "Доставка по Алматы и РК. Возврат невскрытой упаковки — в течение 14 дней."
    override val verifiedReviewsCountFormat = "Подтверждённых покупок: %d из %d"
    override val verifiedOnlyChip = "Только подтверждённые"
    override val supportSectionTitle = "Поддержка, доставка и возврат"
    override val supportContactsText = "Поддержка: support@celia.kz • +7 (727) 310-24-24 • ежедневно 09:00–21:00"
    override val deliveryRulesText = "Доставка: Алматы — курьер 1 500 ТГ (бесплатно от 30 000 ТГ) и самовывоз; по РК — курьер в крупных городах или Казпочта 2 000 ТГ."
    override val returnRulesText = "Возврат: в течение 14 дней с момента получения при сохранении заводской плёнки и чека заказа."
    override val a11yClearChat = "Очистить чат"
    override val a11ySendMessage = "Отправить сообщение"
    override val a11yBrandLogo = "Логотип Celia"
    override val a11yRefresh = "Обновить данные"
    override val a11yFilters = "Фильтры"
    override val a11yAddToFavorites = "Добавить в избранное"
    override val a11yRemoveFromFavorites = "Убрать из избранного"
    override val a11yRemoveFromCart = "Удалить из корзины"
    override val a11yDecreaseQty = "Уменьшить количество"
    override val a11yIncreaseQty = "Увеличить количество"
    override val a11yStarRatingFormat = "Оценка %d из 5"
    override val saveBtn = "Сохранить"
    override val backBtn = "Назад"
    override val createPromoBtn = "Создать промокод"
    override val newPromoTitle = "Новый промокод"
    override val editPromoTitleFormat = "Редактировать %s"
    override val noPromosMsg = "Промокоды не созданы"
    override val promoCodeField = "Код"
    override val promoPercentLabel = "Процент (%)"
    override val promoFixedLabel = "Сумма (ТГ)"
    override val promoValueField = "Скидка"
    override val promoMinOrderField = "Мин. заказ"
    override val promoMaxUsesField = "Макс. всего"
    override val promoPerUserField = "На клиента"
    override val promoCardInfoFormat = "Скидка %s • от %d %s"
    override val promoUsesInfoFormat = "Использовано: %d / %s • на клиента: %d"
    override val deletePromoTitle = "Удалить промокод?"
    override val deletePromoMsgFormat = "Удалить промокод %s?"
    override val auditEmptyMsg = "Журнал изменений пуст"
    override val restoreVersionTitle = "Восстановить версию?"
    override val restoreVersionMsgFormat = "Откатить «%s» к состоянию: %s?"
    override val restoreBtn = "Восстановить"
    override val restoreOldBtn = "Откатить"
    override val beforeLabel = "Было:"
    override val afterLabel = "Стало:"
    override val historyTitleFormat = "История: %s"
    override val historyEmptyMsg = "История изменений пуста"
    override val noCancelledSub = "Без отменённых"
    override val inProgressSub = "В работе"
    override val lowStockSub = "Мало на складе"
    override val stockLabel = "Склад:"
    override val deliveryLabel = "Доставка:"
    override val paymentLabel = "Оплата:"
    override val addPerfumeBtn = "Добавить аромат"
    override val stockControlTitle = "Контроль остатков"
    override val noOrdersFilter = "Заказы не найдены"
    override val noReviewsAdmin = "Отзывов пока нет"
    override val changeOrderStatusLabel = "Статус заказа:"
    override val customerLabel = "Клиент:"
    override val aboutTitle = "О приложении"
    override val aboutDescription = "Celia — мобильный парфюмерный бутик с ИИ-сомелье, умным подбором по характеру и аллергенам, а также облачной синхронизацией через Supabase."
    override val authorsLine = "Авторы: Измайлова Нурсулу, Исламберді Алижан"
    override val addedToFav = "Добавлено в избранное"
    override val removedFromFav = "Удалено из избранного"
    override val addedToCartFormat = "«%s» добавлен в корзину"
    override val allergiesUpdated = "Список аллергенов обновлён"
    override val orderCreatedFormat = "Заказ %s оформлен!"
    override val dataRefreshed = "Данные обновлены"
    override val homeQuickDiscounts = "Скидки"
    override val homeQuickBestsellers = "Хиты продаж"
    override val homeQuickCatalogFormat = "Весь каталог (%d)"
    override val sectionPurchases = "ПОКУПКИ"
    override val sectionMyData = "МОИ ДАННЫЕ"
    override val sectionPersonalization = "ПЕРСОНАЛИЗАЦИЯ"
    override val sectionHelpAndInfo = "ИНФОРМАЦИЯ И ПОМОЩЬ"
    override val activeOrderTitle = "Активный заказ"
    override val expectedDeliveryFormat = "Ожидаемая доставка: %s"
    override val noOrdersCompact = "Заказов пока нет"
    override val toCatalogShort = "В каталог"
    override val purchasedPerfumesMenu = "Купленные ароматы"
    override val leaveReviewShort = "Оставить отзыв"
    override val noPurchasedYet = "Здесь появятся купленные вами ароматы — после заказа можно оставить подтверждённый отзыв."
    override val addressesAndDeliveryMenu = "Адреса и доставка"
    override val myPreferencesMenu = "Мои ароматы и аллергены"
    override val settingsMenu = "Настройки"
    override val settingsAppearanceSection = "ВНЕШНИЙ ВИД"
    override val settingsAccountSection = "АККАУНТ И БЕЗОПАСНОСТЬ"
    override val appThemeLabel = "Тема приложения"
    override val personalDataMenu = "Личные данные"
    override val changePasswordMenu = "Сменить пароль"
    override val changePasswordDialogTitle = "Смена пароля"
    override val changePasswordDialogMsgFormat = "Отправить ссылку для смены пароля на %s?"
    override val changePasswordSentMsg = "Письмо для смены пароля отправлено на вашу почту"
    override val sendBtn = "Отправить"
    override val logoutConfirmTitle = "Выйти из аккаунта?"
    override val logoutConfirmMsg = "Вы сможете снова войти по своему email и паролю. Корзина и заказы сохранятся в облаке."
    override val logoutConfirmBtn = "Выйти"
    override val ordersTabLabel = "Заказы"
    override val purchasedTabLabel = "Купленные"
    override val profileAndContactsMenu = "Профиль и контакты"
    override val deliveryAddressesMenu = "Адреса доставки"
    override val courierFreeUnlockedSub = "1–2 дня • Бесплатно от 30 000 ТГ"
    override val courierAddMoreSubFormat = "1–2 дня • Добавьте ещё на %d %s для бесплатной доставки"
    override val orderCompositionTitle = "Состав заказа"
    override val confirmOrderBtn = "Подтвердить заказ"
    override val recipientAndAddressTitle = "Получатель и адрес"
    override val cancelOrderDialogTitle = "Отменить заказ?"
    override val cancelOrderDialogMessage = "Товары вернутся на склад, а промокод будет отменён."
    override val cancelOrderConfirm = "Отменить заказ"
    override val cancelOrderDismiss = "Не отменять"
    override val adminCardTitle = "Админ-панель бутика"
    override val adminCardSub = "Товары, заказы, промокоды и аналитика"
    override val favoritesMenu = "Избранное"
    override val allergiesEmptyMenu = "Личные аллергены: не выбраны"
    override val allergiesSelectedPrefix = "Личные аллергены:"
    override val allergiesHint = "Отметьте нежелательные компоненты — мы скроем их при подборе."
    override val myOrdersMenu = "Мои заказы"
    override val languageMenuLabel = "Язык"
    override val deliveryCityMenu = "Город доставки:"
    override val cityDeliveryUnavailable = "Доставка недоступна"
    override val cityCapabilitiesAll = "Курьер • Самовывоз • Казпочта"
    override val cityCapabilitiesCourierPost = "Курьер • Казпочта"
    override val cityCapabilitiesPostOnly = "Только Казпочта"
    override val methodUnavailableInCity = "Недоступно для выбранного города"
    override val contactAndAddressMenu = "Контакты и адрес доставки:"
    override val contactEmptySub = "Не указаны"
    override val defaultAddressLabel = "Адрес по умолчанию"
    override val addressPlaceholder = "Улица, дом, квартира"
    override val phonePlaceholder = "+7 700 000 00 00"
    override val darkThemeLabel = "Тёмная тема"
    override val lightThemeLabel = "Светлая тема"
    override val statRevenue = "Выручка"
    override val statOrders = "Заказы"
    override val statAvgOrder = "Средний чек"
    override val statProducts = "Товары"
    override val statUsers = "Клиенты"
    override val selectedCountFormat = "Выбрано: %d"
    override val searchCatalogPlaceholder = "Поиск по каталогу..."
    override val syncErrNetwork = "Нет соединения с сервером. Проверьте интернет и попробуйте ещё раз."
    override val syncErrAuth = "Сессия истекла. Войдите в аккаунт заново."
    override val syncErrAccess = "Нет доступа к этому действию."
    override val syncErrRateLimit = "Слишком много запросов. Попробуйте через минуту."
    override val syncErrServer = "Сервер временно недоступен. Попробуйте позже."
    override val syncErrUnknown = "Не удалось синхронизировать данные. Попробуйте ещё раз."
    override val syncErrPartialLoad = "Часть данных не загрузилась. Потяните вниз, чтобы обновить."
    override val errAuthEnterName = "Введите ваше имя"
    override val errAuthInvalidEmail = "Введите корректный email"
    override val errAuthShortPassword = "Минимум 6 символов"
    override val errAuthInvalidCredentials = "Неверный email или пароль"
    override val errAuthEmailNotConfirmed = "Подтвердите почту по ссылке из письма"
    override val errAuthUserExists = "Этот email уже зарегистрирован"
    override val errAuthConnection = "Ошибка подключения к серверу"
    override val errAuthResetEmailRequired = "Укажите email для сброса пароля"
    override val authResetEmailSentFormat = "Инструкция по сбросу пароля отправлена на %s"
    override val errAuthResetFailedFormat = "Не удалось отправить письмо: %s"
    override val errReviewPublishFormat = "Ошибка публикации отзыва: %s"
    override val errAuthRequired = "Необходима авторизация"
    override val adminNewPerfumeTitle = "Новый парфюм"
    override val adminEditPerfumeTitle = "Редактировать парфюм"
    override val adminUploadingPhoto = "Загрузка в Supabase Storage..."
    override val adminPhotoUploaded = "Фото загружено (выбрать другое)"
    override val adminUploadPhotoBtn = "Загрузить фото флакона из галереи"
    override val adminFieldName = "Название духов *"
    override val adminFieldBrand = "Бренд *"
    override val adminFieldPrice = "Цена (ТГ) *"
    override val adminFieldOldPrice = "Старая цена"
    override val adminFieldStock = "Склад (шт.)"
    override val adminFieldVolume = "Объём (мл)"
    override val adminFieldGender = "Категория (пол):"
    override val adminFieldFamily = "Семейство аромата:"
    override val adminFieldSeasonIntensity = "Сезон и интенсивность:"
    override val adminFieldLongevity = "Стойкость"
    override val adminFieldNotes = "Ноты (через запятую)"
    override val adminFieldAiTags = "Теги характера для ИИ (через запятую)"
    override val adminFieldAllergens = "Аллергены в составе:"
    override val adminFieldFallbackCover = "Базовая обложка (если не загружено своё фото):"
    override val adminFieldDescription = "Описание аромата"
    override val adminFlagNew = "Новинка"
    override val adminFlagBest = "Хит"
    override val adminFlagPremium = "Премиум"
    override val adminErrNamePrice = "Укажите название и корректную цену"
    override val adminErrOldPriceLow = "Старая цена не может быть меньше текущей"
    override val adminSaving = "Сохранение..."
    override val adminProductAddedFormat = "Аромат «%s» добавлен в каталог"
    override val adminProductUpdatedFormat = "Аромат «%s» обновлён"
    override val adminReviewDeleted = "Отзыв удалён"
}

private object KzStrings : AppStrings {
    override val navHome = "Басты бет"
    override val navCatalog = "Каталог"
    override val navAi = "Celia AI"
    override val navCart = "Себет"
    override val navProfile = "Профиль"

    override val loginTitle = "Кіру"
    override val registerTitle = "Тіркелу"
    override val yourName = "Атыңыз:"
    override val yourEmail = "Электрондық пошта:"
    override val yourPassword = "Құпиясөз:"
    override val loginBtn = "Кіру"
    override val createAccountBtn = "Аккаунт ашу"
    override val forgotPassword = "Құпиясөзді ұмыттыңыз ба? "
    override val restoreAction = "Қалпына келтіру"
    override val haveAccount = "Аккаунтыңыз бар ма? "
    override val noAccount = "Аккаунтыңыз жоқ па? "
    override val registerAction = "Тіркелу"

    override val searchPlaceholder = "Парфюм немесе нота іздеу"
    override val specialOffers = "Арнайы ұсыныстар"
    override val seeAll = "барлығы"
    override val discountBannerTitle = "20% ДЕЙІН\nЖЕҢІЛДІК"
    override val discountBannerSub = "Сүйікті хош иістерге\nтиімді ұсыныстар"
    override val categoriesTitle = "Санаттар:"
    override val catWomen = "Әйелдерге"
    override val catMen = "Ерлерге"
    override val catUnisex = "Унисекс"
    override val catFloral = "Гүлді"
    override val catFresh = "Балғын"
    override val newTitle = "Жаңа өнімдер:"
    override val bestSellersTitle = "ХИТ\nСАТЫЛЫМ"
    override val viewMore = "Барлығын көру »"

    override val catalogSearchPlaceholder = "Атауы, бренді, нотасы бойынша іздеу"
    override val showAllCatalog = "Бүкіл каталогты көру"
    override val discountsSection = "Акциялар мен жеңілдіктер"
    override val bestSellersSection = "Хит сатылымдар"
    override val searchResultsTitle = "Іздеу нәтижелері"
    override val foundCount = "Табылды:"
    override val budgetUpTo = "Бюджет шегі:"
    override val hideMyAllergens = "Аллергендерімді жасыру"
    override val outOfStock = "Қоймада жоқ"

    override val aiTitle = "Celia AI • Сомелье"
    override val aiSubtitle = "Мінезге, талғамға және бюджетке сай парфюм таңдау"
    override val aiInputPlaceholder = "Адамды немесе қалаған иісті сипаттаңыз..."
    override val aiThinking = "Celia AI каталогтан хош иіс таңдап жатыр..."
    override val addToCartShort = "Себетке"
    override val aiWelcome = "Сәлем! Мен Celia AI — сіздің жеке парфюм сомельеңізмін.\nТалғамыңызды немесе сыйлық таңдап жүрген адамыңызды (мінезі, мамандығы, бюджеті) сипаттап беріңіз — каталогтан ең үздік иістерді тауып беремін!"
    override val aiDefaultPrompts = listOf(
            "Ағама сыйлық, IT саласында істейді",
            "Күнделікті нәзік хош иіс",
            "45 000 ТГ дейінгі мәртебелі парфюм"
    )
    override val infoTitle = "Ақпарат"
    override val notesLabel = "Ноталары:"
    override val longevityLabel = "Тұрақтылығы:"
    override val seasonLabel = "Маусымы:"
    override val allergenWarningPrefix = "Назар аударыңыз: құрамында сіздің аллергендеріңіз бар:"
    override val reviewsTitle = "Сатып алушылар пікірі"
    override val noReviewsYet = "Әзірге пікір жоқ. Бірінші болып бағалаңыз!"
    override val yourRating = "Сіздің бағаңыз:"
    override val writeReviewLabel = "Пікіріңіз"
    override val publishReview = "Пікір жариялау"
    override val updateReview = "Пікірді жаңарту"
    override val sending = "Жіберілуде..."
    override val inStockPrefix = "Қоймада:"
    override val pcsUnit = "дана"
    override val addToCart = "Себетке"
    override val reviewPublished = "Пікір сақталды"
    override val alreadyReviewedHint = "Сіз пікір қалдырдыңыз — жаңа мәтін оны жаңартады."
    override val verifiedPurchaseBadge = "Расталған сатып алу"
    override val cartTitle = "Себет"
    override val cartEmpty = "Себет әзірге бос"
    override val deliveryAddressLabel = "Жеткізу мекенжайы"
    override val totalLabel = "Барлығы:"
    override val freeDeliveryProgressFormat = "Тегін жеткізуге дейін %d ТГ қалды"
    override val freeDeliveryUnlocked = "Тегін курьерлік жеткізу қолжетімді!"
    override val checkoutTitle = "Тапсырысты рәсімдеу"
    override val contactSectionTitle = "Байланыс деректері"
    override val proceedToCheckoutBtn = "Рәсімдеуге өту"
    override val recipientNameLabel = "Алушының аты-жөні"
    override val recipientPhoneLabel = "Телефон (+7 7XX ...)"
    override val deliverySectionTitle = "Жеткізу тәсілі"
    override val deliveryCourierTitle = "Курьермен есікке дейін"
    override val deliveryCourierSub = "1 500 ТГ (30 000 ТГ-ден тегін)"
    override val deliveryPickupTitle = "Бутиктен өзі әкету"
    override val deliveryPickupSub = "Тегін • Алматы"
    override val deliveryPickupAddress = "Алматы қ., Сәтбаев к-сі 22 (Celia бутигі)"
    override val deliveryKzPostTitle = "Қазпошта (ҚР бойынша)"
    override val deliveryKzPostSub = "2 000 ТГ • 3–7 күн"
    override val cityLabel = "Қала"
    override val paymentSectionTitle = "Төлем тәсілі"
    override val paymentKaspiTitle = "Kaspi QR / Kaspi Pay"
    override val paymentKaspiSub = "Kaspi.kz қосымшасы арқылы жылдам төлем"
    override val paymentCardTitle = "Банк картасы"
    override val paymentCardSub = "Visa / Mastercard"
    override val paymentCashTitle = "Курьерге қолма-қол"
    override val paymentCashSub = "Алған кезде төлеу"
    override val cardNumberLabel = "Карта нөмірі"
    override val cardExpiryLabel = "АА/ЖЖ"
    override val cardCvvLabel = "CVV"
    override val testPaymentNote = "Демо-режим: картадан қаражат алынбайды"
    override val promoCodeLabel = "Промокод"
    override val applyPromoBtn = "Қолдану"
    override val promoHint = "Қолжетімді: CELIA10, WELCOME, SATBAYEV"
    override val promoAppliedFormat = "%s промокоды қолданылды (−%d ТГ)"
    override val promoInvalid = "Промокод жарамсыз немесе шарттары орындалмады"
    override val commentLabel = "Түсініктеме"
    override val commentPlaceholder = "Жеткізу немесе қаптау бойынша тілектер..."
    override val summaryItemsLabel = "Тауарлар"
    override val summaryDeliveryLabel = "Жеткізу"
    override val summaryFree = "Тегін"
    override val summaryDiscountLabel = "Жеңілдік"
    override val processingPayment = "Тапсырыс рәсімделуде..."
    override val confirmAndPayFormat = "Растау және төлеу • %d ТГ"
    override val errEnterName = "Алушының атын енгізіңіз"
    override val errEnterPhone = "Дұрыс телефон нөмірін енгізіңіз"
    override val errEnterAddress = "Жеткізу мекенжайын енгізіңіз"
    override val errEnterCard = "Банк картасының деректерін тексеріңіз"
    override val thankYouOrder = "Тапсырысыңызға рақмет!"
    override val orderSavedSub = "Тапсырыс бұлтты базада сақталды және профильде қолжетімді."
    override val receiptNumberLabel = "Тапсырыс нөмірі"
    override val receiptStatusLabel = "Мәртебесі"
    override val receiptRecipientLabel = "Алушы"
    override val receiptDeliveryLabel = "Жеткізу"
    override val receiptPaymentLabel = "Төлем"
    override val receiptItemsLabel = "Құрамы"
    override val receiptDiscountLabel = "Жеңілдік"
    override val receiptTotalPaidLabel = "Төленетін сома"
    override val myOrdersBtn = "Менің тапсырыстарым"
    override val returnHome = "Басты бетке"
    override val favoritesTitle = "Таңдаулылар"
    override val productsCountPrefix = "Тауарлар:"
    override val favoritesEmpty = "Таңдаулылар әзірге бос"
    override val adminBadge = "ӘКІМШІ"
    override val adminPanelTitle = "Бутик әкімші тақтасы"
    override val adminPanelSub = "Тауарлар, тапсырыстар, промокодтар және аналитика"
    override val changeOrderCityAction = "Өзгерту"
    override val orderCityHint = "Қаланы тек осы тапсырыс үшін өзгертуге болады — профиль өзгермейді."
    override val cityPickerTitle = "Жеткізу қаласын таңдаңыз"
    override val citySearchPlaceholder = "Қаланы іздеу..."
    override val popularCitiesHeader = "Танымал қалалар"
    override val allCitiesHeader = "Барлық қалалар"
    override val cityNoResults = "Қала табылмады"
    override val citySavedFormat = "Жеткізу қаласы: %s"
    override val contactDialogTitle = "Байланыс деректері"
    override val contactSavedMsg = "Байланыс деректері сақталды"
    override val cancelOrderBtn = "Тапсырыстан бас тарту"
    override val orderCancelledMsg = "Тапсырыс жойылды"
    override val aboutMenu = "Қосымша туралы"
    override val logoutMenu = "Аккаунттан шығу"
    override val tabDashboard = "Шолу"
    override val tabProducts = "Тауарлар"
    override val tabOrders = "Тапсырыстар"
    override val tabPromos = "Промокодтар"
    override val tabAudit = "Журнал"
    override val tabReviews = "Пікірлер"
    override val periodAll = "Барлық уақыт"
    override val period7d = "7 күн"
    override val period30d = "30 күн"
    override val topProductsTitle = "Танымал тауарлар"
    override val searchOrdersPlaceholder = "Нөмір, клиент, телефон бойынша іздеу..."
    override val showMoreFormat = "Тағы көрсету (%d)"
    override val deleteProductTitle = "Тауарды өшіру керек пе?"
    override val deleteProductMsgFormat = "«%s» өшіргіңіз келе ме?"
    override val deleteReviewTitle = "Пікірді өшіру керек пе?"
    override val deleteReviewMsgFormat = "%s пікірін өшіру керек пе?"
    override val cancelOrderAdminTitleFormat = "%s тапсырысын жою керек пе?"
    override val cancelOrderAdminMsgFormat = "Құрамы: %s. Қойма қалдықтары қайтарылады."
    override val deleteBtn = "Өшіру"
    override val cancelBtn = "Бас тарту"
    override val closeBtn = "Жабу"
    override val pickFragranceHeroTitle = "Хош иіс таңдау"
    override val pickFragranceHeroSub = "Мінезін, себебін немесе бюджетін сипаттаңыз — Celia AI тамаша флакон табады"
    override val pickFragranceCta = "Celia AI ашу"
    override val collectionsByNeedTitle = "Жағдай бойынша жинақтар"
    override val needAll = "Барлығы"
    override val needEveryday = "Күнделікті"
    override val needGift = "Сыйлыққа"
    override val needEvening = "Кешкі"
    override val needFresh = "Балғын"
    override val emptySearchTitle = "Ештеңе табылмады"
    override val emptySearchSub = "Сұрауды өзгертіп көріңіз, сүзгілерді тазалаңыз немесе Celia AI-дан сұраңыз."
    override val resetFiltersBtn = "Сүзгілерді тазалау"
    override val askAiInsteadBtn = "Celia AI-дан сұрау"
    override val retryBtn = "Қайталау"
    override val cartRemovedFormat = "«%s» себеттен өшірілді"
    override val undoAction = "Болдырмау"
    override val cartEmptyHint = "Каталогтан ұнаған хош иістерді қосыңыз немесе Celia AI көмегін қолданыңыз."
    override val goToCatalogBtn = "Каталогқа өту"
    override val cartStockWarningTitle = "Тауарлардың қоймада барын тексеріңіз"
    override val cartOutOfStockItem = "Қоймада жоқ — себеттен өшіріңіз"
    override val cartExceedsStockFormat = "Қоймада тек %d дана бар"
    override val cartFixStockBtn = "Автоматты түзету"
    override val cartSaleDiscountLabel = "Акция жеңілдігі"
    override val cartEstimatedDeliveryLabel = "Жеткізу (шамамен)"
    override val stepRecipient = "Алушы"
    override val stepDelivery = "Жеткізу"
    override val stepPayment = "Төлем"
    override val stepOfFormat = "3-тен %d-қадам"
    override val nextStepBtn = "Келесі"
    override val favoritesEmptyHint = "Ұнаған хош иістерді сақтау және салыстыру үшін жүрекше белгісін басыңыз."
    override val productUnavailableTitle = "Хош иіс уақытша қолжетімсіз"
    override val productUnavailableSub = "Бұл тауар қазір қоймада жоқ. Celia AI ноталары ұқсас хош иіс таңдап береді."
    override val findSimilarAiBtn = "Celia AI-дан ұқсасын табу"
    override val productNotFoundTitle = "Тауар табылмады"
    override val productNotFoundSub = "Хош иіс каталогтан өшірілген немесе сілтеме ескірген болуы мүмкін."
    override val trustCardTitle = "Celia бутигінің кепілдігі"
    override val trustOriginText = "Ресми жеткізушілерден түпнұсқа композициялар, 18–22 °C сақтау режимі."
    override val trustDeliveryReturnText = "Алматы және ҚР бойынша жеткізу. Ашылмаған қаптаманы 14 күн ішінде қайтару."
    override val verifiedReviewsCountFormat = "Расталған сатып алулар: %d / %d"
    override val verifiedOnlyChip = "Тек расталғандар"
    override val supportSectionTitle = "Қолдау, жеткізу және қайтару"
    override val supportContactsText = "Қолдау: support@celia.kz • +7 (727) 310-24-24 • күн сайын 09:00–21:00"
    override val deliveryRulesText = "Жеткізу: Алматы — курьер 1 500 ТГ (30 000 ТГ-ден тегін) және өзі әкету; ҚР бойынша — ірі қалаларда курьер немесе Қазпошта 2 000 ТГ."
    override val returnRulesText = "Қайтару: зауыттық қаптамасы мен тапсырыс чегі сақталған жағдайда 14 күн ішінде."
    override val a11yClearChat = "Чатты тазалау"
    override val a11ySendMessage = "Хабарлама жіберу"
    override val a11yBrandLogo = "Celia логотипі"
    override val a11yRefresh = "Деректерді жаңарту"
    override val a11yFilters = "Сүзгілер"
    override val a11yAddToFavorites = "Таңдаулыларға қосу"
    override val a11yRemoveFromFavorites = "Таңдаулылардан алу"
    override val a11yRemoveFromCart = "Себеттен өшіру"
    override val a11yDecreaseQty = "Санын азайту"
    override val a11yIncreaseQty = "Санын көбейту"
    override val a11yStarRatingFormat = "5-тен %d бағасы"
    override val saveBtn = "Сақтау"
    override val backBtn = "Артқа"
    override val createPromoBtn = "Промокод жасау"
    override val newPromoTitle = "Жаңа промокод"
    override val editPromoTitleFormat = "%s өңдеу"
    override val noPromosMsg = "Промокодтар жоқ"
    override val promoCodeField = "Код"
    override val promoPercentLabel = "Пайыз (%)"
    override val promoFixedLabel = "Сома (ТГ)"
    override val promoValueField = "Жеңілдік"
    override val promoMinOrderField = "Мин. тапсырыс"
    override val promoMaxUsesField = "Барлығы"
    override val promoPerUserField = "Бір клиентке"
    override val promoCardInfoFormat = "Жеңілдік %s • %d %s бастап"
    override val promoUsesInfoFormat = "Қолданылды: %d / %s • клиентке: %d"
    override val deletePromoTitle = "Промокодты өшіру керек пе?"
    override val deletePromoMsgFormat = "%s промокодын өшіру керек пе?"
    override val auditEmptyMsg = "Өзгерістер журналы бос"
    override val restoreVersionTitle = "Нұсқаны қалпына келтіру керек пе?"
    override val restoreVersionMsgFormat = "«%s» мына күйге қайтарылсын ба: %s?"
    override val restoreBtn = "Қалпына келтіру"
    override val restoreOldBtn = "Қайтару"
    override val beforeLabel = "Бұрын:"
    override val afterLabel = "Кейін:"
    override val historyTitleFormat = "Тарих: %s"
    override val historyEmptyMsg = "Өзгерістер тарихы бос"
    override val noCancelledSub = "Жойылғандарсыз"
    override val inProgressSub = "Өңделуде"
    override val lowStockSub = "Қоймада аз"
    override val stockLabel = "Қойма:"
    override val deliveryLabel = "Жеткізу:"
    override val paymentLabel = "Төлем:"
    override val addPerfumeBtn = "Хош иіс қосу"
    override val stockControlTitle = "Қалдықтарды бақылау"
    override val noOrdersFilter = "Тапсырыстар табылмады"
    override val noReviewsAdmin = "Әзірге пікір жоқ"
    override val changeOrderStatusLabel = "Тапсырыс мәртебесі:"
    override val customerLabel = "Клиент:"
    override val aboutTitle = "Қосымша туралы"
    override val aboutDescription = "Celia — ИИ-сомелье, мінез бен аллергендер бойынша ақылды таңдау және Supabase бұлтты синхрондауы бар мобильді парфюмерия бутигі."
    override val authorsLine = "Авторлар: Измайлова Нурсулу, Исламберді Алижан"
    override val addedToFav = "Таңдаулыларға қосылды"
    override val removedFromFav = "Таңдаулылардан алынды"
    override val addedToCartFormat = "«%s» себетке қосылды"
    override val allergiesUpdated = "Аллергендер тізімі жаңартылды"
    override val orderCreatedFormat = "%s тапсырысы рәсімделді!"
    override val dataRefreshed = "Деректер жаңартылды"
    override val homeQuickDiscounts = "Жеңілдіктер"
    override val homeQuickBestsellers = "Хит сатылымдар"
    override val homeQuickCatalogFormat = "Барлық каталог (%d)"
    override val sectionPurchases = "САТЫП АЛУЛАР"
    override val sectionMyData = "ЖЕКЕ ДЕРЕКТЕР"
    override val sectionPersonalization = "ЖЕКЕ БАПТАУ"
    override val sectionHelpAndInfo = "АҚПАРАТ ЖӘНЕ КӨМЕК"
    override val activeOrderTitle = "Белсенді тапсырыс"
    override val expectedDeliveryFormat = "Болжамды жеткізу: %s"
    override val noOrdersCompact = "Әзірге тапсырыстар жоқ"
    override val toCatalogShort = "Каталогқа"
    override val purchasedPerfumesMenu = "Сатып алынған иістер"
    override val leaveReviewShort = "Пікір қалдыру"
    override val noPurchasedYet = "Мұнда сатып алған хош иістеріңіз көрінеді — тапсырыстан кейін пікір қалдыруға болады."
    override val addressesAndDeliveryMenu = "Мекенжай және жеткізу"
    override val myPreferencesMenu = "Менің иістерім мен аллергендер"
    override val settingsMenu = "Баптаулар"
    override val settingsAppearanceSection = "СЫРТҚЫ ТҮРІ"
    override val settingsAccountSection = "АККАУНТ ЖӘНЕ ҚАУІПСІЗДІК"
    override val appThemeLabel = "Қосымша тақырыбы"
    override val personalDataMenu = "Жеке деректер"
    override val changePasswordMenu = "Құпиясөзді өзгерту"
    override val changePasswordDialogTitle = "Құпиясөзді өзгерту"
    override val changePasswordDialogMsgFormat = "Құпиясөзді өзгерту сілтемесін %s поштасына жіберу керек пе?"
    override val changePasswordSentMsg = "Құпиясөзді өзгерту хаты поштаңызға жіберілді"
    override val sendBtn = "Жіберу"
    override val logoutConfirmTitle = "Аккаунттан шығу керек пе?"
    override val logoutConfirmMsg = "Email және құпиясөз арқылы қайта кіре аласыз. Себет пен тапсырыстар сақталады."
    override val logoutConfirmBtn = "Шығу"
    override val ordersTabLabel = "Тапсырыстар"
    override val purchasedTabLabel = "Сатып алынғандар"
    override val profileAndContactsMenu = "Профиль және байланыс"
    override val deliveryAddressesMenu = "Жеткізу мекенжайлары"
    override val courierFreeUnlockedSub = "1–2 күн • 30 000 ТГ-ден тегін"
    override val courierAddMoreSubFormat = "1–2 күн • Тегін жеткізуге тағы %d %s қосыңыз"
    override val orderCompositionTitle = "Тапсырыс құрамы"
    override val confirmOrderBtn = "Тапсырысты растау"
    override val recipientAndAddressTitle = "Алушы және мекенжай"
    override val cancelOrderDialogTitle = "Тапсырыстан бас тарту керек пе?"
    override val cancelOrderDialogMessage = "Тауарлар қоймаға қайтарылады, ал промокод жойылады."
    override val cancelOrderConfirm = "Тапсырыстан бас тарту"
    override val cancelOrderDismiss = "Бас тартпау"
    override val adminCardTitle = "Бутик әкімші тақтасы"
    override val adminCardSub = "Тауарлар, тапсырыстар, промокодтар және аналитика"
    override val favoritesMenu = "Таңдаулылар"
    override val allergiesEmptyMenu = "Жеке аллергендер: таңдалмаған"
    override val allergiesSelectedPrefix = "Жеке аллергендер:"
    override val allergiesHint = "Қалаусыз компоненттерді белгілеңіз — таңдауда жасырылады."
    override val myOrdersMenu = "Менің тапсырыстарым"
    override val languageMenuLabel = "Тіл"
    override val deliveryCityMenu = "Жеткізу қаласы:"
    override val cityDeliveryUnavailable = "Жеткізу қолжетімсіз"
    override val cityCapabilitiesAll = "Курьер • Өзі әкету • Қазпошта"
    override val cityCapabilitiesCourierPost = "Курьер • Қазпошта"
    override val cityCapabilitiesPostOnly = "Тек Қазпошта"
    override val methodUnavailableInCity = "Таңдалған қалада қолжетімсіз"
    override val contactAndAddressMenu = "Байланыс және мекенжай:"
    override val contactEmptySub = "Көрсетілмеген"
    override val defaultAddressLabel = "Әдепкі мекенжай"
    override val addressPlaceholder = "Көше, үй, пәтер"
    override val phonePlaceholder = "+7 700 000 00 00"
    override val darkThemeLabel = "Қараңғы тақырып"
    override val lightThemeLabel = "Жарық тақырып"
    override val statRevenue = "Түсім"
    override val statOrders = "Тапсырыстар"
    override val statAvgOrder = "Орташа чек"
    override val statProducts = "Тауарлар"
    override val statUsers = "Клиенттер"
    override val selectedCountFormat = "Таңдалды: %d"
    override val searchCatalogPlaceholder = "Каталогтан іздеу..."
    override val syncErrNetwork = "Серверге қосылу жоқ. Интернетті тексеріп, қайталап көріңіз."
    override val syncErrAuth = "Сессия мерзімі бітті. Аккаунтқа қайта кіріңіз."
    override val syncErrAccess = "Бұл әрекетке рұқсат жоқ."
    override val syncErrRateLimit = "Сұраныс тым көп. Бір минуттан кейін қайталап көріңіз."
    override val syncErrServer = "Сервер уақытша қолжетімсіз. Кейінірек қайталап көріңіз."
    override val syncErrUnknown = "Деректерді синхрондау мүмкін болмады. Қайталап көріңіз."
    override val syncErrPartialLoad = "Деректердің бір бөлігі жүктелмеді. Жаңарту үшін төмен тартыңыз."
    override val errAuthEnterName = "Атыңызды енгізіңіз"
    override val errAuthInvalidEmail = "Дұрыс email енгізіңіз"
    override val errAuthShortPassword = "Кемінде 6 таңба"
    override val errAuthInvalidCredentials = "Email немесе құпиясөз қате"
    override val errAuthEmailNotConfirmed = "Хаттағы сілтеме арқылы поштаны растаңыз"
    override val errAuthUserExists = "Бұл email бұрыннан тіркелген"
    override val errAuthConnection = "Серверге қосылу қатесі"
    override val errAuthResetEmailRequired = "Құпиясөзді қалпына келтіру үшін email енгізіңіз"
    override val authResetEmailSentFormat = "Құпиясөзді қалпына келтіру нұсқаулығы %s поштасына жіберілді"
    override val errAuthResetFailedFormat = "Хатты жіберу мүмкін болмады: %s"
    override val errReviewPublishFormat = "Пікірді жариялау қатесі: %s"
    override val errAuthRequired = "Авторизация қажет"
    override val adminNewPerfumeTitle = "Жаңа парфюм"
    override val adminEditPerfumeTitle = "Парфюмді өңдеу"
    override val adminUploadingPhoto = "Supabase Storage-қа жүктелуде..."
    override val adminPhotoUploaded = "Фото жүктелді (басқасын таңдау)"
    override val adminUploadPhotoBtn = "Галереядан флакон фотосын жүктеу"
    override val adminFieldName = "Парфюм атауы *"
    override val adminFieldBrand = "Бренд *"
    override val adminFieldPrice = "Бағасы (ТГ) *"
    override val adminFieldOldPrice = "Ескі бағасы"
    override val adminFieldStock = "Қойма (дана)"
    override val adminFieldVolume = "Көлемі (мл)"
    override val adminFieldGender = "Санат (жынысы):"
    override val adminFieldFamily = "Хош иіс тобы:"
    override val adminFieldSeasonIntensity = "Маусым және қарқындылық:"
    override val adminFieldLongevity = "Тұрақтылық"
    override val adminFieldNotes = "Ноталар (үтір арқылы)"
    override val adminFieldAiTags = "ЖИ үшін мінез тегтері (үтір арқылы)"
    override val adminFieldAllergens = "Құрамындағы аллергендер:"
    override val adminFieldFallbackCover = "Негізгі мұқаба (өз фотосы жүктелмесе):"
    override val adminFieldDescription = "Хош иіс сипаттамасы"
    override val adminFlagNew = "Жаңа"
    override val adminFlagBest = "Хит"
    override val adminFlagPremium = "Премиум"
    override val adminErrNamePrice = "Атауы мен дұрыс бағасын енгізіңіз"
    override val adminErrOldPriceLow = "Ескі баға ағымдағыдан төмен болмауы керек"
    override val adminSaving = "Сақталуда..."
    override val adminProductAddedFormat = "«%s» хош иісі каталогқа қосылды"
    override val adminProductUpdatedFormat = "«%s» хош иісі жаңартылды"
    override val adminReviewDeleted = "Пікір жойылды"
}

private object EnStrings : AppStrings {
    override val navHome = "Home"
    override val navCatalog = "Catalog"
    override val navAi = "Celia AI"
    override val navCart = "Cart"
    override val navProfile = "Profile"

    override val loginTitle = "Log in"
    override val registerTitle = "Sign up"
    override val yourName = "Your name:"
    override val yourEmail = "Your email:"
    override val yourPassword = "Your password:"
    override val loginBtn = "Log in"
    override val createAccountBtn = "Create account"
    override val forgotPassword = "Forgot your password? "
    override val restoreAction = "Restore"
    override val haveAccount = "Already have an account? "
    override val noAccount = "Don't have an account? "
    override val registerAction = "Register"

    override val searchPlaceholder = "Search perfumes or notes"
    override val specialOffers = "Special offers"
    override val seeAll = "see all"
    override val discountBannerTitle = "UP TO\n20% OFF"
    override val discountBannerSub = "Great deals on\nyour favorite scents"
    override val categoriesTitle = "Categories:"
    override val catWomen = "Women"
    override val catMen = "Men"
    override val catUnisex = "Unisex"
    override val catFloral = "Floral"
    override val catFresh = "Fresh"
    override val newTitle = "New arrivals:"
    override val bestSellersTitle = "BEST\nSELLERS"
    override val viewMore = "View all »"

    override val catalogSearchPlaceholder = "Search by name, brand, notes"
    override val showAllCatalog = "Show full catalog"
    override val discountsSection = "Sales & Discounts"
    override val bestSellersSection = "Best Sellers"
    override val searchResultsTitle = "Search results"
    override val foundCount = "Found:"
    override val budgetUpTo = "Budget up to:"
    override val hideMyAllergens = "Hide my allergens"
    override val outOfStock = "Out of stock"

    override val aiTitle = "Celia AI • Sommelier"
    override val aiSubtitle = "Fragrance matching by personality, preferences & budget"
    override val aiInputPlaceholder = "Describe the person or desired scent..."
    override val aiThinking = "Celia AI is selecting fragrances from catalog..."
    override val addToCartShort = "Add to cart"
    override val aiWelcome = "Hi! I'm Celia AI — your personal perfume sommelier.\nDescribe your taste or tell me about the person you're buying a gift for (character, job, occasion, budget) and I'll pick the best perfumes from our catalog!"
    override val aiDefaultPrompts = listOf(
            "Gift for my brother, calm IT developer",
            "Gentle everyday floral fragrance",
            "Status perfume under 45,000 KZT"
    )
    override val infoTitle = "Information"
    override val notesLabel = "Notes:"
    override val longevityLabel = "Longevity:"
    override val seasonLabel = "Season:"
    override val allergenWarningPrefix = "Warning: contains your personal allergens:"
    override val reviewsTitle = "Customer reviews"
    override val noReviewsYet = "No reviews yet. Be the first to rate this fragrance!"
    override val yourRating = "Your rating:"
    override val writeReviewLabel = "Your review"
    override val publishReview = "Publish review"
    override val updateReview = "Update review"
    override val sending = "Sending..."
    override val inStockPrefix = "In stock:"
    override val pcsUnit = "pcs"
    override val addToCart = "Add to cart"
    override val reviewPublished = "Review saved"
    override val alreadyReviewedHint = "You already reviewed this — submitting updates it."
    override val verifiedPurchaseBadge = "Verified purchase"
    override val cartTitle = "Cart"
    override val cartEmpty = "Cart is empty"
    override val deliveryAddressLabel = "Delivery address"
    override val totalLabel = "Total:"
    override val freeDeliveryProgressFormat = "%d KZT left for free courier delivery"
    override val freeDeliveryUnlocked = "Free courier delivery unlocked!"
    override val checkoutTitle = "Checkout"
    override val contactSectionTitle = "Contact details"
    override val proceedToCheckoutBtn = "Proceed to checkout"
    override val recipientNameLabel = "Recipient name"
    override val recipientPhoneLabel = "Phone (+7 7XX ...)"
    override val deliverySectionTitle = "Delivery method"
    override val deliveryCourierTitle = "Courier to door"
    override val deliveryCourierSub = "1,500 KZT (free from 30,000 KZT)"
    override val deliveryPickupTitle = "Boutique pickup"
    override val deliveryPickupSub = "Free • Almaty"
    override val deliveryPickupAddress = "22 Satbayev St, Almaty (Celia Boutique)"
    override val deliveryKzPostTitle = "Kazpost across Kazakhstan"
    override val deliveryKzPostSub = "2,000 KZT • 3–7 days"
    override val cityLabel = "City"
    override val paymentSectionTitle = "Payment method"
    override val paymentKaspiTitle = "Kaspi QR / Kaspi Pay"
    override val paymentKaspiSub = "Fast payment via Kaspi.kz app"
    override val paymentCardTitle = "Bank card"
    override val paymentCardSub = "Visa / Mastercard"
    override val paymentCashTitle = "Cash on delivery"
    override val paymentCashSub = "Pay upon receipt"
    override val cardNumberLabel = "Card number"
    override val cardExpiryLabel = "MM/YY"
    override val cardCvvLabel = "CVV"
    override val testPaymentNote = "Demo mode: no real card charge"
    override val promoCodeLabel = "Promo code"
    override val applyPromoBtn = "Apply"
    override val promoHint = "Available: CELIA10, WELCOME, SATBAYEV"
    override val promoAppliedFormat = "Promo %s applied (−%d KZT)"
    override val promoInvalid = "Invalid promo code or conditions not met"
    override val commentLabel = "Comment"
    override val commentPlaceholder = "Delivery or gift wrapping notes..."
    override val summaryItemsLabel = "Items"
    override val summaryDeliveryLabel = "Delivery"
    override val summaryFree = "Free"
    override val summaryDiscountLabel = "Discount"
    override val processingPayment = "Placing order..."
    override val confirmAndPayFormat = "Confirm & pay • %d KZT"
    override val errEnterName = "Enter recipient name"
    override val errEnterPhone = "Enter a valid phone number"
    override val errEnterAddress = "Enter delivery address"
    override val errEnterCard = "Check your bank card details"
    override val thankYouOrder = "Thank you for your order!"
    override val orderSavedSub = "Order saved in cloud database and available in your profile."
    override val receiptNumberLabel = "Order number"
    override val receiptStatusLabel = "Status"
    override val receiptRecipientLabel = "Recipient"
    override val receiptDeliveryLabel = "Delivery"
    override val receiptPaymentLabel = "Payment"
    override val receiptItemsLabel = "Items"
    override val receiptDiscountLabel = "Discount"
    override val receiptTotalPaidLabel = "Total paid"
    override val myOrdersBtn = "My orders"
    override val returnHome = "Return home"
    override val favoritesTitle = "Favorites"
    override val productsCountPrefix = "Items:"
    override val favoritesEmpty = "No favorites yet"
    override val adminBadge = "ADMIN"
    override val adminPanelTitle = "Boutique Admin Panel"
    override val adminPanelSub = "Products, orders, promo codes & analytics"
    override val changeOrderCityAction = "Change"
    override val orderCityHint = "You can change the city for this order only — your profile won't change."
    override val cityPickerTitle = "Select delivery city"
    override val citySearchPlaceholder = "Search city..."
    override val popularCitiesHeader = "Popular cities"
    override val allCitiesHeader = "All cities"
    override val cityNoResults = "City not found"
    override val citySavedFormat = "Delivery city: %s"
    override val contactDialogTitle = "Contact details"
    override val contactSavedMsg = "Contacts saved"
    override val cancelOrderBtn = "Cancel order"
    override val orderCancelledMsg = "Order cancelled"
    override val aboutMenu = "About app"
    override val logoutMenu = "Sign out"
    override val tabDashboard = "Overview"
    override val tabProducts = "Products"
    override val tabOrders = "Orders"
    override val tabPromos = "Promos"
    override val tabAudit = "Audit"
    override val tabReviews = "Reviews"
    override val periodAll = "All time"
    override val period7d = "7 days"
    override val period30d = "30 days"
    override val topProductsTitle = "Top products"
    override val searchOrdersPlaceholder = "Search by order #, client, phone..."
    override val showMoreFormat = "Show more (%d)"
    override val deleteProductTitle = "Delete product?"
    override val deleteProductMsgFormat = "Are you sure you want to delete \"%s\"?"
    override val deleteReviewTitle = "Delete review?"
    override val deleteReviewMsgFormat = "Delete review by %s?"
    override val cancelOrderAdminTitleFormat = "Cancel order %s?"
    override val cancelOrderAdminMsgFormat = "Items: %s. Stock will be restored."
    override val deleteBtn = "Delete"
    override val cancelBtn = "Cancel"
    override val closeBtn = "Close"
    override val pickFragranceHeroTitle = "Find your fragrance"
    override val pickFragranceHeroSub = "Describe personality, occasion or budget — Celia AI will match your bottle"
    override val pickFragranceCta = "Open Celia AI"
    override val collectionsByNeedTitle = "Collections by occasion"
    override val needAll = "All"
    override val needEveryday = "Everyday"
    override val needGift = "As a gift"
    override val needEvening = "Evening"
    override val needFresh = "Fresh"
    override val emptySearchTitle = "No fragrances found"
    override val emptySearchSub = "Try another query, reset filters, or ask Celia AI for a match."
    override val resetFiltersBtn = "Reset filters"
    override val askAiInsteadBtn = "Ask Celia AI"
    override val retryBtn = "Retry"
    override val cartRemovedFormat = "\"%s\" removed from cart"
    override val undoAction = "Undo"
    override val cartEmptyHint = "Add fragrances from the catalog or ask Celia AI for recommendations."
    override val goToCatalogBtn = "Browse catalog"
    override val cartStockWarningTitle = "Check item availability"
    override val cartOutOfStockItem = "Out of stock — remove from cart"
    override val cartExceedsStockFormat = "Only %d left in stock"
    override val cartFixStockBtn = "Fix automatically"
    override val cartSaleDiscountLabel = "Sale savings"
    override val cartEstimatedDeliveryLabel = "Delivery (estimated)"
    override val stepRecipient = "Recipient"
    override val stepDelivery = "Delivery"
    override val stepPayment = "Payment"
    override val stepOfFormat = "Step %d of 3"
    override val nextStepBtn = "Next"
    override val favoritesEmptyHint = "Tap the heart icon in the catalog to save and compare your favorite scents."
    override val productUnavailableTitle = "Fragrance currently unavailable"
    override val productUnavailableSub = "This item is currently out of stock. Celia AI can suggest a similar fragrance by notes."
    override val findSimilarAiBtn = "Find similar in Celia AI"
    override val productNotFoundTitle = "Product not found"
    override val productNotFoundSub = "This fragrance may have been removed or the link is outdated."
    override val trustCardTitle = "Celia Boutique Guarantees"
    override val trustOriginText = "Authentic fragrances from official suppliers stored at 18–22 °C."
    override val trustDeliveryReturnText = "Delivery across Almaty & Kazakhstan. 14-day return for unopened items."
    override val verifiedReviewsCountFormat = "Verified purchases: %d of %d"
    override val verifiedOnlyChip = "Verified only"
    override val supportSectionTitle = "Support, delivery & returns"
    override val supportContactsText = "Support: support@celia.kz • +7 (727) 310-24-24 • daily 09:00–21:00"
    override val deliveryRulesText = "Delivery: Almaty courier 1,500 KZT (free from 30,000 KZT) & pickup; Kazakhstan major cities courier or Kazpost 2,000 KZT."
    override val returnRulesText = "Returns: within 14 days of receipt if original factory seal and order receipt are intact."
    override val a11yClearChat = "Clear chat"
    override val a11ySendMessage = "Send message"
    override val a11yBrandLogo = "Celia logo"
    override val a11yRefresh = "Refresh data"
    override val a11yFilters = "Filters"
    override val a11yAddToFavorites = "Add to favorites"
    override val a11yRemoveFromFavorites = "Remove from favorites"
    override val a11yRemoveFromCart = "Remove from cart"
    override val a11yDecreaseQty = "Decrease quantity"
    override val a11yIncreaseQty = "Increase quantity"
    override val a11yStarRatingFormat = "Rating %d out of 5"
    override val saveBtn = "Save"
    override val backBtn = "Back"
    override val createPromoBtn = "Create promo code"
    override val newPromoTitle = "New promo code"
    override val editPromoTitleFormat = "Edit %s"
    override val noPromosMsg = "No promo codes yet"
    override val promoCodeField = "Code"
    override val promoPercentLabel = "Percent (%)"
    override val promoFixedLabel = "Fixed (KZT)"
    override val promoValueField = "Discount"
    override val promoMinOrderField = "Min. order"
    override val promoMaxUsesField = "Max uses"
    override val promoPerUserField = "Per user"
    override val promoCardInfoFormat = "Discount %s • from %d %s"
    override val promoUsesInfoFormat = "Used: %d / %s • per user: %d"
    override val deletePromoTitle = "Delete promo code?"
    override val deletePromoMsgFormat = "Delete promo code %s?"
    override val auditEmptyMsg = "Audit log is empty"
    override val restoreVersionTitle = "Restore version?"
    override val restoreVersionMsgFormat = "Revert \"%s\" to: %s?"
    override val restoreBtn = "Restore"
    override val restoreOldBtn = "Revert"
    override val beforeLabel = "Before:"
    override val afterLabel = "After:"
    override val historyTitleFormat = "History: %s"
    override val historyEmptyMsg = "Change history is empty"
    override val noCancelledSub = "Excl. cancelled"
    override val inProgressSub = "In progress"
    override val lowStockSub = "Low stock"
    override val stockLabel = "Stock:"
    override val deliveryLabel = "Delivery:"
    override val paymentLabel = "Payment:"
    override val addPerfumeBtn = "Add fragrance"
    override val stockControlTitle = "Stock control"
    override val noOrdersFilter = "No orders found"
    override val noReviewsAdmin = "No reviews yet"
    override val changeOrderStatusLabel = "Order status:"
    override val customerLabel = "Customer:"
    override val aboutTitle = "About app"
    override val aboutDescription = "Celia — mobile perfume boutique with AI sommelier, smart matching by personality and allergens, and cloud sync via Supabase."
    override val authorsLine = "Authors: Izmailova Nursulu, Islamberdi Alizhan"
    override val addedToFav = "Added to favorites"
    override val removedFromFav = "Removed from favorites"
    override val addedToCartFormat = "\"%s\" added to cart"
    override val allergiesUpdated = "Allergens updated"
    override val orderCreatedFormat = "Order %s placed!"
    override val dataRefreshed = "Data refreshed"
    override val homeQuickDiscounts = "Deals"
    override val homeQuickBestsellers = "Bestsellers"
    override val homeQuickCatalogFormat = "All catalog (%d)"
    override val sectionPurchases = "PURCHASES"
    override val sectionMyData = "MY DATA"
    override val sectionPersonalization = "PERSONALIZATION"
    override val sectionHelpAndInfo = "HELP & INFO"
    override val activeOrderTitle = "Active order"
    override val expectedDeliveryFormat = "Expected delivery: %s"
    override val noOrdersCompact = "No orders yet"
    override val toCatalogShort = "Catalog"
    override val purchasedPerfumesMenu = "Purchased fragrances"
    override val leaveReviewShort = "Leave review"
    override val noPurchasedYet = "Your purchased fragrances will appear here so you can easily leave a verified review."
    override val addressesAndDeliveryMenu = "Addresses & delivery"
    override val myPreferencesMenu = "My scents & allergens"
    override val settingsMenu = "Settings"
    override val settingsAppearanceSection = "APPEARANCE"
    override val settingsAccountSection = "ACCOUNT & SECURITY"
    override val appThemeLabel = "App theme"
    override val personalDataMenu = "Personal data"
    override val changePasswordMenu = "Change password"
    override val changePasswordDialogTitle = "Change password"
    override val changePasswordDialogMsgFormat = "Send a password reset link to %s?"
    override val changePasswordSentMsg = "Password reset email sent"
    override val sendBtn = "Send"
    override val logoutConfirmTitle = "Sign out?"
    override val logoutConfirmMsg = "You can sign back in anytime. Your cart and orders remain safely stored."
    override val logoutConfirmBtn = "Sign out"
    override val ordersTabLabel = "Orders"
    override val purchasedTabLabel = "Purchased"
    override val profileAndContactsMenu = "Profile & contacts"
    override val deliveryAddressesMenu = "Delivery addresses"
    override val courierFreeUnlockedSub = "1–2 days • Free from 30,000 KZT"
    override val courierAddMoreSubFormat = "1–2 days • Add %d %s more for free delivery"
    override val orderCompositionTitle = "Order items"
    override val confirmOrderBtn = "Confirm order"
    override val recipientAndAddressTitle = "Recipient & address"
    override val cancelOrderDialogTitle = "Cancel order?"
    override val cancelOrderDialogMessage = "Items will return to stock and the promo code will be refunded."
    override val cancelOrderConfirm = "Cancel order"
    override val cancelOrderDismiss = "Keep order"
    override val adminCardTitle = "Boutique Admin Panel"
    override val adminCardSub = "Products, orders, promo codes & analytics"
    override val favoritesMenu = "Favorites"
    override val allergiesEmptyMenu = "Personal allergens: none"
    override val allergiesSelectedPrefix = "Personal allergens:"
    override val allergiesHint = "Select unwanted ingredients — we will hide them when matching."
    override val myOrdersMenu = "My orders"
    override val languageMenuLabel = "Language"
    override val deliveryCityMenu = "Delivery city:"
    override val cityDeliveryUnavailable = "Delivery unavailable"
    override val cityCapabilitiesAll = "Courier • Pickup • Kazpost"
    override val cityCapabilitiesCourierPost = "Courier • Kazpost"
    override val cityCapabilitiesPostOnly = "Kazpost only"
    override val methodUnavailableInCity = "Unavailable in selected city"
    override val contactAndAddressMenu = "Contacts & delivery address:"
    override val contactEmptySub = "Not set"
    override val defaultAddressLabel = "Default address"
    override val addressPlaceholder = "Street, building, apt"
    override val phonePlaceholder = "+7 700 000 00 00"
    override val darkThemeLabel = "Dark theme"
    override val lightThemeLabel = "Light theme"
    override val statRevenue = "Revenue"
    override val statOrders = "Orders"
    override val statAvgOrder = "Avg. order"
    override val statProducts = "Products"
    override val statUsers = "Clients"
    override val selectedCountFormat = "Selected: %d"
    override val searchCatalogPlaceholder = "Search catalog..."
    override val syncErrNetwork = "No connection to the server. Check your internet and try again."
    override val syncErrAuth = "Your session has expired. Please sign in again."
    override val syncErrAccess = "You don't have access to this action."
    override val syncErrRateLimit = "Too many requests. Please try again in a minute."
    override val syncErrServer = "The server is temporarily unavailable. Please try later."
    override val syncErrUnknown = "Couldn't sync the data. Please try again."
    override val syncErrPartialLoad = "Some data failed to load. Pull down to refresh."
    override val errAuthEnterName = "Enter your name"
    override val errAuthInvalidEmail = "Enter a valid email"
    override val errAuthShortPassword = "At least 6 characters"
    override val errAuthInvalidCredentials = "Invalid email or password"
    override val errAuthEmailNotConfirmed = "Please confirm your email via the verification link"
    override val errAuthUserExists = "This email is already registered"
    override val errAuthConnection = "Server connection error"
    override val errAuthResetEmailRequired = "Enter your email to reset the password"
    override val authResetEmailSentFormat = "Password reset instructions sent to %s"
    override val errAuthResetFailedFormat = "Failed to send email: %s"
    override val errReviewPublishFormat = "Failed to publish review: %s"
    override val errAuthRequired = "Sign in required"
    override val adminNewPerfumeTitle = "New perfume"
    override val adminEditPerfumeTitle = "Edit perfume"
    override val adminUploadingPhoto = "Uploading to Supabase Storage..."
    override val adminPhotoUploaded = "Photo uploaded (choose another)"
    override val adminUploadPhotoBtn = "Upload bottle photo from gallery"
    override val adminFieldName = "Perfume name *"
    override val adminFieldBrand = "Brand *"
    override val adminFieldPrice = "Price (KZT) *"
    override val adminFieldOldPrice = "Old price"
    override val adminFieldStock = "Stock (pcs)"
    override val adminFieldVolume = "Volume (ml)"
    override val adminFieldGender = "Category (gender):"
    override val adminFieldFamily = "Scent family:"
    override val adminFieldSeasonIntensity = "Season & intensity:"
    override val adminFieldLongevity = "Longevity"
    override val adminFieldNotes = "Notes (comma-separated)"
    override val adminFieldAiTags = "AI character tags (comma-separated)"
    override val adminFieldAllergens = "Allergens:"
    override val adminFieldFallbackCover = "Fallback cover (if no photo uploaded):"
    override val adminFieldDescription = "Fragrance description"
    override val adminFlagNew = "New"
    override val adminFlagBest = "Bestseller"
    override val adminFlagPremium = "Premium"
    override val adminErrNamePrice = "Enter a name and valid price"
    override val adminErrOldPriceLow = "Old price cannot be lower than current price"
    override val adminSaving = "Saving..."
    override val adminProductAddedFormat = "Fragrance \"%s\" added to catalog"
    override val adminProductUpdatedFormat = "Fragrance \"%s\" updated"
    override val adminReviewDeleted = "Review deleted"
}


fun currencyUnit(lang: AppLanguage): String = if (lang == AppLanguage.EN) "KZT" else "ТГ"
fun mlUnit(lang: AppLanguage): String = if (lang == AppLanguage.EN) "ml" else "мл"

fun localizeMenuCategory(filterValue: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> when (filterValue) {
        "Женские" -> "Женская парфюмерия"
        "Мужские" -> "Мужская парфюмерия"
        "Унисекс" -> "Унисекс коллекции"
        "Цветочные" -> "Цветочные и пудровые"
        "Свежие" -> "Свежие и цитрусовые"
        "Восточные" -> "Восточные и пряные"
        "Древесные" -> "Древесные и нишевые"
        else -> filterValue
    }
    AppLanguage.KZ -> when (filterValue) {
        "Женские" -> "Әйелдер парфюмериясы"
        "Мужские" -> "Ерлер парфюмериясы"
        "Унисекс" -> "Унисекс топтамалары"
        "Цветочные" -> "Гүлді және опалы"
        "Свежие" -> "Балғын және цитрусты"
        "Восточные" -> "Шығыс және дәмдеуішті"
        "Древесные" -> "Ағашты және нишалық"
        else -> filterValue
    }
    AppLanguage.EN -> when (filterValue) {
        "Женские" -> "Women's Perfumes"
        "Мужские" -> "Men's Perfumes"
        "Унисекс" -> "Unisex Collections"
        "Цветочные" -> "Floral & Powdery"
        "Свежие" -> "Fresh & Citrus"
        "Восточные" -> "Oriental & Spicy"
        "Древесные" -> "Woody & Niche"
        else -> filterValue
    }
}

fun localizeCatalogSection(section: String?, lang: AppLanguage): String {
    val s = stringsFor(lang)
    if (section == null) return s.searchResultsTitle
    return when (section) {
        "Все ароматы" -> when (lang) {
            AppLanguage.RU -> "Все ароматы"
            AppLanguage.KZ -> "Барлық хош иістер"
            AppLanguage.EN -> "All fragrances"
        }
        "Акции и скидки" -> s.discountsSection
        "Хиты продаж" -> s.bestSellersSection
        "Новинки" -> when (lang) {
            AppLanguage.RU -> "Новинки"
            AppLanguage.KZ -> "Жаңа өнімдер"
            AppLanguage.EN -> "New arrivals"
        }
        else -> localizeMenuCategory(section, lang)
    }
}

fun localizeGender(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when (raw) {
        "Женские" -> "Әйелдерге"
        "Мужские" -> "Ерлерге"
        "Унисекс" -> "Унисекс"
        else -> raw
    }
    AppLanguage.EN -> when (raw) {
        "Женские" -> "Women"
        "Мужские" -> "Men"
        "Унисекс" -> "Unisex"
        else -> raw
    }
}

fun localizeSeason(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when (raw) {
        "Всесезонный" -> "Барлық маусым"
        "Весна" -> "Көктем"
        "Лето" -> "Жаз"
        "Осень" -> "Күз"
        "Зима" -> "Қыс"
        else -> raw
    }
    AppLanguage.EN -> when (raw) {
        "Всесезонный" -> "All-season"
        "Весна" -> "Spring"
        "Лето" -> "Summer"
        "Осень" -> "Autumn"
        "Зима" -> "Winter"
        else -> raw
    }
}

fun localizeLongevity(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when {
        raw.startsWith("Высокая") -> "Жоғары (8–12 сағ)"
        raw.startsWith("Средняя") -> "Орташа (5–7 сағ)"
        raw.startsWith("Лёгкая") -> "Жеңіл (3–4 сағ)"
        else -> raw
    }
    AppLanguage.EN -> when {
        raw.startsWith("Высокая") -> "High (8–12 hrs)"
        raw.startsWith("Средняя") -> "Medium (5–7 hrs)"
        raw.startsWith("Лёгкая") -> "Light (3–4 hrs)"
        else -> raw
    }
}

fun localizeAllergen(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when (raw) {
        "Ваниль" -> "Ваниль"
        "Мускус" -> "Мускус"
        "Цитрусы" -> "Цитрус"
        "Уд" -> "Уд"
        "Жасмин" -> "Жасмин"
        "Корица" -> "Даршын"
        else -> raw
    }
    AppLanguage.EN -> when (raw) {
        "Ваниль" -> "Vanilla"
        "Мускус" -> "Musk"
        "Цитрусы" -> "Citrus"
        "Уд" -> "Oud"
        "Жасмин" -> "Jasmine"
        "Корица" -> "Cinnamon"
        else -> raw
    }
}

fun localizeNote(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when (raw) {
        "Кожа" -> "Былғары"
        "Амбра" -> "Амбра"
        "Можжевельник" -> "Арша"
        "Ветивер" -> "Ветивер"
        "Мята" -> "Жалбыз"
        "Лайм" -> "Лайм"
        "Морской аккорд" -> "Теңіз аккорды"
        "Груша" -> "Алмұрт"
        "Карамель" -> "Карамель"
        "Белый кедр" -> "Ақ балқарағай"
        "Кедр" -> "Балқарағай"
        "Бергамот" -> "Бергамот"
        "Нероли" -> "Нероли"
        "Белый чай" -> "Ақ шай"
        "Мускус" -> "Мускус"
        "Тёмная вишня" -> "Қара шие"
        "Горький миндаль" -> "Ащы бадам"
        "Ваниль" -> "Ваниль"
        "Бобы тонка" -> "Тонка бұршақтары"
        "Эспрессо" -> "Эспрессо"
        "Мягкая замша" -> "Жұмсақ күдері"
        "Инжир" -> "Інжір"
        "Зелёный лист" -> "Жасыл жапырақ"
        "Жасмин" -> "Жасмин"
        "Сливочная ваниль" -> "Кілегейлі ваниль"
        "Сандал" -> "Сандал"
        "Магнолия" -> "Магнолия"
        "Фрезия" -> "Фрезия"
        "Мандарин" -> "Мандарин"
        "Чай матча" -> "Матча шайы"
        "Бамбук" -> "Бамбук"
        "Инжирное молоко" -> "Інжір сүті"
        "Минеральный аккорд" -> "Минералды аккорд"
        "Ирис" -> "Ирис"
        "Кипарис" -> "Кипарис"
        "Персик" -> "Шабдалы"
        "Уд" -> "Уд"
        "Корица" -> "Даршын"
        "Табак" -> "Темекі"
        "Морская соль" -> "Теңіз тұзы"
        "Шалфей" -> "Сәлбен"
        "Светлое дерево" -> "Ақшыл ағаш"
        "Розмарин" -> "Розмарин"
        "Пион" -> "Пион"
        "Личи" -> "Личи"
        "Белый мускус" -> "Ақ мускус"
        "Фиалка" -> "Шегіргүл"
        "Кардамон" -> "Кардамон"
        "Дамасская роза" -> "Дамаск раушаны"
        "Цветок хлопка" -> "Мақта гүлі"
        "Кашемировое дерево" -> "Кашемир ағашы"
        else -> raw
    }
    AppLanguage.EN -> when (raw) {
        "Кожа" -> "Leather"
        "Амбра" -> "Amber"
        "Можжевельник" -> "Juniper"
        "Ветивер" -> "Vetiver"
        "Мята" -> "Mint"
        "Лайм" -> "Lime"
        "Морской аккорд" -> "Marine accord"
        "Груша" -> "Pear"
        "Карамель" -> "Caramel"
        "Белый кедр" -> "White cedar"
        "Кедр" -> "Cedar"
        "Бергамот" -> "Bergamot"
        "Нероли" -> "Neroli"
        "Белый чай" -> "White tea"
        "Мускус" -> "Musk"
        "Тёмная вишня" -> "Dark cherry"
        "Горький миндаль" -> "Bitter almond"
        "Ваниль" -> "Vanilla"
        "Бобы тонка" -> "Tonka bean"
        "Эспрессо" -> "Espresso"
        "Мягкая замша" -> "Soft suede"
        "Инжир" -> "Fig"
        "Зелёный лист" -> "Green leaf"
        "Жасмин" -> "Jasmine"
        "Сливочная ваниль" -> "Creamy vanilla"
        "Сандал" -> "Sandalwood"
        "Магнолия" -> "Magnolia"
        "Фрезия" -> "Freesia"
        "Мандарин" -> "Mandarin"
        "Чай матча" -> "Matcha tea"
        "Бамбук" -> "Bamboo"
        "Инжирное молоко" -> "Fig milk"
        "Минеральный аккорд" -> "Mineral accord"
        "Ирис" -> "Iris"
        "Кипарис" -> "Cypress"
        "Персик" -> "Peach"
        "Уд" -> "Oud"
        "Корица" -> "Cinnamon"
        "Табак" -> "Tobacco"
        "Морская соль" -> "Sea salt"
        "Шалфей" -> "Sage"
        "Светлое дерево" -> "Light woods"
        "Розмарин" -> "Rosemary"
        "Пион" -> "Peony"
        "Личи" -> "Lychee"
        "Белый мускус" -> "White musk"
        "Фиалка" -> "Violet"
        "Кардамон" -> "Cardamom"
        "Дамасская роза" -> "Damask rose"
        "Цветок хлопка" -> "Cotton blossom"
        "Кашемировое дерево" -> "Cashmere wood"
        else -> raw
    }
}

fun localizeOrderStatus(raw: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> raw
    AppLanguage.KZ -> when (raw) {
        "Все" -> "Барлығы"
        "Оформлен" -> "Рәсімделді"
        "В обработке" -> "Өңделуде"
        "Отправлен" -> "Жіберілді"
        "Доставлен" -> "Жеткізілді"
        "Отменён" -> "Бас тартылды"
        else -> raw
    }
    AppLanguage.EN -> when (raw) {
        "Все" -> "All"
        "Оформлен" -> "Placed"
        "В обработке" -> "Processing"
        "Отправлен" -> "Shipped"
        "Доставлен" -> "Delivered"
        "Отменён" -> "Cancelled"
        else -> raw
    }
}

fun localizeDeliveryMethod(method: String, lang: AppLanguage): String {
    val s = stringsFor(lang)
    return when (method) {
        "pickup" -> s.deliveryPickupTitle
        "kz_post" -> s.deliveryKzPostTitle
        else -> s.deliveryCourierTitle
    }
}

fun localizePaymentMethod(method: String, lang: AppLanguage): String {
    val s = stringsFor(lang)
    return when (method) {
        "card" -> s.paymentCardTitle
        "cash" -> s.paymentCashTitle
        else -> s.paymentKaspiTitle
    }
}

fun localizeCityName(raw: String, lang: AppLanguage): String {
    val clean = raw.trim()
    val found = CeliaCatalogData.deliveryCities.firstOrNull {
        it.canonicalName.equals(clean, ignoreCase = true) ||
            it.nameKz.equals(clean, ignoreCase = true) ||
            it.nameEn.equals(clean, ignoreCase = true)
    }
    return found?.displayName(lang.code) ?: raw
}

fun localizeAuditAction(action: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.RU -> when (action) {
        "product_create" -> "Создание товара"
        "product_update" -> "Изменение товара"
        "product_delete" -> "Удаление товара"
        "order_status_change" -> "Статус заказа"
        "promo_create" -> "Создан промокод"
        "promo_update" -> "Изменён промокод"
        "promo_delete" -> "Удалён промокод"
        else -> action
    }
    AppLanguage.KZ -> when (action) {
        "product_create" -> "Тауар қосылды"
        "product_update" -> "Тауар өзгертілді"
        "product_delete" -> "Тауар өшірілді"
        "order_status_change" -> "Тапсырыс мәртебесі"
        "promo_create" -> "Промокод жасалды"
        "promo_update" -> "Промокод өзгертілді"
        "promo_delete" -> "Промокод өшірілді"
        else -> action
    }
    AppLanguage.EN -> when (action) {
        "product_create" -> "Product created"
        "product_update" -> "Product updated"
        "product_delete" -> "Product deleted"
        "order_status_change" -> "Order status"
        "promo_create" -> "Promo created"
        "promo_update" -> "Promo updated"
        "promo_delete" -> "Promo deleted"
        else -> action
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.RU }
val LocalAppStrings = staticCompositionLocalOf { stringsFor(AppLanguage.RU) }
