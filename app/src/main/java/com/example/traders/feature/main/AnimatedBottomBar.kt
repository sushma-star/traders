package com.example.traders.feature.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.feature.main.constants.MainStrings
import com.example.traders.ui.theme.AppColors

enum class AppTab(val label: String, val title: String, val icon: ImageVector) {
    Home(MainStrings.TAB_HOME, MainStrings.TITLE_HOME, Icons.Outlined.Home),
    Shops(MainStrings.TAB_SHOPS, MainStrings.TITLE_SHOPS, Icons.Outlined.Storefront),
    Load(MainStrings.TAB_LOAD, MainStrings.TITLE_LOAD, Icons.Outlined.Inventory2),
    Orders(MainStrings.TAB_ORDERS, MainStrings.TITLE_ORDERS, Icons.AutoMirrored.Outlined.ReceiptLong),
    Payments(MainStrings.TAB_PAYMENTS, MainStrings.TITLE_PAYMENTS, Icons.Outlined.Payments)
}

/**
 * Floating pill bottom bar: the selected tab grows into a green capsule with
 * its label, the icon bounces in, and an optional badge shows pending work.
 */
@Composable
fun AnimatedBottomBar(
    selected: AppTab,
    onSelect: (AppTab) -> Unit,
    badges: Map<AppTab, Int> = emptyMap()
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Background)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = AppColors.PrimaryDark
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    BottomBarItem(
                        tab = tab,
                        isSelected = tab == selected,
                        badge = badges[tab] ?: 0,
                        onClick = { onSelect(tab) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    tab: AppTab,
    isSelected: Boolean,
    badge: Int,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (isSelected) AppColors.PrimaryLight else AppColors.PrimaryDark,
        animationSpec = tween(durationMillis = 250),
        label = "tabBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.PrimaryDark else AppColors.PrimaryLight.copy(alpha = 0.75f),
        animationSpec = tween(durationMillis = 250),
        label = "tabContent"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tabIconScale"
    )
    val horizontalPadding by animateDpAsState(
        targetValue = if (isSelected) 12.dp else 8.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tabPadding"
    )

    Box(
        modifier = Modifier
            .weight(if (isSelected) 2.4f else 1f)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(background)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = contentColor,
                    modifier = Modifier
                        .size(22.dp)
                        .scale(iconScale)
                )
                if (badge > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-4).dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(AppColors.Warning),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (badge > 9) AppStrings.NINE_PLUS else badge.toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.OnPrimary
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = isSelected,
                enter = expandHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkHorizontally(animationSpec = tween(180)) + fadeOut(tween(120))
            ) {
                Text(
                    text = tab.label,
                    modifier = Modifier.padding(start = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}
