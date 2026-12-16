package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.data.model.StudioTransaction
import com.example.data.model.extractMonthYearKeyAndLabel
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.todayFormattedDate
import com.example.ui.components.AnimatedScrollReveal
import com.example.ui.components.FinanceAnalyticsSection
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
import com.example.ui.components.NeoPhotoPickerField
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoResetFilterChip
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoTableColumn
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoViewModeToggle
import com.example.ui.components.NeoVisibilityToggleButton
import com.example.ui.components.ScrollToTopPillButton
import com.example.ui.components.StudioBankCardVisual
import com.example.ui.components.StudioPocketCardItem
import com.example.ui.components.animateLongValue
import com.example.ui.components.animateProgressValue
import com.example.ui.components.heroScrollParallax
import com.example.ui.components.rememberIsScrolled
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoEmeraldBorder
import com.example.ui.theme.NeoEmeraldInk
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.NeoIndigoInk
import com.example.ui.theme.NeoMetallicInkPrimary
import com.example.ui.theme.NeoMetallicInkSecondary
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoRedBg
import com.example.ui.theme.NeoRedBorder
import com.example.ui.theme.NeoRedInk
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.NeoVioletBorder
import com.example.ui.theme.NeoVioletInk
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSemanticBg
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

private data class TransferSheetConfig(
    val fromIsPocket: Boolean = false,
    val fromId: String = "",
    val toIsPocket: Boolean = true,
    val toId: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    profile: StudioProfile,
    cardsState: UiState<List<StudioAccountCard>>,
    pocketsState: UiState<List<StudioPocket>>,
    transactionsState: UiState<List<StudioTransaction>>,
    amountsHidden: Boolean,
    isSaving: Boolean = false,
    onToggleAmountsHidden: () -> Unit,
    onBack: () -> Unit,
    onAddTransaction: (defaultType: String, defaultCardId: String, defaultPocketId: String) -> Unit,
    onEditTransaction: (StudioTransaction) -> Unit,
    onDeleteTransaction: (StudioTransaction) -> Unit,
    onSaveCard: (StudioAccountCard, onSuccess: () -> Unit) -> Unit,
    onDeleteCard: (StudioAccountCard, onSuccess: () -> Unit) -> Unit,
    onSavePocket: (StudioPocket, onSuccess: () -> Unit) -> Unit,
    onDeletePocket: (StudioPocket, onSuccess: () -> Unit) -> Unit,
    onTransferFunds: (
        fromIsPocket: Boolean,
        fromId: String,
        toIsPocket: Boolean,
        toId: String,
        amount: Long,
        notes: String,
        onSuccess: () -> Unit,
    ) -> Unit,
) {
    BackHandler(onBack = onBack)

    val cards = (cardsState as? UiState.Success)?.data.orEmpty()
    val pockets = (pocketsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()

    var selectedCardCategory by remember { mutableStateOf("Semua") }
    var selectedTypeFilter by remember { mutableStateOf("Semua") }
    var selectedAccountFilter by remember { mutableStateOf("Semua") } // "Semua", "card:<id>", "pocket:<id>"
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }
    var selectedMonthFilter by remember { mutableStateOf("Semua") } // "Semua" or "yyyy-MM"
    var selectedAmountRangeFilter by remember { mutableStateOf("Semua") } // "Semua", "< 1 Jt", "1 - 5 Jt", "> 5 Jt"
    var isTableView by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var selectedDetailTx by remember { mutableStateOf<StudioTransaction?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var txToDelete by remember { mutableStateOf<StudioTransaction?>(null) }

    var detailCardId by remember { mutableStateOf<String?>(null) }
    var editingCardSheet by remember { mutableStateOf<StudioAccountCard?>(null) }
    var showNewCardSheet by remember { mutableStateOf(false) }

    var detailPocketId by remember { mutableStateOf<String?>(null) }
    var editingPocketSheet by remember { mutableStateOf<StudioPocket?>(null) }
    var showNewPocketSheet by remember { mutableStateOf(false) }

    var transferSheetConfig by remember { mutableStateOf<TransferSheetConfig?>(null) }

    val availableTxCategories = remember(transactions) {
        listOf("Semua") + (
            transactions.map { it.category.trim() }.filter { it.isNotBlank() } +
                StudioCatalogConstants.incomeCategories +
                StudioCatalogConstants.expenseCategories
            ).distinct()
    }
    val monthOptions = remember(transactions) {
        val dynamicMonths = transactions.mapNotNull { extractMonthYearKeyAndLabel(it.date) }
            .distinctBy { it.first }
            .sortedByDescending { it.first }
        listOf("Semua" to "Semua") + dynamicMonths
    }
    val monthLabelByKey = remember(monthOptions) { monthOptions.toMap() }
    val amountRangeOptions = remember { listOf("Semua", "< 1 Jt", "1 - 5 Jt", "> 5 Jt") }

    val hasActiveTxFilter = selectedTypeFilter != "Semua" ||
        selectedAccountFilter != "Semua" ||
        selectedCategoryFilter != "Semua" ||
        selectedMonthFilter != "Semua" ||
        selectedAmountRangeFilter != "Semua" ||
        searchQuery.isNotBlank()

    val resetAllTxFilters = {
        selectedTypeFilter = "Semua"
        selectedAccountFilter = "Semua"
        selectedCategoryFilter = "Semua"
        selectedMonthFilter = "Semua"
        selectedAmountRangeFilter = "Semua"
        searchQuery = ""
    }

    val filteredCards = remember(cards, selectedCardCategory) {
        cards.filter { card ->
            selectedCardCategory == "Semua" || card.category.equals(selectedCardCategory, ignoreCase = true)
        }
    }

    val filteredTransactions = remember(
        transactions,
        selectedTypeFilter,
        selectedAccountFilter,
        selectedCategoryFilter,
        selectedMonthFilter,
        selectedAmountRangeFilter,
        searchQuery,
    ) {
        transactions.filter { tx ->
            val matchesType = selectedTypeFilter == "Semua" || tx.type == selectedTypeFilter
            val matchesAccount = when {
                selectedAccountFilter == "Semua" -> true
                selectedAccountFilter.startsWith("card:") -> {
                    val cid = selectedAccountFilter.removePrefix("card:")
                    tx.cardId == cid || tx.targetCardId == cid
                }
                selectedAccountFilter.startsWith("pocket:") -> {
                    val pid = selectedAccountFilter.removePrefix("pocket:")
                    tx.pocketId == pid || tx.targetPocketId == pid
                }
                else -> true
            }
            val matchesCategory = selectedCategoryFilter == "Semua" ||
                tx.category.equals(selectedCategoryFilter, ignoreCase = true)
            val matchesMonth = selectedMonthFilter == "Semua" ||
                extractMonthYearKeyAndLabel(tx.date)?.first == selectedMonthFilter
            val matchesAmountRange = when (selectedAmountRangeFilter) {
                "< 1 Jt" -> tx.amount < 1_000_000L
                "1 - 5 Jt" -> tx.amount in 1_000_000L..5_000_000L
                "> 5 Jt" -> tx.amount > 5_000_000L
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                tx.title.lowercase().contains(q) ||
                tx.category.lowercase().contains(q) ||
                tx.paymentMethod.lowercase().contains(q) ||
                tx.relatedOrderNumber.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q)
            matchesType && matchesAccount && matchesCategory && matchesMonth && matchesAmountRange && matchesQuery
        }
    }

    val totalCardBalance = remember(cards) { cards.sumOf { it.balance } }
    val totalPocketBalance = remember(pockets) { pockets.sumOf { it.balance } }
    val totalLiquidity = totalCardBalance + totalPocketBalance

    val totalIncome = remember(transactions) {
        transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }
    }
    val totalExpense = remember(transactions) {
        transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
    }
    val netBalance = totalIncome - totalExpense
    val marginPercent = if (totalIncome > 0L) {
        (((netBalance.toFloat() / totalIncome.toFloat()) * 100f).toInt()).coerceIn(-99, 100)
    } else {
        0
    }
    val expenseRatio = if (totalIncome > 0L) {
        (totalExpense.toFloat() / totalIncome.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val isScrolled by rememberIsScrolled(listState)
    val showScrollTop by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }
    val animatedLiquidity = animateLongValue(totalLiquidity)
    val animatedExpenseRatio = animateProgressValue(expenseRatio)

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
                title = "Keuangan Studio",
                subtitle = "Kartu, Kantong & Arus Kas",
                onBack = onBack,
                secondaryActionIcon = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                secondaryActionContentDescription = "Cari transaksi",
                onSecondaryAction = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                trailingActionIcon = Icons.Rounded.Add,
                trailingActionContentDescription = "Catat transaksi",
                onTrailingAction = {
                    onAddTransaction("Pemasukan", cards.firstOrNull()?.id.orEmpty(), "")
                },
            )
            AnimatedVisibility(visible = isScrolled) {
                HorizontalDivider(color = neoDividerColor())
            }

            Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Card: Total Likuiditas Kartu & Kantong + Arus Kas
                item(key = "finance_hero") {
                    Column(modifier = Modifier.heroScrollParallax(listState)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "KAS ${profile.studioName.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = NeoMetallicInkPrimary,
                                    )
                                    Text(
                                        text = "${cards.size} KARTU · ${pockets.size} KANTONG",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeoMetallicInkSecondary,
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = 18.dp,
                                bottomEnd = 18.dp,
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
                                        text = "Total Saldo Kartu & Kantong",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        onClick = { showCategorySheet = true },
                                        color = if (netBalance >= 0L) NeoEmeraldBg else NeoRedBg,
                                        border = BorderStroke(1.dp, if (netBalance >= 0L) NeoEmeraldBorder else NeoRedBorder),
                                        shape = CircleShape,
                                        modifier = Modifier.testTag("finance_summary_action"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                                contentDescription = "Lihat ringkasan kategori",
                                                tint = if (netBalance >= 0L) NeoEmerald else NeoRed,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "Margin $marginPercent%",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (netBalance >= 0L) NeoEmeraldInk else NeoRedInk,
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (amountsHidden) "Rp •••••••" else formatRp(animatedLiquidity),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("finance_net_balance"),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    NeoVisibilityToggleButton(
                                        hidden = amountsHidden,
                                        onToggle = onToggleAmountsHidden,
                                        testTag = "finance_visibility_toggle",
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = NeoIndigoBg,
                                        border = BorderStroke(1.dp, NeoIndigoBorder),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "Kartu Bank & Tunai",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeoIndigo,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (amountsHidden) "Rp •••••" else formatRp(totalCardBalance),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeoIndigoInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = NeoVioletBg,
                                        border = BorderStroke(1.dp, NeoVioletBorder),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "Total Kantong (${pockets.size})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeoViolet,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (amountsHidden) "Rp •••••" else formatRp(totalPocketBalance),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeoVioletInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    LinearProgressIndicator(
                                        progress = { animatedExpenseRatio },
                                        color = NeoRed,
                                        trackColor = NeoEmeraldBg,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column {
                                            Text(
                                                text = "Total Pemasukan",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = mask(totalIncome),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeoEmerald,
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Total Pengeluaran",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = mask(totalExpense),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeoRed,
                                            )
                                        }
                                    }
                                }

                                NeoThreeActionRow(
                                    actions = listOf(
                                        NeoQuickAction(
                                            label = "+ Pemasukan",
                                            icon = Icons.Rounded.ArrowDownward,
                                            accentColor = NeoEmerald,
                                            testTag = "finance_add_income_action",
                                            onClick = {
                                                onAddTransaction("Pemasukan", cards.firstOrNull()?.id.orEmpty(), "")
                                            },
                                        ),
                                        NeoQuickAction(
                                            label = "+ Pengeluaran",
                                            icon = Icons.Rounded.ArrowUpward,
                                            accentColor = NeoRed,
                                            testTag = "finance_add_expense_action",
                                            onClick = {
                                                onAddTransaction("Pengeluaran", cards.firstOrNull()?.id.orEmpty(), "")
                                            },
                                        ),
                                        NeoQuickAction(
                                            label = "Transfer",
                                            icon = Icons.Rounded.SwapHoriz,
                                            accentColor = NeoViolet,
                                            testTag = "finance_transfer_action",
                                            onClick = {
                                                transferSheetConfig = TransferSheetConfig(
                                                    fromIsPocket = false,
                                                    fromId = cards.firstOrNull()?.id.orEmpty(),
                                                    toIsPocket = pockets.isNotEmpty(),
                                                    toId = pockets.firstOrNull()?.id
                                                        ?: cards.getOrNull(1)?.id.orEmpty(),
                                                )
                                            },
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }

                // SECTION: KARTU SAYA (BANK & TUNAI)
                item(key = "finance_cards_section") {
                    AnimatedScrollReveal(index = 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "Kartu Saya",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Bank & Kas Tunai Terintegrasi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Surface(
                                    onClick = { showNewCardSheet = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                                        .testTag("finance_add_card_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Kartu",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf("Semua", "Bank", "Tunai").forEach { cat ->
                                    NeoFilterChip(
                                        label = cat,
                                        selected = selectedCardCategory == cat,
                                        onClick = { selectedCardCategory = cat },
                                        testTag = "finance_card_filter_${cat.lowercase()}",
                                    )
                                }
                            }

                            if (filteredCards.isEmpty()) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoEmptyStateCard(
                                        icon = Icons.Outlined.AccountBalanceWallet,
                                        title = "Belum ada kartu",
                                        message = "Tambahkan rekening bank atau kas tunai untuk memantau saldo secara real-time.",
                                        actionLabel = "Tambah Kartu",
                                        onAction = { showNewCardSheet = true },
                                        testTag = "empty_add_card_button",
                                    )
                                }
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(filteredCards, key = { it.id }) { card ->
                                        val linkedCount = pockets.count { it.linkedCardId == card.id }
                                        StudioBankCardVisual(
                                            card = card,
                                            linkedPocketCount = linkedCount,
                                            amountsHidden = amountsHidden,
                                            isSelected = selectedAccountFilter == "card:${card.id}",
                                            onClick = { detailCardId = card.id },
                                            modifier = Modifier
                                                .width(256.dp)
                                                .animateItem(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION: KANTONG KEUANGAN
                item(key = "finance_pockets_section") {
                    AnimatedScrollReveal(index = 2) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "Kantong Keuangan",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Pos alokasi dana terhubung ke kartu",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = { showNewPocketSheet = true },
                                        shape = CircleShape,
                                        color = neoSoftButtonColor(),
                                        border = neoControlBorder(),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                                            .testTag("finance_add_pocket_button"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = "Kantong",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }

                            if (pockets.isEmpty()) {
                                NeoEmptyStateCard(
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    title = "Belum ada kantong",
                                    message = "Buat kantong keuangan seperti Fee Tim, Operasional, atau Tabungan Pajak.",
                                    actionLabel = "Buat Kantong",
                                    onAction = { showNewPocketSheet = true },
                                    testTag = "empty_add_pocket_button",
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pockets.forEach { pocket ->
                                        val linkedCardName = cards.firstOrNull { it.id == pocket.linkedCardId }?.bankName.orEmpty()
                                        StudioPocketCardItem(
                                            pocket = pocket,
                                            linkedCardName = linkedCardName,
                                            amountsHidden = amountsHidden,
                                            isSelected = selectedAccountFilter == "pocket:${pocket.id}",
                                            onClick = { detailPocketId = pocket.id },
                                            onTransferClick = {
                                                val defaultSourceCard = pocket.linkedCardId.ifBlank { cards.firstOrNull()?.id.orEmpty() }
                                                transferSheetConfig = TransferSheetConfig(
                                                    fromIsPocket = false,
                                                    fromId = defaultSourceCard,
                                                    toIsPocket = true,
                                                    toId = pocket.id,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION: ANALISIS KEUANGAN
                item(key = "finance_analytics_section") {
                    AnimatedScrollReveal(index = 3) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            FinanceAnalyticsSection(
                                cards = cards,
                                pockets = pockets,
                                transactions = transactions,
                                amountsHidden = amountsHidden,
                                onSelectAccountFilter = { filterKey ->
                                    selectedAccountFilter = if (selectedAccountFilter == filterKey) "Semua" else filterKey
                                },
                                onOpenFullCategorySheet = { showCategorySheet = true },
                            )
                        }
                    }
                }

                // Inline Search Bar
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedVisibility(visible = showSearchBar) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Cari judul transaksi, kartu, kantong, pesanan...",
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
                                    .testTag("finance_search_input"),
                            )
                        }
                    }
                }

                // Filter Pills + Section Header
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StudioCatalogConstants.allTransactionFilterTypes.forEach { filter ->
                                NeoFilterChip(
                                    label = filter,
                                    selected = filter == selectedTypeFilter,
                                    onClick = { selectedTypeFilter = filter },
                                    testTag = "finance_filter_${filter.lowercase()}",
                                )
                            }
                        }

                        if (cards.isNotEmpty() || pockets.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NeoFilterChip(
                                    label = "Semua Sumber",
                                    selected = selectedAccountFilter == "Semua",
                                    onClick = { selectedAccountFilter = "Semua" },
                                    testTag = "finance_account_filter_all",
                                )
                                cards.forEach { c ->
                                    val key = "card:${c.id}"
                                    NeoFilterChip(
                                        label = c.bankName,
                                        selected = selectedAccountFilter == key,
                                        onClick = {
                                            selectedAccountFilter = if (selectedAccountFilter == key) "Semua" else key
                                        },
                                        testTag = "finance_account_filter_${c.id}",
                                    )
                                }
                                pockets.forEach { p ->
                                    val key = "pocket:${p.id}"
                                    NeoFilterChip(
                                        label = p.name,
                                        selected = selectedAccountFilter == key,
                                        onClick = {
                                            selectedAccountFilter = if (selectedAccountFilter == key) "Semua" else key
                                        },
                                        testTag = "finance_account_filter_${p.id}",
                                    )
                                }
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
                                selectedValue = selectedCategoryFilter,
                                options = availableTxCategories,
                                onSelected = { selectedCategoryFilter = it },
                                testTag = "finance_filter_category",
                            )
                            if (monthOptions.size > 1) {
                                NeoDropdownFilterChip(
                                    prefixLabel = "Periode",
                                    selectedValue = selectedMonthFilter,
                                    options = monthOptions.map { it.first },
                                    optionLabel = { key -> monthLabelByKey[key] ?: key },
                                    onSelected = { selectedMonthFilter = it },
                                    testTag = "finance_filter_month",
                                )
                            }
                            NeoDropdownFilterChip(
                                prefixLabel = "Nominal",
                                selectedValue = selectedAmountRangeFilter,
                                options = amountRangeOptions,
                                onSelected = { selectedAmountRangeFilter = it },
                                testTag = "finance_filter_amount",
                            )
                            if (hasActiveTxFilter) {
                                NeoResetFilterChip(
                                    onClick = resetAllTxFilters,
                                    testTag = "finance_filter_reset",
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Riwayat Transaksi",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${filteredTransactions.size} dari ${transactions.size} catatan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            NeoViewModeToggle(
                                isTableView = isTableView,
                                onToggle = { isTableView = it },
                                testTagPrefix = "finance",
                            )
                        }
                    }
                }

                when (transactionsState) {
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
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                NeoGroupedCard {
                                    Text(
                                        text = transactionsState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (filteredTransactions.isEmpty()) {
                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoEmptyStateCard(
                                        icon = Icons.Outlined.AccountBalanceWallet,
                                        title = if (transactions.isEmpty()) "Belum ada catatan keuangan" else "Transaksi tidak ditemukan",
                                        message = "Catat pemasukan DP/pelunasan maupun pengeluaran tim, cetak album, dan pemindahan dana antar kartu/kantong.",
                                        actionLabel = if (transactions.isEmpty()) "Catat Transaksi Baru" else "Reset Filter",
                                        onAction = {
                                            if (transactions.isEmpty()) {
                                                onAddTransaction("Pemasukan", cards.firstOrNull()?.id.orEmpty(), "")
                                            } else {
                                                resetAllTxFilters()
                                            }
                                        },
                                        testTag = "empty_add_transaction_button",
                                    )
                                }
                            }
                        } else if (isTableView) {
                            item {
                                val cardNameById = remember(cards) { cards.associate { it.id to it.bankName } }
                                val pocketNameById = remember(pockets) { pockets.associate { it.id to it.name } }
                                val columns = remember(cardNameById, pocketNameById, amountsHidden) {
                                    listOf(
                                        NeoTableColumn<StudioTransaction>(
                                            header = "Tanggal",
                                            width = 104.dp,
                                            isMono = true,
                                            value = { it.date },
                                        ),
                                        NeoTableColumn(
                                            header = "Tipe",
                                            width = 102.dp,
                                            isBold = true,
                                            accentColor = { tx ->
                                                when (tx.type) {
                                                    "Pemasukan" -> NeoEmerald
                                                    "Transfer" -> NeoViolet
                                                    else -> NeoRed
                                                }
                                            },
                                            value = { it.type },
                                        ),
                                        NeoTableColumn(
                                            header = "Judul Transaksi",
                                            width = 185.dp,
                                            isBold = true,
                                            value = { it.title },
                                        ),
                                        NeoTableColumn(
                                            header = "Kategori",
                                            width = 148.dp,
                                            value = { it.category },
                                        ),
                                        NeoTableColumn(
                                            header = "Nominal",
                                            width = 142.dp,
                                            alignEnd = true,
                                            isMono = true,
                                            isBold = true,
                                            accentColor = { tx ->
                                                when (tx.type) {
                                                    "Pemasukan" -> NeoEmerald
                                                    "Transfer" -> NeoViolet
                                                    else -> NeoRed
                                                }
                                            },
                                            value = { tx ->
                                                val prefix = when (tx.type) {
                                                    "Pemasukan" -> "+"
                                                    "Transfer" -> "⇄"
                                                    else -> "-"
                                                }
                                                if (amountsHidden) "$prefix •••••" else "$prefix ${formatIdr(tx.amount)}"
                                            },
                                        ),
                                        NeoTableColumn(
                                            header = "Metode",
                                            width = 128.dp,
                                            value = { it.paymentMethod },
                                        ),
                                        NeoTableColumn(
                                            header = "Kartu / Kantong",
                                            width = 165.dp,
                                            value = { tx ->
                                                val src = pocketNameById[tx.pocketId]
                                                    ?: cardNameById[tx.cardId]
                                                    ?: ""
                                                val dst = pocketNameById[tx.targetPocketId]
                                                    ?: cardNameById[tx.targetCardId]
                                                    ?: ""
                                                if (tx.type == "Transfer" && dst.isNotBlank()) {
                                                    "$src → $dst"
                                                } else {
                                                    listOfNotNull(
                                                        cardNameById[tx.cardId],
                                                        pocketNameById[tx.pocketId],
                                                    ).joinToString(" / ")
                                                }
                                            },
                                        ),
                                        NeoTableColumn(
                                            header = "Kode Order",
                                            width = 115.dp,
                                            isMono = true,
                                            value = { it.relatedOrderNumber },
                                        ),
                                        NeoTableColumn(
                                            header = "Catatan",
                                            width = 200.dp,
                                            value = { it.notes },
                                        ),
                                    )
                                }
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoDataTableCard(
                                        items = filteredTransactions,
                                        columns = columns,
                                        onRowClick = { selectedDetailTx = it },
                                        testTagPrefix = "finance",
                                        tableTitle = "Tabel Riwayat Transaksi",
                                    )
                                }
                            }
                        } else {
                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    NeoGroupedCard {
                                        filteredTransactions.forEachIndexed { idx, tx ->
                                            val isIncome = tx.type == "Pemasukan"
                                            val isTransfer = tx.type == "Transfer"
                                            val prefix = when {
                                                isTransfer -> "⇄"
                                                isIncome -> "+"
                                                else -> "-"
                                            }
                                            val accentColor = when {
                                                isTransfer -> NeoViolet
                                                isIncome -> NeoEmerald
                                                else -> NeoRed
                                            }
                                            val bgColor = when {
                                                isTransfer -> NeoViolet
                                                isIncome -> NeoEmerald
                                                else -> NeoRed
                                            }
                                            val rowIcon = when {
                                                isTransfer -> Icons.Rounded.SwapHoriz
                                                isIncome -> Icons.Rounded.ArrowDownward
                                                else -> Icons.Rounded.ArrowUpward
                                            }
                                            val amountText = if (amountsHidden) {
                                                "$prefix •••••"
                                            } else {
                                                "$prefix ${formatIdr(tx.amount)}"
                                            }
                                            val subtitleParts = listOf(
                                                tx.date,
                                                tx.paymentMethod,
                                                tx.relatedOrderNumber,
                                            ).filter { it.isNotBlank() }.joinToString(" · ")

                                            NeoListRowItem(
                                                icon = rowIcon,
                                                iconTint = Color.White,
                                                iconBg = bgColor,
                                                title = tx.title,
                                                badgeText = tx.category,
                                                subtitle = subtitleParts,
                                                trailingAmount = amountText,
                                                trailingAmountColor = accentColor,
                                                statusBadge = tx.type,
                                                onClick = { selectedDetailTx = tx },
                                                testTag = "finance_row_${idx}",
                                            )
                                            if (idx < filteredTransactions.lastIndex) {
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
                                    text = "Catat Transaksi Baru",
                                    icon = Icons.Rounded.Add,
                                    onClick = {
                                        onAddTransaction("Pemasukan", cards.firstOrNull()?.id.orEmpty(), "")
                                    },
                                    testTag = "add_transaction_button",
                                )
                            }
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
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 16.dp),
            )
            }
        }
    }

    // Card Detail Sheet
    val liveDetailCard = detailCardId?.let { cid -> cards.firstOrNull { it.id == cid } }
    if (liveDetailCard != null) {
        val linkedPockets = pockets.filter { it.linkedCardId == liveDetailCard.id }
        val cardTxs = transactions.filter {
            it.cardId == liveDetailCard.id || it.targetCardId == liveDetailCard.id
        }
        CardDetailSheet(
            card = liveDetailCard,
            linkedPockets = linkedPockets,
            cardTransactions = cardTxs,
            amountsHidden = amountsHidden,
            onDismiss = { detailCardId = null },
            onAddIncomeToCard = { card ->
                detailCardId = null
                onAddTransaction("Pemasukan", card.id, "")
            },
            onAddExpenseFromCard = { card ->
                detailCardId = null
                onAddTransaction("Pengeluaran", card.id, "")
            },
            onTransferFromCard = { card ->
                detailCardId = null
                transferSheetConfig = TransferSheetConfig(
                    fromIsPocket = false,
                    fromId = card.id,
                    toIsPocket = pockets.isNotEmpty(),
                    toId = pockets.firstOrNull { it.linkedCardId == card.id }?.id
                        ?: pockets.firstOrNull()?.id
                        ?: cards.firstOrNull { it.id != card.id }?.id.orEmpty(),
                )
            },
            onEditCard = { card ->
                detailCardId = null
                editingCardSheet = card
            },
            onDeleteCard = { card ->
                onDeleteCard(card) { detailCardId = null }
            },
            onOpenPocket = { pocket ->
                detailCardId = null
                detailPocketId = pocket.id
            },
        )
    }

    if (showNewCardSheet || editingCardSheet != null) {
        CardFormSheet(
            initialCard = editingCardSheet,
            isSaving = isSaving,
            onDismiss = {
                showNewCardSheet = false
                editingCardSheet = null
            },
            onSave = { card ->
                onSaveCard(card) {
                    showNewCardSheet = false
                    editingCardSheet = null
                }
            },
        )
    }

    // Pocket Detail Sheet
    val liveDetailPocket = detailPocketId?.let { pid -> pockets.firstOrNull { it.id == pid } }
    if (liveDetailPocket != null) {
        val linkedCard = cards.firstOrNull { it.id == liveDetailPocket.linkedCardId }
        val pocketTxs = transactions.filter {
            it.pocketId == liveDetailPocket.id || it.targetPocketId == liveDetailPocket.id
        }
        PocketDetailSheet(
            pocket = liveDetailPocket,
            linkedCard = linkedCard,
            pocketTransactions = pocketTxs,
            amountsHidden = amountsHidden,
            onDismiss = { detailPocketId = null },
            onTopUpFromCard = { pocket ->
                detailPocketId = null
                transferSheetConfig = TransferSheetConfig(
                    fromIsPocket = false,
                    fromId = pocket.linkedCardId.ifBlank { cards.firstOrNull()?.id.orEmpty() },
                    toIsPocket = true,
                    toId = pocket.id,
                )
            },
            onWithdrawToCard = { pocket ->
                detailPocketId = null
                transferSheetConfig = TransferSheetConfig(
                    fromIsPocket = true,
                    fromId = pocket.id,
                    toIsPocket = false,
                    toId = pocket.linkedCardId.ifBlank { cards.firstOrNull()?.id.orEmpty() },
                )
            },
            onAddExpenseFromPocket = { pocket ->
                detailPocketId = null
                onAddTransaction("Pengeluaran", pocket.linkedCardId, pocket.id)
            },
            onEditPocket = { pocket ->
                detailPocketId = null
                editingPocketSheet = pocket
            },
            onDeletePocket = { pocket ->
                onDeletePocket(pocket) { detailPocketId = null }
            },
        )
    }

    if (showNewPocketSheet || editingPocketSheet != null) {
        PocketFormSheet(
            initialPocket = editingPocketSheet,
            cards = cards,
            isSaving = isSaving,
            onDismiss = {
                showNewPocketSheet = false
                editingPocketSheet = null
            },
            onSave = { pocket ->
                onSavePocket(pocket) {
                    showNewPocketSheet = false
                    editingPocketSheet = null
                }
            },
        )
    }

    transferSheetConfig?.let { cfg ->
        TransferFundsSheet(
            cards = cards,
            pockets = pockets,
            initialFromIsPocket = cfg.fromIsPocket,
            initialFromId = cfg.fromId,
            initialToIsPocket = cfg.toIsPocket,
            initialToId = cfg.toId,
            isSaving = isSaving,
            onDismiss = { transferSheetConfig = null },
            onConfirmTransfer = { fromIsPocket, fromId, toIsPocket, toId, amount, notes ->
                onTransferFunds(fromIsPocket, fromId, toIsPocket, toId, amount, notes) {
                    transferSheetConfig = null
                }
            },
        )
    }

    // Detail Sheet when tapping a transaction row
    if (selectedDetailTx != null) {
        val tx = selectedDetailTx!!
        val isIncome = tx.type == "Pemasukan"
        val isTransfer = tx.type == "Transfer"
        val txAccent = when {
            isTransfer -> NeoViolet
            isIncome -> NeoEmerald
            else -> NeoRed
        }
        val txBg = when {
            isTransfer -> neoSemanticBg(NeoVioletBg, NeoViolet)
            isIncome -> neoSemanticBg(NeoEmeraldBg, NeoEmerald)
            else -> neoSemanticBg(NeoRedBg, NeoRed)
        }
        val txPrefix = when {
            isTransfer -> "⇄"
            isIncome -> "+"
            else -> "-"
        }
        val linkedCardName = cards.firstOrNull { it.id == tx.cardId }?.bankName
        val linkedPocketName = pockets.firstOrNull { it.id == tx.pocketId }?.name

        ModalBottomSheet(
            onDismissRequest = { selectedDetailTx = null },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = txAccent,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = tx.type,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Text(
                        text = tx.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "$txPrefix ${formatIdr(tx.amount)}",
                    style = MaterialTheme.typography.displaySmall,
                    color = txAccent,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FinanceDetailPair("Kategori", tx.category)
                        FinanceDetailPair("Metode / Sumber", tx.paymentMethod)
                        if (!linkedCardName.isNullOrBlank()) {
                            FinanceDetailPair("Kartu Terhubung", linkedCardName)
                        }
                        if (!linkedPocketName.isNullOrBlank()) {
                            FinanceDetailPair("Kantong Terhubung", linkedPocketName)
                        }
                        if (tx.relatedOrderNumber.isNotBlank()) {
                            FinanceDetailPair("Pesanan Terhubung", tx.relatedOrderNumber)
                        }
                        if (tx.notes.isNotBlank()) {
                            FinanceDetailPair("Catatan", tx.notes)
                        }
                    }
                }

                if (tx.receiptUri.isNotBlank()) {
                    Text(
                        text = "Bukti Struk / Transfer",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    AsyncImage(
                        model = tx.receiptUri,
                        contentDescription = "Bukti transaksi",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!isTransfer) {
                        Button(
                            onClick = {
                                selectedDetailTx = null
                                onEditTransaction(tx)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("sheet_edit_transaction_button"),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit")
                        }
                    }

                    Surface(
                        onClick = {
                            selectedDetailTx = null
                            txToDelete = tx
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = NeoRed,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("sheet_delete_transaction_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hapus",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Category Breakdown Sheet
    if (showCategorySheet) {
        val incomeByCat = remember(transactions) {
            transactions.filter { it.type == "Pemasukan" }
                .groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
                .toList()
                .sortedByDescending { it.second }
        }
        val expenseByCat = remember(transactions) {
            transactions.filter { it.type == "Pengeluaran" }
                .groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
                .toList()
                .sortedByDescending { it.second }
        }

        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Ringkasan per Kategori", style = MaterialTheme.typography.headlineSmall)

                CategoryBreakdownSection(
                    title = "Pemasukan",
                    total = totalIncome,
                    entries = incomeByCat,
                    accentColor = NeoEmerald,
                )

                HorizontalDivider(color = neoDividerColor())

                CategoryBreakdownSection(
                    title = "Pengeluaran",
                    total = totalExpense,
                    entries = expenseByCat,
                    accentColor = NeoRed,
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (txToDelete != null) {
        val target = txToDelete!!
        AlertDialog(
            onDismissRequest = { txToDelete = null },
            title = { Text("Hapus Transaksi?") },
            text = { Text("${target.title} (${formatIdr(target.amount)}) akan dihapus dan saldo kartu/kantong akan disesuaikan kembali.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        txToDelete = null
                        onDeleteTransaction(target)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { txToDelete = null }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun CategoryBreakdownSection(
    title: String,
    total: Long,
    entries: List<Pair<String, Long>>,
    accentColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = formatIdr(total),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
            )
        }
        if (entries.isEmpty()) {
            Text(
                text = "Belum ada catatan $title.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            entries.forEach { (cat, amount) ->
                val ratio = if (total > 0L) (amount.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                val animRatio = animateProgressValue(ratio)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(cat, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${formatIdr(amount)} (${(ratio * 100f).toInt()}%)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animRatio },
                        color = accentColor,
                        trackColor = neoSoftMutedColor(),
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
}

@Composable
private fun FinanceDetailPair(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TransactionFormScreen(
    initialTransaction: StudioTransaction? = null,
    defaultType: String = "Pemasukan",
    defaultCardId: String = "",
    defaultPocketId: String = "",
    orders: List<StudioOrder>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    isSaving: Boolean,
    onSave: (StudioTransaction) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialTransaction != null && initialTransaction.id.isNotBlank()

    var type by remember(initialTransaction, defaultType) {
        mutableStateOf(initialTransaction?.type?.ifBlank { defaultType } ?: defaultType)
    }
    val categoryOptions = if (type == "Pemasukan") {
        StudioCatalogConstants.incomeCategories
    } else {
        StudioCatalogConstants.expenseCategories
    }

    var title by remember(initialTransaction) { mutableStateOf(initialTransaction?.title ?: "") }
    var amountText by remember(initialTransaction) {
        mutableStateOf(
            if ((initialTransaction?.amount ?: 0L) > 0L) initialTransaction?.amount.toString() else "",
        )
    }
    var category by remember(initialTransaction, defaultType) {
        mutableStateOf(
            initialTransaction?.category?.takeIf { it.isNotBlank() }
                ?: if (defaultType == "Pemasukan") {
                    StudioCatalogConstants.incomeCategories.first()
                } else {
                    StudioCatalogConstants.expenseCategories.first()
                },
        )
    }
    var date by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.date?.ifBlank { todayFormattedDate() } ?: todayFormattedDate())
    }
    var selectedPocketId by remember(initialTransaction, defaultPocketId) {
        mutableStateOf(initialTransaction?.pocketId?.takeIf { it.isNotBlank() } ?: defaultPocketId)
    }
    var selectedCardId by remember(initialTransaction, defaultCardId, cards, pockets) {
        val initCid = initialTransaction?.cardId?.takeIf { it.isNotBlank() }
            ?: defaultCardId.takeIf { it.isNotBlank() }
            ?: pockets.firstOrNull { it.id == (initialTransaction?.pocketId ?: defaultPocketId) }?.linkedCardId
            ?: cards.firstOrNull()?.id.orEmpty()
        mutableStateOf(initCid)
    }
    var paymentMethod by remember(initialTransaction, selectedCardId, selectedPocketId, cards, pockets) {
        val initialLabel = initialTransaction?.paymentMethod?.takeIf { it.isNotBlank() }
        val resolved = initialLabel ?: run {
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
    var relatedOrderNumber by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.relatedOrderNumber ?: "")
    }
    var receiptUri by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.receiptUri ?: "")
    }
    var notes by remember(initialTransaction) {
        mutableStateOf(initialTransaction?.notes ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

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
                title = if (isEditing) "Edit Transaksi" else "Catat Transaksi",
                subtitle = type,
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
                // Type Toggle Card
                NeoGroupedCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StudioCatalogConstants.transactionTypes.forEach { option ->
                            val selected = option == type
                            val activeColor = if (option == "Pemasukan") NeoEmerald else NeoRed
                            Surface(
                                onClick = {
                                    if (type != option) {
                                        type = option
                                        category = if (option == "Pemasukan") {
                                            StudioCatalogConstants.incomeCategories.first()
                                        } else {
                                            StudioCatalogConstants.expenseCategories.first()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) activeColor else neoSoftMutedColor(),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("tx_type_${option.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (option == "Pemasukan") Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                NeoSectionHeader(title = "Rincian Transaksi")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Judul / Keterangan Transaksi *",
                            value = title,
                            onValueChange = { title = it },
                            placeholder = if (type == "Pemasukan") {
                                "Contoh: DP Akad & Resepsi Salsa & Bagas"
                            } else {
                                "Contoh: Fee Fotografer & Cetak Album"
                            },
                            testTag = "tx_title_input",
                        )

                        NeoFormTextField(
                            label = "Nominal (Rp) *",
                            value = amountText,
                            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            helperText = "Terbaca: ${formatIdr(parsedAmount)}",
                            keyboardType = KeyboardType.Number,
                            testTag = "tx_amount_input",
                        )

                        NeoDropdownField(
                            label = "Kategori",
                            selectedValue = if (category in categoryOptions) category else categoryOptions.first(),
                            options = categoryOptions,
                            onSelected = { category = it },
                            testTag = "tx_category_dropdown",
                        )

                        NeoDateField(
                            label = "Tanggal Transaksi *",
                            value = date,
                            onValueChange = { date = it },
                            testTag = "tx_date_input",
                        )

                        if (cards.isNotEmpty()) {
                            val cardOptions = cards.map { "${it.bankName} (${it.category} · ${formatRp(it.balance)})" } +
                                listOf("Metode Lainnya (Tanpa Kartu)")
                            val selectedCard = cards.firstOrNull { it.id == selectedCardId }
                            val selectedCardLabel = selectedCard?.let {
                                "${it.bankName} (${it.category} · ${formatRp(it.balance)})"
                            } ?: "Metode Lainnya (Tanpa Kartu)"

                            NeoDropdownField(
                                label = if (type == "Pemasukan") "Masuk ke Kartu (Bank / Tunai)" else "Sumber Kartu (Bank / Tunai)",
                                selectedValue = selectedCardLabel,
                                options = cardOptions,
                                onSelected = { chosen ->
                                    val idx = cardOptions.indexOf(chosen)
                                    if (idx in cards.indices) {
                                        val pickedCard = cards[idx]
                                        selectedCardId = pickedCard.id
                                        val currentPocket = pockets.firstOrNull { it.id == selectedPocketId }
                                        paymentMethod = if (currentPocket != null) {
                                            "${pickedCard.bankName} · ${currentPocket.name}"
                                        } else {
                                            pickedCard.bankName
                                        }
                                    } else {
                                        selectedCardId = ""
                                    }
                                },
                                helperText = selectedCard?.let { "Saldo kartu saat ini: ${formatRp(it.balance)}" },
                                testTag = "tx_card_dropdown",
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
                                label = "Kantong Keuangan (Opsional)",
                                selectedValue = selectedPocketLabel,
                                options = pocketOptions,
                                onSelected = { chosen ->
                                    val idx = pocketOptions.indexOf(chosen) - 1
                                    if (idx in pockets.indices) {
                                        val pickedPocket = pockets[idx]
                                        selectedPocketId = pickedPocket.id
                                        if (pickedPocket.linkedCardId.isNotBlank()) {
                                            selectedCardId = pickedPocket.linkedCardId
                                        }
                                        val cardObj = cards.firstOrNull { it.id == selectedCardId }
                                        paymentMethod = if (cardObj != null) {
                                            "${cardObj.bankName} · ${pickedPocket.name}"
                                        } else {
                                            pickedPocket.name
                                        }
                                    } else {
                                        selectedPocketId = ""
                                        val cardObj = cards.firstOrNull { it.id == selectedCardId }
                                        if (cardObj != null) paymentMethod = cardObj.bankName
                                    }
                                },
                                helperText = selectedPocket?.let {
                                    "Saldo kantong ${it.name}: ${formatRp(it.balance)} (saldo akan diperbarui otomatis)."
                                } ?: "Jika dipilih, saldo kantong akan bertambah/berkurang otomatis.",
                                testTag = "tx_pocket_dropdown",
                            )
                        }

                        if (selectedCardId.isBlank() && selectedPocketId.isBlank()) {
                            NeoDropdownField(
                                label = "Metode Pembayaran",
                                selectedValue = paymentMethod,
                                options = StudioCatalogConstants.paymentMethods,
                                onSelected = { paymentMethod = it },
                                testTag = "tx_method_dropdown",
                            )
                        }

                        if (orders.isNotEmpty()) {
                            val orderOptions = listOf("Tidak terhubung pesanan") +
                                orders.map { "${it.orderNumber} · ${it.brideName}" }
                            val currentOrderLabel = orders.firstOrNull { it.orderNumber == relatedOrderNumber }
                                ?.let { "${it.orderNumber} · ${it.brideName}" }
                                ?: "Tidak terhubung pesanan"

                            NeoDropdownField(
                                label = "Hubungkan ke Pesanan (opsional)",
                                selectedValue = currentOrderLabel,
                                options = orderOptions,
                                onSelected = { chosen ->
                                    val idx = orderOptions.indexOf(chosen) - 1
                                    relatedOrderNumber = if (idx in orders.indices) {
                                        orders[idx].orderNumber
                                    } else {
                                        ""
                                    }
                                },
                                testTag = "tx_order_dropdown",
                            )
                        }

                        NeoPhotoPickerField(
                            label = "Bukti Struk / Transfer (opsional)",
                            uriString = receiptUri,
                            emptyText = "Pilih foto struk atau bukti transfer",
                            onUriSelected = { receiptUri = it },
                            testTag = "tx_receipt_picker",
                        )

                        NeoFormTextField(
                            label = "Catatan",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Detail tambahan transaksi",
                            singleLine = false,
                            minLines = 2,
                            testTag = "tx_notes_input",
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
                            title.isBlank() -> "Judul transaksi wajib diisi."
                            parsedAmount <= 0L -> "Nominal transaksi harus lebih dari Rp 0."
                            else -> null
                        }
                        if (validationError == null) {
                            onSave(
                                StudioTransaction(
                                    id = initialTransaction?.id ?: "",
                                    type = type,
                                    title = title.trim(),
                                    category = category,
                                    amount = parsedAmount,
                                    date = date.ifBlank { todayFormattedDate() },
                                    paymentMethod = paymentMethod,
                                    cardId = selectedCardId,
                                    pocketId = selectedPocketId,
                                    targetCardId = initialTransaction?.targetCardId.orEmpty(),
                                    targetPocketId = initialTransaction?.targetPocketId.orEmpty(),
                                    relatedOrderNumber = relatedOrderNumber,
                                    receiptUri = receiptUri,
                                    notes = notes.trim(),
                                    createdAt = initialTransaction?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialTransaction?.updatedAt ?: System.currentTimeMillis(),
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
                        .testTag("save_transaction_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Transaksi" else "Simpan $type",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
