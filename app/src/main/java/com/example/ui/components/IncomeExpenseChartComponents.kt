package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioTransaction
import com.example.data.model.formatRp
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.NeoDangerDark
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoRedBg
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoSemanticBg
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

enum class ChartGrouping(val label: String, val tag: String) {
    DATE("Tanggal", "date"),
    MONTH("Bulan", "month"),
    CATEGORY("Kategori", "category"),
}

enum class ChartVisualMode(val label: String, val tag: String) {
    BAR("Batang", "bar"),
    AREA("Tren", "line"),
}

data class CashflowChartPoint(
    val key: String,
    val shortLabel: String,
    val fullLabel: String,
    val income: Long,
    val expense: Long,
    val txCount: Int,
) {
    val net: Long get() = income - expense
}

private val INDONESIAN_MONTHS_SHORT = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
)

private val INDONESIAN_MONTHS_FULL = arrayOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)

private fun parseStudioTransactionDate(rawDate: String): Date? {
    val trimmed = rawDate.trim()
    if (trimmed.isEmpty()) return null
    val patterns = listOf("MM/dd/yyyy", "dd/MM/yyyy", "yyyy-MM-dd", "dd-MM-yyyy")
    for (pattern in patterns) {
        try {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
            val parsed = fmt.parse(trimmed)
            if (parsed != null) return parsed
        } catch (_: Exception) {
            // Try next format
        }
    }
    return null
}

fun buildCashflowChartPoints(
    transactions: List<StudioTransaction>,
    grouping: ChartGrouping,
    maxBuckets: Int = 7,
): List<CashflowChartPoint> {
    val cashflowTx = transactions.filter { it.type == "Pemasukan" || it.type == "Pengeluaran" }
    if (cashflowTx.isEmpty()) return emptyList()

    return when (grouping) {
        ChartGrouping.DATE -> {
            data class BucketMeta(
                val sortKey: Long,
                val shortLabel: String,
                val fullLabel: String,
                val income: Long,
                val expense: Long,
                val count: Int,
            )

            val grouped = linkedMapOf<String, BucketMeta>()
            cashflowTx.forEach { tx ->
                val parsed = parseStudioTransactionDate(tx.date)
                val cal = Calendar.getInstance()
                val key: String
                val sortKey: Long
                val shortLbl: String
                val fullLbl: String
                if (parsed != null) {
                    cal.time = parsed
                    val y = cal.get(Calendar.YEAR)
                    val m = cal.get(Calendar.MONTH)
                    val d = cal.get(Calendar.DAY_OF_MONTH)
                    key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                    sortKey = (y * 10000L) + ((m + 1) * 100L) + d
                    shortLbl = "$d ${INDONESIAN_MONTHS_SHORT[m]}"
                    fullLbl = "$d ${INDONESIAN_MONTHS_FULL[m]} $y"
                } else {
                    val fallback = tx.date.ifBlank { "Lainnya" }
                    key = "raw_$fallback"
                    sortKey = tx.createdAt
                    shortLbl = fallback.take(6)
                    fullLbl = fallback
                }
                val existing = grouped[key]
                val incDelta = if (tx.type == "Pemasukan") tx.amount else 0L
                val expDelta = if (tx.type == "Pengeluaran") tx.amount else 0L
                grouped[key] = if (existing == null) {
                    BucketMeta(sortKey, shortLbl, fullLbl, incDelta, expDelta, 1)
                } else {
                    existing.copy(
                        income = existing.income + incDelta,
                        expense = existing.expense + expDelta,
                        count = existing.count + 1,
                    )
                }
            }

            grouped.entries
                .sortedBy { it.value.sortKey }
                .takeLast(maxBuckets)
                .map { (k, v) ->
                    CashflowChartPoint(
                        key = k,
                        shortLabel = v.shortLabel,
                        fullLabel = v.fullLabel,
                        income = v.income,
                        expense = v.expense,
                        txCount = v.count,
                    )
                }
        }

        ChartGrouping.MONTH -> {
            data class MonthBucket(
                val sortKey: Long,
                val shortLabel: String,
                val fullLabel: String,
                val income: Long,
                val expense: Long,
                val count: Int,
            )

            val grouped = linkedMapOf<String, MonthBucket>()
            cashflowTx.forEach { tx ->
                val parsed = parseStudioTransactionDate(tx.date)
                val key: String
                val sortKey: Long
                val shortLbl: String
                val fullLbl: String
                if (parsed != null) {
                    val cal = Calendar.getInstance().apply { time = parsed }
                    val y = cal.get(Calendar.YEAR)
                    val m = cal.get(Calendar.MONTH)
                    key = String.format(Locale.US, "%04d-%02d", y, m + 1)
                    sortKey = (y * 100L) + (m + 1)
                    shortLbl = "${INDONESIAN_MONTHS_SHORT[m]} '${(y % 100).toString().padStart(2, '0')}"
                    fullLbl = "${INDONESIAN_MONTHS_FULL[m]} $y"
                } else {
                    key = "unknown"
                    sortKey = 0L
                    shortLbl = "Lainnya"
                    fullLbl = "Periode Lainnya"
                }
                val existing = grouped[key]
                val incDelta = if (tx.type == "Pemasukan") tx.amount else 0L
                val expDelta = if (tx.type == "Pengeluaran") tx.amount else 0L
                grouped[key] = if (existing == null) {
                    MonthBucket(sortKey, shortLbl, fullLbl, incDelta, expDelta, 1)
                } else {
                    existing.copy(
                        income = existing.income + incDelta,
                        expense = existing.expense + expDelta,
                        count = existing.count + 1,
                    )
                }
            }

            grouped.entries
                .sortedBy { it.value.sortKey }
                .takeLast(6)
                .map { (k, v) ->
                    CashflowChartPoint(
                        key = k,
                        shortLabel = v.shortLabel,
                        fullLabel = v.fullLabel,
                        income = v.income,
                        expense = v.expense,
                        txCount = v.count,
                    )
                }
        }

        ChartGrouping.CATEGORY -> {
            cashflowTx.groupBy { it.category.ifBlank { "Lainnya" } }
                .entries
                .map { (cat, list) ->
                    val inc = list.filter { it.type == "Pemasukan" }.sumOf { it.amount }
                    val exp = list.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
                    val compact = when {
                        cat.startsWith("DP", true) -> "DP"
                        cat.startsWith("Pelunasan", true) -> "Lunas"
                        cat.startsWith("Fee Tim", true) -> "Fee Tim"
                        cat.startsWith("Cetak", true) -> "Album"
                        cat.startsWith("Marketing", true) -> "Ads"
                        cat.startsWith("Operasional", true) -> "Ops"
                        cat.startsWith("Pembayaran", true) -> "Order"
                        else -> cat.split(" ").firstOrNull()?.take(7) ?: cat.take(7)
                    }
                    CashflowChartPoint(
                        key = cat,
                        shortLabel = compact,
                        fullLabel = cat,
                        income = inc,
                        expense = exp,
                        txCount = list.size,
                    )
                }
                .sortedByDescending { it.income + it.expense }
                .take(5)
        }
    }
}

private fun formatCompactAxisAmount(amount: Long, hidden: Boolean): String {
    if (hidden) return "•••"
    if (amount <= 0L) return "0"
    return when {
        amount >= 1_000_000_000L -> {
            val v = amount / 1_000_000_000.0
            if (v % 1.0 == 0.0) "${v.toInt()}M" else String.format(Locale.US, "%.1fM", v)
        }
        amount >= 1_000_000L -> {
            val v = amount / 1_000_000.0
            if (v % 1.0 == 0.0) "${v.toInt()}jt" else String.format(Locale.US, "%.1fjt", v)
        }
        amount >= 1_000L -> "${amount / 1_000L}rb"
        else -> amount.toString()
    }
}

private fun niceAxisMax(rawMax: Long): Long {
    if (rawMax <= 0L) return 1_000_000L
    val stepCandidates = listOf(
        100_000L, 250_000L, 500_000L,
        1_000_000L, 2_000_000L, 2_500_000L, 3_000_000L, 5_000_000L,
        10_000_000L, 25_000_000L, 50_000_000L, 100_000_000L,
    )
    val rawStep = rawMax / 3.0
    val chosenStep = stepCandidates.firstOrNull { it >= rawStep }
        ?: (ceil(rawMax / 3_000_000.0).toLong().coerceAtLeast(1L) * 1_000_000L)
    return chosenStep * 3L
}

@Composable
fun IncomeExpenseChartTabContent(
    transactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    modifier: Modifier = Modifier,
) {
    var grouping by remember { mutableIntStateOf(0) } // 0=DATE, 1=MONTH, 2=CATEGORY
    var visualMode by remember { mutableIntStateOf(0) } // 0=BAR, 1=AREA

    val currentGrouping = ChartGrouping.entries[grouping]
    val currentVisualMode = ChartVisualMode.entries[visualMode]

    val points = remember(transactions, currentGrouping) {
        buildCashflowChartPoints(transactions, currentGrouping)
    }

    var selectedIndex by remember(points) {
        mutableIntStateOf((points.size - 1).coerceAtLeast(0))
    }
    val safeSelectedIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(points, currentGrouping, currentVisualMode) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        )
    }

    val maskRp: (Long) -> String = { amount ->
        if (amountsHidden) "Rp •••••" else formatRp(amount)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("income_expense_chart_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Controls Row: Grouping Pills + Chart Type Toggle (Bar vs Area)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ChartGrouping.entries.forEachIndexed { idx, group ->
                    val isSelected = grouping == idx
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        animationSpec = tween(160),
                        label = "chart_group_fg",
                    )
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                brush = if (isSelected) com.example.ui.theme.PrimaryBlueGradient else androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surface),
                            )
                            .then(
                                if (!isSelected) {
                                    Modifier.border(1.dp, com.example.ui.theme.NeoInputBorder, RoundedCornerShape(8.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { grouping = idx }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("chart_grouping_${group.tag}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = fg,
                        )
                    }
                }
            }

            // Chart visual switcher (Batang / Tren)
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = neoSoftMutedColor(),
                border = neoControlBorder(),
            ) {
                Row(
                    modifier = Modifier.padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    ChartVisualMode.entries.forEachIndexed { idx, mode ->
                        val active = visualMode == idx
                        val pillBg by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            animationSpec = tween(160),
                            label = "chart_mode_bg",
                        )
                        Surface(
                            onClick = { visualMode = idx },
                            shape = CircleShape,
                            color = pillBg,
                            shadowElevation = if (active && !LocalAppDarkTheme.current) 1.dp else 0.dp,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 34.dp, minHeight = 26.dp)
                                .testTag("chart_mode_${mode.tag}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = if (mode == ChartVisualMode.BAR) Icons.Outlined.BarChart else Icons.Outlined.ShowChart,
                                    contentDescription = mode.label,
                                    tint = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 10.sp,
                                    ),
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (points.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = neoSoftMutedColor(),
                border = neoControlBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Belum ada transaksi pemasukan atau pengeluaran untuk divisualisasikan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            val activePoint = points[safeSelectedIndex]
            val netPositive = activePoint.net >= 0L

            // Recharts-style Interactive Tooltip Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = neoSoftMutedColor(),
                border = neoControlBorder(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chart_active_tooltip"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${activePoint.fullLabel} · ${activePoint.txCount} trx",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (netPositive) NeoSuccessDark else NeoDangerDark,
                        ) {
                            val signPrefix = if (amountsHidden) "" else if (netPositive) "+" else "-"
                            val absNet = kotlin.math.abs(activePoint.net)
                            Text(
                                text = if (amountsHidden) "Selisih Rp •••" else "Selisih $signPrefix${formatRp(absNet)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TooltipMetricPill(
                            dotColor = NeoEmerald,
                            label = "Masuk",
                            value = maskRp(activePoint.income),
                            valueColor = NeoEmerald,
                            modifier = Modifier.weight(1f),
                        )
                        TooltipMetricPill(
                            dotColor = NeoRed,
                            label = "Keluar",
                            value = maskRp(activePoint.expense),
                            valueColor = NeoRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Main Chart Canvas (Grouped Bar or Smooth Area/Line)
            CashflowInteractiveCanvas(
                points = points,
                visualMode = currentVisualMode,
                selectedIndex = safeSelectedIndex,
                animProgress = animProgress.value,
                amountsHidden = amountsHidden,
                onSelectIndex = { idx -> selectedIndex = idx },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .testTag("chart_canvas"),
            )

            // Legend + Touch Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendDotItem(color = NeoEmerald, label = "Pemasukan")
                    LegendDotItem(color = NeoRed, label = "Pengeluaran")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Ketuk / geser grafik",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TooltipMetricPill(
    dotColor: Color,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CashflowInteractiveCanvas(
    points: List<CashflowChartPoint>,
    visualMode: ChartVisualMode,
    selectedIndex: Int,
    animProgress: Float,
    amountsHidden: Boolean,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val isDark = LocalAppDarkTheme.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.42f else 0.72f)
    val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val activeLabelColor = MaterialTheme.colorScheme.onSurface
    val highlightBgColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.08f)
    val nodeInnerColor = MaterialTheme.colorScheme.surface
    val crosshairColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

    val rawMax = remember(points) {
        points.maxOfOrNull { max(it.income, it.expense) } ?: 0L
    }
    val axisMax = remember(rawMax) { niceAxisMax(rawMax) }

    val axisTextStyle = TextStyle(
        fontSize = 10.sp,
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        color = axisLabelColor,
    )
    val xLabelStyle = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = axisLabelColor,
    )
    val xActiveLabelStyle = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = activeLabelColor,
    )

    fun mapXToBucket(xPx: Float, totalWidthPx: Float, leftPadPx: Float, rightPadPx: Float, count: Int): Int {
        if (count <= 1) return 0
        val plotW = (totalWidthPx - leftPadPx - rightPadPx).coerceAtLeast(1f)
        val rel = ((xPx - leftPadPx) / plotW).coerceIn(0f, 0.9999f)
        return (rel * count).toInt().coerceIn(0, count - 1)
    }

    Canvas(
        modifier = modifier
            .pointerInput(points.size) {
                val leftPad = 42.dp.toPx()
                val rightPad = 10.dp.toPx()
                detectTapGestures { offset ->
                    val idx = mapXToBucket(offset.x, size.width.toFloat(), leftPad, rightPad, points.size)
                    onSelectIndex(idx)
                }
            }
            .pointerInput(points.size) {
                val leftPad = 42.dp.toPx()
                val rightPad = 10.dp.toPx()
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val idx = mapXToBucket(change.position.x, size.width.toFloat(), leftPad, rightPad, points.size)
                    onSelectIndex(idx)
                }
            },
    ) {
        val leftPad = 42.dp.toPx()
        val rightPad = 10.dp.toPx()
        val topPad = 10.dp.toPx()
        val bottomPad = 24.dp.toPx()

        val plotLeft = leftPad
        val plotRight = size.width - rightPad
        val plotTop = topPad
        val plotBottom = size.height - bottomPad
        val plotWidth = (plotRight - plotLeft).coerceAtLeast(1f)
        val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)

        // 1. Horizontal Gridlines + Y-axis scale (0, 1/3, 2/3, 3/3)
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f)
        for (step in 0..3) {
            val ratio = step / 3f
            val y = plotBottom - (ratio * plotHeight)
            val tickValue = ((axisMax * step) / 3L)
            drawLine(
                color = if (step == 0) gridColor.copy(alpha = 0.8f) else gridColor,
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = if (step == 0) null else dashEffect,
            )

            val label = formatCompactAxisAmount(tickValue, amountsHidden)
            val measured = textMeasurer.measure(label, style = axisTextStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = (plotLeft - measured.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                    y = (y - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height),
                ),
            )
        }

        val count = points.size
        val slotWidth = plotWidth / count.toFloat()

        // 2. Highlight backdrop for selected column/slot
        val selectedSlotLeft = plotLeft + (selectedIndex * slotWidth)
        drawRoundRect(
            color = highlightBgColor,
            topLeft = Offset(selectedSlotLeft + 2.dp.toPx(), plotTop),
            size = Size((slotWidth - 4.dp.toPx()).coerceAtLeast(4f), plotHeight),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        )

        if (visualMode == ChartVisualMode.BAR) {
            // Grouped Bar Chart (Pemasukan vs Pengeluaran)
            val maxBarPairW = (slotWidth * 0.66f).coerceAtMost(38.dp.toPx())
            val singleBarW = ((maxBarPairW - 4.dp.toPx()) / 2f).coerceIn(5.dp.toPx(), 18.dp.toPx())
            val gap = 3.dp.toPx()

            points.forEachIndexed { idx, pt ->
                val centerX = plotLeft + (idx + 0.5f) * slotWidth
                val isSelected = idx == selectedIndex
                val incRatio = (pt.income.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress
                val expRatio = (pt.expense.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress

                val incH = (incRatio * plotHeight).let { if (pt.income > 0L) max(it, 4.dp.toPx()) else 0f }
                val expH = (expRatio * plotHeight).let { if (pt.expense > 0L) max(it, 4.dp.toPx()) else 0f }

                val incLeft = centerX - singleBarW - (gap / 2f)
                val expLeft = centerX + (gap / 2f)
                val topRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())

                if (incH > 0f) {
                    val incPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(incLeft, plotBottom - incH, incLeft + singleBarW, plotBottom),
                                topLeft = topRadius,
                                topRight = topRadius,
                                bottomLeft = CornerRadius.Zero,
                                bottomRight = CornerRadius.Zero,
                            ),
                        )
                    }
                    drawPath(
                        path = incPath,
                        color = NeoEmerald,
                    )
                }

                if (expH > 0f) {
                    val expPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(expLeft, plotBottom - expH, expLeft + singleBarW, plotBottom),
                                topLeft = topRadius,
                                topRight = topRadius,
                                bottomLeft = CornerRadius.Zero,
                                bottomRight = CornerRadius.Zero,
                            ),
                        )
                    }
                    drawPath(
                        path = expPath,
                        color = NeoRed,
                    )
                }
            }
        } else {
            // Smooth Dual Area & Line Chart (Recharts AreaChart feel)
            val incomePoints = points.mapIndexed { idx, pt ->
                val x = plotLeft + (idx + 0.5f) * slotWidth
                val r = (pt.income.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress
                Offset(x, plotBottom - (r * plotHeight))
            }
            val expensePoints = points.mapIndexed { idx, pt ->
                val x = plotLeft + (idx + 0.5f) * slotWidth
                val r = (pt.expense.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress
                Offset(x, plotBottom - (r * plotHeight))
            }

            fun drawSmoothSeries(seriesPoints: List<Offset>, lineColor: Color, fillAlpha: Float) {
                if (seriesPoints.isEmpty()) return
                val linePath = Path()
                val fillPath = Path()

                if (seriesPoints.size == 1) {
                    val p = seriesPoints.first()
                    val halfSpan = (slotWidth * 0.28f)
                    linePath.moveTo(p.x - halfSpan, p.y)
                    linePath.lineTo(p.x + halfSpan, p.y)

                    fillPath.moveTo(p.x - halfSpan, plotBottom)
                    fillPath.lineTo(p.x - halfSpan, p.y)
                    fillPath.lineTo(p.x + halfSpan, p.y)
                    fillPath.lineTo(p.x + halfSpan, plotBottom)
                    fillPath.close()
                } else {
                    linePath.moveTo(seriesPoints.first().x, seriesPoints.first().y)
                    fillPath.moveTo(seriesPoints.first().x, plotBottom)
                    fillPath.lineTo(seriesPoints.first().x, seriesPoints.first().y)

                    for (i in 0 until seriesPoints.lastIndex) {
                        val p0 = seriesPoints[i]
                        val p1 = seriesPoints[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        linePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                    fillPath.lineTo(seriesPoints.last().x, plotBottom)
                    fillPath.close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = fillAlpha),
                            lineColor.copy(alpha = 0.01f),
                        ),
                        startY = plotTop,
                        endY = plotBottom,
                    ),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            drawSmoothSeries(incomePoints, NeoEmerald, fillAlpha = if (isDark) 0.28f else 0.22f)
            drawSmoothSeries(expensePoints, NeoRed, fillAlpha = if (isDark) 0.22f else 0.18f)

            // Vertical crosshair on selected point
            val selX = plotLeft + (selectedIndex + 0.5f) * slotWidth
            drawLine(
                color = crosshairColor,
                start = Offset(selX, plotTop),
                end = Offset(selX, plotBottom),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = dashEffect,
            )

            // Draw nodes
            incomePoints.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIndex
                drawCircle(
                    color = NeoEmerald,
                    radius = if (isSel) 5.5.dp.toPx() else 3.2.dp.toPx(),
                    center = pt,
                )
                if (isSel) {
                    drawCircle(
                        color = nodeInnerColor,
                        radius = 2.5.dp.toPx(),
                        center = pt,
                    )
                }
            }
            expensePoints.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIndex
                drawCircle(
                    color = NeoRed,
                    radius = if (isSel) 5.5.dp.toPx() else 3.2.dp.toPx(),
                    center = pt,
                )
                if (isSel) {
                    drawCircle(
                        color = nodeInnerColor,
                        radius = 2.5.dp.toPx(),
                        center = pt,
                    )
                }
            }
        }

        // 3. X-axis labels
        points.forEachIndexed { idx, pt ->
            val centerX = plotLeft + (idx + 0.5f) * slotWidth
            val isSelected = idx == selectedIndex
            val measured = textMeasurer.measure(
                text = pt.shortLabel,
                style = if (isSelected) xActiveLabelStyle else xLabelStyle,
            )
            val xPos = (centerX - measured.size.width / 2f)
                .coerceIn(plotLeft, (plotRight - measured.size.width).coerceAtLeast(plotLeft))
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(xPos, plotBottom + 6.dp.toPx()),
            )
        }
    }
}

/**
 * Compact Income vs Expense mini bar comparison for Dashboard Analytics.
 */
@Composable
fun DashboardIncomeExpenseMiniChart(
    transactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    onOpenFinance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val points = remember(transactions) {
        buildCashflowChartPoints(transactions, ChartGrouping.DATE, maxBuckets = 5)
    }
    if (points.isEmpty()) return

    val totalIncome = remember(transactions) { transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount } }
    val totalExpense = remember(transactions) { transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount } }
    val rawMax = remember(points) { points.maxOfOrNull { max(it.income, it.expense) } ?: 1L }
    val axisMax = remember(rawMax) { niceAxisMax(rawMax) }

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
    }

    val textMeasurer = rememberTextMeasurer()
    val xLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val xStyle = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Medium, color = xLabelColor)

    Surface(
        onClick = onOpenFinance,
        shape = RoundedCornerShape(12.dp),
        color = neoSoftMutedColor(),
        border = neoControlBorder(),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_income_expense_mini_chart"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Grafik Masuk vs Keluar",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDotItem(
                        color = NeoEmerald,
                        label = if (amountsHidden) "Masuk" else "+${formatCompactAxisAmount(totalIncome, false)}",
                    )
                    LegendDotItem(
                        color = NeoRed,
                        label = if (amountsHidden) "Keluar" else "-${formatCompactAxisAmount(totalExpense, false)}",
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            ) {
                val bottomPad = 18.dp.toPx()
                val topPad = 4.dp.toPx()
                val plotH = (size.height - bottomPad - topPad).coerceAtLeast(1f)
                val plotBottom = size.height - bottomPad

                drawLine(
                    color = gridColor,
                    start = Offset(0f, plotBottom),
                    end = Offset(size.width, plotBottom),
                    strokeWidth = 1.dp.toPx(),
                )
                drawLine(
                    color = gridColor.copy(alpha = 0.45f),
                    start = Offset(0f, topPad + plotH * 0.5f),
                    end = Offset(size.width, topPad + plotH * 0.5f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f),
                )

                val slotW = size.width / points.size.toFloat()
                val barW = (slotW * 0.24f).coerceIn(5.dp.toPx(), 14.dp.toPx())
                val gap = 2.5.dp.toPx()
                val r = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                points.forEachIndexed { idx, pt ->
                    val cx = (idx + 0.5f) * slotW
                    val incH = ((pt.income.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress.value * plotH)
                        .let { if (pt.income > 0L) max(it, 3.dp.toPx()) else 0f }
                    val expH = ((pt.expense.toFloat() / axisMax.toFloat()).coerceIn(0f, 1f) * animProgress.value * plotH)
                        .let { if (pt.expense > 0L) max(it, 3.dp.toPx()) else 0f }

                    if (incH > 0f) {
                        val path = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(cx - barW - gap / 2f, plotBottom - incH, cx - gap / 2f, plotBottom),
                                    topLeft = r,
                                    topRight = r,
                                    bottomLeft = CornerRadius.Zero,
                                    bottomRight = CornerRadius.Zero,
                                ),
                            )
                        }
                        drawPath(path, NeoEmerald)
                    }

                    if (expH > 0f) {
                        val path = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(cx + gap / 2f, plotBottom - expH, cx + barW + gap / 2f, plotBottom),
                                    topLeft = r,
                                    topRight = r,
                                    bottomLeft = CornerRadius.Zero,
                                    bottomRight = CornerRadius.Zero,
                                ),
                            )
                        }
                        drawPath(path, NeoRed)
                    }

                    val measured = textMeasurer.measure(pt.shortLabel, style = xStyle)
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            x = (cx - measured.size.width / 2f).coerceIn(0f, (size.width - measured.size.width).coerceAtLeast(0f)),
                            y = plotBottom + 4.dp.toPx(),
                        ),
                    )
                }
            }
        }
    }
}
