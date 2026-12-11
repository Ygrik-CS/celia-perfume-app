package com.celia.perfumeshop.data.remote

import com.celia.perfumeshop.data.AdminAuditLogItem
import com.celia.perfumeshop.data.CartItem
import com.celia.perfumeshop.data.ChatMessage
import com.celia.perfumeshop.data.CheckoutRequest
import com.celia.perfumeshop.data.DeliveryCityInfo
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.data.PromoCodeItem
import com.celia.perfumeshop.data.PromoValidationResult
import com.celia.perfumeshop.data.ReviewItem
import com.celia.perfumeshop.data.UserSessionProfile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

@Serializable
private data class UserAllergiesDto(
    @SerialName("user_id") val userId: String,
    val allergies: List<String> = emptyList()
)

@Serializable
private data class CityUpdateDto(
    val city: String
)

@Serializable
private data class ContactInfoUpdateDto(
    val phone: String,
    @SerialName("default_address") val defaultAddress: String
)

object CeliaRepository {

    private val supabase get() = CeliaSupabaseClient.supabase

    // ========================================================================
    // 1. АВТОРИЗАЦИЯ И ПРОФИЛЬ
    // ========================================================================

    suspend fun restoreSession(): UserSessionProfile? {
        return try {
            supabase.auth.awaitInitialization()
            val user = supabase.auth.currentUserOrNull() ?: return null
            fetchOrBuildProfile(user.id, user.email.orEmpty(), "")
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signIn(email: String, password: String): UserSessionProfile {
        val cleanEmail = email.trim().lowercase()
        supabase.auth.signInWith(Email) {
            this.email = cleanEmail
            this.password = password
        }
        val user = supabase.auth.currentUserOrNull()
            ?: throw IllegalStateException("Не удалось получить сессию пользователя")
        return fetchOrBuildProfile(user.id, cleanEmail, "")
    }

    suspend fun signUp(fullName: String, email: String, password: String): UserSessionProfile {
        val cleanEmail = email.trim().lowercase()
        val cleanName = fullName.trim()
        supabase.auth.signUpWith(Email) {
            this.email = cleanEmail
            this.password = password
            this.data = buildJsonObject {
                put("full_name", cleanName)
            }
        }
        val currentUser = supabase.auth.currentUserOrNull()
            ?: throw IllegalStateException(
                "Аккаунт создан, но требуется отключить Confirm email в настройках Supabase Auth (или подтвердить почту)."
            )
        return fetchOrBuildProfile(currentUser.id, cleanEmail, cleanName)
    }

    suspend fun sendPasswordReset(email: String) {
        supabase.auth.resetPasswordForEmail(email.trim().lowercase())
    }

    suspend fun signOut() {
        runCatching { supabase.auth.signOut() }
    }

    suspend fun updateUserCity(userId: String, newCity: String) {
        supabase.from("profiles").update(CityUpdateDto(city = newCity)) {
            filter { eq("id", userId) }
        }
    }

    suspend fun updateUserContactInfo(userId: String, phone: String, defaultAddress: String) {
        supabase.from("profiles").update(
            ContactInfoUpdateDto(
                phone = phone.trim(),
                defaultAddress = defaultAddress.trim()
            )
        ) {
            filter { eq("id", userId) }
        }
    }

    private suspend fun fetchOrBuildProfile(
        userId: String,
        fallbackEmail: String,
        fallbackName: String
    ): UserSessionProfile {
        val profile = runCatching {
            supabase.from("profiles")
                .select {
                    filter { eq("id", userId) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        val resolvedName = profile?.fullName?.takeIf { it.isNotBlank() }
            ?: fallbackName.takeIf { it.isNotBlank() }
            ?: fallbackEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

        return UserSessionProfile(
            id = userId,
            email = profile?.email ?: fallbackEmail,
            fullName = resolvedName,
            city = profile?.city?.takeIf { it.isNotBlank() } ?: "Almaty",
            phone = profile?.phone.orEmpty(),
            defaultAddress = profile?.defaultAddress.orEmpty(),
            role = profile?.role ?: "user"
        )
    }

    // ========================================================================
    // 2. КАТАЛОГ, ИЗБРАННОЕ, АЛЛЕРГЕНЫ, ОТЗЫВЫ
    // ========================================================================

    suspend fun fetchProducts(includeInactive: Boolean = false): List<Perfume> {
        val list = supabase.from("products")
            .select {
                if (!includeInactive) {
                    filter { eq("is_active", true) }
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<ProductDto>()
        return list.map { it.toDomain() }
    }

    suspend fun fetchDeliveryCities(): List<DeliveryCityInfo> {
        return supabase.from("delivery_cities")
            .select {
                order("is_popular", Order.DESCENDING)
                order("canonical_name", Order.ASCENDING)
            }
            .decodeList<DeliveryCityDto>()
            .map { it.toDomain() }
    }

    suspend fun fetchFavoriteIds(userId: String): List<String> {
        return supabase.from("favorites")
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<FavoriteDto>()
            .map { it.productId }
    }

    suspend fun setFavorite(userId: String, productId: String, shouldBeFavorite: Boolean) {
        if (shouldBeFavorite) {
            // ignoreDuplicates => INSERT ... ON CONFLICT DO NOTHING:
            // требует только INSERT, без UPDATE-гранта на favorites.
            supabase.from("favorites").upsert(
                FavoriteDto(userId = userId, productId = productId)
            ) {
                onConflict = "user_id,product_id"
                ignoreDuplicates = true
            }
        } else {
            supabase.from("favorites").delete {
                filter {
                    eq("user_id", userId)
                    eq("product_id", productId)
                }
            }
        }
    }

    suspend fun fetchUserAllergies(userId: String): Set<String> {
        return runCatching {
            supabase.from("user_preferences")
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeSingleOrNull<UserAllergiesDto>()
                ?.allergies
                ?.toSet()
                .orEmpty()
        }.getOrDefault(emptySet())
    }

    suspend fun saveUserAllergies(userId: String, allergies: Set<String>) {
        supabase.from("user_preferences").upsert(
            UserAllergiesDto(userId = userId, allergies = allergies.toList())
        )
    }

    suspend fun fetchAllReviews(limit: Int = 150): List<ReviewItem> {
        return supabase.from("reviews")
            .select {
                order("created_at", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<ReviewDto>()
            .map { it.toDomain() }
    }

    suspend fun upsertReview(
        userId: String,
        authorName: String,
        productId: String,
        rating: Int,
        comment: String
    ): ReviewItem {
        val dto = supabase.from("reviews")
            .upsert(
                ReviewInsertDto(
                    userId = userId,
                    authorName = authorName,
                    productId = productId,
                    rating = rating,
                    comment = comment
                )
            ) {
                onConflict = "user_id,product_id"
                select()
            }
            .decodeSingle<ReviewDto>()
        return dto.toDomain()
    }

    suspend fun deleteReview(reviewId: String) {
        supabase.from("reviews").delete {
            filter { eq("id", reviewId) }
        }
    }

    // ========================================================================
    // 3. КОРЗИНА И ОФОРМЛЕНИЕ ЗАКАЗОВ
    // ========================================================================

    suspend fun fetchCart(userId: String, catalog: List<Perfume>): List<CartItem> {
        val rows = supabase.from("cart_items")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.ASCENDING)
            }
            .decodeList<CartItemDto>()

        val byId = catalog.associateBy { it.id }
        return rows.mapNotNull { row ->
            val perfume = byId[row.productId] ?: return@mapNotNull null
            CartItem(perfume = perfume, quantity = row.quantity)
        }
    }

    suspend fun setCartItemQuantity(userId: String, productId: String, quantity: Int) {
        if (quantity <= 0) {
            supabase.from("cart_items").delete {
                filter {
                    eq("user_id", userId)
                    eq("product_id", productId)
                }
            }
        } else {
            supabase.from("cart_items").upsert(
                CartItemUpsertDto(
                    userId = userId,
                    productId = productId,
                    quantity = quantity
                )
            ) {
                onConflict = "user_id,product_id"
            }
        }
    }

    suspend fun checkoutCart(request: CheckoutRequest): OrderItem {
        val orderDto = supabase.postgrest
            .rpc(
                function = "checkout_cart",
                parameters = buildJsonObject {
                    put("p_delivery_city", request.deliveryCity)
                    put("p_delivery_address", request.deliveryAddress)
                    put("p_recipient_name", request.recipientName)
                    put("p_recipient_phone", request.recipientPhone)
                    put("p_delivery_method", request.deliveryMethod)
                    put("p_payment_method", request.paymentMethod)
                    if (!request.promoCode.isNullOrBlank()) {
                        put("p_promo_code", request.promoCode.trim())
                    }
                    put("p_comment", request.comment)
                    if (request.idempotencyKey.isNotBlank()) {
                        put("p_idempotency_key", request.idempotencyKey)
                    }
                }
            )
            .decodeAs<OrderDto>()
        return orderDto.toDomain()
    }

    suspend fun cancelMyOrder(orderDbId: String): OrderItem {
        val orderDto = supabase.postgrest
            .rpc(
                function = "cancel_my_order",
                parameters = buildJsonObject {
                    put("p_order_id", orderDbId)
                }
            )
            .decodeAs<OrderDto>()
        return orderDto.toDomain()
    }

    suspend fun validatePromoCode(code: String, subtotal: Int): PromoValidationResult {
        val dto = supabase.postgrest
            .rpc(
                function = "validate_promo_code",
                parameters = buildJsonObject {
                    put("p_code", code)
                    put("p_subtotal", subtotal)
                }
            )
            .decodeAs<PromoValidationDto>()
        return dto.toDomain()
    }

    suspend fun fetchMyOrders(userId: String, limit: Int = 50): List<OrderItem> {
        return supabase.from("orders")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<OrderDto>()
            .map { it.toDomain() }
    }

    // ========================================================================
    // 4. ИСТОРИЯ ЧАТА С ИИ-СОМЕЛЬЕ
    // ========================================================================

    suspend fun fetchChatHistory(userId: String, catalog: List<Perfume>, limit: Int = 80): List<ChatMessage> {
        val rows = supabase.from("ai_chat_messages")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.ASCENDING)
                limit(limit.toLong())
            }
            .decodeList<AiChatMessageDto>()

        val byId = catalog.associateBy { it.id }
        return rows.map { row ->
            ChatMessage(
                id = row.id.ifBlank { UUID.randomUUID().toString() },
                text = row.messageText,
                isFromUser = row.isFromUser,
                recommendedPerfumes = row.recommendedProductIds.mapNotNull { byId[it] }
            )
        }
    }

    suspend fun saveChatExchange(
        userId: String,
        userPrompt: String,
        aiReply: String,
        recommendedIds: List<String>
    ) {
        supabase.from("ai_chat_messages").insert(
            listOf(
                AiChatMessageInsertDto(
                    userId = userId,
                    isFromUser = true,
                    messageText = userPrompt,
                    recommendedProductIds = emptyList()
                ),
                AiChatMessageInsertDto(
                    userId = userId,
                    isFromUser = false,
                    messageText = aiReply,
                    recommendedProductIds = recommendedIds
                )
            )
        )
    }

    suspend fun clearChatHistory(userId: String) {
        supabase.from("ai_chat_messages").delete {
            filter { eq("user_id", userId) }
        }
    }

    // ========================================================================
    // 5. АДМИН-ПАНЕЛЬ (ДОСТУПНА ТОЛЬКО ПРИ profiles.role = 'admin' ЧЕРЕЗ RLS)
    // ========================================================================

    suspend fun fetchAdminStats(days: Int? = null): AdminStatsDto {
        return supabase.postgrest
            .rpc(
                function = "get_admin_stats",
                parameters = buildJsonObject {
                    if (days != null) put("p_days", days)
                }
            )
            .decodeAs<AdminStatsDto>()
    }

    suspend fun fetchPromoCodesAsAdmin(): List<PromoCodeItem> {
        return supabase.from("promo_codes")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<PromoCodeDto>()
            .map { it.toDomain() }
    }

    suspend fun upsertPromoCodeAsAdmin(id: String?, dto: PromoCodeUpsertDto) {
        if (id == null) {
            supabase.from("promo_codes").insert(dto)
        } else {
            supabase.from("promo_codes").update(dto) {
                filter { eq("id", id) }
            }
        }
    }

    suspend fun togglePromoCodeActive(id: String, isActive: Boolean) {
        supabase.from("promo_codes").update(PromoActiveUpdateDto(isActive = isActive)) {
            filter { eq("id", id) }
        }
    }

    suspend fun deletePromoCodeAsAdmin(id: String) {
        supabase.from("promo_codes").delete {
            filter { eq("id", id) }
        }
    }

    suspend fun fetchAdminAuditLogs(
        entityType: String? = null,
        entityId: String? = null,
        limit: Int = 50
    ): List<AdminAuditLogItem> {
        return supabase.from("admin_audit_logs")
            .select {
                if (!entityType.isNullOrBlank() || !entityId.isNullOrBlank()) {
                    filter {
                        if (!entityType.isNullOrBlank()) eq("entity_type", entityType)
                        if (!entityId.isNullOrBlank()) eq("entity_id", entityId)
                    }
                }
                order("created_at", Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<AdminAuditLogDto>()
            .map { it.toDomain() }
    }

    suspend fun restoreProductSnapshot(auditLogId: String): Perfume {
        val dto = supabase.postgrest
            .rpc(
                function = "restore_product_snapshot",
                parameters = buildJsonObject {
                    put("p_audit_log_id", auditLogId)
                }
            )
            .decodeAs<ProductDto>()
        return dto.toDomain()
    }

    suspend fun bulkAdjustStock(productIds: List<String>, delta: Int): Int {
        return supabase.postgrest
            .rpc(
                function = "bulk_adjust_stock",
                parameters = buildJsonObject {
                    put("p_product_ids", JsonArray(productIds.map { JsonPrimitive(it) }))
                    put("p_delta", delta)
                }
            )
            .decodeAs<Int>()
    }

    suspend fun fetchAllOrdersForAdmin(
        limit: Int = 100,
        offset: Int = 0,
        statusFilter: String? = null
    ): List<OrderItem> {
        val orders = supabase.postgrest
            .rpc(
                function = "get_admin_orders_page",
                parameters = buildJsonObject {
                    put("p_limit", limit)
                    put("p_offset", offset)
                    if (!statusFilter.isNullOrBlank()) {
                        put("p_status", statusFilter)
                    }
                }
            )
            .decodeAs<List<OrderDto>>()
        return orders.map { it.toDomain() }
    }

    suspend fun updateOrderStatusAsAdmin(orderDbId: String, newStatus: String) {
        supabase.from("orders").update(OrderStatusUpdateDto(status = newStatus)) {
            filter { eq("id", orderDbId) }
        }
    }

    suspend fun uploadProductImage(imageBytes: ByteArray, fileExtension: String = "jpg"): String {
        val safeExt = fileExtension.lowercase().takeIf { it in listOf("jpg", "jpeg", "png", "webp") } ?: "jpg"
        val fileName = "perfume_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$safeExt"
        val bucket = supabase.storage.from("product-images")
        bucket.upload(path = fileName, data = imageBytes) {
            upsert = true
        }
        return bucket.publicUrl(fileName)
    }

    suspend fun createProductAsAdmin(dto: ProductUpsertDto): Perfume {
        val created = supabase.from("products")
            .insert(dto) {
                select()
            }
            .decodeSingle<ProductDto>()
        return created.toDomain()
    }

    suspend fun updateProductAsAdmin(productId: String, dto: ProductUpsertDto): Perfume {
        val updated = supabase.from("products")
            .update(dto) {
                filter { eq("id", productId) }
                select()
            }
            .decodeSingle<ProductDto>()
        return updated.toDomain()
    }

    suspend fun deleteProductAsAdmin(productId: String) {
        supabase.from("products").delete {
            filter { eq("id", productId) }
        }
    }
}
