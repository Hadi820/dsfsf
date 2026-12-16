package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.data.model.StudioParsedDate
import com.example.data.model.parseStudioDateParts
import com.example.ui.components.NeoButtonSize
import com.example.ui.components.NeoOutlineButton
import com.example.ui.components.NeoPrimaryButton
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoInputBorder
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoPrimaryText
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.PrimaryBlueGradient
import java.util.Calendar

enum class ClientSortOption(val label: String) {
    NEWEST("Terbaru"),
    NAME_ASC("Nama A–Z"),
    NAME_DESC("Nama Z–A"),
    HIGHEST_VALUE("Nilai Order Tertinggi"),
    HIGHEST_REMAINING("Sisa Tagihan Terbesar"),
    MOST_ORDERS("Order Terbanyak"),
    UPCOMING_EVENT("Acara Terdekat"),
}

data class ClientFilterCriteria(
    val searchQuery: String = "",
    val role: String = "Semua",
    val eventType: String = "Semua",
    val orderStatus: String = "Semua",
    val city: String = "Semua",
    val eventMonthKey: String = "Semua",
    val contactFilter: String = "Semua",
    val sortOption: ClientSortOption = ClientSortOption.NEWEST,
) {
    val activeFilterBadgeCount: Int
        get() = listOf(
            role != "Semua",
            eventType != "Semua",
            orderStatus != "Semua",
            city != "Semua",
            eventMonthKey != "Semua",
            contactFilter != "Semua",
            sortOption != ClientSortOption.NEWEST,
        ).count { it }

    val hasAnyFilterOrSearch: Boolean
        get() = activeFilterBadgeCount > 0 || searchQuery.isNotBlank()
}

data class ClientWithMetrics(
    val client: StudioClient,
    val linkedOrders: List<StudioOrder>,
    val activeOrders: List<StudioOrder>,
    val totalValue: Long,
    val collectedSum: Long,
    val remainingSum: Long,
    val parsedDates: List<StudioParsedDate>,
    val nearestEventSortKey: Long,
    val upcomingEventDaysLeft: Int?,
    val initials: String,
)

object ClientFilterCatalog {
    val orderStatusOptions = listOf(
        "Semua",
        "Ada Tagihan",
        "Lunas",
        "Punya Pesanan",
        "Belum Ada Pesanan",
    )

    val contactFilterOptions = listOf(
        "Semua",
        "Ada WhatsApp",
        "Ada Email",
        "Ada Instagram",
        "Kontak Lengkap",
    )
}

fun buildClientInitials(name: String): String {
    val words = name
        .trim()
        .split(Regex("[\\s&/]+"))
        .map { it.filter { ch -> ch.isLetterOrDigit() } }
        .filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "KL"
        words.size == 1 -> words.first().take(2).uppercase()
        else -> "${words.first().first()}${words[1].first()}".uppercase()
    }
}

fun computeUpcomingDaysLeft(
    dates: List<StudioParsedDate>,
    todayCal: Calendar = Calendar.getInstance(),
): Int? {
    if (dates.isEmpty()) return null
    val todayMidnight = (todayCal.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val millisPerDay = 86_400_000L
    return dates.mapNotNull { parts ->
        val eventMillis = Calendar.getInstance().apply {
            set(parts.year, parts.month0, parts.day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val diffDays = ((eventMillis - todayMidnight) / millisPerDay).toInt()
        if (diffDays >= 0) diffDays else null
    }.minOrNull()
}

fun formatCountdownBadge(daysLeft: Int?): String? {
    return when {
        daysLeft == null -> null
        daysLeft == 0 -> "Hari Ini"
        daysLeft == 1 -> "Besok"
        daysLeft in 2..30 -> "H-$daysLeft"
        else -> null
    }
}

fun buildClientMetrics(
    clients: List<StudioClient>,
    ordersByClientId: Map<String, List<StudioOrder>>,
    todayCal: Calendar = Calendar.getInstance(),
): List<ClientWithMetrics> {
    return clients.map { client ->
        val linkedOrders = ordersByClientId[client.id].orEmpty()
        val activeOrders = linkedOrders.filter { it.status != "Dibatalkan" }
        val totalValue = activeOrders.sumOf { it.totalAfterPromo }
        val remainingSum = activeOrders.sumOf { it.remainingBalance }
        val collectedSum = (totalValue - remainingSum).coerceAtLeast(0L)
        val parsedDates = (listOf(client.eventDate) + activeOrders.map { it.eventDate })
            .mapNotNull { parseStudioDateParts(it) }
        val nearestEventSortKey = parsedDates.minOfOrNull { parts ->
            Calendar.getInstance().apply {
                set(parts.year, parts.month0, parts.day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } ?: Long.MAX_VALUE
        val upcomingDays = computeUpcomingDaysLeft(parsedDates, todayCal)

        ClientWithMetrics(
            client = client,
            linkedOrders = linkedOrders,
            activeOrders = activeOrders,
            totalValue = totalValue,
            collectedSum = collectedSum,
            remainingSum = remainingSum,
            parsedDates = parsedDates,
            nearestEventSortKey = nearestEventSortKey,
            upcomingEventDaysLeft = upcomingDays,
            initials = buildClientInitials(client.name),
        )
    }
}

fun filterAndSortClientMetrics(
    items: List<ClientWithMetrics>,
    criteria: ClientFilterCriteria,
): List<ClientWithMetrics> {
    val q = criteria.searchQuery.trim().lowercase()
    val filtered = items.filter { entry ->
        val client = entry.client
        val matchesRole = criteria.role == "Semua" ||
            client.role.trim().equals(criteria.role, ignoreCase = true)

        val matchesEventType = criteria.eventType == "Semua" ||
            client.eventType.trim().equals(criteria.eventType, ignoreCase = true) ||
            entry.activeOrders.any { it.eventType.trim().equals(criteria.eventType, ignoreCase = true) }

        val matchesCity = criteria.city == "Semua" ||
            (criteria.city == "Tanpa Kota" && client.city.isBlank()) ||
            client.city.trim().equals(criteria.city, ignoreCase = true) ||
            entry.activeOrders.any { it.city.trim().equals(criteria.city, ignoreCase = true) }

        val matchesOrderStatus = when (criteria.orderStatus) {
            "Punya Pesanan" -> entry.linkedOrders.isNotEmpty()
            "Ada Tagihan" -> entry.remainingSum > 0L
            "Lunas" -> entry.activeOrders.isNotEmpty() && entry.remainingSum == 0L
            "Belum Ada Pesanan" -> entry.linkedOrders.isEmpty()
            else -> true
        }

        val matchesMonth = when (criteria.eventMonthKey) {
            "Semua" -> true
            "Tanpa Tanggal" -> entry.parsedDates.isEmpty()
            else -> entry.parsedDates.any { it.monthYearKey == criteria.eventMonthKey }
        }

        val matchesContact = when (criteria.contactFilter) {
            "Ada WhatsApp" -> client.phone.filter { it.isDigit() }.length >= 8
            "Ada Email" -> client.email.contains("@")
            "Ada Instagram" -> client.instagram.trim().isNotBlank()
            "Kontak Lengkap" -> client.phone.isNotBlank() &&
                client.email.contains("@") &&
                client.homeAddress.isNotBlank()
            else -> true
        }

        val matchesQuery = q.isEmpty() ||
            client.name.lowercase().contains(q) ||
            client.phone.lowercase().contains(q) ||
            client.email.lowercase().contains(q) ||
            client.instagram.lowercase().contains(q) ||
            client.role.lowercase().contains(q) ||
            client.city.lowercase().contains(q) ||
            client.venueAddress.lowercase().contains(q) ||
            client.homeAddress.lowercase().contains(q) ||
            client.primaryEventName.lowercase().contains(q) ||
            client.eventType.lowercase().contains(q) ||
            client.eventDate.lowercase().contains(q) ||
            client.notes.lowercase().contains(q) ||
            entry.linkedOrders.any { order ->
                order.orderNumber.lowercase().contains(q) ||
                    order.eventName.lowercase().contains(q) ||
                    order.city.lowercase().contains(q)
            }

        matchesRole &&
            matchesEventType &&
            matchesCity &&
            matchesOrderStatus &&
            matchesMonth &&
            matchesContact &&
            matchesQuery
    }

    return when (criteria.sortOption) {
        ClientSortOption.NEWEST -> filtered
        ClientSortOption.NAME_ASC -> filtered.sortedBy { it.client.name.trim().lowercase() }
        ClientSortOption.NAME_DESC -> filtered.sortedByDescending { it.client.name.trim().lowercase() }
        ClientSortOption.HIGHEST_VALUE -> filtered.sortedByDescending { it.totalValue }
        ClientSortOption.HIGHEST_REMAINING -> filtered.sortedByDescending { it.remainingSum }
        ClientSortOption.MOST_ORDERS -> filtered.sortedByDescending { it.linkedOrders.size }
        ClientSortOption.UPCOMING_EVENT -> filtered.sortedWith(
            compareBy<ClientWithMetrics> { it.upcomingEventDaysLeft ?: Int.MAX_VALUE }
                .thenBy { it.nearestEventSortKey },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClientsFilterBottomSheet(
    initialCriteria: ClientFilterCriteria,
    allMetrics: List<ClientWithMetrics>,
    roleOptions: List<String>,
    eventTypeOptions: List<String>,
    cityOptions: List<String>,
    monthOptions: List<Pair<String, String>>,
    onApply: (ClientFilterCriteria) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember(initialCriteria) { mutableStateOf(initialCriteria) }
    val previewCount = remember(allMetrics, draft) {
        filterAndSortClientMetrics(allMetrics, draft).size
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NeoSurface,
        modifier = Modifier.testTag("clients_filter_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryBlueGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Filter & Urutkan Klien",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NeoHeadingText,
                        )
                        Text(
                            text = "$previewCount klien cocok dengan kriteria",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoSecondaryText,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup filter",
                        tint = NeoSecondaryText,
                    )
                }
            }

            HorizontalDivider(color = NeoBorder, modifier = Modifier.padding(top = 8.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Sort Order
                FilterGroupSection(title = "Urutkan Daftar") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClientSortOption.entries.forEach { option ->
                            SheetSelectablePill(
                                label = option.label,
                                selected = draft.sortOption == option,
                                leadingIcon = if (draft.sortOption == option) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.Sort,
                                onClick = { draft = draft.copy(sortOption = option) },
                            )
                        }
                    }
                }

                // 2. Order & Payment Status
                FilterGroupSection(title = "Status Pesanan & Tagihan") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClientFilterCatalog.orderStatusOptions.forEach { status ->
                            SheetSelectablePill(
                                label = status,
                                selected = draft.orderStatus == status,
                                onClick = { draft = draft.copy(orderStatus = status) },
                            )
                        }
                    }
                }

                // 3. Event Type
                FilterGroupSection(title = "Jenis Acara") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        eventTypeOptions.forEach { ev ->
                            SheetSelectablePill(
                                label = ev,
                                selected = draft.eventType == ev,
                                onClick = { draft = draft.copy(eventType = ev) },
                            )
                        }
                    }
                }

                // 4. Role / Bride Type
                FilterGroupSection(title = "Peran / Jenis Pengantin") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        roleOptions.forEach { role ->
                            SheetSelectablePill(
                                label = role,
                                selected = draft.role == role,
                                onClick = { draft = draft.copy(role = role) },
                            )
                        }
                    }
                }

                // 5. City
                if (cityOptions.size > 1) {
                    FilterGroupSection(title = "Kota / Wilayah") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            cityOptions.forEach { city ->
                                SheetSelectablePill(
                                    label = city,
                                    selected = draft.city == city,
                                    onClick = { draft = draft.copy(city = city) },
                                )
                            }
                        }
                    }
                }

                // 6. Event Month
                if (monthOptions.size > 1) {
                    FilterGroupSection(title = "Periode Bulan Acara") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            monthOptions.forEach { (key, label) ->
                                SheetSelectablePill(
                                    label = label,
                                    selected = draft.eventMonthKey == key,
                                    onClick = { draft = draft.copy(eventMonthKey = key) },
                                )
                            }
                        }
                    }
                }

                // 7. Contact Completeness
                FilterGroupSection(title = "Kelengkapan Kontak") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClientFilterCatalog.contactFilterOptions.forEach { opt ->
                            SheetSelectablePill(
                                label = opt,
                                selected = draft.contactFilter == opt,
                                onClick = { draft = draft.copy(contactFilter = opt) },
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = NeoBorder)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NeoOutlineButton(
                    text = "Reset",
                    leadingIcon = Icons.Rounded.RestartAlt,
                    size = NeoButtonSize.LARGE,
                    fillMaxWidth = true,
                    enabled = draft.activeFilterBadgeCount > 0,
                    testTag = "clients_filter_sheet_reset",
                    modifier = Modifier.weight(0.42f),
                    onClick = {
                        draft = ClientFilterCriteria(searchQuery = draft.searchQuery)
                    },
                )
                NeoPrimaryButton(
                    text = "Terapkan ($previewCount Klien)",
                    leadingIcon = Icons.Rounded.Check,
                    size = NeoButtonSize.LARGE,
                    fillMaxWidth = true,
                    testTag = "clients_filter_sheet_apply",
                    modifier = Modifier.weight(0.58f),
                    onClick = { onApply(draft) },
                )
            }
        }
    }
}

@Composable
private fun FilterGroupSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = NeoHeadingText,
        )
        content()
    }
}

@Composable
private fun SheetSelectablePill(
    label: String,
    selected: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(if (selected) PrimaryBlueGradient else SolidColor(NeoSurface))
            .then(
                if (!selected) Modifier.border(1.dp, NeoInputBorder, shape) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) Color.White else NeoSecondaryText,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else NeoPrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ClientActiveFilterTag(
    label: String,
    onRemove: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onRemove)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = NeoPrimary,
            modifier = Modifier.height(30.dp),
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus filter $label",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}
