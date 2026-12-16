package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.data.model.formatIdr
import com.example.data.model.formatIndonesianDate
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.NeoBadgeVariant
import com.example.ui.components.NeoButtonSize
import com.example.ui.components.NeoConfirmDialog
import com.example.ui.components.NeoDataTableCard
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoPrimaryButton
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSolidBadge
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.components.ScrollToTopPillButton
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDanger
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoInputBorder
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.PrimaryBlueGradient
import com.example.ui.theme.neoDividerColor
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun ClientsListScreen(
    clientsState: UiState<List<StudioClient>>,
    orders: List<StudioOrder>,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddClientClick: () -> Unit,
    onOpenClientDetail: (StudioClient) -> Unit,
    onQuickNewOrder: () -> Unit,
    onCreateOrderForClient: (StudioClient) -> Unit = { onQuickNewOrder() },
) {
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    var showSearchBar by remember { mutableStateOf(true) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var filterCriteria by remember { mutableStateOf(ClientFilterCriteria()) }
    var isTableView by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollTop by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    val ordersByClientId = remember(orders) { orders.groupBy { it.clientId } }
    val allClientMetrics = remember(clients, ordersByClientId) {
        buildClientMetrics(clients, ordersByClientId)
    }

    val roleOptions = remember(clients) {
        listOf("Semua") + (StudioCatalogConstants.brideTypes + clients.map { it.role.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val eventTypeOptions = remember(clients, orders) {
        listOf("Semua") + (
            StudioCatalogConstants.eventTypes +
                clients.map { it.eventType.trim() } +
                orders.map { it.eventType.trim() }
            ).filter { it.isNotBlank() }.distinct()
    }
    val cityOptions = remember(clients, orders) {
        val cities = (clients.map { it.city.trim() } + orders.map { it.city.trim() })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        val hasBlankCity = clients.any { it.city.isBlank() }
        buildList {
            add("Semua")
            addAll(cities)
            if (hasBlankCity && cities.isNotEmpty()) add("Tanpa Kota")
        }
    }
    val monthOptions = remember(allClientMetrics) {
        val pairs = allClientMetrics
            .flatMap { it.parsedDates }
            .distinctBy { it.monthYearKey }
            .sortedBy { it.monthYearKey }
            .map { it.monthYearKey to it.monthYearLabel() }
        val hasUndated = allClientMetrics.any { it.parsedDates.isEmpty() }
        buildList {
            add("Semua" to "Semua")
            addAll(pairs)
            if (hasUndated && pairs.isNotEmpty()) add("Tanpa Tanggal" to "Tanpa Tanggal")
        }
    }
    val monthLabelByKey = remember(monthOptions) { monthOptions.toMap() }

    val unpaidCount = remember(allClientMetrics) { allClientMetrics.count { it.remainingSum > 0L } }
    val paidCount = remember(allClientMetrics) { allClientMetrics.count { it.activeOrders.isNotEmpty() && it.remainingSum == 0L } }
    val withOrderCount = remember(allClientMetrics) { allClientMetrics.count { it.linkedOrders.isNotEmpty() } }
    val noOrderCount = remember(allClientMetrics) { allClientMetrics.count { it.linkedOrders.isEmpty() } }
    val upcomingCount = remember(allClientMetrics) { allClientMetrics.count { it.upcomingEventDaysLeft != null } }

    val totalPortfolioValue = remember(allClientMetrics) { allClientMetrics.sumOf { it.totalValue } }
    val totalPortfolioRemaining = remember(allClientMetrics) { allClientMetrics.sumOf { it.remainingSum } }
    val totalPortfolioCollected = remember(allClientMetrics) { allClientMetrics.sumOf { it.collectedSum } }

    val hasActiveFilter = filterCriteria.hasAnyFilterOrSearch
    val activeFilterCount = filterCriteria.activeFilterBadgeCount

    val resetAllFilters = {
        filterCriteria = ClientFilterCriteria()
    }

    val filteredMetrics = remember(allClientMetrics, filterCriteria) {
        filterAndSortClientMetrics(allClientMetrics, filterCriteria)
    }
    val filteredClients = remember(filteredMetrics) {
        filteredMetrics.map { it.client }
    }
    val filteredTotalValue = remember(filteredMetrics) {
        filteredMetrics.sumOf { it.totalValue }
    }
    val filteredTotalRemaining = remember(filteredMetrics) {
        filteredMetrics.sumOf { it.remainingSum }
    }

    val linkedOrderCount = remember(orders) { orders.count { it.clientId.isNotBlank() } }
    val mask: (Long) -> String = { amt -> if (amountsHidden) "IDR. •••••" else formatIdr(amt) }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "clients_header") {
            NeoTopGreetingHeader(
                badgeText = "${clients.size} Klien",
                greetingTitle = "Daftar Klien",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
                onSearchClick = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar && filterCriteria.searchQuery.isNotEmpty()) {
                        filterCriteria = filterCriteria.copy(searchQuery = "")
                    }
                },
                isSearchActive = showSearchBar,
                showVisibilityToggle = true,
            )
        }

        // Bold Gradient Client Portfolio Hero Card
        item(key = "clients_hero") {
            ClientPortfolioHeroCard(
                totalClients = clients.size,
                linkedOrderCount = linkedOrderCount,
                totalPortfolioValue = totalPortfolioValue,
                totalCollected = totalPortfolioCollected,
                totalRemaining = totalPortfolioRemaining,
                amountsHidden = amountsHidden,
                mask = mask,
                listState = listState,
                onAddClientClick = onAddClientClick,
                onQuickNewOrder = onQuickNewOrder,
            )
        }

        // Interactive 3-Card Insights Shortcut Strip
        if (clientsState is UiState.Success && clients.isNotEmpty()) {
            item(key = "clients_insights") {
                ClientQuickInsightsRow(
                    unpaidCount = unpaidCount,
                    paidCount = paidCount,
                    upcomingCount = upcomingCount,
                    isUnpaidActive = filterCriteria.orderStatus == "Ada Tagihan",
                    isPaidActive = filterCriteria.orderStatus == "Lunas",
                    isUpcomingActive = filterCriteria.sortOption == ClientSortOption.UPCOMING_EVENT,
                    onToggleUnpaid = {
                        val next = if (filterCriteria.orderStatus == "Ada Tagihan") "Semua" else "Ada Tagihan"
                        filterCriteria = filterCriteria.copy(orderStatus = next)
                    },
                    onTogglePaid = {
                        val next = if (filterCriteria.orderStatus == "Lunas") "Semua" else "Lunas"
                        filterCriteria = filterCriteria.copy(orderStatus = next)
                    },
                    onToggleUpcoming = {
                        val nextSort = if (filterCriteria.sortOption == ClientSortOption.UPCOMING_EVENT) {
                            ClientSortOption.NEWEST
                        } else {
                            ClientSortOption.UPCOMING_EVENT
                        }
                        filterCriteria = filterCriteria.copy(sortOption = nextSort)
                    },
                )
            }
        }

        item {
            AnimatedVisibility(visible = showSearchBar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = filterCriteria.searchQuery,
                        onValueChange = { filterCriteria = filterCriteria.copy(searchQuery = it) },
                        placeholder = {
                            Text(
                                text = "Cari nama, WA, IG, kota, kode order...",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        trailingIcon = {
                            if (filterCriteria.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { filterCriteria = filterCriteria.copy(searchQuery = "") },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus pencarian",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NeoSurface,
                            unfocusedContainerColor = NeoSurface,
                            focusedBorderColor = NeoPrimary,
                            unfocusedBorderColor = NeoInputBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clients_search_input"),
                    )

                    val hasBadge = activeFilterCount > 0
                    val filterBtnShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                            .clip(filterBtnShape)
                            .background(if (hasBadge) PrimaryBlueGradient else SolidColor(NeoSurface))
                            .clickable { showFilterSheet = true }
                            .testTag("clients_open_filter_sheet_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = filterBtnShape,
                            color = Color.Transparent,
                            border = if (hasBadge) null else BorderStroke(1.dp, NeoPrimary),
                            modifier = Modifier.height(52.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Buka semua filter dan urutkan",
                                    tint = if (hasBadge) Color.White else NeoPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Filter",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (hasBadge) Color.White else NeoPrimary,
                                )
                                if (hasBadge) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "$activeFilterCount",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = NeoPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        when (clientsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    NeoGroupedCard {
                        Text(
                            text = clientsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            is UiState.Success -> {
                // Quick Status Segment Pills with Live Counts
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf(
                                Triple("Semua", clients.size, "semua"),
                                Triple("Ada Tagihan", unpaidCount, "ada_tagihan"),
                                Triple("Lunas", paidCount, "lunas"),
                                Triple("Punya Pesanan", withOrderCount, "punya_pesanan"),
                                Triple("Belum Ada Pesanan", noOrderCount, "belum_ada_pesanan"),
                            ).forEach { (statusKey, count, tagSuffix) ->
                                NeoFilterChip(
                                    label = "$statusKey ($count)",
                                    selected = filterCriteria.orderStatus == statusKey,
                                    onClick = {
                                        val next = if (filterCriteria.orderStatus == statusKey && statusKey != "Semua") {
                                            "Semua"
                                        } else {
                                            statusKey
                                        }
                                        filterCriteria = filterCriteria.copy(orderStatus = next)
                                    },
                                    testTag = "clients_status_pill_$tagSuffix",
                                )
                            }
                        }

                        // Facet Dropdown Chips + Sort + Reset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeoDropdownFilterChip(
                                prefixLabel = "Urutkan",
                                selectedValue = filterCriteria.sortOption.label,
                                options = ClientSortOption.entries.map { it.label },
                                defaultValue = ClientSortOption.NEWEST.label,
                                onSelected = { chosenLabel ->
                                    val picked = ClientSortOption.entries.firstOrNull { it.label == chosenLabel }
                                        ?: ClientSortOption.NEWEST
                                    filterCriteria = filterCriteria.copy(sortOption = picked)
                                },
                                testTag = "clients_filter_sort",
                            )
                            NeoDropdownFilterChip(
                                prefixLabel = "Acara",
                                selectedValue = filterCriteria.eventType,
                                options = eventTypeOptions,
                                onSelected = { filterCriteria = filterCriteria.copy(eventType = it) },
                                testTag = "clients_filter_event_type",
                            )
                            NeoDropdownFilterChip(
                                prefixLabel = "Peran",
                                selectedValue = filterCriteria.role,
                                options = roleOptions,
                                onSelected = { filterCriteria = filterCriteria.copy(role = it) },
                                testTag = "clients_filter_role",
                            )
                            if (cityOptions.size > 1) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Kota",
                                    selectedValue = filterCriteria.city,
                                    options = cityOptions,
                                    onSelected = { filterCriteria = filterCriteria.copy(city = it) },
                                    testTag = "clients_filter_city",
                                )
                            }
                            if (monthOptions.size > 1) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Bulan",
                                    selectedValue = filterCriteria.eventMonthKey,
                                    options = monthOptions.map { it.first },
                                    optionLabel = { key -> monthLabelByKey[key] ?: key },
                                    onSelected = { filterCriteria = filterCriteria.copy(eventMonthKey = it) },
                                    testTag = "clients_filter_month",
                                )
                            }
                            NeoDropdownFilterChip(
                                prefixLabel = "Kontak",
                                selectedValue = filterCriteria.contactFilter,
                                options = ClientFilterCatalog.contactFilterOptions,
                                onSelected = { filterCriteria = filterCriteria.copy(contactFilter = it) },
                                testTag = "clients_filter_contact",
                            )
                            NeoDropdownFilterChip(
                                prefixLabel = "Pesanan",
                                selectedValue = filterCriteria.orderStatus,
                                options = ClientFilterCatalog.orderStatusOptions,
                                onSelected = { filterCriteria = filterCriteria.copy(orderStatus = it) },
                                testTag = "clients_filter_order_status",
                            )
                            if (hasActiveFilter) {
                                NeoResetFilterChip(
                                    onClick = resetAllFilters,
                                    testTag = "clients_filter_reset",
                                )
                            }
                        }

                        // Active Filter Removable Tags
                        if (activeFilterCount > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (filterCriteria.sortOption != ClientSortOption.NEWEST) {
                                    ClientActiveFilterTag(
                                        label = "Urut: ${filterCriteria.sortOption.label}",
                                        onRemove = { filterCriteria = filterCriteria.copy(sortOption = ClientSortOption.NEWEST) },
                                        testTag = "active_filter_sort",
                                    )
                                }
                                if (filterCriteria.orderStatus != "Semua") {
                                    ClientActiveFilterTag(
                                        label = filterCriteria.orderStatus,
                                        onRemove = { filterCriteria = filterCriteria.copy(orderStatus = "Semua") },
                                        testTag = "active_filter_order_status",
                                    )
                                }
                                if (filterCriteria.eventType != "Semua") {
                                    ClientActiveFilterTag(
                                        label = "Acara: ${filterCriteria.eventType}",
                                        onRemove = { filterCriteria = filterCriteria.copy(eventType = "Semua") },
                                        testTag = "active_filter_event_type",
                                    )
                                }
                                if (filterCriteria.role != "Semua") {
                                    ClientActiveFilterTag(
                                        label = "Peran: ${filterCriteria.role}",
                                        onRemove = { filterCriteria = filterCriteria.copy(role = "Semua") },
                                        testTag = "active_filter_role",
                                    )
                                }
                                if (filterCriteria.city != "Semua") {
                                    ClientActiveFilterTag(
                                        label = "Kota: ${filterCriteria.city}",
                                        onRemove = { filterCriteria = filterCriteria.copy(city = "Semua") },
                                        testTag = "active_filter_city",
                                    )
                                }
                                if (filterCriteria.eventMonthKey != "Semua") {
                                    val mLabel = monthLabelByKey[filterCriteria.eventMonthKey] ?: filterCriteria.eventMonthKey
                                    ClientActiveFilterTag(
                                        label = "Bulan: $mLabel",
                                        onRemove = { filterCriteria = filterCriteria.copy(eventMonthKey = "Semua") },
                                        testTag = "active_filter_month",
                                    )
                                }
                                if (filterCriteria.contactFilter != "Semua") {
                                    ClientActiveFilterTag(
                                        label = filterCriteria.contactFilter,
                                        onRemove = { filterCriteria = filterCriteria.copy(contactFilter = "Semua") },
                                        testTag = "active_filter_contact",
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Profil & Kontak Klien",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = buildString {
                                    append("${filteredClients.size} dari ${clients.size} klien")
                                    if (filteredTotalValue > 0L) {
                                        append(" · Nilai ${mask(filteredTotalValue)}")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (filteredTotalRemaining > 0L) {
                                Text(
                                    text = "Sisa tagihan segmen ini: ${mask(filteredTotalRemaining)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NeoWarningDark,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        NeoViewModeToggle(
                            isTableView = isTableView,
                            onToggle = { isTableView = it },
                            testTagPrefix = "clients",
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (filteredClients.isEmpty()) {
                        NeoEmptyStateCard(
                            icon = Icons.Outlined.People,
                            title = if (clients.isEmpty()) "Belum ada data klien" else "Klien tidak ditemukan",
                            message = if (clients.isEmpty()) {
                                "Simpan profil kontak dan alamat utama klien agar mudah terhubung dengan banyak pesanan."
                            } else {
                                "Coba ubah filter atau kata kunci pencarian untuk melihat data klien."
                            },
                            actionLabel = if (clients.isEmpty()) "Tambah Klien Baru" else "Reset Filter",
                            onAction = {
                                if (clients.isEmpty()) onAddClientClick() else resetAllFilters()
                            },
                            testTag = "empty_add_client_button",
                        )
                    } else if (isTableView) {
                        val columns = remember(ordersByClientId, amountsHidden) {
                            listOf(
                                NeoTableColumn<StudioClient>(
                                    header = "Nama Klien",
                                    width = 148.dp,
                                    isBold = true,
                                    value = { it.name },
                                ),
                                NeoTableColumn(
                                    header = "Telepon / WA",
                                    width = 132.dp,
                                    isMono = true,
                                    value = { it.phone },
                                ),
                                NeoTableColumn(
                                    header = "Peran",
                                    width = 128.dp,
                                    value = { it.role },
                                ),
                                NeoTableColumn(
                                    header = "Acara Utama",
                                    width = 172.dp,
                                    value = { it.primaryEventName },
                                ),
                                NeoTableColumn(
                                    header = "Jenis Acara",
                                    width = 120.dp,
                                    value = { it.eventType },
                                ),
                                NeoTableColumn(
                                    header = "Tgl Acara",
                                    width = 112.dp,
                                    isMono = true,
                                    value = { it.eventDate },
                                ),
                                NeoTableColumn(
                                    header = "Kota",
                                    width = 118.dp,
                                    value = { it.city },
                                ),
                                NeoTableColumn(
                                    header = "Email",
                                    width = 165.dp,
                                    value = { it.email },
                                ),
                                NeoTableColumn(
                                    header = "Instagram",
                                    width = 125.dp,
                                    value = { it.instagram },
                                ),
                                NeoTableColumn(
                                    header = "Alamat Venue",
                                    width = 190.dp,
                                    value = { it.venueAddress },
                                ),
                                NeoTableColumn(
                                    header = "Alamat Rumah",
                                    width = 190.dp,
                                    value = { it.homeAddress },
                                ),
                                NeoTableColumn(
                                    header = "Jml Order",
                                    width = 86.dp,
                                    alignEnd = true,
                                    isMono = true,
                                    value = { "${ordersByClientId[it.id].orEmpty().size}" },
                                ),
                                NeoTableColumn(
                                    header = "Total Nilai",
                                    width = 136.dp,
                                    alignEnd = true,
                                    isMono = true,
                                    isBold = true,
                                    accentColor = { c ->
                                        val total = ordersByClientId[c.id].orEmpty()
                                            .filter { o -> o.status != "Dibatalkan" }
                                            .sumOf { o -> o.totalAfterPromo }
                                        if (total > 0L) NeoSuccessDark else null
                                    },
                                    value = { c ->
                                        val total = ordersByClientId[c.id].orEmpty()
                                            .filter { o -> o.status != "Dibatalkan" }
                                            .sumOf { o -> o.totalAfterPromo }
                                        mask(total)
                                    },
                                ),
                                NeoTableColumn(
                                    header = "Sisa Tagihan",
                                    width = 136.dp,
                                    alignEnd = true,
                                    isMono = true,
                                    accentColor = { c ->
                                        val rem = ordersByClientId[c.id].orEmpty()
                                            .filter { o -> o.status != "Dibatalkan" }
                                            .sumOf { o -> o.remainingBalance }
                                        if (rem > 0L) NeoWarningDark else null
                                    },
                                    value = { c ->
                                        val rem = ordersByClientId[c.id].orEmpty()
                                            .filter { o -> o.status != "Dibatalkan" }
                                            .sumOf { o -> o.remainingBalance }
                                        mask(rem)
                                    },
                                ),
                                NeoTableColumn(
                                    header = "Catatan",
                                    width = 200.dp,
                                    value = { it.notes },
                                ),
                            )
                        }
                        NeoDataTableCard(
                            items = filteredClients,
                            columns = columns,
                            onRowClick = onOpenClientDetail,
                            testTagPrefix = "clients",
                            tableTitle = "Tabel Data Klien Lengkap",
                        )
                    }
                }

                if (!isTableView && filteredMetrics.isNotEmpty()) {
                    itemsIndexed(
                        items = filteredMetrics,
                        key = { _, entry -> entry.client.id.ifBlank { entry.client.name } },
                    ) { idx, entry ->
                        ClientRichCard(
                            entry = entry,
                            index = idx,
                            mask = mask,
                            onOpenDetail = { onOpenClientDetail(entry.client) },
                            onCreateOrder = { onCreateOrderForClient(entry.client) },
                        )
                    }
                }

                item(key = "clients_add_bottom_btn") {
                    NeoFullWidthSoftButton(
                        text = "Tambah Klien Baru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddClientClick,
                        testTag = "add_client_button",
                    )
                }
            }
        }
    }

    ScrollToTopPillButton(
        visible = showScrollTop,
        onClick = {
            coroutineScope.launch { listState.animateScrollToItem(0) }
        },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 16.dp),
    )
    }

    if (showFilterSheet) {
        ClientsFilterBottomSheet(
            initialCriteria = filterCriteria,
            allMetrics = allClientMetrics,
            roleOptions = roleOptions,
            eventTypeOptions = eventTypeOptions,
            cityOptions = cityOptions,
            monthOptions = monthOptions,
            onApply = { updated ->
                filterCriteria = updated
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false },
        )
    }
}

@Composable
fun ClientDetailScreen(
    client: StudioClient,
    linkedOrders: List<StudioOrder>,
    onBack: () -> Unit,
    onCreateOrderForClient: (StudioClient) -> Unit,
    onEditClient: (StudioClient) -> Unit,
    onDeleteClient: (StudioClient) -> Unit,
    onOpenOrder: (StudioOrder) -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val activeOrders = remember(linkedOrders) { linkedOrders.filter { it.status != "Dibatalkan" } }
    val totalValue = remember(activeOrders) { activeOrders.sumOf { it.totalAfterPromo } }
    val remainingValue = remember(activeOrders) { activeOrders.sumOf { it.remainingBalance } }
    val collectedValue = (totalValue - remainingValue).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
        ) {
            NeoSubScreenTopBar(
                title = client.name,
                subtitle = client.role.ifBlank { client.eventType },
                onBack = onBack,
                trailingActionIcon = Icons.Outlined.Edit,
                trailingActionContentDescription = "Edit klien",
                onTrailingAction = { onEditClient(client) },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = client.primaryEventName.ifBlank { client.name },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = listOf(client.phone, client.email, client.instagram)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (linkedOrders.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NeoSolidBadge(
                                    text = "${linkedOrders.size} Pesanan",
                                    variant = NeoBadgeVariant.ACTIVE,
                                )
                                NeoSolidBadge(
                                    text = formatIdr(totalValue),
                                    variant = NeoBadgeVariant.SUCCESS,
                                )
                                if (remainingValue > 0L) {
                                    NeoSolidBadge(
                                        text = "Sisa ${formatIdr(remainingValue)}",
                                        variant = NeoBadgeVariant.PENDING,
                                    )
                                }
                            }
                            if (totalValue > 0L) {
                                val paidRatio = (collectedValue.toFloat() / totalValue.toFloat()).coerceIn(0f, 1f)
                                Surface(
                                    color = NeoSecondaryBackground,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, NeoBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Terbayar ${formatIdr(collectedValue)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = NeoSuccessDark,
                                            )
                                            Text(
                                                text = if (remainingValue > 0L) "Sisa ${formatIdr(remainingValue)}" else "Lunas 100%",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (remainingValue > 0L) NeoWarningDark else NeoSuccessDark,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { paidRatio },
                                            color = if (remainingValue == 0L) NeoSuccessDark else NeoPrimary,
                                            trackColor = NeoBorder,
                                            strokeCap = StrokeCap.Round,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape),
                                        )
                                    }
                                }
                            }
                        }
                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Buat Pesanan",
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    isPrimaryDark = true,
                                    testTag = "client_create_order_action",
                                    onClick = { onCreateOrderForClient(client) },
                                ),
                                NeoQuickAction(
                                    label = "WhatsApp",
                                    icon = Icons.Outlined.Chat,
                                    accentColor = NeoEmerald,
                                    testTag = "client_whatsapp_action",
                                    onClick = {
                                        val wa = normalizeWhatsappNumber(client.phone)
                                        if (wa.isNotBlank()) {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa"))
                                                )
                                            }
                                        }
                                    },
                                ),
                                NeoQuickAction(
                                    label = "Hapus",
                                    icon = Icons.Outlined.DeleteOutline,
                                    accentColor = NeoRed,
                                    testTag = "client_delete_action",
                                    onClick = { showDeleteDialog = true },
                                ),
                            ),
                        )
                    }
                }

                NeoSectionHeader(title = "Detail Alamat & Acara")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClientInfoPair("Jenis Pengantin / Peran", client.role)
                        val formattedDate = if (client.eventDate.isBlank()) "-" else formatIndonesianDate(client.eventDate)
                        ClientInfoPair("Jenis & Tanggal Acara", "${client.eventType} · $formattedDate")
                        ClientInfoPair("Kota / Wilayah", client.city)
                        ClientInfoPair("Alamat Venue / Lokasi Acara", client.venueAddress)
                        ClientInfoPair("Alamat Rumah (Pengiriman Album/Cetak)", client.homeAddress)
                        ClientInfoPair("Catatan Klien", client.notes)
                    }
                }

                NeoSectionHeader(
                    title = "Pesanan Terhubung",
                    trailingText = "${linkedOrders.size} pesanan",
                )
                if (linkedOrders.isEmpty()) {
                    NeoGroupedCard {
                        Text(
                            text = "Belum ada pesanan yang terhubung ke klien ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                } else {
                    NeoGroupedCard {
                        linkedOrders.forEachIndexed { idx, order ->
                            NeoListRowItem(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                iconTint = Color.White,
                                iconBg = NeoBlue,
                                title = order.eventName,
                                subtitle = "${order.orderNumber} · ${order.orderDate}",
                                trailingAmount = formatIdr(order.totalAfterPromo),
                                statusBadge = order.status,
                                onClick = { onOpenOrder(order) },
                                testTag = "client_linked_order_${order.orderNumber}",
                            )
                            if (idx < linkedOrders.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = neoDividerColor(),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showDeleteDialog) {
        NeoConfirmDialog(
            title = "Hapus Klien?",
            message = "Profil ${client.name} akan dihapus dari daftar klien.",
            confirmLabel = "Hapus",
            isDanger = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteClient(client)
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
fun ClientFormScreen(
    initialClient: StudioClient? = null,
    isSaving: Boolean,
    onSave: (StudioClient) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialClient != null && initialClient.id.isNotBlank()

    var name by remember(initialClient) { mutableStateOf(initialClient?.name ?: "") }
    var phone by remember(initialClient) { mutableStateOf(initialClient?.phone ?: "") }
    var email by remember(initialClient) { mutableStateOf(initialClient?.email ?: "") }
    var instagram by remember(initialClient) { mutableStateOf(initialClient?.instagram ?: "") }
    var role by remember(initialClient) { mutableStateOf(initialClient?.role ?: "") }
    var primaryEventName by remember(initialClient) { mutableStateOf(initialClient?.primaryEventName ?: "") }
    var eventType by remember(initialClient) { mutableStateOf(initialClient?.eventType?.ifBlank { "Wedding" } ?: "Wedding") }
    var eventDate by remember(initialClient) { mutableStateOf(initialClient?.eventDate ?: "") }
    var city by remember(initialClient) { mutableStateOf(initialClient?.city ?: "") }
    var venueAddress by remember(initialClient) { mutableStateOf(initialClient?.venueAddress ?: "") }
    var homeAddress by remember(initialClient) { mutableStateOf(initialClient?.homeAddress ?: "") }
    var notes by remember(initialClient) { mutableStateOf(initialClient?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
        ) {
            NeoSubScreenTopBar(
                title = if (isEditing) "Edit Klien" else "Tambah Klien Baru",
                subtitle = "Profil & Kontak Klien",
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Simpan profil kontak dan alamat utama klien agar mudah terhubung dengan banyak pesanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                NeoSectionHeader(title = "Profil & Kontak Klien")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NeoFormTextField(
                            label = "Nama Klien / Pengantin *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Masukkan nama klien / pengantin",
                            testTag = "client_name_input",
                        )

                        NeoFormTextField(
                            label = "WhatsApp / Telepon *",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "08123456789",
                            keyboardType = KeyboardType.Phone,
                            testTag = "client_phone_input",
                        )

                        NeoFormTextField(
                            label = "Email",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "email@example.com",
                            keyboardType = KeyboardType.Email,
                            testTag = "client_email_input",
                        )

                        NeoFormTextField(
                            label = "Instagram",
                            value = instagram,
                            onValueChange = { instagram = it },
                            placeholder = "@username",
                            testTag = "client_instagram_input",
                        )

                        NeoFormTextField(
                            label = "Jenis Pengantin / Peran",
                            value = role,
                            onValueChange = { role = it },
                            placeholder = "Contoh: Pengantin Wanita / Keluarga",
                            testTag = "client_role_input",
                        )

                        NeoFormTextField(
                            label = "Nama Acara Utama",
                            value = primaryEventName,
                            onValueChange = { primaryEventName = it },
                            placeholder = "Contoh: Akad & Resepsi Aisyah & Dimas",
                            testTag = "client_event_name_input",
                        )

                        NeoDropdownField(
                            label = "Jenis Acara",
                            selectedValue = eventType,
                            options = StudioCatalogConstants.eventTypes,
                            onSelected = { eventType = it },
                            testTag = "client_event_type_dropdown",
                        )

                        NeoDateField(
                            label = "Tanggal Acara",
                            value = eventDate,
                            onValueChange = { eventDate = it },
                            allowClear = true,
                            testTag = "client_event_date_input",
                        )

                        NeoFormTextField(
                            label = "Kota / Wilayah",
                            value = city,
                            onValueChange = { city = it },
                            placeholder = "Contoh: Jakarta",
                            testTag = "client_city_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Venue / Lokasi Acara",
                            value = venueAddress,
                            onValueChange = { venueAddress = it },
                            placeholder = "Gedung / lokasi acara",
                            singleLine = false,
                            minLines = 2,
                            testTag = "client_venue_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Rumah (Pengiriman Album/Cetak)",
                            value = homeAddress,
                            onValueChange = { homeAddress = it },
                            placeholder = "Alamat pengiriman album dan cetakan",
                            singleLine = false,
                            minLines = 2,
                            testTag = "client_home_input",
                        )

                        NeoFormTextField(
                            label = "Catatan Klien",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Catatan preferensi konsep, warna, atau jadwal",
                            singleLine = false,
                            minLines = 3,
                            testTag = "client_notes_input",
                        )
                    }
                }

                if (validationError != null) {
                    Surface(
                        color = NeoDanger,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                NeoPrimaryButton(
                    text = if (isEditing) "Simpan Perubahan Klien" else "Simpan Klien Baru",
                    size = NeoButtonSize.LARGE,
                    enabled = !isSaving,
                    isLoading = isSaving,
                    fillMaxWidth = true,
                    testTag = "save_client_button",
                    onClick = {
                        validationError = when {
                            name.isBlank() -> "Nama Klien / Pengantin wajib diisi."
                            phone.isBlank() -> "WhatsApp / Telepon wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            onSave(
                                StudioClient(
                                    id = initialClient?.id ?: "",
                                    name = name,
                                    phone = phone,
                                    email = email,
                                    instagram = instagram,
                                    role = role,
                                    primaryEventName = primaryEventName,
                                    eventType = eventType,
                                    eventDate = eventDate,
                                    city = city,
                                    venueAddress = venueAddress,
                                    homeAddress = homeAddress,
                                    notes = notes,
                                    createdAt = initialClient?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialClient?.updatedAt ?: System.currentTimeMillis(),
                                )
                            )
                        }
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ClientInfoPair(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
