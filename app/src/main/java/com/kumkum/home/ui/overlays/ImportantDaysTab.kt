package com.kumkum.home.ui.overlays

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kumkum.home.R
import com.kumkum.home.data.ImportantDayLogic
import com.kumkum.home.model.ImportantDay
import com.kumkum.home.ui.components.CheckVectorIcon
import com.kumkum.home.ui.components.GlassContainer
import com.kumkum.home.ui.components.PlusVectorIcon
import com.kumkum.home.ui.components.TrashVectorIcon
import com.kumkum.home.ui.theme.ConcentricMetrics
import com.kumkum.home.ui.theme.KumkumColors
import java.util.Calendar
import java.util.UUID

/**
 * Settings > Important Days content: list of upcoming days with add, edit, delete,
 * optional time, and optional notifications toggle.
 */
@Composable
fun ImportantDaysTabContent(
    days: List<ImportantDay>,
    nowMillis: Long,
    onSaveDay: (ImportantDay) -> Unit,
    onDeleteDay: (ImportantDay) -> Unit,
    onRequestNotificationPermission: (onProceed: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val upcoming = remember(days, nowMillis) {
        ImportantDayLogic.getUpcomingDays(days, nowMillis)
    }

    var editingDay by remember { mutableStateOf<ImportantDay?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.days_subtitle),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            val btnShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(btnShape)
                    .background(Color.White)
                    .clickable {
                        editingDay = null
                        showEditor = true
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlusVectorIcon(KumkumColors.ButtonPrimaryText, Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.days_add_button),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = KumkumColors.ButtonPrimaryText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showEditor) {
            ImportantDayEditorCard(
                initial = editingDay,
                is24Hour = is24Hour,
                onSave = { saved ->
                    if (saved.notifyEnabled) {
                        onRequestNotificationPermission {
                            onSaveDay(saved)
                        }
                    } else {
                        onSaveDay(saved)
                    }
                    showEditor = false
                    editingDay = null
                },
                onCancel = {
                    showEditor = false
                    editingDay = null
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (upcoming.isEmpty()) {
            val emptyShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(emptyShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), emptyShape)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.days_empty),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        color = KumkumColors.TextSecondary
                    )
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items = upcoming, key = { it.id }) { day ->
                    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    val timeLabel = ImportantDayLogic.formatTimeOptional(day.hour, day.minute, is24Hour)
                    val dateText = ImportantDayLogic.formatDateShort(day) +
                        (if (timeLabel != null) " • $timeLabel" else "")

                    val editCd = stringResource(R.string.days_edit_cd, day.title)
                    val deleteCd = stringResource(R.string.days_delete_cd, day.title)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(Color.White.copy(alpha = 0.13f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), cardShape)
                            .clickable {
                                editingDay = day
                                showEditor = true
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .semantics { contentDescription = editCd },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = day.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = if (day.notifyEnabled) "$dateText • Alert on" else dateText,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 12.sp,
                                    color = KumkumColors.TextSecondary.copy(alpha = 0.85f)
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { onDeleteDay(day) }
                                .semantics { contentDescription = deleteCd },
                            contentAlignment = Alignment.Center
                        ) {
                            TrashVectorIcon(Color(0xFFFFC2D0), Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportantDayEditorCard(
    initial: ImportantDay?,
    is24Hour: Boolean,
    onSave: (ImportantDay) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val now = remember { Calendar.getInstance() }
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var year by remember(initial) { mutableIntStateOf(initial?.year ?: now.get(Calendar.YEAR)) }
    var month by remember(initial) { mutableIntStateOf(initial?.month ?: (now.get(Calendar.MONTH) + 1)) }
    var dayOfMonth by remember(initial) { mutableIntStateOf(initial?.dayOfMonth ?: now.get(Calendar.DAY_OF_MONTH)) }
    var hour by remember(initial) { mutableStateOf(initial?.hour) }
    var minute by remember(initial) { mutableStateOf(initial?.minute) }
    var notifyEnabled by remember(initial) { mutableStateOf(initial?.notifyEnabled ?: false) }

    val cardShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
    val innerShape = RoundedCornerShape(ConcentricMetrics.SheetInnerBadgeRadius)

    GlassContainer(
        shape = cardShape,
        borderWidth = 1.dp,
        blurRadius = 16.dp,
        topTint = Color(0x45FFFFFF),
        bottomTint = Color(0x22FFD0E4),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(
                    if (initial == null) R.string.days_add_title else R.string.days_edit_title
                ),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(innerShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.30f), innerShape)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (title.isEmpty()) {
                    Text(
                        text = stringResource(R.string.days_title_placeholder),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    )
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    cursorBrush = SolidColor(Color.White),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        color = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val previewDay = ImportantDay("tmp", title, year, month, dayOfMonth, hour, minute)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(innerShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), innerShape)
                        .clickable {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    year = y
                                    month = m + 1
                                    dayOfMonth = d
                                },
                                year,
                                (month - 1).coerceIn(0, 11),
                                dayOfMonth
                            ).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ImportantDayLogic.formatDateShort(previewDay),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    )
                }

                val timeStr = ImportantDayLogic.formatTimeOptional(hour, minute, is24Hour)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(innerShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), innerShape)
                        .clickable {
                            TimePickerDialog(
                                context,
                                { _, h, min ->
                                    hour = h
                                    minute = min
                                },
                                hour ?: 10,
                                minute ?: 0,
                                is24Hour
                            ).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = timeStr ?: stringResource(R.string.days_pick_time),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    )
                }
            }

            if (hour != null) {
                Text(
                    text = stringResource(R.string.days_clear_time),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    ),
                    modifier = Modifier
                        .clickable {
                            hour = null
                            minute = null
                        }
                        .padding(vertical = 2.dp)
                )
            }

            // Optional notification toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(innerShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { notifyEnabled = !notifyEnabled }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (notifyEnabled) Color.White else Color.White.copy(alpha = 0.15f))
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (notifyEnabled) {
                        CheckVectorIcon(KumkumColors.ButtonPrimaryText, Modifier.size(13.dp))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.days_notify_label),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(innerShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.todo_cancel_button),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(innerShape)
                        .background(if (title.isNotBlank()) Color.White else Color.White.copy(alpha = 0.45f))
                        .clickable(enabled = title.isNotBlank()) {
                            onSave(
                                ImportantDay(
                                    id = initial?.id ?: UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    year = year,
                                    month = month,
                                    dayOfMonth = dayOfMonth,
                                    hour = hour,
                                    minute = minute,
                                    notifyEnabled = notifyEnabled
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.days_save),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = KumkumColors.ButtonPrimaryText
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationRationaleOverlay(
    onAllow: () -> Unit,
    onLater: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassContainer(
            cornerRadius = ConcentricMetrics.SheetOuterRadius,
            borderWidth = ConcentricMetrics.SheetBorderWidth,
            blurRadius = 26.dp,
            topTint = Color(0xD96B2344),
            bottomTint = Color(0xE645132B),
            fallbackTopTint = Color(0xE863203F),
            fallbackBottomTint = Color(0xF0401228),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ConcentricMetrics.SheetPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.notif_rationale_title),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                )
                Text(
                    text = stringResource(R.string.notif_rationale_body),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = KumkumColors.TextSecondary
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val btnShape = RoundedCornerShape(ConcentricMetrics.SheetInnerRadius)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(btnShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable(onClick = onLater),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.notif_rationale_later),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(btnShape)
                            .background(Color.White)
                            .clickable(onClick = onAllow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.notif_rationale_allow),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = KumkumColors.ButtonPrimaryText
                            )
                        )
                    }
                }
            }
        }
    }
}
