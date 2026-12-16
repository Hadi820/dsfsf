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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.StudioProfile
import com.example.data.model.StudioTeamMember
import com.example.data.model.StudioTeamPayment
import com.example.data.model.extractMonthYearKeyAndLabel
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.todayFormattedDate
import com.example.ui.components.NeoDataTableCard
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.components.NeoVisibilityToggleButton
import com.example.ui.components.ScrollToTopPillButton
import com.example.ui.components.StatusDotText
import com.example.ui.components.StatusPillChip
import com.example.ui.components.heroScrollParallax
import com.example.ui.components.rememberIsScrolled
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoMetallicInkPrimary
import com.example.ui.theme.NeoMetallicInkSecondary
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDashboardScreen(
    profile: StudioProfile,
    teamMembersState: UiState<List<StudioTeamMember>>,
    teamPaymentsState: UiState<List<StudioTeamPayment>>,
    orders: List<StudioOrder>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    amountsHidden: Boolean,
    isSaving: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onBack: () -> Unit,
    onAddMemberClick: () -> Unit,
    onOpenMemberDetail: (StudioTeamMember) -> Unit,
    onSaveTeamPayment: (StudioTeamPayment, syncExpenseToFinance: Boolean) -> Unit,
    onDeleteTeamPayment: (StudioTeamPayment) -> Unit,
    onOpenFinance: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val members = (teamMembersState as? UiState.Success)?.data.orEmpty()
    val payments = (teamPaymentsState as? UiState.Success)?.data.orEmpty()

    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Anggota Tim, 1 = Pembayaran
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }
    var selectedMemberStatusFilter by remember { mutableStateOf("Semua") } // "Semua", "Aktif", "Nonaktif"
    var selectedMemberAssignFilter by remember { mutableStateOf("Semua") } // "Semua", "Ditugaskan", "Belum Ditugaskan"
    var isMembersTableView by remember { mutableStateOf(false) }

    var selectedPaymentFilter by remember { mutableStateOf("Semua") }
    var selectedPaymentCategoryFilter by remember { mutableStateOf("Semua") }
    var selectedPaymentMonthFilter by remember { mutableStateOf("Semua") }
    var isPaymentsTableView by remember { mutableStateOf(false) }

    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var editingPaymentSheet by remember { mutableStateOf<StudioTeamPayment?>(null) }
    var showCreatePaymentSheet by remember { mutableStateOf(false) }
    var paymentToDelete by remember { mutableStateOf<StudioTeamPayment?>(null) }

    val assignedCountByMemberId = remember(members, orders) {
        members.associate { member -> member.id to orders.count { member.id in it.assignedTeamIds } }
    }
    val unpaidByMemberId = remember(payments) {
        payments.filter { it.status != "Lunas" }
            .groupBy { it.memberId }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
    }

    val paymentMonthOptions = remember(payments) {
        val dynamic = payments.mapNotNull {
            extractMonthYearKeyAndLabel(it.paidDate.ifBlank { it.eventDate })
        }
            .distinctBy { it.first }
            .sortedByDescending { it.first }
        listOf("Semua" to "Semua") + dynamic
    }
    val paymentMonthLabelByKey = remember(paymentMonthOptions) { paymentMonthOptions.toMap() }

    val hasActiveMemberFilter = selectedCategoryFilter != "Semua" ||
        selectedMemberStatusFilter != "Semua" ||
        selectedMemberAssignFilter != "Semua" ||
        searchQuery.isNotBlank()

    val resetMemberFilters = {
        selectedCategoryFilter = "Semua"
        selectedMemberStatusFilter = "Semua"
        selectedMemberAssignFilter = "Semua"
        searchQuery = ""
    }

    val hasActivePaymentFilter = selectedPaymentFilter != "Semua" ||
        selectedPaymentCategoryFilter != "Semua" ||
        selectedPaymentMonthFilter != "Semua" ||
        searchQuery.isNotBlank()

    val resetPaymentFilters = {
        selectedPaymentFilter = "Semua"
        selectedPaymentCategoryFilter = "Semua"
        selectedPaymentMonthFilter = "Semua"
        searchQuery = ""
    }

    val filteredMembers = remember(
        members,
        assignedCountByMemberId,
        selectedCategoryFilter,
        selectedMemberStatusFilter,
        selectedMemberAssignFilter,
        searchQuery,
    ) {
        val q = searchQuery.trim().lowercase()
        members.filter { member ->
            val assignedCount = assignedCountByMemberId[member.id] ?: 0
            val matchesCat = selectedCategoryFilter == "Semua" || member.category == selectedCategoryFilter
            val matchesStatus = when (selectedMemberStatusFilter) {
                "Aktif" -> member.active
                "Nonaktif" -> !member.active
                else -> true
            }
            val matchesAssign = when (selectedMemberAssignFilter) {
                "Ditugaskan" -> assignedCount > 0
                "Belum Ditugaskan" -> assignedCount == 0
                else -> true
            }
            val matchesQ = q.isEmpty() ||
                member.name.lowercase().contains(q) ||
                member.role.lowercase().contains(q) ||
                member.phone.lowercase().contains(q) ||
                member.email.lowercase().contains(q) ||
                member.category.lowercase().contains(q) ||
                member.bankAccount.lowercase().contains(q)
            matchesCat && matchesStatus && matchesAssign && matchesQ
        }
    }

    val filteredPayments = remember(
        payments,
        selectedPaymentFilter,
        selectedPaymentCategoryFilter,
        selectedPaymentMonthFilter,
        searchQuery,
    ) {
        val q = searchQuery.trim().lowercase()
        payments.filter { p ->
            val matchesStatus = selectedPaymentFilter == "Semua" || p.status == selectedPaymentFilter
            val matchesCat = selectedPaymentCategoryFilter == "Semua" ||
                p.memberCategory.equals(selectedPaymentCategoryFilter, ignoreCase = true)
            val matchesMonth = selectedPaymentMonthFilter == "Semua" ||
                extractMonthYearKeyAndLabel(p.paidDate.ifBlank { p.eventDate })?.first == selectedPaymentMonthFilter
            val matchesQ = q.isEmpty() ||
                p.memberName.lowercase().contains(q) ||
                p.memberRole.lowercase().contains(q) ||
                p.eventName.lowercase().contains(q) ||
                p.orderNumber.lowercase().contains(q) ||
                p.paymentMethod.lowercase().contains(q)
            matchesStatus && matchesCat && matchesMonth && matchesQ
        }
    }

    val unpaidHonorTotal = remember(payments) {
        payments.filter { it.status != "Lunas" }.sumOf { it.amount }
    }
    val paidHonorTotal = remember(payments) {
        payments.filter { it.status == "Lunas" }.sumOf { it.amount }
    }
    val internalOrFreelanceCount = remember(members) {
        members.count { it.category != "Vendor" }
    }
    val vendorCount = remember(members) {
        members.count { it.category == "Vendor" }
    }

    val mask: (Long) -> String = { amount ->
        if (amountsHidden) "IDR. •••••••" else formatIdr(amount)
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
                title = "Tim & Vendor",
                subtitle = "Freelance, Karyawan & Pihak Ketiga",
                onBack = onBack,
                secondaryActionIcon = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                secondaryActionContentDescription = "Cari tim atau pembayaran",
                onSecondaryAction = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                trailingActionIcon = Icons.Rounded.Add,
                trailingActionContentDescription = "Tambah Tim / Vendor",
                onTrailingAction = onAddMemberClick,
            )

            val teamListState = rememberLazyListState()
            val isTeamScrolled by rememberIsScrolled(teamListState)
            val teamCoroutineScope = rememberCoroutineScope()

            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = teamListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Peeking metallic header + white rounded hero sheet
                    item {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heroScrollParallax(teamListState)
                                    .padding(horizontal = 16.dp),
                            ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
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
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "TIM ${profile.studioName.uppercase()}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = NeoMetallicInkPrimary,
                                    )
                                    Text(
                                        text = "${members.size} PERSONEL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeoMetallicInkSecondary,
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 22.dp,
                                topEnd = 22.dp,
                                bottomStart = 20.dp,
                                bottomEnd = 20.dp,
                            ),
                            color = MaterialTheme.colorScheme.surface,
                            border = neoCardBorder(),
                            shadowElevation = neoCardShadow(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Honor Belum Dibayar",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        color = neoSoftMutedColor(),
                                        shape = CircleShape,
                                    ) {
                                        Text(
                                            text = "$internalOrFreelanceCount Tim · $vendorCount Vendor",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = mask(unpaidHonorTotal),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("team_unpaid_honor_total"),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    NeoVisibilityToggleButton(
                                        hidden = amountsHidden,
                                        onToggle = onToggleAmountsHidden,
                                        testTag = "team_visibility_toggle",
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text(
                                            text = "Honor Sudah Lunas",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = mask(paidHonorTotal),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = NeoEmerald,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Total Daftar Honor",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "${payments.size} catatan acara",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }

                                NeoThreeActionRow(
                                    actions = listOf(
                                        NeoQuickAction(
                                            label = "Tambah Tim",
                                            icon = Icons.Rounded.PersonAdd,
                                            isPrimaryDark = true,
                                            testTag = "team_quick_add_member",
                                            onClick = onAddMemberClick,
                                        ),
                                        NeoQuickAction(
                                            label = "Catat Honor",
                                            icon = Icons.Outlined.Payments,
                                            accentColor = NeoEmerald,
                                            testTag = "team_quick_add_payment",
                                            onClick = {
                                                activeSectionTab = 1
                                                showCreatePaymentSheet = true
                                            },
                                        ),
                                        NeoQuickAction(
                                            label = "Keuangan",
                                            icon = Icons.Outlined.AccountBalanceWallet,
                                            accentColor = NeoViolet,
                                            testTag = "team_quick_finance",
                                            onClick = onOpenFinance,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }

                // Segmented tab switcher: Daftar Tim | Tab Pembayaran
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = neoSoftMutedColor(),
                        border = neoControlBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf("Daftar Tim (${members.size})", "Pembayaran (${payments.size})").forEachIndexed { idx, label ->
                                val selected = activeSectionTab == idx
                                Surface(
                                    onClick = { activeSectionTab = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 42.dp)
                                        .testTag(if (idx == 0) "team_tab_members" else "team_tab_payments"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedVisibility(visible = showSearchBar) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = if (activeSectionTab == 0) {
                                            "Cari nama, posisi (MUA, Dekorator), telepon..."
                                        } else {
                                            "Cari nama tim, acara pernikahan, kode order..."
                                        },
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
                                    .padding(horizontal = 16.dp)
                                    .testTag("team_search_input"),
                            )
                        }
                    }
                }

                if (activeSectionTab == 0) {
                    // Tab 1: Daftar Tim / Freelance / Vendor
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val categoryTabs = listOf("Semua") + StudioCatalogConstants.teamCategories
                                categoryTabs.forEach { cat ->
                                    NeoFilterChip(
                                        label = cat,
                                        selected = selectedCategoryFilter == cat,
                                        onClick = { selectedCategoryFilter = cat },
                                        testTag = "team_category_chip_$cat",
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Status",
                                    selectedValue = selectedMemberStatusFilter,
                                    options = listOf("Semua", "Aktif", "Nonaktif"),
                                    onSelected = { selectedMemberStatusFilter = it },
                                    testTag = "team_member_filter_status",
                                )
                                NeoDropdownFilterChip(
                                    prefixLabel = "Penugasan",
                                    selectedValue = selectedMemberAssignFilter,
                                    options = listOf("Semua", "Ditugaskan", "Belum Ditugaskan"),
                                    onSelected = { selectedMemberAssignFilter = it },
                                    testTag = "team_member_filter_assign",
                                )
                                if (hasActiveMemberFilter) {
                                    NeoResetFilterChip(
                                        onClick = resetMemberFilters,
                                        testTag = "team_member_filter_reset",
                                    )
                                }
                            }
                        }
                    }

                    when (teamMembersState) {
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
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoGroupedCard {
                                        Text(
                                            text = teamMembersState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            item {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Daftar Tim, Freelance & Vendor",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = "${filteredMembers.size} dari ${members.size} personel",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        NeoViewModeToggle(
                                            isTableView = isMembersTableView,
                                            onToggle = { isMembersTableView = it },
                                            testTagPrefix = "team_members",
                                        )
                                    }
                                    if (filteredMembers.isEmpty()) {
                                        NeoEmptyStateCard(
                                            icon = Icons.Outlined.Groups,
                                            title = if (members.isEmpty()) "Belum ada Tim / Vendor" else "Tim tidak ditemukan",
                                            message = if (members.isEmpty()) {
                                                "Tambahkan data karyawan, freelancer, atau vendor agar manajemen Acara Pernikahan dan honor lebih rapi."
                                            } else {
                                                "Coba ubah kategori, status, atau kata kunci pencarian."
                                            },
                                            actionLabel = if (members.isEmpty()) "Tambah Tim / Vendor" else "Reset Filter",
                                            onAction = {
                                                if (members.isEmpty()) {
                                                    onAddMemberClick()
                                                } else {
                                                    resetMemberFilters()
                                                }
                                            },
                                            testTag = "empty_add_team_button",
                                        )
                                    } else if (isMembersTableView) {
                                        val columns = remember(assignedCountByMemberId, unpaidByMemberId, amountsHidden) {
                                            listOf(
                                                NeoTableColumn<StudioTeamMember>(
                                                    header = "Nama Personel",
                                                    width = 148.dp,
                                                    isBold = true,
                                                    value = { it.name },
                                                ),
                                                NeoTableColumn(
                                                    header = "Kategori",
                                                    width = 118.dp,
                                                    value = { it.category },
                                                ),
                                                NeoTableColumn(
                                                    header = "Posisi / Role",
                                                    width = 148.dp,
                                                    value = { it.role },
                                                ),
                                                NeoTableColumn(
                                                    header = "Telepon",
                                                    width = 128.dp,
                                                    isMono = true,
                                                    value = { it.phone },
                                                ),
                                                NeoTableColumn(
                                                    header = "Email",
                                                    width = 165.dp,
                                                    value = { it.email },
                                                ),
                                                NeoTableColumn(
                                                    header = "Honor Standar",
                                                    width = 136.dp,
                                                    alignEnd = true,
                                                    isMono = true,
                                                    value = { if (it.defaultFee > 0L) mask(it.defaultFee) else "-" },
                                                ),
                                                NeoTableColumn(
                                                    header = "Rekening",
                                                    width = 168.dp,
                                                    isMono = true,
                                                    value = { it.bankAccount },
                                                ),
                                                NeoTableColumn(
                                                    header = "Jml Acara",
                                                    width = 86.dp,
                                                    alignEnd = true,
                                                    isMono = true,
                                                    value = { "${assignedCountByMemberId[it.id] ?: 0}" },
                                                ),
                                                NeoTableColumn(
                                                    header = "Honor Pending",
                                                    width = 136.dp,
                                                    alignEnd = true,
                                                    isMono = true,
                                                    accentColor = { m ->
                                                        if ((unpaidByMemberId[m.id] ?: 0L) > 0L) NeoAmber else null
                                                    },
                                                    value = { mask(unpaidByMemberId[it.id] ?: 0L) },
                                                ),
                                                NeoTableColumn(
                                                    header = "Status",
                                                    width = 86.dp,
                                                    isBold = true,
                                                    accentColor = { m -> if (m.active) NeoEmerald else NeoRed },
                                                    value = { if (it.active) "Aktif" else "Nonaktif" },
                                                ),
                                                NeoTableColumn(
                                                    header = "Catatan",
                                                    width = 200.dp,
                                                    value = { it.notes },
                                                ),
                                            )
                                        }
                                        NeoDataTableCard(
                                            items = filteredMembers,
                                            columns = columns,
                                            onRowClick = onOpenMemberDetail,
                                            testTagPrefix = "team_members",
                                            tableTitle = "Tabel Anggota Tim & Vendor",
                                        )
                                    } else {
                                        NeoGroupedCard {
                                            filteredMembers.forEachIndexed { idx, member ->
                                                val assignedCount = assignedCountByMemberId[member.id] ?: 0
                                                TeamMemberListRow(
                                                    member = member,
                                                    assignedEventCount = assignedCount,
                                                    amountsHidden = amountsHidden,
                                                    onClick = { onOpenMemberDetail(member) },
                                                    testTag = "team_member_row_$idx",
                                                )
                                                if (idx < filteredMembers.lastIndex) {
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

                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoFullWidthSoftButton(
                                        text = "Tambah Tim / Vendor Baru",
                                        icon = Icons.Rounded.Add,
                                        onClick = onAddMemberClick,
                                        testTag = "add_team_member_button",
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Tab 2: Tab Pembayaran Honor & Vendor
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf("Semua", "Belum Dibayar", "Lunas").forEach { st ->
                                    NeoFilterChip(
                                        label = st,
                                        selected = selectedPaymentFilter == st,
                                        onClick = { selectedPaymentFilter = st },
                                        testTag = "team_payment_filter_$st",
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Kategori",
                                    selectedValue = selectedPaymentCategoryFilter,
                                    options = listOf("Semua") + StudioCatalogConstants.teamCategories,
                                    onSelected = { selectedPaymentCategoryFilter = it },
                                    testTag = "team_payment_filter_category",
                                )
                                if (paymentMonthOptions.size > 1) {
                                    NeoDropdownFilterChip(
                                        prefixLabel = "Periode",
                                        selectedValue = selectedPaymentMonthFilter,
                                        options = paymentMonthOptions.map { it.first },
                                        optionLabel = { key -> paymentMonthLabelByKey[key] ?: key },
                                        onSelected = { selectedPaymentMonthFilter = it },
                                        testTag = "team_payment_filter_month",
                                    )
                                }
                                if (hasActivePaymentFilter) {
                                    NeoResetFilterChip(
                                        onClick = resetPaymentFilters,
                                        testTag = "team_payment_filter_reset",
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = neoSoftMutedColor(),
                            border = neoControlBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            Text(
                                text = "Nominal default diambil dari Pembayaran Standar anggota dan dapat disesuaikan per acara di sini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Jadwal & Riwayat Pembayaran",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${filteredPayments.size} dari ${payments.size} item",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                NeoViewModeToggle(
                                    isTableView = isPaymentsTableView,
                                    onToggle = { isPaymentsTableView = it },
                                    testTagPrefix = "team_payments",
                                )
                            }
                            if (filteredPayments.isEmpty()) {
                                NeoEmptyStateCard(
                                    icon = Icons.Outlined.Payments,
                                    title = if (payments.isEmpty()) "Belum ada pembayaran honor" else "Pembayaran tidak ditemukan",
                                    message = if (payments.isEmpty()) {
                                        "Buat jadwal atau catat pembayaran honor tim internal, freelance, dan vendor untuk setiap acara."
                                    } else {
                                        "Coba ubah filter status, kategori, atau kata kunci pencarian."
                                    },
                                    actionLabel = if (payments.isEmpty()) "Catat Pembayaran Honor" else "Reset Filter",
                                    onAction = {
                                        if (payments.isEmpty()) showCreatePaymentSheet = true else resetPaymentFilters()
                                    },
                                    testTag = "empty_add_team_payment_button",
                                )
                            } else if (isPaymentsTableView) {
                                val columns = remember(amountsHidden) {
                                    listOf(
                                        NeoTableColumn<StudioTeamPayment>(
                                            header = "Personel",
                                            width = 148.dp,
                                            isBold = true,
                                            value = { it.memberName },
                                        ),
                                        NeoTableColumn(
                                            header = "Kategori",
                                            width = 115.dp,
                                            value = { it.memberCategory },
                                        ),
                                        NeoTableColumn(
                                            header = "Posisi",
                                            width = 140.dp,
                                            value = { it.memberRole },
                                        ),
                                        NeoTableColumn(
                                            header = "Kode Order",
                                            width = 118.dp,
                                            isMono = true,
                                            value = { it.orderNumber },
                                        ),
                                        NeoTableColumn(
                                            header = "Acara",
                                            width = 180.dp,
                                            value = { it.eventName },
                                        ),
                                        NeoTableColumn(
                                            header = "Tgl Acara",
                                            width = 108.dp,
                                            isMono = true,
                                            value = { it.eventDate },
                                        ),
                                        NeoTableColumn(
                                            header = "Nominal",
                                            width = 136.dp,
                                            alignEnd = true,
                                            isMono = true,
                                            isBold = true,
                                            accentColor = { p -> if (p.status == "Lunas") NeoEmerald else NeoAmber },
                                            value = { mask(it.amount) },
                                        ),
                                        NeoTableColumn(
                                            header = "Status",
                                            width = 118.dp,
                                            isBold = true,
                                            accentColor = { p -> if (p.status == "Lunas") NeoEmerald else NeoAmber },
                                            value = { it.status },
                                        ),
                                        NeoTableColumn(
                                            header = "Metode",
                                            width = 128.dp,
                                            value = { it.paymentMethod },
                                        ),
                                        NeoTableColumn(
                                            header = "Rekening Tujuan",
                                            width = 165.dp,
                                            isMono = true,
                                            value = { it.bankAccount },
                                        ),
                                        NeoTableColumn(
                                            header = "Tgl Bayar",
                                            width = 108.dp,
                                            isMono = true,
                                            value = { it.paidDate },
                                        ),
                                        NeoTableColumn(
                                            header = "Catatan",
                                            width = 200.dp,
                                            value = { it.notes },
                                        ),
                                    )
                                }
                                NeoDataTableCard(
                                    items = filteredPayments,
                                    columns = columns,
                                    onRowClick = { editingPaymentSheet = it },
                                    testTagPrefix = "team_payments",
                                    tableTitle = "Tabel Pembayaran Honor Tim",
                                )
                            } else {
                                NeoGroupedCard {
                                    filteredPayments.forEachIndexed { idx, payment ->
                                        TeamPaymentRow(
                                            payment = payment,
                                            amountsHidden = amountsHidden,
                                            onClick = { editingPaymentSheet = payment },
                                            testTag = "team_payment_row_$idx",
                                        )
                                        if (idx < filteredPayments.lastIndex) {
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

                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            NeoFullWidthSoftButton(
                                text = "Tambah Pembayaran Honor",
                                icon = Icons.Rounded.Add,
                                onClick = { showCreatePaymentSheet = true },
                                testTag = "add_team_payment_button",
                            )
                        }
                    }
                }
                }

                ScrollToTopPillButton(
                    visible = isTeamScrolled,
                    onClick = {
                        teamCoroutineScope.launch {
                            teamListState.animateScrollToItem(0)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                )
            }
        }
    }

    if (showCreatePaymentSheet || editingPaymentSheet != null) {
        TeamPaymentEditorSheet(
            initialPayment = editingPaymentSheet,
            members = members,
            orders = orders,
            cards = cards,
            pockets = pockets,
            isSaving = isSaving,
            onDismiss = {
                showCreatePaymentSheet = false
                editingPaymentSheet = null
            },
            onSave = { payment, syncToFinance ->
                onSaveTeamPayment(payment, syncToFinance)
                showCreatePaymentSheet = false
                editingPaymentSheet = null
            },
            onDelete = if (editingPaymentSheet != null) {
                {
                    val target = editingPaymentSheet!!
                    editingPaymentSheet = null
                    paymentToDelete = target
                }
            } else {
                null
            },
        )
    }

    paymentToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { paymentToDelete = null },
            title = { Text("Hapus Pembayaran Honor?") },
            text = { Text("Catatan honor untuk ${target.memberName} sebesar ${formatIdr(target.amount)} akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTeamPayment(target)
                        paymentToDelete = null
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { paymentToDelete = null }) { Text("Batal") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamMemberDetailScreen(
    member: StudioTeamMember,
    assignedOrders: List<StudioOrder>,
    memberPayments: List<StudioTeamPayment>,
    allMembers: List<StudioTeamMember>,
    allOrders: List<StudioOrder>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    amountsHidden: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onEditMember: (StudioTeamMember) -> Unit,
    onDeleteMember: (StudioTeamMember) -> Unit,
    onOpenOrder: (StudioOrder) -> Unit,
    onSaveTeamPayment: (StudioTeamPayment, syncExpenseToFinance: Boolean) -> Unit,
    onDeleteTeamPayment: (StudioTeamPayment) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<StudioTeamPayment?>(null) }

    val mask: (Long) -> String = { amount ->
        if (amountsHidden) "IDR. •••••••" else formatIdr(amount)
    }

    val (catBg, catTint) = categoryColors(member.category)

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
                title = member.name,
                subtitle = "${member.role} · ${member.category}",
                onBack = onBack,
                trailingActionIcon = Icons.Outlined.Edit,
                trailingActionContentDescription = "Edit data tim atau vendor",
                onTrailingAction = { onEditMember(member) },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TeamAvatarBadge(
                                name = member.name,
                                photoUri = member.photoUri,
                                bgColor = catBg,
                                tintColor = catTint,
                                size = 56.dp,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = member.role,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = catBg,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = member.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = catTint,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = neoDividerColor())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Pembayaran Standar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (member.defaultFee > 0L) mask(member.defaultFee) else "Belum diatur",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = if (member.category == "Vendor") "Pihak Ketiga" else "Pembayaran Honor",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Catat Honor",
                                    icon = Icons.Outlined.Payments,
                                    isPrimaryDark = true,
                                    testTag = "team_detail_pay_action",
                                    onClick = { showPaymentSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Edit Data",
                                    icon = Icons.Outlined.Edit,
                                    accentColor = NeoBlue,
                                    testTag = "team_detail_edit_action",
                                    onClick = { onEditMember(member) },
                                ),
                                NeoQuickAction(
                                    label = "Hapus",
                                    icon = Icons.Outlined.DeleteOutline,
                                    accentColor = NeoRed,
                                    testTag = "team_detail_delete_action",
                                    onClick = { showDeleteDialog = true },
                                ),
                            ),
                        )
                    }
                }

                NeoSectionHeader(title = "Kontak & Rekening")
                NeoGroupedCard {
                    TeamDetailInfoRow(Icons.Outlined.Phone, "Nomor Telepon", member.phone)
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = neoDividerColor(),
                    )
                    TeamDetailInfoRow(
                        Icons.Outlined.Email,
                        "Email",
                        member.email.ifBlank { "Tidak dicantumkan" },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = neoDividerColor(),
                    )
                    TeamDetailInfoRow(
                        Icons.Outlined.AccountBalance,
                        "Nomor Rekening",
                        member.bankAccount.ifBlank { "Belum diatur" },
                    )
                    if (member.notes.isNotBlank()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = neoDividerColor(),
                        )
                        TeamDetailInfoRow(Icons.Outlined.Badge, "Catatan", member.notes)
                    }
                }

                NeoSectionHeader(
                    title = "Acara Pernikahan Terjadwal",
                    trailingText = "${assignedOrders.size} acara",
                )
                NeoGroupedCard {
                    if (assignedOrders.isEmpty()) {
                        Text(
                            text = "Belum ditugaskan ke acara pernikahan. Tugaskan melalui halaman Detail Pesanan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        assignedOrders.forEachIndexed { idx, order ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable { onOpenOrder(order) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Event,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = order.eventName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${order.eventDate.ifBlank { "Tanggal TBD" }} · ${order.city}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            if (idx < assignedOrders.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = neoDividerColor(),
                                )
                            }
                        }
                    }
                }

                NeoSectionHeader(
                    title = "Riwayat & Jadwal Honor",
                    trailingText = "${memberPayments.size} catatan",
                )
                NeoGroupedCard {
                    if (memberPayments.isEmpty()) {
                        Text(
                            text = "Belum ada catatan pembayaran honor untuk ${member.name}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        memberPayments.forEachIndexed { idx, payment ->
                            TeamPaymentRow(
                                payment = payment,
                                amountsHidden = amountsHidden,
                                onClick = { editingPayment = payment },
                                testTag = "member_detail_payment_$idx",
                            )
                            if (idx < memberPayments.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = neoDividerColor(),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showPaymentSheet || editingPayment != null) {
        val defaultNewPayment = remember(member, assignedOrders) {
            val firstOrder = assignedOrders.firstOrNull()
            StudioTeamPayment(
                memberId = member.id,
                memberName = member.name,
                memberRole = member.role,
                memberCategory = member.category,
                orderId = firstOrder?.id ?: "",
                orderNumber = firstOrder?.orderNumber ?: "",
                eventName = firstOrder?.eventName ?: "",
                eventDate = firstOrder?.eventDate ?: "",
                amount = member.defaultFee,
                bankAccount = member.bankAccount,
                status = "Belum Dibayar",
                paidDate = todayFormattedDate(),
            )
        }
        TeamPaymentEditorSheet(
            initialPayment = editingPayment ?: defaultNewPayment,
            members = allMembers,
            orders = allOrders,
            cards = cards,
            pockets = pockets,
            isSaving = isSaving,
            onDismiss = {
                showPaymentSheet = false
                editingPayment = null
            },
            onSave = { payment, syncToFinance ->
                onSaveTeamPayment(payment, syncToFinance)
                showPaymentSheet = false
                editingPayment = null
            },
            onDelete = if (editingPayment != null) {
                {
                    onDeleteTeamPayment(editingPayment!!)
                    editingPayment = null
                }
            } else {
                null
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Tim / Vendor?") },
            text = { Text("${member.name} akan dihapus dari daftar tim & penugasan acara.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteMember(member)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamPaymentEditorSheet(
    initialPayment: StudioTeamPayment?,
    members: List<StudioTeamMember>,
    orders: List<StudioOrder>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudioTeamPayment, syncExpenseToFinance: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val firstMember = members.firstOrNull()
    var selectedMemberId by remember(initialPayment, members) {
        mutableStateOf(
            initialPayment?.memberId?.takeIf { id -> members.any { it.id == id } }
                ?: firstMember?.id
                ?: "",
        )
    }
    val selectedMember = members.firstOrNull { it.id == selectedMemberId }

    var selectedOrderId by remember(initialPayment) {
        mutableStateOf(initialPayment?.orderId ?: "")
    }
    val selectedOrder = orders.firstOrNull { it.id == selectedOrderId }

    var amountText by remember(initialPayment, selectedMemberId) {
        val initialAmt = initialPayment?.amount?.takeIf { it > 0L } ?: selectedMember?.defaultFee ?: 0L
        mutableStateOf(if (initialAmt > 0L) initialAmt.toString() else "")
    }
    var status by remember(initialPayment) {
        mutableStateOf(initialPayment?.status?.ifBlank { "Belum Dibayar" } ?: "Belum Dibayar")
    }
    var selectedPocketId by remember(initialPayment, pockets) {
        val defaultPkt = initialPayment?.sourcePocketId?.takeIf { it.isNotBlank() }
            ?: pockets.firstOrNull { it.id == "pkt_tim" }?.id
            ?: ""
        mutableStateOf(defaultPkt)
    }
    var selectedCardId by remember(initialPayment, cards, pockets, selectedPocketId) {
        val defaultCard = initialPayment?.sourceCardId?.takeIf { it.isNotBlank() }
            ?: pockets.firstOrNull { it.id == selectedPocketId }?.linkedCardId
            ?: cards.firstOrNull()?.id
            ?: ""
        mutableStateOf(defaultCard)
    }
    var paymentMethod by remember(initialPayment, selectedCardId, selectedPocketId, cards, pockets) {
        val existingLabel = initialPayment?.paymentMethod?.takeIf { it.isNotBlank() }
        val resolved = existingLabel ?: run {
            val c = cards.firstOrNull { it.id == selectedCardId }
            val p = pockets.firstOrNull { it.id == selectedPocketId }
            when {
                c != null && p != null -> "${c.bankName} · ${p.name}"
                p != null -> p.name
                c != null -> c.bankName
                else -> "BANK JAGO"
            }
        }
        mutableStateOf(resolved)
    }
    var bankAccount by remember(initialPayment, selectedMemberId) {
        mutableStateOf(
            initialPayment?.bankAccount?.ifBlank { selectedMember?.bankAccount ?: "" }
                ?: selectedMember?.bankAccount
                ?: "",
        )
    }
    var paidDate by remember(initialPayment) {
        mutableStateOf(initialPayment?.paidDate?.ifBlank { todayFormattedDate() } ?: todayFormattedDate())
    }
    var notes by remember(initialPayment) { mutableStateOf(initialPayment?.notes ?: "") }
    var syncToFinance by remember(initialPayment) {
        mutableStateOf(initialPayment == null || initialPayment.id.isBlank())
    }

    val memberLabels = remember(members) {
        members.map { "${it.name} (${it.role})" }
    }
    val selectedMemberLabel = selectedMember?.let { "${it.name} (${it.role})" }
        ?: (initialPayment?.memberName?.ifBlank { "Pilih Tim / Vendor" } ?: "Pilih Tim / Vendor")

    val orderOptions = remember(orders) {
        listOf("Tanpa keterkaitan acara") + orders.map { "${it.orderNumber} · ${it.eventName}" }
    }
    val selectedOrderLabel = selectedOrder?.let { "${it.orderNumber} · ${it.eventName}" } ?: "Tanpa keterkaitan acara"

    val amountVal = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initialPayment?.id.isNullOrBlank()) "Catat Pembayaran Honor" else "Sesuaikan Pembayaran Honor",
                style = MaterialTheme.typography.headlineSmall,
            )

            if (members.isNotEmpty()) {
                NeoDropdownField(
                    label = "Tim / Freelance / Vendor *",
                    selectedValue = selectedMemberLabel,
                    options = memberLabels,
                    onSelected = { label ->
                        val picked = members.firstOrNull { "${it.name} (${it.role})" == label }
                        if (picked != null) {
                            selectedMemberId = picked.id
                            if (picked.defaultFee > 0L) {
                                amountText = picked.defaultFee.toString()
                            }
                            if (picked.bankAccount.isNotBlank()) {
                                bankAccount = picked.bankAccount
                            }
                        }
                    },
                    testTag = "team_payment_member_dropdown",
                )
            }

            NeoDropdownField(
                label = "Acara Pernikahan (Opsional)",
                selectedValue = selectedOrderLabel,
                options = orderOptions,
                onSelected = { label ->
                    selectedOrderId = if (label == "Tanpa keterkaitan acara") {
                        ""
                    } else {
                        orders.firstOrNull { "${it.orderNumber} · ${it.eventName}" == label }?.id ?: ""
                    }
                },
                testTag = "team_payment_order_dropdown",
            )

            NeoFormTextField(
                label = "Nominal Pembayaran / Honor (IDR) *",
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                placeholder = "1200000",
                helperText = if (amountVal > 0L) "${formatIdr(amountVal)} · Dapat disesuaikan dari nominal standar" else null,
                keyboardType = KeyboardType.Number,
                testTag = "team_payment_amount_input",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    NeoDropdownField(
                        label = "Status Pembayaran",
                        selectedValue = status,
                        options = StudioCatalogConstants.teamPaymentStatuses,
                        onSelected = { status = it },
                        testTag = "team_payment_status_dropdown",
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    NeoDropdownField(
                        label = "Metode Transfer",
                        selectedValue = paymentMethod,
                        options = StudioCatalogConstants.paymentMethods,
                        onSelected = { paymentMethod = it },
                        testTag = "team_payment_method_dropdown",
                    )
                }
            }

            NeoFormTextField(
                label = "Nomor Rekening Tujuan",
                value = bankAccount,
                onValueChange = { bankAccount = it },
                placeholder = "BCA / Mandiri tujuan transfer",
                testTag = "team_payment_bank_input",
            )

            if (status == "Lunas") {
                NeoDateField(
                    label = "Tanggal Dibayar",
                    value = paidDate,
                    onValueChange = { paidDate = it },
                    testTag = "team_payment_date_input",
                )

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
                            text = "Catat otomatis ke Keuangan & potong Saldo Kartu/Kantong",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (syncToFinance && (cards.isNotEmpty() || pockets.isNotEmpty())) {
                    if (cards.isNotEmpty()) {
                        val cardOptions = cards.map { "${it.bankName} (${it.category} · ${formatRp(it.balance)})" }
                        val selectedCard = cards.firstOrNull { it.id == selectedCardId }
                        val selectedCardLabel = selectedCard?.let {
                            "${it.bankName} (${it.category} · ${formatRp(it.balance)})"
                        } ?: cardOptions.first()

                        NeoDropdownField(
                            label = "Sumber Kartu (Bank / Tunai)",
                            selectedValue = selectedCardLabel,
                            options = cardOptions,
                            onSelected = { chosen ->
                                val idx = cardOptions.indexOf(chosen)
                                if (idx in cards.indices) {
                                    val picked = cards[idx]
                                    selectedCardId = picked.id
                                    val pkt = pockets.firstOrNull { it.id == selectedPocketId }
                                    paymentMethod = if (pkt != null) "${picked.bankName} · ${pkt.name}" else picked.bankName
                                }
                            },
                            testTag = "team_payment_card_dropdown",
                        )
                    }

                    if (pockets.isNotEmpty()) {
                        val pocketOptions = listOf("Langsung dari Kartu (Tanpa Kantong)") +
                            pockets.map { "${it.name} (${formatRp(it.balance)})" }
                        val selectedPocket = pockets.firstOrNull { it.id == selectedPocketId }
                        val selectedPocketLabel = selectedPocket?.let {
                            "${it.name} (${formatRp(it.balance)})"
                        } ?: "Langsung dari Kartu (Tanpa Kantong)"

                        NeoDropdownField(
                            label = "Ambil dari Kantong (Opsional)",
                            selectedValue = selectedPocketLabel,
                            options = pocketOptions,
                            onSelected = { chosen ->
                                val idx = pocketOptions.indexOf(chosen) - 1
                                if (idx in pockets.indices) {
                                    val picked = pockets[idx]
                                    selectedPocketId = picked.id
                                    if (picked.linkedCardId.isNotBlank()) {
                                        selectedCardId = picked.linkedCardId
                                    }
                                    val cObj = cards.firstOrNull { it.id == selectedCardId }
                                    paymentMethod = if (cObj != null) "${cObj.bankName} · ${picked.name}" else picked.name
                                } else {
                                    selectedPocketId = ""
                                    val cObj = cards.firstOrNull { it.id == selectedCardId }
                                    if (cObj != null) paymentMethod = cObj.bankName
                                }
                            },
                            testTag = "team_payment_pocket_dropdown",
                        )
                    }
                }
            }

            NeoFormTextField(
                label = "Catatan Honor (Opsional)",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Misal: Bonus lembur / transport luar kota",
                testTag = "team_payment_notes_input",
            )

            Button(
                onClick = {
                    val m = selectedMember
                    onSave(
                        StudioTeamPayment(
                            id = initialPayment?.id ?: "",
                            memberId = m?.id ?: initialPayment?.memberId.orEmpty(),
                            memberName = m?.name ?: initialPayment?.memberName.orEmpty(),
                            memberRole = m?.role ?: initialPayment?.memberRole.orEmpty(),
                            memberCategory = m?.category ?: initialPayment?.memberCategory ?: "Tim Internal",
                            orderId = selectedOrder?.id ?: "",
                            orderNumber = selectedOrder?.orderNumber ?: "",
                            eventName = selectedOrder?.eventName ?: "",
                            eventDate = selectedOrder?.eventDate ?: "",
                            amount = amountVal,
                            status = status,
                            paymentMethod = paymentMethod,
                            sourceCardId = if (status == "Lunas" && syncToFinance) selectedCardId else "",
                            sourcePocketId = if (status == "Lunas" && syncToFinance) selectedPocketId else "",
                            bankAccount = bankAccount.trim(),
                            paidDate = if (status == "Lunas") paidDate else "",
                            notes = notes.trim(),
                            createdAt = initialPayment?.createdAt ?: System.currentTimeMillis(),
                        ),
                        status == "Lunas" && syncToFinance,
                    )
                },
                enabled = !isSaving && (selectedMember != null || !initialPayment?.memberName.isNullOrBlank()) && amountVal > 0L,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_team_payment_button"),
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan Pembayaran Honor")
            }

            if (onDelete != null) {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Hapus Catatan Honor", color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TeamMemberListRow(
    member: StudioTeamMember,
    assignedEventCount: Int,
    amountsHidden: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val (bg, tint) = categoryColors(member.category)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TeamAvatarBadge(
            name = member.name,
            photoUri = member.photoUri,
            bgColor = bg,
            tintColor = tint,
            size = 40.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = member.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = member.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = when {
                    amountsHidden -> "IDR. •••••"
                    member.defaultFee > 0L -> formatIdr(member.defaultFee)
                    else -> "Honor Opsional"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (assignedEventCount > 0) "$assignedEventCount acara" else member.phone,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun TeamPaymentRow(
    payment: StudioTeamPayment,
    amountsHidden: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val (bg, tint) = categoryColors(payment.memberCategory)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Payments,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = payment.memberName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = payment.eventName.ifBlank { payment.memberRole },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (amountsHidden) "IDR. •••••" else formatIdr(payment.amount),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusDotText(status = payment.status)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun TeamAvatarBadge(
    name: String,
    photoUri: String,
    bgColor: Color,
    tintColor: Color,
    size: androidx.compose.ui.unit.Dp,
) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = "Foto profil $name",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape),
        )
    } else {
        val initials = remember(name) {
            name.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifBlank { "TM" }
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = tintColor,
            )
        }
    }
}

@Composable
private fun TeamDetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun categoryColors(category: String): Pair<Color, Color> = when (category) {
    "Tim Internal", "Karyawan" -> NeoEmerald to Color.White
    "Freelance" -> NeoViolet to Color.White
    "Vendor" -> NeoAmber to Color.White
    else -> NeoBlue to Color.White
}
