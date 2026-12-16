package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioPocket
import com.example.data.model.formatRp
import com.example.ui.theme.CardCashBottom
import com.example.ui.theme.CardCashTop
import com.example.ui.theme.CardEmeraldBottom
import com.example.ui.theme.CardEmeraldTop
import com.example.ui.theme.CardPlatinumBottom
import com.example.ui.theme.CardPlatinumTop
import com.example.ui.theme.CardVioletBottom
import com.example.ui.theme.CardVioletTop
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoSoftBorderColorFor
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.theme.neoSoftTintFor

@Composable
fun StudioBankCardVisual(
    card: StudioAccountCard,
    linkedPocketCount: Int,
    amountsHidden: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCash = card.category.equals("Tunai", ignoreCase = true)
    val gradientColors = when {
        isCash -> listOf(CardCashTop, CardCashBottom)
        card.accentStyle == "Emerald" -> listOf(CardEmeraldTop, CardEmeraldBottom)
        card.accentStyle == "Violet" -> listOf(CardVioletTop, CardVioletBottom)
        else -> listOf(CardPlatinumTop, CardPlatinumBottom)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.975f)
    val borderStroke = if (isSelected) {
        BorderStroke(2.5.dp, Color.White)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = gradientColors.first(),
        shadowElevation = 6.dp,
        border = borderStroke,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(scaleModifier)
            .testTag("bank_card_${card.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    )
                )
                .drawBehind {
                    val sheenPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width * 0.44f, 0f)
                        lineTo(size.width * 0.68f, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = sheenPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent,
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.65f, size.height),
                        ),
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Top Row: Card Type + Category badge | Bank Name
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
                            text = card.cardType.ifBlank { "Debit" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            ),
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                            shape = CircleShape,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isCash) Icons.Outlined.Payments else Icons.Outlined.AccountBalance,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = card.category,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    Text(
                        text = card.bankName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // EMV Chip + Masked Card Number
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CardGoldChip(modifier = Modifier.size(width = 34.dp, height = 24.dp))
                    Text(
                        text = card.maskedNumber,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Saldo Kartu
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Saldo Kartu",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.85f),
                        ),
                    )
                    Text(
                        text = if (amountsHidden) "Rp •••••••" else formatRp(card.balance),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp,
                        ),
                        color = Color.White,
                        modifier = Modifier.testTag("card_balance_${card.id}"),
                    )
                }

                // Bottom Row: Card Holder | Expiry / Linked Pockets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "Card Holder",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.82f),
                            ),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = card.cardHolder,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = Color.White,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        if (card.expiry.isNotBlank()) {
                            Text(
                                text = "Expiry",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.82f),
                                ),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = card.expiry,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = Color.White,
                            )
                        } else {
                            Text(
                                text = "Kantong Terhubung",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.82f),
                                ),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$linkedPocketCount Kantong",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardGoldChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFDE68A),
                    Color(0xFFF59E0B),
                    Color(0xFFFCD34D),
                ),
            ),
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = corner,
        )
        val lineColor = Color(0xFF78350F).copy(alpha = 0.65f)
        val strokeW = 1.2.dp.toPx()
        drawLine(lineColor, Offset(0f, size.height * 0.35f), Offset(size.width * 0.34f, size.height * 0.35f), strokeW)
        drawLine(lineColor, Offset(0f, size.height * 0.65f), Offset(size.width * 0.34f, size.height * 0.65f), strokeW)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), strokeW)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.65f), Offset(size.width, size.height * 0.65f), strokeW)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(size.width * 0.34f, size.height * 0.2f),
            size = Size(size.width * 0.32f, size.height * 0.6f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW),
        )
    }
}

@Composable
fun StudioPocketCardItem(
    pocket: StudioPocket,
    linkedCardName: String,
    amountsHidden: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onTransferClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bgColor, tintColor) = pocketColorPair(pocket.colorKey)
    val icon = pocketIconForKey(pocket.iconKey)
    val ratio = if (pocket.targetAmount > 0L) {
        (pocket.balance.toFloat() / pocket.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedRatio = animateProgressValue(ratio)
    val percent = (ratio * 100f).toInt()
    val cardInteraction = remember { MutableInteractionSource() }
    val cardScaleModifier = rememberPressScaleModifier(cardInteraction, pressedScale = 0.985f)

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (isSelected) BorderStroke(2.dp, tintColor) else neoCardBorder(),
        shadowElevation = neoCardShadow(),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(cardScaleModifier)
            .testTag("pocket_card_${pocket.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pocket.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (linkedCardName.isNotBlank()) {
                            Surface(
                                color = NeoIndigo,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = linkedCardName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (pocket.purpose.isNotBlank()) {
                            Text(
                                text = pocket.purpose,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                val transferInteraction = remember { MutableInteractionSource() }
                val transferScale = rememberPressScaleModifier(transferInteraction, pressedScale = 0.94f)
                Surface(
                    onClick = onTransferClick,
                    interactionSource = transferInteraction,
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NeoIndigo),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                        .then(transferScale)
                        .testTag("pocket_transfer_btn_${pocket.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Pindah dana kantong",
                            tint = NeoIndigo,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Pindah",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoIndigo,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "Saldo Kantong",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (amountsHidden) "Rp •••••••" else formatRp(pocket.balance),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (pocket.targetAmount > 0L) {
                    Text(
                        text = if (amountsHidden) "$percent%" else "Target ${formatRp(pocket.targetAmount)} ($percent%)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = tintColor,
                    )
                }
            }

            if (pocket.targetAmount > 0L) {
                LinearProgressIndicator(
                    progress = { animatedRatio },
                    color = tintColor,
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

@Composable
fun pocketColorPair(colorKey: String): Pair<Color, Color> = when (colorKey.lowercase()) {
    "emerald" -> NeoSuccessDark to NeoSuccessDark
    "violet" -> NeoViolet to NeoViolet
    "amber" -> NeoWarningDark to NeoWarningDark
    "blue" -> NeoBlue to NeoBlue
    else -> NeoIndigo to NeoIndigo
}

fun pocketIconForKey(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "team" -> Icons.Outlined.Groups
    "ops" -> Icons.Outlined.Tune
    "cash" -> Icons.Outlined.Payments
    "savings" -> Icons.Outlined.Savings
    "camera" -> Icons.Outlined.CameraAlt
    else -> Icons.Outlined.AccountBalanceWallet
}
