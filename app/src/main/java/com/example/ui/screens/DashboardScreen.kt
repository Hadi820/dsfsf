package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioClient
import com.example.data.model.StudioLead
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioPocket
import com.example.data.model.StudioProfile
import com.example.data.model.StudioPromo
import com.example.data.model.StudioTeamMember
import com.example.data.model.StudioTeamPayment
import com.example.data.model.StudioTransaction
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.parseStudioDateParts
import com.example.ui.components.AnimatedScrollReveal
import com.example.ui.components.DashboardAnalyticsCard
import com.example.ui.components.NeoBadgeVariant
import com.example.ui.components.NeoButtonSize
import com.example.ui.components.NeoGradientCard
import com.example.ui.components.NeoGradientCardStyle
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoOutlineButton
import com.example.ui.components.NeoPrimaryButton
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoShowcaseCard
import com.example.ui.components.NeoSolidBadge
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.components.ScrollToTopPillButton
import com.example.ui.components.animateLongValue
import com.example.ui.components.animateProgressValue
import com.example.ui.components.heroScrollParallax
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoPrimaryDark
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSuccessLight
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.PrimaryBlueGradient
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoDividerColor
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun DashboardScreen(
    profile: StudioProfile,
    orders: List<StudioOrder>,
    leads: List<StudioLead>,
    clients: List<StudioClient>,
    packages: List<StudioPackage>,
    promos: List<StudioPromo>,
    transactions: List<StudioTransaction>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    teamMembers: List<StudioTeamMember> = emptyList(),
    teamPayments: List<StudioTeamPayment> = emptyList(),
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddOrder: () -> Unit,
    onAddLead: () -> Unit,
    onOpenPromos: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTeam: () -> Unit = {},
    onAddTeamMember: () -> Unit = {},
    onOpenOrdersTab: () -> Unit,
    onOpenLeadsTab: () -> Unit,
    onOpenClientsTab: () -> Unit,
    onOpenPackagesTab: () -> Unit,
    onOpenOrderDetail: (StudioOrder) -> Unit,
) {
    val activeOrders = remember(orders) { orders.filter { it.status != "Dibatalkan" } }
    val totalRevenue = remember(activeOrders) { activeOrders.sumOf { it.totalAfterPromo } }
    val totalCollected = remember(activeOrders) { activeOrders.sumOf { it.settlementReceived } }
    val totalRemaining = remember(activeOrders) { activeOrders.sumOf { it.remainingBalance } }
    val waitingDpCount = remember(activeOrders) { activeOrders.count { it.status == "Menunggu" } }

    val activeLeads = remember(leads) { leads.filter { it.stage != "Batal" && it.stage != "Deal" } }
    val hotLeadsCount = remember(leads) { leads.count { it.stage == "Penawaran" || it.stage == "Survey / Meet" } }
    val leadPipelineValue = remember(activeLeads) { activeLeads.sumOf { it.estimatedBudget } }
    val activePromosCount = remember(promos) { promos.count { it.active } }
    val unpaidHonorCount = remember(teamPayments) { teamPayments.count { it.status != "Lunas" } }
    val unpaidHonorTotal = remember(teamPayments) {
        teamPayments.filter { it.status != "Lunas" }.sumOf { it.amount }
    }

    val totalIncome = remember(transactions) {
        transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }
    }
    val totalExpense = remember(transactions) {
        transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
    }
    val netCashflow = totalIncome - totalExpense
    val totalCardsBalance = remember(cards) { cards.sumOf { it.balance } }
    val totalPocketsBalance = remember(pockets) { pockets.sumOf { it.balance } }
    val totalLiquidity = totalCardsBalance + totalPocketsBalance

    val collectionRatio = if (totalRevenue > 0L) {
        (totalCollected.toFloat() / totalRevenue.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val collectionPercent = (collectionRatio * 100f).toInt()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollTop by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }
    val animatedRevenue = animateLongValue(totalRevenue)
    val animatedCollectionRatio = animateProgressValue(collectionRatio)
    val animatedLiquidity = animateLongValue(totalLiquidity)

    val mask: (Long) -> String = { amount ->
        if (amountsHidden) "IDR. •••••••" else formatIdr(amount)
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 76.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "dash_header") {
            NeoTopGreetingHeader(
                badgeText = "Ringkasan Studio",
                greetingTitle = "Halo, ${profile.studioName}",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
            )
        }

        // Hero Revenue Overview Card (Bold Primary Blue Gradient)
        item(key = "dash_hero") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heroScrollParallax(listState),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryBlueGradient),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total Pendapatan Aktif",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Surface(
                                color = NeoPrimaryDark,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(NeoSuccessLight),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$collectionPercent% Terkumpul",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Text(
                            text = mask(animatedRevenue),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.testTag("dashboard_total_revenue"),
                        )

                        LinearProgressIndicator(
                            progress = { animatedCollectionRatio },
                            color = NeoSuccessLight,
                            trackColor = NeoPrimaryDark,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "Pelunasan diterima",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.90f),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mask(totalCollected),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Sisa tagihan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.90f),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mask(totalRemaining),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3 Quick Actions (Screenshot 2 & 3 Neo pattern)
        item {
            NeoThreeActionRow(
                actions = listOf(
                    NeoQuickAction(
                        label = "Buat Pesanan",
                        icon = Icons.Rounded.Add,
                        isPrimaryDark = true,
                        testTag = "dashboard_add_order_action",
                        onClick = onAddOrder,
                    ),
                    NeoQuickAction(
                        label = "Keuangan",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        accentColor = NeoEmerald,
                        testTag = "dashboard_finance_action",
                        onClick = onOpenFinance,
                    ),
                    NeoQuickAction(
                        label = "Tambah Lead",
                        icon = Icons.Rounded.PersonAdd,
                        accentColor = NeoViolet,
                        testTag = "dashboard_add_lead_action",
                        onClick = onAddLead,
                    ),
                ),
            )
        }

        // Actionable Studio Attention Strip
        if (waitingDpCount > 0 || unpaidHonorCount > 0 || activeLeads.isNotEmpty()) {
            item(key = "dash_attention") {
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NeoWarningDark),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "Perlu Perhatian",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeoHeadingText,
                            )
                        }

                        if (waitingDpCount > 0) {
                            DashboardAttentionItem(
                                title = "$waitingDpCount pesanan menunggu DP",
                                trailing = "Cek Pesanan",
                                accentColor = NeoWarningDark,
                                onClick = onOpenOrdersTab,
                                testTag = "attention_waiting_dp",
                            )
                        }
                        if (unpaidHonorCount > 0) {
                            DashboardAttentionItem(
                                title = "$unpaidHonorCount honor tim belum dibayar (${mask(unpaidHonorTotal)})",
                                trailing = "Bayar Honor",
                                accentColor = NeoRed,
                                onClick = onOpenTeam,
                                testTag = "attention_unpaid_honor",
                            )
                        }
                        if (activeLeads.isNotEmpty()) {
                            DashboardAttentionItem(
                                title = "${activeLeads.size} prospek leads perlu follow-up",
                                trailing = "Lihat Leads",
                                accentColor = NeoViolet,
                                onClick = onOpenLeadsTab,
                                testTag = "attention_active_leads",
                            )
                        }
                    }
                }
            }
        }

        // 2x2 KPI Summary Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NeoSectionHeader(title = "Ringkasan Operasional")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DashboardKpiTile(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        iconTint = Color.White,
                        iconBg = NeoBlue,
                        label = "Pesanan Aktif",
                        value = "${activeOrders.size}",
                        caption = "$waitingDpCount tunggu DP",
                        onClick = onOpenOrdersTab,
                        testTag = "kpi_orders_card",
                        modifier = Modifier.weight(1f),
                    )
                    DashboardKpiTile(
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        iconTint = Color.White,
                        iconBg = NeoEmerald,
                        label = "Prospek Leads",
                        value = "${activeLeads.size}",
                        caption = "$hotLeadsCount tahap lanjut",
                        onClick = onOpenLeadsTab,
                        testTag = "kpi_leads_card",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DashboardKpiTile(
                        icon = Icons.Outlined.People,
                        iconTint = Color.White,
                        iconBg = NeoViolet,
                        label = "Total Klien",
                        value = "${clients.size}",
                        caption = "Profil tersimpan",
                        onClick = onOpenClientsTab,
                        testTag = "kpi_clients_card",
                        modifier = Modifier.weight(1f),
                    )
                    DashboardKpiTile(
                        icon = Icons.Outlined.LocalOffer,
                        iconTint = Color.White,
                        iconBg = NeoWarningDark,
                        label = "Promo Aktif",
                        value = "$activePromosCount",
                        caption = "${packages.size} paket aktif",
                        onClick = onOpenPromos,
                        testTag = "kpi_promos_card",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Cashflow & Finance Summary Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Arus Kas & Keuangan",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenFinance)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("dashboard_open_finance_link"),
                    ) {
                        Text(
                            text = "Kelola Keuangan",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoIndigo,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Buka halaman Keuangan",
                            tint = NeoIndigo,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                NeoGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenFinance)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = if (cards.isNotEmpty() || pockets.isNotEmpty()) {
                                        "Total Saldo Kartu & Kantong"
                                    } else {
                                        "Saldo Bersih Kas"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (cards.isNotEmpty() || pockets.isNotEmpty()) {
                                        if (amountsHidden) "Rp •••••••" else formatRp(animatedLiquidity)
                                    } else {
                                        mask(netCashflow)
                                    },
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (netCashflow >= 0L || totalLiquidity > 0L) MaterialTheme.colorScheme.onSurface else NeoRed,
                                    modifier = Modifier.testTag("dashboard_net_cashflow"),
                                )
                            }
                            NeoSolidBadge(
                                text = "${transactions.size} transaksi",
                                variant = if (netCashflow >= 0L) NeoBadgeVariant.SUCCESS else NeoBadgeVariant.FAILED,
                            )
                        }

                        if (cards.isNotEmpty() || pockets.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                cards.take(2).forEachIndexed { idx, card ->
                                    val gradStyle = if (idx == 0) {
                                        NeoGradientCardStyle.PRIMARY_BLUE
                                    } else {
                                        NeoGradientCardStyle.EMERALD
                                    }
                                    NeoGradientCard(
                                        style = gradStyle,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = "${card.bankName} · ${card.category}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (amountsHidden) "Rp •••••" else formatRp(card.balance),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                NeoGradientCard(
                                    style = NeoGradientCardStyle.VIOLET,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "${pockets.size} Kantong",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (amountsHidden) "Rp •••••" else formatRp(totalPocketsBalance),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = neoDividerColor())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(NeoEmerald),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Pemasukan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeoSecondaryText,
                                    )
                                    Text(
                                        text = mask(totalIncome),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeoEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(NeoRed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Pengeluaran",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeoSecondaryText,
                                    )
                                    Text(
                                        text = mask(totalExpense),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeoRed,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Analisis Performa Studio & Keuangan
        item(key = "dash_analytics") {
            AnimatedScrollReveal(index = 2) {
                DashboardAnalyticsCard(
                    orders = orders,
                    leads = leads,
                    cards = cards,
                    pockets = pockets,
                    transactions = transactions,
                    amountsHidden = amountsHidden,
                    onOpenFinance = onOpenFinance,
                    onOpenOrders = onOpenOrdersTab,
                    onOpenLeads = onOpenLeadsTab,
                )
            }
        }

        // Tim, Freelance & Vendor Summary Card
        item(key = "dash_team") {
            val internalCount = remember(teamMembers) { teamMembers.count { it.category != "Vendor" } }
            val vendorCount = remember(teamMembers) { teamMembers.count { it.category == "Vendor" } }
            val unpaidHonor = remember(teamPayments) {
                teamPayments.filter { it.status != "Lunas" }.sumOf { it.amount }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tim, Freelance & Vendor",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenTeam)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("dashboard_open_team_link"),
                    ) {
                        Text(
                            text = "Kelola Tim",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoIndigo,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Buka halaman Tim dan Vendor",
                            tint = NeoIndigo,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                NeoGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTeam)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${teamMembers.size} Personel & Partner",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "$internalCount Tim / Freelance · $vendorCount Vendor pihak ketiga",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            NeoSolidBadge(
                                text = "Honor pending ${mask(unpaidHonor)}",
                                variant = NeoBadgeVariant.PENDING,
                            )
                        }

                        if (teamMembers.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                teamMembers.take(4).forEach { member ->
                                    val (bg, tint) = categoryColors(member.category)
                                    Surface(
                                        color = NeoSecondaryBackground,
                                        border = BorderStroke(1.dp, NeoBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            TeamAvatarBadge(
                                                name = member.name,
                                                photoUri = member.photoUri,
                                                bgColor = bg,
                                                tintColor = tint,
                                                size = 30.dp,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = member.name.substringBefore(" "),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = NeoHeadingText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NeoOutlineButton(
                                text = "Lihat Tim & Honor",
                                onClick = onOpenTeam,
                                size = NeoButtonSize.MEDIUM,
                                fillMaxWidth = true,
                                testTag = "dashboard_team_list_button",
                                modifier = Modifier.weight(1f),
                            )
                            NeoPrimaryButton(
                                text = "+ Tambah Tim",
                                onClick = onAddTeamMember,
                                size = NeoButtonSize.MEDIUM,
                                fillMaxWidth = true,
                                testTag = "dashboard_add_team_button",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Pipeline Leads Snapshot
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pipeline Leads",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenLeadsTab)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "${leads.size} inquiry",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Lihat Leads",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StudioCatalogConstants.leadStages
                            .filter { it != "Batal" }
                            .forEach { stage ->
                                val count = leads.count { it.stage == stage }
                                val totalForBar = leads.size.coerceAtLeast(1)
                                val ratio = count.toFloat() / totalForBar.toFloat()
                                val barColor = when (stage) {
                                    "Deal" -> NeoEmerald
                                    "Penawaran", "Survey / Meet" -> NeoViolet
                                    else -> NeoWarningDark
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stage,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "$count prospek",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    val animatedLeadRatio = animateProgressValue(ratio)
                                    LinearProgressIndicator(
                                        progress = { animatedLeadRatio },
                                        color = barColor,
                                        trackColor = NeoSecondaryBackground,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape),
                                    )
                                }
                            }
                    }
                }
            }
        }

        // Upcoming Events / Recent Orders (chronologically sorted with countdown cues)
        item {
            val upcomingEntries = remember(activeOrders) {
                val todayCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val todayMillis = todayCal.timeInMillis

                activeOrders.map { order ->
                    val parsed = parseStudioDateParts(order.eventDate)
                    val diffDays: Long? = parsed?.let { parts ->
                        val eventCal = Calendar.getInstance().apply {
                            set(parts.year, parts.month0, parts.day, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        TimeUnit.MILLISECONDS.toDays(eventCal.timeInMillis - todayMillis)
                    }
                    order to diffDays
                }.sortedWith(
                    compareBy<Pair<StudioOrder, Long?>>(
                        { (_, diff) ->
                            when {
                                diff == null -> 2
                                diff >= 0L -> 0
                                else -> 1
                            }
                        },
                        { (_, diff) ->
                            when {
                                diff == null -> Long.MAX_VALUE
                                diff >= 0L -> diff
                                else -> -diff
                            }
                        },
                    )
                ).take(3)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NeoSectionHeader(
                    title = "Jadwal Acara Terdekat",
                    trailingText = "${activeOrders.size} acara",
                )
                if (activeOrders.isEmpty()) {
                    NeoGroupedCard {
                        Text(
                            text = "Belum ada jadwal acara aktif.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    NeoGroupedCard {
                        upcomingEntries.forEachIndexed { idx, (order, diffDays) ->
                            val (evtBg, evtTint) = when (order.status) {
                                "Lunas", "Selesai" -> NeoEmerald to Color.White
                                "DP Terbayar" -> NeoViolet to Color.White
                                else -> NeoWarningDark to Color.White
                            }
                            val countdownLabel = when {
                                diffDays == null -> "Tanggal TBD"
                                diffDays == 0L -> "Hari Ini"
                                diffDays == 1L -> "Besok"
                                diffDays > 1L -> "H-$diffDays"
                                else -> "Terlewat"
                            }
                            NeoListRowItem(
                                icon = Icons.Outlined.Event,
                                iconTint = evtTint,
                                iconBg = evtBg,
                                title = order.eventName.ifBlank { order.brideName },
                                badgeText = countdownLabel,
                                subtitle = "${order.eventDate.ifBlank { "Tanggal TBD" }} · ${order.city.ifBlank { "Lokasi TBD" }}",
                                trailingAmount = mask(order.totalAfterPromo),
                                statusBadge = order.status,
                                onClick = { onOpenOrderDetail(order) },
                                testTag = "dashboard_order_row_${order.orderNumber}",
                            )
                            if (idx < upcomingEntries.lastIndex) {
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

        // Studio Profile Shortcut Card
        item(key = "dash_profile") {
            NeoShowcaseCard(
                title = "Profil & Rekening Studio",
                subtitle = "${profile.ownerName} · ${profile.bankName} (${profile.bankAccountNumber})",
                buttonLabel = "Buka Profil",
                onAction = onProfileClick,
                imageResId = R.drawable.img_card_metallic,
                imageContentDescription = "Kartu profil studio",
            )
        }
    }

    ScrollToTopPillButton(
        visible = showScrollTop,
        onClick = {
            coroutineScope.launch { listState.animateScrollToItem(0) }
        },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 14.dp),
    )
    }
}

@Composable
private fun DashboardKpiTile(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    caption: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.965f)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = neoCardBorder(),
        shadowElevation = neoCardShadow(),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(scaleModifier)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = NeoHeadingText,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DashboardAttentionItem(
    title: String,
    trailing: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = NeoSecondaryBackground,
        border = BorderStroke(1.dp, NeoBorder),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = NeoHeadingText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeoIndigo,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = NeoIndigo,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
