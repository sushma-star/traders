package com.example.traders.feature.auth.dashboard
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel
) {

    val state by viewModel.uiState.collectAsState()

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val scope = rememberCoroutineScope()

    var selectedMenu by remember {
        mutableStateOf("Home")
    }

    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern("dd-MM-yyyy")
    )

    val menuItems = listOf(
        "Home",
        "Chicken Shops",
        "Today's Load",
        "Past Orders",
        "Payments",
        "Settings"
    )

    ModalNavigationDrawer(

        drawerState = drawerState,

        drawerContent = {

            ModalDrawerSheet(
                modifier = Modifier.width(290.dp),
                drawerContainerColor = Color.White
            ) {

                // Drawer Header

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {

                    Text(
                        text = "🐓 PoliNaidu",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF25215B)
                    )

                    Text(
                        text = "TRADERS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6046EF)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Daily Shop & Bill Book",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                HorizontalDivider(
                    color = Color(0xFFEAECEF)
                )

                Text(
                    text = "DAILY WORK",
                    modifier = Modifier.padding(
                        start = 18.dp,
                        top = 20.dp,
                        bottom = 8.dp
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9AA5B5)
                )

                menuItems.forEach { item ->

                    val icon = when (item) {
                        "Home" -> Icons.Outlined.Home
                        "Chicken Shops" -> Icons.Outlined.Store
                        "Today's Load" -> Icons.Outlined.Inventory
                        "Past Orders" -> Icons.Outlined.History
                        "Payments" -> Icons.Outlined.Payments
                        else -> Icons.Outlined.Settings
                    }

                    NavigationDrawerItem(

                        label = {
                            Text(
                                text = item,
                                fontSize = 13.sp
                            )
                        },

                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = item
                            )
                        },

                        selected = selectedMenu == item,

                        onClick = {

                            selectedMenu = item

                            scope.launch {
                                drawerState.close()
                            }

                            // Other screens can be connected
                            // to navigation in the next step.
                        },

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 3.dp
                        ),

                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor =
                                Color(0xFFEFEDFF),

                            selectedIconColor =
                                Color(0xFF5544EB),

                            selectedTextColor =
                                Color(0xFF5544EB)
                        )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                HorizontalDivider(
                    color = Color(0xFFEAECEF)
                )

                Text(
                    text = "●  Dispatch Active",
                    modifier = Modifier.padding(18.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0BA878)
                )
            }
        }

    ) {

        Scaffold(

            containerColor = Color(0xFFF2F3F6),

            topBar = {

                TopAppBar(

                    title = {

                        Column {

                            Text(
                                text = "Home Summary",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = today,
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    },

                    navigationIcon = {

                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            }
                        ) {
                            Icon(
                                Icons.Outlined.Menu,
                                contentDescription = "Menu"
                            )
                        }
                    },

                    actions = {

                        IconButton(
                            onClick = {
                                viewModel.refreshDashboard()
                            }
                        ) {

                            Icon(
                                Icons.Outlined.Refresh,
                                contentDescription = "Refresh",
                                tint = Color(0xFF5948EF)
                            )
                        }
                    },

                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
            }

        ) { padding ->

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF2F3F6)),

                contentPadding = PaddingValues(14.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                // Loading

                if (state.isLoading) {

                    item {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF6046EF)
                        )
                    }
                }

                // Error

                state.error?.let { error ->

                    item {

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFEEEE)
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {

                                Text(
                                    text = error,
                                    color = Color.Red,
                                    fontSize = 12.sp
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.refreshDashboard()
                                    }
                                ) {
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                }

                // Dashboard Heading

                item {

                    Column {

                        Text(
                            text = "Today's Summary",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B2236)
                        )

                        Text(
                            text = "Check your shop collections and balances",
                            fontSize = 11.sp,
                            color = Color(0xFF78869D)
                        )
                    }
                }

                // First Row: Pending + Collections

                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        MetricCard(
                            title = "PENDING DUES",
                            value = formatRupees(
                                state.totalPending
                            ),
                            subtitle = "Outstanding balance",
                            accent = Color(0xFFE53935),
                            modifier = Modifier.weight(1f)
                        )

                        MetricCard(
                            title = "COLLECTIONS",
                            value = formatRupees(
                                state.todayCollections
                            ),
                            subtitle = "Received today",
                            accent = Color(0xFF079C70),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Total Load

                item {

                    MetricCard(
                        title = "TODAY'S TOTAL LOAD",
                        value = "${state.todayBoxes} Boxes",
                        subtitle = "${state.todayWeight} kg delivered",
                        accent = Color(0xFF5948EF),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Today's Rate

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Column {

                                Text(
                                    text = "Today's Chicken Rate",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )

                                Text(
                                    text = "Latest available daily rate",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }

                            Text(
                                text = state.todayRate?.let {
                                    "₹$it"
                                } ?: "N/A",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color(0xFF5948EF)
                            )
                        }
                    }
                }

                // Top Balance Shops

                item {

                    SectionTitle(
                        title = "Top Balance Shops",
                        trailing = "${state.shopBalances.size} shops"
                    )
                }

                if (state.shopBalances.isEmpty() &&
                    !state.isLoading &&
                    state.error == null
                ) {

                    item {
                        Text(
                            text = "No outstanding shop balances",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }

                } else {

                    items(
                        state.shopBalances.take(5),
                        key = { it.shopName }
                    ) { shop ->

                        ShopBalanceItem(shop)
                    }
                }

                // Recent Payments Heading

                item {

                    SectionTitle(
                        title = "Recent Payments"
                    )
                }

                // Recent Payment Items

                if (state.recentPayments.isEmpty() &&
                    !state.isLoading &&
                    state.error == null
                ) {

                    item {
                        Text(
                            text = "No payments found",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                } else {

                    items(
                        state.recentPayments,
                        key = { it.id }
                    ) { payment ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = payment.point_name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        text = "${payment.tx_date} • ${payment.mode}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }

                                Text(
                                    text = "+${formatRupees(payment.amount)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF079C70)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
