package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioOrder
import com.example.data.model.StudioProfile
import com.example.data.model.formatIdr
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoSoftMutedColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    profile: StudioProfile,
    orders: List<StudioOrder>,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onOpenOrderDetail: (StudioOrder) -> Unit,
) {
    var calendarInstance by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDay by remember { mutableStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }

    val currentYear = calendarInstance.get(Calendar.YEAR)
    val currentMonth = calendarInstance.get(Calendar.MONTH) // 0-11

    val tempCal = (calendarInstance.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) // 1 (Sun) to 7 (Sat)
    val blankDaysBefore = (firstDayOfWeek + 5) % 7

    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
    val monthNameYearStr = monthFormat.format(calendarInstance.time)

    val monthShortName = SimpleDateFormat("MMM", Locale("id", "ID")).format(calendarInstance.time).lowercase()
    val monthNumStr = (currentMonth + 1).toString()

    val monthOrders = remember(orders, currentYear, currentMonth) {
        orders.filter { order ->
            val d = order.eventDate.lowercase()
            d.contains(monthShortName) || d.contains(monthNumStr) || d.contains(currentYear.toString())
        }
    }

    val eventsOnSelectedDate = remember(monthOrders, selectedDay) {
        monthOrders.filter { order ->
            order.eventDate.lowercase().contains(selectedDay.toString())
        }
    }

    val monthTotalRevenue = remember(monthOrders) { monthOrders.sumOf { it.totalAfterPromo } }
    val mask: (Long) -> String = { amt -> if (amountsHidden) "IDR. •••••" else formatIdr(amt) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "cal_header") {
            NeoTopGreetingHeader(
                badgeText = "Kalender Studio",
                greetingTitle = "Jadwal & Klien Terjadwal",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
            )
        }

        // Monthly Summary Banner Card
        item(key = "month_summary") {
            NeoGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Agenda Bulan Ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${monthOrders.size} Sesi Pemotretan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Nilai Acara",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mask(monthTotalRevenue),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeoViolet,
                        )
                    }
                }
            }
        }

        // Month Selector & Calendar Grid Card
        item(key = "month_picker") {
            NeoGroupedCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                val nextCal = (calendarInstance.clone() as Calendar).apply {
                                    add(Calendar.MONTH, -1)
                                }
                                calendarInstance = nextCal
                                selectedDay = 1
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Bulan sebelumnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = monthNameYearStr.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        IconButton(
                            onClick = {
                                val nextCal = (calendarInstance.clone() as Calendar).apply {
                                    add(Calendar.MONTH, 1)
                                }
                                calendarInstance = nextCal
                                selectedDay = 1
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Bulan berikutnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Weekdays header
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Calendar Days Grid
                    val totalCells = blankDaysBefore + daysInMonth
                    val rows = (totalCells + 6) / 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                for (col in 0 until 7) {
                                    val dayIndex = row * 7 + col - blankDaysBefore + 1
                                    if (dayIndex in 1..daysInMonth) {
                                        val isSelected = dayIndex == selectedDay
                                        val todayCal = Calendar.getInstance()
                                        val isToday = dayIndex == todayCal.get(Calendar.DAY_OF_MONTH) &&
                                            currentMonth == todayCal.get(Calendar.MONTH) &&
                                            currentYear == todayCal.get(Calendar.YEAR)

                                        val hasEvents = monthOrders.any { order ->
                                            order.eventDate.lowercase().contains(dayIndex.toString())
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> neoSoftMutedColor()
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { selectedDay = dayIndex },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Text(
                                                    text = dayIndex.toString(),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 12.sp,
                                                    ),
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                )
                                                if (hasEvents && !isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(NeoViolet),
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(38.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Events Header & List synced with client details
        item(key = "selected_events_header") {
            NeoSectionHeader(
                title = "Agenda: $selectedDay $monthNameYearStr",
                trailingText = "${eventsOnSelectedDate.size} klien",
            )
        }

        if (eventsOnSelectedDate.isEmpty()) {
            item(key = "empty_events") {
                NeoGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Tidak ada jadwal pemotretan klien pada tanggal ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(eventsOnSelectedDate, key = { it.id }) { order ->
                NeoGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOrderDetail(order) }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeoViolet.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = NeoViolet,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = order.brideName.ifBlank { order.eventName },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = order.eventType.ifBlank { "Wedding / Sesi Foto" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Surface(
                                color = when (order.status) {
                                    "Lunas", "Selesai" -> NeoEmerald
                                    "DP Terbayar" -> NeoViolet
                                    else -> Color(0xFFD97706)
                                },
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = order.status,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = order.city.ifBlank { "Lokasi TBD" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (order.phone.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Call,
                                            contentDescription = null,
                                            tint = NeoEmerald,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = order.phone,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = NeoEmerald,
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Nilai Acara",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = mask(order.totalAfterPromo),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
