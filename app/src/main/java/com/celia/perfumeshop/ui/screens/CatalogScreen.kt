package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogAndFilterScreen(
    catalog: List<Perfume>,
    isCatalogLoading: Boolean = false,
    catalogError: String? = null,
    onRetryCatalog: () -> Unit = {},
    onOpenAssistant: () -> Unit = {},
    allergies: Set<String>,
    favoriteIds: List<String>,
    isAdmin: Boolean,
    initialSection: String?,
    onConsumeInitialSection: () -> Unit,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var selectedSection by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var maxBudget by remember { mutableFloatStateOf(65000f) }
    var hideAllergens by remember { mutableStateOf(allergies.isNotEmpty()) }

    val searchFocusRequester = remember { FocusRequester() }
    var wasResultsMode by remember { mutableStateOf(false) }

    LaunchedEffect(initialSection) {
        if (initialSection != null) {
            selectedSection = initialSection
            searchQuery = ""
            onConsumeInitialSection()
        }
    }

    val isSearching = searchQuery.isNotBlank()
    val isResultsMode = selectedSection != null || isSearching

    // Если поле поиска по какой-то причине пересоздалось при переходе в режим
    // результатов — возвращаем фокус, чтобы ввод продолжался без обрыва.
    LaunchedEffect(isResultsMode) {
        if (isResultsMode && !wasResultsMode && searchQuery.isNotBlank()) {
            searchFocusRequester.requestFocus()
        }
        wasResultsMode = isResultsMode
    }

    val filteredProducts = catalog.filter { item ->
        // Пока введён запрос — ищем по всему каталогу, а не только в выбранном разделе.
        val matchesSection = isSearching || when (selectedSection) {
            null, "Все ароматы" -> true
            "Акции и скидки" -> item.oldPriceKzt != null
            "Хиты продаж" -> item.isBestSeller
            "Новинки" -> item.isNew
            else -> item.gender == selectedSection || item.scentFamily == selectedSection
        }
        val matchesQuery = !isSearching ||
            item.name.contains(searchQuery, ignoreCase = true) ||
            item.brand.contains(searchQuery, ignoreCase = true) ||
            item.notes.any { it.contains(searchQuery, ignoreCase = true) } ||
            item.characterTags.any { it.contains(searchQuery, ignoreCase = true) }
        val matchesPrice = item.priceKzt <= maxBudget.toInt()
        val matchesAllergy = !hideAllergens || !CeliaCatalogData.hasAllergenConflict(item, allergies)
        matchesSection && matchesQuery && matchesPrice && matchesAllergy && item.isActive
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .imePadding()
    ) {
        // Поисковая строка живёт в постоянном заголовке, поэтому не теряет фокус при вводе.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CeliaHeaderGradient)
        ) {
            CeliaWaveCanvas(modifier = Modifier.matchParentSize())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Слот фиксированной ширины: поле поиска не пересоздаётся при смене режима.
                Box(
                    modifier = Modifier
                        .width(if (isResultsMode) 44.dp else 0.dp)
                        .height(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isResultsMode) {
                        IconButton(
                            onClick = {
                                if (isSearching) searchQuery = ""
                                else selectedSection = null
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.backBtn,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(if (isResultsMode) 8.dp else 0.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(s.catalogSearchPlaceholder, color = CeliaTextSecondary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.closeBtn,
                                    tint = CeliaTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .focusRequester(searchFocusRequester),
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = CeliaBackgroundWhite,
                        focusedContainerColor = CeliaBackgroundWhite,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = CeliaVioletDeep
                    )
                )

                if (isAdmin && !isResultsMode) {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = s.adminPanelTitle, tint = Color.White)
                    }
                }
            }
        }

        if (isResultsMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isSearching) s.searchResultsTitle else localizeCatalogSection(selectedSection, lang),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = CeliaTextPrimary
                    )
                    Text(
                        text = "${s.foundCount} ${filteredProducts.size}",
                        fontSize = 12.sp,
                        color = CeliaTextSecondary
                    )
                }
                IconButton(onClick = { showFilters = !showFilters }) {
                    Icon(Icons.Outlined.Tune, contentDescription = s.a11yFilters, tint = CeliaTextSecondary)
                }
            }

            if (showFilters) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${s.budgetUpTo} ${maxBudget.toInt()} $cur", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Slider(
                            value = maxBudget,
                            onValueChange = { maxBudget = it },
                            valueRange = 20000f..65000f,
                            colors = SliderDefaults.colors(
                                thumbColor = CeliaVioletDeep,
                                activeTrackColor = CeliaVioletDeep
                            )
                        )
                        if (allergies.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = hideAllergens,
                                    onCheckedChange = { hideAllergens = it },
                                    colors = CheckboxDefaults.colors(checkedColor = CeliaVioletDeep)
                                )
                                Text(
                                    "${s.hideMyAllergens} (${allergies.joinToString { localizeAllergen(it, lang) }})",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (!isResultsMode) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CeliaLavenderLight.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSection = "Все ароматы" }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${s.showAllCatalog} (${catalog.count { it.isActive }})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = CeliaIndigoText
                                )
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CeliaVioletDeep)
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedSection = "Акции и скидки" }
                            ) {
                                Text(
                                    text = s.discountsSection,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = CeliaVioletDeep,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedSection = "Хиты продаж" }
                            ) {
                                Text(
                                    text = s.bestSellersSection,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = CeliaVioletDeep,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                    items(CeliaCatalogData.menuCategories) { cat ->
                        val catTitle = localizeMenuCategory(cat.filterValue, lang)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(74.dp)
                                .clickable { selectedSection = cat.filterValue }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = cat.imageRes),
                                    contentDescription = catTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(96.dp)
                                        .fillMaxHeight()
                                )
                                Text(
                                    text = catTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CeliaTextPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            } else if (isCatalogLoading) {
                PerfumeGridSkeleton(rows = 3, modifier = Modifier.padding(16.dp))
            } else if (catalogError != null && filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Card(colors = CardDefaults.cardColors(containerColor = CeliaOldPriceRed.copy(alpha = 0.1f))) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(catalogError.orEmpty(), color = CeliaOldPriceRed, fontSize = 13.sp)
                            Button(onClick = onRetryCatalog, colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)) {
                                Text(s.retryBtn, color = Color.White)
                            }
                        }
                    }
                }
            } else if (filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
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
                                        maxBudget = 65000f
                                        hideAllergens = false
                                        selectedSection = "Все ароматы"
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
            } else {
                val cols = adaptiveGridColumns()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.id }) { perfume ->
                        PerfumeGridCard(
                            perfume = perfume,
                            isFavorite = favoriteIds.contains(perfume.id),
                            onToggleFavorite = { onToggleFavorite(perfume.id) },
                            onClick = { onOpenPerfume(perfume.id) }
                        )
                    }
                }
            }
        }
    }
}
