package com.example.traders

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.traders.core.network.di.AppContainer
import com.example.traders.feature.auth.LoginScreen
import com.example.traders.feature.auth.dashboard.DashboardScreen
import com.example.traders.feature.auth.dashboard.DashboardViewModel
import com.example.traders.feature.auth.dashboard.DashboardViewModelFactory
import com.example.traders.ui.theme.TradersTheme
import androidx.lifecycle.viewmodel.compose.viewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContent {
            var isLoggedIn by remember {
                mutableStateOf(false)
            }
            val dashboardViewModel: DashboardViewModel =
                viewModel(
                    factory = DashboardViewModelFactory(
                        AppContainer.dashboardRepository
                    )
                )

            if (isLoggedIn) {

                DashboardScreen(
                    viewModel = dashboardViewModel
                )

            } else {
                LoginScreen(
                    onLoginClick = { phone, password ->
                        if (
                            phone.isNotBlank() && password.isNotBlank()
                        ) {
                            isLoggedIn = true
                        }

//                       Toast.makeText(
//                           this,"login clicked",
//                           Toast.LENGTH_SHORT
//                       ).show()
                    }
                )

            }
        }
    }
}


//@Composable
//fun LoginScreen(
//    onLoginClick: (String, String) -> Unit
//){
//    var phoneNumber by remember { mutableStateOf("") }
//    var password by remember {mutableStateOf("")}
//    var passwordVisible by remember { mutableStateOf(false) }
//
//    val backgroundGradient = Brush.verticalGradient(
//        colors = listOf(
//            Color(0xFF25245D),
//            Color(0xFF4036B8)
//        )
//    )
//    val buttonGradient = Brush.horizontalGradient(
//        colors = listOf(
//            Color(0xFF5143E8),
//            Color(0xFF8535EB)
//        )
//    )
//    Box(modifier= Modifier.fillMaxSize().background(backgroundGradient),contentAlignment= Alignment.Center
//    ){
//        Card(
//            modifier = Modifier.width(316.dp).wrapContentHeight(),
//            shape = RoundedCornerShape(16.dp),
//            colors = CardDefaults.cardColors(contentColor = Color.White),
//            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
//        ){
//            Column(
//                modifier = Modifier.fillMaxSize().padding(horizontal = 27.dp, vertical = 30.dp),
//                horizontalAlignment = Alignment.CenterHorizontally
//
//            ){
//                Row(
//                     verticalAlignment = Alignment.CenterVertically
//                ){
//                    Box(
//                        modifier = Modifier
//                            .size(40.dp)
//                            .background(
//                                Color(0xFF6939EA),
//                                RoundedCornerShape(11.dp)
//                            ),
//                        contentAlignment = Alignment.Center
//                    ){
//                            Text(
//                                text = "",
//                                fontSize = 23.sp
//                            )
//
//                    }
//                    Spacer(modifier= Modifier.width(11.dp))
//                    Column {
//                        Text(
//                            text = "sushma traders",
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Bold,
//                            color = Color(0xFF201D49)
//                        )
//                        Text(
//                            text = "Daily Shop & Bill Book",
//                            fontSize = 9.sp,
//                            color = Color(0xFF77778B)
//
//                        )
//
//                    }
//
//                }
//                Spacer(modifier = Modifier.height(21.dp))
//                Text(
//                    text = "Login",
//                    fontSize = 19.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color(0xFF171B2D)
//
//
//                )
//                Spacer(modifier = Modifier.height(5.dp))
//                Text(
//                    text = "Enter your phone number & password",
//                    fontSize = 10.sp,
//                    color = Color(0xFF666B7D)
//
//                )
//                Spacer(modifier = Modifier.height(21.dp))
//                Column(
//                    modifier = Modifier.fillMaxSize()
//                ) {
//                    Text(
//                        text = "Phone number",
//                        fontSize = 9.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color(0xFF30364A)
//
//                    )
//                    Spacer(modifier = Modifier.height(5.dp))
//                    OutlinedTextField(
//                        value = phoneNumber,
//                        onValueChange = {phoneNumber=it},
//                        modifier = Modifier.fillMaxWidth().height(43.dp),
//                        placeholder = {
//                            Text(
//                                text = "Enter your phone number",
//                                fontSize = 11.sp
//                            )
//                        },
//                        singleLine = true,
//                        keyboardOptions = KeyboardOptions(
//                            keyboardType = KeyboardType.Phone
//                        ),
//                        shape = RoundedCornerShape(8.dp),
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedBorderColor = Color(0xFF6545E9),
//                            unfocusedBorderColor = Color(0xFF6545E9),
//                            focusedContainerColor = Color(0xFFF8F9FB),
//                            unfocusedContainerColor = Color(0xFFF8F9FB)
//
//
//                        )
//
//
//                    )
//                }
//                Spacer(modifier = Modifier.height(14.dp))
//                Column(
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//
//                    Text(
//                        text = "Password",
//                        fontSize = 9.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color(0xFF30364A)
//                    )
//
//                    Spacer(modifier = Modifier.height(5.dp))
//
//                    OutlinedTextField(
//                        value = password,
//                        onValueChange = {
//                            password = it
//                        },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(43.dp),
//                        placeholder = {
//                            Text(
//                                "Enter your password",
//                                fontSize = 11.sp
//                            )
//                        },
//                        singleLine = true,
//                        visualTransformation =
//                            if (passwordVisible) {
//                                VisualTransformation.None
//                            } else {
//                                PasswordVisualTransformation()
//                            },
//                        trailingIcon = {
//
//                            IconButton(
//                                onClick = {
//                                    passwordVisible = !passwordVisible
//                                }
//                            ) {
//
//                                Icon(
//                                    imageVector =
//                                        if (passwordVisible) {
//                                            Icons.Outlined.VisibilityOff
//                                        } else {
//                                            Icons.Outlined.Visibility
//                                        },
//                                    contentDescription = "Toggle password",
//                                    tint = Color(0xFF667085),
//                                    modifier = Modifier.size(16.dp)
//                                )
//                            }
//                        },
//                        keyboardOptions = KeyboardOptions(
//                            keyboardType = KeyboardType.Password
//                        ),
//                        shape = RoundedCornerShape(8.dp),
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedBorderColor = Color(0xFF6545E9),
//                            unfocusedBorderColor = Color(0xFFD9DCE3),
//                            focusedContainerColor = Color(0xFFF8F9FB),
//                            unfocusedContainerColor = Color(0xFFF8F9FB)
//                        )
//                    )
//                }
//
//                Spacer(modifier = Modifier.height(17.dp))
//
//                // Login Button
//
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(35.dp)
//                        .background(
//                            buttonGradient,
//                            RoundedCornerShape(8.dp)
//                        ),
//                    contentAlignment = Alignment.Center
//                ) {
//
//                    Button(
//                        onClick = {
//                            onLoginClick(phoneNumber, password)
//                        },
//                        modifier = Modifier.fillMaxSize(),
//                        shape = RoundedCornerShape(8.dp),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = Color.Transparent
//                        ),
//                        contentPadding = PaddingValues(0.dp)
//                    ) {
//
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//
//                            Text(
//                                text = "⇥",
//                                fontSize = 17.sp
//                            )
//
//                            Spacer(modifier = Modifier.width(7.dp))
//
//                            Text(
//                                text = "Login",
//                                fontSize = 11.sp,
//                                fontWeight = FontWeight.SemiBold
//                            )
//                        }
//                    }
//                }
//
//                Spacer(modifier = Modifier.height(20.dp))
//
//                // Footer
//
//                Text(
//                    text = "Poultry Van © 2026 — Daily Accounts",
//                    fontSize = 9.sp,
//                    color = Color(0xFF9299AC)
//                )
//            }
//        }
//    }
//}