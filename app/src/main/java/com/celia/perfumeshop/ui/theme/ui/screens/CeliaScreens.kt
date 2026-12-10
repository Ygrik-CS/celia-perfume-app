package com.celia.perfumeshop.ui.theme.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.celia.perfumeshop.R
import com.celia.perfumeshop.data.*
import com.celia.perfumeshop.navigation.CeliaRoute
import com.celia.perfumeshop.navigation.celiaBottomNavItems
import com.celia.perfumeshop.navigation.celiaNavGraph
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.delay
import java.util.UUID

private data class AccountSessionData(
    val name: String,
    val email: String,
    val preferences: UserPreferencesProfile,
    val favoriteIds: List<String>,
    val orders: List<OrderItem>
)

@Composable
fun CeliaAppRoot() {
    val navController = rememberNavController()
    val catalog = remember { mutableStateListOf<Perfume>().apply { addAll(CeliaCatalogData.perfumes) } }

    val accountsStore = remember {
        mutableStateMapOf<String, AccountSessionData>()
    }

    var isAuthenticated by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var preferences by remember { mutableStateOf(UserPreferencesProfile()) }

    val favoriteIds = remember { mutableStateListOf<String>() }
    val cartItems = remember { mutableStateListOf<CartItem>() }
    val orders = remember { mutableStateListOf<OrderItem>() }
    val reviewsMap = remember {
        mutableStateMapOf<String, List<ReviewItem>>().apply { putAll(CeliaCatalogData.initialReviews) }
    }
    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(
                id = "welcome",
                text = "Привет! Я Celia — подскажу аромат под ваши предпочтения, аллергии и бюджет.",
                isFromUser = false,
                recommendedPerfumes = catalog.take(2)
            )
        )
    }

    val syncCurrentAccount: () -> Unit = {
        if (isAuthenticated && userEmail.isNotBlank()) {
            accountsStore[userEmail] = AccountSessionData(
                name = userName,
                email = userEmail,
                preferences = preferences,
                favoriteIds = favoriteIds.toList(),
                orders = orders.toList()
            )
        }
    }

    val toggleFavorite: (String) -> Unit = { id ->
        if (favoriteIds.contains(id)) favoriteIds.remove(id) else favoriteIds.add(id)
        syncCurrentAccount()
    }

    val addToCart: (Perfume) -> Unit = { perfume ->
        val idx = cartItems.indexOfFirst { it.perfume.id == perfume.id }
        if (idx >= 0) {
            val current = cartItems[idx]
            cartItems[idx] = current.copy(quantity = current.quantity + 1)
        } else {
            cartItems.add(CartItem(perfume, 1))
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = isAuthenticated && currentRoute in celiaBottomNavItems.map { it.route }

    Scaffold(
        containerColor = CeliaComfortBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CeliaSurfaceCard,
                    tonalElevation = 2.dp
                ) {
                    celiaBottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(CeliaRoute.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (item.route == CeliaRoute.Cart.route && cartItems.sumOf { it.quantity } > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight) {
                                                Text("${cartItems.sumOf { it.quantity }}")
                                            }
                                        }
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                } else {
                                    Icon(item.icon, contentDescription = item.label)
                                }
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 11.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CeliaPlumDark,
                                selectedTextColor = CeliaPlumDark,
                                indicatorColor = CeliaRoseDust,
                                unselectedIconColor = CeliaTextSecondary,
                                unselectedTextColor = CeliaTextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CeliaRoute.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            celiaNavGraph(
                navController = navController,
                catalog = catalog,
                getPreferences = { preferences },
                onUpdatePreferences = { updated ->
                    preferences = updated
                    syncCurrentAccount()
                    val freshRecs = CeliaCatalogData.getRecommendations(catalog, updated)
                    chatMessages.add(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = "Обновила рекомендации по тесту (бюджет до ${updated.maxBudgetKzt} ₸):",
                            isFromUser = false,
                            recommendedPerfumes = freshRecs.take(2)
                        )
                    )
                },
                favoriteIds = favoriteIds,
                cartItems = cartItems,
                orders = orders,
                reviewsMap = reviewsMap,
                chatMessages = chatMessages,
                getUserName = { userName },
                getUserEmail = { userEmail },
                onAuthSuccess = { name, email ->
                    val cleanEmail = email.trim().lowercase()
                    val existing = accountsStore[cleanEmail]
                    val resolvedName = name.trim().ifBlank {
                        existing?.name ?: cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                    }
                    isAuthenticated = true
                    userEmail = cleanEmail
                    userName = resolvedName
                    if (existing != null) {
                        preferences = existing.preferences
                        favoriteIds.clear()
                        favoriteIds.addAll(existing.favoriteIds)
                        orders.clear()
                        orders.addAll(existing.orders)
                    } else {
                        preferences = UserPreferencesProfile()
                        favoriteIds.clear()
                        orders.clear()
                        accountsStore[cleanEmail] = AccountSessionData(
                            name = resolvedName,
                            email = cleanEmail,
                            preferences = preferences,
                            favoriteIds = emptyList(),
                            orders = emptyList()
                        )
                    }
                },
                onLogout = {
                    isAuthenticated = false
                    userName = ""
                    userEmail = ""
                    preferences = UserPreferencesProfile()
                    favoriteIds.clear()
                    cartItems.clear()
                    orders.clear()
                },
                onToggleFavorite = toggleFavorite,
                onAddToCart = addToCart,
                onSendAssistantPrompt = { prompt ->
                    chatMessages.add(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = prompt,
                            isFromUser = true
                        )
                    )
                    val (reply, matched) = CeliaCatalogData.answerAssistant(
                        prompt = prompt,
                        catalog = catalog,
                        profile = preferences
                    )
                    chatMessages.add(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            text = reply,
                            isFromUser = false,
                            recommendedPerfumes = matched
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun CeliaBrandLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.celia_logo_rose),
        contentDescription = "Логотип Celia",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(16.dp))
    )
}

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1200)
        onFinish()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaPlumDark),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CeliaBrandLogo(modifier = Modifier.size(120.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Celia", fontFamily = FontFamily.Serif, fontSize = 38.sp, color = CeliaRoseLight)
            Text("PERFUME STORE", letterSpacing = 3.sp, fontSize = 12.sp, color = CeliaRoseDust)
        }
    }
}

@Composable
fun AuthScreen(onAuthSuccess: (String, String) -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaComfortBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CeliaBrandLogo(modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text("Celia", style = MaterialTheme.typography.headlineLarge)
                Text("PERFUME STORE", style = MaterialTheme.typography.bodyMedium, letterSpacing = 2.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isRegister) {
                "Создайте аккаунт, чтобы сохранять тест предпочтений, аллергии, избранное и заказы."
            } else {
                "Войдите в аккаунт или зарегистрируйтесь, чтобы продолжить."
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        if (isRegister) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorText = null
                },
                label = { Text("Имя") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorText = null
            },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorText = null
            },
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        if (errorText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorText!!, color = CeliaPlumSoft, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                val cleanEmail = email.trim()
                if (cleanEmail.isBlank() || "@" !in cleanEmail) {
                    errorText = "Введите корректный email."
                    return@Button
                }
                if (password.length < 4) {
                    errorText = "Пароль должен содержать минимум 4 символа."
                    return@Button
                }
                if (isRegister && name.isBlank()) {
                    errorText = "Укажите имя для регистрации."
                    return@Button
                }
                onAuthSuccess(name.trim(), cleanEmail)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight)
        ) {
            Text(
                text = if (isRegister) "Зарегистрироваться" else "Войти",
                color = CeliaRoseLight,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = {
                isRegister = !isRegister
                errorText = null
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = if (isRegister) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться",
                color = CeliaPlumSoft,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun PreferenceQuizScreen(
    initialProfile: UserPreferencesProfile,
    onSaveAndContinue: (UserPreferencesProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var gender by remember { mutableStateOf(initialProfile.favoriteGender) }
    val selectedFamilies = remember {
        mutableStateListOf<String>().apply { addAll(initialProfile.favoriteFamilies) }
    }
    val selectedAllergies = remember {
        mutableStateListOf<String>().apply { addAll(initialProfile.allergies) }
    }
    var budget by remember { mutableFloatStateOf(initialProfile.maxBudgetKzt.toFloat()) }

    val genders = listOf("Женские", "Мужские", "Унисекс")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaComfortBg)
            .padding(22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (idx <= step) CeliaPlumDark else CeliaRoseDust)
                    )
                }
            }

            Text("Слайд ${step + 1} из 3", style = MaterialTheme.typography.bodyMedium)

            when (step) {
                0 -> {
                    Text("Настрой и сегмент", style = MaterialTheme.typography.headlineMedium)
                    Text("Выберите пол аромата и комфортный бюджет в тенге.", style = MaterialTheme.typography.bodyMedium)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(genders) { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g },
                                label = { Text(g, maxLines = 1, softWrap = false) }
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Бюджет до: ${budget.toInt()} ₸", style = MaterialTheme.typography.titleMedium)
                            Slider(
                                value = budget,
                                onValueChange = { budget = it },
                                valueRange = 20000f..60000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CeliaPlumDark,
                                    activeTrackColor = CeliaPlumDark,
                                    inactiveTrackColor = CeliaRoseDust
                                )
                            )
                        }
                    }
                }

                1 -> {
                    Text("Любимые семейства", style = MaterialTheme.typography.headlineMedium)
                    Text("Листайте варианты влево-вправо и выберите то, что откликается.", style = MaterialTheme.typography.bodyMedium)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CeliaCatalogData.availableFamilies) { fam ->
                            val checked = fam in selectedFamilies
                            FilterChip(
                                selected = checked,
                                onClick = {
                                    if (checked) selectedFamilies.remove(fam) else selectedFamilies.add(fam)
                                },
                                label = { Text(fam, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                }

                else -> {
                    Text("Аллергии и ноты", style = MaterialTheme.typography.headlineMedium)
                    Text("Отметьте компоненты, которые не подходят — мы скроем их из рекомендаций.", style = MaterialTheme.typography.bodyMedium)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CeliaCatalogData.availableAllergens) { alg ->
                            val checked = alg in selectedAllergies
                            FilterChip(
                                selected = checked,
                                onClick = {
                                    if (checked) selectedAllergies.remove(alg) else selectedAllergies.add(alg)
                                },
                                label = { Text(alg, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Назад", color = CeliaPlumDark)
                }
            }
            Button(
                onClick = {
                    if (step < 2) {
                        step += 1
                    } else {
                        onSaveAndContinue(
                            UserPreferencesProfile(
                                favoriteGender = gender,
                                favoriteFamilies = selectedFamilies.toSet(),
                                allergies = selectedAllergies.toSet(),
                                maxBudgetKzt = budget.toInt(),
                                quizCompleted = true
                            )
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight)
            ) {
                Text(
                    text = if (step < 2) "Далее" else "Подобрать ароматы",
                    color = CeliaRoseLight,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    catalog: List<Perfume>,
    preferences: UserPreferencesProfile,
    favoriteIds: List<String>,
    cartCount: Int,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenCatalog: () -> Unit
) {
    val recommended = remember(catalog.toList(), preferences) {
        CeliaCatalogData.getRecommendations(catalog, preferences)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CeliaBrandLogo(modifier = Modifier.size(50.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Celia", style = MaterialTheme.typography.headlineMedium)
                        Text("Подобрано под ваш тест", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                IconButton(
                    onClick = onOpenCart,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CeliaRoseLight)
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight) {
                                    Text("$cartCount")
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = "Корзина", tint = CeliaPlumDark)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                border = BorderStroke(1.dp, CeliaRoseDust),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Рекомендации по вашему тесту", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "${preferences.favoriteGender} • До ${preferences.maxBudgetKzt} ₸ • Аллергенов исключено: ${preferences.allergies.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenAssistant,
                            colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Спросить Celia", color = CeliaRoseLight, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = onOpenCatalog,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CeliaPlumSoft)
                        ) {
                            Text("Каталог", color = CeliaPlumDark, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item {
            Text("Подходящие духи из ассортимента", style = MaterialTheme.typography.titleMedium)
        }

        items(recommended, key = { it.id }) { perfume ->
            PerfumeCatalogCard(
                perfume = perfume,
                hasAllergyWarning = false,
                isFavorite = favoriteIds.contains(perfume.id),
                onToggleFavorite = { onToggleFavorite(perfume.id) },
                onClick = { onOpenPerfume(perfume.id) }
            )
        }
    }
}

@Composable
fun CatalogAndFilterScreen(
    catalog: List<Perfume>,
    allergies: Set<String>,
    favoriteIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onAddPerfumeToCatalog: (Perfume) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Все") }
    var selectedFamily by remember { mutableStateOf("Все") }
    var selectedCategory by remember { mutableStateOf("Все") }
    var maxPrice by remember { mutableFloatStateOf(60000f) }
    var showFilters by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val genders = listOf("Все", "Женские", "Мужские", "Унисекс")
    val categories = listOf("Все", "Популярное", "Новинки", "Повседневные", "Подарок")
    val families = listOf("Все") + CeliaCatalogData.availableFamilies

    val filtered = catalog.filter { p ->
        val matchesQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.brand.contains(searchQuery, ignoreCase = true) ||
                p.notes.any { it.contains(searchQuery, ignoreCase = true) } ||
                p.imageUrl.contains(searchQuery, ignoreCase = true)
        val matchesGender = selectedGender == "Все" || p.gender == selectedGender
        val matchesCategory = selectedCategory == "Все" || p.category == selectedCategory
        val matchesFamily = selectedFamily == "Все" || p.scentFamily == selectedFamily
        val matchesPrice = p.priceKzt <= maxPrice.toInt()
        matchesQuery && matchesGender && matchesCategory && matchesFamily && matchesPrice
    }

    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newBrand by remember { mutableStateOf("Maison Celia") }
        var newPrice by remember { mutableStateOf("31000") }
        var newImageUrl by remember { mutableStateOf(CeliaCatalogData.imageGalleryPresets.first()) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить аромат") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(value = newBrand, onValueChange = { newBrand = it }, label = { Text("Бренд") }, singleLine = true)
                    OutlinedTextField(value = newPrice, onValueChange = { newPrice = it }, label = { Text("Цена (₸)") }, singleLine = true)
                    OutlinedTextField(value = newImageUrl, onValueChange = { newImageUrl = it }, label = { Text("Ссылка на фото") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddPerfumeToCatalog(
                                Perfume(
                                    id = "custom_${UUID.randomUUID()}",
                                    name = newName.trim(),
                                    brand = newBrand.ifBlank { "Maison Celia" },
                                    gender = "Унисекс",
                                    priceKzt = newPrice.toIntOrNull() ?: 31000,
                                    category = "Новинки",
                                    scentFamily = "Ванильные",
                                    notes = listOf("Ваниль", "Амбра"),
                                    allergens = listOf("Ваниль"),
                                    longevity = "Средняя (5-7 ч)",
                                    season = "Всесезонный",
                                    isPremium = false,
                                    description = "Аромат добавлен в каталог.",
                                    imageUrl = newImageUrl.trim(),
                                    imageRes = R.drawable.ic_perfume_bottle,
                                    rating = 4.8,
                                    isNew = true
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight)
                ) {
                    Text("Добавить", color = CeliaRoseLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Каталог (${filtered.size})", style = MaterialTheme.typography.headlineMedium)
                Row {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить товар", tint = CeliaPlumDark)
                    }
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(Icons.Outlined.FilterList, contentDescription = "Фильтр", tint = CeliaPlumDark)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск по названию, бренду, нотам или фото...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaPlumSoft) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { c ->
                    FilterChip(
                        selected = selectedCategory == c,
                        onClick = { selectedCategory = c },
                        label = { Text(c, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        if (showFilters) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Пол (листайте вправо-влево)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genders) { g ->
                                FilterChip(
                                    selected = selectedGender == g,
                                    onClick = { selectedGender = g },
                                    label = { Text(g, maxLines = 1, softWrap = false) }
                                )
                            }
                        }

                        Text("Семейство (листайте вправо-влево)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(families) { f ->
                                FilterChip(
                                    selected = selectedFamily == f,
                                    onClick = { selectedFamily = f },
                                    label = { Text(f, maxLines = 1, softWrap = false) }
                                )
                            }
                        }

                        Text(
                            text = "Бюджет до: ${maxPrice.toInt()} ₸",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = maxPrice,
                            onValueChange = { maxPrice = it },
                            valueRange = 20000f..60000f,
                            colors = SliderDefaults.colors(
                                thumbColor = CeliaPlumDark,
                                activeTrackColor = CeliaPlumDark,
                                inactiveTrackColor = CeliaRoseDust
                            )
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { perfume ->
            PerfumeCatalogCard(
                perfume = perfume,
                hasAllergyWarning = CeliaCatalogData.hasAllergenConflict(perfume, allergies),
                isFavorite = favoriteIds.contains(perfume.id),
                onToggleFavorite = { onToggleFavorite(perfume.id) },
                onClick = { onOpenPerfume(perfume.id) }
            )
        }
    }
}

@Composable
fun AssistantScreen(
    messages: List<ChatMessage>,
    onSendPrompt: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val prompts = listOf(
        "Сладкие женские духи на зиму до 35 000 тенге",
        "Какие духи подойдут для повседневного использования?",
        "Что выбрать в подарок?"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Ассистент Celia", style = MaterialTheme.typography.headlineMedium)
        Text("Учитывает ваш тест, аллергии и бюджет", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(prompts) { q ->
                SuggestionChip(
                    onClick = { onSendPrompt(q) },
                    label = { Text(q, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromUser) CeliaPlumDark else CeliaRoseLight,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isFromUser) CeliaRoseLight else CeliaPlumDark,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    if (!msg.isFromUser && msg.recommendedPerfumes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(msg.recommendedPerfumes, key = { "${msg.id}_${it.id}" }) { p ->
                                Card(
                                    modifier = Modifier
                                        .width(210.dp)
                                        .clickable { onOpenPerfume(p.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = CeliaSurfaceCard),
                                    border = BorderStroke(1.dp, CeliaRoseDust)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${p.brand} • ${p.priceKzt} ₸", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Напишите запрос...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendPrompt(inputText.trim())
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(CeliaPlumDark)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить", tint = CeliaRoseLight)
            }
        }
    }
}

@Composable
fun PerfumeDetailScreen(
    perfume: Perfume,
    hasAllergyConflict: Boolean,
    isFavorite: Boolean,
    reviews: List<ReviewItem>,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    onAddReview: (Int, String) -> Unit
) {
    var reviewText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaPlumDark)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Избранное",
                    tint = CeliaPlumDark
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = perfume.imageRes),
                            contentDescription = perfume.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(perfume.name, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            if (hasAllergyConflict) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaRoseDust),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Внимание: в составе есть компонент из ваших аллергий (${perfume.allergens.joinToString()}).",
                            color = CeliaPlumDark,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(perfume.name, style = MaterialTheme.typography.headlineMedium)
                        Text("${perfume.brand} • ${perfume.gender}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("${perfume.priceKzt} ₸", style = MaterialTheme.typography.headlineMedium, color = CeliaPlumDark)
                }
            }

            item { Text(perfume.description, style = MaterialTheme.typography.bodyLarge) }

            item {
                Text("Ноты аромата", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(perfume.notes) { note ->
                        Surface(shape = RoundedCornerShape(10.dp), color = CeliaRoseDust) {
                            Text(
                                text = note,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = CeliaPlumDark,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Стойкость: ${perfume.longevity} • Сезон: ${perfume.season}", style = MaterialTheme.typography.bodyMedium)
            }

            item { Text("Отзывы (${reviews.size})", style = MaterialTheme.typography.titleMedium) }

            items(reviews, key = { it.id }) { rev ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaSurfaceCard),
                    border = BorderStroke(1.dp, CeliaRoseDust),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rev.author, fontWeight = FontWeight.SemiBold, color = CeliaPlumDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaPlumSoft, modifier = Modifier.size(16.dp))
                            Text("${rev.rating}.0", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = { Text("Оставить отзыв") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        if (reviewText.isNotBlank()) {
                            onAddReview(5, reviewText.trim())
                            reviewText = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Опубликовать отзыв", color = CeliaPlumDark)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onAddToCart,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight)
        ) {
            Text(
                text = "Добавить в корзину • ${perfume.priceKzt} ₸",
                color = CeliaRoseLight,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun CartScreen(
    items: List<CartItem>,
    onBack: () -> Unit,
    onChangeQty: (String, Int) -> Unit,
    onCheckout: () -> Unit
) {
    val total = items.sumOf { it.perfume.priceKzt * it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaPlumDark)
            }
            Text("Корзина", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Корзина пока пуста", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.perfume.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaSurfaceCard),
                        border = BorderStroke(1.dp, CeliaRoseDust),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.perfume.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.perfume.priceKzt * item.quantity} ₸", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onChangeQty(item.perfume.id, -1) }) {
                                    Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaPlumDark)
                                }
                                Text("${item.quantity}", modifier = Modifier.padding(horizontal = 6.dp), color = CeliaPlumDark)
                                IconButton(onClick = { onChangeQty(item.perfume.id, 1) }) {
                                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaPlumDark)
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Итого: $total ₸",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Button(
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight)
            ) {
                Text("Оформить заказ", color = CeliaRoseLight, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    perfumes: List<Perfume>,
    allergies: Set<String>,
    onBackToProfile: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackToProfile) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaPlumDark)
            }
            Text("Избранное", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (perfumes.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Пока нет сохранённых ароматов.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(perfumes, key = { it.id }) { p ->
                    PerfumeCatalogCard(
                        perfume = p,
                        hasAllergyWarning = CeliaCatalogData.hasAllergenConflict(p, allergies),
                        isFavorite = true,
                        onToggleFavorite = { onToggleFavorite(p.id) },
                        onClick = { onOpenPerfume(p.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    favoritesCount: Int,
    preferences: UserPreferencesProfile,
    onOpenFavorites: () -> Unit,
    onRetakeQuiz: () -> Unit,
    orders: List<OrderItem>,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Профиль", style = MaterialTheme.typography.headlineMedium) }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
                border = BorderStroke(1.dp, CeliaRoseDust),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(userName, style = MaterialTheme.typography.titleMedium)
                    Text(userEmail, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = CeliaRoseDust)
                    Text(
                        text = "Сегмент: ${preferences.favoriteGender} • До ${preferences.maxBudgetKzt} ₸",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Семейства: ${preferences.favoriteFamilies.joinToString().ifBlank { "Не указаны" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Аллергии: ${preferences.allergies.joinToString().ifBlank { "Не указаны" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = CeliaPlumDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onOpenFavorites,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CeliaPlumSoft)
                    ) {
                        Text("Избранные товары ($favoritesCount)", color = CeliaPlumDark, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = onRetakeQuiz,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CeliaPlumDark, contentColor = CeliaRoseLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Пройти тест заново", color = CeliaRoseLight)
                    }
                }
            }
        }

        item { Text("Мои заказы", style = MaterialTheme.typography.titleMedium) }

        items(orders, key = { it.id }) { order ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaSurfaceCard),
                border = BorderStroke(1.dp, CeliaRoseDust),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${order.id} • ${order.dateText}", fontWeight = FontWeight.SemiBold)
                        Text(order.status, color = CeliaSuccessSoft, fontWeight = FontWeight.Medium)
                    }
                    Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                    Text("${order.totalKzt} ₸", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenAbout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("О приложении и авторах", color = CeliaPlumDark)
            }
            TextButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти из профиля", color = CeliaPlumSoft)
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaPlumDark)
            }
            Text("О приложении", style = MaterialTheme.typography.headlineMedium)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CeliaRoseLight),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Celia — Perfume Store", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Мобильное приложение интернет-магазина парфюмерии с тестом предпочтений и аллергий, каталогом, фильтрацией, корзиной, заказами и ассистентом Celia.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "Авторы: Измайлова Нурсулу, Исламберді Әлижан",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text("Пакет: com.celia.perfumeshop • Satbayev University", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PerfumeCatalogCard(
    perfume: Perfume,
    hasAllergyWarning: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CeliaSurfaceCard),
        border = BorderStroke(1.dp, CeliaRoseDust)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = perfume.imageRes),
                contentDescription = perfume.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = perfume.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${perfume.brand} • ${perfume.scentFamily} • ${perfume.gender}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Ноты: ${perfume.notes.take(2).joinToString()}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasAllergyWarning) {
                    Text(
                        text = "Аллерген: ${perfume.allergens.joinToString()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CeliaPlumSoft,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${perfume.priceKzt} ₸",
                    fontWeight = FontWeight.Bold,
                    color = CeliaPlumDark,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Избранное",
                    tint = CeliaPlumDark
                )
            }
        }
    }
}