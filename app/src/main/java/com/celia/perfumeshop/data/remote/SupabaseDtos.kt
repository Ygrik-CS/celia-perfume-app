package com.celia.perfumeshop.data.remote

import com.celia.perfumeshop.R
import com.celia.perfumeshop.data.AdminAuditLogItem
import com.celia.perfumeshop.data.DeliveryCityInfo
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.data.PromoCodeItem
import com.celia.perfumeshop.data.PromoValidationResult
import com.celia.perfumeshop.data.ReviewItem
import com.celia.perfumeshop.data.TopProductStat
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class ProfileDto(
    val id: String,
    val email: String? = null,
    @SerialName("full_name") val fullName: String = "",
    val city: String = "Almaty",
    val phone: String = "",
    @SerialName("default_address") val defaultAddress: String = "",
    val role: String = "user"
)

@Serializable
data class ProductDto(
    val id: String,
    val slug: String? = null,
    val name: String,
    val brand: String,
    val gender: String = "Унисекс",
    val category: String = "Унисекс",
    @SerialName("scent_family") val scentFamily: String = "Свежие",
    val description: String = "",
    @SerialName("description_kz") val descriptionKz: String? = null,
    @SerialName("description_en") val descriptionEn: String? = null,
    @SerialName("character_tags") val characterTags: List<String> = emptyList(),
    @SerialName("price_kzt") val priceKzt: Int,
    @SerialName("old_price_kzt") val oldPriceKzt: Int? = null,
    @SerialName("volume_ml") val volumeMl: Int = 50,
    val notes: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val longevity: String = "Средняя (5–7 ч)",
    val season: String = "Всесезонный",
    val intensity: String = "Средняя",
    @SerialName("is_premium") val isPremium: Boolean = false,
    @SerialName("is_new") val isNew: Boolean = false,
    @SerialName("is_bestseller") val isBestseller: Boolean = false,
    val rating: Double = 4.8,
    val stock: Int = 15,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("local_drawable_name") val localDrawableName: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class ProductUpsertDto(
    val name: String,
    val brand: String,
    val gender: String,
    val category: String,
    @SerialName("scent_family") val scentFamily: String,
    val description: String,
    @SerialName("character_tags") val characterTags: List<String>,
    @SerialName("price_kzt") val priceKzt: Int,
    @SerialName("old_price_kzt") val oldPriceKzt: Int? = null,
    @SerialName("volume_ml") val volumeMl: Int = 50,
    val notes: List<String>,
    val allergens: List<String>,
    val longevity: String,
    val season: String,
    val intensity: String,
    @SerialName("is_premium") val isPremium: Boolean,
    @SerialName("is_new") val isNew: Boolean,
    @SerialName("is_bestseller") val isBestseller: Boolean,
    val stock: Int,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("local_drawable_name") val localDrawableName: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class FavoriteDto(
    @SerialName("user_id") val userId: String,
    @SerialName("product_id") val productId: String
)

@Serializable
data class DeliveryCityDto(
    @SerialName("canonical_name") val canonicalName: String,
    @SerialName("name_kz") val nameKz: String = "",
    @SerialName("name_en") val nameEn: String = "",
    @SerialName("is_popular") val isPopular: Boolean = false,
    @SerialName("has_courier") val hasCourier: Boolean = false,
    @SerialName("has_pickup") val hasPickup: Boolean = false,
    @SerialName("has_kz_post") val hasKzPost: Boolean = false,
    @SerialName("courier_fee_kzt") val courierFeeKzt: Int = 1500,
    @SerialName("free_courier_threshold_kzt") val freeCourierThresholdKzt: Int = 30000,
    @SerialName("kz_post_fee_kzt") val kzPostFeeKzt: Int = 2000
) {
    fun toDomain() = DeliveryCityInfo(
        canonicalName = canonicalName,
        nameKz = nameKz.ifBlank { canonicalName },
        nameEn = nameEn.ifBlank { canonicalName },
        isPopular = isPopular,
        hasCourier = hasCourier,
        hasPickup = hasPickup,
        hasKzPost = hasKzPost,
        courierFeeKzt = courierFeeKzt,
        freeCourierThresholdKzt = freeCourierThresholdKzt,
        kzPostFeeKzt = kzPostFeeKzt
    )
}

@Serializable
data class CartItemDto(
    val id: String = "",
    @SerialName("user_id") val userId: String,
    @SerialName("product_id") val productId: String,
    val quantity: Int = 1
)

@Serializable
data class CartItemUpsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("product_id") val productId: String,
    val quantity: Int = 1
)

@Serializable
data class OrderDto(
    val id: String,
    @SerialName("order_number") val orderNumber: String,
    @SerialName("user_id") val userId: String,
    @SerialName("total_kzt") val totalKzt: Int,
    val status: String,
    @SerialName("delivery_city") val deliveryCity: String = "Almaty",
    @SerialName("delivery_address") val deliveryAddress: String = "Стандартная доставка",
    @SerialName("items_summary") val itemsSummary: String = "",
    @SerialName("recipient_name") val recipientName: String = "",
    @SerialName("recipient_phone") val recipientPhone: String = "",
    @SerialName("delivery_method") val deliveryMethod: String = "courier",
    @SerialName("payment_method") val paymentMethod: String = "kaspi",
    @SerialName("promo_code") val promoCode: String? = null,
    @SerialName("delivery_fee_kzt") val deliveryFeeKzt: Int = 0,
    @SerialName("discount_kzt") val discountKzt: Int = 0,
    val comment: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("customer_email") val customerEmail: String = ""
)

@Serializable
data class OrderStatusUpdateDto(
    val status: String
)

@Serializable
data class ReviewDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("product_id") val productId: String,
    val rating: Int,
    val comment: String = "",
    @SerialName("is_verified_purchase") val isVerifiedPurchase: Boolean = false,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ReviewInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("author_name") val authorName: String,
    @SerialName("product_id") val productId: String,
    val rating: Int,
    val comment: String
)

@Serializable
data class AiChatMessageDto(
    val id: String = "",
    @SerialName("user_id") val userId: String,
    @SerialName("is_from_user") val isFromUser: Boolean,
    @SerialName("message_text") val messageText: String,
    @SerialName("recommended_product_ids") val recommendedProductIds: List<String> = emptyList(),
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class AiChatMessageInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("is_from_user") val isFromUser: Boolean,
    @SerialName("message_text") val messageText: String,
    @SerialName("recommended_product_ids") val recommendedProductIds: List<String> = emptyList()
)

@Serializable
data class TopProductStatDto(
    @SerialName("product_name") val productName: String = "",
    @SerialName("total_qty") val totalQty: Int = 0,
    @SerialName("total_revenue_kzt") val totalRevenueKzt: Long = 0
)

@Serializable
data class AdminStatsDto(
    @SerialName("total_revenue_kzt") val totalRevenueKzt: Long = 0,
    @SerialName("total_orders") val totalOrders: Int = 0,
    @SerialName("active_orders") val activeOrders: Int = 0,
    @SerialName("avg_order_kzt") val avgOrderKzt: Long = 0,
    @SerialName("total_products") val totalProducts: Int = 0,
    @SerialName("low_stock_products") val lowStockProducts: Int = 0,
    @SerialName("total_users") val totalUsers: Int = 0,
    @SerialName("top_products") val topProducts: List<TopProductStatDto> = emptyList()
)

@Serializable
data class PromoCodeDto(
    val id: String,
    val code: String,
    @SerialName("discount_type") val discountType: String = "percent",
    @SerialName("discount_value") val discountValue: Int = 10,
    @SerialName("min_order_kzt") val minOrderKzt: Int = 0,
    @SerialName("max_uses") val maxUses: Int? = null,
    @SerialName("max_uses_per_user") val maxUsesPerUser: Int = 1,
    @SerialName("used_count") val usedCount: Int = 0,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class PromoCodeUpsertDto(
    val code: String,
    @SerialName("discount_type") val discountType: String,
    @SerialName("discount_value") val discountValue: Int,
    @SerialName("min_order_kzt") val minOrderKzt: Int = 0,
    @SerialName("max_uses") val maxUses: Int? = null,
    @SerialName("max_uses_per_user") val maxUsesPerUser: Int = 1,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class PromoActiveUpdateDto(
    @SerialName("is_active") val isActive: Boolean
)

@Serializable
data class PromoValidationDto(
    val valid: Boolean = false,
    val code: String = "",
    @SerialName("discount_kzt") val discountKzt: Int = 0,
    @SerialName("discount_type") val discountType: String = "",
    @SerialName("discount_value") val discountValue: Int = 0,
    @SerialName("error_message") val errorMessage: String = ""
)

@Serializable
data class AdminAuditLogDto(
    val id: String,
    @SerialName("actor_email") val actorEmail: String = "",
    val action: String = "",
    @SerialName("entity_type") val entityType: String = "",
    @SerialName("entity_id") val entityId: String = "",
    @SerialName("entity_name") val entityName: String = "",
    @SerialName("old_data") val oldData: JsonObject? = null,
    @SerialName("new_data") val newData: JsonObject? = null,
    @SerialName("created_at") val createdAt: String = ""
)

fun resolveLocalDrawableRes(drawableName: String?): Int {
    return when (drawableName) {
        "perfume_velvet_rose" -> R.drawable.perfume_velvet_rose
        "perfume_nectar_lumiere" -> R.drawable.perfume_nectar_lumiere
        "perfume_santal_silk" -> R.drawable.perfume_santal_silk
        "perfume_celeste_neroli" -> R.drawable.perfume_celeste_neroli
        "perfume_noir_oud" -> R.drawable.perfume_noir_oud
        "perfume_peony_blush" -> R.drawable.perfume_peony_blush
        "perfume_fig_amber" -> R.drawable.perfume_fig_amber
        "perfume_cedar_bergamot" -> R.drawable.perfume_cedar_bergamot
        "perfume_jasmine_cream" -> R.drawable.perfume_jasmine_cream
        "perfume_aqua_mint" -> R.drawable.perfume_aqua_mint
        "perfume_spiced_cardamom" -> R.drawable.perfume_spiced_cardamom
        "perfume_caramel_pear" -> R.drawable.perfume_caramel_pear
        else -> R.drawable.perfume_velvet_rose
    }
}

fun ProductDto.toDomain(): Perfume = Perfume(
    id = id,
    name = name,
    brand = brand,
    gender = gender,
    priceKzt = priceKzt,
    oldPriceKzt = oldPriceKzt,
    category = category,
    scentFamily = scentFamily,
    notes = notes,
    allergens = allergens,
    longevity = longevity,
    season = season,
    isPremium = isPremium,
    description = description,
    descriptionKz = descriptionKz,
    descriptionEn = descriptionEn,
    imageRes = resolveLocalDrawableRes(localDrawableName),
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    localDrawableName = localDrawableName,
    rating = rating,
    isNew = isNew,
    isBestSeller = isBestseller,
    stock = stock,
    volumeMl = volumeMl,
    intensity = intensity,
    characterTags = characterTags,
    isActive = isActive
)

private fun formatSupabaseDate(createdAt: String): String {
    if (createdAt.length >= 10) {
        val parts = createdAt.substring(0, 10).split("-")
        if (parts.size == 3) return "${parts[2]}.${parts[1]}.${parts[0]}"
        return createdAt.take(10)
    }
    return "Сегодня"
}

fun OrderDto.toDomain(): OrderItem {
    return OrderItem(
        dbId = id,
        id = orderNumber,
        userId = userId,
        dateText = formatSupabaseDate(createdAt),
        itemsSummary = itemsSummary,
        totalKzt = totalKzt,
        status = status,
        deliveryCity = deliveryCity,
        deliveryAddress = deliveryAddress,
        customerName = customerName,
        customerEmail = customerEmail,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        deliveryMethod = deliveryMethod,
        paymentMethod = paymentMethod,
        promoCode = promoCode,
        deliveryFeeKzt = deliveryFeeKzt,
        discountKzt = discountKzt,
        comment = comment,
        createdAtIso = createdAt
    )
}

fun TopProductStatDto.toDomain(): TopProductStat = TopProductStat(
    productName = productName,
    totalQty = totalQty,
    totalRevenueKzt = totalRevenueKzt
)

fun PromoCodeDto.toDomain(): PromoCodeItem = PromoCodeItem(
    id = id,
    code = code,
    discountType = discountType,
    discountValue = discountValue,
    minOrderKzt = minOrderKzt,
    maxUses = maxUses,
    maxUsesPerUser = maxUsesPerUser,
    usedCount = usedCount,
    expiresAt = expiresAt,
    isActive = isActive
)

fun PromoValidationDto.toDomain(): PromoValidationResult = PromoValidationResult(
    valid = valid,
    code = code,
    discountKzt = discountKzt,
    discountType = discountType,
    discountValue = discountValue,
    errorMessage = errorMessage
)

private fun formatAuditSnapshot(obj: JsonObject?): String {
    if (obj == null || obj.isEmpty()) return ""
    val parts = mutableListOf<String>()
    obj["price_kzt"]?.jsonPrimitive?.content?.let { parts.add("цена: $it") }
    obj["stock"]?.jsonPrimitive?.content?.let { parts.add("склад: $it") }
    obj["status"]?.jsonPrimitive?.content?.let { parts.add("статус: $it") }
    obj["discount_value"]?.jsonPrimitive?.content?.let { parts.add("скидка: $it") }
    obj["is_active"]?.jsonPrimitive?.content?.let { parts.add("активен: $it") }
    return parts.joinToString(", ")
}

fun AdminAuditLogDto.toDomain(): AdminAuditLogItem {
    val dateTime = if (createdAt.length >= 16) {
        "${formatSupabaseDate(createdAt)} ${createdAt.substring(11, 16)}"
    } else {
        formatSupabaseDate(createdAt)
    }
    return AdminAuditLogItem(
        id = id,
        actorEmail = actorEmail.ifBlank { "system" },
        action = action,
        entityType = entityType,
        entityId = entityId,
        entityName = entityName,
        oldSummary = formatAuditSnapshot(oldData),
        newSummary = formatAuditSnapshot(newData),
        canRestoreProduct = entityType == "product" && action == "product_update" && oldData != null,
        dateText = dateTime
    )
}

fun ReviewDto.toDomain(): ReviewItem = ReviewItem(
    id = id,
    userId = userId,
    productId = productId,
    author = authorName,
    rating = rating,
    comment = comment,
    dateText = formatSupabaseDate(createdAt),
    isVerifiedPurchase = isVerifiedPurchase
)
