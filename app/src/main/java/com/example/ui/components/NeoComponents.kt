package com.example.ui.components

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDanger
import com.example.ui.theme.NeoDraftGray
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoInputBorder
import com.example.ui.theme.NeoMutedText
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoPrimaryDark
import com.example.ui.theme.NeoPrimaryText
import com.example.ui.theme.NeoSecondary
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSidebarText
import com.example.ui.theme.NeoSuccess
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoWarning
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.PrimaryBlueGradient
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoGradientFor
import java.util.Calendar
import java.util.Locale

enum class StudioTab(val label: String) {
    DASHBOARD("Dashboard"),
    ORDERS("Pesanan"),
    CALENDAR("Kalender"),
    LEADS("Leads"),
    CLIENTS("Klien"),
    PACKAGES("Paket"),
}

@Composable
fun NeoTopGreetingHeader(
    badgeText: String,
    greetingTitle: String,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onSearchClick: (() -> Unit)? = null,
    isSearchActive: Boolean = false,
    showVisibilityToggle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NeoSurface,
        border = BorderStroke(1.dp, NeoBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryBlueGradient)
                        .testTag("top_summary_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onSearchClick != null) {
                        NeoCircleIconButton(
                            icon = if (isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = if (isSearchActive) "Tutup pencarian" else "Cari",
                            containerColor = if (isSearchActive) NeoPrimary else NeoSurface,
                            iconTint = if (isSearchActive) Color.White else NeoHeadingText,
                            border = BorderStroke(1.dp, if (isSearchActive) NeoPrimaryDark else NeoBorder),
                            onClick = onSearchClick,
                            testTag = "header_search_button",
                        )
                    }

                    NeoCircleIconButton(
                        icon = Icons.Rounded.Person,
                        contentDescription = "Akun Studio",
                        containerColor = NeoPrimary,
                        iconTint = Color.White,
                        border = BorderStroke(1.dp, NeoPrimaryDark),
                        onClick = onProfileClick,
                        testTag = "profile_button",
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = greetingTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeoHeadingText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showVisibilityToggle) {
                    Spacer(modifier = Modifier.width(4.dp))
                    NeoVisibilityToggleButton(
                        hidden = amountsHidden,
                        onToggle = onToggleAmountsHidden,
                        testTag = "toggle_amounts_visibility",
                    )
                }
            }
        }
    }
}

@Composable
fun NeoCircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    containerColor: Color = NeoSurface,
    iconTint: Color = NeoHeadingText,
    border: BorderStroke = BorderStroke(1.dp, NeoBorder),
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.92f)
    Box(
        modifier = modifier
            .size(48.dp)
            .then(scaleModifier)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false),
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = containerColor,
            border = border,
            shadowElevation = 1.dp,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
fun NeoVisibilityToggleButton(
    hidden: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.90f)
    Box(
        modifier = modifier
            .size(48.dp)
            .then(scaleModifier)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false),
                onClick = onToggle,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = NeoSecondaryBackground,
            border = BorderStroke(1.dp, NeoBorder),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (hidden) "Tampilkan nominal" else "Sembunyikan nominal",
                    tint = NeoPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun NeoFilterChip(
    label: String,
    selected: Boolean,
    showDropdownArrow: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.94f)
    val fgColor by animateColorAsState(
        targetValue = if (selected) Color.White else NeoPrimaryText,
        animationSpec = tween(180),
        label = "chip_fg",
    )

    val chipShape = RoundedCornerShape(9.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(scaleModifier)
            .clip(chipShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(chipShape)
                .background(
                    brush = if (selected) PrimaryBlueGradient else SolidColor(NeoSurface),
                )
                .then(
                    if (!selected) {
                        Modifier.border(1.dp, NeoInputBorder, chipShape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = fgColor,
                    maxLines = 1,
                    softWrap = false,
                )
                if (showDropdownArrow) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun NeoSubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    secondaryActionIcon: ImageVector? = null,
    secondaryActionContentDescription: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    trailingActionIcon: ImageVector? = null,
    trailingActionContentDescription: String? = null,
    onTrailingAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = NeoSurface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                NeoCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBack,
                    testTag = "back_button",
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                ) {
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NeoHeadingText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (secondaryActionIcon != null && onSecondaryAction != null) {
                        NeoCircleIconButton(
                            icon = secondaryActionIcon,
                            contentDescription = secondaryActionContentDescription,
                            onClick = onSecondaryAction,
                            testTag = "top_bar_secondary_action",
                        )
                    }
                    if (trailingActionIcon != null && onTrailingAction != null) {
                        NeoCircleIconButton(
                            icon = trailingActionIcon,
                            contentDescription = trailingActionContentDescription,
                            containerColor = NeoPrimary,
                            iconTint = Color.White,
                            border = BorderStroke(1.dp, NeoPrimaryDark),
                            onClick = onTrailingAction,
                            testTag = "top_bar_trailing_action",
                        )
                    } else if (secondaryActionIcon == null) {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = NeoBorder)
        }
    }
}

@Composable
fun NeoSectionHeader(
    title: String,
    trailingText: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeoHeadingText,
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = NeoPrimary,
            )
        }
    }
}

@Composable
fun NeoGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NeoSurface,
        border = neoCardBorder(),
        shadowElevation = neoCardShadow(),
    ) {
        Column(content = content)
    }
}

@Composable
fun NeoFullWidthSoftButton(
    text: String,
    icon: ImageVector = Icons.Rounded.Add,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
) {
    if (isPrimary) {
        NeoPrimaryButton(
            text = text,
            onClick = onClick,
            leadingIcon = icon,
            size = NeoButtonSize.LARGE,
            fillMaxWidth = true,
            testTag = testTag,
            modifier = modifier,
        )
    } else {
        NeoOutlineButton(
            text = text,
            onClick = onClick,
            leadingIcon = icon,
            size = NeoButtonSize.LARGE,
            fillMaxWidth = true,
            testTag = testTag,
            modifier = modifier,
        )
    }
}

data class NeoQuickAction(
    val label: String,
    val icon: ImageVector,
    val isPrimaryDark: Boolean = false,
    val accentColor: Color? = null,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
fun NeoThreeActionRow(
    actions: List<NeoQuickAction>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        actions.forEach { action ->
            val interactionSource = remember { MutableInteractionSource() }
            val scaleModifier = rememberPressScaleModifier(interactionSource)
            val tileShape = RoundedCornerShape(12.dp)
            val tileBrush: Brush = when {
                action.isPrimaryDark -> PrimaryBlueGradient
                action.accentColor != null -> neoGradientFor(action.accentColor)
                else -> SolidColor(NeoPrimary)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(scaleModifier),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .shadow(4.dp, tileShape)
                        .clip(tileShape)
                        .background(tileBrush)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(bounded = true, color = Color.White),
                            onClick = action.onClick,
                        )
                        .testTag(action.testTag),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 14.sp,
                    ),
                    color = NeoPrimaryText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun NeoListRowItem(
    icon: ImageVector,
    iconTint: Color = Color.White,
    iconBg: Color = NeoPrimary,
    title: String,
    subtitle: String,
    maskedCode: String? = null,
    badgeText: String? = null,
    trailingAmount: String? = null,
    trailingAmountColor: Color = NeoHeadingText,
    statusBadge: String? = null,
    onClick: () -> Unit,
    testTag: String,
) {
    // Enforce solid strong semantic icon tiles — zero pastel washes
    val isNeutralBg = iconBg == NeoSecondaryBackground || iconBg == NeoSurface
    val resolvedIconBg = if (isNeutralBg) NeoPrimary else iconBg
    val resolvedIconTint = if (isNeutralBg) Color.White else if (iconTint == Color.White) Color.White else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(resolvedIconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedIconTint,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = NeoHeadingText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            when {
                !maskedCode.isNullOrBlank() -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "••••",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = NeoSecondaryText,
                        )
                        Surface(
                            color = NeoPrimary,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = maskedCode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeoSecondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
                !badgeText.isNullOrBlank() -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = NeoPrimary,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = badgeText,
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
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeoSecondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
                else -> {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoSecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            if (!trailingAmount.isNullOrBlank()) {
                Text(
                    text = trailingAmount,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = trailingAmountColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (!statusBadge.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                StatusDotText(status = statusBadge)
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = NeoSecondaryText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun StatusDotText(status: String) {
    val dotColor = when (status) {
        "Lunas", "Selesai", "Aktif", "Deal", "Pemasukan" -> NeoSuccessDark
        "DP Terbayar", "Penawaran", "Survey / Meet" -> NeoSecondary
        "Dibatalkan", "Nonaktif", "Batal", "Pengeluaran" -> NeoDanger
        "Draft" -> NeoDraftGray
        else -> NeoWarningDark
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = dotColor,
        )
    }
}

@Composable
fun StatusPillChip(status: String) {
    val variant = when (status) {
        "Lunas", "Selesai", "Aktif", "Deal", "Pemasukan" -> NeoBadgeVariant.SUCCESS
        "DP Terbayar", "Penawaran", "Survey / Meet" -> NeoBadgeVariant.VIOLET
        "Dibatalkan", "Batal", "Pengeluaran" -> NeoBadgeVariant.FAILED
        "Nonaktif" -> NeoBadgeVariant.INACTIVE
        "Draft" -> NeoBadgeVariant.DRAFT
        "Baru", "Follow Up", "Menunggu" -> NeoBadgeVariant.PENDING
        else -> NeoBadgeVariant.ACTIVE
    }
    NeoSolidBadge(text = status, variant = variant)
}

@Composable
fun NeoBottomNavBar(
    currentTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NeoSurface,
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = NeoBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StudioTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon = when (tab) {
                        StudioTab.DASHBOARD -> if (selected) Icons.Rounded.SpaceDashboard else Icons.Outlined.SpaceDashboard
                        StudioTab.ORDERS -> if (selected) Icons.AutoMirrored.Rounded.ReceiptLong else Icons.AutoMirrored.Outlined.ReceiptLong
                        StudioTab.CALENDAR -> if (selected) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
                        StudioTab.LEADS -> if (selected) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Outlined.TrendingUp
                        StudioTab.CLIENTS -> if (selected) Icons.Rounded.People else Icons.Outlined.People
                        StudioTab.PACKAGES -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
                    }
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) Color.White else NeoSidebarText,
                        animationSpec = tween(180),
                        label = "nav_tint",
                    )
                    val labelTint by animateColorAsState(
                        targetValue = if (selected) NeoPrimary else NeoSidebarText,
                        animationSpec = tween(180),
                        label = "nav_label_tint",
                    )
                    val pillWidth by animateDpAsState(
                        targetValue = if (selected) 46.dp else 32.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                        label = "nav_pill_width",
                    )
                    val tabInteractionSource = remember { MutableInteractionSource() }
                    val scaleModifier = rememberPressScaleModifier(tabInteractionSource, pressedScale = 0.92f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .then(scaleModifier)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = tabInteractionSource,
                                indication = androidx.compose.material3.ripple(bounded = true),
                                onClick = { onSelectTab(tab) },
                            )
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .padding(vertical = 3.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(26.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    brush = if (selected) PrimaryBlueGradient else SolidColor(Color.Transparent),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = labelTint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeoSidebarNavigation(
    studioName: String,
    currentTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = NeoSurface,
        modifier = modifier
            .width(228.dp)
            .fillMaxHeight(),
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryBlueGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = studioName.ifBlank { "Kala Studio" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeoHeadingText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Studio Workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoSecondaryText,
                        )
                    }
                }

                HorizontalDivider(color = NeoBorder)
                Spacer(modifier = Modifier.height(4.dp))

                StudioTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon = when (tab) {
                        StudioTab.DASHBOARD -> if (selected) Icons.Rounded.SpaceDashboard else Icons.Outlined.SpaceDashboard
                        StudioTab.ORDERS -> if (selected) Icons.AutoMirrored.Rounded.ReceiptLong else Icons.AutoMirrored.Outlined.ReceiptLong
                        StudioTab.CALENDAR -> if (selected) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
                        StudioTab.LEADS -> if (selected) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Outlined.TrendingUp
                        StudioTab.CLIENTS -> if (selected) Icons.Rounded.People else Icons.Outlined.People
                        StudioTab.PACKAGES -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
                    }
                    val itemShape = RoundedCornerShape(9.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(itemShape)
                            .background(
                                brush = if (selected) PrimaryBlueGradient else SolidColor(Color.Transparent),
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("sidebar_tab_${tab.name.lowercase()}"),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) Color.White else NeoSidebarText,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) Color.White else NeoSidebarText,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = NeoBorder)
                NeoOutlineButton(
                    text = "Profil Studio",
                    onClick = onProfileClick,
                    leadingIcon = Icons.Rounded.Person,
                    size = NeoButtonSize.MEDIUM,
                    fillMaxWidth = true,
                    testTag = "sidebar_profile_button",
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(NeoBorder),
            )
        }
    }
}

@Composable
fun NeoShowcaseCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    onAction: () -> Unit,
    @DrawableRes imageResId: Int = R.drawable.img_studio_showcase,
    imageContentDescription: String = "Ilustrasi studio pernikahan",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NeoSurface,
        border = neoCardBorder(),
        shadowElevation = neoCardShadow(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeoHeadingText,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoSecondaryText,
                )
                Spacer(modifier = Modifier.height(10.dp))
                NeoPrimaryButton(
                    text = buttonLabel,
                    onClick = onAction,
                    size = NeoButtonSize.MEDIUM,
                    fillMaxWidth = false,
                    testTag = "showcase_cta_button",
                )
            }

            Image(
                painter = painterResource(id = imageResId),
                contentDescription = imageContentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 92.dp, height = 110.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
        }
    }
}

@Composable
fun NeoEmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String,
) {
    NeoGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PrimaryBlueGradient),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NeoHeadingText,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NeoSecondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            NeoPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                leadingIcon = Icons.Rounded.Add,
                size = NeoButtonSize.LARGE,
                fillMaxWidth = true,
                testTag = testTag,
            )
        }
    }
}

@Composable
private fun NeoFieldLabel(
    label: String,
    required: Boolean = false,
) {
    val text = if (required) {
        buildAnnotatedString {
            append(label)
            append(" ")
            withStyle(SpanStyle(color = NeoDanger, fontWeight = FontWeight.Bold)) {
                append("*")
            }
        }
    } else {
        buildAnnotatedString { append(label) }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = NeoPrimaryText,
    )
}

@Composable
fun NeoFormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    helperText: String? = null,
    errorText: String? = null,
    isSuccess: Boolean = false,
    required: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val isError = !errorText.isNullOrBlank()
    Column(modifier = modifier.fillMaxWidth()) {
        NeoFieldLabel(label = label, required = required)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoMutedText,
                    )
                }
            },
            readOnly = readOnly,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(9.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NeoSurface,
                unfocusedContainerColor = NeoSurface,
                errorContainerColor = NeoSurface,
                focusedBorderColor = when {
                    isError -> NeoDanger
                    isSuccess -> NeoSuccess
                    else -> NeoPrimary
                },
                unfocusedBorderColor = when {
                    isError -> NeoDanger
                    isSuccess -> NeoSuccess
                    else -> NeoInputBorder
                },
                errorBorderColor = NeoDanger,
                focusedTextColor = NeoPrimaryText,
                unfocusedTextColor = NeoPrimaryText,
                cursorColor = NeoPrimary,
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
        val caption = errorText ?: helperText
        if (!caption.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    isError -> NeoDanger
                    isSuccess -> NeoSuccess
                    else -> NeoSecondaryText
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeoDropdownField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    helperText: String? = null,
    required: Boolean = false,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        NeoFieldLabel(label = label, required = required)
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Pilih $label",
                        tint = NeoSecondaryText,
                    )
                },
                shape = RoundedCornerShape(9.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NeoSurface,
                    unfocusedContainerColor = NeoSurface,
                    focusedBorderColor = NeoPrimary,
                    unfocusedBorderColor = NeoInputBorder,
                    focusedTextColor = NeoPrimaryText,
                    unfocusedTextColor = NeoPrimaryText,
                ),
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag(testTag),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = NeoSurface,
            ) {
                options.forEach { option ->
                    val isSelected = option == selectedValue
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (isSelected) NeoPrimary else NeoPrimaryText,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = NeoPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
        if (!helperText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = NeoSecondaryText,
            )
        }
    }
}

@Composable
fun NeoDateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "mm/dd/yyyy",
    helperText: String? = null,
    required: Boolean = false,
    allowClear: Boolean = false,
    dateFormatPattern: String = "MM/dd/yyyy",
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val openDatePicker = {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = if (dateFormatPattern == "dd/MM/yyyy") {
                    String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year)
                } else {
                    String.format(Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year)
                }
                onValueChange(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        NeoFieldLabel(label = label, required = required)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeoMutedText,
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (allowClear && value.isNotBlank()) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus tanggal",
                                tint = NeoSecondaryText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    IconButton(onClick = openDatePicker) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pilih tanggal",
                            tint = NeoPrimary,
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
                focusedTextColor = NeoPrimaryText,
                unfocusedTextColor = NeoPrimaryText,
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
        if (!helperText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = NeoSecondaryText,
            )
        }
    }
}

@Composable
fun NeoPhotoPickerField(
    label: String,
    uriString: String,
    emptyText: String,
    onUriSelected: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            onUriSelected(uri.toString())
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        NeoFieldLabel(label = label)
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            onClick = {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(9.dp),
            color = NeoSurface,
            border = BorderStroke(1.dp, NeoInputBorder),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag(testTag),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (uriString.isNotBlank() && !uriString.startsWith("preset:")) {
                    AsyncImage(
                        model = uriString,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .border(1.dp, NeoBorder, RoundedCornerShape(9.dp)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(PrimaryBlueGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (uriString.isBlank()) "Pilih File Gambar" else "Gambar Terlampir",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeoHeadingText,
                    )
                    Text(
                        text = if (uriString.isBlank()) emptyText else "Ketuk untuk mengganti berkas",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoSecondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (uriString.isNotBlank()) {
                    IconButton(onClick = { onUriSelected("") }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus gambar",
                            tint = NeoDanger,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PackageCoverImage(
    imageUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    when {
        imageUri.startsWith("preset:metallic") -> {
            Image(
                painter = painterResource(id = R.drawable.img_card_metallic),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }
        imageUri.startsWith("preset:wedding") -> {
            Image(
                painter = painterResource(id = R.drawable.img_pkg_wedding),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }
        imageUri.startsWith("preset:photobooth") -> {
            Image(
                painter = painterResource(id = R.drawable.img_pkg_photobooth),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }
        imageUri.isBlank() || imageUri.startsWith("preset:studio") -> {
            Image(
                painter = painterResource(id = R.drawable.img_studio_showcase),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }
        else -> {
            AsyncImage(
                model = imageUri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(id = R.drawable.img_studio_showcase),
                error = painterResource(id = R.drawable.img_studio_showcase),
                modifier = modifier,
            )
        }
    }
}
