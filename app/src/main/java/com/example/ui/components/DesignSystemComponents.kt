package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldGradient
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDanger
import com.example.ui.theme.NeoDangerDark
import com.example.ui.theme.NeoDisabled
import com.example.ui.theme.NeoDraftGray
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoPrimaryDark
import com.example.ui.theme.NeoPrimaryText
import com.example.ui.theme.NeoSecondary
import com.example.ui.theme.NeoSecondaryDark
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSuccess
import com.example.ui.theme.NeoSuccessDark
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoWarning
import com.example.ui.theme.NeoWarningDark
import com.example.ui.theme.OrangeGradient
import com.example.ui.theme.PrimaryBlueGradient
import com.example.ui.theme.RedGradient
import com.example.ui.theme.VioletGradient

// ============================================================================
// BUTTON COMPONENT SYSTEM
// ============================================================================

enum class NeoButtonVariant {
    PRIMARY,
    SECONDARY,
    SUCCESS,
    DANGER,
    OUTLINE,
    GHOST,
}

enum class NeoButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val iconSize: Dp,
    val fontSizeSp: Int,
) {
    SMALL(height = 32.dp, horizontalPadding = 12.dp, iconSize = 16.dp, fontSizeSp = 13),
    MEDIUM(height = 40.dp, horizontalPadding = 16.dp, iconSize = 17.dp, fontSizeSp = 14),
    LARGE(height = 48.dp, horizontalPadding = 20.dp, iconSize = 18.dp, fontSizeSp = 15),
}

@Composable
fun NeoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NeoButtonVariant = NeoButtonVariant.PRIMARY,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = false,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isInteracting = isPressed || isHovered
    val effectiveEnabled = enabled && !isLoading

    val shape = RoundedCornerShape(10.dp)
    val scaleModifier = rememberPressScaleModifier(interactionSource, pressedScale = 0.98f)

    val backgroundBrush: Brush = when {
        !enabled -> SolidColor(NeoBorder)
        variant == NeoButtonVariant.PRIMARY -> if (isInteracting) {
            SolidColor(NeoPrimaryDark)
        } else {
            PrimaryBlueGradient
        }
        variant == NeoButtonVariant.SECONDARY -> SolidColor(if (isInteracting) NeoSecondaryDark else NeoSecondary)
        variant == NeoButtonVariant.SUCCESS -> SolidColor(if (isInteracting) NeoSuccessDark else NeoSuccessDark)
        variant == NeoButtonVariant.DANGER -> SolidColor(if (isInteracting) NeoDangerDark else NeoDanger)
        variant == NeoButtonVariant.OUTLINE -> SolidColor(if (isInteracting) Color(0xFFF5F7FC) else NeoSurface)
        variant == NeoButtonVariant.GHOST -> SolidColor(if (isInteracting) Color(0xFFF5F7FC) else Color.Transparent)
        else -> PrimaryBlueGradient
    }

    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> NeoDisabled
            variant == NeoButtonVariant.OUTLINE || variant == NeoButtonVariant.GHOST -> NeoPrimary
            else -> Color.White
        },
        animationSpec = tween(150),
        label = "neo_btn_fg",
    )

    val borderStroke: BorderStroke? = when {
        !enabled && variant == NeoButtonVariant.OUTLINE -> BorderStroke(1.dp, NeoBorder)
        variant == NeoButtonVariant.OUTLINE -> BorderStroke(1.dp, NeoPrimary)
        else -> null
    }

    val shadowModifier = if (enabled && variant == NeoButtonVariant.PRIMARY) {
        Modifier.shadow(
            elevation = if (isInteracting) 2.dp else 6.dp,
            shape = shape,
            ambientColor = NeoPrimary.copy(alpha = 0.35f),
            spotColor = NeoPrimary.copy(alpha = 0.35f),
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .height(size.height)
                .then(scaleModifier)
                .then(shadowModifier)
                .clip(shape)
                .background(brush = backgroundBrush, shape = shape)
                .then(
                    if (borderStroke != null) {
                        Modifier.border(borderStroke, shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(
                        bounded = true,
                        color = if (variant == NeoButtonVariant.OUTLINE || variant == NeoButtonVariant.GHOST) {
                            NeoPrimary
                        } else {
                            Color.White
                        },
                    ),
                    enabled = effectiveEnabled,
                    onClick = onClick,
                )
                .padding(horizontal = size.horizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            // Keep layout width stable between normal and loading states
            Box(contentAlignment = Alignment.Center) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.alpha(if (isLoading) 0f else 1f),
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(size.iconSize),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = size.fontSizeSp.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        color = contentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            }
        }
    }
}

@Composable
fun NeoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.PRIMARY,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

@Composable
fun NeoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.SECONDARY,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

@Composable
fun NeoSuccessButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.SUCCESS,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

@Composable
fun NeoDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.DANGER,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

@Composable
fun NeoOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.LARGE,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.OUTLINE,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

@Composable
fun NeoGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: NeoButtonSize = NeoButtonSize.MEDIUM,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = false,
    testTag: String? = null,
) = NeoButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = NeoButtonVariant.GHOST,
    size = size,
    leadingIcon = leadingIcon,
    enabled = enabled,
    isLoading = isLoading,
    fillMaxWidth = fillMaxWidth,
    testTag = testTag,
)

// ============================================================================
// CARD COMPONENT SYSTEM
// ============================================================================

enum class NeoGradientCardStyle {
    PRIMARY_BLUE,
    VIOLET,
    EMERALD,
    ORANGE,
    RED,
}

@Composable
fun NeoStandardCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = NeoSurface,
            border = BorderStroke(1.dp, NeoBorder),
            shadowElevation = 3.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = NeoSurface,
            border = BorderStroke(1.dp, NeoBorder),
            shadowElevation = 3.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun NeoGradientCard(
    style: NeoGradientCardStyle,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val brush = when (style) {
        NeoGradientCardStyle.PRIMARY_BLUE -> PrimaryBlueGradient
        NeoGradientCardStyle.VIOLET -> VioletGradient
        NeoGradientCardStyle.EMERALD -> EmeraldGradient
        NeoGradientCardStyle.ORANGE -> OrangeGradient
        NeoGradientCardStyle.RED -> RedGradient
    }
    val shadowColor = when (style) {
        NeoGradientCardStyle.PRIMARY_BLUE -> NeoPrimary
        NeoGradientCardStyle.VIOLET -> NeoSecondary
        NeoGradientCardStyle.EMERALD -> NeoSuccess
        NeoGradientCardStyle.ORANGE -> NeoWarning
        NeoGradientCardStyle.RED -> NeoDanger
    }

    val boxModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = 6.dp,
            shape = shape,
            ambientColor = shadowColor.copy(alpha = 0.30f),
            spotColor = shadowColor.copy(alpha = 0.30f),
        )
        .clip(shape)
        .background(brush)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(contentPadding)

    Column(modifier = boxModifier, content = content)
}

// ============================================================================
// BADGE & STATUS SYSTEM
// ============================================================================

enum class NeoBadgeVariant {
    SUCCESS,
    PENDING,
    FAILED,
    ACTIVE,
    VIOLET,
    INACTIVE,
    DRAFT,
}

@Composable
fun NeoSolidBadge(
    text: String,
    variant: NeoBadgeVariant,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (variant) {
        NeoBadgeVariant.SUCCESS -> NeoSuccessDark
        NeoBadgeVariant.PENDING -> NeoWarningDark
        NeoBadgeVariant.FAILED -> NeoDangerDark
        NeoBadgeVariant.ACTIVE -> NeoPrimary
        NeoBadgeVariant.VIOLET -> NeoSecondary
        NeoBadgeVariant.INACTIVE -> NeoSecondaryText
        NeoBadgeVariant.DRAFT -> NeoDraftGray
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// ============================================================================
// MODAL & DIALOG SYSTEM
// ============================================================================

@Composable
fun NeoConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDanger: Boolean = false,
    cancelLabel: String = "Batal",
    confirmTestTag: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = NeoSurface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NeoHeadingText,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = NeoPrimaryText,
            )
        },
        confirmButton = {
            if (isDanger) {
                NeoDangerButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    size = NeoButtonSize.MEDIUM,
                    fillMaxWidth = false,
                    testTag = confirmTestTag,
                )
            } else {
                NeoPrimaryButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    size = NeoButtonSize.MEDIUM,
                    fillMaxWidth = false,
                    testTag = confirmTestTag,
                )
            }
        },
        dismissButton = {
            NeoOutlineButton(
                text = cancelLabel,
                onClick = onDismiss,
                size = NeoButtonSize.MEDIUM,
                fillMaxWidth = false,
            )
        },
    )
}

// ============================================================================
// NOTIFICATION & FEEDBACK SYSTEM
// ============================================================================

@Composable
fun NeoNotificationSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val msg = snackbarData.visuals.message
    val lower = msg.lowercase()
    val (bgColor, icon) = when {
        lower.contains("gagal") || lower.contains("error") || lower.contains("hapus") || lower.contains("tidak bisa") || lower.contains("kurang") -> {
            NeoDangerDark to Icons.Rounded.ErrorOutline
        }
        lower.contains("peringatan") || lower.contains("pending") || lower.contains("belum") || lower.contains("wajib") -> {
            NeoWarningDark to Icons.Rounded.WarningAmber
        }
        lower.contains("berhasil") || lower.contains("tersimpan") || lower.contains("lunas") || lower.contains("disalin") || lower.contains("dibuat") || lower.contains("selesai") -> {
            NeoSuccessDark to Icons.Rounded.CheckCircle
        }
        else -> {
            NeoPrimary to Icons.Rounded.Info
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = msg,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { snackbarData.dismiss() },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Tutup notifikasi",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
