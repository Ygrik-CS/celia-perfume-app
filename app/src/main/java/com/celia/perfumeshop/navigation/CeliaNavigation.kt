package com.celia.perfumeshop.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.celia.perfumeshop.data.*
import com.celia.perfumeshop.ui.screens.*
import java.util.UUID

sealed class CeliaRoute(val route: String) {
    data object Splash : CeliaRoute("splash")
    data object Auth : CeliaRoute("auth")
    data object PreferenceQuiz : CeliaRoute("preference_quiz")
    data object Home : CeliaRoute("home")
    data object Catalog : CeliaRoute("catalog")
    data object Assistant : CeliaRoute("assistant")
    data object Cart : CeliaRoute("cart")
    data object Thanks : CeliaRoute("thanks")
    data object Favorites : CeliaRoute("favorites")
    data object Profile : CeliaRoute("profile")
    data object Detail : CeliaRoute("detail/{perfumeId}") {
        fun createRoute(perfumeId: String) = "detail/$perfumeId"
    }
    data object About : CeliaRoute("about")
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val celiaBottomNavItems = listOf(
    BottomNavItem(CeliaRoute.Home.route, "Главная", Icons.Outlined.Home),
    BottomNavItem(CeliaRoute.Catalog.route, "Каталог", Icons.Outlined.ManageSearch),
    BottomNavItem(CeliaRoute.Assistant.route, "Celia AI", Icons.Outlined.AutoAwesome),
    BottomNavItem(CeliaRoute.Cart.route, "Корзина", Icons.Outlined.ShoppingBag),
    BottomNavItem(CeliaRoute.Profile.route, "Профиль", Icons.Outlined.PersonOutline)
)

fun NavGraphBuilder.celiaNavGraph(
    navController: NavHostController,
    catalog: MutableList<Perfume>,
    getPreferences: () -> UserPreferencesProfile,
    onUpdatePreferences: (UserPreferencesProfile) -> Unit,
    favoriteIds: MutableList<String>,
    cartItems: MutableList<CartItem>,
    orders: MutableList<OrderItem>,
    reviewsMap: MutableMap<String, List<ReviewItem>>,
    chatMessages: MutableList<ChatMessage>,
    getUserName: () -> String,
    getUserEmail: () -> String,
    onAuthSuccess: (String, String) -> Unit,
    onLogout: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Perfume) -> Unit,
    onSendAssistantPrompt: (String) -> Unit
) {
    composable(CeliaRoute.Splash.route) {
        SplashScreen(
            onFinish = {
                navController.navigate(CeliaRoute.Auth.route) {
                    popUpTo(CeliaRoute.Splash.route) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Auth.route) {
        AuthScreen(
            onAuthSuccess = { name, email ->
                onAuthSuccess(name, email)
                navController.navigate(CeliaRoute.PreferenceQuiz.route) {
                    popUpTo(CeliaRoute.Auth.route) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.PreferenceQuiz.route) {
        PreferenceQuizScreen(
            initialProfile = getPreferences(),
            onBackToHome = {
                navController.navigate(CeliaRoute.Home.route) {
                    popUpTo(CeliaRoute.PreferenceQuiz.route) { inclusive = true }
                }
            },
            onSaveAndContinue = { updated ->
                onUpdatePreferences(updated.copy(quizCompleted = true))
                navController.navigate(CeliaRoute.Home.route) {
                    popUpTo(CeliaRoute.PreferenceQuiz.route) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Home.route) {
        HomeScreen(
            catalog = catalog,
            preferences = getPreferences(),
            favoriteIds = favoriteIds,
            onToggleFavorite = onToggleFavorite,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) },
            onOpenFavorites = { navController.navigate(CeliaRoute.Favorites.route) },
            onOpenAssistant = { navController.navigate(CeliaRoute.Assistant.route) },
            onOpenCatalog = { navController.navigate(CeliaRoute.Catalog.route) }
        )
    }

    composable(CeliaRoute.Catalog.route) {
        CatalogAndFilterScreen(
            catalog = catalog,
            preferences = getPreferences(),
            favoriteIds = favoriteIds,
            onToggleFavorite = onToggleFavorite,
            onAddPerfumeToCatalog = { newPerfume -> catalog.add(0, newPerfume) },
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) }
        )
    }

    composable(CeliaRoute.Assistant.route) {
        AssistantScreen(
            messages = chatMessages,
            onSendPrompt = onSendAssistantPrompt,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) }
        )
    }

    composable(CeliaRoute.Cart.route) {
        CartScreen(
            items = cartItems,
            onBack = { navController.popBackStack() },
            onChangeQty = { perfumeId, delta ->
                val idx = cartItems.indexOfFirst { it.perfume.id == perfumeId }
                if (idx >= 0) {
                    val nextQty = cartItems[idx].quantity + delta
                    if (nextQty <= 0) cartItems.removeAt(idx)
                    else cartItems[idx] = cartItems[idx].copy(quantity = nextQty)
                }
            },
            onCheckout = {
                val total = cartItems.sumOf { it.perfume.priceKzt * it.quantity }
                val summary = cartItems.joinToString { "${it.perfume.name} × ${it.quantity}" }
                if (cartItems.isNotEmpty()) {
                    orders.add(
                        0,
                        OrderItem(
                            id = "ORD-${(1100..9999).random()}",
                            dateText = "10.12.2026",
                            itemsSummary = summary,
                            totalKzt = total,
                            status = "Оформлен"
                        )
                    )
                    cartItems.clear()
                    navController.navigate(CeliaRoute.Thanks.route)
                }
            }
        )
    }

    composable(CeliaRoute.Thanks.route) {
        OrderSuccessScreen(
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
            allergies = getPreferences().allergies,
            onBack = { navController.popBackStack() },
            onToggleFavorite = onToggleFavorite,
            onOpenPerfume = { id -> navController.navigate(CeliaRoute.Detail.createRoute(id)) }
        )
    }

    composable(CeliaRoute.Profile.route) {
        ProfileScreen(
            userName = getUserName(),
            userEmail = getUserEmail(),
            favoritesCount = favoriteIds.size,
            preferences = getPreferences(),
            onOpenFavorites = { navController.navigate(CeliaRoute.Favorites.route) },
            onRetakeQuiz = { navController.navigate(CeliaRoute.PreferenceQuiz.route) },
            orders = orders,
            onOpenAbout = { navController.navigate(CeliaRoute.About.route) },
            onLogout = {
                onLogout()
                navController.navigate(CeliaRoute.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    composable(CeliaRoute.Detail.route) { backStackEntry ->
        val perfumeId = backStackEntry.arguments?.getString("perfumeId") ?: catalog.first().id
        val perfume = catalog.find { it.id == perfumeId } ?: catalog.first()
        val perfumeReviews = reviewsMap[perfume.id].orEmpty()
        PerfumeDetailScreen(
            perfume = perfume,
            hasAllergyConflict = CeliaCatalogData.hasAllergenConflict(perfume, getPreferences().allergies),
            isFavorite = favoriteIds.contains(perfume.id),
            reviews = perfumeReviews,
            onBack = { navController.popBackStack() },
            onToggleFavorite = { onToggleFavorite(perfume.id) },
            onAddToCart = {
                onAddToCart(perfume)
                navController.navigate(CeliaRoute.Cart.route)
            },
            onAddReview = { rating, comment ->
                val updated = perfumeReviews + ReviewItem(
                    id = UUID.randomUUID().toString(),
                    author = getUserName(),
                    rating = rating,
                    comment = comment
                )
                reviewsMap[perfume.id] = updated
            }
        )
    }

    composable(CeliaRoute.About.route) {
        AboutScreen(onBack = { navController.popBackStack() })
    }
}