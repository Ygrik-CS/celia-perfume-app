package com.celia.perfumeshop.data

import androidx.annotation.DrawableRes
import com.celia.perfumeshop.R

data class Perfume(
    val id: String,
    val name: String,
    val brand: String,
    val gender: String,
    val priceKzt: Int,
    val oldPriceKzt: Int? = null,
    val category: String,
    val scentFamily: String,
    val notes: List<String>,
    val allergens: List<String>,
    val longevity: String,
    val season: String,
    val isPremium: Boolean,
    val description: String,
    val descriptionKz: String? = null,
    val descriptionEn: String? = null,
    @param:DrawableRes val imageRes: Int = R.drawable.ic_perfume_bottle,
    val imageUrl: String? = null,
    val localDrawableName: String? = null,
    val rating: Double,
    val isNew: Boolean = false,
    val isBestSeller: Boolean = false,
    val stock: Int = 15,
    val volumeMl: Int = 50,
    val intensity: String = "Средняя",
    val characterTags: List<String> = emptyList(),
    val isActive: Boolean = true
) {
    fun localizedDescription(langCode: String): String = when (langCode) {
        "KZ" -> descriptionKz?.takeIf { it.isNotBlank() } ?: description
        "EN" -> descriptionEn?.takeIf { it.isNotBlank() } ?: description
        else -> description
    }
}

data class UserSessionProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val city: String = "Almaty",
    val phone: String = "",
    val defaultAddress: String = "",
    val role: String = "user"
) {
    val isAdmin: Boolean get() = role == "admin"
}

data class CartItem(
    val perfume: Perfume,
    val quantity: Int = 1
)

data class OrderItem(
    val dbId: String = "",
    val id: String,
    val userId: String = "",
    val dateText: String,
    val itemsSummary: String,
    val totalKzt: Int,
    val status: String,
    val deliveryCity: String = "Almaty",
    val deliveryAddress: String = "Стандартная доставка",
    val customerName: String = "",
    val customerEmail: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val deliveryMethod: String = "courier",
    val paymentMethod: String = "kaspi",
    val promoCode: String? = null,
    val deliveryFeeKzt: Int = 0,
    val discountKzt: Int = 0,
    val comment: String = "",
    val createdAtIso: String = ""
)

data class TopProductStat(
    val productName: String,
    val totalQty: Int,
    val totalRevenueKzt: Long
)

data class PromoCodeItem(
    val id: String,
    val code: String,
    val discountType: String, // "percent" | "fixed"
    val discountValue: Int,
    val minOrderKzt: Int = 0,
    val maxUses: Int? = null,
    val maxUsesPerUser: Int = 1,
    val usedCount: Int = 0,
    val expiresAt: String? = null,
    val isActive: Boolean = true
)

data class PromoValidationResult(
    val valid: Boolean,
    val code: String = "",
    val discountKzt: Int = 0,
    val discountType: String = "",
    val discountValue: Int = 0,
    val errorMessage: String = ""
)

data class AdminAuditLogItem(
    val id: String,
    val actorEmail: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val entityName: String,
    val oldSummary: String,
    val newSummary: String,
    val canRestoreProduct: Boolean,
    val dateText: String
)

data class CheckoutRequest(
    val deliveryCity: String,
    val deliveryAddress: String,
    val recipientName: String,
    val recipientPhone: String,
    val deliveryMethod: String, // "courier" | "pickup" | "kz_post"
    val paymentMethod: String,  // "kaspi" | "card" | "cash"
    val promoCode: String? = null,
    val comment: String = "",
    val idempotencyKey: String = java.util.UUID.randomUUID().toString()
)

data class ReviewItem(
    val id: String,
    val userId: String = "",
    val productId: String = "",
    val author: String,
    val rating: Int,
    val comment: String,
    val dateText: String = "",
    val isVerifiedPurchase: Boolean = false
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val recommendedPerfumes: List<Perfume> = emptyList(),
    val followUpSuggestions: List<String> = emptyList()
)

data class CategoryBannerItem(
    val title: String,
    val filterValue: String,
    @param:DrawableRes val imageRes: Int
)

data class DeliveryCityInfo(
    val canonicalName: String,
    val nameKz: String,
    val nameEn: String,
    val isPopular: Boolean = false,
    val hasCourier: Boolean = true,
    val hasPickup: Boolean = false,
    val hasKzPost: Boolean = true,
    val courierFeeKzt: Int = 1500,
    val freeCourierThresholdKzt: Int = 30000,
    val kzPostFeeKzt: Int = 2000
) {
    val isDeliveryAvailable: Boolean
        get() = hasCourier || hasPickup || hasKzPost

    fun displayName(langCode: String): String = when (langCode) {
        "KZ" -> nameKz
        "EN" -> nameEn
        else -> canonicalName
    }
}

object CeliaCatalogData {
    val availableAllergens = listOf("Ваниль", "Мускус", "Цитрусы", "Уд", "Жасмин", "Корица")
    val availableFamilies = listOf("Ванильные", "Фруктовые", "Цветочные", "Древесные", "Свежие", "Восточные")
    val availableGenders = listOf("Женские", "Мужские", "Унисекс")
    val availableSeasons = listOf("Всесезонный", "Весна", "Лето", "Осень", "Зима")
    val availableIntensities = listOf("Лёгкая", "Средняя", "Насыщенная")
    val availableOrderStatuses = listOf("Оформлен", "В обработке", "Отправлен", "Доставлен", "Отменён")

    val deliveryCities: List<DeliveryCityInfo> = listOf(
        // Популярные города
        DeliveryCityInfo("Алматы", "Алматы", "Almaty", isPopular = true, hasCourier = true, hasPickup = true, hasKzPost = true),
        DeliveryCityInfo("Астана", "Астана", "Astana", isPopular = true, hasCourier = true, hasPickup = false, hasKzPost = true),
        DeliveryCityInfo("Шымкент", "Шымкент", "Shymkent", isPopular = true, hasCourier = true, hasPickup = false, hasKzPost = true),
        // Остальные города (по алфавиту)
        DeliveryCityInfo("Актау", "Ақтау", "Aktau", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Актобе", "Ақтөбе", "Aktobe", hasCourier = true, hasKzPost = true),
        DeliveryCityInfo("Атырау", "Атырау", "Atyrau", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Жезказган", "Жезқазған", "Zhezkazgan", hasCourier = false, hasPickup = false, hasKzPost = false),
        DeliveryCityInfo("Караганда", "Қарағанды", "Karaganda", hasCourier = true, hasKzPost = true),
        DeliveryCityInfo("Кокшетау", "Көкшетау", "Kokshetau", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Костанай", "Қостанай", "Kostanay", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Кызылорда", "Қызылорда", "Kyzylorda", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Павлодар", "Павлодар", "Pavlodar", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Петропавловск", "Петропавл", "Petropavl", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Семей", "Семей", "Semey", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Талдыкорган", "Талдықорған", "Taldykorgan", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Тараз", "Тараз", "Taraz", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Туркестан", "Түркістан", "Turkistan", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Уральск", "Орал", "Oral", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Усть-Каменогорск", "Өскемен", "Oskemen", hasCourier = false, hasKzPost = true),
        DeliveryCityInfo("Экибастуз", "Екібастұз", "Ekibastuz", hasCourier = false, hasPickup = false, hasKzPost = false)
    )

    fun findCityInfo(cities: List<DeliveryCityInfo>, raw: String): DeliveryCityInfo {
        val clean = raw.trim()
        return cities.firstOrNull { city ->
            city.canonicalName.equals(clean, ignoreCase = true) ||
                city.nameKz.equals(clean, ignoreCase = true) ||
                city.nameEn.equals(clean, ignoreCase = true)
        } ?: cities.firstOrNull { it.isDeliveryAvailable } ?: deliveryCities.first()
    }

    fun findCityInfo(raw: String): DeliveryCityInfo = findCityInfo(deliveryCities, raw)

    val localDrawableChoices = listOf(
        "perfume_velvet_rose" to "Velvet Rose",
        "perfume_nectar_lumiere" to "Nectar Lumière",
        "perfume_santal_silk" to "Santal Silk",
        "perfume_celeste_neroli" to "Céleste Neroli",
        "perfume_noir_oud" to "Noir Oud",
        "perfume_peony_blush" to "Peony Blush",
        "perfume_fig_amber" to "Fig & Amber",
        "perfume_cedar_bergamot" to "Cedar & Bergamot",
        "perfume_jasmine_cream" to "Jasmine Cream",
        "perfume_aqua_mint" to "Aqua Mint",
        "perfume_spiced_cardamom" to "Spiced Cardamom",
        "perfume_caramel_pear" to "Caramel Pear"
    )

    val menuCategories = listOf(
        CategoryBannerItem("Женская парфюмерия", "Женские", R.drawable.perfume_velvet_rose),
        CategoryBannerItem("Мужская парфюмерия", "Мужские", R.drawable.perfume_noir_oud),
        CategoryBannerItem("Унисекс коллекции", "Унисекс", R.drawable.perfume_santal_silk),
        CategoryBannerItem("Цветочные и пудровые", "Цветочные", R.drawable.perfume_peony_blush),
        CategoryBannerItem("Свежие и цитрусовые", "Свежие", R.drawable.perfume_celeste_neroli),
        CategoryBannerItem("Восточные и пряные", "Восточные", R.drawable.perfume_spiced_cardamom),
        CategoryBannerItem("Древесные и нишевые", "Древесные", R.drawable.perfume_cedar_bergamot)
    )

    // Локальный резервный каталог на случай первого запуска без сети
    val fallbackPerfumes = listOf(
        Perfume(
            id = "p1",
            name = "Velvet Rose & Vanilla",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 32900,
            oldPriceKzt = 39500,
            category = "Женские",
            scentFamily = "Ванильные",
            notes = listOf("Ваниль", "Дамасская роза", "Груша", "Мускус"),
            allergens = listOf("Ваниль", "Мускус"),
            longevity = "Высокая (8–12 ч)",
            season = "Зима",
            isPremium = false,
            description = "Тёплый сладкий аромат с мягким ванильным шлейфом, спелой грушей и лепестками дамасской розы.",
            imageRes = R.drawable.perfume_velvet_rose,
            localDrawableName = "perfume_velvet_rose",
            rating = 4.9,
            isNew = true,
            isBestSeller = true,
            characterTags = listOf("романтичная", "вечерний", "подарок девушке")
        ),
        Perfume(
            id = "p3",
            name = "Santal Silk Mist",
            brand = "Atelier Nord",
            gender = "Унисекс",
            priceKzt = 44000,
            oldPriceKzt = 49000,
            category = "Унисекс",
            scentFamily = "Древесные",
            notes = listOf("Сандал", "Белый кедр", "Фиалка", "Кардамон"),
            allergens = emptyList(),
            longevity = "Высокая (8–12 ч)",
            season = "Всесезонный",
            isPremium = true,
            description = "Спокойный древесно-пудровый унисекс аромат без тяжёлых аллергенов, идеальный для офиса и IT.",
            imageRes = R.drawable.perfume_santal_silk,
            localDrawableName = "perfume_santal_silk",
            rating = 4.7,
            isNew = true,
            isBestSeller = true,
            characterTags = listOf("спокойный", "айтишник", "минимализм", "офис")
        ),
        Perfume(
            id = "p8",
            name = "Cedar & Bergamot Club",
            brand = "Nordic Scent",
            gender = "Мужские",
            priceKzt = 37000,
            oldPriceKzt = 42000,
            category = "Мужские",
            scentFamily = "Древесные",
            notes = listOf("Кедр", "Бергамот", "Ветивер"),
            allergens = listOf("Цитрусы"),
            longevity = "Высокая (8–12 ч)",
            season = "Осень",
            isPremium = false,
            description = "Универсальный свеже-древесный мужской аромат с чистым цитрусовым стартом.",
            imageRes = R.drawable.perfume_cedar_bergamot,
            localDrawableName = "perfume_cedar_bergamot",
            rating = 4.6,
            isBestSeller = true,
            characterTags = listOf("подарок брату", "активный", "классика")
        )
    )

    fun hasAllergenConflict(perfume: Perfume, allergies: Set<String>): Boolean {
        if (allergies.isEmpty()) return false
        return perfume.allergens.any { it in allergies } || perfume.notes.any { it in allergies }
    }
}
