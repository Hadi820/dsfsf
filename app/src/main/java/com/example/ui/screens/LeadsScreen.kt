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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioLead
import com.example.data.model.StudioProfile
import com.example.data.model.buildPublicInquiryLink
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.NeoButtonSize
import com.example.ui.components.NeoConfirmDialog
import com.example.ui.components.NeoDataTableCard
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoOutlineButton
import com.example.ui.components.NeoPrimaryButton
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSecondaryButton
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDanger
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoInputBorder
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoSecondary
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.viewmodel.UiState

@Composable
fun LeadsListScreen(
    leadsState: UiState<List<StudioLead>>,
    profile: StudioProfile = StudioProfile(),
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddLeadClick: () -> Unit,
    onOpenLeadDetail: (StudioLead) -> Unit,
    onQuickNewOrder: () -> Unit,
    onOpenPublicForm: () -> Unit = {},
    onOpenShareTemplates: (StudioLead?) -> Unit = {},
    onFeedback: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val publicInquiryUrl = remember(profile) { buildPublicInquiryLink(profile) }
    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()

    val leads = (leadsState as? UiState.Success)?.data.orEmpty()
    var selectedStageFilter by remember { mutableStateOf("Semua") }
    var selectedSourceFilter by remember { mutableStateOf("Semua") }
    var selectedEventTypeFilter by remember { mutableStateOf("Semua") }
    var selectedCityFilter by remember { mutableStateOf("Semua") }
    var isTableView by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val sourceOptions = remember(leads) {
        listOf("Semua") + (StudioCatalogConstants.leadSources + leads.map { it.source.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val eventTypeOptions = remember(leads) {
        listOf("Semua") + (StudioCatalogConstants.eventTypes + leads.map { it.eventType.trim() }.filter { it.isNotBlank() }).distinct()
    }
    val cityOptions = remember(leads) {
        listOf("Semua") + leads.map { it.city.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val hasActiveFilter = selectedStageFilter != "Semua" ||
        selectedSourceFilter != "Semua" ||
        selectedEventTypeFilter != "Semua" ||
        selectedCityFilter != "Semua" ||
        searchQuery.isNotBlank()

    val resetAllFilters = {
        selectedStageFilter = "Semua"
        selectedSourceFilter = "Semua"
        selectedEventTypeFilter = "Semua"
        selectedCityFilter = "Semua"
        searchQuery = ""
    }

    val filteredLeads = remember(
        leads,
        selectedStageFilter,
        selectedSourceFilter,
        selectedEventTypeFilter,
        selectedCityFilter,
        searchQuery,
    ) {
        leads.filter { lead ->
            val matchesStage = selectedStageFilter == "Semua" || lead.stage == selectedStageFilter
            val matchesSource = selectedSourceFilter == "Semua" || lead.source.equals(selectedSourceFilter, ignoreCase = true)
            val matchesEventType = selectedEventTypeFilter == "Semua" || lead.eventType.equals(selectedEventTypeFilter, ignoreCase = true)
            val matchesCity = selectedCityFilter == "Semua" || lead.city.trim().equals(selectedCityFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                lead.name.lowercase().contains(q) ||
                lead.phone.lowercase().contains(q) ||
                lead.city.lowercase().contains(q) ||
                lead.eventType.lowercase().contains(q) ||
                lead.source.lowercase().contains(q) ||
                lead.notes.lowercase().contains(q)
            matchesStage && matchesSource && matchesEventType && matchesCity && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            NeoTopGreetingHeader(
                badgeText = "${leads.size} Inquiry",
                greetingTitle = "Inquiry Leads",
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

        item {
            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari nama, WhatsApp, lokasi, sumber...",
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
                    shape = RoundedCornerShape(9.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NeoSurface,
                        unfocusedContainerColor = NeoSurface,
                        focusedBorderColor = NeoPrimary,
                        unfocusedBorderColor = NeoInputBorder,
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
                // Minimalist Quick Action Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NeoPrimaryButton(
                            text = "Tambah Inquiry",
                            leadingIcon = Icons.Rounded.Add,
                            size = NeoButtonSize.LARGE,
                            fillMaxWidth = true,
                            testTag = "add_lead_button",
                            modifier = Modifier.weight(1f),
                            onClick = onAddLeadClick,
                        )

                        NeoOutlineButton(
                            text = "Form Publik",
                            leadingIcon = Icons.Outlined.OpenInNew,
                            size = NeoButtonSize.LARGE,
                            fillMaxWidth = true,
                            testTag = "open_public_inquiry_form_button",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPublicForm,
                        )

                        Surface(
                            onClick = { onOpenShareTemplates(null) },
                            shape = RoundedCornerShape(10.dp),
                            color = NeoSecondary,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("leads_chat_templates_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = "Chat Template",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Slim Public Link Strip (1 line)
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = neoControlBorder(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = NeoViolet,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = publicInquiryUrl.removePrefix("https://"),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(publicInquiryUrl))
                                    onFeedback("Link form inquiry disalin.")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("copy_public_inquiry_link_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin link form",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val shareText = "Halo Kak! Silakan isi form inquiry $brandTitle:\n$publicInquiryUrl"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Bagikan Link Form Inquiry"))
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("share_public_inquiry_link_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Bagikan link form",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }

                // Inline Stage Filter Chips + Facet Dropdown Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val filterOptions = remember(leads) {
                            val stages = listOf("Semua", "Baru", "Dihubungi", "Survey / Meet", "Penawaran", "Deal", "Batal")
                            stages.filter { it == "Semua" || it == "Baru" || it == "Deal" || leads.any { l -> l.stage == it } }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            filterOptions.forEach { stage ->
                                val count = if (stage == "Semua") leads.size else leads.count { it.stage == stage }
                                NeoFilterChip(
                                    label = if (count > 0 || stage == "Semua") "$stage ($count)" else stage,
                                    selected = selectedStageFilter == stage,
                                    onClick = { selectedStageFilter = stage },
                                    testTag = "leads_stage_filter_${stage.lowercase().replace(" ", "_")}",
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NeoDropdownFilterChip(
                                prefixLabel = "Kategori",
                                selectedValue = selectedEventTypeFilter,
                                options = eventTypeOptions,
                                onSelected = { selectedEventTypeFilter = it },
                                testTag = "leads_filter_event_type",
                            )
                            NeoDropdownFilterChip(
                                prefixLabel = "Sumber",
                                selectedValue = selectedSourceFilter,
                                options = sourceOptions,
                                onSelected = { selectedSourceFilter = it },
                                testTag = "leads_filter_source",
                            )
                            if (cityOptions.size > 1) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Lokasi",
                                    selectedValue = selectedCityFilter,
                                    options = cityOptions,
                                    onSelected = { selectedCityFilter = it },
                                    testTag = "leads_filter_city",
                                )
                            }
                            if (hasActiveFilter) {
                                NeoResetFilterChip(
                                    onClick = resetAllFilters,
                                    testTag = "leads_filter_reset",
                                )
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
                                text = "Data Inquiry Masuk",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${filteredLeads.size} dari ${leads.size} inquiry",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        NeoViewModeToggle(
                            isTableView = isTableView,
                            onToggle = { isTableView = it },
                            testTagPrefix = "leads",
                        )
                    }
                }

                // Leads List / Table
                item {
                    if (filteredLeads.isEmpty()) {
                        NeoEmptyStateCard(
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            title = if (leads.isEmpty()) "Belum ada data inquiry" else "Data tidak ditemukan",
                            message = if (leads.isEmpty()) {
                                "Tap Tambah Inquiry atau bagikan link form publik $brandTitle."
                            } else {
                                "Coba pilih filter tahap, kategori, sumber lain atau ubah pencarian."
                            },
                            actionLabel = if (leads.isEmpty()) "Isi Inquiry" else "Reset Filter",
                            onAction = {
                                if (leads.isEmpty()) {
                                    onAddLeadClick()
                                } else {
                                    resetAllFilters()
                                }
                            },
                            testTag = "empty_add_lead_button",
                        )
                    } else if (isTableView) {
                        val columns = remember {
                            listOf(
                                NeoTableColumn<StudioLead>(
                                    header = "Nama",
                                    width = 148.dp,
                                    isBold = true,
                                    value = { it.name },
                                ),
                                NeoTableColumn(
                                    header = "WhatsApp",
                                    width = 132.dp,
                                    isMono = true,
                                    value = { it.phone },
                                ),
                                NeoTableColumn(
                                    header = "Kategori Acara",
                                    width = 128.dp,
                                    value = { it.eventType },
                                ),
                                NeoTableColumn(
                                    header = "Dari Mana Tahu",
                                    width = 130.dp,
                                    value = { it.source },
                                ),
                                NeoTableColumn(
                                    header = "Lokasi Acara",
                                    width = 152.dp,
                                    value = { it.city },
                                ),
                                NeoTableColumn(
                                    header = "Tanggal Acara",
                                    width = 114.dp,
                                    isMono = true,
                                    value = { it.estimatedDate },
                                ),
                                NeoTableColumn(
                                    header = "Tahap",
                                    width = 112.dp,
                                    isBold = true,
                                    accentColor = { lead ->
                                        when (lead.stage) {
                                            "Deal" -> NeoEmerald
                                            "Penawaran", "Survey / Meet" -> NeoViolet
                                            "Batal" -> NeoRed
                                            else -> NeoWarningDark
                                        }
                                    },
                                    value = { it.stage },
                                ),
                                NeoTableColumn(
                                    header = "Estimasi Budget",
                                    width = 138.dp,
                                    isMono = true,
                                    value = { lead ->
                                        if (lead.estimatedBudget > 0L) formatIdr(lead.estimatedBudget) else "-"
                                    },
                                ),
                                NeoTableColumn(
                                    header = "Catatan",
                                    width = 220.dp,
                                    value = { it.notes },
                                ),
                            )
                        }
                        NeoDataTableCard(
                            items = filteredLeads,
                            columns = columns,
                            onRowClick = onOpenLeadDetail,
                            testTagPrefix = "leads",
                            tableTitle = "Tabel Data Inquiry Leads",
                        )
                    } else {
                        NeoGroupedCard {
                            filteredLeads.forEachIndexed { idx, lead ->
                                val (iconBg, iconTint) = when (lead.stage) {
                                    "Deal" -> NeoEmerald to Color.White
                                    "Penawaran", "Survey / Meet" -> NeoViolet to Color.White
                                    "Batal" -> NeoRed to Color.White
                                    else -> NeoWarningDark to Color.White
                                }
                                val budgetText = if (lead.estimatedBudget > 0L && !amountsHidden) {
                                    "Budget ${formatRp(lead.estimatedBudget)}"
                                } else {
                                    ""
                                }
                                NeoListRowItem(
                                    icon = Icons.Outlined.Person,
                                    iconTint = iconTint,
                                    iconBg = iconBg,
                                    title = lead.name,
                                    badgeText = lead.source,
                                    subtitle = listOf(lead.eventType, lead.city.ifBlank { lead.phone }, budgetText)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    trailingAmount = lead.estimatedDate.ifBlank { null },
                                    statusBadge = lead.stage,
                                    onClick = { onOpenLeadDetail(lead) },
                                    testTag = "lead_row_${idx}",
                                )
                                if (idx < filteredLeads.lastIndex) {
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDetailScreen(
    lead: StudioLead,
    profile: StudioProfile = StudioProfile(),
    onBack: () -> Unit,
    onConvertToOrder: (StudioLead) -> Unit,
    onChangeStage: (String) -> Unit,
    onEditLead: (StudioLead) -> Unit,
    onDeleteLead: (StudioLead) -> Unit,
    onOpenShareTemplate: (StudioLead) -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()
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
                title = "Detail Inquiry",
                subtitle = brandTitle,
                onBack = onBack,
                secondaryActionIcon = Icons.Outlined.Edit,
                secondaryActionContentDescription = "Edit inquiry",
                onSecondaryAction = { onEditLead(lead) },
                trailingActionIcon = Icons.Outlined.DeleteOutline,
                trailingActionContentDescription = "Hapus inquiry",
                onTrailingAction = { showDeleteDialog = true },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Minimalist Header Summary Card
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
                            Text(
                                text = "INQUIRY · $brandTitle",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showStageSheet = true }
                                    .testTag("lead_stage_action"),
                            ) {
                                StatusPillChip(status = lead.stage)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lead.name,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = lead.phone,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NeoPrimaryButton(
                                text = "Buat Pesanan",
                                leadingIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                size = NeoButtonSize.MEDIUM,
                                fillMaxWidth = true,
                                testTag = "lead_convert_action",
                                modifier = Modifier.weight(1f),
                                onClick = { onConvertToOrder(lead) },
                            )

                            NeoSecondaryButton(
                                text = "Kirim Chat",
                                leadingIcon = Icons.AutoMirrored.Rounded.Chat,
                                size = NeoButtonSize.MEDIUM,
                                fillMaxWidth = true,
                                testTag = "lead_send_chat_template_action",
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenShareTemplate(lead) },
                            )
                        }

                        if (lead.phone.isNotBlank()) {
                            Surface(
                                onClick = {
                                    val wa = normalizeWhatsappNumber(lead.phone)
                                    if (wa.isNotBlank()) {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa"))
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = NeoEmerald,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("lead_whatsapp_action"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Hubungi via WhatsApp",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Inquiry Detail Card
                NeoGroupedCard {
                    MinimalInquiryFieldRow(label = "Nama", value = lead.name)
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "WhatsApp", value = lead.phone)
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "Kategori Acara", value = lead.eventType.ifBlank { "-" })
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "Dari mana kamu mengetahui kami", value = lead.source.ifBlank { "-" })
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "Lokasi Acara", value = lead.city.ifBlank { "-" })
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "Tanggal Acara", value = lead.estimatedDate.ifBlank { "-" })
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(
                        label = "Estimasi Budget",
                        value = if (lead.estimatedBudget > 0L) formatIdr(lead.estimatedBudget) else "Belum diisi",
                    )
                    MinimalRowDivider()
                    MinimalInquiryFieldRow(label = "Catatan", value = lead.notes.ifBlank { "-" })
                }

                Spacer(modifier = Modifier.height(20.dp))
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
                    text = "Ubah Status Inquiry",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(4.dp))
                StudioCatalogConstants.leadStages.forEach { stage ->
                    val selected = stage == lead.stage
                    Surface(
                        onClick = {
                            onChangeStage(stage)
                            showStageSheet = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) NeoPrimary else NeoSecondaryBackground,
                        border = if (selected) null else BorderStroke(1.dp, NeoBorder),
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
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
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
        NeoConfirmDialog(
            title = "Hapus Inquiry?",
            message = "Data inquiry ${lead.name} akan dihapus.",
            confirmLabel = "Hapus",
            isDanger = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteLead(lead)
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun MinimalRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        color = neoDividerColor(),
    )
}

@Composable
private fun MinimalInquiryFieldRow(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun InquiryFormFieldsCard(
    brandName: String,
    name: String,
    onNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    eventType: String,
    onEventTypeChange: (String) -> Unit,
    source: String,
    onSourceChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit,
    eventDate: String,
    onEventDateChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
) {
    val eventTypeOptions = remember(eventType) {
        if (eventType.isNotBlank() && eventType !in StudioCatalogConstants.eventTypes) {
            listOf(eventType) + StudioCatalogConstants.eventTypes
        } else {
            StudioCatalogConstants.eventTypes
        }
    }
    val sourceOptions = remember(source) {
        if (source.isNotBlank() && source !in StudioCatalogConstants.leadSources) {
            listOf(source) + StudioCatalogConstants.leadSources
        } else {
            StudioCatalogConstants.leadSources
        }
    }

    NeoGroupedCard {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "INQUIRY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        ),
                        color = NeoViolet,
                    )
                    Text(
                        text = brandName.ifBlank { "VENAPICTURES" }.uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            HorizontalDivider(color = neoDividerColor())

            // 1. Nama
            NeoFormTextField(
                label = "Nama",
                value = name,
                onValueChange = onNameChange,
                placeholder = "Nama Anda",
                testTag = "lead_name_input",
            )

            // 2. WhatsApp
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "WhatsApp",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    placeholder = {
                        Text(
                            text = "812 3456 7890",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = "+62",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(9.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NeoSurface,
                        unfocusedContainerColor = NeoSurface,
                        focusedBorderColor = NeoPrimary,
                        unfocusedBorderColor = NeoInputBorder,
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_phone_input"),
                )
            }

            // 3. Kategori Acara
            NeoDropdownField(
                label = "Kategori Acara",
                selectedValue = eventType,
                options = eventTypeOptions,
                onSelected = onEventTypeChange,
                testTag = "lead_event_type_dropdown",
            )

            // 4. Dari mana kamu mengetahui kami
            NeoDropdownField(
                label = "Dari mana kamu mengetahui kami",
                selectedValue = source,
                options = sourceOptions,
                onSelected = onSourceChange,
                testTag = "lead_source_dropdown",
            )

            // 5. Lokasi Acara
            NeoFormTextField(
                label = "Lokasi Acara",
                value = location,
                onValueChange = onLocationChange,
                placeholder = "Kota / Venue",
                testTag = "lead_city_input",
            )

            // 6. Tanggal Acara
            NeoDateField(
                label = "Tanggal Acara",
                value = eventDate,
                onValueChange = onEventDateChange,
                placeholder = "dd/mm/tttt",
                dateFormatPattern = "dd/MM/yyyy",
                allowClear = true,
                testTag = "lead_estimated_date_input",
            )

            // 7. Catatan
            NeoFormTextField(
                label = "Catatan",
                value = notes,
                onValueChange = onNotesChange,
                placeholder = "Catatan tambahan...",
                singleLine = false,
                minLines = 3,
                testTag = "lead_notes_input",
            )
        }
    }
}

@Composable
fun LeadFormScreen(
    initialLead: StudioLead? = null,
    profile: StudioProfile = StudioProfile(),
    isSaving: Boolean,
    onSave: (StudioLead) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialLead != null && initialLead.id.isNotBlank()

    var name by remember(initialLead) { mutableStateOf(initialLead?.name ?: "") }
    var phone by remember(initialLead) {
        val raw = initialLead?.phone.orEmpty()
        val displayPhone = when {
            raw.startsWith("+62") -> raw.removePrefix("+62").trim()
            raw.startsWith("62") && raw.length > 4 -> raw.removePrefix("62").trim()
            raw.startsWith("0") -> raw.removePrefix("0").trim()
            else -> raw
        }
        mutableStateOf(displayPhone)
    }
    var source by remember(initialLead) { mutableStateOf(initialLead?.source?.ifBlank { "Website" } ?: "Website") }
    val preservedStage = initialLead?.stage?.ifBlank { "Baru" } ?: "Baru"
    var eventType by remember(initialLead) { mutableStateOf(initialLead?.eventType?.ifBlank { "Wedding" } ?: "Wedding") }
    var estimatedDate by remember(initialLead) { mutableStateOf(initialLead?.estimatedDate ?: "") }
    var city by remember(initialLead) { mutableStateOf(initialLead?.city ?: "") }
    var estimatedBudgetText by remember(initialLead) {
        mutableStateOf(
            if ((initialLead?.estimatedBudget ?: 0L) > 0L) initialLead!!.estimatedBudget.toString() else ""
        )
    }
    var notes by remember(initialLead) { mutableStateOf(initialLead?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()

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
                title = if (isEditing) "Edit Inquiry" else "Inquiry Baru",
                subtitle = brandTitle,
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
                InquiryFormFieldsCard(
                    brandName = brandTitle,
                    name = name,
                    onNameChange = { name = it },
                    phone = phone,
                    onPhoneChange = { phone = it },
                    eventType = eventType,
                    onEventTypeChange = { eventType = it },
                    source = source,
                    onSourceChange = { source = it },
                    location = city,
                    onLocationChange = { city = it },
                    eventDate = estimatedDate,
                    onEventDateChange = { estimatedDate = it },
                    notes = notes,
                    onNotesChange = { notes = it },
                )

                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeoFormTextField(
                            label = "Estimasi Budget Klien (Opsional, Rp)",
                            value = estimatedBudgetText,
                            onValueChange = { raw -> estimatedBudgetText = raw.filter { it.isDigit() } },
                            placeholder = "Contoh: 10000000",
                            keyboardType = KeyboardType.Number,
                            testTag = "lead_budget_input",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "5 Jt" to 5_000_000L,
                                "10 Jt" to 10_000_000L,
                                "15 Jt" to 15_000_000L,
                                "25 Jt" to 25_000_000L,
                            ).forEach { (label, presetValue) ->
                                NeoFilterChip(
                                    label = label,
                                    selected = estimatedBudgetText.toLongOrNull() == presetValue,
                                    onClick = { estimatedBudgetText = presetValue.toString() },
                                    testTag = "lead_budget_preset_$presetValue",
                                )
                            }
                        }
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
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                NeoPrimaryButton(
                    text = if (isEditing) "Simpan Perubahan" else "Simpan Inquiry",
                    size = NeoButtonSize.LARGE,
                    enabled = !isSaving,
                    isLoading = isSaving,
                    fillMaxWidth = true,
                    testTag = "save_lead_button",
                    onClick = {
                        validationError = when {
                            name.isBlank() -> "Nama wajib diisi."
                            phone.isBlank() -> "Nomor WhatsApp wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            val cleanDigits = phone.filter { it.isDigit() }
                            val formattedPhone = when {
                                cleanDigits.startsWith("0") -> cleanDigits
                                cleanDigits.startsWith("62") -> "0${cleanDigits.drop(2)}"
                                cleanDigits.isNotBlank() -> "0$cleanDigits"
                                else -> phone.trim()
                            }
                            onSave(
                                StudioLead(
                                    id = initialLead?.id ?: "",
                                    name = name.trim(),
                                    phone = formattedPhone,
                                    source = source,
                                    stage = preservedStage,
                                    eventType = eventType,
                                    estimatedDate = estimatedDate.trim(),
                                    city = city.trim(),
                                    estimatedBudget = estimatedBudgetText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                                    interestedPackage = initialLead?.interestedPackage ?: "",
                                    followUpDate = initialLead?.followUpDate ?: "",
                                    notes = notes.trim(),
                                    createdAt = initialLead?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialLead?.updatedAt ?: System.currentTimeMillis(),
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
