package com.example.traders

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.traders.core.network.di.AppContainer
import com.example.traders.feature.auth.LoginScreen
import com.example.traders.feature.main.AppViewModel
import com.example.traders.feature.main.MainScreen
import com.example.traders.ui.theme.TradersTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppContainer.init(this)
        val authRepository = AppContainer.authRepository

        setContent {
            TradersTheme(darkTheme = false, dynamicColor = false) {
                // Session is saved, so the user lands on the app after reopening it.
                var loggedInPhone by rememberSaveable {
                    mutableStateOf(authRepository.loggedInPhone)
                }

                val phone = loggedInPhone
                if (phone != null) {
                    // Keyed by phone so fresh data is loaded after each login.
                    val appViewModel: AppViewModel = viewModel(
                        key = "app_$phone",
                        factory = AppViewModel.Factory(AppContainer.appRepository)
                    )
                    MainScreen(
                        viewModel = appViewModel,
                        loggedInPhone = phone,
                        onLogout = {
                            authRepository.logout()
                            loggedInPhone = null
                        }
                    )
                } else {
                    LoginScreen(
                        onLogin = { enteredPhone, password ->
                            val ok = authRepository.login(enteredPhone, password)
                            if (ok) loggedInPhone = authRepository.loggedInPhone
                            ok
                        }
                    )
                }
            }
        }
    }
}
