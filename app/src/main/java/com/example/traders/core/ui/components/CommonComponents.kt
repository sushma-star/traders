package com.example.traders.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.util.NameUtils
import com.example.traders.ui.theme.AppColors

/** White card with a thin border (no shadow). */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    color: Color = AppColors.Surface,
    borderColor: Color = AppColors.Border,
    padding: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = color,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/** Round avatar with the shop initials in the shop's colour. */
@Composable
fun ShopAvatar(name: String, size: Dp = 38.dp) {
    val color = AppColors.AvatarPalette[NameUtils.colorIndex(name, AppColors.AvatarPalette.size)]
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.10f))
            .border(1.5.dp, color.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = NameUtils.initials(name),
            fontSize = (size.value * 0.33f).sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

/** Small coloured label, e.g. "#4", "Billed", "Inactive". */
@Composable
fun Pill(
    text: String,
    background: Color,
    content: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null,
    fontSize: Int = 11
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .then(if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(50)) else Modifier)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size((fontSize + 1).dp))
            Spacer(Modifier.width(3.dp))
        }
        Text(text = text, fontSize = fontSize.sp, fontWeight = FontWeight.Bold, color = content, maxLines = 1)
    }
}

@Composable
fun ShopNoBadge(number: Int) {
    Pill(text = AppStrings.HASH + number, background = AppColors.PrimaryLight, content = AppColors.PrimaryDark)
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color, background: Color, size: Dp = 38.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(background, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size / 2))
    }
}

/** Summary number card. When [onClick] is set it acts as a filter toggle. */
@Composable
fun KpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = AppColors.TextPrimary,
    hint: String? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    AppCard(
        modifier = modifier,
        color = if (selected) AppColors.PrimarySoft else AppColors.Surface,
        borderColor = if (selected) AppColors.Primary else AppColors.Border,
        padding = 12.dp,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = label.uppercase(),
                modifier = Modifier.weight(1f),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextSecondary,
                lineHeight = 13.sp
            )
            Spacer(Modifier.width(6.dp))
            IconBadge(icon = icon, tint = iconTint, background = iconBackground, size = 30.dp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (hint != null) {
            Text(text = hint, fontSize = 11.sp, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Screen heading with optional subtitle. */
@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column {
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        Text(text = subtitle, fontSize = 12.sp, color = AppColors.TextSecondary)
    }
}

/** One-line description shown at the top of a tab (the title is in the top bar). */
@Composable
fun ScreenSubtitle(text: String) {
    Text(text = text, fontSize = 12.5.sp, color = AppColors.TextSecondary)
}

@Composable
fun SectionTitle(title: String, icon: ImageVector, iconTint: Color, count: Int? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        if (count != null && count > 0) {
            Spacer(Modifier.width(8.dp))
            Pill(text = count.toString(), background = AppColors.DangerLight, content = AppColors.Danger)
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

/** Search box used on every list screen. */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().height(FieldHeight),
        placeholder = { Text(placeholder, fontSize = 13.sp, maxLines = 1) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.TextSecondary) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = AppStrings.CLEAR, tint = AppColors.TextSecondary)
                }
            }
        } else null,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(12.dp),
        colors = appFieldColors()
    )
}

/** Empty / no-results box with an optional action. */
@Composable
fun EmptyState(
    title: String,
    message: String,
    icon: ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    background: Color = AppColors.SurfaceMuted,
    borderColor: Color = AppColors.Border,
    textColor: Color = AppColors.TextSecondary
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
            }
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(3.dp))
            Text(text = message, fontSize = 12.5.sp, color = textColor, textAlign = TextAlign.Center)
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(12.dp))
                AppButton(text = actionText, onClick = onAction, style = ButtonStyle.Outline)
            }
        }
    }
}

/** Red error banner. */
@Composable
fun ErrorBanner(text: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = AppColors.DangerSoft,
        border = BorderStroke(1.dp, AppColors.DangerLight)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(text = text, color = AppColors.Danger, fontSize = 13.sp)
            if (onRetry != null) {
                TextButton(onClick = onRetry, contentPadding = PaddingValues(0.dp)) {
                    Text(AppStrings.TRY_AGAIN, color = AppColors.Primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Yes / no confirmation dialog (used for every delete). */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            AppButton(
                text = confirmText,
                onClick = onConfirm,
                style = if (danger) ButtonStyle.Danger else ButtonStyle.Primary
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.CANCEL, color = AppColors.TextSecondary) }
        },
        containerColor = AppColors.Surface
    )
}

/** A label/value pair laid out in a row. */
@Composable
fun LabelValue(label: String, value: String, valueColor: Color = AppColors.TextPrimary, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Small round icon action used in list rows (edit, delete, history...). */
@Composable
fun RowIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = AppColors.TextSecondary,
    background: Color = AppColors.Surface,
    borderColor: Color = AppColors.Border,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (enabled) background else AppColors.SurfaceMuted)
            .border(1.dp, borderColor, RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else AppColors.TextHint,
            modifier = Modifier.size(17.dp)
        )
    }
}
