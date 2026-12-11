package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.data.ChatMessage
import com.celia.perfumeshop.data.Perfume
import com.celia.perfumeshop.ui.theme.*

@Composable
fun AssistantScreen(
    messages: List<ChatMessage>,
    isThinking: Boolean,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onAddToCart: (Perfume) -> Unit,
    onOpenPerfume: (String) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val cur = currencyUnit(lang)
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val latestSuggestions = messages
        .lastOrNull { !it.isFromUser && it.followUpSuggestions.isNotEmpty() }
        ?.followUpSuggestions
        ?: s.aiDefaultPrompts

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex, scrollOffset = 10_000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CeliaHeaderGradient)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.aiTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        s.aiSubtitle,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = s.a11yClearChat, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(latestSuggestions) { q ->
                SuggestionChip(
                    enabled = !isThinking,
                    onClick = { onSendPrompt(q) },
                    label = { Text(q, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromUser) CeliaVioletDeep else CeliaCardGray,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (msg.isFromUser) Color.White else CeliaTextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    if (!msg.isFromUser && msg.recommendedPerfumes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(msg.recommendedPerfumes, key = { "${msg.id}_${it.id}" }) { p ->
                                Card(
                                    modifier = Modifier
                                        .width(235.dp)
                                        .clickable { onOpenPerfume(p.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = CeliaCardGray)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PerfumeImage(
                                                perfume = p,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = p.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${p.brand} • ${localizeGender(p.gender, lang)}",
                                                    fontSize = 10.sp,
                                                    color = CeliaTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${p.priceKzt} $cur",
                                                    fontSize = 12.sp,
                                                    color = CeliaVioletDeep,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { onAddToCart(p) },
                                            enabled = p.stock > 0,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(containerColor = CeliaVioletDeep)
                                        ) {
                                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(s.addToCartShort, fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CeliaCardGray
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = CeliaVioletDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(s.aiThinking, fontSize = 13.sp, color = CeliaTextSecondary)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(s.aiInputPlaceholder) },
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaVioletDeep
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                enabled = !isThinking && inputText.isNotBlank(),
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendPrompt(inputText.trim())
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (!isThinking && inputText.isNotBlank()) CeliaVioletDeep else CeliaLavenderMain)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.a11ySendMessage, tint = Color.White)
            }
        }
    }
}
