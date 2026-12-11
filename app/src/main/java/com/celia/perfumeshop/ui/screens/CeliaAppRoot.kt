package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.celia.perfumeshop.navigation.CeliaRoute
import com.celia.perfumeshop.navigation.celiaBottomNavItems
import com.celia.perfumeshop.navigation.celiaBottomNavRoutes
import com.celia.perfumeshop.navigation.celiaNavGraph
import com.celia.perfumeshop.ui.theme.*
import com.celia.perfumeshop.ui.viewmodel.CeliaAppViewModel

@Composable
fun CeliaAppRoot(vm: CeliaAppViewModel = viewModel()) {
    val navController = rememberNavController()
    val s = stringsFor(vm.appLanguage)

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.snackbarEvents.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = if (event.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.onAction?.invoke()
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = vm.currentUser != null && currentRoute in celiaBottomNavRoutes

    CeliaTheme(darkTheme = vm.isDarkTheme) {
    CompositionLocalProvider(
        LocalAppLanguage provides vm.appLanguage,
        LocalAppStrings provides s
    ) {
        Scaffold(
            containerColor = CeliaBackgroundWhite,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 0.dp
                    ) {
                        celiaBottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            val localizedLabel = when (item.route) {
                                CeliaRoute.Home.route -> s.navHome
                                CeliaRoute.Catalog.route -> s.navCatalog
                                CeliaRoute.Assistant.route -> s.navAi
                                CeliaRoute.Cart.route -> s.navCart
                                CeliaRoute.Profile.route -> s.navProfile
                                else -> ""
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (item.route == CeliaRoute.Home.route) {
                                        navController.navigate(CeliaRoute.Home.route) {
                                            popUpTo(CeliaRoute.Home.route) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    } else {
                                        navController.navigate(item.route) {
                                            popUpTo(CeliaRoute.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    val cartCount = vm.cartItems.sumOf { it.quantity }
                                    if (item.route == CeliaRoute.Cart.route && cartCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = CeliaVioletDeep,
                                                    contentColor = Color.White
                                                ) {
                                                    Text("$cartCount")
                                                }
                                            }
                                        ) {
                                            Icon(item.icon, contentDescription = localizedLabel)
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = localizedLabel)
                                    }
                                },
                                label = {
                                    Text(
                                        text = localizedLabel,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (vm.isDarkTheme) Color.White else CeliaVioletDeep,
                                    selectedTextColor = if (vm.isDarkTheme) Color.White else CeliaIndigoText,
                                    indicatorColor = if (vm.isDarkTheme) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.45f),
                                    unselectedIconColor = Color.White.copy(alpha = 0.85f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.85f)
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
                    catalog = vm.catalog,
                    deliveryCities = vm.deliveryCities,
                    isAuthenticated = { vm.currentUser != null },
                    isAdmin = { vm.currentUser?.isAdmin == true },
                    getCity = { vm.selectedCity },
                    onChangeCity = vm::changeCity,
                    getUserPhone = { vm.userPhone },
                    getUserDefaultAddress = { vm.userDefaultAddress },
                    onUpdateContactInfo = vm::updateContactInfo,
                    isDarkTheme = { vm.isDarkTheme },
                    onToggleDarkTheme = vm::toggleDarkTheme,
                    isCatalogLoading = { vm.isCatalogLoading },
                    catalogError = { vm.catalogError },
                    onRetryCatalog = vm::retryLoadCatalog,
                    getAllergies = { vm.userAllergies },
                    onToggleAllergy = vm::toggleAllergy,
                    favoriteIds = vm.favoriteIds,
                    cartItems = vm.cartItems,
                    orders = vm.orders,
                    allReviews = vm.allReviews,
                    chatMessages = vm.chatMessages,
                    isAiThinking = { vm.isAiThinking },
                    getUserName = { vm.currentUser?.fullName.orEmpty() },
                    getUserEmail = { vm.currentUser?.email.orEmpty() },
                    currentUserId = { vm.currentUser?.id.orEmpty() },
                    onChangeLanguage = vm::changeLanguage,
                    onSplashReady = vm::onSplashReady,
                    onLogin = vm::login,
                    onRegister = vm::register,
                    onResetPassword = vm::resetPassword,
                    onLogout = vm::logout,
                    onToggleFavorite = vm::toggleFavorite,
                    onAddToCart = vm::addToCart,
                    onChangeCartQty = vm::changeCartQty,
                    onRemoveCartItem = vm::removeCartItemWithUndo,
                    onFixCartStock = vm::fixCartStockIssues,
                    lastCreatedOrder = { vm.lastCreatedOrder },
                    onCheckout = vm::checkout,
                    onCancelOrder = vm::cancelOrder,
                    onSubmitReview = vm::submitReview,
                    onDeleteReview = vm::deleteReview,
                    onRefreshCatalog = vm::refreshCatalogAndOrders,
                    onSendAssistantPrompt = vm::sendAssistantPrompt,
                    onClearAssistantChat = vm::clearAssistantChat,
                    getInitialCatalogSection = { vm.pendingCatalogSection },
                    onConsumeInitialCatalogSection = vm::consumeInitialCatalogSection,
                    onOpenCatalogWithSection = { section ->
                        vm.openCatalogSection(section)
                        navController.navigate(CeliaRoute.Catalog.route) {
                            popUpTo(CeliaRoute.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    isRefreshing = { vm.isRefreshing },
                    onPullToRefresh = vm::pullToRefresh
                )
            }
        }
    }
    }
}
