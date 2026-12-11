package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celia.perfumeshop.R
import com.celia.perfumeshop.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CeliaWaveCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 4.dp.toPx()
        val waveColor = Color.White.copy(alpha = 0.28f)
        for (i in -2..7) {
            val offsetX = w * 0.17f * i
            val path = Path().apply {
                moveTo(offsetX - w * 0.15f, h)
                cubicTo(
                    offsetX + w * 0.05f, h * 0.65f,
                    offsetX + w * 0.02f, h * 0.35f,
                    offsetX + w * 0.32f, 0f
                )
            }
            drawPath(path = path, color = waveColor, style = Stroke(width = strokeWidth))
        }
    }
}

@Composable
fun CeliaBrandLogo(modifier: Modifier = Modifier) {
    val s = LocalAppStrings.current
    Image(
        painter = painterResource(id = R.drawable.celia_logo_emblem),
        contentDescription = s.a11yBrandLogo,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
    )
}

/** Полный логотип-постер для splash-экрана (эмблема + «Celia PARFUMERIE»). */
@Composable
fun CeliaSplashLogo(modifier: Modifier = Modifier) {
    val s = LocalAppStrings.current
    val shape = RoundedCornerShape(32.dp)
    Image(
        painter = painterResource(id = R.drawable.celia_logo_rose),
        contentDescription = s.a11yBrandLogo,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.45f), shape)
    )
}

@Composable
fun SplashScreen(
    onPrepareApp: suspend () -> Boolean,
    onNavigate: (Boolean) -> Unit
) {
    var showBrand by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        showBrand = true
        val hasSession = onPrepareApp()
        delay(650)
        onNavigate(hasSession)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaSplashGradient),
        contentAlignment = Alignment.Center
    ) {
        CeliaWaveCanvas(modifier = Modifier.fillMaxSize())
        if (showBrand) {
            CeliaSplashLogo(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .widthIn(max = 320.dp)
                    .aspectRatio(1f)
            )
        }
    }
}

@Composable
fun AuthScreen(
    onLogin: suspend (String, String) -> Unit,
    onRegister: suspend (String, String, String) -> Unit,
    onResetPassword: suspend (String) -> Unit
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var serverMessage by remember { mutableStateOf<String?>(null) }
    var isServerError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CeliaBackgroundWhite)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        CeliaBrandLogo(modifier = Modifier.size(84.dp))
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isRegister) s.registerTitle else s.loginTitle,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = CeliaIndigoText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            if (isRegister) {
                Text(s.yourName, fontSize = 12.sp, color = CeliaTextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                        serverMessage = null
                    },
                    singleLine = true,
                    isError = nameError != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = CeliaCardGray,
                        focusedContainerColor = CeliaCardGray,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = CeliaLavenderMain,
                        errorBorderColor = CeliaOldPriceRed
                    )
                )
                if (nameError != null) {
                    Text(
                        text = nameError!!,
                        color = CeliaOldPriceRed,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(s.yourEmail, fontSize = 12.sp, color = CeliaTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                    serverMessage = null
                },
                placeholder = { Text("example@mail.com", fontSize = 13.sp, color = CeliaTextSecondary) },
                singleLine = true,
                isError = emailError != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaLavenderMain,
                    errorBorderColor = CeliaOldPriceRed
                )
            )
            if (emailError != null) {
                Text(
                    text = emailError!!,
                    color = CeliaOldPriceRed,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(s.yourPassword, fontSize = 12.sp, color = CeliaTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                    serverMessage = null
                },
                singleLine = true,
                isError = passwordError != null,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = CeliaLavenderMain
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CeliaCardGray,
                    focusedContainerColor = CeliaCardGray,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CeliaLavenderMain,
                    errorBorderColor = CeliaOldPriceRed
                )
            )
            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    color = CeliaOldPriceRed,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        val isFormReady = "@" in email && password.length >= 6 && (!isRegister || name.isNotBlank())
        Button(
            enabled = !isSubmitting,
            onClick = {
                if (isRegister && name.isBlank()) {
                    nameError = s.errAuthEnterName
                    return@Button
                }
                if (email.isBlank() || "@" !in email) {
                    emailError = s.errAuthInvalidEmail
                    return@Button
                }
                if (password.length < 6) {
                    passwordError = s.errAuthShortPassword
                    return@Button
                }

                scope.launch {
                    isSubmitting = true
                    serverMessage = null
                    runCatching {
                        if (isRegister) {
                            onRegister(name.trim(), email.trim(), password)
                        } else {
                            onLogin(email.trim(), password)
                        }
                    }.onFailure { err ->
                        val raw = err.localizedMessage.orEmpty()
                        isServerError = true
                        serverMessage = when {
                            "Invalid login credentials" in raw -> s.errAuthInvalidCredentials
                            "Email not confirmed" in raw -> s.errAuthEmailNotConfirmed
                            "User already registered" in raw -> s.errAuthUserExists
                            else -> s.syncErrorText(err)
                        }
                    }
                    isSubmitting = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFormReady) CeliaVioletDeep else CeliaLavenderMain,
                contentColor = if (isFormReady) Color.White else CeliaIndigoText
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = if (isRegister) s.createAccountBtn else s.loginBtn,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        if (serverMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = serverMessage!!,
                color = if (isServerError) CeliaOldPriceRed else CeliaSuccessGreen,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        if (!isRegister) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = CeliaTextSecondary, fontSize = 12.sp)) {
                        append(s.forgotPassword)
                    }
                    withStyle(SpanStyle(color = CeliaVioletDeep, fontWeight = FontWeight.Medium, fontSize = 12.sp)) {
                        append(s.restoreAction)
                    }
                },
                modifier = Modifier.clickable {
                    if ("@" !in email) {
                        emailError = s.errAuthResetEmailRequired
                    } else {
                        scope.launch {
                            runCatching { onResetPassword(email.trim()) }
                                .onSuccess {
                                    isServerError = false
                                    serverMessage = s.authResetEmailSentFormat.format(email.trim())
                                }
                                .onFailure {
                                    isServerError = true
                                    serverMessage = s.errAuthResetFailedFormat.format(s.syncErrorText(it))
                                }
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = CeliaTextSecondary, fontSize = 12.sp)) {
                    append(if (isRegister) s.haveAccount else s.noAccount)
                }
                withStyle(SpanStyle(color = CeliaVioletDeep, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)) {
                    append(if (isRegister) s.loginBtn else s.registerAction)
                }
            },
            modifier = Modifier
                .padding(bottom = 12.dp)
                .clickable {
                    isRegister = !isRegister
                    nameError = null
                    emailError = null
                    passwordError = null
                    serverMessage = null
                }
        )
    }
    }
}
