package com.example.traders.feature.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.ui.components.ConfirmDialog
import com.example.traders.core.ui.components.ErrorBanner
import com.example.traders.core.util.DateUtils
import com.example.traders.feature.auth.dashboard.DashboardScreen
import com.example.traders.feature.main.constants.MainStrings
import com.example.traders.feature.orders.PastOrdersScreen
import com.example.traders.feature.orders.TodayLoadScreen
import com.example.traders.feature.payments.PaymentsScreen
import com.example.traders.feature.shops.ShopHistoryScreen
import com.example.traders.feature.shops.ShopsScreen
import com.example.traders.ui.theme.AppColors

/** App shell after login: top bar, animated bottom bar and all screens. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: AppViewModel,
    loggedInPhone: String,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var tab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var historyShop by rememberSaveable { mutableStateOf<String?>(null) }
    var showLogout by remember { mutableStateOf(false) }
    val snackbarHost = remember { SnackbarHostState() }
    var lastMessageIsError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            lastMessageIsError = message.isError
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(message.text, withDismissAction = true)
        }
    }

    BackHandler(enabled = historyShop != null) { historyShop = null }
    BackHandler(enabled = historyShop == null && tab != AppTab.Home) { tab = AppTab.Home }

    if (showLogout) {
        ConfirmDialog(
            title = MainStrings.LOGOUT_CONFIRM_TITLE,
            message = MainStrings.LOGOUT_CONFIRM_MESSAGE,
            confirmText = MainStrings.LOGOUT,
            onConfirm = {
                showLogout = false
                onLogout()
            },
            onDismiss = { showLogout = false }
        )
    }

    // Unweighed orders for today → badge on the Load tab
    val today = DateUtils.todayIso()
    val pendingToday = state.data.orders.count { it.date == today && !it.isWeighed }

    Scaffold(
        containerColor = AppColors.Background,
        snackbarHost = {
            SnackbarHost(snackbarHost) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (lastMessageIsError) AppColors.Danger else AppColors.PrimaryDark,
                    contentColor = AppColors.OnPrimary,
                    dismissActionContentColor = AppColors.OnPrimary,
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (historyShop != null) {
                        IconButton(onClick = { historyShop = null }) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = MainStrings.BACK, tint = AppColors.OnPrimary)
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (historyShop != null) MainStrings.TITLE_HISTORY else tab.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.OnPrimary
                        )
                        Text(
                            text = AppStrings.APP_LOGO_EMOJI + " " + AppStrings.APP_NAME + AppStrings.DOT_SEPARATOR +
                                MainStrings.LOGGED_IN_AS + loggedInPhone,
                            fontSize = 11.sp,
                            color = AppColors.PrimaryLight,
                            maxLines = 1
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                        Icon(Icons.Outlined.Refresh, contentDescription = MainStrings.REFRESH, tint = AppColors.OnPrimary)
                    }
                    IconButton(onClick = { showLogout = true }) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = MainStrings.LOGOUT, tint = AppColors.OnPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Primary)
            )
        },
        bottomBar = {
            AnimatedBottomBar(
                selected = tab,
                onSelect = {
                    historyShop = null
                    tab = it
                },
                badges = mapOf(AppTab.Load to pendingToday)
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isLoading && state.hasLoaded,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                !state.hasLoaded && state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.Primary)
                }

                !state.hasLoaded && state.error != null -> Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    ErrorBanner(text = state.error.orEmpty(), onRetry = viewModel::refresh)
                }

                historyShop != null -> ShopHistoryScreen(
                    shopName = historyShop.orEmpty(),
                    state = state,
                    viewModel = viewModel
                )

                else -> AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        val enter = slideInHorizontally(tween(280)) { width -> if (forward) width / 4 else -width / 4 } + fadeIn(tween(280))
                        val exit = slideOutHorizontally(tween(220)) { width -> if (forward) -width / 4 else width / 4 } + fadeOut(tween(200))
                        enter togetherWith exit
                    },
                    label = "tabContent"
                ) { current ->
                    when (current) {
                        AppTab.Home -> DashboardScreen(
                            state = state,
                            viewModel = viewModel,
                            onNavigate = { tab = it },
                            onOpenHistory = { historyShop = it }
                        )
                        AppTab.Shops -> ShopsScreen(state = state, viewModel = viewModel, onOpenHistory = { historyShop = it })
                        AppTab.Load -> TodayLoadScreen(state = state, viewModel = viewModel)
                        AppTab.Orders -> PastOrdersScreen(state = state, viewModel = viewModel)
                        AppTab.Payments -> PaymentsScreen(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }
}
