package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.data.model.formatIdr
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.NeoDataTableCard
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoEmeraldBorder
import com.example.ui.theme.NeoEmeraldInk
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.viewmodel.UiState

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
) {
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf("Semua") }
    var selectedEventTypeFilter by remember { mutableStateOf("Semua") }
    var selectedOrderStatusFilter by remember { mutableStateOf("Semua") }
    var selectedCityFilter by remember { mutableStateOf("Semua") }
    var isTableView by remember { mutableStateOf(false) }

    val ordersByClientId = remember(orders) { orders.groupBy { it.clientId } }
    val roleOptions = remember(clients) {
        listOf("Semua") + (StudioCatalogConstants.brideTypes + clients.map { it.role.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val eventTypeOptions = remember(clients) {
        listOf("Semua") + (StudioCatalogConstants.eventTypes + clients.map { it.eventType.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val orderStatusOptions = remember {
        listOf("Semua", "Punya Pesanan", "Ada Tagihan", "Belum Ada Pesanan")
    }
    val cityOptions = remember(clients) {
        listOf("Semua") + clients.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val hasActiveFilter = selectedRoleFilter != "Semua" ||
        selectedEventTypeFilter != "Semua" ||
        selectedOrderStatusFilter != "Semua" ||
        selectedCityFilter != "Semua" ||
        searchQuery.isNotBlank()

    val resetAllFilters = {
        selectedRoleFilter = "Semua"
        selectedEventTypeFilter = "Semua"
        selectedOrderStatusFilter = "Semua"
        selectedCityFilter = "Semua"
        searchQuery = ""
    }

    val filteredClients = remember(
        clients,
        ordersByClientId,
        searchQuery,
        selectedRoleFilter,
        selectedEventTypeFilter,
        selectedOrderStatusFilter,
        selectedCityFilter,
    ) {
        val q = searchQuery.trim().lowercase()
        clients.filter { client ->
            val clientOrders = ordersByClientId[client.id].orEmpty()
            val activeOrders = clientOrders.filter { it.status != "Dibatalkan" }
            val remainingSum = activeOrders.sumOf { it.remainingBalance }

            val matchesRole = selectedRoleFilter == "Semua" || client.role.equals(selectedRoleFilter, ignoreCase = true)
            val matchesEventType = selectedEventTypeFilter == "Semua" || client.eventType.equals(selectedEventTypeFilter, ignoreCase = true)
            val matchesCity = selectedCityFilter == "Semua" || client.city.trim().equals(selectedCityFilter, ignoreCase = true)
            val matchesOrderFilter = when (selectedOrderStatusFilter) {
                "Punya Pesanan" -> clientOrders.isNotEmpty()
                "Ada Tagihan" -> remainingSum > 0L
                "Belum Ada Pesanan" -> clientOrders.isEmpty()
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                client.name.lowercase().contains(q) ||
                client.phone.lowercase().contains(q) ||
                client.email.lowercase().contains(q) ||
                client.instagram.lowercase().contains(q) ||
                client.city.lowercase().contains(q) ||
                client.venueAddress.lowercase().contains(q) ||
                client.primaryEventName.lowercase().contains(q)

            matchesRole && matchesEventType && matchesCity && matchesOrderFilter && matchesQuery
        }
    }

    val linkedOrderCount = remember(orders) { orders.count { it.clientId.isNotBlank() } }
    val mask: (Long) -> String = { amt -> if (amountsHidden) "IDR. •••••" else formatIdr(amt) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            NeoTopGreetingHeader(
                badgeText = "${clients.size} Klien",
                greetingTitle = "Daftar Klien",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
                onSearchClick = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                isSearchActive = showSearchBar,
                showVisibilityToggle = false,
            )
        }

        // Compact Summary & Quick Action Strip
        item {
            NeoGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${clients.size} Klien · $linkedOrderCount Pesanan",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Pilih klien untuk otomatis isi data pesanan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = onQuickNewOrder,
                            shape = CircleShape,
                            color = neoSoftButtonColor(),
                            border = neoControlBorder(),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 32.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Order",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Surface(
                            onClick = onAddClientClick,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                                .testTag("clients_quick_add_btn"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Klien",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari nama pengantin, WhatsApp, kota...",
                            style = MaterialTheme.typography.bodyMedium,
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
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clients_search_input"),
                )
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
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NeoDropdownFilterChip(
                            prefixLabel = "Peran",
                            selectedValue = selectedRoleFilter,
                            options = roleOptions,
                            onSelected = { selectedRoleFilter = it },
                            testTag = "clients_filter_role",
                        )
                        NeoDropdownFilterChip(
                            prefixLabel = "Acara",
                            selectedValue = selectedEventTypeFilter,
                            options = eventTypeOptions,
                            onSelected = { selectedEventTypeFilter = it },
                            testTag = "clients_filter_event_type",
                        )
                        NeoDropdownFilterChip(
                            prefixLabel = "Pesanan",
                            selectedValue = selectedOrderStatusFilter,
                            options = orderStatusOptions,
                            onSelected = { selectedOrderStatusFilter = it },
                            testTag = "clients_filter_order_status",
                        )
                        if (cityOptions.size > 1) {
                            NeoDropdownFilterChip(
                                prefixLabel = "Kota",
                                selectedValue = selectedCityFilter,
                                options = cityOptions,
                                onSelected = { selectedCityFilter = it },
                                testTag = "clients_filter_city",
                            )
                        }
                        if (hasActiveFilter) {
                            NeoResetFilterChip(
                                onClick = resetAllFilters,
                                testTag = "clients_filter_reset",
                            )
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
                                text = "${filteredClients.size} dari ${clients.size} klien",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
                                        if (total > 0L) NeoEmerald else null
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
                                        if (rem > 0L) NeoAmber else null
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
                    } else {
                        NeoGroupedCard {
                            filteredClients.forEachIndexed { idx, client ->
                                val linkedCount = ordersByClientId[client.id].orEmpty().size
                                NeoListRowItem(
                                    icon = Icons.Rounded.Person,
                                    iconTint = Color.White,
                                    iconBg = NeoViolet,
                                    title = client.name,
                                    badgeText = client.role.takeIf { it.isNotBlank() },
                                    subtitle = listOf(client.phone, client.city.ifBlank { client.eventType })
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    trailingAmount = if (linkedCount > 0) "$linkedCount pesanan" else client.eventType,
                                    onClick = { onOpenClientDetail(client) },
                                    testTag = "client_row_${idx}",
                                )
                                if (idx < filteredClients.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = neoDividerColor(),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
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

    val totalValue = remember(linkedOrders) {
        linkedOrders.filter { it.status != "Dibatalkan" }.sumOf { it.totalAfterPromo }
    }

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
                                Surface(
                                    shape = CircleShape,
                                    color = NeoIndigoBg,
                                    border = BorderStroke(1.dp, NeoIndigoBorder),
                                ) {
                                    Text(
                                        text = "${linkedOrders.size} Pesanan",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeoIndigo,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = NeoEmeraldBg,
                                    border = BorderStroke(1.dp, NeoEmeraldBorder),
                                ) {
                                    Text(
                                        text = formatIdr(totalValue),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeoEmeraldInk,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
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
                        ClientInfoPair("Jenis & Tanggal Acara", "${client.eventType} · ${client.eventDate.ifBlank { "-" }}")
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
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Klien?") },
            text = { Text("Profil ${client.name} akan dihapus dari daftar klien.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClient(client)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            },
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
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Button(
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
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_client_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Klien" else "Simpan Klien Baru",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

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
