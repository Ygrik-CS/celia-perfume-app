package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.DeliveryCityInfo
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    perfumes: List<Perfume>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenPerfume: (String) -> Unit,
    onOpenCatalog: () -> Unit = {}
) {
    val s = LocalAppStrings.current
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(s.favoritesTitle, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("${s.productsCountPrefix} ${perfumes.size}", fontSize = 12.sp, color = CeliaTextSecondary)
        Spacer(modifier = Modifier.height(14.dp))

        if (perfumes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = CeliaLavenderMain,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(s.favoritesEmpty, color = CeliaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(s.favoritesEmptyHint, color = CeliaTextSecondary, fontSize = 13.sp)
                    Button(
                        onClick = onOpenCatalog,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                    ) {
                        Text(s.goToCatalogBtn, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            val cols = adaptiveGridColumns()
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    isAdmin: Boolean,
    selectedCity: String,
    onChangeCity: (String) -> Unit,
    deliveryCities: List<DeliveryCityInfo>,
    userPhone: String,
    userDefaultAddress: String,
    onUpdateContactInfo: (String, String) -> Unit,
    isDarkTheme: Boolean,
    favoritesCount: Int,
    allergies: Set<String>,
    catalog: List<Perfume>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleAllergy: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenAdmin: () -> Unit,
    orders: List<OrderItem>
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var showCityPicker by remember { mutableStateOf(false) }
    var showDeliveryAndContactDialog by remember { mutableStateOf(false) }
    var showAllergiesDialog by remember { mutableStateOf(false) }

    val activeOrder = remember(orders) {
        orders.firstOrNull { it.status !in listOf("Доставлен", "Отменён") }
    }

    if (showCityPicker) {
        DeliveryCityPickerDialog(
            cities = deliveryCities,
            currentCityCanonical = selectedCity,
            onSelectCity = onChangeCity,
            onDismiss = { showCityPicker = false }
        )
    }

    if (showDeliveryAndContactDialog) {
        var phoneDraft by remember { mutableStateOf(userPhone) }
        var addressDraft by remember { mutableStateOf(userDefaultAddress) }
        AlertDialog(
            onDismissRequest = { showDeliveryAndContactDialog = false },
            title = { Text(s.addressesAndDeliveryMenu, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CeliaCardGray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showCityPicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.cityLabel}: ${localizeCityName(selectedCity, lang)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CeliaTextPrimary
                            )
                            Text(
                                text = s.changeOrderCityAction,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CeliaVioletDeep
                            )
                        }
                    }
                    OutlinedTextField(
                        value = phoneDraft,
                        onValueChange = { phoneDraft = it },
                        label = { Text(s.recipientPhoneLabel) },
                        placeholder = { Text(s.phonePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = addressDraft,
                        onValueChange = { addressDraft = it },
                        label = { Text(s.defaultAddressLabel) },
                        placeholder = { Text(s.addressPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateContactInfo(phoneDraft, addressDraft)
                        showDeliveryAndContactDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text(s.saveBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeliveryAndContactDialog = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (showAllergiesDialog) {
        AlertDialog(
            onDismissRequest = { showAllergiesDialog = false },
            title = { Text(s.myPreferencesMenu, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(s.allergiesHint, fontSize = 12.sp, color = CeliaTextSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CeliaCatalogData.availableAllergens.forEach { alg ->
                            FilterChip(
                                selected = alg in allergies,
                                onClick = { onToggleAllergy(alg) },
                                label = { Text(localizeAllergen(alg, lang), fontSize = 12.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllergiesDialog = false }) {
                    Text(s.closeBtn, color = CeliaVioletDeep, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
    ) {
        AdaptiveContentContainer(maxWidth = 680.dp) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CeliaBackgroundWhite)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Шапка профиля: Профиль + Имя + [Изменить]
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.navProfile,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = CeliaIndigoText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CeliaLavenderLight.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = CeliaVioletDeep)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = userName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = CeliaIndigoText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isAdmin) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(shape = CircleShape, color = CeliaVioletDeep) {
                                            Text(
                                                text = s.adminBadge,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "$userEmail • ${localizeCityName(selectedCity, lang)}",
                                    fontSize = 12.sp,
                                    color = CeliaTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = CeliaLavenderLight.copy(alpha = 0.38f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showDeliveryAndContactDialog = true }
                        ) {
                            Text(
                                text = s.changeOrderCityAction,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CeliaIndigoText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CeliaVioletDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAdmin() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.adminCardTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = s.adminCardSub,
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Быстрые плитки: Мои заказы и Избранное
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileQuickTile(
                        icon = Icons.Outlined.ShoppingBag,
                        title = s.myOrdersMenu,
                        count = orders.size,
                        onClick = onOpenOrders,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileQuickTile(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = s.favoritesMenu,
                        count = favoritesCount,
                        onClick = onOpenFavorites,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Блок активного заказа или компактная строка если заказов нет
            item {
                if (activeOrder != null) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CeliaLavenderLight.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrders() }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${s.activeOrderTitle} • ${activeOrder.id}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = CeliaIndigoText
                                )
                                Text(
                                    text = localizeOrderStatus(activeOrder.status, lang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CeliaVioletDeep
                                )
                            }
                            OrderTrackingBar(status = activeOrder.status, lang = lang)
                            Text(
                                text = s.expectedDeliveryFormat.format(estimateDeliveryWindow(activeOrder, lang)),
                                fontSize = 11.sp,
                                color = CeliaTextSecondary
                            )
                        }
                    }
                } else if (orders.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.noOrdersCompact, fontSize = 13.sp, color = CeliaTextSecondary)
                            Surface(
                                shape = CircleShape,
                                color = CeliaVioletDeep,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onOpenCatalog() }
                            ) {
                                Text(
                                    text = s.toCatalogShort,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ПОКУПКИ
            item { ProfileSectionHeader(s.sectionPurchases) }
            item {
                ProfileHubRow(
                    icon = Icons.Outlined.ShoppingBag,
                    title = s.myOrdersMenu,
                    subtitle = "${orders.size}",
                    onClick = onOpenOrders
                )
            }
            item {
                ProfileHubRow(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = s.favoritesMenu,
                    subtitle = "$favoritesCount",
                    onClick = onOpenFavorites
                )
            }

            // МОИ ДАННЫЕ
            item { ProfileSectionHeader(s.sectionMyData) }
            item {
                ProfileHubRow(
                    icon = Icons.Outlined.Person,
                    title = s.profileAndContactsMenu,
                    subtitle = userPhone.ifBlank { userEmail },
                    onClick = { showDeliveryAndContactDialog = true }
                )
            }
            item {
                val addrSummary = listOf(
                    localizeCityName(selectedCity, lang),
                    userDefaultAddress.takeIf { it.isNotBlank() }
                ).filterNotNull().joinToString(" • ")
                ProfileHubRow(
                    icon = Icons.Outlined.LocationOn,
                    title = s.deliveryAddressesMenu,
                    subtitle = addrSummary,
                    onClick = { showDeliveryAndContactDialog = true }
                )
            }

            // ПЕРСОНАЛИЗАЦИЯ
            item { ProfileSectionHeader(s.sectionPersonalization) }
            item {
                val allergySub = if (allergies.isEmpty()) s.allergiesEmptyMenu
                else allergies.joinToString { localizeAllergen(it, lang) }
                ProfileHubRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = s.myPreferencesMenu,
                    subtitle = allergySub,
                    onClick = { showAllergiesDialog = true }
                )
            }

            // Настройки
            item {
                ProfileHubRow(
                    icon = Icons.Outlined.Settings,
                    title = s.settingsMenu,
                    subtitle = "${if (isDarkTheme) s.darkThemeLabel else s.lightThemeLabel} • ${lang.displayName}",
                    onClick = onOpenSettings
                )
            }
        }
        }
    }
}

@Composable
fun MyOrdersScreen(
    orders: List<OrderItem>,
    catalog: List<Perfume>,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onCancelOrder: suspend (String) -> Unit,
    onOpenPerfume: (String) -> Unit,
    onOpenCatalog: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var orderToCancel by remember { mutableStateOf<OrderItem?>(null) }
    var isCancelling by remember { mutableStateOf(false) }

    val purchasedPerfumes = remember(orders, catalog) {
        val validOrders = orders.filter { it.status != "Отменён" }
        catalog.filter { p -> validOrders.any { o -> o.itemsSummary.contains(p.name, ignoreCase = true) } }
    }

    if (orderToCancel != null) {
        val target = orderToCancel!!
        AlertDialog(
            onDismissRequest = { if (!isCancelling) orderToCancel = null },
            title = { Text(s.cancelOrderDialogTitle) },
            text = { Text("${target.id}: ${s.cancelOrderDialogMessage}") },
            confirmButton = {
                Button(
                    enabled = !isCancelling,
                    onClick = {
                        scope.launch {
                            isCancelling = true
                            runCatching { onCancelOrder(target.dbId) }
                            isCancelling = false
                            orderToCancel = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.cancelOrderConfirm, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(enabled = !isCancelling, onClick = { orderToCancel = null }) {
                    Text(s.cancelOrderDismiss)
                }
            }
        )
    }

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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(s.myOrdersMenu, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(s.ordersTabLabel, s.purchasedTabLabel).forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Surface(
                    shape = CircleShape,
                    color = if (active) CeliaVioletDeep else CeliaCardGray,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { selectedTab = idx }
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) Color.White else CeliaTextPrimary,
                        modifier = Modifier.padding(vertical = 10.dp),
                        maxLines = 1,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            if (orders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.noOrdersCompact, color = CeliaTextSecondary, fontSize = 14.sp)
                        Button(
                            onClick = onOpenCatalog,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                        ) {
                            Text(s.goToCatalogBtn, color = Color.White)
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(orders, key = { it.dbId.ifBlank { it.id } }) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${order.id} • ${order.dateText}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = CeliaTextPrimary)
                                    Text(
                                        text = localizeOrderStatus(order.status, lang),
                                        color = if (order.status == "Отменён") CeliaOldPriceRed else CeliaSuccessGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                OrderTrackingBar(status = order.status, lang = lang)

                                if (order.status !in listOf("Доставлен", "Отменён")) {
                                    Text(
                                        text = s.expectedDeliveryFormat.format(estimateDeliveryWindow(order, lang)),
                                        fontSize = 11.sp,
                                        color = CeliaVioletDeep,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Text(
                                    text = "${localizeDeliveryMethod(order.deliveryMethod, lang)} • ${localizeCityName(order.deliveryCity, lang)}, ${order.deliveryAddress}",
                                    fontSize = 11.sp,
                                    color = CeliaTextSecondary
                                )
                                Text(
                                    text = "${s.paymentLabel} ${localizePaymentMethod(order.paymentMethod, lang)}${if (order.recipientPhone.isNotBlank()) " • ${order.recipientPhone}" else ""}",
                                    fontSize = 11.sp,
                                    color = CeliaTextSecondary
                                )
                                Text(order.itemsSummary, fontSize = 12.sp, color = CeliaTextPrimary)
                                if (order.comment.isNotBlank()) {
                                    Text("${s.commentLabel}: ${order.comment}", fontSize = 11.sp, color = CeliaTextSecondary)
                                }
                                if (order.discountKzt > 0) {
                                    Text(
                                        text = "${s.summaryDiscountLabel}: −${order.discountKzt} $cur${if (!order.promoCode.isNullOrBlank()) " (${order.promoCode})" else ""}",
                                        fontSize = 11.sp,
                                        color = CeliaSuccessGreen,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${order.totalKzt} $cur", fontWeight = FontWeight.Bold, color = CeliaVioletDeep, fontSize = 14.sp)
                                    if (order.status in listOf("Оформлен", "В обработке") && order.dbId.isNotBlank()) {
                                        TextButton(
                                            onClick = { orderToCancel = order },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(s.cancelOrderBtn, color = CeliaOldPriceRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (purchasedPerfumes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = s.noPurchasedYet,
                            color = CeliaTextSecondary,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = onOpenCatalog,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                        ) {
                            Text(s.goToCatalogBtn, color = Color.White)
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(purchasedPerfumes, key = { it.id }) { perfume ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPerfume(perfume.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PerfumeImage(
                                    perfume = perfume,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(perfume.brand, fontSize = 11.sp, color = CeliaTextSecondary)
                                    Text(perfume.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = CeliaVioletDeep,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onOpenPerfume(perfume.id) }
                                ) {
                                    Text(
                                        text = s.leaveReviewShort,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    userName: String,
    userEmail: String,
    userPhone: String,
    userDefaultAddress: String,
    selectedCity: String,
    isDarkTheme: Boolean,
    onBack: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeCity: (String) -> Unit,
    onUpdateContactInfo: (String, String) -> Unit,
    onResetPassword: suspend (String) -> Unit,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var showContactDialog by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showSupportSection by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    if (showContactDialog) {
        var phoneDraft by remember { mutableStateOf(userPhone) }
        var addressDraft by remember { mutableStateOf(userDefaultAddress) }
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text(s.personalDataMenu, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("$userName • $userEmail", fontSize = 12.sp, color = CeliaTextSecondary)
                    OutlinedTextField(
                        value = phoneDraft,
                        onValueChange = { phoneDraft = it },
                        label = { Text(s.recipientPhoneLabel) },
                        placeholder = { Text(s.phonePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = addressDraft,
                        onValueChange = { addressDraft = it },
                        label = { Text(s.defaultAddressLabel) },
                        placeholder = { Text(s.addressPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateContactInfo(phoneDraft, addressDraft)
                        showContactDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text(s.saveBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (showResetPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showResetPasswordDialog = false },
            title = { Text(s.changePasswordDialogTitle, fontWeight = FontWeight.Bold) },
            text = { Text(s.changePasswordDialogMsgFormat.format(userEmail)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetPasswordDialog = false
                        scope.launch {
                            runCatching { onResetPassword(userEmail) }
                                .onSuccess { statusMessage = s.changePasswordSentMsg }
                                .onFailure { err -> statusMessage = s.syncErrorText(err) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text(s.sendBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPasswordDialog = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(s.logoutConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(s.logoutConfirmMsg) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.logoutConfirmBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CeliaCardGray)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(s.settingsMenu, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
            }
        }

        if (statusMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaLavenderLight.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusMessage!!,
                        fontSize = 12.sp,
                        color = CeliaIndigoText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item { ProfileSectionHeader(s.settingsAppearanceSection) }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CeliaCardGray,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.appThemeLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CeliaTextPrimary)
                        Text(if (isDarkTheme) s.darkThemeLabel else s.lightThemeLabel, fontSize = 11.sp, color = CeliaTextSecondary)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { onToggleDarkTheme() },
                        colors = SwitchDefaults.colors(checkedTrackColor = CeliaVioletDeep)
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CeliaCardGray,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.languageMenuLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CeliaTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { appLangItem ->
                            val selected = appLangItem == lang
                            Surface(
                                shape = CircleShape,
                                color = if (selected) CeliaVioletDeep else CeliaBackgroundWhite,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { onChangeLanguage(appLangItem) }
                            ) {
                                Text(
                                    text = appLangItem.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else CeliaTextPrimary,
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { ProfileSectionHeader(s.settingsAccountSection) }

        item {
            ProfileHubRow(
                icon = Icons.Outlined.Person,
                title = s.personalDataMenu,
                subtitle = "$userName • $userEmail",
                onClick = { showContactDialog = true }
            )
        }
        item {
            ProfileHubRow(
                icon = Icons.Outlined.LockReset,
                title = s.changePasswordMenu,
                onClick = { showResetPasswordDialog = true }
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showLogoutDialog = true },
                shape = RoundedCornerShape(14.dp),
                color = CeliaOldPriceRed.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = CeliaOldPriceRed, modifier = Modifier.size(20.dp))
                    Text(s.logoutMenu, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CeliaOldPriceRed)
                }
            }
        }

        item { ProfileSectionHeader(s.sectionHelpAndInfo) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileHubRow(
                    icon = Icons.AutoMirrored.Outlined.HelpOutline,
                    title = s.supportSectionTitle,
                    onClick = { showSupportSection = !showSupportSection }
                )
                if (showSupportSection) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(s.supportContactsText, fontSize = 12.sp, color = CeliaTextPrimary, fontWeight = FontWeight.Medium)
                            Text(s.deliveryRulesText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 16.sp)
                            Text(s.returnRulesText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
        item {
            ProfileHubRow(
                icon = Icons.Outlined.Info,
                title = s.aboutMenu,
                onClick = onOpenAbout
            )
        }
    }
}

private fun estimateDeliveryWindow(order: OrderItem, lang: AppLanguage): String {
    return when (order.deliveryMethod) {
        "pickup" -> when (lang) {
            AppLanguage.KZ -> "бүгін 10:00–20:00"
            AppLanguage.EN -> "today 10:00–20:00"
            AppLanguage.RU -> "сегодня 10:00–20:00"
        }
        "kz_post" -> when (lang) {
            AppLanguage.KZ -> "3–7 күн"
            AppLanguage.EN -> "3–7 days"
            AppLanguage.RU -> "3–7 дней"
        }
        else -> when (lang) {
            AppLanguage.KZ -> "1–2 күн"
            AppLanguage.EN -> "1–2 days"
            AppLanguage.RU -> "1–2 дня"
        }
    }
}

@Composable
private fun ProfileSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = CeliaTextSecondary,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    )
}

@Composable
private fun ProfileQuickTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CeliaCardGray,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = CeliaVioletDeep, modifier = Modifier.size(20.dp))
                Text(
                    text = "$count",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CeliaVioletDeep
                )
            }
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CeliaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileHubRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = CeliaCardGray
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = CeliaVioletDeep, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CeliaTextPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = CeliaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CeliaLavenderMain)
        }
    }
}

@Composable
private fun OrderTrackingBar(status: String, lang: AppLanguage) {
    if (status == "Отменён") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(CeliaOldPriceRed.copy(alpha = 0.5f))
        )
        return
    }
    val steps = listOf("Оформлен", "В обработке", "Отправлен", "Доставлен")
    val currentStep = steps.indexOf(status).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, stepKey ->
            val reached = idx <= currentStep
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (reached) CeliaVioletDeep else CeliaLavenderMain.copy(alpha = 0.35f))
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = localizeOrderStatus(stepKey, lang),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (reached) CeliaVioletDeep else CeliaTextSecondary,
                    fontWeight = if (idx == currentStep) FontWeight.Bold else FontWeight.Normal
                )
            }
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
    val s = LocalAppStrings.current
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(s.aboutTitle, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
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
                    s.aboutDescription,
                    fontSize = 13.sp,
                    color = CeliaTextSecondary,
                    lineHeight = 19.sp
                )
                Text(
                    s.authorsLine,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CeliaTextPrimary
                )
                Text(
                    "com.celia.perfumeshop • Satbayev University",
                    fontSize = 12.sp,
                    color = CeliaTextSecondary
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.supportSectionTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaIndigoText)
                Text(s.supportContactsText, fontSize = 12.sp, color = CeliaTextPrimary, fontWeight = FontWeight.Medium)
                Text(s.deliveryRulesText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 17.sp)
                Text(s.returnRulesText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 17.sp)
            }
        }
    }
}
