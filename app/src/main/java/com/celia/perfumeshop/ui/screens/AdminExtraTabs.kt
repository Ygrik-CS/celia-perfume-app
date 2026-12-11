package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.AdminAuditLogItem
import com.celia.perfumeshop.data.PromoCodeItem
import com.celia.perfumeshop.data.remote.CeliaRepository
import com.celia.perfumeshop.data.remote.PromoCodeUpsertDto
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AdminPromoCodesTab(
    promoCodes: List<PromoCodeItem>,
    onToggleActive: (PromoCodeItem, Boolean) -> Unit,
    onSaved: (String) -> Unit,
    onDelete: (PromoCodeItem) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var editingPromo by remember { mutableStateOf<PromoCodeItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var promoToDelete by remember { mutableStateOf<PromoCodeItem?>(null) }

    if (showCreateDialog || editingPromo != null) {
        PromoEditorDialog(
            existing = editingPromo,
            onDismiss = {
                showCreateDialog = false
                editingPromo = null
            },
            onSaved = { msg ->
                showCreateDialog = false
                editingPromo = null
                onSaved(msg)
            }
        )
    }

    if (promoToDelete != null) {
        val target = promoToDelete!!
        AlertDialog(
            onDismissRequest = { promoToDelete = null },
            title = { Text(s.deletePromoTitle) },
            text = { Text(s.deletePromoMsgFormat.format(target.code)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target)
                        promoToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaOldPriceRed)
                ) {
                    Text(s.deleteBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { promoToDelete = null }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(s.createPromoBtn, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        if (promoCodes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(s.noPromosMsg, color = CeliaTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(promoCodes, key = { it.id }) { promo ->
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
                                Column {
                                    Text(
                                        text = promo.code,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    val valueLabel = if (promo.discountType == "percent") {
                                        "−${promo.discountValue}%"
                                    } else {
                                        "−${promo.discountValue} $cur"
                                    }
                                    Text(
                                        text = s.promoCardInfoFormat.format(valueLabel, promo.minOrderKzt, cur),
                                        fontSize = 12.sp,
                                        color = CeliaTextPrimary
                                    )
                                }
                                Switch(
                                    checked = promo.isActive,
                                    onCheckedChange = { onToggleActive(promo, it) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = CeliaVioletDeep)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val maxLimitLabel = promo.maxUses?.toString() ?: "∞"
                                Text(
                                    text = s.promoUsesInfoFormat.format(promo.usedCount, maxLimitLabel, promo.maxUsesPerUser),
                                    fontSize = 11.sp,
                                    color = CeliaTextSecondary
                                )
                                Row {
                                    IconButton(onClick = { editingPromo = promo }) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { promoToDelete = promo }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = CeliaOldPriceRed)
                                    }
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
private fun PromoEditorDialog(
    existing: PromoCodeItem?,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var discountType by remember { mutableStateOf(existing?.discountType ?: "percent") }
    var discountValue by remember { mutableStateOf(existing?.discountValue?.toString() ?: "10") }
    var minOrderKzt by remember { mutableStateOf(existing?.minOrderKzt?.toString() ?: "0") }
    var maxUses by remember { mutableStateOf(existing?.maxUses?.toString() ?: "") }
    var maxUsesPerUser by remember { mutableStateOf(existing?.maxUsesPerUser?.toString() ?: "1") }
    var isSaving by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (existing == null) s.newPromoTitle else s.editPromoTitleFormat.format(existing.code),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorText != null) {
                    Text(errorText!!, color = CeliaOldPriceRed, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' } },
                    label = { Text(s.promoCodeField) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = discountType == "percent",
                        onClick = { discountType = "percent" },
                        label = { Text(s.promoPercentLabel) }
                    )
                    FilterChip(
                        selected = discountType == "fixed",
                        onClick = { discountType = "fixed" },
                        label = { Text(s.promoFixedLabel) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountValue,
                        onValueChange = { discountValue = it.filter(Char::isDigit) },
                        label = { Text(s.promoValueField) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minOrderKzt,
                        onValueChange = { minOrderKzt = it.filter(Char::isDigit) },
                        label = { Text(s.promoMinOrderField) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxUses,
                        onValueChange = { maxUses = it.filter(Char::isDigit) },
                        label = { Text(s.promoMaxUsesField) },
                        placeholder = { Text("∞") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxUsesPerUser,
                        onValueChange = { maxUsesPerUser = it.filter(Char::isDigit) },
                        label = { Text(s.promoPerUserField) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val cleanCode = code.trim()
                    val valInt = discountValue.toIntOrNull()
                    if (cleanCode.length < 3 || valInt == null || valInt <= 0) {
                        errorText = s.promoInvalid
                        return@Button
                    }
                    scope.launch {
                        isSaving = true
                        errorText = null
                        runCatching {
                            CeliaRepository.upsertPromoCodeAsAdmin(
                                id = existing?.id,
                                dto = PromoCodeUpsertDto(
                                    code = cleanCode,
                                    discountType = discountType,
                                    discountValue = valInt,
                                    minOrderKzt = minOrderKzt.toIntOrNull() ?: 0,
                                    maxUses = maxUses.toIntOrNull()?.takeIf { it > 0 },
                                    maxUsesPerUser = (maxUsesPerUser.toIntOrNull() ?: 1).coerceAtLeast(1),
                                    isActive = existing?.isActive ?: true
                                )
                            )
                        }.onSuccess {
                            onSaved(cleanCode)
                        }.onFailure { err ->
                            errorText = s.syncErrorText(err)
                        }
                        isSaving = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
            ) {
                Text(s.saveBtn, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text(s.cancelBtn)
            }
        }
    )
}

@Composable
fun AdminAuditLogTab(
    logs: List<AdminAuditLogItem>,
    onRestoreProduct: (AdminAuditLogItem) -> Unit
) {
    val s = LocalAppStrings.current
    var logToRestore by remember { mutableStateOf<AdminAuditLogItem?>(null) }

    if (logToRestore != null) {
        val target = logToRestore!!
        AlertDialog(
            onDismissRequest = { logToRestore = null },
            title = { Text(s.restoreVersionTitle) },
            text = { Text(s.restoreVersionMsgFormat.format(target.entityName, target.oldSummary)) },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreProduct(target)
                        logToRestore = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text(s.restoreBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { logToRestore = null }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(s.auditEmptyMsg, color = CeliaTextSecondary)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(logs, key = { it.id }) { item ->
            AuditLogCard(item = item, onRequestRestore = { logToRestore = item })
        }
    }
}

@Composable
fun ProductHistoryDialog(
    productName: String,
    logs: List<AdminAuditLogItem>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onRestoreProduct: (AdminAuditLogItem) -> Unit
) {
    val s = LocalAppStrings.current
    var pendingRestore by remember { mutableStateOf<AdminAuditLogItem?>(null) }

    if (pendingRestore != null) {
        val target = pendingRestore!!
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(s.restoreVersionTitle) },
            text = { Text("${s.beforeLabel} ${target.oldSummary}") },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreProduct(target)
                        pendingRestore = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                ) {
                    Text(s.restoreBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.historyTitleFormat.format(productName), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CeliaVioletDeep)
                }
            } else if (logs.isEmpty()) {
                Text(s.historyEmptyMsg, color = CeliaTextSecondary, fontSize = 13.sp)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(logs, key = { it.id }) { item ->
                        AuditLogCard(item = item, onRequestRestore = { pendingRestore = item })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.closeBtn)
            }
        }
    )
}

@Composable
private fun AuditLogCard(
    item: AdminAuditLogItem,
    onRequestRestore: () -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val actionLabel = localizeAuditAction(item.action, lang)
    Card(
        colors = CardDefaults.cardColors(containerColor = CeliaCardGray),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(item.dateText, fontSize = 11.sp, color = CeliaTextSecondary)
            }
            Text(
                text = "${item.entityName} • ${item.actorEmail}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CeliaTextPrimary
            )
            if (item.oldSummary.isNotBlank()) {
                Text("${s.beforeLabel} ${item.oldSummary}", fontSize = 11.sp, color = CeliaOldPriceRed)
            }
            if (item.newSummary.isNotBlank()) {
                Text("${s.afterLabel} ${item.newSummary}", fontSize = 11.sp, color = CeliaSuccessGreen)
            }
            if (item.canRestoreProduct) {
                TextButton(
                    onClick = onRequestRestore,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.restoreOldBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
