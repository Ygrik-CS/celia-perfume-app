package com.celia.perfumeshop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.celia.perfumeshop.data.*
import com.celia.perfumeshop.data.remote.AiSommelierOutcome
import com.celia.perfumeshop.data.remote.CeliaAiService
import com.celia.perfumeshop.data.remote.CeliaRepository
import com.celia.perfumeshop.data.remote.SyncErrorKind
import com.celia.perfumeshop.data.remote.toSyncErrorKind
import com.celia.perfumeshop.ui.theme.AppLanguage
import com.celia.perfumeshop.ui.theme.loadSavedDarkTheme
import com.celia.perfumeshop.ui.theme.loadSavedLanguage
import com.celia.perfumeshop.ui.theme.localizeCityName
import com.celia.perfumeshop.ui.theme.saveDarkTheme
import com.celia.perfumeshop.ui.theme.saveLanguage
import com.celia.perfumeshop.ui.theme.stringsFor
import com.celia.perfumeshop.ui.theme.syncErrorText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class SnackbarEvent(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

class CeliaAppViewModel(application: Application) : AndroidViewModel(application) {

    var appLanguage by mutableStateOf(loadSavedLanguage(application))
        private set

    var isDarkTheme by mutableStateOf(loadSavedDarkTheme(application))
        private set

    var isCatalogLoading by mutableStateOf(true)
        private set

    var catalogError by mutableStateOf<String?>(null)
        private set

    val catalog = mutableStateListOf<Perfume>().apply {
        addAll(CeliaCatalogData.fallbackPerfumes)
    }

    /** Справочник городов: по умолчанию локальный, затем заменяется данными из БД. */
    val deliveryCities = mutableStateListOf<DeliveryCityInfo>().apply {
        addAll(CeliaCatalogData.deliveryCities)
    }

    var currentUser by mutableStateOf<UserSessionProfile?>(null)
        private set

    var selectedCity by mutableStateOf("Алматы")
        private set

    var userPhone by mutableStateOf("")
        private set

    var userDefaultAddress by mutableStateOf("")
        private set

    var userAllergies by mutableStateOf<Set<String>>(emptySet())
        private set

    var pendingCatalogSection by mutableStateOf<String?>(null)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    val favoriteIds = mutableStateListOf<String>()
    val cartItems = mutableStateListOf<CartItem>()
    val orders = mutableStateListOf<OrderItem>()
    val allReviews = mutableStateListOf<ReviewItem>()
    var lastCreatedOrder by mutableStateOf<OrderItem?>(null)
        private set

    var isAiThinking by mutableStateOf(false)
        private set

    val chatMessages = mutableStateListOf<ChatMessage>().apply {
        add(defaultWelcomeMessage(catalog))
    }

    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<SnackbarEvent> = _snackbarEvents.asSharedFlow()

    private fun currentStrings() = stringsFor(appLanguage)

    private fun emitSnackbar(
        message: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        _snackbarEvents.tryEmit(SnackbarEvent(message = message, actionLabel = actionLabel, onAction = onAction))
    }

    private fun normalizeCity(raw: String): String {
        val found = CeliaCatalogData.findCityInfo(deliveryCities, raw)
        return if (found.isDeliveryAvailable) found.canonicalName else "Алматы"
    }

    private suspend fun refreshDeliveryCities() {
        runCatching { CeliaRepository.fetchDeliveryCities() }
            .onSuccess { remoteCities ->
                if (remoteCities.isNotEmpty()) {
                    deliveryCities.clear()
                    deliveryCities.addAll(remoteCities)
                }
            }
    }

    private fun defaultWelcomeMessage(items: List<Perfume>): ChatMessage {
        val s = currentStrings()
        return ChatMessage(
            id = "welcome",
            text = s.aiWelcome,
            isFromUser = false,
            recommendedPerfumes = items.take(2),
            followUpSuggestions = s.aiDefaultPrompts
        )
    }

    fun consumeInitialCatalogSection() {
        pendingCatalogSection = null
    }

    fun openCatalogSection(section: String?) {
        pendingCatalogSection = section
    }

    fun changeLanguage(newLang: AppLanguage) {
        appLanguage = newLang
        saveLanguage(getApplication(), newLang)
        val newStrings = stringsFor(newLang)
        if (chatMessages.isNotEmpty() && chatMessages[0].id == "welcome") {
            chatMessages[0] = chatMessages[0].copy(
                text = newStrings.aiWelcome,
                followUpSuggestions = newStrings.aiDefaultPrompts
            )
        }
    }

    fun toggleDarkTheme() {
        val next = !isDarkTheme
        isDarkTheme = next
        saveDarkTheme(getApplication(), next)
    }

    fun updateContactInfo(phone: String, defaultAddress: String) {
        val cleanPhone = phone.trim()
        val cleanAddress = defaultAddress.trim()
        val prevPhone = userPhone
        val prevAddress = userDefaultAddress
        userPhone = cleanPhone
        userDefaultAddress = cleanAddress
        emitSnackbar(currentStrings().contactSavedMsg)

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.updateUserContactInfo(uid, cleanPhone, cleanAddress) }
                .onFailure { err ->
                    userPhone = prevPhone
                    userDefaultAddress = prevAddress
                    emitSnackbar(currentStrings().syncErrorText(err))
                }
        }
    }

    suspend fun loadCatalogAndReviews(includeInactive: Boolean = false) {
        refreshDeliveryCities()
        val errors = mutableListOf<SyncErrorKind>()
        try {
            runCatching {
                val remoteProducts = CeliaRepository.fetchProducts(includeInactive = includeInactive)
                if (remoteProducts.isNotEmpty()) {
                    catalog.clear()
                    catalog.addAll(remoteProducts)
                }
            }.onFailure { err ->
                errors.add(err.toSyncErrorKind())
            }

            runCatching {
                val remoteReviews = CeliaRepository.fetchAllReviews()
                allReviews.clear()
                allReviews.addAll(remoteReviews)
            }.onFailure { err ->
                errors.add(err.toSyncErrorKind())
            }

            if (errors.isNotEmpty()) {
                val message = currentStrings().syncErrorText(errors.first())
                catalogError = message
                emitSnackbar(message)
            } else {
                catalogError = null
            }
        } finally {
            isCatalogLoading = false
        }
    }

    suspend fun loadUserData(session: UserSessionProfile) {
        currentUser = session
        userPhone = session.phone
        userDefaultAddress = session.defaultAddress
        // Сначала загружаем справочник городов, чтобы корректно определить город профиля.
        loadCatalogAndReviews(includeInactive = session.isAdmin)
        selectedCity = normalizeCity(session.city)

        val loadErrors = mutableSetOf<SyncErrorKind>()
        runCatching {
            val favs = CeliaRepository.fetchFavoriteIds(session.id)
            favoriteIds.clear()
            favoriteIds.addAll(favs)
        }.onFailure { loadErrors.add(it.toSyncErrorKind()) }

        runCatching {
            userAllergies = CeliaRepository.fetchUserAllergies(session.id)
        }.onFailure { loadErrors.add(it.toSyncErrorKind()) }

        runCatching {
            val loadedCart = CeliaRepository.fetchCart(session.id, catalog)
            cartItems.clear()
            cartItems.addAll(loadedCart)
        }.onFailure { loadErrors.add(it.toSyncErrorKind()) }

        runCatching {
            val myOrders = CeliaRepository.fetchMyOrders(session.id)
            orders.clear()
            orders.addAll(myOrders)
        }.onFailure { loadErrors.add(it.toSyncErrorKind()) }

        runCatching {
            val history = CeliaRepository.fetchChatHistory(session.id, catalog)
            chatMessages.clear()
            chatMessages.add(defaultWelcomeMessage(catalog))
            chatMessages.addAll(history)
        }.onFailure { loadErrors.add(it.toSyncErrorKind()) }

        if (loadErrors.isNotEmpty()) {
            val message = if (SyncErrorKind.UNAUTHORIZED in loadErrors) {
                currentStrings().syncErrAuth
            } else {
                currentStrings().syncErrPartialLoad
            }
            emitSnackbar(message)
        }
    }

    suspend fun onSplashReady(): Boolean {
        val restored = runCatching { CeliaRepository.restoreSession() }
            .onFailure { err ->
                emitSnackbar(currentStrings().syncErrorText(err))
            }
            .getOrNull()

        return if (restored != null) {
            loadUserData(restored)
            true
        } else {
            loadCatalogAndReviews(includeInactive = false)
            chatMessages.clear()
            chatMessages.add(defaultWelcomeMessage(catalog))
            false
        }
    }

    suspend fun login(email: String, password: String) {
        val session = CeliaRepository.signIn(email, password)
        loadUserData(session)
    }

    suspend fun register(name: String, email: String, password: String) {
        val session = CeliaRepository.signUp(name, email, password)
        loadUserData(session)
    }

    suspend fun resetPassword(email: String) {
        CeliaRepository.sendPasswordReset(email)
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { CeliaRepository.signOut() }
        }
        currentUser = null
        userPhone = ""
        userDefaultAddress = ""
        userAllergies = emptySet()
        favoriteIds.clear()
        cartItems.clear()
        orders.clear()
        lastCreatedOrder = null
        chatMessages.clear()
        chatMessages.add(defaultWelcomeMessage(catalog))
    }

    fun changeCity(nextCity: String) {
        val cityInfo = CeliaCatalogData.findCityInfo(deliveryCities, nextCity)
        if (!cityInfo.isDeliveryAvailable) return
        val canonicalCity = cityInfo.canonicalName
        val previousCity = selectedCity
        selectedCity = canonicalCity
        emitSnackbar(currentStrings().citySavedFormat.format(localizeCityName(canonicalCity, appLanguage)))
        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.updateUserCity(uid, canonicalCity) }
                .onFailure { err ->
                    selectedCity = previousCity
                    emitSnackbar(currentStrings().syncErrorText(err))
                }
        }
    }

    fun toggleAllergy(allergen: String) {
        val previousAllergies = userAllergies
        val updated = if (allergen in previousAllergies) {
            previousAllergies - allergen
        } else {
            previousAllergies + allergen
        }
        userAllergies = updated
        emitSnackbar(currentStrings().allergiesUpdated)
        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.saveUserAllergies(uid, updated) }
                .onFailure { err ->
                    userAllergies = previousAllergies
                    emitSnackbar(currentStrings().syncErrorText(err))
                }
        }
    }

    fun toggleFavorite(productId: String) {
        val shouldBeFav = !favoriteIds.contains(productId)
        if (shouldBeFav) favoriteIds.add(productId) else favoriteIds.remove(productId)
        val s = currentStrings()
        emitSnackbar(if (shouldBeFav) s.addedToFav else s.removedFromFav)

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.setFavorite(uid, productId, shouldBeFav) }
                .onFailure { err ->
                    // Откат оптимистичного изменения при ошибке БД
                    if (shouldBeFav) favoriteIds.remove(productId)
                    else if (!favoriteIds.contains(productId)) favoriteIds.add(productId)
                    emitSnackbar(s.syncErrorText(err))
                }
        }
    }

    fun addToCart(perfume: Perfume) {
        val snapshot = cartItems.toList()
        val idx = cartItems.indexOfFirst { it.perfume.id == perfume.id }
        val nextQty = if (idx >= 0) {
            (cartItems[idx].quantity + 1).coerceAtMost(perfume.stock.coerceAtLeast(1))
        } else {
            1
        }
        if (idx >= 0) {
            cartItems[idx] = cartItems[idx].copy(quantity = nextQty)
        } else {
            cartItems.add(CartItem(perfume, 1))
        }
        val s = currentStrings()
        emitSnackbar(s.addedToCartFormat.format(perfume.name))

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.setCartItemQuantity(uid, perfume.id, nextQty) }
                .onFailure { err ->
                    cartItems.clear()
                    cartItems.addAll(snapshot)
                    emitSnackbar(s.syncErrorText(err))
                }
        }
    }

    fun changeCartQty(perfumeId: String, delta: Int) {
        val idx = cartItems.indexOfFirst { it.perfume.id == perfumeId }
        if (idx < 0) return

        val snapshot = cartItems.toList()
        val item = cartItems[idx]
        val nextQty = item.quantity + delta
        if (nextQty <= 0) {
            cartItems.removeAt(idx)
        } else if (nextQty <= item.perfume.stock) {
            cartItems[idx] = item.copy(quantity = nextQty)
        } else {
            return
        }

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching {
                CeliaRepository.setCartItemQuantity(
                    userId = uid,
                    productId = perfumeId,
                    quantity = nextQty.coerceAtMost(item.perfume.stock)
                )
            }.onFailure { err ->
                cartItems.clear()
                cartItems.addAll(snapshot)
                emitSnackbar(currentStrings().syncErrorText(err))
            }
        }
    }

    fun retryLoadCatalog() {
        viewModelScope.launch {
            isCatalogLoading = true
            loadCatalogAndReviews(includeInactive = currentUser?.isAdmin == true)
        }
    }

    fun removeCartItemWithUndo(perfumeId: String) {
        val idx = cartItems.indexOfFirst { it.perfume.id == perfumeId }
        if (idx < 0) return
        val removed = cartItems.removeAt(idx)
        val s = currentStrings()
        emitSnackbar(
            message = s.cartRemovedFormat.format(removed.perfume.name),
            actionLabel = s.undoAction,
            onAction = { restoreCartItem(removed) }
        )

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.setCartItemQuantity(uid, perfumeId, 0) }
                .onFailure { err ->
                    if (cartItems.none { it.perfume.id == removed.perfume.id }) {
                        cartItems.add(idx.coerceIn(0, cartItems.size), removed)
                    }
                    emitSnackbar(s.syncErrorText(err))
                }
        }
    }

    private fun restoreCartItem(item: CartItem) {
        val existingIdx = cartItems.indexOfFirst { it.perfume.id == item.perfume.id }
        val targetQty = item.quantity.coerceIn(1, item.perfume.stock.coerceAtLeast(1))
        if (existingIdx >= 0) {
            cartItems[existingIdx] = cartItems[existingIdx].copy(quantity = targetQty)
        } else {
            cartItems.add(item.copy(quantity = targetQty))
        }
        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.setCartItemQuantity(uid, item.perfume.id, targetQty) }
                .onFailure { err ->
                    emitSnackbar(currentStrings().syncErrorText(err))
                }
        }
    }

    fun fixCartStockIssues() {
        val snapshot = cartItems.toList()
        val fixed = snapshot.mapNotNull { item ->
            if (!item.perfume.isActive || item.perfume.stock <= 0) {
                null
            } else if (item.quantity > item.perfume.stock) {
                item.copy(quantity = item.perfume.stock)
            } else {
                item
            }
        }
        cartItems.clear()
        cartItems.addAll(fixed)

        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            snapshot.forEach { oldItem ->
                val newItem = fixed.find { it.perfume.id == oldItem.perfume.id }
                val newQty = newItem?.quantity ?: 0
                if (newQty != oldItem.quantity) {
                    runCatching { CeliaRepository.setCartItemQuantity(uid, oldItem.perfume.id, newQty) }
                        .onFailure { err ->
                            emitSnackbar(currentStrings().syncErrorText(err))
                        }
                }
            }
        }
    }

    suspend fun checkout(request: CheckoutRequest): OrderItem {
        val uid = currentUser?.id
            ?: throw IllegalStateException(currentStrings().errAuthRequired)

        cartItems.forEach { item ->
            CeliaRepository.setCartItemQuantity(uid, item.perfume.id, item.quantity)
        }
        val createdOrder = CeliaRepository.checkoutCart(request)
        lastCreatedOrder = createdOrder
        cartItems.clear()

        // Сохраняем контакты и адрес в профиль, если заказ оформлен в свой город (не подарок)
        if (request.deliveryMethod != "pickup" && request.deliveryCity == selectedCity) {
            val nextPhone = request.recipientPhone.trim().ifBlank { userPhone }
            val nextAddr = request.deliveryAddress.trim().ifBlank { userDefaultAddress }
            if (nextPhone != userPhone || nextAddr != userDefaultAddress) {
                userPhone = nextPhone
                userDefaultAddress = nextAddr
                runCatching { CeliaRepository.updateUserContactInfo(uid, nextPhone, nextAddr) }
            }
        }

        val freshOrders = runCatching { CeliaRepository.fetchMyOrders(uid) }
            .onFailure { err ->
                emitSnackbar(currentStrings().syncErrorText(err))
            }
            .getOrNull()
        if (freshOrders != null) {
            orders.clear()
            orders.addAll(freshOrders)
        } else {
            orders.add(0, createdOrder)
        }

        loadCatalogAndReviews(includeInactive = currentUser?.isAdmin == true)
        emitSnackbar(currentStrings().orderCreatedFormat.format(createdOrder.id))
        return createdOrder
    }

    suspend fun cancelOrder(orderDbId: String) {
        val uid = currentUser?.id
            ?: throw IllegalStateException(currentStrings().errAuthRequired)
        CeliaRepository.cancelMyOrder(orderDbId)
        val freshOrders = CeliaRepository.fetchMyOrders(uid)
        orders.clear()
        orders.addAll(freshOrders)
        loadCatalogAndReviews(includeInactive = currentUser?.isAdmin == true)
        emitSnackbar(currentStrings().orderCancelledMsg)
    }

    suspend fun submitReview(productId: String, rating: Int, comment: String) {
        val user = currentUser
            ?: throw IllegalStateException(currentStrings().errAuthRequired)
        CeliaRepository.upsertReview(
            userId = user.id,
            authorName = user.fullName,
            productId = productId,
            rating = rating,
            comment = comment
        )
        loadCatalogAndReviews(includeInactive = user.isAdmin)
        emitSnackbar(currentStrings().reviewPublished)
    }

    suspend fun deleteReview(reviewId: String) {
        CeliaRepository.deleteReview(reviewId)
        loadCatalogAndReviews(includeInactive = currentUser?.isAdmin == true)
    }

    suspend fun refreshCatalogAndOrders() {
        loadCatalogAndReviews(includeInactive = currentUser?.isAdmin == true)
        val uid = currentUser?.id ?: return
        runCatching { CeliaRepository.fetchMyOrders(uid) }
            .onSuccess { freshOrders ->
                orders.clear()
                orders.addAll(freshOrders)
            }
            .onFailure { err ->
                emitSnackbar(currentStrings().syncErrorText(err))
            }
    }

    fun sendAssistantPrompt(prompt: String) {
        if (isAiThinking) return
        val historySnapshot = chatMessages.toList()
        chatMessages.add(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                text = prompt,
                isFromUser = true
            )
        )
        viewModelScope.launch {
            isAiThinking = true
            try {
                when (
                    val outcome = CeliaAiService.askSommelier(
                        prompt = prompt,
                        catalog = catalog,
                        userAllergies = userAllergies,
                        recentMessages = historySnapshot,
                        appLanguage = appLanguage
                    )
                ) {
                    is AiSommelierOutcome.Success -> {
                        val result = outcome.result
                        chatMessages.add(
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                text = result.reply,
                                isFromUser = false,
                                recommendedPerfumes = result.recommendedPerfumes,
                                followUpSuggestions = result.followUpSuggestions
                            )
                        )
                        val uid = currentUser?.id
                        if (uid != null) {
                            runCatching {
                                CeliaRepository.saveChatExchange(
                                    userId = uid,
                                    userPrompt = prompt,
                                    aiReply = result.reply,
                                    recommendedIds = result.recommendedPerfumes.map { it.id }
                                )
                            }.onFailure { err ->
                                emitSnackbar(currentStrings().syncErrorText(err))
                            }
                        }
                    }

                    is AiSommelierOutcome.Error -> {
                        chatMessages.add(
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                text = outcome.message,
                                isFromUser = false,
                                recommendedPerfumes = emptyList(),
                                followUpSuggestions = emptyList()
                            )
                        )
                        emitSnackbar(outcome.message)
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                val errText = when (appLanguage) {
                    AppLanguage.KZ -> "Хош иістерді таңдау кезінде қате орын алды. Қайталап көріңіз."
                    AppLanguage.EN -> "Something went wrong while matching fragrances. Please try again."
                    AppLanguage.RU -> "Не удалось выполнить подбор ароматов. Попробуйте ещё раз."
                }
                chatMessages.add(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        text = errText,
                        isFromUser = false,
                        recommendedPerfumes = emptyList(),
                        followUpSuggestions = emptyList()
                    )
                )
                emitSnackbar(errText)
            } finally {
                isAiThinking = false
            }
        }
    }

    fun clearAssistantChat() {
        val snapshot = chatMessages.toList()
        chatMessages.clear()
        chatMessages.add(defaultWelcomeMessage(catalog))
        val uid = currentUser?.id ?: return
        viewModelScope.launch {
            runCatching { CeliaRepository.clearChatHistory(uid) }
                .onFailure { err ->
                    chatMessages.clear()
                    chatMessages.addAll(snapshot)
                    emitSnackbar(currentStrings().syncErrorText(err))
                }
        }
    }

    fun pullToRefresh() {
        if (isRefreshing) return
        viewModelScope.launch {
            isRefreshing = true
            try {
                val session = CeliaRepository.restoreSession()
                if (session != null) {
                    loadUserData(session)
                } else {
                    loadCatalogAndReviews(includeInactive = false)
                }
                emitSnackbar(currentStrings().dataRefreshed)
            } catch (ce: CancellationException) {
                throw ce
            } catch (err: Exception) {
                emitSnackbar(currentStrings().syncErrorText(err))
            } finally {
                isRefreshing = false
            }
        }
    }
}
