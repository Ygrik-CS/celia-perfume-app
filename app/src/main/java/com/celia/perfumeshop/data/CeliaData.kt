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
    @DrawableRes val imageRes: Int = R.drawable.ic_perfume_bottle,
    val rating: Double,
    val isNew: Boolean = false,
    val isBestSeller: Boolean = false
)

data class UserPreferencesProfile(
    val favoriteGender: String = "Женские",
    val favoriteFamilies: Set<String> = setOf("Ванильные", "Цветочные"),
    val allergies: Set<String> = emptySet(),
    val maxBudgetKzt: Int = 45000,
    val intensityResult: String = "Нежный цветочный шлейф",
    val resultDescription: String = "Вам подходят сбалансированные композиции с мягкой стойкостью, прозрачными верхними нотами и комфортным дневным шлейфом.",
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

data class CategoryBannerItem(
    val title: String,
    val filterValue: String,
    @DrawableRes val imageRes: Int
)

object CeliaCatalogData {
    val availableAllergens = listOf("Ваниль", "Мускус", "Цитрусы", "Уд", "Жасмин", "Корица")
    val availableFamilies = listOf("Ванильные", "Фруктовые", "Цветочные", "Древесные", "Свежие", "Восточные")

    val menuCategories = listOf(
        CategoryBannerItem("Женская парфюмерия", "Женские", R.drawable.perfume_velvet_rose),
        CategoryBannerItem("Мужская парфюмерия", "Мужские", R.drawable.perfume_noir_oud),
        CategoryBannerItem("Унисекс коллекции", "Унисекс", R.drawable.perfume_santal_silk),
        CategoryBannerItem("Цветочные и пудровые", "Цветочные", R.drawable.perfume_peony_blush),
        CategoryBannerItem("Свежие и цитрусовые", "Свежие", R.drawable.perfume_celeste_neroli),
        CategoryBannerItem("Восточные и пряные", "Восточные", R.drawable.perfume_spiced_cardamom)
    )

    val perfumes = listOf(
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
            description = "Тёплый сладкий аромат с мягким ванильным шлейфом, спелой грушей и лепестками дамасской розы. Подходит для вечерних выходов и прохладной погоды.",
            imageRes = R.drawable.perfume_velvet_rose,
            rating = 4.9,
            isNew = true,
            isBestSeller = true
        ),
        Perfume(
            id = "p2",
            name = "Nectar Lumière",
            brand = "Celia Privé",
            gender = "Женские",
            priceKzt = 34500,
            oldPriceKzt = 41000,
            category = "Женские",
            scentFamily = "Фруктовые",
            notes = listOf("Персик", "Ваниль", "Жасмин", "Амбра"),
            allergens = listOf("Ваниль", "Жасмин"),
            longevity = "Средняя (5–7 ч)",
            season = "Зима",
            isPremium = true,
            description = "Сочный фруктово-ванильный эликсир с нежным жасмином и тёплой амбровой базой.",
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
            oldPriceKzt = 49000,
            category = "Унисекс",
            scentFamily = "Древесные",
            notes = listOf("Сандал", "Белый кедр", "Фиалка", "Кардамон"),
            allergens = emptyList(),
            longevity = "Высокая (8–12 ч)",
            season = "Всесезонный",
            isPremium = true,
            description = "Спокойный древесно-пудровый унисекс аромат без тяжёлых аллергенов, идеальный для офиса и повседневного стиля.",
            imageRes = R.drawable.perfume_santal_silk,
            rating = 4.7,
            isNew = true,
            isBestSeller = true
        ),
        Perfume(
            id = "p4",
            name = "Céleste Neroli",
            brand = "Maison Celia",
            gender = "Унисекс",
            priceKzt = 24500,
            oldPriceKzt = 28900,
            category = "Унисекс",
            scentFamily = "Свежие",
            notes = listOf("Нероли", "Бергамот", "Белый чай", "Мускус"),
            allergens = listOf("Цитрусы", "Мускус"),
            longevity = "Средняя (5–7 ч)",
            season = "Весна",
            isPremium = false,
            description = "Лёгкий цитрусово-цветочный аромат с нотами белого чая и свежего бергамота.",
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
            oldPriceKzt = 59000,
            category = "Мужские",
            scentFamily = "Восточные",
            notes = listOf("Уд", "Корица", "Табак", "Амбра"),
            allergens = listOf("Уд", "Корица"),
            longevity = "Высокая (8–12 ч)",
            season = "Зима",
            isPremium = true,
            description = "Насыщенный восточно-пряный аромат с глубоким аккордом уда и тёплой корицы.",
            imageRes = R.drawable.perfume_noir_oud,
            rating = 4.9,
            isBestSeller = true
        ),
        Perfume(
            id = "p6",
            name = "Peony Blush Veil",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 29800,
            oldPriceKzt = 34000,
            category = "Женские",
            scentFamily = "Цветочные",
            notes = listOf("Пион", "Личи", "Белый мускус"),
            allergens = listOf("Мускус"),
            longevity = "Средняя (5–7 ч)",
            season = "Весна",
            isPremium = false,
            description = "Нежный пионово-фруктовый аромат с прозрачным весенним звучанием.",
            imageRes = R.drawable.perfume_peony_blush,
            rating = 4.8,
            isBestSeller = true
        ),
        Perfume(
            id = "p7",
            name = "Fig & Amber Dew",
            brand = "Verbena House",
            gender = "Унисекс",
            priceKzt = 31500,
            category = "Унисекс",
            scentFamily = "Фруктовые",
            notes = listOf("Инжир", "Зелёный лист", "Амбра"),
            allergens = emptyList(),
            longevity = "Средняя (5–7 ч)",
            season = "Осень",
            isPremium = false,
            description = "Мягкий инжирно-древесный аромат без распространённых аллергенов.",
            imageRes = R.drawable.perfume_fig_amber,
            rating = 4.7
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
            description = "Свеже-древесный мужской аромат с чистым цитрусовым стартом.",
            imageRes = R.drawable.perfume_cedar_bergamot,
            rating = 4.6,
            isBestSeller = true
        ),
        Perfume(
            id = "p9",
            name = "Jasmine Cream Soufflé",
            brand = "Celia Privé",
            gender = "Женские",
            priceKzt = 38500,
            category = "Женские",
            scentFamily = "Цветочные",
            notes = listOf("Жасмин", "Сливочная ваниль", "Сандал"),
            allergens = listOf("Жасмин", "Ваниль"),
            longevity = "Высокая (8–12 ч)",
            season = "Весна",
            isPremium = true,
            description = "Кремовый жасминово-ванильный аромат в подарочном флаконе.",
            imageRes = R.drawable.perfume_jasmine_cream,
            rating = 4.8
        ),
        Perfume(
            id = "p10",
            name = "Aqua Mint Breeze",
            brand = "Verbena House",
            gender = "Унисекс",
            priceKzt = 22900,
            oldPriceKzt = 26500,
            category = "Унисекс",
            scentFamily = "Свежие",
            notes = listOf("Мята", "Лайм", "Морской аккорд"),
            allergens = listOf("Цитрусы"),
            longevity = "Лёгкая (3–4 ч)",
            season = "Лето",
            isPremium = false,
            description = "Освежающий летний аромат с прохладной мятой и цитрусовой цедрой.",
            imageRes = R.drawable.perfume_aqua_mint,
            rating = 4.5
        ),
        Perfume(
            id = "p11",
            name = "Spiced Cardamom Gold",
            brand = "Atelier Nord",
            gender = "Мужские",
            priceKzt = 46500,
            category = "Мужские",
            scentFamily = "Восточные",
            notes = listOf("Кардамон", "Корица", "Кедр"),
            allergens = listOf("Корица"),
            longevity = "Высокая (8–12 ч)",
            season = "Зима",
            isPremium = true,
            description = "Пряно-древесный аромат с тёплым кардамоном и корицей.",
            imageRes = R.drawable.perfume_spiced_cardamom,
            rating = 4.8
        ),
        Perfume(
            id = "p12",
            name = "Caramel Pear Whisper",
            brand = "Maison Celia",
            gender = "Женские",
            priceKzt = 27900,
            oldPriceKzt = 31900,
            category = "Женские",
            scentFamily = "Фруктовые",
            notes = listOf("Груша", "Карамель", "Белый кедр"),
            allergens = emptyList(),
            longevity = "Средняя (5–7 ч)",
            season = "Осень",
            isPremium = false,
            description = "Сладковато-фруктовый аромат со спелой грушей и мягкой карамелью.",
            imageRes = R.drawable.perfume_caramel_pear,
            rating = 4.7,
            isNew = true
        )
    )

    val initialReviews = mapOf(
        "p1" to listOf(
            ReviewItem("r1", "Irina", 5, "Очень понравился аромат: мягкая ваниль и роза держатся весь день без тяжести."),
            ReviewItem("r2", "Theodosius", 5, "Брал в подарок, шлейф красивый и деликатный, упаковка на высоте.")
        ),
        "p3" to listOf(
            ReviewItem("r3", "Алина", 5, "Идеальный спокойный аромат на каждый день, совсем не душит.")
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
            if (item.isBestSeller || item.isNew) score += 1
            score
        }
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
            if (("женск" in text || "девуш" in text) && item.gender == "Женские") score += 3
            if (("мужск" in text) && item.gender == "Мужские") score += 3
            if (("унисекс" in text) && item.gender == "Унисекс") score += 3
            if (("зим" in text || "холод" in text) && item.season in listOf("Зима", "Всесезонный")) score += 2
            if (("лет" in text || "свеж" in text) && item.scentFamily == "Свежие") score += 2
            if (("сладк" in text || "ванил" in text) && item.scentFamily in listOf("Ванильные", "Фруктовые")) score += 2
            if (("подарок" in text || "подарит" in text) && (item.isPremium || item.isBestSeller)) score += 2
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
            " (исключены аллергены: ${profile.allergies.joinToString()})"
        } else {
            ""
        }

        val reply = "Подобрала ароматы по вашему профилю и бюджету до $effectiveBudget ТГ$allergyNote:\n" +
                recommended.joinToString("\n") { "• ${it.name} (${it.brand}) — ${it.priceKzt} ТГ" }
        return reply to recommended
    }
}