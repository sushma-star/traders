package com.example.traders.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.feature.auth.constants.AuthStrings
import com.example.traders.ui.theme.AppColors
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * @param onLogin returns true when the phone/password are valid.
 */
@Composable
fun LoginScreen(
    onLogin: (phone: String, password: String) -> Boolean
) {
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val year = remember { Calendar.getInstance().get(Calendar.YEAR) }

    // Same short "Opening…" pause as the web portal, then validate.
    LaunchedEffect(isSubmitting) {
        if (isSubmitting) {
            delay(600)
            if (!onLogin(phoneNumber, password)) {
                errorText = AuthStrings.INVALID_LOGIN_ERROR
            }
            isSubmitting = false
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AppColors.Primary,
        unfocusedBorderColor = AppColors.InputBorder,
        focusedContainerColor = AppColors.SurfaceMuted,
        unfocusedContainerColor = AppColors.SurfaceMuted,
        cursorColor = AppColors.Primary
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryDark)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brand
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(AppColors.Primary, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = AppStrings.APP_LOGO_EMOJI, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.APP_NAME,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.PrimaryDark
                        )
                        Text(
                            text = AppStrings.APP_TAGLINE,
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))
                Text(
                    text = AuthStrings.LOGIN_TITLE,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = AuthStrings.LOGIN_SUBTITLE,
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(24.dp))

                // Phone
                FieldLabel(AuthStrings.PHONE_LABEL)
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { value ->
                        phoneNumber = value.filter { it.isDigit() }.take(AuthStrings.PHONE_MAX_LENGTH)
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(AuthStrings.PHONE_HINT, fontSize = 14.sp) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp),
                    colors = fieldColors
                )

                Spacer(Modifier.height(16.dp))

                // Password
                FieldLabel(AuthStrings.PASSWORD_LABEL)
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(AuthStrings.PASSWORD_HINT, fontSize = 14.sp) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff
                                else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) AuthStrings.HIDE_PASSWORD
                                else AuthStrings.SHOW_PASSWORD,
                                tint = AppColors.TextSecondary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(10.dp),
                    colors = fieldColors
                )

                errorText?.let { error ->
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = AppColors.DangerSoft,
                        border = BorderStroke(1.dp, AppColors.DangerLight)
                    ) {
                        Text(
                            text = error,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            color = AppColors.Danger,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (phoneNumber.isBlank() || password.isBlank()) {
                            errorText = AuthStrings.EMPTY_FIELDS_ERROR
                        } else {
                            errorText = null
                            isSubmitting = true
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = AppColors.OnPrimary,
                        disabledContainerColor = AppColors.Primary.copy(alpha = 0.7f),
                        disabledContentColor = AppColors.OnPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
                ) {
                    if (isSubmitting) {
                        Text(AuthStrings.LOGGING_IN, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Login,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(AuthStrings.LOGIN_BUTTON, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    text = AuthStrings.FOOTER_PREFIX + year + AuthStrings.FOOTER_SUFFIX,
                    fontSize = 12.sp,
                    color = AppColors.TextHint
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextPrimary
    )
}
