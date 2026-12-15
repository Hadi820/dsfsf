package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioLead
import com.example.data.model.StudioPackage
import com.example.data.model.formatIdr
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoShowcaseCard
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.StatusPillChip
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
fun LeadsListScreen(
    leadsState: UiState<List<StudioLead>>,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddLeadClick: () -> Unit,
    onOpenLeadDetail: (StudioLead) -> Unit,
    onQuickNewOrder: () -> Unit,
) {
    val leads = (leadsState as? UiState.Success)?.data.orEmpty()
    var selectedStageFilter by remember { mutableStateOf("Semua") }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredLeads = remember(leads, selectedStageFilter, searchQuery) {
        leads.filter { lead ->
            val matchesStage = selectedStageFilter == "Semua" || lead.stage == selectedStageFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                lead.name.lowercase().contains(q) ||
                lead.phone.lowercase().contains(q) ||
                lead.city.lowercase().contains(q) ||
                lead.source.lowercase().contains(q) ||
                lead.interestedPackage.lowercase().contains(q)
            matchesStage && matchesQuery
        }
    }

    val activePipelineBudget = remember(leads) {
        leads.filter { it.stage != "Batal" }.sumOf { it.estimatedBudget }
    }
    val newCount = remember(leads) { leads.count { it.stage == "Baru" || it.stage == "Dihubungi" } }
    val negotiationCount = remember(leads) { leads.count { it.stage == "Survey / Meet" || it.stage == "Penawaran" } }
    val dealCount = remember(leads) { leads.count { it.stage == "Deal" } }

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
                badgeText = "${leads.size} Leads",
                greetingTitle = "Leads & Prospek",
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
                            text = "Cari nama prospek, sumber, kota, paket...",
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
                        .testTag("leads_search_input"),
                )
            }
        }

        when (leadsState) {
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
                            text = leadsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }

            is UiState.Success -> {
                // Pipeline Summary Card
                item {
                    NeoGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            LeadMiniStat(label = "Baru / Kontak", count = newCount, color = NeoAmber)
                            LeadMiniStat(label = "Meet / Penawaran", count = negotiationCount, color = NeoViolet)
                            LeadMiniStat(label = "Deal", count = dealCount, color = NeoEmerald)
                        }
                    }
                }

                // Leads List Section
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
                                text = "Pipeline Prospek",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box {
                                NeoFilterChip(
                                    label = selectedStageFilter,
                                    selected = selectedStageFilter != "Semua",
                                    showDropdownArrow = true,
                                    onClick = { filterMenuExpanded = true },
                                    testTag = "leads_stage_filter_chip",
                                )
                                DropdownMenu(
                                    expanded = filterMenuExpanded,
                                    onDismissRequest = { filterMenuExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    (listOf("Semua") + StudioCatalogConstants.leadStages).forEach { stageOption ->
                                        DropdownMenuItem(
                                            text = { Text(stageOption, style = MaterialTheme.typography.bodyMedium) },
                                            onClick = {
                                                selectedStageFilter = stageOption
                                                filterMenuExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = mask(activePipelineBudget),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredLeads.isEmpty()) {
                        NeoEmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            title = if (leads.isEmpty()) "Belum ada data leads" else "Prospek tidak ditemukan",
                            message = if (leads.isEmpty()) {
                                "Catat calon pengantin dari Instagram, WhatsApp, atau Wedding Expo dan pantau tahap follow-up."
                            } else {
                                "Ubah filter tahap atau kata kunci pencarian."
                            },
                            actionLabel = if (leads.isEmpty()) "Tambah Lead Baru" else "Tampilkan Semua Leads",
                            onAction = {
                                if (leads.isEmpty()) {
                                    onAddLeadClick()
                                } else {
                                    selectedStageFilter = "Semua"
                                    searchQuery = ""
                                }
                            },
                            testTag = "empty_add_lead_button",
                        )
                    } else {
                        NeoGroupedCard {
                            filteredLeads.forEachIndexed { idx, lead ->
                                val (iconBg, iconTint) = when (lead.stage) {
                                    "Deal" -> NeoEmerald to Color.White
                                    "Penawaran", "Survey / Meet" -> NeoViolet to Color.White
                                    "Batal" -> NeoRed to Color.White
                                    else -> NeoAmber to Color.White
                                }
                                NeoListRowItem(
                                    icon = Icons.Outlined.Person,
                                    iconTint = iconTint,
                                    iconBg = iconBg,
                                    title = lead.name,
                                    badgeText = lead.source,
                                    subtitle = "${lead.eventType} · ${lead.city.ifBlank { lead.phone }}",
                                    trailingAmount = mask(lead.estimatedBudget),
                                    statusBadge = lead.stage,
                                    onClick = { onOpenLeadDetail(lead) },
                                    testTag = "lead_row_${idx}",
                                )
                                if (idx < filteredLeads.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    NeoFullWidthSoftButton(
                        text = "Tambah Lead Baru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddLeadClick,
                        testTag = "add_lead_button",
                    )
                }

                item {
                    NeoShowcaseCard(
                        title = "Konversi Prospek ke Pesanan",
                        subtitle = "Buka detail lead lalu tekan Konversi untuk membuat profil klien dan pesanan otomatis.",
                        buttonLabel = "Buat Pesanan",
                        onAction = onQuickNewOrder,
                        imageResId = R.drawable.img_pkg_wedding,
                        imageContentDescription = "Ilustrasi wedding glasshouse",
                    )
                }
            }
        }
    }
}

@Composable
private fun LeadMiniStat(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDetailScreen(
    lead: StudioLead,
    onBack: () -> Unit,
    onConvertToOrder: (StudioLead) -> Unit,
    onChangeStage: (String) -> Unit,
    onEditLead: (StudioLead) -> Unit,
    onDeleteLead: (StudioLead) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showStageSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                title = lead.name,
                subtitle = "Lead · ${lead.source}",
                onBack = onBack,
                trailingActionIcon = Icons.Outlined.Edit,
                trailingActionContentDescription = "Edit prospek",
                onTrailingAction = { onEditLead(lead) },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero Budget & Stage Card
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Estimasi Budget",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            StatusPillChip(status = lead.stage)
                        }

                        Text(
                            text = formatIdr(lead.estimatedBudget),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Paket diminati",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = lead.interestedPackage.ifBlank { "Belum dipilih" },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Jadwal Follow-Up",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = lead.followUpDate.ifBlank { "Belum dijadwalkan" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Konversi",
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    isPrimaryDark = true,
                                    testTag = "lead_convert_action",
                                    onClick = { onConvertToOrder(lead) },
                                ),
                                NeoQuickAction(
                                    label = "Ubah Tahap",
                                    icon = Icons.Outlined.TrackChanges,
                                    testTag = "lead_stage_action",
                                    onClick = { showStageSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Edit Data",
                                    icon = Icons.Outlined.Edit,
                                    testTag = "lead_edit_action",
                                    onClick = { onEditLead(lead) },
                                ),
                            ),
                        )
                    }
                }

                NeoSectionHeader(title = "Detail Kontak & Acara")
                NeoGroupedCard {
                    LeadDetailRow(
                        icon = Icons.Outlined.Phone,
                        label = "WhatsApp / Instagram",
                        value = listOf(lead.phone, lead.instagram).filter { it.isNotBlank() }.joinToString(" · "),
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                    LeadDetailRow(
                        icon = Icons.Outlined.Event,
                        label = "Acara & Perkiraan Tanggal",
                        value = "${lead.eventType} · ${lead.estimatedDate.ifBlank { "Belum ditentukan" }}",
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                    LeadDetailRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Kota / Wilayah",
                        value = lead.city.ifBlank { "-" },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                    LeadDetailRow(
                        icon = Icons.Outlined.Campaign,
                        label = "Sumber Prospek",
                        value = lead.source,
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                    LeadDetailRow(
                        icon = Icons.AutoMirrored.Outlined.Notes,
                        label = "Catatan Prospek",
                        value = lead.notes.ifBlank { "-" },
                    )
                }

                Surface(
                    onClick = { showDeleteDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = NeoRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("lead_delete_action"),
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
                            text = "Hapus Prospek",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showStageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStageSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Pilih Tahap Pipeline",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(4.dp))
                StudioCatalogConstants.leadStages.forEach { stage ->
                    val selected = stage == lead.stage
                    Surface(
                        onClick = {
                            onChangeStage(stage)
                            showStageSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else neoSoftMutedColor(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stage,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Prospek?") },
            text = { Text("Prospek ${lead.name} akan dihapus dari pipeline Leads.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteLead(lead)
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
private fun LeadDetailRow(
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
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun LeadFormScreen(
    initialLead: StudioLead? = null,
    packages: List<StudioPackage>,
    isSaving: Boolean,
    onSave: (StudioLead) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialLead != null && initialLead.id.isNotBlank()

    var name by remember(initialLead) { mutableStateOf(initialLead?.name ?: "") }
    var phone by remember(initialLead) { mutableStateOf(initialLead?.phone ?: "") }
    var instagram by remember(initialLead) { mutableStateOf(initialLead?.instagram ?: "") }
    var source by remember(initialLead) { mutableStateOf(initialLead?.source?.ifBlank { "Instagram" } ?: "Instagram") }
    var stage by remember(initialLead) { mutableStateOf(initialLead?.stage?.ifBlank { "Baru" } ?: "Baru") }
    var eventType by remember(initialLead) { mutableStateOf(initialLead?.eventType?.ifBlank { "Wedding" } ?: "Wedding") }
    var estimatedDate by remember(initialLead) { mutableStateOf(initialLead?.estimatedDate ?: "") }
    var city by remember(initialLead) { mutableStateOf(initialLead?.city ?: "") }
    var interestedPackage by remember(initialLead) { mutableStateOf(initialLead?.interestedPackage ?: "") }
    var estimatedBudgetText by remember(initialLead) {
        mutableStateOf((initialLead?.estimatedBudget ?: 0L).toString())
    }
    var followUpDate by remember(initialLead) { mutableStateOf(initialLead?.followUpDate ?: "") }
    var notes by remember(initialLead) { mutableStateOf(initialLead?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedBudget = estimatedBudgetText.filter { it.isDigit() }.toLongOrNull() ?: 0L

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
                title = if (isEditing) "Edit Lead" else "Tambah Lead Baru",
                subtitle = "Pipeline Prospek",
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NeoSectionHeader(title = "Informasi Calon Klien")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Nama Calon Klien / Pasangan *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Contoh: Salsa & Bagas",
                            testTag = "lead_name_input",
                        )

                        NeoFormTextField(
                            label = "Nomor WhatsApp *",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "08123456789",
                            keyboardType = KeyboardType.Phone,
                            testTag = "lead_phone_input",
                        )

                        NeoFormTextField(
                            label = "Instagram",
                            value = instagram,
                            onValueChange = { instagram = it },
                            placeholder = "@username",
                            testTag = "lead_instagram_input",
                        )

                        NeoDropdownField(
                            label = "Sumber Lead",
                            selectedValue = source,
                            options = StudioCatalogConstants.leadSources,
                            onSelected = { source = it },
                            testTag = "lead_source_dropdown",
                        )

                        NeoDropdownField(
                            label = "Tahap Pipeline",
                            selectedValue = stage,
                            options = StudioCatalogConstants.leadStages,
                            onSelected = { stage = it },
                            testTag = "lead_stage_dropdown",
                        )

                        NeoDropdownField(
                            label = "Jenis Acara",
                            selectedValue = eventType,
                            options = StudioCatalogConstants.eventTypes,
                            onSelected = { eventType = it },
                            testTag = "lead_event_type_dropdown",
                        )

                        NeoDateField(
                            label = "Perkiraan Tanggal Acara",
                            value = estimatedDate,
                            onValueChange = { estimatedDate = it },
                            allowClear = true,
                            testTag = "lead_estimated_date_input",
                        )

                        NeoFormTextField(
                            label = "Kota / Lokasi",
                            value = city,
                            onValueChange = { city = it },
                            placeholder = "Contoh: Jakarta",
                            testTag = "lead_city_input",
                        )

                        if (packages.isNotEmpty()) {
                            val packageOptions = listOf("Belum dipilih") + packages.map { it.name }
                            NeoDropdownField(
                                label = "Paket Diminati",
                                selectedValue = interestedPackage.ifBlank { "Belum dipilih" },
                                options = packageOptions,
                                onSelected = { chosen ->
                                    if (chosen == "Belum dipilih") {
                                        interestedPackage = ""
                                    } else {
                                        interestedPackage = chosen
                                        val matched = packages.firstOrNull { it.name == chosen }
                                        if (matched != null && parsedBudget == 0L) {
                                            estimatedBudgetText = matched.price.toString()
                                        }
                                    }
                                },
                                testTag = "lead_package_dropdown",
                            )
                        }

                        NeoFormTextField(
                            label = "Estimasi Budget (Rp)",
                            value = estimatedBudgetText,
                            onValueChange = { estimatedBudgetText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            helperText = "Estimasi nilai: ${formatIdr(parsedBudget)}",
                            keyboardType = KeyboardType.Number,
                            testTag = "lead_budget_input",
                        )

                        NeoDateField(
                            label = "Jadwal Follow-Up",
                            value = followUpDate,
                            onValueChange = { followUpDate = it },
                            allowClear = true,
                            testTag = "lead_followup_date_input",
                        )

                        NeoFormTextField(
                            label = "Catatan Prospek",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Kebutuhan khusus, konsep, atau hasil diskusi awal",
                            singleLine = false,
                            minLines = 3,
                            testTag = "lead_notes_input",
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
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                Button(
                    onClick = {
                        validationError = when {
                            name.isBlank() -> "Nama calon klien wajib diisi."
                            phone.isBlank() -> "Nomor WhatsApp wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            onSave(
                                StudioLead(
                                    id = initialLead?.id ?: "",
                                    name = name,
                                    phone = phone,
                                    instagram = instagram,
                                    source = source,
                                    stage = stage,
                                    eventType = eventType,
                                    estimatedDate = estimatedDate,
                                    city = city,
                                    estimatedBudget = parsedBudget,
                                    interestedPackage = interestedPackage,
                                    followUpDate = followUpDate,
                                    notes = notes,
                                    createdAt = initialLead?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialLead?.updatedAt ?: System.currentTimeMillis(),
                                )
                            )
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_lead_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Lead" else "Simpan Lead Baru",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
