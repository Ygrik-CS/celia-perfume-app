package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
    val accountsStore = remember { mutableStateMapOf<String, AccountSessionData>() }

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
                text = "Привет! Я Celia AI — помогу подобрать парфюм под ваш тест, сезон, аллергены и бюджет.",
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
        containerColor = CeliaBackgroundWhite,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CeliaLavenderMain,
                    tonalElevation = 0.dp
                ) {
                    celiaBottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (item.route == CeliaRoute.Home.route) {
                                    navController.navigate(CeliaRoute.Home.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.navigate(item.route) {
                                        popUpTo(CeliaRoute.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (item.route == CeliaRoute.Cart.route && cartItems.sumOf { it.quantity } > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = CeliaVioletDeep,
                                                contentColor = Color.White
                                            ) {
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
                                selectedIconColor = CeliaVioletDeep,
                                selectedTextColor = CeliaIndigoText,
                                indicatorColor = Color.White.copy(alpha = 0.45f),
                                unselectedIconColor = Color.White,
                                unselectedTextColor = Color.White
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
                            text = "Обновила персональную подборку после теста (${updated.intensityResult}, до ${updated.maxBudgetKzt} ТГ):",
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
fun CeliaWaveCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 4.dp.toPx()
        val waveColor = Color.White.copy(alpha = 0.28f)
        for (i in -2..7) {
            val offsetX = w * 0.17f * i
            val path = Path().apply {
                moveTo(offsetX - w * 0.15f, h)
                cubicTo(
                    offsetX + w * 0.05f, h * 0.65f,
                    offsetX + w * 0.02f, h * 0.35f,
                    offsetX + w * 0.32f, 0f
                )
            }
            drawPath(path = path, color = waveColor, style = Stroke(width = strokeWidth))
        }
    }
}

@Composable
fun CeliaBrandLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.celia_logo_rose),
        contentDescription = "Логотип Celia",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
    )
}

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    var showBrand by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(450)
        showBrand = true
        delay(1200)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaSplashGradient),
        contentAlignment = Alignment.Center
    ) {
        CeliaWaveCanvas(modifier = Modifier.fillMaxSize())
        if (showBrand) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CeliaBrandLogo(modifier = Modifier.size(108.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Celia",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = CeliaIndigoText
                )
            }
        }
    }
}

@Composable
fun AuthScreen(onAuthSuccess: (String, String) -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var restoreInfo by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        CeliaBrandLogo(modifier = Modifier.size(84.dp))
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isRegister) "Sign up" else "Log in",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = CeliaIndigoText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Your name :", fontSize = 12.sp, color = CeliaTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                singleLine = true,
                isError = nameError != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaLavenderMain,
                    errorBorderColor = CeliaOldPriceRed
                )
            )
            if (nameError != null) {
                Text(
                    text = nameError!!,
                    color = CeliaOldPriceRed,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (isRegister) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Your email :", fontSize = 12.sp, color = CeliaTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    singleLine = true,
                    isError = emailError != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = CeliaCardGray,
                        focusedContainerColor = CeliaCardGray,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = CeliaLavenderMain,
                        errorBorderColor = CeliaOldPriceRed
                    )
                )
                if (emailError != null) {
                    Text(
                        text = emailError!!,
                        color = CeliaOldPriceRed,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Your password :", fontSize = 12.sp, color = CeliaTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                },
                singleLine = true,
                isError = passwordError != null,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = CeliaLavenderMain
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaLavenderMain,
                    errorBorderColor = CeliaOldPriceRed
                )
            )
            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    color = CeliaOldPriceRed,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        val isFormReady = name.isNotBlank() && password.length >= 4 && (!isRegister || "@" in email)
        Button(
            onClick = {
                if (name.isBlank()) {
                    nameError = "Empty name field"
                    return@Button
                }
                if (isRegister && (email.isBlank() || "@" !in email)) {
                    emailError = "Invalid email address"
                    return@Button
                }
                if (password.length < 4) {
                    passwordError = "Minimum 4 characters"
                    return@Button
                }
                val resolvedEmail = if (isRegister) email.trim() else "${name.trim().lowercase().replace(" ", ".")}@celia.store"
                onAuthSuccess(name.trim(), resolvedEmail)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFormReady) CeliaVioletDeep else CeliaLavenderMain,
                contentColor = if (isFormReady) Color.White else CeliaIndigoText
            )
        ) {
            Text(
                text = "Next",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        if (!isRegister) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = CeliaTextSecondary, fontSize = 12.sp)) {
                        append("Forgot your password? ")
                    }
                    withStyle(SpanStyle(color = CeliaVioletDeep, fontWeight = FontWeight.Medium, fontSize = 12.sp)) {
                        append("Restore")
                    }
                },
                modifier = Modifier.clickable {
                    restoreInfo = "Код восстановления отправлен для пользователя ${name.ifBlank { "Celia" }}."
                }
            )
            if (restoreInfo != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(restoreInfo!!, color = CeliaSuccessGreen, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = CeliaTextSecondary, fontSize = 12.sp)) {
                    append(if (isRegister) "Already have an account? " else "Don't have an account? ")
                }
                withStyle(SpanStyle(color = CeliaVioletDeep, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)) {
                    append(if (isRegister) "Log in" else "Register")
                }
            },
            modifier = Modifier
                .padding(bottom = 12.dp)
                .clickable {
                    isRegister = !isRegister
                    nameError = null
                    emailError = null
                    passwordError = null
                    restoreInfo = null
                }
        )
    }
}

@Composable
fun PreferenceQuizScreen(
    initialProfile: UserPreferencesProfile,
    onBackToHome: () -> Unit,
    onSaveAndContinue: (UserPreferencesProfile) -> Unit
) {
    // step: -1 = стартовый экран ("Let's start the test?"), 0..4 = 5 вопросов, 5 = фиолетовый экран результата
    var step by remember { mutableIntStateOf(-1) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }

    data class QuizQuestion(
        val title: String,
        val options: List<String>
    )

    val questions = listOf(
        QuizQuestion(
            title = "Какое направление аромата вам ближе?",
            options = listOf(
                "Женственные сладкие и ванильные",
                "Свежие цитрусовые и лёгкие",
                "Глубокие древесные и унисекс",
                "Насыщенные мужские и восточные"
            )
        ),
        QuizQuestion(
            title = "Какое семейство нот вы предпочитаете?",
            options = listOf(
                "Ванильные и карамельные",
                "Фруктовые (груша, персик, инжир)",
                "Цветочные (роза, пион, жасмин)",
                "Древесные и пряные (сандал, кедр, уд)"
            )
        ),
        QuizQuestion(
            title = "Для какого времени суток и повода нужен аромат?",
            options = listOf(
                "На каждый день в офис или университет",
                "Для прогулок и встреч с друзьями",
                "Для особых вечеров и праздников",
                "Универсальный аромат на любой случай"
            )
        ),
        QuizQuestion(
            title = "Какой бюджет вам комфортен?",
            options = listOf(
                "До 28 000 ТГ",
                "До 35 000 ТГ",
                "До 45 000 ТГ",
                "До 60 000 ТГ (премиум сегмент)"
            )
        ),
        QuizQuestion(
            title = "Какие компоненты лучше исключить из-за чувствительности?",
            options = listOf(
                "Без ограничений (подходят все ноты)",
                "Исключить яркую ваниль и корицу",
                "Исключить тяжёлый уд и мускус",
                "Исключить цитрусовые ноты"
            )
        )
    )

    fun buildProfileFromAnswers(): UserPreferencesProfile {
        val gender = when (selectedAnswers[0]) {
            0 -> "Женские"
            2 -> "Унисекс"
            3 -> "Мужские"
            else -> "Унисекс"
        }
        val family = when (selectedAnswers[1]) {
            0 -> setOf("Ванильные")
            1 -> setOf("Фруктовые")
            2 -> setOf("Цветочные")
            3 -> setOf("Древесные", "Восточные")
            else -> initialProfile.favoriteFamilies
        }
        val budget = when (selectedAnswers[3]) {
            0 -> 28000
            1 -> 35000
            2 -> 45000
            else -> 60000
        }
        val allergies = when (selectedAnswers[4]) {
            1 -> setOf("Ваниль", "Корица")
            2 -> setOf("Уд", "Мускус")
            3 -> setOf("Цитрусы")
            else -> emptySet()
        }
        val resultTitle = "${family.first()} • $gender"
        val resultDesc = "Подборка сформирована по вашим ответам: сегмент «$gender», бюджет до $budget ТГ" +
                if (allergies.isNotEmpty()) ", с исключением нот: ${allergies.joinToString()}." else "."

        return UserPreferencesProfile(
            favoriteGender = gender,
            favoriteFamilies = family,
            allergies = allergies,
            maxBudgetKzt = budget,
            intensityResult = resultTitle,
            resultDescription = resultDesc,
            quizCompleted = true
        )
    }

    if (step == 5) {
        val computedProfile = remember { buildProfileFromAnswers() }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CeliaResultGradient)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = { step = 4 },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Your fragrance profile:",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = computedProfile.intensityResult,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = computedProfile.resultDescription,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }

            Button(
                onClick = { onSaveAndContinue(computedProfile) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.28f),
                    contentColor = Color.White
                )
            ) {
                Text("Choose fragrance", fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (step == -1) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Let's start the\nfragrance test?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = CeliaTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(CeliaCardGray),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CeliaBrandLogo(modifier = Modifier.size(92.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaLavenderMain, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = { step = 0 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CeliaLavenderMain,
                        contentColor = CeliaIndigoText
                    )
                ) {
                    Text("Start", fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onBackToHome) {
                    Text("Skip to store", color = CeliaTextSecondary, fontSize = 12.sp)
                }
            }
        } else {
            val currentQuestion = questions[step]
            val selectedOption = selectedAnswers[step]

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CeliaCardGray)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaVioletDeep)
                    }
                    Text(
                        text = "${step + 1}/5",
                        fontWeight = FontWeight.Medium,
                        color = CeliaTextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = currentQuestion.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CeliaTextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    currentQuestion.options.forEachIndexed { idx, optionText ->
                        val isSelected = selectedOption == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedAnswers[step] = idx },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CeliaLavenderMain else CeliaCardGray
                        ) {
                            Text(
                                text = optionText,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                color = if (isSelected) CeliaIndigoText else CeliaTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (selectedOption != null) {
                        step += 1
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedOption != null) CeliaVioletDeep else CeliaLavenderMain,
                    contentColor = if (selectedOption != null) Color.White else CeliaIndigoText
                )
            ) {
                Text("Next", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun HomeScreen(
    catalog: List<Perfume>,
    preferences: UserPreferencesProfile,
    favoriteIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenCatalog: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("Almaty") }
    var selectedCategoryCircle by remember { mutableStateOf<String?>(null) }

    val recommended = remember(catalog.toList(), preferences, searchQuery, selectedCategoryCircle) {
        CeliaCatalogData.getRecommendations(catalog, preferences).filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.brand.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategoryCircle == null ||
                    item.gender == selectedCategoryCircle ||
                    item.scentFamily == selectedCategoryCircle
            matchesSearch && matchesCat
        }
    }

    val newProducts = recommended.take(4)
    val bestSellers = recommended.drop(4).ifEmpty { catalog.filter { it.isBestSeller }.take(4) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Сиреневая волнистая шапка как в Figma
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                selectedCity = if (selectedCity == "Almaty") "Astana" else "Almaty"
                            }
                        ) {
                            Text(
                                text = selectedCity,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onOpenFavorites,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Избранное", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = onOpenAssistant,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Уведомления", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Поиск", color = CeliaTextSecondary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                        trailingIcon = {
                            IconButton(onClick = onOpenAssistant) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Celia AI", tint = CeliaLavenderMain)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = CeliaVioletDeep
                        )
                    )
                }
            }
        }

        // Special offers (BLACK FRIDAY)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Special offers", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaTextPrimary)
                    Text(
                        text = "see all",
                        fontSize = 12.sp,
                        color = CeliaTextSecondary,
                        modifier = Modifier.clickable { onOpenCatalog() }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCatalog() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.perfume_nectar_lumiere),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(150.dp)
                                .height(104.dp)
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("BLACK\nFRIDAY", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 20.sp, color = CeliaTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Discounts of 20%\non all products", fontSize = 11.sp, color = CeliaTextSecondary, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }

        // Круглые категории как в Figma
        item {
            val circleCategories = listOf(
                Triple("Women", "Женские", R.drawable.perfume_velvet_rose),
                Triple("Men", "Мужские", R.drawable.perfume_noir_oud),
                Triple("Unisex", "Унисекс", R.drawable.perfume_santal_silk),
                Triple("Floral", "Цветочные", R.drawable.perfume_peony_blush),
                Triple("Fresh", "Свежие", R.drawable.perfume_celeste_neroli)
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Categories:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaTextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    circleCategories.forEach { (label, filterVal, imgRes) ->
                        val active = selectedCategoryCircle == filterVal
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                selectedCategoryCircle = if (active) null else filterVal
                            }
                        ) {
                            Image(
                                painter = painterResource(id = imgRes),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (active) 2.5.dp else 1.5.dp,
                                        color = if (active) CeliaVioletDeep else CeliaLavenderMain,
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                color = if (active) CeliaVioletDeep else CeliaTextSecondary,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // New: 2x2 grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("New:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaTextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                PerfumeGridRows(
                    items = newProducts,
                    favoriteIds = favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                    onOpenPerfume = onOpenPerfume
                )
            }
        }

        // BEST SELLERS banner
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenCatalog() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("BEST\nSELLERS", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 20.sp, color = CeliaTextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("View more »", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = CeliaTextPrimary)
                    }
                    Image(
                        painter = painterResource(id = R.drawable.perfume_peony_blush),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(160.dp)
                            .height(100.dp)
                    )
                }
            }
        }

        // Best sellers 2x2 grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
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

@Composable
private fun PerfumeGridRows(
    items: List<Perfume>,
    favoriteIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    val rows = items.chunked(2)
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
                if (rowItems.size == 1) {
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
            Image(
                painter = painterResource(id = perfume.imageRes),
                contentDescription = perfume.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Избранное",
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
        Text(
            text = "${perfume.priceKzt} ТГ",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = CeliaTextPrimary
        )
    }
}

@Composable
fun CatalogAndFilterScreen(
    catalog: List<Perfume>,
    preferences: UserPreferencesProfile,
    favoriteIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onAddPerfumeToCatalog: (Perfume) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    var selectedSection by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var maxBudget by remember { mutableFloatStateOf(60000f) }
    var hideAllergens by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newBrand by remember { mutableStateOf("Maison Celia") }
        var newPrice by remember { mutableStateOf("31500") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить аромат") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(value = newBrand, onValueChange = { newBrand = it }, label = { Text("Бренд") }, singleLine = true)
                    OutlinedTextField(value = newPrice, onValueChange = { newPrice = it }, label = { Text("Цена (ТГ)") }, singleLine = true)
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
                                    priceKzt = newPrice.toIntOrNull() ?: 31500,
                                    category = "Унисекс",
                                    scentFamily = "Ванильные",
                                    notes = listOf("Ваниль", "Амбра"),
                                    allergens = listOf("Ваниль"),
                                    longevity = "Средняя (5–7 ч)",
                                    season = "Всесезонный",
                                    isPremium = false,
                                    description = "Новый аромат каталога Celia.",
                                    imageRes = R.drawable.ic_perfume_bottle,
                                    rating = 4.8,
                                    isNew = true
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text("Добавить", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }

    // Экран 1 каталога из Figma (список категорий с картинками слева)
    if (selectedSection == null && searchQuery.isBlank()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CeliaBackgroundWhite)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CeliaHeaderGradient)
            ) {
                CeliaWaveCanvas(modifier = Modifier.matchParentSize())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Поиск", color = CeliaTextSecondary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = CeliaVioletDeep
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CeliaCatalogData.menuCategories) { cat ->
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
                                contentDescription = cat.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(96.dp)
                                    .fillMaxHeight()
                            )
                            Text(
                                text = cat.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CeliaTextPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // Экран 2 каталога из Figma (Section 1 / After test с сеткой 2 колонки и кнопкой фильтра)
    val filteredProducts = catalog.filter { item ->
        val matchesSection = selectedSection == null ||
                item.gender == selectedSection ||
                item.scentFamily == selectedSection
        val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.brand.contains(searchQuery, ignoreCase = true) ||
                item.notes.any { it.contains(searchQuery, ignoreCase = true) }
        val matchesPrice = item.priceKzt <= maxBudget.toInt()
        val matchesAllergy = !hideAllergens || !CeliaCatalogData.hasAllergenConflict(item, preferences.allergies)
        matchesSection && matchesQuery && matchesPrice && matchesAllergy
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CeliaLavenderMain)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    selectedSection = null
                    searchQuery = ""
                },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text(
                text = selectedSection ?: "Результаты поиска",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.size(34.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Найдено: ${filteredProducts.size}",
                fontSize = 12.sp,
                color = CeliaTextSecondary
            )
            IconButton(onClick = { showFilters = !showFilters }) {
                Icon(Icons.Outlined.Tune, contentDescription = "Фильтры", tint = CeliaTextSecondary)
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
                    Text("Бюджет до: ${maxBudget.toInt()} ТГ", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Slider(
                        value = maxBudget,
                        onValueChange = { maxBudget = it },
                        valueRange = 20000f..60000f,
                        colors = SliderDefaults.colors(
                            thumbColor = CeliaVioletDeep,
                            activeTrackColor = CeliaVioletDeep
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hideAllergens,
                            onCheckedChange = { hideAllergens = it },
                            colors = CheckboxDefaults.colors(checkedColor = CeliaVioletDeep)
                        )
                        Text("Скрыть товары с моими аллергенами", fontSize = 12.sp)
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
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

@Composable
fun AssistantScreen(
    messages: List<ChatMessage>,
    onSendPrompt: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val prompts = listOf(
        "Сладкие женские духи до 35 000 ТГ",
        "Свежий аромат на каждый день",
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
            .background(CeliaBackgroundWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CeliaHeaderGradient)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Text("Celia AI Assistant", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Персональный подбор парфюма по нотам, бюджету и аллергиям", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(prompts) { q ->
                SuggestionChip(
                    onClick = { onSendPrompt(q) },
                    label = { Text(q, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromUser) CeliaVioletDeep else CeliaCardGray,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isFromUser) Color.White else CeliaTextPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    if (!msg.isFromUser && msg.recommendedPerfumes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(msg.recommendedPerfumes, key = { "${msg.id}_${it.id}" }) { p ->
                                Card(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .clickable { onOpenPerfume(p.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = p.imageRes),
                                            contentDescription = p.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${p.priceKzt} ТГ", fontSize = 11.sp, color = CeliaVioletDeep, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Спросите Celia AI...") },
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaVioletDeep
                )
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
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CeliaVioletDeep)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить", tint = Color.White)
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
            .background(CeliaBackgroundWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CeliaCardGray)
                ) {
                    Image(
                        painter = painterResource(id = perfume.imageRes),
                        contentDescription = perfume.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaVioletDeep)
                    }
                }
            }

            if (hasAllergyConflict) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaOldPriceRed.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Внимание: в составе присутствуют ноты из ваших аллергий (${perfume.allergens.joinToString()}).",
                            color = CeliaOldPriceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Text(perfume.brand, fontSize = 12.sp, color = CeliaTextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = perfume.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = CeliaTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaStarGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${perfume.rating}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (perfume.oldPriceKzt != null) {
                        Text(
                            text = "${perfume.oldPriceKzt} ТГ",
                            color = CeliaOldPriceRed,
                            fontSize = 14.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = "${perfume.priceKzt} ТГ",
                        color = CeliaVioletDeep,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Text("Info:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(perfume.description, fontSize = 13.sp, color = CeliaTextSecondary, lineHeight = 19.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ноты: ${perfume.notes.joinToString()} • Стойкость: ${perfume.longevity}",
                    fontSize = 12.sp,
                    color = CeliaTextPrimary
                )
            }

            item {
                Text("All reviews:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaVioletDeep)
            }

            items(reviews, key = { it.id }) { rev ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rev.author, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                            Row {
                                repeat(rev.rating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaStarGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(rev.comment, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 17.sp)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = { Text("Написать отзыв") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        if (reviewText.isNotBlank()) {
                            onAddReview(5, reviewText.trim())
                            reviewText = ""
                        }
                    }
                ) {
                    Text("Опубликовать отзыв", color = CeliaVioletDeep, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Нижняя панель из Figma: кнопка Add to cart + кнопка сердечка справа
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAddToCart,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CeliaVioletDeep,
                    contentColor = Color.White
                )
            ) {
                Text("Add to cart", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CeliaCardGray)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Избранное",
                    tint = CeliaVioletDeep
                )
            }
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
            .background(CeliaBackgroundWhite)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaVioletDeep)
            }
            Text("My order", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
            Spacer(modifier = Modifier.size(36.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Корзина пуста", color = CeliaTextSecondary, fontSize = 15.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.perfume.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = item.perfume.imageRes),
                                contentDescription = item.perfume.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.perfume.brand, fontSize = 11.sp, color = CeliaTextSecondary)
                                Text(item.perfume.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${item.perfume.priceKzt * item.quantity} ТГ",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CeliaVioletDeep
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onChangeQty(item.perfume.id, -1) }) {
                                    Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("${item.quantity}", fontWeight = FontWeight.SemiBold)
                                IconButton(onClick = { onChangeQty(item.perfume.id, 1) }) {
                                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Итого:", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("$total ТГ", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaVioletDeep)
            }

            Button(
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CeliaVioletDeep,
                    contentColor = Color.White
                )
            ) {
                Text("Buy", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(onReturnHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(CeliaLavenderLight.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = CeliaVioletDeep,
                    modifier = Modifier.size(76.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Thank you for\nyour order",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = CeliaVioletDeep,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Заказ сохранен в истории покупок профиля.",
                fontSize = 13.sp,
                color = CeliaTextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onReturnHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = CeliaVioletDeep,
                contentColor = Color.White
            )
        ) {
            Text("Return home", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun FavoritesScreen(
    perfumes: List<Perfume>,
    allergies: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaVioletDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Favorites", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("${perfumes.size} products", fontSize = 12.sp, color = CeliaTextSecondary)
        Spacer(modifier = Modifier.height(14.dp))

        if (perfumes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = CeliaLavenderMain,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("В избранном пока нет товаров", color = CeliaTextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(perfumes, key = { it.id }) { p ->
                    PerfumeGridCard(
                        perfume = p,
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
    var showOrdersSection by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Верхняя строка профиля из Figma: аватар + имя + колокольчик
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CeliaCardGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = CeliaLavenderMain)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(userName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CeliaIndigoText)
                        Text(userEmail, fontSize = 11.sp, color = CeliaTextSecondary)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CeliaCardGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = CeliaLavenderMain, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Сиреневая карточка результата теста из Figma
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CeliaLavenderMain),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRetakeQuiz() }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Fragrance preference test",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = if (preferences.quizCompleted) {
                            "Result:   ${preferences.intensityResult} • до ${preferences.maxBudgetKzt} ТГ"
                        } else {
                            "Result:   did not pass the test"
                        },
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Пункты меню из Figma
        item {
            ProfileMenuRow(title = "Favorites ($favoritesCount)", onClick = onOpenFavorites)
        }
        item {
            ProfileMenuRow(title = "Retake fragrance test", onClick = onRetakeQuiz)
        }
        item {
            ProfileMenuRow(
                title = "My purchases (${orders.size})",
                onClick = { showOrdersSection = !showOrdersSection }
            )
        }

        if (showOrdersSection) {
            items(orders, key = { it.id }) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${order.id} • ${order.dateText}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(order.status, color = CeliaSuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(order.itemsSummary, fontSize = 12.sp, color = CeliaTextSecondary)
                        Text("${order.totalKzt} ТГ", fontWeight = FontWeight.Bold, color = CeliaVioletDeep, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            ProfileMenuRow(title = "About app & Authors", onClick = onOpenAbout)
        }
        item {
            ProfileMenuRow(title = "Log out", onClick = onLogout)
        }
    }
}

@Composable
private fun ProfileMenuRow(title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = CeliaCardGray
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CeliaTextPrimary)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CeliaLavenderMain)
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = CeliaVioletDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("О приложении", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CeliaBrandLogo(modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Celia — Perfume Store", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = CeliaIndigoText)
                }
                Text(
                    "Мобильное приложение интернет-магазина парфюмерии с персональным тестом из 5 шагов, контролем аллергенов, каталогом, отзывами, корзиной и интеллектуальным ассистентом Celia AI.",
                    fontSize = 13.sp,
                    color = CeliaTextSecondary,
                    lineHeight = 19.sp
                )
                Text(
                    "Авторы: Измайлова Нурсулу, Исламберді Алижан",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CeliaTextPrimary
                )
                Text(
                    "Пакет: com.celia.perfumeshop • Satbayev University",
                    fontSize = 12.sp,
                    color = CeliaTextSecondary
                )
            }
        }
    }
}