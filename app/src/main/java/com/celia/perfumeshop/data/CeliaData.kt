package com.celia.perfumeshop.data

import androidx.annotation.DrawableRes
import com.celia.perfumeshop.R

data class Perfume(
    val id: String,
    val name: String,
    val brand: String,
    val gender: String,
    val priceKzt: Int,
    val category: String,
    val scentFamily: String,
    val notes: List<String>,
    val allergens: List<String>,
    val longevity: String,
    val season: String,
    val isPremium: Boolean,
    val description: String,
    val imageUrl: String,
    @DrawableRes val imageRes: Int = R.drawable.ic_perfume_bottle,
    val rating: Double,
    val isNew: Boolean = false,
    val isPopular: Boolean = false
)

data class UserPreferencesProfile(
    val favoriteGender: String = "Женские",
    val favoriteFamilies: Set<String> = setOf("Ванильные", "Фруктовые"),
    val allergies: Set<String> = emptySet(),
    val maxBudgetKzt: Int = 45000,
    val quizCompleted: Boolean = false
)

data class CartItem(
    val perfume: Perfume,
    val quantity: Int = 1
)

data class OrderItem(
    val id: String,
    val dateText: String,
    val itemsSummary: String,
    val totalKzt: Int,
    val status: String
)

data class ReviewItem(
    val id: String,
    val author: String,
    val rating: Int,
    val comment: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val recommendedPerfumes: List<Perfume> = emptyList()
)

object CeliaCatalogData {
    val availableAllergens = listOf("Ваниль", "Мускус", "Цитрусы", "Уд", "Жасмин", "Корица")
    val availableFamilies = listOf("Ванильные", "Фруктовые", "Цветочные", "Древесные", "Свежие", "Восточные")

    val imageGalleryPresets = listOf(
        "https://unsplash.com/photos/perfume-bottle-with-red-rose-eCwawQwsIq8",
        "https://unsplash.com/s/photos/perfume-bottle",
        "https://unsplash.com/photos/a-bottle-of-perfume-on-a-pedestal-with-columns-in-the-background-Hb_4kMC8UcE",
        "https://www.pexels.com/search/perfume%20bottle/"
    )

    val perfumes = listOf(
        Perfume(
            id = "p1",
            name = "Velvet Rose & Vanilla",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 32900,
            category = "Популярное",
            scentFamily = "Ванильные",
            notes = listOf("Ваниль", "Дамасская роза", "Груша", "Мускус"),
            allergens = listOf("Ваниль", "Мускус"),
            longevity = "Высокая (8-12 ч)",
            season = "Зима",
            isPremium = false,
            description = "Тёплый сладкий аромат с мягким ванильным шлейфом, спелой грушей и розой.",
            imageUrl = imageGalleryPresets[0],
            imageRes = R.drawable.perfume_velvet_rose,
            rating = 4.9,
            isPopular = true
        ),
        Perfume(
            id = "p2",
            name = "Nectar Lumière",
            brand = "Celia Privé",
            gender = "Женские",
            priceKzt = 34500,
            category = "Новинки",
            scentFamily = "Фруктовые",
            notes = listOf("Персик", "Ваниль", "Жасмин", "Амбра"),
            allergens = listOf("Ваниль", "Жасмин"),
            longevity = "Средняя (5-7 ч)",
            season = "Зима",
            isPremium = true,
            description = "Фруктово-ванильный аромат с уютным шлейфом для холодных дней и вечеров.",
            imageUrl = imageGalleryPresets[1],
            imageRes = R.drawable.perfume_nectar_lumiere,
            rating = 4.8,
            isNew = true
        ),
        Perfume(
            id = "p3",
            name = "Santal Silk Mist",
            brand = "Atelier Nord",
            gender = "Унисекс",
            priceKzt = 44000,
            category = "Повседневные",
            scentFamily = "Древесные",
            notes = listOf("Сандал", "Белый кедр", "Фиалка", "Кардамон"),
            allergens = emptyList(),
            longevity = "Высокая (8-12 ч)",
            season = "Всесезонный",
            isPremium = true,
            description = "Спокойный древесно-пудровый аромат, уместный в офисе и на прогулке.",
            imageUrl = imageGalleryPresets[2],
            imageRes = R.drawable.perfume_santal_silk,
            rating = 4.7,
            isPopular = true
        ),
        Perfume(
            id = "p4",
            name = "Céleste Neroli",
            brand = "Maison Celia",
            gender = "Унисекс",
            priceKzt = 24500,
            category = "Повседневные",
            scentFamily = "Свежие",
            notes = listOf("Нероли", "Бергамот", "Белый чай", "Мускус"),
            allergens = listOf("Цитрусы", "Мускус"),
            longevity = "Средняя (5-7 ч)",
            season = "Весна",
            isPremium = false,
            description = "Лёгкий цитрусово-цветочный аромат для комфортного повседневного образа.",
            imageUrl = imageGalleryPresets[3],
            imageRes = R.drawable.perfume_celeste_neroli,
            rating = 4.6,
            isNew = true
        ),
        Perfume(
            id = "p5",
            name = "Noir Oud Elixir",
            brand = "Celia Privé",
            gender = "Мужские",
            priceKzt = 52000,
            category = "Подарок",
            scentFamily = "Восточные",
            notes = listOf("Уд", "Корица", "Табак", "Амбра"),
            allergens = listOf("Уд", "Корица"),
            longevity = "Высокая (8-12 ч)",
            season = "Зима",
            isPremium = true,
            description = "Насыщенный восточно-пряный аромат — статусный вариант в подарок.",
            imageUrl = imageGalleryPresets[2],
            imageRes = R.drawable.perfume_noir_oud,
            rating = 4.9,
            isPopular = true
        ),
        Perfume(
            id = "p6",
            name = "Peony Blush Veil",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 29800,
            category = "Популярное",
            scentFamily = "Цветочные",
            notes = listOf("Пион", "Личи", "Белый мускус"),
            allergens = listOf("Мускус"),
            longevity = "Средняя (5-7 ч)",
            season = "Весна",
            isPremium = false,
            description = "Нежный пионово-фруктовый аромат с прозрачным весенним звучанием.",
            imageUrl = imageGalleryPresets[0],
            imageRes = R.drawable.perfume_peony_blush,
            rating = 4.8,
            isPopular = true
        ),
        Perfume(
            id = "p7",
            name = "Fig & Amber Dew",
            brand = "Verbena House",
            gender = "Унисекс",
            priceKzt = 31500,
            category = "Новинки",
            scentFamily = "Фруктовые",
            notes = listOf("Инжир", "Зелёный лист", "Амбра"),
            allergens = emptyList(),
            longevity = "Средняя (5-7 ч)",
            season = "Осень",
            isPremium = false,
            description = "Мягкий инжирно-древесный аромат без тяжёлых компонентов.",
            imageUrl = imageGalleryPresets[3],
            imageRes = R.drawable.perfume_fig_amber,
            rating = 4.7,
            isNew = true
        ),
        Perfume(
            id = "p8",
            name = "Cedar & Bergamot Club",
            brand = "Nordic Scent",
            gender = "Мужские",
            priceKzt = 37000,
            category = "Повседневные",
            scentFamily = "Древесные",
            notes = listOf("Кедр", "Бергамот", "Ветивер"),
            allergens = listOf("Цитрусы"),
            longevity = "Высокая (8-12 ч)",
            season = "Осень",
            isPremium = false,
            description = "Свеже-древесный аромат с чистым цитрусовым стартом и стойкой базой.",
            imageUrl = imageGalleryPresets[1],
            imageRes = R.drawable.perfume_cedar_bergamot,
            rating = 4.6,
            isPopular = true
        ),
        Perfume(
            id = "p9",
            name = "Jasmine Cream Soufflé",
            brand = "Celia Privé",
            gender = "Женские",
            priceKzt = 38500,
            category = "Подарок",
            scentFamily = "Цветочные",
            notes = listOf("Жасмин", "Сливочная ваниль", "Сандал"),
            allergens = listOf("Жасмин", "Ваниль"),
            longevity = "Высокая (8-12 ч)",
            season = "Весна",
            isPremium = true,
            description = "Кремовый жасминово-ванильный аромат в подарочном оформлении.",
            imageUrl = imageGalleryPresets[0],
            imageRes = R.drawable.perfume_jasmine_cream,
            rating = 4.8,
            isNew = true
        ),
        Perfume(
            id = "p10",
            name = "Aqua Mint Breeze",
            brand = "Verbena House",
            gender = "Унисекс",
            priceKzt = 22900,
            category = "Повседневные",
            scentFamily = "Свежие",
            notes = listOf("Мята", "Лайм", "Морской аккорд"),
            allergens = listOf("Цитрусы"),
            longevity = "Лёгкая (3-4 ч)",
            season = "Лето",
            isPremium = false,
            description = "Освежающий летний аромат с прохладной мятой и цитрусовой цедрой.",
            imageUrl = imageGalleryPresets[3],
            imageRes = R.drawable.perfume_aqua_mint,
            rating = 4.5,
            isPopular = false
        ),
        Perfume(
            id = "p11",
            name = "Spiced Cardamom Gold",
            brand = "Atelier Nord",
            gender = "Мужские",
            priceKzt = 46500,
            category = "Подарок",
            scentFamily = "Восточные",
            notes = listOf("Кардамон", "Корица", "Кедр"),
            allergens = listOf("Корица"),
            longevity = "Высокая (8-12 ч)",
            season = "Зима",
            isPremium = true,
            description = "Пряно-древесный аромат с тёплым кардамоном и корицей.",
            imageUrl = imageGalleryPresets[2],
            imageRes = R.drawable.perfume_spiced_cardamom,
            rating = 4.8,
            isNew = false
        ),
        Perfume(
            id = "p12",
            name = "Caramel Pear Whisper",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 27900,
            category = "Новинки",
            scentFamily = "Фруктовые",
            notes = listOf("Груша", "Карамель", "Белый кедр"),
            allergens = emptyList(),
            longevity = "Средняя (5-7 ч)",
            season = "Осень",
            isPremium = false,
            description = "Сладковато-фруктовый аромат со спелой грушей и мягкой карамелью.",
            imageUrl = imageGalleryPresets[1],
            imageRes = R.drawable.perfume_caramel_pear,
            rating = 4.7,
            isNew = true
        )
    )

    val initialOrders = listOf(
        OrderItem(
            id = "ORD-1042",
            dateText = "04.12.2026",
            itemsSummary = "Velvet Rose & Vanilla × 1",
            totalKzt = 32900,
            status = "Оформлен"
        )
    )

    val initialReviews = mapOf(
        "p1" to listOf(
            ReviewItem("r1", "Алина К.", 5, "Мягкая ваниль и груша, красиво раскрывается зимой."),
            ReviewItem("r2", "Мадина С.", 5, "Отличная стойкость и уютный шлейф.")
        )
    )

    fun hasAllergenConflict(perfume: Perfume, allergies: Set<String>): Boolean {
        if (allergies.isEmpty()) return false
        return perfume.allergens.any { it in allergies } || perfume.notes.any { it in allergies }
    }

    fun getRecommendations(catalog: List<Perfume>, profile: UserPreferencesProfile): List<Perfume> {
        val safeCatalog = catalog.filter { !hasAllergenConflict(it, profile.allergies) }
        val pool = safeCatalog.ifEmpty { catalog }
        return pool.sortedByDescending { item ->
            var score = 0
            if (item.priceKzt <= profile.maxBudgetKzt) score += 4
            if (item.scentFamily in profile.favoriteFamilies) score += 4
            if (item.gender == profile.favoriteGender) score += 3
            else if (item.gender == "Унисекс") score += 1
            if (item.isPopular || item.isNew) score += 1
            score
        }.take(6)
    }

    fun answerAssistant(
        prompt: String,
        catalog: List<Perfume>,
        profile: UserPreferencesProfile
    ): Pair<String, List<Perfume>> {
        val text = prompt.lowercase()
        val safePool = catalog.filter { !hasAllergenConflict(it, profile.allergies) }.ifEmpty { catalog }

        val budgetMatch = Regex("""(\d[\d\s]{2,})\s*(тенге|тг|₸)?""").find(text)
        val explicitBudget = budgetMatch?.groupValues?.get(1)?.replace(" ", "")?.toIntOrNull()
        val effectiveBudget = explicitBudget ?: profile.maxBudgetKzt

        val scored = safePool.map { item ->
            var score = 0
            if (item.priceKzt <= effectiveBudget) score += 3
            if (item.scentFamily in profile.favoriteFamilies) score += 3
            if (item.gender == profile.favoriteGender) score += 2
            if (("женск" in text || "девуш" in text) && item.gender == "Женские") score += 2
            if (("мужск" in text) && item.gender == "Мужские") score += 2
            if (("унисекс" in text) && item.gender == "Унисекс") score += 2
            if (("зим" in text || "холод" in text) && item.season in listOf("Зима", "Всесезонный")) score += 2
            if (("сладк" in text) && item.scentFamily in listOf("Ванильные", "Фруктовые")) score += 2
            if (("ванил" in text) && (item.scentFamily == "Ванильные" || item.notes.any { "ванил" in it.lowercase() })) score += 2
            if (("фрукт" in text) && (item.scentFamily == "Фруктовые" || item.notes.any {
                    val n = it.lowercase()
                    "груш" in n || "персик" in n || "инжир" in n || "фрукт" in n
                })) score += 2
            if (("повседнев" in text || "каждый день" in text) && item.category == "Повседневные") score += 2
            if (("подарок" in text || "подарит" in text) && (item.category == "Подарок" || item.isPremium)) score += 2
            item to score
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .filter { it.priceKzt <= effectiveBudget }
            .take(3)

        val recommended = scored.ifEmpty {
            safePool.filter { it.priceKzt <= effectiveBudget }.take(2).ifEmpty { safePool.take(2) }
        }

        val allergyNote = if (profile.allergies.isNotEmpty()) {
            " (исключены: ${profile.allergies.joinToString()})"
        } else {
            ""
        }

        val reply = "Подобрала под ваш тест и бюджет до $effectiveBudget ₸$allergyNote:\n" +
                recommended.joinToString("\n") { "• ${it.name} (${it.brand}) — ${it.priceKzt} ₸" }
        return reply to recommended
    }
}