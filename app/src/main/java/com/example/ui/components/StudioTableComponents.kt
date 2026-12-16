package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoBorder
import com.example.ui.theme.NeoDanger
import com.example.ui.theme.NeoHeadingText
import com.example.ui.theme.NeoMutedText
import com.example.ui.theme.NeoPrimary
import com.example.ui.theme.NeoPrimaryText
import com.example.ui.theme.NeoSecondaryBackground
import com.example.ui.theme.NeoSecondaryText
import com.example.ui.theme.NeoSurface
import com.example.ui.theme.NeoTableHeaderBg
import com.example.ui.theme.NeoTableHeaderText
import com.example.ui.theme.PrimaryBlueGradient
import kotlin.math.ceil

data class NeoTableColumn<T>(
    val header: String,
    val width: Dp,
    val alignEnd: Boolean = false,
    val isMono: Boolean = false,
    val isBold: Boolean = false,
    val maxLines: Int = 2,
    val accentColor: ((T) -> Color?)? = null,
    val value: (T) -> String,
)

@Composable
fun NeoViewModeToggle(
    isTableView: Boolean,
    onToggle: (Boolean) -> Unit,
    listLabel: String = "Daftar",
    tableLabel: String = "Tabel",
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = NeoSecondaryBackground,
        border = BorderStroke(1.dp, NeoBorder),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                Triple(false, listLabel, Icons.AutoMirrored.Rounded.ViewList),
                Triple(true, tableLabel, Icons.Rounded.TableChart),
            ).forEach { (tableMode, label, icon) ->
                val selected = isTableView == tableMode
                val pillShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
                        .clip(pillShape)
                        .background(
                            brush = if (selected) PrimaryBlueGradient else SolidColor(Color.Transparent),
                        )
                        .clickable { onToggle(tableMode) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("${testTagPrefix}_${if (tableMode) "table" else "list"}_toggle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) Color.White else NeoSecondaryText,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            color = if (selected) Color.White else NeoSecondaryText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeoDropdownFilterChip(
    prefixLabel: String,
    selectedValue: String,
    options: List<String>,
    defaultValue: String = "Semua",
    onSelected: (String) -> Unit,
    testTag: String,
    optionLabel: (String) -> String = { it },
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val isActive = selectedValue != defaultValue
    val chipText = if (isActive) {
        "$prefixLabel: ${optionLabel(selectedValue)}"
    } else {
        "$prefixLabel: ${optionLabel(defaultValue)}"
    }

    Box(modifier = modifier) {
        NeoFilterChip(
            label = chipText,
            selected = isActive,
            showDropdownArrow = true,
            onClick = { expanded = true },
            testTag = testTag,
        )
        DropdownMenu(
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
                                text = optionLabel(option),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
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
}

@Composable
fun NeoResetFilterChip(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = NeoDanger,
            modifier = Modifier.height(34.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset filter",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun <T> NeoDataTableCard(
    items: List<T>,
    columns: List<NeoTableColumn<T>>,
    onRowClick: (T) -> Unit,
    testTagPrefix: String,
    tableTitle: String = "Tabel Data Lengkap",
    modifier: Modifier = Modifier,
) {
    val horizontalScrollState = rememberScrollState()
    val pageSize = 10
    val totalPages = ceil(items.size / pageSize.toDouble()).toInt().coerceAtLeast(1)
    var currentPage by remember { mutableIntStateOf(0) }
    LaunchedEffect(items.size) {
        if (currentPage >= totalPages) currentPage = 0
    }
    val pageStart = currentPage * pageSize
    val visibleItems = remember(items, currentPage) {
        items.drop(pageStart).take(pageSize)
    }

    NeoGroupedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeoSurface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$tableTitle · ${items.size} baris · ${columns.size} kolom",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = NeoHeadingText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Geser samping →",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = NeoPrimary,
            )
        }

        HorizontalDivider(color = NeoBorder)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScrollState),
        ) {
            // Table Header (#F5F7FC background, #334155 text, weight 600)
            Row(
                modifier = Modifier
                    .background(NeoTableHeaderBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = NeoTableHeaderText,
                    modifier = Modifier.width(34.dp),
                )
                columns.forEach { col ->
                    Text(
                        text = col.header,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NeoTableHeaderText,
                        textAlign = if (col.alignEnd) TextAlign.End else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .width(col.width)
                            .padding(horizontal = 8.dp),
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = NeoBorder)

            // Data Rows (#FFFFFF background, #26334D text, #E1E6F0 bottom border)
            visibleItems.forEachIndexed { localIdx, item ->
                val globalIdx = pageStart + localIdx
                val rowBg = if (localIdx % 2 == 1) NeoSecondaryBackground.copy(alpha = 0.55f) else NeoSurface
                Row(
                    modifier = Modifier
                        .background(rowBg)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onRowClick(item) }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                        .testTag("${testTagPrefix}_table_row_$globalIdx"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${globalIdx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = NeoSecondaryText,
                        modifier = Modifier.width(34.dp),
                    )
                    columns.forEach { col ->
                        val rawValue = col.value(item).trim().ifBlank { "-" }
                        val resolvedColor = col.accentColor?.invoke(item)
                            ?: if (rawValue == "-") NeoMutedText else NeoPrimaryText
                        val baseStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (col.isMono) JetBrainsMono else MaterialTheme.typography.bodyMedium.fontFamily,
                            fontWeight = if (col.isBold) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        Text(
                            text = rawValue,
                            style = baseStyle,
                            color = resolvedColor,
                            textAlign = if (col.alignEnd) TextAlign.End else TextAlign.Start,
                            maxLines = col.maxLines,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .width(col.width)
                                .padding(horizontal = 8.dp),
                        )
                    }
                }
                if (localIdx < visibleItems.lastIndex) {
                    HorizontalDivider(color = NeoBorder)
                }
            }
        }

        if (totalPages > 1) {
            HorizontalDivider(color = NeoBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeoSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Halaman ${currentPage + 1} dari $totalPages",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoSecondaryText,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { if (currentPage > 0) currentPage -= 1 },
                        enabled = currentPage > 0,
                        shape = RoundedCornerShape(8.dp),
                        color = NeoSurface,
                        border = BorderStroke(1.dp, NeoBorder),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Halaman sebelumnya",
                                tint = if (currentPage > 0) NeoPrimary else NeoMutedText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    for (p in 0 until totalPages) {
                        val isActivePage = p == currentPage
                        Surface(
                            onClick = { currentPage = p },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isActivePage) NeoPrimary else NeoSurface,
                            border = BorderStroke(1.dp, if (isActivePage) NeoPrimary else NeoBorder),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${p + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isActivePage) Color.White else NeoPrimaryText,
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = { if (currentPage < totalPages - 1) currentPage += 1 },
                        enabled = currentPage < totalPages - 1,
                        shape = RoundedCornerShape(8.dp),
                        color = NeoSurface,
                        border = BorderStroke(1.dp, NeoBorder),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Halaman berikutnya",
                                tint = if (currentPage < totalPages - 1) NeoPrimary else NeoMutedText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
