package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.CartItem
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.ui.theme.*

@Composable
fun CartScreen(
    items: List<CartItem>,
    onBack: () -> Unit,
    onChangeQty: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onFixStockIssues: () -> Unit,
    onOpenCatalog: () -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    val total = items.sumOf { it.perfume.priceKzt * it.quantity }
    val itemsOriginalTotal = items.sumOf { (it.perfume.oldPriceKzt ?: it.perfume.priceKzt) * it.quantity }
    val saleDiscount = (itemsOriginalTotal - total).coerceAtLeast(0)
    val hasStockIssues = items.any { !it.perfume.isActive || it.perfume.stock <= 0 || it.quantity > it.perfume.stock }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
            }
            Text(s.cartTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = CeliaLavenderMain,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(s.cartEmpty, color = CeliaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(s.cartEmptyHint, color = CeliaTextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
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
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.perfume.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                PerfumeImage(
                                    perfume = item.perfume,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.perfume.brand, fontSize = 11.sp, color = CeliaTextSecondary)
                                    Text(
                                        text = item.perfume.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CeliaTextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!item.perfume.isActive || item.perfume.stock <= 0) {
                                        Text(s.cartOutOfStockItem, fontSize = 11.sp, color = CeliaOldPriceRed, fontWeight = FontWeight.Medium)
                                    } else if (item.quantity > item.perfume.stock) {
                                        Text(
                                            s.cartExceedsStockFormat.format(item.perfume.stock),
                                            fontSize = 11.sp,
                                            color = CeliaOldPriceRed,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveItem(item.perfume.id) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = s.a11yRemoveFromCart,
                                        tint = CeliaTextSecondary.copy(alpha = 0.72f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${item.perfume.priceKzt * item.quantity} $cur",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CeliaVioletDeep
                                    )
                                    if (item.perfume.oldPriceKzt != null) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${item.perfume.oldPriceKzt * item.quantity} $cur",
                                            fontSize = 11.sp,
                                            color = CeliaTextSecondary,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = CeliaBackgroundWhite
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onChangeQty(item.perfume.id, -1) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = s.a11yDecreaseQty, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "${item.quantity}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = CeliaTextPrimary
                                        )
                                        IconButton(
                                            onClick = { onChangeQty(item.perfume.id, 1) },
                                            enabled = item.perfume.isActive && item.quantity < item.perfume.stock,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = s.a11yIncreaseQty, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (hasStockIssues) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaOldPriceRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.cartStockWarningTitle,
                            color = CeliaOldPriceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(onClick = onFixStockIssues) {
                            Text(s.cartFixStockBtn, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(18.dp),
                color = CeliaBackgroundWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReceiptRow(s.summaryItemsLabel, "$itemsOriginalTotal $cur")
                    if (saleDiscount > 0) {
                        ReceiptRow(s.cartSaleDiscountLabel, "−$saleDiscount $cur", valueColor = CeliaSuccessGreen)
                    }
                    HorizontalDivider()
                    ReceiptRow(s.totalLabel, "$total $cur", boldValue = true, valueColor = CeliaVioletDeep)

                    Button(
                        onClick = onProceedToCheckout,
                        enabled = !hasStockIssues,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CeliaVioletDeep,
                            contentColor = Color.White
                        )
                    ) {
                        Text(s.proceedToCheckoutBtn, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
    }
}

@Composable
fun OrderSuccessScreen(
    order: OrderItem?,
    onOpenOrders: () -> Unit,
    onReturnHome: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite),
        contentAlignment = Alignment.TopCenter
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 620.dp)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(CeliaLavenderLight.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = CeliaVioletDeep,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = s.thankYouOrder,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = CeliaVioletDeep,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.orderSavedSub,
                fontSize = 13.sp,
                color = CeliaTextSecondary,
                textAlign = TextAlign.Center
            )

            if (order != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReceiptRow(s.receiptNumberLabel, "${order.id} • ${order.dateText}", boldValue = true)
                        ReceiptRow(
                            s.receiptStatusLabel,
                            localizeOrderStatus(order.status, lang),
                            valueColor = CeliaSuccessGreen,
                            boldValue = true
                        )
                        if (order.recipientName.isNotBlank() || order.recipientPhone.isNotBlank()) {
                            val rec = listOf(order.recipientName, order.recipientPhone).filter { it.isNotBlank() }.joinToString(" • ")
                            ReceiptRow(s.receiptRecipientLabel, rec)
                        }
                        ReceiptRow(
                            s.receiptDeliveryLabel,
                            "${localizeDeliveryMethod(order.deliveryMethod, lang)} (${localizeCityName(order.deliveryCity, lang)}, ${order.deliveryAddress})"
                        )
                        ReceiptRow(s.receiptPaymentLabel, localizePaymentMethod(order.paymentMethod, lang))
                        ReceiptRow(s.receiptItemsLabel, order.itemsSummary)
                        if (order.discountKzt > 0) {
                            ReceiptRow(
                                s.receiptDiscountLabel,
                                "−${order.discountKzt} $cur${if (!order.promoCode.isNullOrBlank()) " (${order.promoCode})" else ""}",
                                valueColor = CeliaSuccessGreen
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        ReceiptRow(
                            s.receiptTotalPaidLabel,
                            "${order.totalKzt} $cur",
                            boldValue = true,
                            valueColor = CeliaVioletDeep
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onOpenOrders,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = CircleShape
            ) {
                Text(s.myOrdersBtn, fontWeight = FontWeight.SemiBold, color = CeliaVioletDeep)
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
                Text(s.returnHome, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    boldValue: Boolean = false,
    valueColor: Color = CeliaTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = CeliaTextSecondary,
            modifier = Modifier.widthIn(min = 90.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
