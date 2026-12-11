package com.celia.perfumeshop.data.remote

import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.AppLanguage

object OfflinePerfumeMatcher {

    private val canonicalAllergenSynonyms: Map<String, Set<String>> = mapOf(
        "ваниль" to setOf("ваниль", "ванильный", "сливочная ваниль", "vanilla", "creamy vanilla"),
        "мускус" to setOf("мускус", "белый мускус", "мускусный", "musk", "white musk"),
        "цитрусы" to setOf(
            "цитрус", "цитрусы", "цитрусовый", "цитрусовые",
            "бергамот", "лайм", "лимон", "мандарин", "нероли",
            "citrus", "bergamot", "lime", "lemon", "mandarin", "neroli"
        ),
        "уд" to setOf("уд", "уда", "удовый", "oud"),
        "жасмин" to setOf("жасмин", "жасминовый", "jasmine"),
        "корица" to setOf("корица", "коричный", "даршын", "cinnamon")
    )

    private val giftTargetPattern = Regex(
        """(?i)(?:^|[^\p{L}])(брат\p{L}*|парн\p{L}*|муж\p{L}*|пап\p{L}*|отц\p{L}*|сыну|сын\p{L}*|дяд\p{L}*|сестр\p{L}*|мам\p{L}*|девуш\p{L}*|жен\p{L}*|подруг\p{L}*|друг\p{L}*|коллег\p{L}*|доч\p{L}*|тёт\p{L}*|подар\p{L}*|gift|brother|sister|mom|mother|dad|father|boyfriend|girlfriend|husband|wife|colleague|сыйлық|аға\p{L}*|әпке\p{L}*|іні\p{L}*|ана\p{L}*|әке\p{L}*)(?:$|[^\p{L}])"""
    )

    private val maleTargetPattern = Regex(
        """(?i)(?:^|[^\p{L}])(брат\p{L}*|парн\p{L}*|мужчин\p{L}*|мужск\p{L}*|пап\p{L}*|отц\p{L}*|сыну|дяд\p{L}*|for\s+him|for\s+men|men'?s|brother|boyfriend|husband|dad|father|ерлер\p{L}*|аға\p{L}*|іні\p{L}*)(?:$|[^\p{L}])"""
    )

    private val femaleTargetPattern = Regex(
        """(?i)(?:^|[^\p{L}])(сестр\p{L}*|мам\p{L}*|девуш\p{L}*|женщин\p{L}*|женск\p{L}*|подруг\p{L}*|доч\p{L}*|тёт\p{L}*|for\s+her|for\s+women|women'?s|sister|girlfriend|wife|mom|mother|әйелдер\p{L}*|әпке\p{L}*|ана\p{L}*)(?:$|[^\p{L}])"""
    )

    private val translitMarkers = listOf(
        "duxi", "dukhi", "duchi", "parfyum", "aromat", "zapax", "zapah",
        "podberi", "podarok", "bratu", "sestre", "devushk", "parnyu",
        "citrus", "svezh", "sladk", "muzhsk", "zhensk", "byudzhet",
        "alerg", "allerg"
    )

    fun isGiftQuery(prompt: String): Boolean {
        val normalized = normalizePrompt(prompt)
        return giftTargetPattern.containsMatchIn(normalized)
    }

    fun filterSafeForPrompt(
        items: List<Perfume>,
        prompt: String,
        userAllergies: Set<String>
    ): List<Perfume> {
        val normalizedPrompt = normalizePrompt(prompt)
        val isGift = isGiftQuery(normalizedPrompt)
        val excludedAllergens = collectExcludedAllergens(normalizedPrompt, userAllergies, isGift)
        return items.filter { perfume ->
            perfume.isActive &&
                perfume.stock > 0 &&
                !hasAllergenOverlap(perfume, excludedAllergens)
        }
    }

    fun match(
        prompt: String,
        availableCatalog: List<Perfume>,
        userAllergies: Set<String>,
        appLanguage: AppLanguage
    ): AiSommelierResult {
        val inStockCatalog = availableCatalog.filter { it.isActive && it.stock > 0 }
        if (inStockCatalog.isEmpty()) {
            return emptyCatalogResult(appLanguage)
        }

        val normalizedPrompt = normalizePrompt(prompt)
        val isGift = isGiftQuery(normalizedPrompt)
        val excludedAllergens = collectExcludedAllergens(normalizedPrompt, userAllergies, isGift)

        val safePool = inStockCatalog.filter { !hasAllergenOverlap(it, excludedAllergens) }
        if (safePool.isEmpty()) {
            return noSafeAllergenResult(appLanguage)
        }

        val explicitBudget = extractBudget(normalizedPrompt)
        val budgetPool = if (explicitBudget != null) {
            safePool.filter { it.priceKzt <= explicitBudget }
        } else {
            safePool
        }

        if (explicitBudget != null && budgetPool.isEmpty()) {
            return noBudgetMatchResult(explicitBudget, appLanguage)
        }

        val wantsMale = maleTargetPattern.containsMatchIn(normalizedPrompt) &&
            !femaleTargetPattern.containsMatchIn(normalizedPrompt)
        val wantsFemale = femaleTargetPattern.containsMatchIn(normalizedPrompt) &&
            !maleTargetPattern.containsMatchIn(normalizedPrompt)

        val genderPool = when {
            wantsMale -> budgetPool.filter { it.gender == "Мужские" || it.gender == "Унисекс" }
            wantsFemale -> budgetPool.filter { it.gender == "Женские" || it.gender == "Унисекс" }
            else -> budgetPool
        }

        if (genderPool.isEmpty()) {
            return noMatchingCriteriaResult(appLanguage)
        }

        val queryTokens = normalizedPrompt
            .replace(Regex("""[^\p{L}0-9\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 3 }

        val scored = genderPool.map { item ->
            var score = 0
            if (wantsMale && item.gender == "Мужские") score += 6
            else if (wantsMale && item.gender == "Унисекс") score += 2
            else if (wantsFemale && item.gender == "Женские") score += 6
            else if (wantsFemale && item.gender == "Унисекс") score += 2

            if (item.isBestSeller) score += 1

            val searchable = buildSearchableText(item)
            for (token in queryTokens) {
                val root = if (token.length >= 5) token.take(5) else token
                if (containsWholeOrPrefix(searchable, root)) {
                    score += 4
                }
            }
            item to score
        }.sortedWith(
            compareByDescending<Pair<Perfume, Int>> { it.second }
                .thenBy { it.first.priceKzt }
        )

        val hasSpecificKeywords = queryTokens.any { it.length >= 4 } && explicitBudget == null && !wantsMale && !wantsFemale
        val bestScore = scored.firstOrNull()?.second ?: 0
        val picked = if (hasSpecificKeywords && bestScore <= 1) {
            emptyList()
        } else {
            scored.take(3).map { it.first }
        }

        if (picked.isEmpty()) {
            return noMatchingCriteriaResult(appLanguage)
        }

        val header = when (appLanguage) {
            AppLanguage.KZ -> "Сервер уақытша қолжетімсіз. Каталог деректері бойынша сәйкес хош иістер:"
            AppLanguage.EN -> "Server is temporarily unavailable. Matching fragrances based on catalog data:"
            AppLanguage.RU -> "Сервер временно недоступен. Подборка по данным каталога:"
        }
        val cur = if (appLanguage == AppLanguage.EN) "KZT" else "ТГ"
        val body = picked.joinToString("\n\n") { p ->
            "• ${p.name} (${p.brand}) — ${p.priceKzt} $cur"
        }

        return AiSommelierResult(
            reply = "$header\n\n$body",
            recommendedPerfumes = picked,
            followUpSuggestions = defaultSuggestions(appLanguage)
        )
    }

    private fun normalizePrompt(prompt: String): String {
        val lower = prompt.trim().lowercase()
        val hasLatin = Regex("[a-z]").containsMatchIn(lower)
        val hasCyrillic = Regex("[а-яёәіңғүұқөһ]").containsMatchIn(lower)
        val looksLikeRussianTranslit = hasLatin && !hasCyrillic &&
            translitMarkers.any { marker -> lower.contains(marker) }
        return if (looksLikeRussianTranslit) {
            "$lower ${translitToCyrillic(lower)}"
        } else {
            lower
        }
    }

    private fun normalizeToken(value: String): String =
        value.trim().lowercase().replace(Regex("""\s+"""), " ")

    private fun collectExcludedAllergens(
        normalizedPrompt: String,
        userAllergies: Set<String>,
        isGift: Boolean
    ): Set<String> {
        val result = mutableSetOf<String>()
        if (!isGift) {
            userAllergies.forEach { raw ->
                val norm = normalizeToken(raw)
                if (norm.isNotEmpty()) result.add(norm)
            }
        }

        val exclusionClausePattern = Regex(
            """(?:без|не\s+содержа\p{L}*|исключ\p{L}*|аллерг\p{L}*|without|no|avoid|allergic\s+to)\s+([^.,;!?\n]{1,60})"""
        )
        val clauses = exclusionClausePattern.findAll(normalizedPrompt)
            .map { it.groupValues[1] }
            .toList()

        for (clause in clauses) {
            for ((canonical, synonyms) in canonicalAllergenSynonyms) {
                val matched = synonyms.any { syn ->
                    Regex("""(?i)(?:^|[^\p{L}])${Regex.escape(syn)}(?:\p{L}{0,3})(?:$|[^\p{L}])""")
                        .containsMatchIn(clause)
                }
                if (matched) {
                    result.add(canonical)
                }
            }
        }

        return result
    }

    private fun hasAllergenOverlap(perfume: Perfume, excludedAllergens: Set<String>): Boolean {
        if (excludedAllergens.isEmpty()) return false

        val perfumeTokens = (perfume.allergens + perfume.notes)
            .map { normalizeToken(it) }
            .filter { it.isNotEmpty() }

        for (excluded in excludedAllergens) {
            val synonyms = canonicalAllergenSynonyms[excluded]
                ?: canonicalAllergenSynonyms.entries
                    .firstOrNull { (_, vals) -> excluded in vals }
                    ?.value
                ?: setOf(excluded)

            val matchesProduct = perfumeTokens.any { token ->
                if (token == excluded || token in synonyms) {
                    true
                } else {
                    synonyms.any { syn ->
                        Regex("""(?i)(?:^|[^\p{L}])${Regex.escape(syn)}(?:$|[^\p{L}])""")
                            .containsMatchIn(token)
                    }
                }
            }
            if (matchesProduct) return true
        }
        return false
    }

    private fun extractBudget(normalizedPrompt: String): Int? {
        val kRegex = Regex("""(?i)(?:^|[^\p{L}0-9])(\d{1,3})\s*[kк](?:$|[^\p{L}0-9])""")
        val kMatch = kRegex.find(normalizedPrompt)?.groupValues?.get(1)?.toIntOrNull()
        if (kMatch != null && kMatch in 5..500) {
            return kMatch * 1000
        }
        val currencyRegex = Regex("""(\d[\d\s]{2,7})\s*(?:тенге|тг|₸|kzt)\b""")
        val prepRegex = Regex("""(?:до|under|budget|до\s+суммы|дейін)\s+(\d[\d\s]{2,7})\b""")
        val rawNum = currencyRegex.find(normalizedPrompt)?.groupValues?.get(1)
            ?: prepRegex.find(normalizedPrompt)?.groupValues?.get(1)
            ?: return null
        return rawNum.replace(Regex("""\s+"""), "").toIntOrNull()?.takeIf { it > 0 }
    }

    private fun buildSearchableText(item: Perfume): String {
        return (
            listOf(
                item.name,
                item.brand,
                item.scentFamily,
                item.description,
                item.descriptionKz.orEmpty(),
                item.descriptionEn.orEmpty(),
                item.season,
                item.intensity
            ) + item.notes + item.characterTags
            ).joinToString(" ").lowercase()
    }

    private fun containsWholeOrPrefix(haystack: String, prefix: String): Boolean {
        if (prefix.length < 3) return false
        return Regex("""(?i)(?:^|[^\p{L}])${Regex.escape(prefix)}\p{L}*""")
            .containsMatchIn(haystack)
    }

    private fun translitToCyrillic(input: String): String {
        var s = input
        val multi = listOf(
            "shch" to "щ", "sch" to "щ", "ch" to "ч", "sh" to "ш",
            "zh" to "ж", "yu" to "ю", "ju" to "ю", "ya" to "я", "ja" to "я",
            "yo" to "ё", "ts" to "ц", "kh" to "х"
        )
        for ((lat, cyr) in multi) s = s.replace(lat, cyr)
        val single = mapOf(
            'a' to 'а', 'b' to 'б', 'v' to 'в', 'w' to 'в', 'g' to 'г',
            'd' to 'д', 'e' to 'е', 'z' to 'з', 'i' to 'и', 'y' to 'й',
            'j' to 'й', 'k' to 'к', 'l' to 'л', 'm' to 'м', 'n' to 'н',
            'o' to 'о', 'p' to 'п', 'r' to 'р', 's' to 'с', 't' to 'т',
            'u' to 'у', 'f' to 'ф', 'h' to 'х', 'x' to 'х', 'c' to 'ц',
            'q' to 'к'
        )
        return buildString(s.length) {
            for (ch in s) append(single[ch] ?: ch)
        }
    }

    private fun emptyCatalogResult(lang: AppLanguage) = AiSommelierResult(
        reply = when (lang) {
            AppLanguage.KZ -> "Қазір қоймада қолжетімді хош иістер жоқ."
            AppLanguage.EN -> "There are currently no fragrances in stock."
            AppLanguage.RU -> "Подходящих ароматов в наличии сейчас нет."
        },
        recommendedPerfumes = emptyList(),
        followUpSuggestions = emptyList()
    )

    private fun noSafeAllergenResult(lang: AppLanguage) = AiSommelierResult(
        reply = when (lang) {
            AppLanguage.KZ -> "Каталог деректері бойынша көрсетілген аллерген шектеулеріне сай келетін хош иіс табылмады."
            AppLanguage.EN -> "Based on catalog data, no in-stock fragrances match your allergen restrictions."
            AppLanguage.RU -> "По данным каталога среди товаров в наличии не нашлось ароматов без указанных аллергенов."
        },
        recommendedPerfumes = emptyList(),
        followUpSuggestions = defaultSuggestions(lang)
    )

    private fun noBudgetMatchResult(budget: Int, lang: AppLanguage) = AiSommelierResult(
        reply = when (lang) {
            AppLanguage.KZ -> "Каталогта $budget ТГ дейінгі сәйкес хош иіс табылмады."
            AppLanguage.EN -> "No matching in-stock fragrances were found under $budget KZT."
            AppLanguage.RU -> "В каталоге не найдено подходящих ароматов в наличии в рамках бюджета $budget ТГ."
        },
        recommendedPerfumes = emptyList(),
        followUpSuggestions = defaultSuggestions(lang)
    )

    private fun noMatchingCriteriaResult(lang: AppLanguage) = AiSommelierResult(
        reply = when (lang) {
            AppLanguage.KZ -> "Сұранысыңыз бойынша сәйкес хош иістер табылмады. Басқа ноталарды немесе бюджетті жазып көріңіз."
            AppLanguage.EN -> "No matching in-stock fragrances were found for this request. Try specifying different notes or budget."
            AppLanguage.RU -> "Подходящих вариантов по вашему запросу сейчас нет. Попробуйте уточнить желаемые ноты или бюджет."
        },
        recommendedPerfumes = emptyList(),
        followUpSuggestions = defaultSuggestions(lang)
    )

    private fun defaultSuggestions(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.KZ -> listOf("45 000 ТГ дейін", "Балғын хош иіс", "Кешкі парфюм")
        AppLanguage.EN -> listOf("Under 45,000 KZT", "Fresh everyday scent", "Evening fragrance")
        AppLanguage.RU -> listOf("Варианты до 45 000 ТГ", "Что-то более свежее", "Для вечернего выхода")
    }
}
