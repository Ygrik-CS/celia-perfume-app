package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.celia.perfumeshop.data.CeliaCatalogData
import com.celia.perfumeshop.data.DeliveryCityInfo
import com.celia.perfumeshop.ui.theme.*

@Composable
fun DeliveryCityPickerDialog(
    currentCityCanonical: String,
    onSelectCity: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }

    val activeCanonical = remember(currentCityCanonical) {
        CeliaCatalogData.findCityInfo(currentCityCanonical).canonicalName
    }

    val filteredCities = remember(searchQuery, lang) {
        val q = searchQuery.trim()
        val matches = if (q.isBlank()) {
            CeliaCatalogData.deliveryCities
        } else {
            CeliaCatalogData.deliveryCities.filter { city ->
                city.canonicalName.contains(q, ignoreCase = true) ||
                    city.nameKz.contains(q, ignoreCase = true) ||
                    city.nameEn.contains(q, ignoreCase = true)
            }
        }
        matches
    }

    val popularCities = remember(filteredCities) {
        filteredCities.filter { it.isPopular }
    }
    val otherCitiesAlphabetical = remember(filteredCities, lang) {
        filteredCities
            .filter { !it.isPopular }
            .sortedBy { it.displayName(lang.code).lowercase() }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CeliaBackgroundWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.cityPickerTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = CeliaIndigoText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CeliaCardGray)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = s.closeBtn,
                            tint = CeliaTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(s.citySearchPlaceholder, fontSize = 13.sp, color = CeliaTextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CeliaLavenderMain) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = CeliaCardGray,
                        focusedContainerColor = CeliaCardGray,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = CeliaVioletDeep
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (popularCities.isEmpty() && otherCitiesAlphabetical.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(s.cityNoResults, color = CeliaTextSecondary, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        if (popularCities.isNotEmpty()) {
                            item {
                                Text(
                                    text = s.popularCitiesHeader,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CeliaTextSecondary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            items(popularCities, key = { "pop_${it.canonicalName}" }) { city ->
                                CityPickerRow(
                                    city = city,
                                    lang = lang,
                                    strings = s,
                                    isSelected = city.canonicalName == activeCanonical,
                                    onClick = {
                                        onSelectCity(city.canonicalName)
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        if (otherCitiesAlphabetical.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = s.allCitiesHeader,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CeliaTextSecondary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            items(otherCitiesAlphabetical, key = { "other_${it.canonicalName}" }) { city ->
                                CityPickerRow(
                                    city = city,
                                    lang = lang,
                                    strings = s,
                                    isSelected = city.canonicalName == activeCanonical,
                                    onClick = {
                                        onSelectCity(city.canonicalName)
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPickerRow(
    city: DeliveryCityInfo,
    lang: AppLanguage,
    strings: AppStrings,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val available = city.isDeliveryAvailable
    val capabilityText = when {
        !available -> strings.cityDeliveryUnavailable
        city.hasCourier && city.hasPickup && city.hasKzPost -> strings.cityCapabilitiesAll
        city.hasCourier && city.hasKzPost -> strings.cityCapabilitiesCourierPost
        else -> strings.cityCapabilitiesPostOnly
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isSelected -> CeliaLavenderLight.copy(alpha = 0.40f)
            else -> CeliaCardGray
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (available) Modifier.clickable(onClick = onClick)
                else Modifier.alpha(0.55f)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (available) Icons.Outlined.LocationOn else Icons.Outlined.Block,
                contentDescription = null,
                tint = when {
                    !available -> CeliaOldPriceRed
                    isSelected -> CeliaVioletDeep
                    else -> CeliaTextSecondary
                },
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.displayName(lang.code),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = CeliaTextPrimary
                )
                Text(
                    text = capabilityText,
                    fontSize = 11.sp,
                    color = if (available) CeliaTextSecondary else CeliaOldPriceRed
                )
            }
            if (isSelected && available) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = CeliaVioletDeep,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
