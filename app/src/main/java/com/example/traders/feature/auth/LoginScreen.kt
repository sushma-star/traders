package com.example.traders.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit
) {

    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val purpleGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF24235D),
            Color(0xFF4238BD)
        )
    )

    val buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF5144E9),
            Color(0xFF8038ED)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(purpleGradient),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 360.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 27.dp,
                        vertical = 30.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Logo and App Name

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Color(0xFF6939EA),
                                RoundedCornerShape(11.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🐓",
                            fontSize = 23.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(11.dp))

                    Column {
                        Text(
                            text = "sushma traders",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF211D4C)
                        )

                        Text(
                            text = "Daily Shop & Bill Book",
                            fontSize = 10.sp,
                            color = Color(0xFF77778B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(21.dp))

                // Login Heading

                Text(
                    text = "Login",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF191C2C)
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = "Enter your phone number & password",
                    fontSize = 12.sp,
                    color = Color(0xFF707589)
                )

                Spacer(modifier = Modifier.height(25.dp))

                // Phone Number

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Phone Number",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF30364A)
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            phoneNumber = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Enter your phone number",
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),
                        shape = RoundedCornerShape(9.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6545E9),
                            unfocusedBorderColor = Color(0xFFD9DCE3),
                            focusedContainerColor = Color(0xFFF8F9FB),
                            unfocusedContainerColor = Color(0xFFF8F9FB)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                // Password

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Password",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF30364A)
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Enter your password",
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        visualTransformation =
                            if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    passwordVisible = !passwordVisible
                                }
                            ) {
                                Icon(
                                    imageVector =
                                        if (passwordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        shape = RoundedCornerShape(9.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6545E9),
                            unfocusedBorderColor = Color(0xFFD9DCE3),
                            focusedContainerColor = Color(0xFFF8F9FB),
                            unfocusedContainerColor = Color(0xFFF8F9FB)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(17.dp))

                // Login Button

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(
                            buttonGradient,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            onLoginClick(phoneNumber, password)
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "⇥   Login",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(21.dp))

                // Footer

                Text(
                    text = "Poultry Van © 2026 — Daily Accounts",
                    fontSize = 10.sp,
                    color = Color(0xFF9299AC)
                )
            }
        }
    }
}
