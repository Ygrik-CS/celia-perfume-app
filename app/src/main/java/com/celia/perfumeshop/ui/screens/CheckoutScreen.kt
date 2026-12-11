package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.CartItem
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.CheckoutRequest
import com.celia.perfumeshop.data.DeliveryCityInfo
import com.celia.perfumeshop.data.OrderItem
import com.celia.perfumeshop.data.remote.CeliaRepository
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CheckoutScreen(
    items: List<CartItem>,
    initialCity: String,
    deliveryCities: List<DeliveryCityInfo>,
    initialRecipientName: String,
    initialPhone: String,
    initialAddress: String,
    onBack: () -> Unit,
    onConfirmCheckout: suspend (CheckoutRequest) -> OrderItem
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    val scope = rememberCoroutineScope()

    val subtotal = remember(items) { items.sumOf { it.perfume.priceKzt * it.quantity } }

    var recipientName by remember { mutableStateOf(initialRecipientName) }
    var recipientPhone by remember { mutableStateOf(initialPhone) }
    var selectedCity by remember(initialCity, deliveryCities) {
        val initInfo = CeliaCatalogData.findCityInfo(deliveryCities, initialCity)
        mutableStateOf(if (initInfo.isDeliveryAvailable) initInfo.canonicalName else deliveryCities.first().canonicalName)
    }
    var showCityPicker by remember { mutableStateOf(false) }
    val cityInfo = remember(selectedCity, deliveryCities) {
        CeliaCatalogData.findCityInfo(deliveryCities, selectedCity)
    }
    var deliveryMethod by remember {
        mutableStateOf(if (cityInfo.hasCourier) "courier" else "kz_post")
    }
    var deliveryAddress by remember { mutableStateOf(initialAddress) }
    var paymentMethod by remember { mutableStateOf("kaspi") }

    LaunchedEffect(selectedCity, deliveryCities) {
        val info = CeliaCatalogData.findCityInfo(deliveryCities, selectedCity)
        if (deliveryMethod == "pickup" && !info.hasPickup) {
            deliveryMethod = if (info.hasCourier) "courier" else "kz_post"
        } else if (deliveryMethod == "courier" && !info.hasCourier) {
            deliveryMethod = "kz_post"
        }
    }

    if (showCityPicker) {
        DeliveryCityPickerDialog(
            cities = deliveryCities,
            currentCityCanonical = selectedCity,
            onSelectCity = { chosenCanonical ->
                selectedCity = chosenCanonical
            },
            onDismiss = { showCityPicker = false }
        )
    }

    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }

    var promoInput by remember { mutableStateOf("") }
    var appliedPromo by remember { mutableStateOf<String?>(null) }
    var promoDiscount by remember { mutableIntStateOf(0) }
    var isValidatingPromo by remember { mutableStateOf(false) }
    var promoFeedback by remember { mutableStateOf<String?>(null) }
    var isPromoError by remember { mutableStateOf(false) }

    var comment by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val idempotencyKey = remember(items) { java.util.UUID.randomUUID().toString() }

    val freeDeliveryThreshold = cityInfo.freeCourierThresholdKzt
    val remainingForFreeDelivery = (freeDeliveryThreshold - subtotal).coerceAtLeast(0)

    val deliveryFee = when (deliveryMethod) {
        "pickup" -> 0
        "kz_post" -> cityInfo.kzPostFeeKzt
        else -> if (subtotal >= cityInfo.freeCourierThresholdKzt) 0 else cityInfo.courierFeeKzt
    }

    val discount = promoDiscount

    val total = (subtotal - discount + deliveryFee).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                enabled = !isSubmitting,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CeliaCardGray)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
            }
            Text(s.checkoutTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
            Spacer(modifier = Modifier.size(44.dp))
        }

        AdaptiveContentContainer(modifier = Modifier.weight(1f), maxWidth = 680.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Получатель
            Text(s.contactSectionTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaIndigoText)
            OutlinedTextField(
                value = recipientName,
                onValueChange = { recipientName = it; errorMessage = null },
                label = { Text(s.recipientNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = recipientPhone,
                onValueChange = { recipientPhone = it; errorMessage = null },
                label = { Text(s.recipientPhoneLabel) },
                placeholder = { Text(s.phonePlaceholder, fontSize = 13.sp, color = CeliaTextSecondary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Способ доставки и город
            Text(s.deliverySectionTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaIndigoText)

            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCityPicker = true }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = CeliaVioletDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${s.cityLabel}: ${localizeCityName(selectedCity, lang)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CeliaTextPrimary
                            )
                        }
                        Text(
                            text = s.changeOrderCityAction,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CeliaVioletDeep
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = s.orderCityHint,
                        fontSize = 11.sp,
                        color = CeliaTextSecondary,
                        lineHeight = 15.sp
                    )
                }
            }

            CheckoutOptionCard(
                title = s.deliveryCourierTitle,
                subtitle = when {
                    !cityInfo.hasCourier -> s.methodUnavailableInCity
                    remainingForFreeDelivery == 0 -> s.courierFreeUnlockedSub
                    else -> s.courierAddMoreSubFormat.format(remainingForFreeDelivery, cur)
                },
                priceLabel = when {
                    !cityInfo.hasCourier -> null
                    remainingForFreeDelivery == 0 -> s.summaryFree
                    else -> "1 500 $cur"
                },
                priceColor = if (remainingForFreeDelivery == 0) CeliaSuccessGreen else CeliaTextPrimary,
                icon = Icons.Outlined.LocalShipping,
                selected = deliveryMethod == "courier",
                enabled = cityInfo.hasCourier,
                onClick = { if (cityInfo.hasCourier) deliveryMethod = "courier" }
            )
            CheckoutOptionCard(
                title = s.deliveryPickupTitle,
                subtitle = if (cityInfo.hasPickup) s.deliveryPickupSub else s.methodUnavailableInCity,
                priceLabel = if (cityInfo.hasPickup) s.summaryFree else null,
                priceColor = CeliaSuccessGreen,
                icon = Icons.Outlined.Storefront,
                selected = deliveryMethod == "pickup",
                enabled = cityInfo.hasPickup,
                onClick = { if (cityInfo.hasPickup) deliveryMethod = "pickup" }
            )
            CheckoutOptionCard(
                title = s.deliveryKzPostTitle,
                subtitle = if (cityInfo.hasKzPost) s.deliveryKzPostSub else s.methodUnavailableInCity,
                priceLabel = if (cityInfo.hasKzPost) "2 000 $cur" else null,
                icon = Icons.Outlined.LocalShipping,
                selected = deliveryMethod == "kz_post",
                enabled = cityInfo.hasKzPost,
                onClick = { if (cityInfo.hasKzPost) deliveryMethod = "kz_post" }
            )

            if (deliveryMethod == "pickup") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaLavenderLight.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.deliveryPickupAddress,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = CeliaIndigoText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it; errorMessage = null },
                    label = { Text("${s.deliveryAddressLabel} (${localizeCityName(selectedCity, lang)})") },
                    placeholder = { Text(s.addressPlaceholder, fontSize = 13.sp, color = CeliaTextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Комментарий
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text(s.commentLabel) },
                placeholder = { Text(s.commentPlaceholder, fontSize = 12.sp) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Способ оплаты и промокод
            Text(s.paymentSectionTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaIndigoText)
            CheckoutOptionCard(
                title = s.paymentKaspiTitle,
                subtitle = s.paymentKaspiSub,
                icon = Icons.Outlined.QrCode2,
                selected = paymentMethod == "kaspi",
                onClick = { paymentMethod = "kaspi" }
            )
            CheckoutOptionCard(
                title = s.paymentCardTitle,
                subtitle = s.paymentCardSub,
                icon = Icons.Outlined.CreditCard,
                selected = paymentMethod == "card",
                onClick = { paymentMethod = "card" }
            )
            if (paymentMethod == "card") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(16)
                                cardNumber = digits
                                errorMessage = null
                            },
                            label = { Text(s.cardNumberLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cardExpiry,
                                onValueChange = { cardExpiry = it.take(5); errorMessage = null },
                                label = { Text(s.cardExpiryLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = cardCvv,
                                onValueChange = { cvv -> cardCvv = cvv.filter { it.isDigit() }.take(3); errorMessage = null },
                                label = { Text(s.cardCvvLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(s.testPaymentNote, fontSize = 11.sp, color = CeliaTextSecondary)
                    }
                }
            }
            CheckoutOptionCard(
                title = s.paymentCashTitle,
                subtitle = s.paymentCashSub,
                icon = Icons.Outlined.Payments,
                selected = paymentMethod == "cash",
                onClick = { paymentMethod = "cash" }
            )

            // Промокод
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promoInput,
                    onValueChange = {
                        promoInput = it.uppercase()
                        if (appliedPromo != null && promoInput.trim() != appliedPromo) {
                            appliedPromo = null
                            promoDiscount = 0
                            promoFeedback = null
                        }
                    },
                    label = { Text(s.promoCodeLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = !isValidatingPromo && promoInput.isNotBlank(),
                    onClick = {
                        val code = promoInput.trim().uppercase()
                        scope.launch {
                            isValidatingPromo = true
                            runCatching { CeliaRepository.validatePromoCode(code, subtotal) }
                                .onSuccess { res ->
                                    if (res.valid) {
                                        appliedPromo = res.code
                                        promoDiscount = res.discountKzt
                                        isPromoError = false
                                        promoFeedback = s.promoAppliedFormat.format(res.code, res.discountKzt)
                                    } else {
                                        appliedPromo = null
                                        promoDiscount = 0
                                        isPromoError = true
                                        promoFeedback = res.errorMessage.ifBlank { s.promoInvalid }
                                    }
                                }
                                .onFailure { err ->
                                    appliedPromo = null
                                    promoDiscount = 0
                                    isPromoError = true
                                    promoFeedback = s.syncErrorText(err)
                                }
                            isValidatingPromo = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep),
                    modifier = Modifier.height(54.dp)
                ) {
                    if (isValidatingPromo) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Text(s.applyPromoBtn, fontSize = 12.sp, color = Color.White)
                    }
                }
            }
            Text(
                text = promoFeedback ?: s.promoHint,
                fontSize = 11.sp,
                color = when {
                    promoFeedback == null -> CeliaTextSecondary
                    isPromoError -> CeliaOldPriceRed
                    else -> CeliaSuccessGreen
                }
            )

            // 4. Состав заказа и расчёт
            Text(s.orderCompositionTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CeliaIndigoText)
            Card(
                colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items.forEach { item ->
                        SummaryRow(
                            label = "${item.perfume.name} × ${item.quantity}",
                            value = "${item.perfume.priceKzt * item.quantity} $cur"
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    SummaryRow(s.summaryItemsLabel, "$subtotal $cur")
                    SummaryRow(
                        s.summaryDeliveryLabel,
                        if (deliveryFee == 0) s.summaryFree else "$deliveryFee $cur",
                        valueColor = if (deliveryFee == 0) CeliaSuccessGreen else CeliaTextPrimary
                    )
                    if (discount > 0) {
                        SummaryRow(
                            "${s.summaryDiscountLabel} (${appliedPromo.orEmpty()})",
                            "−$discount $cur",
                            valueColor = CeliaSuccessGreen
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    SummaryRow(
                        label = s.totalLabel,
                        value = "$total $cur",
                        bold = true,
                        valueColor = CeliaVioletDeep
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        }

        // Закреплённая нижняя панель с итоговой суммой и одной основной кнопкой
        Surface(
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            color = CeliaBackgroundWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMessage != null) {
                    Text(errorMessage!!, color = CeliaOldPriceRed, fontSize = 12.sp)
                }
                if (isSubmitting) {
                    Text(s.processingPayment, color = CeliaVioletDeep, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.totalLabel, fontSize = 14.sp, color = CeliaTextSecondary)
                    Text("$total $cur", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = CeliaVioletDeep)
                }

                Button(
                    enabled = !isSubmitting && items.isNotEmpty(),
                    onClick = {
                        val phoneDigits = recipientPhone.filter { it.isDigit() }
                        when {
                            recipientName.isBlank() -> {
                                errorMessage = s.errEnterName
                                return@Button
                            }
                            phoneDigits.length < 10 -> {
                                errorMessage = s.errEnterPhone
                                return@Button
                            }
                            deliveryMethod != "pickup" && deliveryAddress.isBlank() -> {
                                errorMessage = s.errEnterAddress
                                return@Button
                            }
                            paymentMethod == "card" && (cardNumber.length < 16 || cardExpiry.length < 4 || cardCvv.length < 3) -> {
                                errorMessage = s.errEnterCard
                                return@Button
                            }
                        }

                        scope.launch {
                            isSubmitting = true
                            errorMessage = null
                            runCatching {
                                val request = CheckoutRequest(
                                    deliveryCity = selectedCity,
                                    deliveryAddress = if (deliveryMethod == "pickup") {
                                        s.deliveryPickupAddress
                                    } else {
                                        deliveryAddress.trim()
                                    },
                                    recipientName = recipientName.trim(),
                                    recipientPhone = recipientPhone.trim(),
                                    deliveryMethod = deliveryMethod,
                                    paymentMethod = paymentMethod,
                                    promoCode = appliedPromo,
                                    comment = comment.trim(),
                                    idempotencyKey = idempotencyKey
                                )
                                onConfirmCheckout(request)
                            }.onFailure { err ->
                                errorMessage = s.syncErrorText(err)
                            }
                            isSubmitting = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CeliaVioletDeep,
                        contentColor = Color.White
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = s.confirmOrderBtn,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean = true,
    priceLabel: String? = null,
    priceColor: Color = CeliaTextPrimary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CeliaLavenderLight.copy(alpha = 0.35f) else CeliaCardGray,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) CeliaVioletDeep else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .then(
                if (enabled) Modifier.clickable(onClick = onClick)
                else Modifier.alpha(0.55f)
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) CeliaVioletDeep else CeliaTextSecondary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CeliaTextPrimary)
                Text(subtitle, fontSize = 11.sp, color = if (enabled) CeliaTextSecondary else CeliaOldPriceRed)
            }
            if (!priceLabel.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = priceLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = priceColor
                )
            }
            RadioButton(
                selected = selected,
                enabled = enabled,
                onClick = { if (enabled) onClick() },
                colors = RadioButtonDefaults.colors(selectedColor = CeliaVioletDeep)
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = CeliaTextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (bold) 15.sp else 13.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) CeliaTextPrimary else CeliaTextSecondary
        )
        Text(
            text = value,
            fontSize = if (bold) 16.sp else 13.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
