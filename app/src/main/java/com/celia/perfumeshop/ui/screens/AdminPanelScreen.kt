package com.celia.perfumeshop.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.celia.perfumeshop.data.AdminAuditLogItem
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.data.PromoCodeItem
import com.celia.perfumeshop.data.ReviewItem
import com.celia.perfumeshop.data.remote.AdminStatsDto
import com.celia.perfumeshop.data.remote.CeliaRepository
import com.celia.perfumeshop.data.remote.ProductUpsertDto
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    catalog: List<Perfume>,
    allReviews: List<ReviewItem>,
    onBack: () -> Unit,
    onCatalogChanged: suspend () -> Unit,
    onDeleteReview: suspend (String) -> Unit
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(s.tabDashboard, s.tabProducts, s.tabOrders, s.tabPromos, s.tabAudit, s.tabReviews)

    var selectedPeriodDays by remember { mutableStateOf<Int?>(null) }
    var stats by remember { mutableStateOf(AdminStatsDto()) }
    var allOrders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    var promoCodes by remember { mutableStateOf<List<PromoCodeItem>>(emptyList()) }
    var auditLogs by remember { mutableStateOf<List<AdminAuditLogItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    var productToEdit by remember { mutableStateOf<Perfume?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Perfume?>(null) }
    var historyProduct by remember { mutableStateOf<Perfume?>(null) }
    var productHistoryLogs by remember { mutableStateOf<List<AdminAuditLogItem>>(emptyList()) }
    var isHistoryLoading by remember { mutableStateOf(false) }

    val refreshAdminData: () -> Unit = {
        scope.launch {
            isLoading = true
            try {
                val errors = mutableListOf<String>()

                runCatching { CeliaRepository.fetchAdminStats(days = selectedPeriodDays) }
                    .onSuccess { stats = it }
                    .onFailure { errors.add("Статистика: ${s.syncErrorText(it)}") }

                runCatching { CeliaRepository.fetchAllOrdersForAdmin() }
                    .onSuccess { allOrders = it }
                    .onFailure { errors.add("Заказы: ${s.syncErrorText(it)}") }

                runCatching { CeliaRepository.fetchPromoCodesAsAdmin() }
                    .onSuccess { promoCodes = it }
                    .onFailure { errors.add("Промокоды: ${s.syncErrorText(it)}") }

                runCatching { CeliaRepository.fetchAdminAuditLogs(limit = 60) }
                    .onSuccess { auditLogs = it }
                    .onFailure { errors.add("Журнал: ${s.syncErrorText(it)}") }

                runCatching { onCatalogChanged() }
                    .onFailure { errors.add("Каталог: ${s.syncErrorText(it)}") }

                if (errors.isNotEmpty()) {
                    statusBanner = errors.joinToString("\n")
                }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(selectedPeriodDays) {
        refreshAdminData()
    }

    if (historyProduct != null) {
        val targetProduct = historyProduct!!
        ProductHistoryDialog(
            productName = targetProduct.name,
            logs = productHistoryLogs,
            isLoading = isHistoryLoading,
            onDismiss = { historyProduct = null },
            onRestoreProduct = { logItem ->
                scope.launch {
                    runCatching { CeliaRepository.restoreProductSnapshot(logItem.id) }
                        .onSuccess { restored ->
                            statusBanner = "Товар «${restored.name}» восстановлен (${restored.priceKzt} ТГ, склад ${restored.stock})"
                            historyProduct = null
                            refreshAdminData()
                        }
                        .onFailure { err ->
                            statusBanner = "Ошибка восстановления: ${s.syncErrorText(err)}"
                        }
                }
            }
        )
    }

    if (showCreateDialog || productToEdit != null) {
        AdminProductEditorDialog(
            existing = productToEdit,
            onDismiss = {
                showCreateDialog = false
                productToEdit = null
            },
            onSaved = { msg ->
                showCreateDialog = false
                productToEdit = null
                statusBanner = msg
                refreshAdminData()
            }
        )
    }

    if (productToDelete != null) {
        val target = productToDelete!!
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text(s.deleteProductTitle) },
            text = { Text(s.deleteProductMsgFormat.format(target.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            runCatching {
                                CeliaRepository.deleteProductAsAdmin(target.id)
                                statusBanner = "${s.deleteBtn}: «${target.name}»"
                                productToDelete = null
                                refreshAdminData()
                            }.onFailure {
                                statusBanner = s.syncErrorText(it)
                                productToDelete = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.deleteBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
    ) {
        // Фирменная шапка Админ-панели
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CeliaHeaderGradient)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = s.adminPanelTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = s.adminPanelSub,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = refreshAdminData,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = s.a11yRefresh, tint = Color.White)
                }
            }
        }

        // Вкладки
        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 8.dp,
            containerColor = CeliaCardGray,
            contentColor = CeliaVioletDeep
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        if (statusBanner != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { statusBanner = null }
            ) {
                Text(
                    text = statusBanner!!,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = CeliaVioletDeep
            )
        }

        when (selectedTab) {
            0 -> if (isLoading && stats.totalProducts == 0) {
                AdminDashboardSkeleton()
            } else {
                AdminDashboardTab(
                    stats = stats,
                    catalog = catalog,
                    selectedPeriodDays = selectedPeriodDays,
                    onSelectPeriod = { selectedPeriodDays = it },
                    onBulkAdjustStock = { ids, delta ->
                        scope.launch {
                            runCatching { CeliaRepository.bulkAdjustStock(ids, delta) }
                                .onSuccess { updatedCount ->
                                    statusBanner = "${s.stockLabel} $updatedCount (Δ $delta)"
                                    refreshAdminData()
                                }
                                .onFailure { err ->
                                    statusBanner = "Ошибка обновления остатков: ${s.syncErrorText(err)}"
                                }
                        }
                    },
                    onEditProduct = { productToEdit = it },
                    onAddProduct = { showCreateDialog = true }
                )
            }

            1 -> AdminProductsTab(
                catalog = catalog,
                onAddClick = { showCreateDialog = true },
                onEditClick = { productToEdit = it },
                onHistoryClick = { perfume ->
                    historyProduct = perfume
                    isHistoryLoading = true
                    productHistoryLogs = emptyList()
                    scope.launch {
                        runCatching {
                            CeliaRepository.fetchAdminAuditLogs(entityType = "product", entityId = perfume.id, limit = 25)
                        }.onSuccess {
                            productHistoryLogs = it
                        }.onFailure { err ->
                            statusBanner = "Не удалось загрузить историю: ${s.syncErrorText(err)}"
                        }
                        isHistoryLoading = false
                    }
                },
                onDeleteClick = { productToDelete = it }
            )

            2 -> AdminOrdersTab(
                orders = allOrders,
                onChangeStatus = { order, nextStatus ->
                    scope.launch {
                        runCatching {
                            CeliaRepository.updateOrderStatusAsAdmin(order.dbId, nextStatus)
                            statusBanner = if (nextStatus == "Отменён") {
                                "Статус заказа ${order.id} → $nextStatus (товары возвращены на склад)"
                            } else {
                                "Статус заказа ${order.id} → $nextStatus"
                            }
                            refreshAdminData()
                        }.onFailure {
                            statusBanner = "Ошибка смены статуса: ${s.syncErrorText(it)}"
                        }
                    }
                }
            )

            3 -> AdminPromoCodesTab(
                promoCodes = promoCodes,
                onToggleActive = { promo, active ->
                    scope.launch {
                        runCatching { CeliaRepository.togglePromoCodeActive(promo.id, active) }
                            .onSuccess {
                                statusBanner = "Промокод ${promo.code} ${if (active) "включён" else "отключён"}"
                                refreshAdminData()
                            }
                            .onFailure { err ->
                                statusBanner = "Ошибка обновления промокода: ${s.syncErrorText(err)}"
                            }
                    }
                },
                onSaved = { msg ->
                    statusBanner = msg
                    refreshAdminData()
                },
                onDelete = { promo ->
                    scope.launch {
                        runCatching { CeliaRepository.deletePromoCodeAsAdmin(promo.id) }
                            .onSuccess {
                                statusBanner = "Промокод ${promo.code} удалён"
                                refreshAdminData()
                            }
                            .onFailure { err ->
                                statusBanner = "Ошибка удаления промокода: ${s.syncErrorText(err)}"
                            }
                    }
                }
            )

            4 -> AdminAuditLogTab(
                logs = auditLogs,
                onRestoreProduct = { logItem ->
                    scope.launch {
                        runCatching { CeliaRepository.restoreProductSnapshot(logItem.id) }
                            .onSuccess { restored ->
                                statusBanner = "Восстановлено для «${restored.name}» (${restored.priceKzt} ТГ)"
                                refreshAdminData()
                            }
                            .onFailure { err ->
                                statusBanner = "Ошибка восстановления: ${s.syncErrorText(err)}"
                            }
                    }
                }
            )

            5 -> AdminReviewsTab(
                reviews = allReviews,
                catalog = catalog,
                onDelete = { reviewId ->
                    scope.launch {
                        onDeleteReview(reviewId)
                        statusBanner = s.adminReviewDeleted
                    }
                }
            )
        }
    }
}

@Composable
private fun AdminDashboardTab(
    stats: AdminStatsDto,
    catalog: List<Perfume>,
    selectedPeriodDays: Int?,
    onSelectPeriod: (Int?) -> Unit,
    onBulkAdjustStock: (List<String>, Int) -> Unit,
    onEditProduct: (Perfume) -> Unit,
    onAddProduct: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var lowStockThreshold by remember { mutableIntStateOf(5) }
    val selectedProductIds = remember { mutableStateListOf<String>() }
    val lowStock = remember(catalog, lowStockThreshold) {
        catalog.filter { it.stock <= lowStockThreshold }.sortedBy { it.stock }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null to s.periodAll, 30 to s.period30d, 7 to s.period7d).forEach { (days, label) ->
                    FilterChip(
                        selected = selectedPeriodDays == days,
                        onClick = { onSelectPeriod(days) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = s.statRevenue,
                    value = "${stats.totalRevenueKzt} $cur",
                    subtitle = s.noCancelledSub,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = s.statOrders,
                    value = "${stats.totalOrders}",
                    subtitle = "${s.inProgressSub} ${stats.activeOrders}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = s.statAvgOrder,
                    value = "${stats.avgOrderKzt} $cur",
                    subtitle = s.noCancelledSub,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = s.statProducts,
                    value = "${stats.totalProducts}",
                    subtitle = "${s.lowStockSub} ${stats.lowStockProducts} • ${s.statUsers}: ${stats.totalUsers}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (stats.topProducts.isNotEmpty()) {
            item {
                Text(s.topProductsTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    stats.topProducts.forEachIndexed { idx, top ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. ${top.productName}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${top.totalQty} ${s.pcsUnit} • ${top.totalRevenueKzt} $cur",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CeliaVioletDeep
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onAddProduct,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(s.addPerfumeBtn, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        item {
            Text(
                text = s.stockControlTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CeliaTextPrimary
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(3, 5, 10, 20).forEach { threshold ->
                    FilterChip(
                        selected = lowStockThreshold == threshold,
                        onClick = { lowStockThreshold = threshold },
                        label = { Text("≤ $threshold ${s.pcsUnit}", fontSize = 12.sp) }
                    )
                }
            }
            if (selectedProductIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.selectedCountFormat.format(selectedProductIds.size), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    listOf(5 to "+5", 10 to "+10", -1 to "−1").forEach { (delta, label) ->
                        OutlinedButton(
                            onClick = {
                                val ids = selectedProductIds.toList()
                                selectedProductIds.clear()
                                onBulkAdjustStock(ids, delta)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(label, fontSize = 12.sp, color = CeliaVioletDeep)
                        }
                    }
                }
            }
        }

        items(lowStock, key = { it.id }) { item ->
            val checked = item.id in selectedProductIds
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditProduct(item) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            if (isChecked) selectedProductIds.add(item.id)
                            else selectedProductIds.remove(item.id)
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                        Text("${item.brand} • ${item.priceKzt} $cur", fontSize = 12.sp, color = CeliaTextSecondary)
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (item.stock <= 3) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = "${s.stockLabel} ${item.stock} ${s.pcsUnit}",
                            color = if (item.stock <= 3) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CeliaCardGray)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 12.sp, color = CeliaTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = CeliaTextSecondary)
        }
    }
}

@Composable
private fun AdminProductsTab(
    catalog: List<Perfume>,
    onAddClick: () -> Unit,
    onEditClick: (Perfume) -> Unit,
    onHistoryClick: (Perfume) -> Unit,
    onDeleteClick: (Perfume) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var query by remember { mutableStateOf("") }
    val filtered = remember(catalog, query) {
        if (query.isBlank()) catalog
        else catalog.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.brand.contains(query, ignoreCase = true) ||
                it.gender.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(s.searchCatalogPlaceholder, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaVioletDeep
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = CeliaVioletDeep,
                contentColor = Color.White,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить товар")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { perfume ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PerfumeImage(
                            perfume = perfume,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = perfume.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CeliaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${perfume.brand} • ${localizeGender(perfume.gender, lang)} • ${perfume.scentFamily}",
                                fontSize = 11.sp,
                                color = CeliaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${perfume.priceKzt} $cur  |  ${s.stockLabel} ${perfume.stock} ${s.pcsUnit}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onHistoryClick(perfume) }) {
                            Icon(Icons.Default.History, contentDescription = "История", tint = CeliaTextSecondary)
                        }
                        IconButton(onClick = { onEditClick(perfume) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteClick(perfume) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = CeliaOldPriceRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<OrderItem>,
    onChangeStatus: (OrderItem, String) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Все") }
    var cityFilter by remember { mutableStateOf("Все") }
    var dateDaysFilter by remember { mutableStateOf<Int?>(null) }
    var visibleLimit by remember { mutableIntStateOf(10) }
    var orderPendingCancel by remember { mutableStateOf<OrderItem?>(null) }

    val filterChoices = listOf("Все") + CeliaCatalogData.availableOrderStatuses
    val cityChoices = remember(orders) {
        listOf("Все") + orders.map { it.deliveryCity }.filter { it.isNotBlank() }.distinct()
    }

    val filteredOrders = remember(orders, searchQuery, statusFilter, cityFilter, dateDaysFilter) {
        val cutoff = dateDaysFilter?.let { Instant.now().minus(it.toLong(), ChronoUnit.DAYS) }
        orders.filter { order ->
            val matchesStatus = statusFilter == "Все" || order.status == statusFilter
            val matchesCity = cityFilter == "Все" || order.deliveryCity.equals(cityFilter, ignoreCase = true)
            val matchesDate = cutoff == null || runCatching {
                Instant.parse(order.createdAtIso).isAfter(cutoff)
            }.getOrDefault(true)
            val q = searchQuery.trim()
            val matchesQuery = q.isBlank() ||
                order.id.contains(q, ignoreCase = true) ||
                order.customerName.contains(q, ignoreCase = true) ||
                order.customerEmail.contains(q, ignoreCase = true) ||
                order.recipientName.contains(q, ignoreCase = true) ||
                order.recipientPhone.contains(q, ignoreCase = true) ||
                order.itemsSummary.contains(q, ignoreCase = true)
            matchesStatus && matchesCity && matchesDate && matchesQuery
        }
    }

    val pagedOrders = remember(filteredOrders, visibleLimit) {
        filteredOrders.take(visibleLimit)
    }

    if (orderPendingCancel != null) {
        val target = orderPendingCancel!!
        AlertDialog(
            onDismissRequest = { orderPendingCancel = null },
            title = { Text(s.cancelOrderAdminTitleFormat.format(target.id)) },
            text = { Text(s.cancelOrderAdminMsgFormat.format(target.itemsSummary)) },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeStatus(target, "Отменён")
                        orderPendingCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.cancelOrderConfirm, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderPendingCancel = null }) {
                    Text(s.backBtn)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                visibleLimit = 10
            },
            placeholder = { Text(s.searchOrdersPlaceholder, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CeliaCardGray,
                focusedContainerColor = CeliaCardGray,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = CeliaVioletDeep
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterChoices.forEach { st ->
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st; visibleLimit = 10 },
                    label = { Text(localizeOrderStatus(st, lang), fontSize = 12.sp) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(null to s.periodAll, 7 to s.period7d, 30 to s.period30d).forEach { (days, label) ->
                FilterChip(
                    selected = dateDaysFilter == days,
                    onClick = { dateDaysFilter = days; visibleLimit = 10 },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
            cityChoices.forEach { city ->
                FilterChip(
                    selected = cityFilter == city,
                    onClick = { cityFilter = city; visibleLimit = 10 },
                    label = { Text(city, fontSize = 11.sp) }
                )
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(s.noOrdersFilter, color = CeliaTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pagedOrders, key = { it.dbId.ifBlank { it.id } }) { order ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${order.id} • ${order.dateText}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = CeliaTextPrimary
                                )
                                Text(
                                    text = "${order.totalKzt} $cur",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = CeliaVioletDeep
                                )
                            }

                            if (order.customerName.isNotBlank() || order.customerEmail.isNotBlank() || order.recipientName.isNotBlank() || order.recipientPhone.isNotBlank()) {
                                val customerInfo = buildString {
                                    val name = order.recipientName.ifBlank { order.customerName }
                                    if (name.isNotBlank()) append(name)
                                    if (order.recipientPhone.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append(order.recipientPhone)
                                    }
                                    if (order.customerEmail.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append(order.customerEmail)
                                    }
                                }
                                Text(
                                    text = "${s.customerLabel}: $customerInfo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CeliaIndigoText
                                )
                            }

                            Text(
                                text = "${s.deliveryLabel} ${localizeDeliveryMethod(order.deliveryMethod, lang)} (${order.deliveryCity}, ${order.deliveryAddress})",
                                fontSize = 12.sp,
                                color = CeliaTextSecondary
                            )
                            Text(
                                text = "${s.paymentLabel} ${localizePaymentMethod(order.paymentMethod, lang)}",
                                fontSize = 12.sp,
                                color = CeliaTextSecondary
                            )
                            Text(
                                text = order.itemsSummary,
                                fontSize = 12.sp,
                                color = CeliaTextPrimary
                            )
                            if (order.discountKzt > 0) {
                                Text(
                                    text = "${s.summaryDiscountLabel}: −${order.discountKzt} $cur${if (!order.promoCode.isNullOrBlank()) " (${order.promoCode})" else ""}",
                                    fontSize = 11.sp,
                                    color = CeliaSuccessGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (order.comment.isNotBlank()) {
                                Text(
                                    text = "${s.commentLabel}: ${order.comment}",
                                    fontSize = 11.sp,
                                    color = CeliaTextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(s.changeOrderStatusLabel, fontSize = 11.sp, color = CeliaTextSecondary)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CeliaCatalogData.availableOrderStatuses.forEach { st ->
                                    val isCurrent = order.status == st
                                    AssistChip(
                                        onClick = {
                                            if (!isCurrent && order.dbId.isNotBlank()) {
                                                if (st == "Отменён") {
                                                    orderPendingCancel = order
                                                } else {
                                                    onChangeStatus(order, st)
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = localizeOrderStatus(st, lang),
                                                fontSize = 11.sp,
                                                color = if (isCurrent) Color.White else CeliaTextPrimary
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (isCurrent) CeliaVioletDeep else CeliaBackgroundWhite,
                                            labelColor = if (isCurrent) Color.White else CeliaTextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredOrders.size > pagedOrders.size) {
                    item {
                        OutlinedButton(
                            onClick = { visibleLimit += 10 },
                            modifier = Modifier.fillMaxWidth(),
                            shape = CircleShape
                        ) {
                            Text(s.showMoreFormat.format(filteredOrders.size - pagedOrders.size), color = CeliaVioletDeep)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReviewsTab(
    reviews: List<ReviewItem>,
    catalog: List<Perfume>,
    onDelete: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val productNames = remember(catalog) { catalog.associate { it.id to it.name } }
    var reviewToDelete by remember { mutableStateOf<ReviewItem?>(null) }

    if (reviewToDelete != null) {
        val target = reviewToDelete!!
        AlertDialog(
            onDismissRequest = { reviewToDelete = null },
            title = { Text(s.deleteReviewTitle) },
            text = { Text(s.deleteReviewMsgFormat.format(target.author)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target.id)
                        reviewToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.deleteBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewToDelete = null }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (reviews.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(s.noReviewsAdmin, color = CeliaTextSecondary)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(reviews, key = { it.id }) { rev ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = productNames[rev.productId] ?: "Аромат",
                            fontSize = 11.sp,
                            color = CeliaVioletDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rev.author, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (rev.dateText.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("• ${rev.dateText}", fontSize = 11.sp, color = CeliaTextSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            repeat(rev.rating) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaStarGold, modifier = Modifier.size(14.dp))
                            }
                        }
                        if (rev.isVerifiedPurchase) {
                            Text(
                                text = "✓ ${s.verifiedPurchaseBadge}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CeliaSuccessGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rev.comment, fontSize = 12.sp, color = CeliaTextSecondary)
                    }
                    IconButton(onClick = { reviewToDelete = rev }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить отзыв", tint = CeliaOldPriceRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProductEditorDialog(
    existing: Perfume?,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var brand by remember { mutableStateOf(existing?.brand ?: "Maison Celia") }
    var gender by remember { mutableStateOf(existing?.gender ?: "Унисекс") }
    var scentFamily by remember { mutableStateOf(existing?.scentFamily ?: "Древесные") }
    var priceText by remember { mutableStateOf(existing?.priceKzt?.toString() ?: "34900") }
    var oldPriceText by remember { mutableStateOf(existing?.oldPriceKzt?.toString() ?: "") }
    var stockText by remember { mutableStateOf(existing?.stock?.toString() ?: "15") }
    var volumeText by remember { mutableStateOf(existing?.volumeMl?.toString() ?: "50") }
    var season by remember { mutableStateOf(existing?.season ?: "Всесезонный") }
    var intensity by remember { mutableStateOf(existing?.intensity ?: "Средняя") }
    var longevity by remember { mutableStateOf(existing?.longevity ?: "Высокая (8–12 ч)") }
    var notesText by remember { mutableStateOf(existing?.notes?.joinToString(", ") ?: "Сандал, Бергамот, Амбра") }
    var tagsText by remember {
        mutableStateOf(
            existing?.characterTags?.joinToString(", ")
                ?: "универсальный подарок, стильный, современный"
        )
    }
    var description by remember {
        mutableStateOf(
            existing?.description
                ?: "Авторская парфюмерная композиция бутика Celia."
        )
    }
    val selectedAllergens = remember {
        mutableStateListOf<String>().apply { addAll(existing?.allergens.orEmpty()) }
    }
    var isPremium by remember { mutableStateOf(existing?.isPremium ?: false) }
    var isNew by remember { mutableStateOf(existing?.isNew ?: true) }
    var isBestSeller by remember { mutableStateOf(existing?.isBestSeller ?: false) }
    var localDrawable by remember {
        mutableStateOf(existing?.localDrawableName ?: "perfume_velvet_rose")
    }
    var uploadedImageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isUploadingPhoto = true
                errorText = null
                runCatching {
                    val mime = context.contentResolver.getType(uri).orEmpty()
                    val ext = when {
                        "png" in mime -> "png"
                        "webp" in mime -> "webp"
                        else -> "jpg"
                    }
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Не удалось прочитать выбранный файл")
                    CeliaRepository.uploadProductImage(bytes, ext)
                }.onSuccess { publicUrl ->
                    uploadedImageUrl = publicUrl
                }.onFailure { err ->
                    errorText = "Ошибка загрузки фото в Storage: ${s.syncErrorText(err)}"
                }
                isUploadingPhoto = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (existing == null) s.adminNewPerfumeTitle else s.adminEditPerfumeTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorText != null) {
                    Text(errorText!!, color = CeliaOldPriceRed, fontSize = 12.sp)
                }

                // Загрузка фото в Supabase Storage
                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    enabled = !isUploadingPhoto,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = CeliaVioletDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isUploadingPhoto) s.adminUploadingPhoto
                        else if (uploadedImageUrl.isNotBlank()) s.adminPhotoUploaded
                        else s.adminUploadPhotoBtn
                    )
                }

                if (uploadedImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = uploadedImageUrl,
                        contentDescription = "Превью",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.adminFieldName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text(s.adminFieldBrand) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text(s.adminFieldPrice) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = oldPriceText,
                        onValueChange = { oldPriceText = it.filter(Char::isDigit) },
                        label = { Text(s.adminFieldOldPrice) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter(Char::isDigit) },
                        label = { Text(s.adminFieldStock) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = volumeText,
                        onValueChange = { volumeText = it.filter(Char::isDigit) },
                        label = { Text(s.adminFieldVolume) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(s.adminFieldGender, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CeliaCatalogData.availableGenders.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g, fontSize = 12.sp) }
                        )
                    }
                }

                Text(s.adminFieldFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CeliaCatalogData.availableFamilies.forEach { fam ->
                        FilterChip(
                            selected = scentFamily == fam,
                            onClick = { scentFamily = fam },
                            label = { Text(fam, fontSize = 12.sp) }
                        )
                    }
                }

                Text(s.adminFieldSeasonIntensity, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CeliaCatalogData.availableSeasons.forEach { s ->
                        FilterChip(
                            selected = season == s,
                            onClick = { season = s },
                            label = { Text(s, fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CeliaCatalogData.availableIntensities.forEach { ints ->
                        FilterChip(
                            selected = intensity == ints,
                            onClick = { intensity = ints },
                            label = { Text(ints, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = longevity,
                    onValueChange = { longevity = it },
                    label = { Text(s.adminFieldLongevity) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text(s.adminFieldNotes) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text(s.adminFieldAiTags) },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(s.adminFieldAllergens, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CeliaCatalogData.availableAllergens.forEach { alg ->
                        val active = alg in selectedAllergens
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedAllergens.remove(alg) else selectedAllergens.add(alg)
                            },
                            label = { Text(alg, fontSize = 11.sp) }
                        )
                    }
                }

                if (uploadedImageUrl.isBlank()) {
                    Text(s.adminFieldFallbackCover, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CeliaCatalogData.localDrawableChoices.forEach { (resKey, label) ->
                            FilterChip(
                                selected = localDrawable == resKey,
                                onClick = { localDrawable = resKey },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.adminFieldDescription) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isNew, onCheckedChange = { isNew = it })
                    Text(s.adminFlagNew, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Checkbox(checked = isBestSeller, onCheckedChange = { isBestSeller = it })
                    Text(s.adminFlagBest, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Checkbox(checked = isPremium, onCheckedChange = { isPremium = it })
                    Text(s.adminFlagPremium, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && !isUploadingPhoto,
                onClick = {
                    val cleanName = name.trim()
                    val price = priceText.toIntOrNull()
                    val oldPrice = oldPriceText.toIntOrNull()
                    if (cleanName.isBlank() || price == null || price <= 0) {
                        errorText = s.adminErrNamePrice
                        return@Button
                    }
                    if (oldPrice != null && oldPrice < price) {
                        errorText = s.adminErrOldPriceLow
                        return@Button
                    }

                    val dto = ProductUpsertDto(
                        name = cleanName,
                        brand = brand.trim().ifBlank { "Maison Celia" },
                        gender = gender,
                        category = gender,
                        scentFamily = scentFamily,
                        description = description.trim(),
                        characterTags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                        priceKzt = price,
                        oldPriceKzt = oldPrice,
                        volumeMl = volumeText.toIntOrNull()?.coerceAtLeast(5) ?: 50,
                        notes = notesText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                        allergens = selectedAllergens.toList(),
                        longevity = longevity.trim().ifBlank { "Средняя (5–7 ч)" },
                        season = season,
                        intensity = intensity,
                        isPremium = isPremium,
                        isNew = isNew,
                        isBestseller = isBestSeller,
                        stock = stockText.toIntOrNull()?.coerceAtLeast(0) ?: 10,
                        imageUrl = uploadedImageUrl.trim().takeIf { it.isNotBlank() },
                        localDrawableName = localDrawable,
                        isActive = existing?.isActive ?: true
                    )

                    scope.launch {
                        isSaving = true
                        errorText = null
                        runCatching {
                            if (existing == null) {
                                CeliaRepository.createProductAsAdmin(dto)
                                s.adminProductAddedFormat.format(cleanName)
                            } else {
                                CeliaRepository.updateProductAsAdmin(existing.id, dto)
                                s.adminProductUpdatedFormat.format(cleanName)
                            }
                        }.onSuccess { msg ->
                            isSaving = false
                            onSaved(msg)
                        }.onFailure { err ->
                            isSaving = false
                            errorText = "Ошибка сохранения: ${s.syncErrorText(err)}"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
            ) {
                Text(if (isSaving) s.adminSaving else s.saveBtn, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(s.cancelBtn)
            }
        }
    )
}
