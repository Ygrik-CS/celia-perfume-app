package com.celia.perfumeshop.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ManageSearch
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.celia.perfumeshop.data.*
import com.celia.perfumeshop.ui.screens.*
import com.celia.perfumeshop.ui.theme.AppLanguage

sealed class CeliaRoute(val route: String) {
    data object Splash : CeliaRoute("splash")
    data object Auth : CeliaRoute("auth")
    data object Home : CeliaRoute("home")
    data object Catalog : CeliaRoute("catalog")
    data object Assistant : CeliaRoute("assistant")
    data object Cart : CeliaRoute("cart")
    data object Checkout : CeliaRoute("checkout")
    data object Thanks : CeliaRoute("thanks")
    data object Favorites : CeliaRoute("favorites")
    data object Profile : CeliaRoute("profile")
    data object Orders : CeliaRoute("orders?tab={tab}") {
        fun createRoute(tab: Int = 0) = "orders?tab=$tab"
    }
    data object Settings : CeliaRoute("settings")
    data object Admin : CeliaRoute("admin")
    data object Detail : CeliaRoute("detail/{perfumeId}") {
        fun createRoute(perfumeId: String) = "detail/$perfumeId"
    }
    data object About : CeliaRoute("about")
}

data class BottomNavItem(
    val route: String,
    val icon: ImageVector
)

val celiaBottomNavItems = listOf(
    BottomNavItem(CeliaRoute.Home.route, Icons.Outlined.Home),
    BottomNavItem(CeliaRoute.Catalog.route, Icons.AutoMirrored.Outlined.ManageSearch),
    BottomNavItem(CeliaRoute.Assistant.route, Icons.Outlined.AutoAwesome),
    BottomNavItem(CeliaRoute.Cart.route, Icons.Outlined.ShoppingBag),
    BottomNavItem(CeliaRoute.Profile.route, Icons.Outlined.PersonOutline)
)

val celiaBottomNavRoutes: Set<String> = celiaBottomNavItems.mapTo(linkedSetOf()) { it.route }

fun NavGraphBuilder.celiaNavGraph(
    navController: NavHostController,
    catalog: List<Perfume>,
    deliveryCities: List<DeliveryCityInfo>,
    isAuthenticated: () -> Boolean,
    isAdmin: () -> Boolean,
    getCity: () -> String,
    onChangeCity: (String) -> Unit,
    getUserPhone: () -> String,
    getUserDefaultAddress: () -> String,
    onUpdateContactInfo: (String, String) -> Unit,
    isDarkTheme: () -> Boolean,
    onToggleDarkTheme: () -> Unit,
    isCatalogLoading: () -> Boolean,
    catalogError: () -> String?,
    onRetryCatalog: () -> Unit,
    getAllergies: () -> Set<String>,
    onToggleAllergy: (String) -> Unit,
    favoriteIds: List<String>,
    cartItems: List<CartItem>,
    orders: List<OrderItem>,
    allReviews: List<ReviewItem>,
    chatMessages: List<ChatMessage>,
    isAiThinking: () -> Boolean,
    getUserName: () -> String,
    getUserEmail: () -> String,
    currentUserId: () -> String,
    onChangeLanguage: (AppLanguage) -> Unit,
    onSplashReady: suspend () -> Boolean,
    onLogin: suspend (String, String) -> Unit,
    onRegister: suspend (String, String, String) -> Unit,
    onResetPassword: suspend (String) -> Unit,
    onLogout: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Perfume) -> Unit,
    onChangeCartQty: (String, Int) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onFixCartStock: () -> Unit,
    lastCreatedOrder: () -> OrderItem?,
    onCheckout: suspend (CheckoutRequest) -> OrderItem,
    onCancelOrder: suspend (String) -> Unit,
    onSubmitReview: suspend (String, Int, String) -> Unit,
    onDeleteReview: suspend (String) -> Unit,
    onRefreshCatalog: suspend () -> Unit,
    onSendAssistantPrompt: (String) -> Unit,
    onClearAssistantChat: () -> Unit,
    getInitialCatalogSection: () -> String?,
    onConsumeInitialCatalogSection: () -> Unit,
    onOpenCatalogWithSection: (String?) -> Unit,
    isRefreshing: () -> Boolean,
    onPullToRefresh: () -> Unit
) {
    composable(CeliaRoute.Splash.route) {
        SplashScreen(
            onPrepareApp = onSplashReady,
            onNavigate = { hasSession ->
                val target = if (hasSession) CeliaRoute.Home.route else CeliaRoute.Auth.route
                navController.navigate(target) {
                    popUpTo(CeliaRoute.Splash.route) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Auth.route) {
        AuthScreen(
            onLogin = { email, password ->
                onLogin(email, password)
                navController.navigate(CeliaRoute.Home.route) {
                    popUpTo(CeliaRoute.Auth.route) { inclusive = true }
                }
            },
            onRegister = { name, email, password ->
                onRegister(name, email, password)
                navController.navigate(CeliaRoute.Home.route) {
                    popUpTo(CeliaRoute.Auth.route) { inclusive = true }
                }
            },
            onResetPassword = onResetPassword
        )
    }

    composable(CeliaRoute.Home.route) {
        HomeScreen(
            catalog = catalog,
            isCatalogLoading = isCatalogLoading(),
            catalogError = catalogError(),
            onRetryCatalog = onRetryCatalog,
            allergies = getAllergies(),
            favoriteIds = favoriteIds,
            isRefreshing = isRefreshing(),
            onRefresh = onPullToRefresh,
            onToggleFavorite = onToggleFavorite,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) },
            onOpenFavorites = { navController.navigate(CeliaRoute.Favorites.route) },
            onOpenAssistant = { navController.navigate(CeliaRoute.Assistant.route) },
            onOpenDiscounts = { onOpenCatalogWithSection("Акции и скидки") },
            onOpenBestSellers = { onOpenCatalogWithSection("Хиты продаж") },
            onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") }
        )
    }

    composable(CeliaRoute.Catalog.route) {
        CatalogAndFilterScreen(
            catalog = catalog,
            isCatalogLoading = isCatalogLoading(),
            catalogError = catalogError(),
            onRetryCatalog = onRetryCatalog,
            onOpenAssistant = { navController.navigate(CeliaRoute.Assistant.route) },
            allergies = getAllergies(),
            favoriteIds = favoriteIds,
            isAdmin = isAdmin(),
            initialSection = getInitialCatalogSection(),
            onConsumeInitialSection = onConsumeInitialCatalogSection,
            isRefreshing = isRefreshing(),
            onRefresh = onPullToRefresh,
            onToggleFavorite = onToggleFavorite,
            onOpenAdminPanel = { navController.navigate(CeliaRoute.Admin.route) },
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) }
        )
    }

    composable(CeliaRoute.Assistant.route) {
        AssistantScreen(
            messages = chatMessages,
            isThinking = isAiThinking(),
            onSendPrompt = onSendAssistantPrompt,
            onClearChat = onClearAssistantChat,
            onAddToCart = onAddToCart,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) }
        )
    }

    composable(CeliaRoute.Cart.route) {
        CartScreen(
            items = cartItems,
            onBack = { navController.popBackStack() },
            onChangeQty = onChangeCartQty,
            onRemoveItem = onRemoveCartItem,
            onFixStockIssues = onFixCartStock,
            onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") },
            onProceedToCheckout = { navController.navigate(CeliaRoute.Checkout.route) }
        )
    }

    composable(CeliaRoute.Checkout.route) {
        CheckoutScreen(
            items = cartItems,
            initialCity = getCity(),
            deliveryCities = deliveryCities,
            initialRecipientName = getUserName(),
            initialPhone = getUserPhone(),
            initialAddress = getUserDefaultAddress(),
            onBack = { navController.popBackStack() },
            onConfirmCheckout = { request ->
                val created = onCheckout(request)
                navController.navigate(CeliaRoute.Thanks.route) {
                    popUpTo(CeliaRoute.Checkout.route) { inclusive = true }
                }
                created
            }
        )
    }

    composable(CeliaRoute.Thanks.route) {
        OrderSuccessScreen(
            order = lastCreatedOrder(),
            onOpenOrders = {
                navController.navigate(CeliaRoute.Orders.createRoute(0)) {
                    popUpTo(CeliaRoute.Home.route) { saveState = true }
                    launchSingleTop = true
                }
            },
            onReturnHome = {
                navController.navigate(CeliaRoute.Home.route) {
                    popUpTo(CeliaRoute.Home.route) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Favorites.route) {
        FavoritesScreen(
            perfumes = catalog.filter { favoriteIds.contains(it.id) },
            onBack = { navController.popBackStack() },
            onToggleFavorite = onToggleFavorite,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) },
            onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") }
        )
    }

    composable(CeliaRoute.Profile.route) {
        ProfileScreen(
            userName = getUserName(),
            userEmail = getUserEmail(),
            isAdmin = isAdmin(),
            selectedCity = getCity(),
            onChangeCity = onChangeCity,
            deliveryCities = deliveryCities,
            userPhone = getUserPhone(),
            userDefaultAddress = getUserDefaultAddress(),
            onUpdateContactInfo = onUpdateContactInfo,
            isDarkTheme = isDarkTheme(),
            favoritesCount = favoriteIds.size,
            allergies = getAllergies(),
            catalog = catalog,
            isRefreshing = isRefreshing(),
            onRefresh = onPullToRefresh,
            onToggleAllergy = onToggleAllergy,
            onOpenFavorites = { navController.navigate(CeliaRoute.Favorites.route) },
            onOpenOrders = { navController.navigate(CeliaRoute.Orders.createRoute(0)) },
            onOpenSettings = { navController.navigate(CeliaRoute.Settings.route) },
            onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") },
            onOpenAdmin = { navController.navigate(CeliaRoute.Admin.route) },
            orders = orders
        )
    }

    composable(CeliaRoute.Orders.route) { backStackEntry ->
        val initialTab = backStackEntry.arguments?.getString("tab")?.toIntOrNull() ?: 0
        MyOrdersScreen(
            orders = orders,
            catalog = catalog,
            initialTab = initialTab,
            onBack = { navController.popBackStack() },
            onCancelOrder = onCancelOrder,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) },
            onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") }
        )
    }

    composable(CeliaRoute.Settings.route) {
        SettingsScreen(
            userName = getUserName(),
            userEmail = getUserEmail(),
            userPhone = getUserPhone(),
            userDefaultAddress = getUserDefaultAddress(),
            selectedCity = getCity(),
            isDarkTheme = isDarkTheme(),
            onBack = { navController.popBackStack() },
            onToggleDarkTheme = onToggleDarkTheme,
            onChangeLanguage = onChangeLanguage,
            onChangeCity = onChangeCity,
            onUpdateContactInfo = onUpdateContactInfo,
            onResetPassword = onResetPassword,
            onOpenAbout = { navController.navigate(CeliaRoute.About.route) },
            onLogout = {
                onLogout()
                navController.navigate(CeliaRoute.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Admin.route) {
        if (isAuthenticated() && isAdmin()) {
            AdminPanelScreen(
                catalog = catalog,
                allReviews = allReviews,
                onBack = { navController.popBackStack() },
                onCatalogChanged = onRefreshCatalog,
                onDeleteReview = onDeleteReview
            )
        } else {
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }
    }

    composable(CeliaRoute.Detail.route) { backStackEntry ->
        val perfumeId = backStackEntry.arguments?.getString("perfumeId")
        val perfume = catalog.find { it.id == perfumeId }
        if (perfume != null) {
            val perfumeReviews = allReviews.filter { it.productId == perfume.id }
            PerfumeDetailScreen(
                perfume = perfume,
                currentUserId = currentUserId(),
                hasAllergyConflict = CeliaCatalogData.hasAllergenConflict(perfume, getAllergies()),
                isFavorite = favoriteIds.contains(perfume.id),
                reviews = perfumeReviews,
                onBack = { navController.popBackStack() },
                onToggleFavorite = { onToggleFavorite(perfume.id) },
                onAddToCart = {
                    onAddToCart(perfume)
                    navController.navigate(CeliaRoute.Cart.route)
                },
                onAddReview = { rating, comment ->
                    onSubmitReview(perfume.id, rating, comment)
                },
                onFindSimilarInAi = { navController.navigate(CeliaRoute.Assistant.route) }
            )
        } else {
            ProductNotFoundScreen(
                onBack = { navController.popBackStack() },
                onOpenCatalog = { onOpenCatalogWithSection("Все ароматы") }
            )
        }
    }

    composable(CeliaRoute.About.route) {
        AboutScreen(onBack = { navController.popBackStack() })
    }
}
