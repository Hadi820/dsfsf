package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioLead
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPocket
import com.example.data.model.StudioTransaction
import com.example.data.model.formatRp
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoAmberBg
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoBlueBg
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoRedBg
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSemanticBg
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor

@Composable
fun FinanceAnalyticsSection(
    cards: List<StudioAccountCard>,
    pockets: List<StudioPocket>,
    transactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    onSelectAccountFilter: (String) -> Unit,
    onOpenFullCategorySheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Grafik", "Rasio", "Distribusi", "Kategori")

    val totalIncome = remember(transactions) {
        transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }
    }
    val totalExpense = remember(transactions) {
        transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
    }
    val totalTransfer = remember(transactions) {
        transactions.filter { it.type == "Transfer" }.sumOf { it.amount }
    }
    val netBalance = totalIncome - totalExpense
    val marginPercent = if (totalIncome > 0L) {
        ((netBalance.toFloat() / totalIncome.toFloat()) * 100f).toInt().coerceIn(-99, 100)
    } else {
        0
    }
    val expenseRatioPct = if (totalIncome > 0L) {
        ((totalExpense.toFloat() / totalIncome.toFloat()) * 100f).toInt().coerceIn(0, 999)
    } else {
        0
    }

    val nonTransferCount = remember(transactions) {
        transactions.count { it.type != "Transfer" }.coerceAtLeast(1)
    }
    val avgTxAmount = (totalIncome + totalExpense) / nonTransferCount.toLong()

    val maskRp: (Long) -> String = { v -> if (amountsHidden) "Rp •••••" else formatRp(v) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(NeoIndigoBg)
                        .border(1.dp, NeoIndigoBorder, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = null,
                        tint = NeoIndigo,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Column {
                    Text(
                        text = "Analisis Keuangan",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Rasio arus kas, alokasi kartu & kategori",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                onClick = onOpenFullCategorySheet,
                shape = CircleShape,
                color = neoSoftButtonColor(),
                border = neoControlBorder(),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
                    .testTag("finance_analytics_detail_btn"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PieChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Detail",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        NeoGroupedCard {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Segmented tab switcher with crisp border in Light & Dark modes
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = neoSoftMutedColor(),
                    border = neoControlBorder(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = tween(180),
                                label = "analytics_tab_bg",
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                animationSpec = tween(180),
                                label = "analytics_tab_fg",
                            )
                            Surface(
                                onClick = { selectedTab = idx },
                                shape = RoundedCornerShape(9.dp),
                                color = bg,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
                                    .testTag("finance_analytics_tab_$idx"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                        color = fg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "analytics_tab_content",
                ) { tabIndex ->
                    when (tabIndex) {
                        0 -> {
                            IncomeExpenseChartTabContent(
                                transactions = transactions,
                                amountsHidden = amountsHidden,
                            )
                        }
                        1 -> {
                            CashflowDonutTab(
                                totalIncome = totalIncome,
                                totalExpense = totalExpense,
                                totalTransfer = totalTransfer,
                                netBalance = netBalance,
                                marginPercent = marginPercent,
                                expenseRatioPct = expenseRatioPct,
                                avgTxAmount = avgTxAmount,
                                cards = cards,
                                pockets = pockets,
                                maskRp = maskRp,
                            )
                        }
                        2 -> {
                            LiquidityDistributionTab(
                                cards = cards,
                                pockets = pockets,
                                amountsHidden = amountsHidden,
                                maskRp = maskRp,
                                onSelectAccountFilter = onSelectAccountFilter,
                            )
                        }
                        else -> {
                            TopCategoriesAnalyticsTab(
                                transactions = transactions,
                                totalIncome = totalIncome,
                                totalExpense = totalExpense,
                                maskRp = maskRp,
                                onOpenFullCategorySheet = onOpenFullCategorySheet,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashflowDonutTab(
    totalIncome: Long,
    totalExpense: Long,
    totalTransfer: Long,
    netBalance: Long,
    marginPercent: Int,
    expenseRatioPct: Int,
    avgTxAmount: Long,
    cards: List<StudioAccountCard>,
    pockets: List<StudioPocket>,
    maskRp: (Long) -> String,
) {
    val totalVolume = (totalIncome + totalExpense + totalTransfer).coerceAtLeast(1L).toFloat()
    val incomeSweep by animateFloatAsState(
        targetValue = (totalIncome.toFloat() / totalVolume) * 360f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "donut_income",
    )
    val expenseSweep by animateFloatAsState(
        targetValue = (totalExpense.toFloat() / totalVolume) * 360f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "donut_expense",
    )
    val transferSweep by animateFloatAsState(
        targetValue = (totalTransfer.toFloat() / totalVolume) * 360f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "donut_transfer",
    )

    val trackColor = neoSoftMutedColor()
    val topPocket = remember(pockets) { pockets.maxByOrNull { it.balance } }
    val bankTotal = remember(cards) { cards.filter { it.category.equals("Bank", true) }.sumOf { it.balance } }
    val cashTotal = remember(cards) { cards.filter { it.category.equals("Tunai", true) }.sumOf { it.balance } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(88.dp)) {
                    val strokeWidth = 10.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )

                    if (totalIncome + totalExpense + totalTransfer > 0L) {
                        var currentStart = -90f
                        if (incomeSweep > 1f) {
                            drawArc(
                                color = NeoEmerald,
                                startAngle = currentStart,
                                sweepAngle = (incomeSweep - 3f).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            currentStart += incomeSweep
                        }
                        if (expenseSweep > 1f) {
                            drawArc(
                                color = NeoRed,
                                startAngle = currentStart,
                                sweepAngle = (expenseSweep - 3f).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            currentStart += expenseSweep
                        }
                        if (transferSweep > 1f) {
                            drawArc(
                                color = NeoViolet,
                                startAngle = currentStart,
                                sweepAngle = (transferSweep - 3f).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$marginPercent%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (marginPercent >= 0) NeoEmerald else NeoRed,
                    )
                    Text(
                        text = "Margin",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnalyticsLegendMetricRow(
                    dotColor = NeoEmerald,
                    label = "Surplus Bersih",
                    value = maskRp(netBalance),
                    valueColor = if (netBalance >= 0L) NeoEmerald else NeoRed,
                )
                AnalyticsLegendMetricRow(
                    dotColor = NeoRed,
                    label = "Rasio Keluar",
                    value = "$expenseRatioPct% dr Masuk",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                )
                AnalyticsLegendMetricRow(
                    dotColor = NeoViolet,
                    label = "Rata-rata / Trx",
                    value = maskRp(avgTxAmount),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Insight strip
        val insightText = buildString {
            if (netBalance >= 0L) {
                append("Arus kas surplus ${maskRp(netBalance)}. ")
            } else {
                append("Pengeluaran melebihi pemasukan ${maskRp(-netBalance)}. ")
            }
            if (topPocket != null && topPocket.balance > 0L) {
                append("Kantong terbesar: ${topPocket.name} (${maskRp(topPocket.balance)}).")
            } else {
                append("Dana Bank ${maskRp(bankTotal)} · Tunai ${maskRp(cashTotal)}.")
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (netBalance >= 0L) neoSemanticBg(NeoEmeraldBg, NeoEmerald) else neoSemanticBg(NeoRedBg, NeoRed),
            border = BorderStroke(
                1.dp,
                if (netBalance >= 0L) NeoEmerald else NeoRed,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = if (netBalance >= 0L) NeoEmerald else NeoRed,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = insightText,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun AnalyticsLegendMetricRow(
    dotColor: Color,
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LiquidityDistributionTab(
    cards: List<StudioAccountCard>,
    pockets: List<StudioPocket>,
    amountsHidden: Boolean,
    maskRp: (Long) -> String,
    onSelectAccountFilter: (String) -> Unit,
) {
    val bankTotal = remember(cards) { cards.filter { it.category.equals("Bank", true) }.sumOf { it.balance } }
    val cashTotal = remember(cards) { cards.filter { it.category.equals("Tunai", true) }.sumOf { it.balance } }
    val pocketTotal = remember(pockets) { pockets.sumOf { it.balance } }
    val grandTotal = (bankTotal + cashTotal + pocketTotal).coerceAtLeast(1L)

    val bankRatio = animateProgressValue(bankTotal.toFloat() / grandTotal.toFloat())
    val cashRatio = animateProgressValue(cashTotal.toFloat() / grandTotal.toFloat())
    val pocketRatio = animateProgressValue(pocketTotal.toFloat() / grandTotal.toFloat())

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Komposisi Likuiditas (${maskRp(bankTotal + cashTotal + pocketTotal)})",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Stacked Horizontal Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(neoSoftMutedColor()),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (bankRatio > 0.005f) {
                Box(
                    modifier = Modifier
                        .weight(bankRatio.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
            if (pocketRatio > 0.005f) {
                Box(
                    modifier = Modifier
                        .weight(pocketRatio.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .background(NeoViolet),
                )
            }
            if (cashRatio > 0.005f) {
                Box(
                    modifier = Modifier
                        .weight(cashRatio.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .background(NeoEmerald),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DistributionPill("Bank", bankTotal, grandTotal, MaterialTheme.colorScheme.primary, amountsHidden)
            DistributionPill("Kantong", pocketTotal, grandTotal, NeoViolet, amountsHidden)
            DistributionPill("Tunai", cashTotal, grandTotal, NeoEmerald, amountsHidden)
        }

        HorizontalDivider(color = neoDividerColor())

        // Account share list
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cards.forEach { card ->
                val share = (card.balance.toFloat() / grandTotal.toFloat()).coerceIn(0f, 1f)
                val animShare = animateProgressValue(share)
                val pct = (share * 100f).toInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAccountFilter("card:${card.id}") }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${card.bankName} (${card.category})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${maskRp(card.balance)} · $pct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animShare },
                            color = if (card.category.equals("Tunai", true)) NeoEmerald else MaterialTheme.colorScheme.primary,
                            trackColor = neoSoftMutedColor(),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                        )
                    }
                }
            }

            pockets.forEach { pocket ->
                val (_, tint) = pocketColorPair(pocket.colorKey)
                val share = (pocket.balance.toFloat() / grandTotal.toFloat()).coerceIn(0f, 1f)
                val animShare = animateProgressValue(share)
                val pct = (share * 100f).toInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAccountFilter("pocket:${pocket.id}") }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Kantong · ${pocket.name}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${maskRp(pocket.balance)} · $pct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tint,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animShare },
                            color = tint,
                            trackColor = neoSoftMutedColor(),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DistributionPill(
    label: String,
    amount: Long,
    total: Long,
    dotColor: Color,
    amountsHidden: Boolean,
) {
    val pct = ((amount.toFloat() / total.coerceAtLeast(1L).toFloat()) * 100f).toInt()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = if (amountsHidden) "$label · $pct%" else "$label ($pct%)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TopCategoriesAnalyticsTab(
    transactions: List<StudioTransaction>,
    totalIncome: Long,
    totalExpense: Long,
    maskRp: (Long) -> String,
    onOpenFullCategorySheet: () -> Unit,
) {
    val topIncome = remember(transactions) {
        transactions.filter { it.type == "Pemasukan" }
            .groupBy { it.category }
            .mapValues { (_, l) -> l.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)
    }
    val topExpense = remember(transactions) {
        transactions.filter { it.type == "Pengeluaran" }
            .groupBy { it.category }
            .mapValues { (_, l) -> l.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (topIncome.isNotEmpty()) {
            Text(
                text = "Sumber Pemasukan Terbesar",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = NeoEmerald,
            )
            topIncome.forEach { (cat, amount) ->
                val ratio = if (totalIncome > 0L) amount.toFloat() / totalIncome.toFloat() else 0f
                val animRatio = animateProgressValue(ratio)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(cat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${maskRp(amount)} (${(ratio * 100f).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoEmerald,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animRatio },
                        color = NeoEmerald,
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

        if (topExpense.isNotEmpty()) {
            Text(
                text = "Pos Pengeluaran Terbesar",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = NeoRed,
            )
            topExpense.forEach { (cat, amount) ->
                val ratio = if (totalExpense > 0L) amount.toFloat() / totalExpense.toFloat() else 0f
                val animRatio = animateProgressValue(ratio)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(cat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${maskRp(amount)} (${(ratio * 100f).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoRed,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animRatio },
                        color = NeoRed,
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

        Surface(
            onClick = onOpenFullCategorySheet,
            shape = RoundedCornerShape(12.dp),
            color = neoSoftButtonColor(),
            border = neoControlBorder(),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Lihat Semua Rincian Kategori",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun DashboardAnalyticsCard(
    orders: List<StudioOrder>,
    leads: List<StudioLead>,
    cards: List<StudioAccountCard>,
    pockets: List<StudioPocket>,
    transactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    onOpenFinance: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenLeads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeOrders = remember(orders) { orders.filter { it.status != "Dibatalkan" } }
    val totalRevenue = remember(activeOrders) { activeOrders.sumOf { it.totalAfterPromo } }
    val totalCollected = remember(activeOrders) { activeOrders.sumOf { it.settlementReceived } }
    val collectionRatio = if (totalRevenue > 0L) {
        (totalCollected.toFloat() / totalRevenue.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animCollection = animateProgressValue(collectionRatio)
    val collectionPct = (collectionRatio * 100f).toInt()

    val totalIncome = remember(transactions) { transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount } }
    val totalExpense = remember(transactions) { transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount } }
    val marginPct = if (totalIncome > 0L) {
        (((totalIncome - totalExpense).toFloat() / totalIncome.toFloat()) * 100f).toInt().coerceIn(-99, 100)
    } else {
        0
    }

    val dealLeadsCount = remember(leads) { leads.count { it.stage == "Deal" } }
    val activePipelineCount = remember(leads) { leads.count { it.stage != "Batal" }.coerceAtLeast(1) }
    val leadConvPct = ((dealLeadsCount.toFloat() / activePipelineCount.toFloat()) * 100f).toInt()

    val waitingCount = remember(activeOrders) { activeOrders.count { it.status == "Menunggu" } }
    val dpCount = remember(activeOrders) { activeOrders.count { it.status == "DP Terbayar" } }
    val paidCount = remember(activeOrders) { activeOrders.count { it.status == "Lunas" || it.status == "Selesai" } }

    val totalLiquidity = remember(cards, pockets) { cards.sumOf { it.balance } + pockets.sumOf { it.balance } }
    val trackColor = neoSoftMutedColor()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeoIndigoBg)
                        .border(1.dp, NeoIndigoBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoGraph,
                        contentDescription = null,
                        tint = NeoIndigo,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Text(
                    text = "Analisis Performa Studio",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenFinance)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "Analisis Lengkap",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = NeoIndigo,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Buka Analisis Keuangan",
                    tint = NeoIndigo,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        NeoGroupedCard {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Collection Ring Gauge
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(72.dp)) {
                            val strokeW = 8.dp.toPx()
                            val diameter = size.minDimension - strokeW
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                            val arcSize = Size(diameter, diameter)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = NeoEmerald,
                                startAngle = -90f,
                                sweepAngle = animCollection * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$collectionPct%",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Tertagih",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // 3 Key Health Chips
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AnalyticsLegendMetricRow(
                            dotColor = NeoEmerald,
                            label = "Margin Kas",
                            value = "$marginPct%",
                            valueColor = if (marginPct >= 0) NeoEmerald else NeoRed,
                        )
                        AnalyticsLegendMetricRow(
                            dotColor = NeoViolet,
                            label = "Konversi Lead",
                            value = "$leadConvPct% (${dealLeadsCount} Deal)",
                            valueColor = NeoViolet,
                        )
                        AnalyticsLegendMetricRow(
                            dotColor = NeoBlue,
                            label = "Total Likuiditas",
                            value = if (amountsHidden) "Rp •••••" else formatRp(totalLiquidity),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                DashboardIncomeExpenseMiniChart(
                    transactions = transactions,
                    amountsHidden = amountsHidden,
                    onOpenFinance = onOpenFinance,
                )

                HorizontalDivider(color = neoDividerColor())

                // Status Pesanan Breakdown Chips (clickable shortcuts)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DashboardMiniStatChip(
                        label = "Tunggu DP",
                        count = "$waitingCount",
                        bg = NeoAmber,
                        fg = Color.White,
                        onClick = onOpenOrders,
                        modifier = Modifier.weight(1f),
                    )
                    DashboardMiniStatChip(
                        label = "DP Masuk",
                        count = "$dpCount",
                        bg = NeoViolet,
                        fg = Color.White,
                        onClick = onOpenOrders,
                        modifier = Modifier.weight(1f),
                    )
                    DashboardMiniStatChip(
                        label = "Lunas",
                        count = "$paidCount",
                        bg = NeoEmerald,
                        fg = Color.White,
                        onClick = onOpenOrders,
                        modifier = Modifier.weight(1f),
                    )
                    DashboardMiniStatChip(
                        label = "Leads",
                        count = "${leads.size}",
                        bg = NeoBlue,
                        fg = Color.White,
                        onClick = onOpenLeads,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardMiniStatChip(
    label: String,
    count: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.94f)
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(scaleModifier),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
