package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoRed
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftMutedColor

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
        shape = CircleShape,
        color = neoSoftMutedColor(),
        border = neoControlBorder(),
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
                Surface(
                    onClick = { onToggle(tableMode) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                        .testTag("${testTagPrefix}_${if (tableMode) "table" else "list"}_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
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
            containerColor = MaterialTheme.colorScheme.surface,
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
                                color = if (isSelected) NeoIndigo else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = NeoIndigo,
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
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = NeoRed.copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(1.dp, NeoRed.copy(alpha = 0.45f)),
            modifier = Modifier.height(31.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset filter",
                    tint = NeoRed,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeoRed,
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
    val zebraBg = neoSoftMutedColor().copy(alpha = 0.52f)
    val headerBg = NeoIndigoBg

    NeoGroupedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$tableTitle · ${items.size} baris · ${columns.size} kolom",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Geser samping →",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = NeoIndigo,
            )
        }

        HorizontalDivider(color = neoDividerColor())

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(horizontalScrollState),
        ) {
            // Sticky Header Row
            Row(
                modifier = Modifier
                    .background(headerBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                columns.forEach { col ->
                    Text(
                        text = col.header,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = if (col.alignEnd) TextAlign.End else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .width(col.width)
                            .padding(horizontal = 6.dp),
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline,
            )

            // Data Rows
            items.forEachIndexed { idx, item ->
                val rowBg = if (idx % 2 == 1) zebraBg else MaterialTheme.colorScheme.surface
                Row(
                    modifier = Modifier
                        .background(rowBg)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onRowClick(item) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                        .testTag("${testTagPrefix}_table_row_$idx"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(34.dp),
                    )
                    columns.forEach { col ->
                        val rawValue = col.value(item).trim().ifBlank { "-" }
                        val resolvedColor = col.accentColor?.invoke(item)
                            ?: if (rawValue == "-") {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        val baseStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = if (col.isMono) JetBrainsMono else MaterialTheme.typography.bodySmall.fontFamily,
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
                                .padding(horizontal = 6.dp),
                        )
                    }
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(color = neoDividerColor())
                }
            }
        }
    }
}
