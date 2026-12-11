package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.R
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    catalog: List<Perfume>,
    isCatalogLoading: Boolean = false,
    catalogError: String? = null,
    onRetryCatalog: () -> Unit = {},
    allergies: Set<String>,
    favoriteIds: List<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenDiscounts: () -> Unit,
    onOpenBestSellers: () -> Unit,
    onOpenCatalog: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryCircle by remember { mutableStateOf<String?>(null) }
    var selectedNeed by remember { mutableStateOf<String?>(null) }

    val filteredCatalog = remember(catalog.toList(), allergies, searchQuery, selectedCategoryCircle, selectedNeed) {
        catalog.filter { item ->
            val safe = item.isActive && !CeliaCatalogData.hasAllergenConflict(item, allergies)
            val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.brand.contains(searchQuery, ignoreCase = true) ||
                item.notes.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesCat = selectedCategoryCircle == null ||
                item.gender == selectedCategoryCircle ||
                item.scentFamily == selectedCategoryCircle
            val matchesNeed = when (selectedNeed) {
                "everyday" -> item.intensity == "Лёгкая" || item.intensity == "Средняя" ||
                    item.characterTags.any { it.contains("офис", true) || it.contains("повседнев", true) }
                "gift" -> item.isBestSeller || item.isPremium ||
                    item.characterTags.any { it.contains("подарок", true) }
                "evening" -> item.intensity == "Насыщенная" || item.season == "Зима" ||
                    item.characterTags.any { it.contains("вечер", true) || it.contains("статус", true) }
                "fresh" -> item.scentFamily == "Свежие" || item.scentFamily == "Цветочные"
                else -> true
            }
            safe && matchesSearch && matchesCat && matchesNeed
        }
    }

    val newProducts = remember(filteredCatalog) {
        filteredCatalog.filter { it.isNew }.ifEmpty { filteredCatalog }.take(4)
    }
    val bestSellers = remember(filteredCatalog) {
        filteredCatalog.filter { it.isBestSeller }.ifEmpty { filteredCatalog.drop(4) }.take(6)
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CeliaBackgroundWhite),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(CeliaHeaderGradient)
                ) {
                    CeliaWaveCanvas(modifier = Modifier.matchParentSize())
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Celia",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onOpenFavorites,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.25f))
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = s.favoritesTitle, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(s.searchPlaceholder, color = CeliaTextSecondary, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                            trailingIcon = {
                                IconButton(onClick = onOpenAssistant) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "Celia AI", tint = CeliaLavenderMain)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = CeliaBackgroundWhite,
                                focusedContainerColor = CeliaBackgroundWhite,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = CeliaVioletDeep
                            )
                        )
                    }
                }
            }

            if (catalogError != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaOldPriceRed.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.syncErrorFormat.format(catalogError),
                                color = CeliaOldPriceRed,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = onRetryCatalog) {
                                Text(s.retryBtn, color = CeliaVioletDeep, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Главный заметный вход: «Подобрать аромат»
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenAssistant() }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CeliaHeaderGradient)
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.pickFragranceHeroTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = s.pickFragranceHeroSub,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = s.pickFragranceCta,
                                    color = CeliaVioletDeep,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Компактная полоса быстрых переходов в фирменном стиле Celia
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CeliaQuickPill(
                        label = s.homeQuickDiscounts,
                        onClick = onOpenDiscounts
                    )
                    CeliaQuickPill(
                        label = s.homeQuickBestsellers,
                        onClick = onOpenBestSellers
                    )
                    CeliaQuickPill(
                        label = s.homeQuickCatalogFormat.format(catalog.count { it.isActive }),
                        onClick = onOpenCatalog
                    )
                }
            }

            // Подборки по случаю / потребности
            item {
                val needItems = listOf(
                    null to s.needAll,
                    "everyday" to s.needEveryday,
                    "gift" to s.needGift,
                    "evening" to s.needEvening,
                    "fresh" to s.needFresh
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(s.collectionsByNeedTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaTextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        needItems.forEach { (key, label) ->
                            CeliaSelectPill(
                                label = label,
                                selected = selectedNeed == key,
                                onClick = { selectedNeed = if (selectedNeed == key) null else key }
                            )
                        }
                    }
                }
            }

            // Компактные фильтры по категориям
            item {
                val circleCategories = listOf(
                    s.catWomen to "Женские",
                    s.catMen to "Мужские",
                    s.catUnisex to "Унисекс",
                    s.catFloral to "Цветочные",
                    s.catFresh to "Свежие"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    circleCategories.forEach { (label, filterVal) ->
                        val active = selectedCategoryCircle == filterVal
                        CeliaSelectPill(
                            label = label,
                            selected = active,
                            onClick = { selectedCategoryCircle = if (active) null else filterVal }
                        )
                    }
                }
            }

            if (isCatalogLoading) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        PerfumeGridSkeleton(rows = 2)
                    }
                }
            } else if (filteredCatalog.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(s.emptySearchTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaTextPrimary)
                            Text(s.emptySearchSub, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 17.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedCategoryCircle = null
                                        selectedNeed = null
                                    }
                                ) {
                                    Text(s.resetFiltersBtn, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = onOpenAssistant,
                                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                                ) {
                                    Text(s.askAiInsteadBtn, fontSize = 12.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            } else if (searchQuery.isNotBlank() || selectedNeed != null || selectedCategoryCircle != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "${s.foundCount} ${filteredCatalog.size}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CeliaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PerfumeGridRows(
                            items = filteredCatalog,
                            favoriteIds = favoriteIds,
                            onToggleFavorite = onToggleFavorite,
                            onOpenPerfume = onOpenPerfume
                        )
                    }
                }
            } else {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(s.newTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaTextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        PerfumeGridRows(
                            items = newProducts,
                            favoriteIds = favoriteIds,
                            onToggleFavorite = onToggleFavorite,
                            onOpenPerfume = onOpenPerfume
                        )
                    }
                }
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(s.bestSellersTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaTextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        PerfumeGridRows(
                            items = bestSellers,
                            favoriteIds = favoriteIds,
                            onToggleFavorite = onToggleFavorite,
                            onOpenPerfume = onOpenPerfume
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PerfumeGridRows(
    items: List<Perfume>,
    favoriteIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    val cols = adaptiveGridColumns()
    val rows = items.chunked(cols)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { perfume ->
                    PerfumeGridCard(
                        perfume = perfume,
                        isFavorite = favoriteIds.contains(perfume.id),
                        onToggleFavorite = { onToggleFavorite(perfume.id) },
                        onClick = { onOpenPerfume(perfume.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                val emptySlots = cols - rowItems.size
                repeat(emptySlots) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PerfumeGridCard(
    perfume: Perfume,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    Column(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CeliaCardGray)
        ) {
            PerfumeImage(
                perfume = perfume,
                modifier = Modifier.fillMaxSize()
            )
            if (perfume.stock <= 0) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = s.outOfStock,
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(44.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) s.a11yRemoveFromFavorites else s.a11yAddToFavorites,
                    tint = if (isFavorite) CeliaVioletDeep else CeliaLavenderMain,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = perfume.brand,
            fontSize = 11.sp,
            color = CeliaTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = perfume.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = CeliaTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = perfume.priceKzt.let { "$it $cur" },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CeliaTextPrimary
            )
            if (perfume.oldPriceKzt != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${perfume.oldPriceKzt}",
                    fontSize = 11.sp,
                    color = CeliaOldPriceRed,
                    textDecoration = TextDecoration.LineThrough
                )
            }
        }
    }
}

@Composable
private fun CeliaQuickPill(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = CeliaLavenderLight.copy(alpha = 0.34f),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = CeliaIndigoText,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun CeliaSelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) CeliaVioletDeep else CeliaCardGray,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else CeliaTextPrimary,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}
