package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioOrder
import com.example.data.model.StudioProfile
import com.example.data.model.formatIdr
import com.example.data.model.normalizeWhatsappNumber
import com.example.data.model.parseStudioDateParts
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.theme.CardPlatinumBottom
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftButtonColor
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
    val context = LocalContext.current
    var calendarInstance by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDay by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }
    var selectedStatusFilter by remember { mutableStateOf("Aktif") }
    var selectedEventTypeFilter by remember { mutableStateOf("Semua") }
    var selectedCityFilter by remember { mutableStateOf("Semua") }

    val statusOptions = remember {
        listOf("Aktif", "Semua") + StudioCatalogConstants.orderStatuses
    }
    val eventTypeOptions = remember(orders) {
        listOf("Semua") + (StudioCatalogConstants.eventTypes + orders.map { it.eventType.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val cityOptions = remember(orders) {
        listOf("Semua") + orders.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val hasActiveFilter = selectedStatusFilter != "Aktif" ||
        selectedEventTypeFilter != "Semua" ||
        selectedCityFilter != "Semua"

    val resetAllFilters = {
        selectedStatusFilter = "Aktif"
        selectedEventTypeFilter = "Semua"
        selectedCityFilter = "Semua"
    }

    val filteredCalendarOrders = remember(
        orders,
        selectedStatusFilter,
        selectedEventTypeFilter,
        selectedCityFilter,
    ) {
        orders.filter { order ->
            val matchesStatus = when (selectedStatusFilter) {
                "Aktif" -> order.status != "Dibatalkan"
                "Semua" -> true
                else -> order.status == selectedStatusFilter
            }
            val matchesEventType = selectedEventTypeFilter == "Semua" ||
                order.eventType.equals(selectedEventTypeFilter, ignoreCase = true)
            val matchesCity = selectedCityFilter == "Semua" ||
                order.city.trim().equals(selectedCityFilter, ignoreCase = true)
            matchesStatus && matchesEventType && matchesCity
        }
    }

    val currentYear = calendarInstance.get(Calendar.YEAR)
    val currentMonth = calendarInstance.get(Calendar.MONTH) // 0-11

    val tempCal = (calendarInstance.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) // 1 (Sun) to 7 (Sat)
    val blankDaysBefore = (firstDayOfWeek + 5) % 7

    val localeId = Locale.forLanguageTag("id-ID")
    val monthNameYearStr = SimpleDateFormat("MMMM yyyy", localeId).format(calendarInstance.time)
    val monthShortName = SimpleDateFormat("MMM", localeId).format(calendarInstance.time)

    val parsedOrdersByDay = remember(filteredCalendarOrders, currentYear, currentMonth) {
        val grouped = mutableMapOf<Int, MutableList<StudioOrder>>()
        filteredCalendarOrders.forEach { order ->
            val parsed = parseStudioDateParts(order.eventDate)
            if (parsed != null && parsed.year == currentYear && parsed.month0 == currentMonth) {
                grouped.getOrPut(parsed.day) { mutableListOf() }.add(order)
            }
        }
        grouped.toMap()
    }

    val monthOrders = remember(parsedOrdersByDay) {
        parsedOrdersByDay.entries
            .sortedBy { it.key }
            .flatMap { it.value }
    }

    val eventsOnSelectedDate = remember(parsedOrdersByDay, selectedDay) {
        parsedOrdersByDay[selectedDay].orEmpty()
    }

    val monthTotalRevenue = remember(monthOrders) { monthOrders.sumOf { it.totalAfterPromo } }
    val mask: (Long) -> String = { amt -> if (amountsHidden) "IDR. •••••" else formatIdr(amt) }

    val todayCal = Calendar.getInstance()
    val isCurrentMonth = currentMonth == todayCal.get(Calendar.MONTH) &&
        currentYear == todayCal.get(Calendar.YEAR) &&
        selectedDay == todayCal.get(Calendar.DAY_OF_MONTH)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "cal_header") {
            NeoTopGreetingHeader(
                badgeText = "Kalender Studio",
                greetingTitle = "Jadwal & Klien",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
            )
        }

        item(key = "cal_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NeoDropdownFilterChip(
                    prefixLabel = "Status",
                    selectedValue = selectedStatusFilter,
                    options = statusOptions,
                    defaultValue = "Aktif",
                    onSelected = { selectedStatusFilter = it },
                    testTag = "calendar_filter_status",
                )
                NeoDropdownFilterChip(
                    prefixLabel = "Acara",
                    selectedValue = selectedEventTypeFilter,
                    options = eventTypeOptions,
                    onSelected = { selectedEventTypeFilter = it },
                    testTag = "calendar_filter_event_type",
                )
                if (cityOptions.size > 1) {
                    NeoDropdownFilterChip(
                        prefixLabel = "Kota",
                        selectedValue = selectedCityFilter,
                        options = cityOptions,
                        onSelected = { selectedCityFilter = it },
                        testTag = "calendar_filter_city",
                    )
                }
                if (hasActiveFilter) {
                    NeoResetFilterChip(
                        onClick = resetAllFilters,
                        testTag = "calendar_filter_reset",
                    )
                }
            }
        }

        // Monthly Summary Banner Card (Royal Indigo Gradient Anchor)
        item(key = "month_summary") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NeoIndigo, CardPlatinumBottom),
                            ),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Agenda $monthShortName $currentYear",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.80f),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${monthOrders.size} Sesi Terjadwal",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Nilai Acara",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.80f),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = mask(monthTotalRevenue),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF6EE7B7),
                            )
                        }
                    }
                }
            }
        }

        // Month Selector & Calendar Grid Card
        item(key = "month_picker") {
            NeoGroupedCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calendar_prev_month"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Bulan sebelumnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = monthNameYearStr.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (!isCurrentMonth) {
                                Surface(
                                    onClick = {
                                        val now = Calendar.getInstance()
                                        calendarInstance = now
                                        selectedDay = now.get(Calendar.DAY_OF_MONTH)
                                    },
                                    shape = CircleShape,
                                    color = neoSoftButtonColor(),
                                    border = neoControlBorder(),
                                    modifier = Modifier.testTag("calendar_today_btn"),
                                ) {
                                    Text(
                                        text = "Hari Ini",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val nextCal = (calendarInstance.clone() as Calendar).apply {
                                    add(Calendar.MONTH, 1)
                                }
                                calendarInstance = nextCal
                                selectedDay = 1
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calendar_next_month"),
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

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                for (col in 0 until 7) {
                                    val dayIndex = row * 7 + col - blankDaysBefore + 1
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (dayIndex in 1..daysInMonth) {
                                            val isSelected = dayIndex == selectedDay
                                            val isToday = dayIndex == todayCal.get(Calendar.DAY_OF_MONTH) &&
                                                currentMonth == todayCal.get(Calendar.MONTH) &&
                                                currentYear == todayCal.get(Calendar.YEAR)
                                            val dayOrders = parsedOrdersByDay[dayIndex].orEmpty()
                                            val hasEvents = dayOrders.isNotEmpty()

                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> MaterialTheme.colorScheme.primary
                                                            hasEvents -> NeoVioletBg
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
                                                            fontWeight = if (isSelected || isToday || hasEvents) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 11.sp,
                                                        ),
                                                        color = when {
                                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                                            hasEvents -> NeoViolet
                                                            else -> MaterialTheme.colorScheme.onSurface
                                                        },
                                                    )
                                                    if (hasEvents) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary else NeoViolet
                                                                ),
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.size(34.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Events Header & List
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
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Tidak ada jadwal pemotretan pada $selectedDay $monthShortName $currentYear.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(eventsOnSelectedDate, key = { it.id }) { order ->
                CalendarAgendaOrderCard(
                    order = order,
                    maskedAmount = mask(order.totalAfterPromo),
                    onClick = { onOpenOrderDetail(order) },
                    onWhatsappClick = {
                        val wa = normalizeWhatsappNumber(order.phone)
                        if (wa.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa")))
                            }
                        }
                    },
                )
            }
        }

        // Remaining month events quick list when month has schedules
        if (monthOrders.isNotEmpty()) {
            item(key = "month_upcoming_header") {
                NeoSectionHeader(
                    title = "Semua Jadwal $monthShortName $currentYear",
                    trailingText = "${monthOrders.size} acara",
                )
            }
            item(key = "month_upcoming_list") {
                NeoGroupedCard {
                    monthOrders.forEachIndexed { idx, order ->
                        val parsed = parseStudioDateParts(order.eventDate)
                        val dayLabel = parsed?.day?.toString()?.padStart(2, '0') ?: "--"
                        val isCurrentDay = parsed?.day == selectedDay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (parsed != null) selectedDay = parsed.day
                                    onOpenOrderDetail(order)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrentDay) MaterialTheme.colorScheme.primary else neoSoftMutedColor(),
                                border = if (isCurrentDay) null else neoControlBorder(),
                                modifier = Modifier.size(width = 40.dp, height = 38.dp),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCurrentDay) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = order.brideName.ifBlank { order.eventName },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = listOf(order.eventType, order.city.ifBlank { "Lokasi TBD" })
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            CalendarStatusPill(status = order.status)
                        }
                        if (idx < monthOrders.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = neoDividerColor(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarAgendaOrderCard(
    order: StudioOrder,
    maskedAmount: String,
    onClick: () -> Unit,
    onWhatsappClick: () -> Unit,
) {
    NeoGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeoViolet),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.brideName.ifBlank { order.eventName },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = order.eventType.ifBlank { "Wedding / Sesi Foto" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                CalendarStatusPill(status = order.status)
            }

            HorizontalDivider(color = neoDividerColor())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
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
                        Surface(
                            onClick = onWhatsappClick,
                            shape = CircleShape,
                            color = neoSoftButtonColor(),
                            border = BorderStroke(1.dp, NeoEmerald),
                            modifier = Modifier.defaultMinSize(minHeight = 28.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Call,
                                    contentDescription = "Hubungi WhatsApp",
                                    tint = NeoEmerald,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = order.phone,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NeoEmerald,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Nilai Acara",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = maskedAmount,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarStatusPill(status: String) {
    Surface(
        color = when (status) {
            "Lunas", "Selesai" -> NeoEmerald
            "DP Terbayar" -> NeoViolet
            "Dibatalkan" -> NeoRed
            else -> NeoAmber
        },
        shape = CircleShape,
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
