package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPocket
import com.example.data.model.StudioTeamMember
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.todayFormattedDate
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoPhotoPickerField
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoShowcaseCard
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.NeoVisibilityToggleButton
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoAmberBg
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoRedBg
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoSemanticBg
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.viewmodel.UiState

@Composable
fun OrdersDashboardScreen(
    ownerDisplayName: String,
    ordersState: UiState<List<StudioOrder>>,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddOrderClick: () -> Unit,
    onOpenOrderDetail: (StudioOrder) -> Unit,
    onNavigateToPackages: () -> Unit,
    onOpenFinance: () -> Unit = {},
) {
    var selectedStatusFilter by remember { mutableStateOf("Semua") }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val filteredOrders = remember(orders, selectedStatusFilter, searchQuery) {
        orders.filter { order ->
            val matchesStatus = selectedStatusFilter == "Semua" || order.status == selectedStatusFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                order.orderNumber.lowercase().contains(q) ||
                order.brideName.lowercase().contains(q) ||
                order.eventName.lowercase().contains(q) ||
                order.city.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    val totalRevenue = remember(orders) {
        orders.filter { it.status != "Dibatalkan" }.sumOf { it.totalAfterPromo }
    }
    val totalCollected = remember(orders) {
        orders.filter { it.status != "Dibatalkan" }.sumOf { it.settlementReceived }
    }
    val totalDpTarget = remember(orders) {
        orders.filter { it.status != "Dibatalkan" }.sumOf { it.dp50Percent }
    }
    val totalRemaining = remember(orders) {
        orders.filter { it.status != "Dibatalkan" }.sumOf { it.remainingBalance }
    }

    val mask: (Long) -> String = { amount ->
        if (amountsHidden) "IDR. •••••••" else formatIdr(amount)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            NeoTopGreetingHeader(
                badgeText = "${orders.size} Pesanan",
                greetingTitle = "Halo, $ownerDisplayName",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
                onSearchClick = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                isSearchActive = showSearchBar,
            )
        }

        item {
            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari ID pesanan, pengantin, acara, kota...",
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
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("orders_search_input"),
                )
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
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
                            text = ordersState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }

            is UiState.Success -> {
                // Section 1: Data pesanan (Neo Screenshot 1 clean header + borderless white card)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Data pesanan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box {
                                NeoFilterChip(
                                    label = selectedStatusFilter,
                                    selected = selectedStatusFilter != "Semua",
                                    showDropdownArrow = true,
                                    onClick = { filterMenuExpanded = true },
                                    testTag = "orders_status_filter_chip",
                                )
                                DropdownMenu(
                                    expanded = filterMenuExpanded,
                                    onDismissRequest = { filterMenuExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    (listOf("Semua") + StudioCatalogConstants.orderStatuses).forEach { statusOption ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = statusOption,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                )
                                            },
                                            onClick = {
                                                selectedStatusFilter = statusOption
                                                filterMenuExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = mask(totalRevenue),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredOrders.isEmpty()) {
                        NeoEmptyStateCard(
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            title = if (orders.isEmpty()) "Belum ada pesanan studio" else "Pesanan tidak ditemukan",
                            message = if (orders.isEmpty()) {
                                "Buat pesanan baru untuk mencatat item paket, data pengantin, bukti DP, dan perhitungan pelunasan otomatis."
                            } else {
                                "Coba ubah filter status atau kata kunci pencarian."
                            },
                            actionLabel = if (orders.isEmpty()) "Buat Pesanan Baru" else "Tampilkan Semua Pesanan",
                            onAction = {
                                if (orders.isEmpty()) {
                                    onAddOrderClick()
                                } else {
                                    selectedStatusFilter = "Semua"
                                    searchQuery = ""
                                }
                            },
                            testTag = "empty_add_order_button",
                        )
                    } else {
                        NeoGroupedCard {
                            filteredOrders.forEachIndexed { idx, order ->
                                val (orderBg, orderTint) = when (order.status) {
                                    "Lunas", "Selesai" -> NeoEmerald to Color.White
                                    "DP Terbayar" -> NeoViolet to Color.White
                                    "Dibatalkan" -> NeoRed to Color.White
                                    else -> NeoAmber to Color.White
                                }
                                NeoListRowItem(
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    iconTint = orderTint,
                                    iconBg = orderBg,
                                    title = order.eventName.ifBlank { order.brideName },
                                    maskedCode = order.orderNumber.takeLast(4),
                                    subtitle = "${order.brideName} · ${order.orderDate}",
                                    trailingAmount = mask(order.totalAfterPromo),
                                    statusBadge = order.status,
                                    onClick = { onOpenOrderDetail(order) },
                                    testTag = "order_row_${order.orderNumber}",
                                )
                                if (idx < filteredOrders.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 2: Arus Pembayaran (Screenshot 1 "Cash" grouped card)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Arus Pembayaran",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenFinance)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("orders_open_finance_link"),
                        ) {
                            Text(
                                text = "Kelola Keuangan",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Buka halaman Keuangan",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    NeoGroupedCard {
                        NeoListRowItem(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            iconTint = Color.White,
                            iconBg = NeoEmerald,
                            title = "Pelunasan Diterima",
                            subtitle = "Target DP 50%: ${mask(totalDpTarget)}",
                            trailingAmount = mask(totalCollected),
                            onClick = {
                                orders.firstOrNull()?.let(onOpenOrderDetail) ?: onAddOrderClick()
                            },
                            testTag = "payment_collected_row",
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        )
                        NeoListRowItem(
                            icon = Icons.Outlined.Payments,
                            iconTint = Color.White,
                            iconBg = NeoViolet,
                            title = "Sisa Pelunasan",
                            subtitle = "Total tagihan belum terbayar",
                            trailingAmount = mask(totalRemaining),
                            onClick = {
                                orders.firstOrNull { it.remainingBalance > 0L }?.let(onOpenOrderDetail)
                                    ?: orders.firstOrNull()?.let(onOpenOrderDetail)
                                    ?: onAddOrderClick()
                            },
                            testTag = "payment_remaining_row",
                        )
                    }
                }

                // + Buat Pesanan Baru (Screenshot 1 "+ Add products")
                item {
                    NeoFullWidthSoftButton(
                        text = "Buat Pesanan Baru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddOrderClick,
                        testTag = "add_order_button",
                    )
                }

                // Bottom Showcase Card (Screenshot 1 "Refer and earn")
                item {
                    NeoShowcaseCard(
                        title = "Katalog Paket Studio",
                        subtitle = "Atur paket Pre-Wedding & Wedding, stok sesi, dan checkout langsung ke pesanan.",
                        buttonLabel = "Lihat Paket",
                        onAction = onNavigateToPackages,
                        imageResId = R.drawable.img_studio_showcase,
                        imageContentDescription = "Studio pernikahan Kala",
                    )
                }
            }
        }
    }
}

private data class OrderNextStep(
    val icon: ImageVector,
    val description: String,
    val onClick: () -> Unit,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    order: StudioOrder,
    teamMembers: List<StudioTeamMember> = emptyList(),
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    isSaving: Boolean,
    onBack: () -> Unit,
    onEditOrder: (StudioOrder) -> Unit,
    onOpenInvoice: (StudioOrder) -> Unit = {},
    onUpdatePayment: (
        status: String,
        settlementReceived: Long,
        settlementDate: String,
        settlementProofUri: String,
        cardId: String,
        pocketId: String,
        syncToFinance: Boolean,
    ) -> Unit,
    onUpdateAssignedTeam: (List<String>) -> Unit = {},
    onOpenTeamMember: (StudioTeamMember) -> Unit = {},
    onDeleteOrder: (StudioOrder) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showAmountHidden by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var showStatementSheet by remember { mutableStateOf(false) }
    var showAssignTeamSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val statusDotColor = when (order.status) {
        "Lunas", "Selesai" -> NeoEmerald
        "DP Terbayar" -> NeoViolet
        "Dibatalkan" -> NeoRed
        else -> NeoAmber
    }

    val nextSteps = remember(order) {
        buildList {
            if (order.dpProofUri.isBlank() && order.status != "Dibatalkan") {
                add(
                    OrderNextStep(
                        icon = Icons.Outlined.CloudUpload,
                        description = "Unggah bukti transfer DP agar jadwal sesi terkunci.",
                        onClick = { onEditOrder(order) },
                        testTag = "next_step_dp_proof",
                    )
                )
            }
            if (order.eventDate.isBlank() && order.status != "Dibatalkan") {
                add(
                    OrderNextStep(
                        icon = Icons.Outlined.CalendarToday,
                        description = "Tentukan tanggal acara pernikahan bersama klien.",
                        onClick = { onEditOrder(order) },
                        testTag = "next_step_event_date",
                    )
                )
            }
            if (order.remainingBalance > 0L && order.status != "Dibatalkan") {
                add(
                    OrderNextStep(
                        icon = Icons.Outlined.Payments,
                        description = "Catat sisa pelunasan ${formatIdr(order.remainingBalance)}.",
                        onClick = { showPaymentSheet = true },
                        testTag = "next_step_settlement",
                    )
                )
            }
        }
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
            // Top Bar matching Screenshot 2: Back on left, Analytics + Settings/Edit on right
            NeoSubScreenTopBar(
                title = order.orderNumber,
                subtitle = order.orderDate,
                onBack = onBack,
                secondaryActionIcon = Icons.AutoMirrored.Rounded.TrendingUp,
                secondaryActionContentDescription = "Ringkasan tagihan",
                onSecondaryAction = { showStatementSheet = true },
                trailingActionIcon = Icons.Outlined.Settings,
                trailingActionContentDescription = "Edit pesanan",
                onTrailingAction = { onEditOrder(order) },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
            ) {
                // Peeking metallic card directly behind the rounded white sheet (Screenshot 2)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_metallic),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "KALA STUDIO",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = Color(0xFF3F3F46),
                            )
                            Text(
                                text = order.eventType.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF52525B),
                            )
                        }
                    }
                }

                // Seamless white rounded top detail body matching Screenshot 2
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = order.eventName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPillChip(status = order.status)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showAmountHidden) "IDR. •••••••" else formatIdr(order.totalAfterPromo),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            NeoVisibilityToggleButton(
                                hidden = showAmountHidden,
                                onToggle = { showAmountHidden = !showAmountHidden },
                                testTag = "order_detail_visibility_toggle",
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showStatementSheet = true }
                                .padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = "Total setelah promo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Lihat rincian",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        // Metric rows matching Screenshot 2 "Utilization" & "Available credit"
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "DP 50%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(statusDotColor),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (showAmountHidden) "••••••" else formatIdr(order.dp50Percent),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Sisa pelunasan",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (showAmountHidden) "••••••" else "${formatIdr(order.remainingBalance)} dari ${formatIdr(order.totalAfterPromo)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            if (order.promoDiscount > 0L || order.promoCode.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Promo (${order.promoCode.ifBlank { "Manual" }})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "-${formatIdr(order.promoDiscount)}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeoEmerald,
                                    )
                                }
                            }
                        }

                        // 3 Quick Actions (Screenshot 2: Pay / View statements / Manage)
                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Pelunasan",
                                    icon = Icons.Rounded.ArrowUpward,
                                    isPrimaryDark = true,
                                    testTag = "order_detail_payment_action",
                                    onClick = { showPaymentSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Rincian",
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    testTag = "order_detail_statement_action",
                                    onClick = { showStatementSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Edit Data",
                                    icon = Icons.Outlined.Edit,
                                    testTag = "order_detail_edit_action",
                                    onClick = { onEditOrder(order) },
                                ),
                            ),
                        )

                        NeoFullWidthSoftButton(
                            text = "Dokumen Invoice (PDF)",
                            icon = Icons.Outlined.PictureAsPdf,
                            onClick = { onOpenInvoice(order) },
                            testTag = "order_detail_invoice_pdf_button",
                        )

                        // "Langkah selanjutnya" (Your next steps from Screenshot 2)
                        if (nextSteps.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Langkah selanjutnya",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "0 dari ${nextSteps.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                nextSteps.forEach { step ->
                                    Surface(
                                        onClick = step.onClick,
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .width(204.dp)
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .testTag(step.testTag),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(NeoEmerald),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = step.icon,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                            Text(
                                                text = step.description,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (order.status != "Dibatalkan") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = NeoEmerald,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Semua data acara, bukti DP, dan pelunasan sudah lengkap.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Item Paket card
                    NeoSectionHeader(title = "Item paket", trailingText = formatIdr(order.subtotal))
                    NeoGroupedCard {
                        if (order.items.isEmpty()) {
                            Text(
                                text = "Belum ada item paket tercatat.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        } else {
                            order.items.forEachIndexed { idx, line ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (idx < order.items.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }

                    if (order.additionalFees.isNotEmpty()) {
                        NeoSectionHeader(
                            title = "Biaya Tambahan / Package",
                            trailingText = formatIdr(order.additionalFeeTotal),
                        )
                        NeoGroupedCard {
                            order.additionalFees.forEachIndexed { idx, fee ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = fee.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = fee.sourceType,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = if (showAmountHidden) "••••••" else formatIdr(fee.amount),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (idx < order.additionalFees.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }

                    // Data Pengantin & Acara card
                    NeoSectionHeader(title = "Data Pengantin & Acara")
                    NeoGroupedCard {
                        DetailInfoRow(
                            icon = Icons.Outlined.Person,
                            label = "Pengantin (${order.brideType})",
                            value = order.brideName,
                        )
                        DetailDivider()
                        DetailInfoRow(
                            icon = Icons.Outlined.Phone,
                            label = "WhatsApp / Email / IG",
                            value = listOf(order.phone, order.email, order.instagram)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                        )
                        DetailDivider()
                        DetailInfoRow(
                            icon = Icons.Outlined.Event,
                            label = "Tanggal & Jenis Acara",
                            value = "${order.eventType} · ${order.eventDate.ifBlank { "Belum ditentukan" }}",
                        )
                        DetailDivider()
                        DetailInfoRow(
                            icon = Icons.Outlined.LocationOn,
                            label = "Lokasi (${order.city})",
                            value = order.venueAddress,
                        )
                        DetailDivider()
                        DetailInfoRow(
                            icon = Icons.Outlined.Home,
                            label = "Alamat Rumah (Pengiriman Cetakan)",
                            value = order.homeAddress,
                        )
                    }

                    // Tim & Vendor Acara Card
                    val assignedMembers = remember(teamMembers, order.assignedTeamIds) {
                        teamMembers.filter { it.id in order.assignedTeamIds }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Tim & Vendor Acara (${assignedMembers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = { showAssignTeamSheet = true },
                            modifier = Modifier.testTag("order_detail_assign_team_button"),
                        ) {
                            Text("Atur Tim")
                        }
                    }
                    NeoGroupedCard {
                        if (assignedMembers.isEmpty()) {
                            Text(
                                text = "Belum ada tim internal, freelance, atau vendor yang ditugaskan ke acara ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        } else {
                            assignedMembers.forEachIndexed { idx, member ->
                                val (bg, tint) = categoryColors(member.category)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clickable { onOpenTeamMember(member) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TeamAvatarBadge(
                                        name = member.name,
                                        photoUri = member.photoUri,
                                        bgColor = bg,
                                        tintColor = tint,
                                        size = 38.dp,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${member.role} · ${member.category}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (member.defaultFee > 0L) {
                                        Text(
                                            text = formatIdr(member.defaultFee),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                if (idx < assignedMembers.lastIndex) {
                                    DetailDivider()
                                }
                            }
                        }
                    }

                    // Bukti Transfer Card
                    NeoSectionHeader(title = "Bukti transfer")
                    NeoGroupedCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ProofPreviewItem(
                                title = "Bukti transfer DP",
                                uri = order.dpProofUri,
                                emptyMessage = "Belum ada bukti transfer DP yang diunggah.",
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ProofPreviewItem(
                                title = "Bukti transfer pelunasan (${order.settlementDate.ifBlank { "-" }})",
                                uri = order.settlementProofUri,
                                emptyMessage = "Belum ada bukti transfer pelunasan.",
                            )
                        }
                    }

                    // Delete action button at bottom
                    Surface(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = NeoRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("order_detail_delete_action"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hapus Pesanan",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showStatementSheet) {
        val paidRatio = if (order.totalAfterPromo > 0L) {
            (order.settlementReceived.toFloat() / order.totalAfterPromo.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val paidPercent = (paidRatio * 100f).toInt()

        ModalBottomSheet(
            onDismissRequest = { showStatementSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Ringkasan Tagihan",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "${order.orderNumber} · ${order.brideName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPillChip(status = order.status)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Progres pembayaran",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "$paidPercent%",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeoEmerald,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { paidRatio },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                        )
                    }
                }

                StatementLine("Subtotal paket", formatIdr(order.subtotal))
                if (order.additionalFees.isNotEmpty()) {
                    StatementLine("Biaya tambahan / package", formatIdr(order.additionalFeeTotal))
                }
                StatementLine(
                    label = "Potongan promo (${order.promoCode.ifBlank { "-" }})",
                    value = "-${formatIdr(order.promoDiscount)}",
                    valueColor = NeoEmerald,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                StatementLine("Total setelah promo", formatIdr(order.totalAfterPromo), bold = true)
                StatementLine("Target DP 50%", formatIdr(order.dp50Percent))
                StatementLine("Pelunasan diterima", formatIdr(order.settlementReceived))
                StatementLine(
                    label = "Sisa pelunasan",
                    value = formatIdr(order.remainingBalance),
                    valueColor = if (order.remainingBalance == 0L) NeoEmerald else MaterialTheme.colorScheme.onSurface,
                    bold = true,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            showStatementSheet = false
                            onOpenInvoice(order)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = neoSoftMutedColor(),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("statement_open_invoice_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Invoice PDF", maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            showStatementSheet = false
                            showPaymentSheet = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Text("Perbarui", maxLines = 1, softWrap = false)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showPaymentSheet) {
        var nextStatus by remember { mutableStateOf(order.status) }
        var receivedText by remember { mutableStateOf(order.settlementReceived.toString()) }
        var payDate by remember { mutableStateOf(order.settlementDate.ifBlank { todayFormattedDate() }) }
        var proofUri by remember { mutableStateOf(order.settlementProofUri) }
        var selectedCardId by remember(cards) { mutableStateOf(cards.firstOrNull()?.id.orEmpty()) }
        var selectedPocketId by remember { mutableStateOf("") }
        var syncToFinance by remember { mutableStateOf(true) }

        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Perbarui Pelunasan",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Sisa tagihan saat ini: ${formatIdr(order.remainingBalance)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                NeoDropdownField(
                    label = "Status pesanan",
                    selectedValue = nextStatus,
                    options = StudioCatalogConstants.orderStatuses,
                    onSelected = { nextStatus = it },
                    testTag = "sheet_payment_status_dropdown",
                )

                NeoFormTextField(
                    label = "Pelunasan diterima (Rp)",
                    value = receivedText,
                    onValueChange = { receivedText = it.filter { ch -> ch.isDigit() } },
                    keyboardType = KeyboardType.Number,
                    testTag = "sheet_payment_amount_input",
                )

                NeoDateField(
                    label = "Tanggal pelunasan",
                    value = payDate,
                    onValueChange = { payDate = it },
                    testTag = "sheet_payment_date_input",
                )

                if (cards.isNotEmpty() || pockets.isNotEmpty()) {
                    Surface(
                        onClick = { syncToFinance = !syncToFinance },
                        shape = RoundedCornerShape(14.dp),
                        color = neoSoftMutedColor(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = syncToFinance,
                                onCheckedChange = { syncToFinance = it },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Catat otomatis ke Keuangan & Saldo Kartu",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    if (syncToFinance) {
                        if (cards.isNotEmpty()) {
                            val cardOptions = cards.map { "${it.bankName} (${it.category} · ${formatRp(it.balance)})" }
                            val selectedCard = cards.firstOrNull { it.id == selectedCardId }
                            val selectedCardLabel = selectedCard?.let {
                                "${it.bankName} (${it.category} · ${formatRp(it.balance)})"
                            } ?: cardOptions.first()

                            NeoDropdownField(
                                label = "Masuk ke Kartu (Bank / Tunai)",
                                selectedValue = selectedCardLabel,
                                options = cardOptions,
                                onSelected = { chosen ->
                                    val idx = cardOptions.indexOf(chosen)
                                    if (idx in cards.indices) selectedCardId = cards[idx].id
                                },
                                testTag = "sheet_payment_card_dropdown",
                            )
                        }
                        if (pockets.isNotEmpty()) {
                            val pocketOptions = listOf("Langsung ke Kartu (Tanpa Kantong)") +
                                pockets.map { "${it.name} (${formatRp(it.balance)})" }
                            val selectedPocket = pockets.firstOrNull { it.id == selectedPocketId }
                            val selectedPocketLabel = selectedPocket?.let {
                                "${it.name} (${formatRp(it.balance)})"
                            } ?: "Langsung ke Kartu (Tanpa Kantong)"

                            NeoDropdownField(
                                label = "Kantong Tujuan (Opsional)",
                                selectedValue = selectedPocketLabel,
                                options = pocketOptions,
                                onSelected = { chosen ->
                                    val idx = pocketOptions.indexOf(chosen) - 1
                                    if (idx in pockets.indices) {
                                        selectedPocketId = pockets[idx].id
                                        if (pockets[idx].linkedCardId.isNotBlank()) {
                                            selectedCardId = pockets[idx].linkedCardId
                                        }
                                    } else {
                                        selectedPocketId = ""
                                    }
                                },
                                testTag = "sheet_payment_pocket_dropdown",
                            )
                        }
                    }
                }

                NeoPhotoPickerField(
                    label = "Bukti transfer pelunasan",
                    uriString = proofUri,
                    emptyText = "Pilih gambar bukti transfer pelunasan",
                    onUriSelected = { proofUri = it },
                    testTag = "sheet_payment_proof_picker",
                )

                Button(
                    onClick = {
                        val amount = receivedText.toLongOrNull() ?: 0L
                        onUpdatePayment(
                            nextStatus,
                            amount,
                            payDate,
                            proofUri,
                            if (syncToFinance) selectedCardId else "",
                            if (syncToFinance) selectedPocketId else "",
                            syncToFinance,
                        )
                        showPaymentSheet = false
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sheet_save_payment_button"),
                ) {
                    Text("Simpan Pembayaran")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAssignTeamSheet) {
        var selectedIds by remember(order.assignedTeamIds) { mutableStateOf(order.assignedTeamIds.toSet()) }
        ModalBottomSheet(
            onDismissRequest = { showAssignTeamSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Pilih Tim & Vendor Acara",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "Tugaskan fotografer, MUA, dekorator, atau musisi ke ${order.eventName}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (teamMembers.isEmpty()) {
                    Text(
                        text = "Belum ada data Tim / Vendor tersimpan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                } else {
                    teamMembers.forEach { member ->
                        val isChecked = member.id in selectedIds
                        val (bg, tint) = categoryColors(member.category)
                        Surface(
                            onClick = {
                                selectedIds = if (isChecked) selectedIds - member.id else selectedIds + member.id
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isChecked) neoSoftMutedColor() else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedIds = if (checked) selectedIds + member.id else selectedIds - member.id
                                    },
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                TeamAvatarBadge(
                                    name = member.name,
                                    photoUri = member.photoUri,
                                    bgColor = bg,
                                    tintColor = tint,
                                    size = 36.dp,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                    Text(
                                        text = "${member.role} · ${member.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        onUpdateAssignedTeam(selectedIds.toList())
                        showAssignTeamSheet = false
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_assigned_team_button"),
                ) {
                    Text("Simpan Penugasan Tim")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Pesanan?") },
            text = { Text("Pesanan ${order.orderNumber} (${order.brideName}) akan dihapus permanen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteOrder(order)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun StatementLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (bold) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            },
            color = valueColor,
        )
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value.ifBlank { "-" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    )
}

@Composable
private fun ProofPreviewItem(
    title: String,
    uri: String,
    emptyMessage: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (uri.isBlank()) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            AsyncImage(
                model = uri,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
            )
        }
    }
}
