package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.formatIndonesianDate
import com.example.data.model.normalizeWhatsappNumber
import com.example.ui.components.StatusDotText
import com.example.ui.components.animateLongValue
import com.example.ui.components.animateProgressValue
import com.example.ui.components.heroScrollParallax
import com.example.ui.components.rememberPressScaleModifier
import com.example.ui.theme.EmeraldGradient
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDisabled
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoMutedText
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoPrimaryText
import com.example.ui.theme.NeoSecondary
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.OrangeGradient
import com.example.ui.theme.PrimaryBlueGradient
import com.example.ui.theme.VioletGradient
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoDividerColor
import kotlin.math.absoluteValue

@Composable
fun ClientPortfolioHeroCard(
    totalClients: Int,
    linkedOrderCount: Int,
    totalPortfolioValue: Long,
    totalCollected: Long,
    totalRemaining: Long,
    amountsHidden: Boolean,
    mask: (Long) -> String,
    listState: LazyListState,
    onAddClientClick: () -> Unit,
    onQuickNewOrder: () -> Unit,
) {
    val animatedPortfolio = animateLongValue(totalPortfolioValue)
    val collectionRatio = if (totalPortfolioValue > 0L) {
        (totalCollected.toFloat() / totalPortfolioValue.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress = animateProgressValue(collectionRatio)
    val collectionPercent = (collectionRatio * 100f).toInt()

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
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PORTOFOLIO KLIEN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "$totalClients Klien · $linkedOrderCount Order",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Total Nilai Kontrak Klien",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f),
                    )
                    Text(
                        text = if (amountsHidden) "IDR. •••••••" else mask(animatedPortfolio),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Terkumpul: ${mask(totalCollected)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                        Text(
                            text = if (totalPortfolioValue > 0L) "$collectionPercent% Lunas" else "Belum ada nilai",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                    if (totalRemaining > 0L) {
                        Text(
                            text = "Sisa Tagihan Berjalan: ${mask(totalRemaining)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = onAddClientClick,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("clients_quick_add_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = NeoPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tambah Klien",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NeoPrimary,
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        onClick = onQuickNewOrder,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("clients_hero_new_order_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buat Order",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClientQuickInsightsRow(
    unpaidCount: Int,
    paidCount: Int,
    upcomingCount: Int,
    isUnpaidActive: Boolean,
    isPaidActive: Boolean,
    isUpcomingActive: Boolean,
    onToggleUnpaid: () -> Unit,
    onTogglePaid: () -> Unit,
    onToggleUpcoming: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ClientInsightShortcutCard(
            title = "Perlu Tagih",
            count = unpaidCount,
            icon = Icons.Outlined.Payments,
            accentColor = NeoWarningDark,
            activeGradient = OrangeGradient,
            selected = isUnpaidActive,
            onClick = onToggleUnpaid,
            testTag = "clients_insight_unpaid",
            modifier = Modifier.weight(1f),
        )
        ClientInsightShortcutCard(
            title = "Sudah Lunas",
            count = paidCount,
            icon = Icons.Rounded.CheckCircle,
            accentColor = NeoSuccessDark,
            activeGradient = EmeraldGradient,
            selected = isPaidActive,
            onClick = onTogglePaid,
            testTag = "clients_insight_paid",
            modifier = Modifier.weight(1f),
        )
        ClientInsightShortcutCard(
            title = "Acara Dekat",
            count = upcomingCount,
            icon = Icons.Outlined.Event,
            accentColor = NeoSecondary,
            activeGradient = VioletGradient,
            selected = isUpcomingActive,
            onClick = onToggleUpcoming,
            testTag = "clients_insight_upcoming",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ClientInsightShortcutCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    activeGradient: Brush,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.96f)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(scaleModifier)
            .clip(shape)
            .background(if (selected) activeGradient else SolidColor(NeoSurface))
            .then(
                if (!selected) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(bounded = true),
                        onClick = onClick,
                    )
                } else {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(bounded = true, color = Color.White),
                        onClick = onClick,
                    )
                }
            )
            .testTag(testTag),
    ) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            border = if (selected) null else neoCardBorder(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) Color.White.copy(alpha = 0.22f) else accentColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                        ),
                        color = if (selected) Color.White else NeoHeadingText,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) Color.White.copy(alpha = 0.95f) else NeoSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ClientRichCard(
    entry: ClientWithMetrics,
    index: Int,
    mask: (Long) -> String,
    onOpenDetail: () -> Unit,
    onCreateOrder: () -> Unit,
) {
    val context = LocalContext.current
    val client = entry.client
    val linkedCount = entry.linkedOrders.size
    val rowStatus = when {
        entry.activeOrders.isEmpty() -> "Belum Order"
        entry.remainingSum > 0L -> "Ada Tagihan"
        else -> "Lunas"
    }
    val countdownLabel = formatCountdownBadge(entry.upcomingEventDaysLeft)
    val waDigits = normalizeWhatsappNumber(client.phone)
    val hasPhone = client.phone.isNotBlank()
    val hasValidWa = waDigits.length >= 10

    val avatarBrush = remember(client.id, client.name) {
        val idx = (client.id + client.name).hashCode().absoluteValue % 4
        when (idx) {
            0 -> PrimaryBlueGradient
            1 -> VioletGradient
            2 -> EmeraldGradient
            else -> OrangeGradient
        }
    }

    val cardInteraction = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(cardInteraction, pressedScale = 0.985f)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NeoSurface,
        border = neoCardBorder(),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(scaleModifier)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onOpenDetail,
            )
            .testTag("client_row_${index}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Identity Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(avatarBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = entry.initials,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = Color.White,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = client.name.ifBlank { "Klien Tanpa Nama" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeoHeadingText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (client.role.isNotBlank()) {
                            Surface(
                                color = NeoPrimary,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = client.role,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (client.instagram.isNotBlank()) {
                            Text(
                                text = client.instagram,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = NeoSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    if (entry.activeOrders.isNotEmpty()) {
                        StatusDotText(status = rowStatus)
                    } else {
                        Surface(
                            color = NeoSecondaryBackground,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, NeoBorder),
                        ) {
                            Text(
                                text = "Prospek",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = NeoSecondaryText,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            // Event, Date, City & Countdown Metadata
            val eventTitle = client.primaryEventName.ifBlank { client.eventType }
            val hasEventMeta = eventTitle.isNotBlank() || client.eventDate.isNotBlank() || client.city.isNotBlank()
            if (hasEventMeta) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (client.eventDate.isNotBlank()) Icons.Outlined.Event else Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = NeoSecondaryText,
                            modifier = Modifier.size(15.dp),
                        )
                        val metaSummary = buildList {
                            if (eventTitle.isNotBlank()) add(eventTitle)
                            if (client.eventDate.isNotBlank()) add(formatIndonesianDate(client.eventDate))
                            if (client.city.isNotBlank()) add(client.city)
                        }.joinToString(" · ")
                        Text(
                            text = metaSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoPrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (countdownLabel != null) {
                        val badgeColor = if ((entry.upcomingEventDaysLeft ?: 99) <= 7) NeoWarningDark else NeoPrimary
                        Surface(
                            color = badgeColor,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = countdownLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            // Order Value & Payment Progress Summary Box
            if (entry.activeOrders.isNotEmpty()) {
                val paidRatio = if (entry.totalValue > 0L) {
                    (entry.collectedSum.toFloat() / entry.totalValue.toFloat()).coerceIn(0f, 1f)
                } else {
                    1f
                }
                val isFullyPaid = entry.remainingSum == 0L
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NeoSecondaryBackground,
                    border = BorderStroke(1.dp, NeoBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 10.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$linkedCount Order · ${mask(entry.totalValue)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMono,
                                ),
                                color = NeoHeadingText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFullyPaid) "Lunas 100%" else "Sisa ${mask(entry.remainingSum)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMono,
                                ),
                                color = if (isFullyPaid) NeoSuccessDark else NeoWarningDark,
                                maxLines = 1,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { paidRatio },
                            color = if (isFullyPaid) NeoSuccessDark else NeoPrimary,
                            trackColor = NeoBorder,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                        )
                    }
                }
            }

            HorizontalDivider(color = neoDividerColor())

            // 1-Tap Quick Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    ClientCardQuickAction(
                        label = "WhatsApp",
                        icon = Icons.Outlined.Chat,
                        tint = if (hasValidWa) NeoSuccessDark else NeoDisabled,
                        enabled = hasValidWa,
                        testTag = "client_card_wa_${index}",
                        onClick = {
                            if (hasValidWa) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waDigits"))
                                    )
                                }
                            }
                        },
                    )
                    ClientCardQuickAction(
                        label = "Telepon",
                        icon = Icons.Outlined.Phone,
                        tint = if (hasPhone) NeoPrimary else NeoDisabled,
                        enabled = hasPhone,
                        testTag = "client_card_call_${index}",
                        onClick = {
                            if (hasPhone) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.phone.trim()}"))
                                    )
                                }
                            }
                        },
                    )
                    ClientCardQuickAction(
                        label = "+ Order",
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        tint = NeoSecondary,
                        enabled = true,
                        testTag = "client_card_new_order_${index}",
                        onClick = onCreateOrder,
                    )
                }

                Row(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Detail",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = NeoSecondaryText,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = NeoSecondaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientCardQuickAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) tint else NeoMutedText,
            maxLines = 1,
        )
    }
}
