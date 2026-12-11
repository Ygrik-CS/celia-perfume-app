package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.data.ReviewItem
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PerfumeDetailScreen(
    perfume: Perfume,
    currentUserId: String,
    hasAllergyConflict: Boolean,
    isFavorite: Boolean,
    reviews: List<ReviewItem>,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    onAddReview: suspend (Int, String) -> Unit,
    onFindSimilarInAi: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    val ml = mlUnit(lang)
    val scope = rememberCoroutineScope()
    var reviewText by remember { mutableStateOf("") }
    var selectedRating by remember { mutableIntStateOf(5) }
    var isPostingReview by remember { mutableStateOf(false) }
    var reviewError by remember { mutableStateOf<String?>(null) }
    var verifiedOnly by remember { mutableStateOf(false) }
    val verifiedCount = remember(reviews) { reviews.count { it.isVerifiedPurchase } }
    val displayedReviews = remember(reviews, verifiedOnly) {
        if (verifiedOnly) reviews.filter { it.isVerifiedPurchase } else reviews
    }
    val hasOwnReview = remember(reviews, currentUserId) {
        currentUserId.isNotBlank() && reviews.any { it.userId == currentUserId }
    }

    val isTablet = isTabletScreen()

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
            .widthIn(max = if (isTablet) 760.dp else 1000.dp)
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
                    PerfumeImage(
                        perfume = perfume,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backBtn, tint = CeliaVioletDeep)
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
                            text = "${s.allergenWarningPrefix} ${(perfume.allergens + perfume.notes).distinct().joinToString { localizeNote(it, lang) }}.",
                            color = CeliaOldPriceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Text("${perfume.brand} • ${perfume.volumeMl} $ml • ${localizeGender(perfume.gender, lang)}", fontSize = 12.sp, color = CeliaTextSecondary)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (perfume.oldPriceKzt != null) {
                            Text(
                                text = "${perfume.oldPriceKzt} $cur",
                                color = CeliaOldPriceRed,
                                fontSize = 14.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = "${perfume.priceKzt} $cur",
                            color = CeliaVioletDeep,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (perfume.stock > 0) "${s.inStockPrefix} ${perfume.stock} ${s.pcsUnit}" else s.outOfStock,
                        fontSize = 12.sp,
                        color = if (perfume.stock > 0) CeliaSuccessGreen else CeliaOldPriceRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (perfume.stock <= 0 || !perfume.isActive) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CeliaOldPriceRed.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(s.productUnavailableTitle, color = CeliaOldPriceRed, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(s.productUnavailableSub, color = CeliaTextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            OutlinedButton(onClick = onFindSimilarInAi) {
                                Text(s.findSimilarAiBtn, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text(s.infoTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(perfume.localizedDescription(lang.code), fontSize = 13.sp, color = CeliaTextSecondary, lineHeight = 19.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${s.notesLabel} ${perfume.notes.joinToString { localizeNote(it, lang) }} • ${s.longevityLabel} ${localizeLongevity(perfume.longevity, lang)} • ${s.seasonLabel} ${localizeSeason(perfume.season, lang)}",
                    fontSize = 12.sp,
                    color = CeliaTextPrimary
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = CeliaSuccessGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.trustCardTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CeliaTextPrimary)
                        }
                        Text(s.trustOriginText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 16.sp)
                        Text(s.trustDeliveryReturnText, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 16.sp)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${s.reviewsTitle} (${reviews.size}):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaVioletDeep)
                        if (reviews.isNotEmpty()) {
                            Text(
                                text = s.verifiedReviewsCountFormat.format(verifiedCount, reviews.size),
                                fontSize = 11.sp,
                                color = CeliaSuccessGreen
                            )
                        }
                    }
                    if (verifiedCount > 0) {
                        FilterChip(
                            selected = verifiedOnly,
                            onClick = { verifiedOnly = !verifiedOnly },
                            label = { Text(s.verifiedOnlyChip, fontSize = 11.sp) }
                        )
                    }
                }
            }

            if (displayedReviews.isEmpty()) {
                item {
                    Text(
                        text = s.noReviewsYet,
                        fontSize = 12.sp,
                        color = CeliaTextSecondary
                    )
                }
            }

            items(displayedReviews, key = { it.id }) { rev ->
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(rev.author, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CeliaTextPrimary)
                                if (rev.dateText.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("• ${rev.dateText}", fontSize = 11.sp, color = CeliaTextSecondary)
                                }
                            }
                            Row {
                                repeat(rev.rating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = CeliaStarGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (rev.isVerifiedPurchase) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CeliaSuccessGreen.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = CeliaSuccessGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = s.verifiedPurchaseBadge,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CeliaSuccessGreen
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(rev.comment, fontSize = 12.sp, color = CeliaTextSecondary, lineHeight = 17.sp)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(s.yourRating, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row {
                            (1..5).forEach { star ->
                                IconButton(
                                    onClick = { selectedRating = star },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (star <= selectedRating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = s.a11yStarRatingFormat.format(star),
                                        tint = CeliaStarGold
                                    )
                                }
                            }
                        }
                        if (hasOwnReview) {
                            Text(
                                text = s.alreadyReviewedHint,
                                fontSize = 11.sp,
                                color = CeliaTextSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = {
                                reviewText = it
                                reviewError = null
                            },
                            label = { Text(s.writeReviewLabel) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        if (reviewError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(reviewError!!, color = CeliaOldPriceRed, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            enabled = !isPostingReview && reviewText.isNotBlank(),
                            onClick = {
                                val comment = reviewText.trim()
                                scope.launch {
                                    isPostingReview = true
                                    reviewError = null
                                    runCatching { onAddReview(selectedRating, comment) }
                                        .onSuccess {
                                            reviewText = ""
                                        }
                                        .onFailure { err ->
                                            reviewError = s.errReviewPublishFormat.format(err.localizedMessage ?: s.errAuthConnection)
                                        }
                                    isPostingReview = false
                                }
                            }
                        ) {
                            Text(
                                text = when {
                                    isPostingReview -> s.sending
                                    hasOwnReview -> s.updateReview
                                    else -> s.publishReview
                                },
                                color = CeliaVioletDeep,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAddToCart,
                enabled = perfume.stock > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CeliaVioletDeep,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (perfume.stock > 0) s.addToCart else s.outOfStock,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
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
                    contentDescription = if (isFavorite) s.a11yRemoveFromFavorites else s.a11yAddToFavorites,
                    tint = CeliaVioletDeep
                )
            }
        }
    }
    }
}

@Composable
fun ProductNotFoundScreen(
    onBack: () -> Unit,
    onOpenCatalog: () -> Unit
) {
    val s = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(s.productNotFoundTitle, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CeliaTextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text(s.productNotFoundSub, fontSize = 13.sp, color = CeliaTextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, shape = CircleShape) {
                Text(s.backBtn)
            }
            Button(
                onClick = onOpenCatalog,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
            ) {
                Text(s.goToCatalogBtn, color = Color.White)
            }
        }
    }
}
