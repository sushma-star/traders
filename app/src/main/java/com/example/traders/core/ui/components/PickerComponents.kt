package com.example.traders.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.traders.core.constants.AppStrings
import com.example.traders.core.util.DateUtils
import com.example.traders.ui.theme.AppColors

/** One choice in a [SelectField]. */
data class SelectOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val badge: String? = null
)

/**
 * Dropdown used for every selector in the app (filters, sort, shop picker):
 * same height everywhere, opens a scrollable list with search.
 */
@Composable
fun <T> SelectField(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    title: String = placeholder,
    searchable: Boolean = true
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.value == selected }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(FieldHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable { open = true },
        shape = RoundedCornerShape(12.dp),
        color = AppColors.SurfaceMuted,
        border = BorderStroke(1.dp, AppColors.InputBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = current?.label ?: placeholder,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                fontWeight = if (current != null) FontWeight.SemiBold else FontWeight.Normal,
                color = if (current != null) AppColors.TextPrimary else AppColors.TextHint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = AppColors.TextSecondary)
        }
    }

    if (open) {
        SelectDialog(
            title = title,
            options = options,
            selected = selected,
            searchable = searchable,
            onSelect = {
                onSelect(it)
                open = false
            },
            onDismiss = { open = false }
        )
    }
}

@Composable
private fun <T> SelectDialog(
    title: String,
    options: List<SelectOption<T>>,
    selected: T?,
    searchable: Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, options) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) options
        else options.filter {
            it.label.lowercase().contains(q) ||
                (it.subtitle?.lowercase()?.contains(q) == true) ||
                (it.badge?.lowercase()?.contains(q) == true)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .heightIn(max = 560.dp)
                .imePadding(),
            shape = RoundedCornerShape(18.dp),
            color = AppColors.Surface
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = title, modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = AppStrings.CLOSE, tint = AppColors.TextSecondary)
                    }
                }
                if (searchable) {
                    SearchField(value = query, onValueChange = { query = it }, placeholder = AppStrings.SEARCH)
                    Spacer(Modifier.height(10.dp))
                }
                if (filtered.isEmpty()) {
                    Text(
                        text = AppStrings.NO_MATCHES,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(filtered) { _, option ->
                            val isSelected = option.value == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) AppColors.PrimarySoft else AppColors.Surface)
                                    .clickable { onSelect(option.value) }
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (option.badge != null) {
                                    Pill(text = option.badge, background = AppColors.PrimaryLight, content = AppColors.PrimaryDark)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.label,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) AppColors.PrimaryDark else AppColors.TextPrimary
                                    )
                                    if (option.subtitle != null) {
                                        Text(text = option.subtitle, fontSize = 11.5.sp, color = AppColors.TextSecondary)
                                    }
                                }
                                if (isSelected) {
                                    Icon(Icons.Outlined.Check, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Date input showing dd-MM-yyyy; opens the calendar. Value is "yyyy-MM-dd" or "" when empty.
 * [minDate] ("yyyy-MM-dd") disables earlier days.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = AppStrings.SELECT_DATE,
    clearable: Boolean = false,
    minDate: String? = null
) {
    var open by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .height(FieldHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable { open = true },
        shape = RoundedCornerShape(12.dp),
        color = AppColors.SurfaceMuted,
        border = BorderStroke(1.dp, AppColors.InputBorder)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (value.isBlank()) placeholder else DateUtils.display(value),
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
                color = if (value.isBlank()) AppColors.TextHint else AppColors.TextPrimary,
                maxLines = 1
            )
            if (clearable && value.isNotBlank()) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = AppStrings.CLEAR,
                    tint = AppColors.TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onValueChange("") }
                )
            }
        }
    }

    if (open) {
        val minMillis = minDate?.let { DateUtils.pickerMillisFromIso(it) }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.pickerMillisFromIso(value.ifBlank { DateUtils.todayIso() }),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    minMillis == null || utcTimeMillis >= minMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onValueChange(DateUtils.isoFromPickerMillis(it)) }
                    open = false
                }) { Text(AppStrings.OK, color = AppColors.Primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { open = false }) { Text(AppStrings.CANCEL, color = AppColors.TextSecondary) }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = AppColors.Primary,
                    todayDateBorderColor = AppColors.Primary,
                    todayContentColor = AppColors.Primary
                )
            )
        }
    }
}
