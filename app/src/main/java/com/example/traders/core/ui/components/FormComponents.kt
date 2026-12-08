package com.example.traders.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.traders.core.constants.AppStrings
import com.example.traders.ui.theme.AppColors

/** Same height for every input, dropdown and date field. */
val FieldHeight: Dp = 52.dp

enum class ButtonStyle { Primary, Success, Outline, Danger, Soft, Dark }

@Composable
fun appFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AppColors.Primary,
    unfocusedBorderColor = AppColors.InputBorder,
    errorBorderColor = AppColors.Danger,
    focusedContainerColor = AppColors.Surface,
    unfocusedContainerColor = AppColors.SurfaceMuted,
    errorContainerColor = AppColors.DangerSoft,
    cursorColor = AppColors.Primary
)

/** App button in one of the shared styles. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 44.dp
) {
    val (container, content, border) = when (style) {
        ButtonStyle.Primary -> Triple(AppColors.Primary, AppColors.OnPrimary, null)
        ButtonStyle.Success -> Triple(AppColors.Success, AppColors.OnPrimary, null)
        ButtonStyle.Danger -> Triple(AppColors.Danger, AppColors.OnPrimary, null)
        ButtonStyle.Dark -> Triple(AppColors.TextPrimary, AppColors.OnPrimary, null)
        ButtonStyle.Soft -> Triple(AppColors.PrimaryLight, AppColors.PrimaryDark, null)
        ButtonStyle.Outline -> Triple(AppColors.Surface, AppColors.TextPrimary, BorderStroke(1.dp, AppColors.InputBorder))
    }
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(11.dp),
        border = border,
        contentPadding = PaddingValues(horizontal = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.45f),
            disabledContentColor = content.copy(alpha = 0.8f)
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = content, strokeWidth = 2.dp)
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

/** Field label with optional red star. */
@Composable
fun FieldLabel(text: String, required: Boolean = false, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
        if (required) Text(text = " *", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.Danger)
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

/** Standard text input. */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: ImageVector? = null,
    prefix: String? = null,
    suffix: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    bold: Boolean = false
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = FieldHeight),
            placeholder = { Text(placeholder, fontSize = 14.sp, maxLines = 1) },
            leadingIcon = if (leadingIcon != null) {
                { Icon(leadingIcon, contentDescription = null, tint = AppColors.TextSecondary) }
            } else null,
            prefix = if (prefix != null) {
                { Text(prefix, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary) }
            } else null,
            suffix = if (suffix != null) {
                { Text(suffix, fontSize = 13.sp, color = AppColors.TextSecondary) }
            } else null,
            isError = error != null,
            enabled = enabled,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                fontSize = 15.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = appFieldColors()
        )
        if (error != null) {
            Text(text = error, fontSize = 12.sp, color = AppColors.Danger, modifier = Modifier.padding(top = 4.dp, start = 2.dp))
        }
    }
}

/**
 * Full-width dialog with a header, scrollable body and a fixed footer.
 * Used for every form in the app.
 */
@Composable
fun AppDialog(
    title: String,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    scrollable: Boolean = true,
    footer: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .imePadding()
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Surface
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.PrimarySoft)
                        .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        if (subtitle != null) {
                            Text(text = subtitle, fontSize = 12.5.sp, color = AppColors.TextSecondary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AppColors.Surface)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = AppStrings.CLOSE, tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                HorizontalDivider(color = AppColors.Border)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content
                )

                // Footer
                if (footer != null) {
                    HorizontalDivider(color = AppColors.Border)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = footer
                    )
                }
            }
        }
    }
}

/** Segmented control (e.g. Cash / UPI / Bank, Active / Inactive). */
@Composable
fun <T> SegmentedSelector(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: (T) -> Color = { AppColors.Primary }
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.Tag)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) selectedColor(option) else Color.Transparent)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) AppColors.OnPrimary else AppColors.TagText,
                    maxLines = 1
                )
            }
        }
    }
}

/** Highlighted info box inside dialogs. */
@Composable
fun InfoBox(
    modifier: Modifier = Modifier,
    background: Color = AppColors.SurfaceMuted,
    borderColor: Color = AppColors.Border,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}
