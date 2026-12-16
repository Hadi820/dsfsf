package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PackagePriceOption
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.buildPublicPackagesLink
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.ui.components.NeoDataTableCard
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoDropdownFilterChip
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoPhotoPickerField
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.components.PackageCoverImage
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoMetallicInkPrimary
import com.example.ui.theme.NeoMetallicInkSecondary
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoSealAmber
import com.example.ui.theme.NeoSealCoral
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftBorderColorFor
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.theme.neoSoftTintFor
import com.example.ui.viewmodel.UiState
import java.util.UUID

@Composable
fun PackagesCatalogScreen(
    packagesState: UiState<List<StudioPackage>>,
    profile: StudioProfile = StudioProfile(),
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddPackageClick: () -> Unit,
    onAddCustomPackageClick: () -> Unit = onAddPackageClick,
    onOpenPackageDetail: (StudioPackage) -> Unit,
    onEditPackage: (StudioPackage) -> Unit,
    onCheckoutPackage: (StudioPackage) -> Unit,
    onDeletePackage: (StudioPackage) -> Unit,
    onOpenShareTemplates: (StudioPackage?) -> Unit = {},
    onOpenPublicCatalog: () -> Unit = {},
    onFeedback: (String) -> Unit = {},
) {
    val clipboard = LocalClipboardManager.current
    val publicCatalogUrl = remember(profile) { buildPublicPackagesLink(profile) }
    val packages = (packagesState as? UiState.Success)?.data.orEmpty()
    var packageToDelete by remember { mutableStateOf<StudioPackage?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedTypeFilter by remember { mutableStateOf("Semua") } // "Semua", "Paket Standar", "Paket Custom", "Stok Tersedia"
    var selectedSortOption by remember { mutableStateOf("Default") } // "Default", "Termurah", "Termahal", "Stok Terbanyak"
    var isTableView by remember { mutableStateOf(false) }

    val availableCategories = remember(packages) {
        val defaults = listOf("Paket 2026", "Paket 2027", "Paket Intimate")
        val dynamic = packages.map { it.category.trim() }.filter { it.isNotBlank() }
        listOf("Semua") + (defaults + dynamic).distinct()
    }
    val typeFilterOptions = remember { listOf("Semua", "Paket Standar", "Paket Custom", "Stok Tersedia") }
    val sortOptions = remember { listOf("Default", "Termurah", "Termahal", "Stok Terbanyak") }

    val hasActiveFilter = selectedCategory != "Semua" ||
        selectedTypeFilter != "Semua" ||
        selectedSortOption != "Default" ||
        searchQuery.isNotBlank()

    val resetAllFilters = {
        selectedCategory = "Semua"
        selectedTypeFilter = "Semua"
        selectedSortOption = "Default"
        searchQuery = ""
    }

    val filteredPackages = remember(packages, selectedCategory, selectedTypeFilter, selectedSortOption, searchQuery) {
        val q = searchQuery.trim().lowercase()
        val matched = packages.filter { pkg ->
            val matchesCategory = selectedCategory == "Semua" || pkg.category.equals(selectedCategory, ignoreCase = true)
            val matchesType = when (selectedTypeFilter) {
                "Paket Standar" -> !pkg.isCustom
                "Paket Custom" -> pkg.isCustom
                "Stok Tersedia" -> pkg.stock > 0L
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                pkg.name.lowercase().contains(q) ||
                pkg.category.lowercase().contains(q) ||
                pkg.tagline.lowercase().contains(q) ||
                pkg.badgeLabel.lowercase().contains(q) ||
                pkg.description.lowercase().contains(q)
            matchesCategory && matchesType && matchesQuery
        }
        when (selectedSortOption) {
            "Termurah" -> matched.sortedBy { it.effectiveStartingPrice() }
            "Termahal" -> matched.sortedByDescending { it.effectiveStartingPrice() }
            "Stok Terbanyak" -> matched.sortedByDescending { it.stock }
            else -> matched
        }
    }

    val categoryMinPrice = remember(filteredPackages) {
        filteredPackages.minOfOrNull { it.effectiveStartingPrice() } ?: 0L
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            NeoTopGreetingHeader(
                badgeText = "${packages.size} Paket",
                greetingTitle = "Katalog Paket",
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
                            text = "Cari nama paket atau kategori...",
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
                        .testTag("packages_search_input"),
                )
            }
        }

        when (packagesState) {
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
                            text = packagesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }

            is UiState.Success -> {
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = NeoViolet,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = publicCatalogUrl.removePrefix("https://"),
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
                                    clipboard.setText(AnnotatedString(publicCatalogUrl))
                                    onFeedback("Link katalog paket disalin.")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("packages_copy_public_link"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin link paket",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            IconButton(
                                onClick = onOpenPublicCatalog,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("packages_open_public_catalog"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = "Lihat halaman publik",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Surface(
                                onClick = { onOpenShareTemplates(null) },
                                shape = RoundedCornerShape(10.dp),
                                color = NeoVioletBg,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .testTag("packages_open_chat_templates"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                                        contentDescription = "Chat Template Share",
                                        tint = NeoViolet,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Chat",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeoViolet,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            availableCategories.forEach { cat ->
                                val count = if (cat == "Semua") packages.size else packages.count { it.category.equals(cat, ignoreCase = true) }
                                val label = if (cat == "Semua") "Semua (${packages.size})" else "$cat ($count)"
                                NeoFilterChip(
                                    label = label,
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    testTag = "packages_category_chip_${cat.lowercase().replace(" ", "_")}",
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
                                prefixLabel = "Tipe",
                                selectedValue = selectedTypeFilter,
                                options = typeFilterOptions,
                                onSelected = { selectedTypeFilter = it },
                                testTag = "packages_filter_type",
                            )
                            NeoDropdownFilterChip(
                                prefixLabel = "Urutkan",
                                selectedValue = selectedSortOption,
                                options = sortOptions,
                                defaultValue = "Default",
                                onSelected = { selectedSortOption = it },
                                testTag = "packages_filter_sort",
                            )
                            if (hasActiveFilter) {
                                NeoResetFilterChip(
                                    onClick = resetAllFilters,
                                    testTag = "packages_filter_reset",
                                )
                            }
                        }
                    }
                }

                item {
                    val headerRight = when {
                        filteredPackages.isEmpty() -> "0 paket"
                        amountsHidden -> "${filteredPackages.size} paket"
                        else -> "${filteredPackages.size} paket · Mulai ${formatIdr(categoryMinPrice)}"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedCategory == "Semua") "Semua Kategori Paket" else selectedCategory,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = headerRight,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        NeoViewModeToggle(
                            isTableView = isTableView,
                            onToggle = { isTableView = it },
                            listLabel = "Kartu",
                            tableLabel = "Tabel",
                            testTagPrefix = "packages",
                        )
                    }
                }

                if (filteredPackages.isEmpty()) {
                    item {
                        NeoEmptyStateCard(
                            icon = Icons.Outlined.PhotoLibrary,
                            title = if (packages.isEmpty()) "Belum ada paket layanan" else "Paket tidak ditemukan",
                            message = if (packages.isEmpty()) {
                                "Tambahkan paket foto, durasi, daftar isi, dan harga agar langsung siap di-checkout."
                            } else {
                                "Coba ubah kategori, filter tipe paket, atau kata kunci pencarian."
                            },
                            actionLabel = if (packages.isEmpty()) "Tambah Paket" else if (hasActiveFilter) "Reset Filter" else "Buat Paket Custom",
                            onAction = {
                                when {
                                    packages.isEmpty() -> onAddPackageClick()
                                    hasActiveFilter -> resetAllFilters()
                                    else -> onAddCustomPackageClick()
                                }
                            },
                            testTag = "empty_add_package_button",
                        )
                    }
                } else if (isTableView) {
                    item {
                        val columns = remember(amountsHidden) {
                            listOf(
                                NeoTableColumn<StudioPackage>(
                                    header = "Nama Paket",
                                    width = 165.dp,
                                    isBold = true,
                                    value = { it.name },
                                ),
                                NeoTableColumn(
                                    header = "Tagline",
                                    width = 175.dp,
                                    value = { it.tagline },
                                ),
                                NeoTableColumn(
                                    header = "Kategori",
                                    width = 140.dp,
                                    value = { it.category },
                                ),
                                NeoTableColumn(
                                    header = "Label",
                                    width = 120.dp,
                                    value = { it.badgeLabel },
                                ),
                                NeoTableColumn(
                                    header = "Tipe",
                                    width = 92.dp,
                                    isBold = true,
                                    accentColor = { pkg -> if (pkg.isCustom) NeoViolet else NeoEmerald },
                                    value = { if (it.isCustom) "Custom" else "Standar" },
                                ),
                                NeoTableColumn(
                                    header = "Durasi",
                                    width = 118.dp,
                                    value = { it.duration },
                                ),
                                NeoTableColumn(
                                    header = "Stok",
                                    width = 72.dp,
                                    alignEnd = true,
                                    isMono = true,
                                    value = { "${it.stock}" },
                                ),
                                NeoTableColumn(
                                    header = "Harga Mulai",
                                    width = 140.dp,
                                    alignEnd = true,
                                    isMono = true,
                                    isBold = true,
                                    accentColor = { NeoEmerald },
                                    value = {
                                        if (amountsHidden) "IDR. •••••" else formatIdr(it.effectiveStartingPrice())
                                    },
                                ),
                                NeoTableColumn(
                                    header = "Variasi Harga",
                                    width = 225.dp,
                                    maxLines = 3,
                                    value = { pkg ->
                                        if (pkg.priceOptions.isEmpty()) {
                                            "-"
                                        } else {
                                            pkg.priceOptions.joinToString("; ") { opt ->
                                                val pText = if (amountsHidden) "••••" else formatRp(opt.price)
                                                val dur = if (opt.duration.isNotBlank()) " (${opt.duration})" else ""
                                                "${opt.label}$dur: $pText"
                                            }
                                        }
                                    },
                                ),
                                NeoTableColumn(
                                    header = "Isi Paket",
                                    width = 240.dp,
                                    maxLines = 3,
                                    value = { it.inclusions.joinToString(" • ") },
                                ),
                                NeoTableColumn(
                                    header = "Deskripsi",
                                    width = 220.dp,
                                    maxLines = 3,
                                    value = { it.description },
                                ),
                            )
                        }
                        NeoDataTableCard(
                            items = filteredPackages,
                            columns = columns,
                            onRowClick = onOpenPackageDetail,
                            testTagPrefix = "packages",
                            tableTitle = "Tabel Katalog Paket Lengkap",
                        )
                    }
                } else {
                    items(filteredPackages, key = { it.id }) { pkg ->
                        PackageCatalogCard(
                            pkg = pkg,
                            amountsHidden = amountsHidden,
                            onOpenDetail = { onOpenPackageDetail(pkg) },
                            onCheckout = { chosenPkg -> onCheckoutPackage(chosenPkg) },
                            onShare = { onOpenShareTemplates(pkg) },
                            onEdit = { onEditPackage(pkg) },
                            onDelete = { packageToDelete = pkg },
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onAddCustomPackageClick,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("add_custom_package_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buat Paket Custom & Harga Berbeda",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        NeoFullWidthSoftButton(
                            text = "Tambah Paket Standar",
                            icon = Icons.Rounded.Add,
                            onClick = onAddPackageClick,
                            testTag = "add_package_button",
                        )
                    }
                }
            }
        }
    }

    if (packageToDelete != null) {
        val target = packageToDelete!!
        AlertDialog(
            onDismissRequest = { packageToDelete = null },
            title = { Text("Hapus Paket?") },
            text = { Text("Paket ${target.name} akan dihapus dari katalog.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        packageToDelete = null
                        onDeletePackage(target)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { packageToDelete = null }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun PackageCatalogCard(
    pkg: StudioPackage,
    amountsHidden: Boolean,
    onOpenDetail: () -> Unit,
    onCheckout: (StudioPackage) -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var selectedOptionIdx by remember(pkg.id, pkg.priceOptions) { mutableStateOf(0) }
    val activeOption = pkg.priceOptions.getOrNull(selectedOptionIdx)
    val activePrice = activeOption?.price ?: pkg.price
    val activeDuration = activeOption?.duration?.ifBlank { pkg.duration } ?: pkg.duration
    val checkoutPackage = remember(pkg, activeOption) {
        if (activeOption != null) {
            pkg.copy(
                name = "${pkg.name} (${activeOption.label})",
                duration = activeDuration,
                price = activePrice,
            )
        } else {
            pkg
        }
    }
    val cardInteraction = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(cardInteraction, pressedScale = 0.985f)
    Surface(
        onClick = onOpenDetail,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = neoCardBorder(),
        shadowElevation = neoCardShadow(),
        modifier = Modifier
            .fillMaxWidth()
            .then(scaleModifier)
            .testTag("package_card_${pkg.name}"),
    ) {
        Column {
            // Card Image Header with Badge Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
            ) {
                PackageCoverImage(
                    imageUri = pkg.imageUri,
                    contentDescription = pkg.name,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (pkg.badgeLabel.isNotBlank()) {
                        Surface(
                            color = NeoIndigo,
                            shape = CircleShape,
                        ) {
                            Text(
                                text = pkg.badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        border = neoControlBorder(),
                        shape = CircleShape,
                    ) {
                        Text(
                            text = pkg.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pkg.tagline.isNotBlank()) {
                    Text(
                        text = pkg.tagline,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pkg.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onShare) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share link & template chat paket",
                                tint = NeoEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit paket",
                                tint = NeoViolet,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Hapus paket",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeDuration,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Stok: ${pkg.stock}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (pkg.description.isNotBlank()) {
                    Text(
                        text = pkg.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (pkg.inclusions.isNotEmpty()) {
                    HorizontalDivider(color = neoDividerColor())
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        pkg.inclusions.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = NeoEmerald,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                if (pkg.priceOptions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Pilihan Harga & Durasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pkg.priceOptions.forEachIndexed { idx, opt ->
                                val isSelected = idx == selectedOptionIdx
                                Surface(
                                    onClick = { selectedOptionIdx = idx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else neoSoftButtonColor(),
                                    border = if (isSelected) null else neoControlBorder(),
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = if (amountsHidden) "IDR. •••••" else formatIdr(opt.price),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (activeOption != null) "Harga ${activeOption.label}" else "Harga paket",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (amountsHidden) "IDR. •••••••" else formatIdr(activePrice),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Button(
                        onClick = { onCheckout(checkoutPackage) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("checkout_package_${pkg.name}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDetailScreen(
    pkg: StudioPackage,
    amountsHidden: Boolean,
    onBack: () -> Unit,
    onCheckout: (StudioPackage) -> Unit,
    onEditPackage: (StudioPackage) -> Unit,
    onDeletePackage: (StudioPackage) -> Unit,
    onSharePackage: (StudioPackage) -> Unit = {},
) {
    BackHandler(onBack = onBack)

    var showInclusionsSheet by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var localHidden by remember(amountsHidden) { mutableStateOf(amountsHidden) }
    var selectedOptionIdx by remember(pkg.id, pkg.priceOptions) { mutableStateOf(0) }

    val activeOption = pkg.priceOptions.getOrNull(selectedOptionIdx)
    val activePrice = activeOption?.price ?: pkg.price
    val activeDuration = activeOption?.duration?.ifBlank { pkg.duration } ?: pkg.duration
    val checkoutPackage = remember(pkg, activeOption) {
        if (activeOption != null) {
            pkg.copy(
                name = "${pkg.name} (${activeOption.label})",
                duration = activeDuration,
                price = activePrice,
            )
        } else {
            pkg
        }
    }

    val isMetallic = pkg.imageUri.startsWith("preset:metallic")
    val cardTextColor = if (isMetallic) NeoMetallicInkPrimary else Color.White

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
            // Top bar matching Screenshot 3: Back, Centered title + subtitle, circular '?' button
            NeoSubScreenTopBar(
                title = "Kelola Paket",
                subtitle = pkg.tagline.ifBlank { pkg.name },
                onBack = onBack,
                trailingActionIcon = Icons.AutoMirrored.Outlined.HelpOutline,
                trailingActionContentDescription = "Informasi paket",
                onTrailingAction = { showHelpDialog = true },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Hero Textured/Photo Package Card (Screenshot 3 exact aspect & card layout)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("package_detail_hero_card"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PackageCoverImage(
                            imageUri = pkg.imageUri,
                            contentDescription = pkg.name,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (!isMetallic) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF1E293B).copy(alpha = 0.25f),
                                                Color(0xFF1E293B).copy(alpha = 0.08f),
                                                Color(0xFF1E293B).copy(alpha = 0.45f),
                                            ),
                                        ),
                                    ),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = "kala",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = cardTextColor,
                                )
                                Text(
                                    text = activeDuration,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cardTextColor.copy(alpha = 0.9f),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column {
                                    Text(
                                        text = if (activeOption != null) "${pkg.name} · ${activeOption.label}" else pkg.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cardTextColor,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "••••",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                                            color = cardTextColor.copy(alpha = 0.85f),
                                        )
                                        Surface(
                                            color = if (isMetallic) NeoMetallicInkSecondary else Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = if (localHidden) "•••••••" else formatIdr(activePrice),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }

                                // Overlapping dual-circle seal echoing Screenshot 3
                                Box(
                                    modifier = Modifier.width(46.dp),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (-16).dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(NeoSealCoral),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(NeoSealAmber),
                                    )
                                }
                            }
                        }
                    }
                }

                if (pkg.priceOptions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeoSectionHeader(title = "Pilih Variasi Harga")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pkg.priceOptions.forEachIndexed { idx, opt ->
                                val isSelected = idx == selectedOptionIdx
                                Surface(
                                    onClick = { selectedOptionIdx = idx },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = if (localHidden) "IDR. •••••" else "${formatIdr(opt.price)} · ${opt.duration.ifBlank { pkg.duration }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3 Quick Actions matching Screenshot 3 (Solid Obsidian + 2 Soft Grey)
                NeoThreeActionRow(
                    actions = listOf(
                        NeoQuickAction(
                            label = "Checkout",
                            icon = Icons.Rounded.ShoppingBag,
                            isPrimaryDark = true,
                            testTag = "package_detail_checkout_action",
                            onClick = { onCheckout(checkoutPackage) },
                        ),
                        NeoQuickAction(
                            label = "Lihat Isi",
                            icon = Icons.Outlined.Visibility,
                            accentColor = NeoViolet,
                            testTag = "package_detail_inclusions_action",
                            onClick = { showInclusionsSheet = true },
                        ),
                        NeoQuickAction(
                            label = "Edit Paket",
                            icon = Icons.Outlined.Edit,
                            accentColor = NeoBlue,
                            testTag = "package_detail_edit_action",
                            onClick = { onEditPackage(pkg) },
                        ),
                    ),
                )

                // "Pengaturan & Isi Paket" card matching Screenshot 3 "Card settings"
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeoSectionHeader(title = "Pengaturan & Isi Paket")
                    NeoGroupedCard {
                        PackageSettingRow(
                            icon = Icons.Outlined.Category,
                            iconBg = NeoBlue,
                            title = "Kategori Layanan",
                            subtitle = pkg.category,
                            onClick = { onEditPackage(pkg) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = neoDividerColor(),
                        )
                        PackageSettingRow(
                            icon = Icons.Outlined.Inventory2,
                            iconBg = NeoEmerald,
                            title = "Ketersediaan Stok & Durasi",
                            subtitle = "${pkg.stock} slot tersisa · ${pkg.duration}",
                            onClick = { onEditPackage(pkg) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = neoDividerColor(),
                        )
                        PackageSettingRow(
                            icon = Icons.Outlined.Checklist,
                            iconBg = NeoViolet,
                            title = "Daftar Isi Paket (${pkg.inclusions.size} item)",
                            subtitle = pkg.inclusions.joinToString(" · ").ifBlank { "Ketuk untuk melihat deskripsi" },
                            onClick = { showInclusionsSheet = true },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = neoDividerColor(),
                        )
                        PackageSettingRow(
                            icon = Icons.Outlined.Share,
                            iconBg = NeoEmerald,
                            title = "Share Link Paket & Chat Template",
                            subtitle = "Salin link paket publik atau kirim template chat WhatsApp",
                            onClick = { onSharePackage(pkg) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = neoDividerColor(),
                        )
                        PackageSettingRow(
                            icon = Icons.Outlined.DeleteOutline,
                            iconBg = NeoRed,
                            isDestructive = true,
                            title = "Hapus Paket dari Katalog",
                            subtitle = "Hapus permanen paket layanan ini",
                            onClick = { showDeleteDialog = true },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showInclusionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInclusionsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = pkg.name,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "${pkg.category} · ${pkg.duration}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (pkg.description.isNotBlank()) {
                    Text(
                        text = pkg.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                HorizontalDivider(color = neoDividerColor())
                Text(
                    text = "Isi Paket",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (pkg.inclusions.isEmpty()) {
                    Text(
                        text = "Belum ada daftar isi paket.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    pkg.inclusions.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = NeoEmerald,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        showInclusionsSheet = false
                        onCheckout(checkoutPackage)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Checkout Paket (${formatIdr(activePrice)})")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Info Paket Layanan") },
            text = {
                Text(
                    "Ketuk Checkout untuk langsung membuat pesanan baru dengan item dan harga paket ${pkg.name}. Anda juga dapat menyembunyikan atau menampilkan nominal harga dari halaman Katalog.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Mengerti") }
            },
            dismissButton = {
                TextButton(onClick = {
                    localHidden = !localHidden
                    showHelpDialog = false
                }) {
                    Text(if (localHidden) "Tampilkan Harga" else "Sembunyikan Harga")
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Paket?") },
            text = { Text("Paket ${pkg.name} akan dihapus dari katalog.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeletePackage(pkg)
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
private fun PackageSettingRow(
    icon: ImageVector,
    iconBg: Color = NeoViolet,
    isDestructive: Boolean = false,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(neoSoftTintFor(iconBg))
                .border(1.dp, neoSoftBorderColorFor(iconBg), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconBg,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDestructive) NeoRed else MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun PackageFormScreen(
    initialPackage: StudioPackage? = null,
    isCustomMode: Boolean = false,
    existingCategories: List<String> = emptyList(),
    isSaving: Boolean,
    onSave: (StudioPackage) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialPackage != null && initialPackage.id.isNotBlank()
    val customCatSentinel = "+ Buat Kategori Custom..."
    val categoryOptions = remember(existingCategories) {
        (StudioCatalogConstants.serviceCategories + existingCategories)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct() + customCatSentinel
    }

    val defaultCategory = when {
        initialPackage != null && initialPackage.category.isNotBlank() -> initialPackage.category
        isCustomMode -> "Paket Custom"
        else -> "Paket 2026"
    }

    var name by remember(initialPackage) { mutableStateOf(initialPackage?.name ?: "") }
    var tagline by remember(initialPackage) { mutableStateOf(initialPackage?.tagline ?: "") }
    var selectedCategoryOption by remember(initialPackage, isCustomMode) {
        val baseList = (StudioCatalogConstants.serviceCategories + existingCategories).distinct()
        mutableStateOf(
            if (defaultCategory in baseList) defaultCategory else customCatSentinel
        )
    }
    var customCategoryName by remember(initialPackage, isCustomMode) {
        val baseList = (StudioCatalogConstants.serviceCategories + existingCategories).distinct()
        mutableStateOf(if (defaultCategory in baseList) "" else defaultCategory)
    }
    var duration by remember(initialPackage) {
        mutableStateOf(initialPackage?.duration?.ifBlank { "Max. 6 hours" } ?: "Max. 6 hours")
    }
    var badgeLabel by remember(initialPackage, isCustomMode) {
        mutableStateOf(
            initialPackage?.badgeLabel?.ifBlank { if (isCustomMode) "Custom" else "Paling diminati" }
                ?: if (isCustomMode) "Custom" else "Paling diminati"
        )
    }
    var stockText by remember(initialPackage) {
        mutableStateOf((initialPackage?.stock ?: 5L).toString())
    }
    var description by remember(initialPackage) { mutableStateOf(initialPackage?.description ?: "") }
    var inclusionsText by remember(initialPackage) {
        val defaultLines = if (initialPackage != null) {
            initialPackage.inclusions.joinToString("\n")
        } else {
            "1 Fotografer\n1 Asisten\nSemua File Resolusi Tinggi"
        }
        mutableStateOf(defaultLines)
    }
    var priceText by remember(initialPackage) {
        mutableStateOf((initialPackage?.price ?: 0L).toString())
    }
    var priceOptions by remember(initialPackage, isCustomMode) {
        val seed = when {
            initialPackage != null -> initialPackage.priceOptions
            isCustomMode -> listOf(
                PackagePriceOption(
                    id = "opt_${UUID.randomUUID().toString().take(6)}",
                    label = "Half Day (4 Jam)",
                    duration = "Max. 4 hours",
                    price = 3500000L,
                ),
                PackagePriceOption(
                    id = "opt_${UUID.randomUUID().toString().take(6)}",
                    label = "Full Day (8 Jam)",
                    duration = "Max. 8 hours",
                    price = 5800000L,
                ),
            )
            else -> emptyList()
        }
        mutableStateOf(seed)
    }
    var imageUri by remember(initialPackage) {
        mutableStateOf(initialPackage?.imageUri?.ifBlank { "preset:studio" } ?: "preset:studio")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val resolvedCategory = if (selectedCategoryOption == customCatSentinel) {
        customCategoryName.trim()
    } else {
        selectedCategoryOption
    }
    val parsedPrice = priceText.filter { it.isDigit() }.toLongOrNull() ?: 0L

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
                title = when {
                    isEditing -> "Edit Paket"
                    isCustomMode -> "Buat Paket Custom"
                    else -> "Tambah Paket"
                },
                subtitle = "Kategori & harga fleksibel",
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
                    text = "Atur kategori (seperti Paket 2026, Paket 2027, Paket Intimate, atau kategori baru) beserta harga utama dan opsi harga custom.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                NeoSectionHeader(title = "Informasi Paket")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Nama paket *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Contoh: Paket Intimate Custom",
                            testTag = "package_name_input",
                        )

                        NeoFormTextField(
                            label = "Judul kartu / tagline",
                            value = tagline,
                            onValueChange = { tagline = it },
                            placeholder = "Contoh: PAKET 2027 · CUSTOM EDITORIAL",
                            testTag = "package_tagline_input",
                        )

                        NeoDropdownField(
                            label = "Kategori Paket *",
                            selectedValue = selectedCategoryOption,
                            options = categoryOptions,
                            onSelected = { selectedCategoryOption = it },
                            helperText = "Pilih Paket 2026, Paket 2027, Paket Intimate, atau buat kategori baru.",
                            testTag = "package_category_dropdown",
                        )

                        if (selectedCategoryOption == customCatSentinel) {
                            NeoFormTextField(
                                label = "Nama Kategori Custom *",
                                value = customCategoryName,
                                onValueChange = { customCategoryName = it },
                                placeholder = "Contoh: Paket 2028 atau Paket Bali",
                                testTag = "package_custom_category_input",
                            )
                        }

                        NeoFormTextField(
                            label = "Durasi *",
                            value = duration,
                            onValueChange = { duration = it },
                            placeholder = "Max. 6 hours",
                            testTag = "package_duration_input",
                        )

                        NeoDropdownField(
                            label = "Label kartu",
                            selectedValue = badgeLabel.ifBlank { "Paling diminati" },
                            options = StudioCatalogConstants.badgeLabels,
                            onSelected = { badgeLabel = it },
                            testTag = "package_badge_dropdown",
                        )

                        NeoFormTextField(
                            label = "Stok",
                            value = stockText,
                            onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            keyboardType = KeyboardType.Number,
                            testTag = "package_stock_input",
                        )

                        NeoFormTextField(
                            label = "Deskripsi paket",
                            value = description,
                            onValueChange = { description = it },
                            placeholder = "Penjelasan singkat paket yang tampil di kartu.",
                            singleLine = false,
                            minLines = 3,
                            testTag = "package_description_input",
                        )

                        NeoFormTextField(
                            label = "Isi paket (satu per baris)",
                            value = inclusionsText,
                            onValueChange = { inclusionsText = it },
                            placeholder = "1 Operator\n1 Asisten\nUnlimited Print",
                            singleLine = false,
                            minLines = 3,
                            testTag = "package_inclusions_input",
                        )

                        NeoFormTextField(
                            label = "Harga Dasar (Rp)",
                            value = priceText,
                            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            helperText = "Label harga dibentuk otomatis: ${formatIdr(parsedPrice)}",
                            keyboardType = KeyboardType.Number,
                            testTag = "package_price_input",
                        )

                        // Opsi Harga Custom / Variasi Tier
                        HorizontalDivider(color = neoDividerColor())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Variasi Harga Custom (Opsional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tambahkan beberapa opsi durasi/harga berbeda dalam satu paket.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(
                                onClick = {
                                    priceOptions = priceOptions + PackagePriceOption(
                                        id = "opt_${UUID.randomUUID().toString().take(6)}",
                                        label = "Opsi ${priceOptions.size + 1}",
                                        duration = duration,
                                        price = parsedPrice,
                                    )
                                },
                                modifier = Modifier.testTag("add_price_option_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah Opsi")
                            }
                        }

                        priceOptions.forEachIndexed { idx, opt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = neoSoftMutedColor(),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Variasi #${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        IconButton(
                                            onClick = {
                                                priceOptions = priceOptions.filterIndexed { i, _ -> i != idx }
                                            },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Hapus variasi",
                                                tint = NeoRed,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }

                                    NeoFormTextField(
                                        label = "Nama Opsi (mis. Half Day / 2027 Rate)",
                                        value = opt.label,
                                        onValueChange = { next ->
                                            priceOptions = priceOptions.mapIndexed { i, item ->
                                                if (i == idx) item.copy(label = next) else item
                                            }
                                        },
                                        testTag = "price_option_label_$idx",
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        NeoFormTextField(
                                            label = "Durasi",
                                            value = opt.duration,
                                            onValueChange = { next ->
                                                priceOptions = priceOptions.mapIndexed { i, item ->
                                                    if (i == idx) item.copy(duration = next) else item
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            testTag = "price_option_duration_$idx",
                                        )
                                        NeoFormTextField(
                                            label = "Harga (Rp)",
                                            value = opt.price.toString(),
                                            onValueChange = { next ->
                                                val numeric = next.filter { ch -> ch.isDigit() }.toLongOrNull() ?: 0L
                                                priceOptions = priceOptions.mapIndexed { i, item ->
                                                    if (i == idx) item.copy(price = numeric) else item
                                                }
                                            },
                                            keyboardType = KeyboardType.Number,
                                            modifier = Modifier.weight(1f),
                                            testTag = "price_option_amount_$idx",
                                        )
                                    }
                                }
                            }
                        }

                        // Live Cover Preview + 4 Built-in Themes + Photo Picker
                        Text(
                            text = "Pratinjau & Tema Sampul Bawaan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        PackageCoverImage(
                            imageUri = imageUri,
                            contentDescription = "Pratinjau sampul paket",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(16.dp)),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                listOf("preset:studio" to "Studio Editorial", "preset:wedding" to "Glasshouse Wedding"),
                                listOf("preset:photobooth" to "Photobooth Booth", "preset:metallic" to "Platinum Card"),
                            ).forEach { rowPresets ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowPresets.forEach { (presetKey, presetName) ->
                                        val selected = imageUri == presetKey
                                        Surface(
                                            onClick = { imageUri = presetKey },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primary else neoSoftMutedColor(),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = presetName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        NeoPhotoPickerField(
                            label = "Gambar kartu kustom (JPG / PNG)",
                            uriString = if (imageUri.startsWith("preset:")) "" else imageUri,
                            emptyText = "Pilih foto dari galeri atau gunakan tema sampul bawaan di atas.",
                            onUriSelected = { chosen ->
                                imageUri = chosen.ifBlank { "preset:studio" }
                            },
                            testTag = "package_image_picker",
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
                        val cleanOptions = priceOptions.filter { it.label.isNotBlank() && it.price > 0L }
                        val resolvedBasePrice = if (parsedPrice > 0L) parsedPrice else (cleanOptions.firstOrNull()?.price ?: 0L)
                        validationError = when {
                            name.isBlank() -> "Nama paket wajib diisi."
                            resolvedCategory.isBlank() -> "Nama kategori custom wajib diisi."
                            duration.isBlank() -> "Durasi wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            val inclusions = inclusionsText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            onSave(
                                StudioPackage(
                                    id = initialPackage?.id ?: "",
                                    name = name,
                                    tagline = tagline.ifBlank { "${resolvedCategory.uppercase()} · ${name.uppercase()}" },
                                    category = resolvedCategory,
                                    duration = duration,
                                    badgeLabel = badgeLabel,
                                    stock = stockText.toLongOrNull() ?: 0L,
                                    description = description,
                                    inclusions = inclusions,
                                    price = resolvedBasePrice,
                                    priceOptions = cleanOptions,
                                    isCustom = isCustomMode || initialPackage?.isCustom == true || cleanOptions.isNotEmpty(),
                                    imageUri = imageUri,
                                    createdAt = initialPackage?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialPackage?.updatedAt ?: System.currentTimeMillis(),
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
                        .testTag("save_package_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Paket" else "Simpan Paket",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
