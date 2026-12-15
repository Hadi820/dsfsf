package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioPocket
import com.example.data.model.StudioTransaction
import com.example.data.model.formatRp
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.StudioBankCardVisual
import com.example.ui.components.pocketColorPair
import com.example.ui.components.pocketIconForKey
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoSoftMutedColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailSheet(
    card: StudioAccountCard,
    linkedPockets: List<StudioPocket>,
    cardTransactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    onDismiss: () -> Unit,
    onAddIncomeToCard: (StudioAccountCard) -> Unit,
    onAddExpenseFromCard: (StudioAccountCard) -> Unit,
    onTransferFromCard: (StudioAccountCard) -> Unit,
    onEditCard: (StudioAccountCard) -> Unit,
    onDeleteCard: (StudioAccountCard) -> Unit,
    onOpenPocket: (StudioPocket) -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            StudioBankCardVisual(
                card = card,
                linkedPocketCount = linkedPockets.size,
                amountsHidden = amountsHidden,
                onClick = {},
            )

            NeoThreeActionRow(
                actions = listOf(
                    NeoQuickAction(
                        label = "+ Pemasukan",
                        icon = Icons.Rounded.ArrowDownward,
                        isPrimaryDark = true,
                        testTag = "card_sheet_income_btn",
                        onClick = { onAddIncomeToCard(card) },
                    ),
                    NeoQuickAction(
                        label = "+ Pengeluaran",
                        icon = Icons.Rounded.ArrowUpward,
                        testTag = "card_sheet_expense_btn",
                        onClick = { onAddExpenseFromCard(card) },
                    ),
                    NeoQuickAction(
                        label = "Transfer",
                        icon = Icons.Rounded.SwapHoriz,
                        testTag = "card_sheet_transfer_btn",
                        onClick = { onTransferFromCard(card) },
                    ),
                ),
            )

            if (linkedPockets.isNotEmpty()) {
                Text(
                    text = "Kantong Terhubung (${linkedPockets.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    linkedPockets.forEach { pocket ->
                        val (bg, tint) = pocketColorPair(pocket.colorKey)
                        Surface(
                            onClick = { onOpenPocket(pocket) },
                            shape = RoundedCornerShape(14.dp),
                            color = neoSoftMutedColor(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = pocketIconForKey(pocket.iconKey),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pocket.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    )
                                    if (pocket.purpose.isNotBlank()) {
                                        Text(
                                            text = pocket.purpose,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Text(
                                    text = if (amountsHidden) "Rp •••••" else formatRp(pocket.balance),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = tint,
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Aktivitas Terbaru (${cardTransactions.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (cardTransactions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Belum ada transaksi tercatat untuk kartu ${card.bankName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        cardTransactions.take(5).forEachIndexed { idx, tx ->
                            val isOut = tx.type == "Pengeluaran" || (tx.type == "Transfer" && tx.cardId == card.id)
                            val color = when {
                                tx.type == "Transfer" -> NeoViolet
                                isOut -> NeoRed
                                else -> NeoEmerald
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${tx.date} · ${tx.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (amountsHidden) "Rp •••••" else "${if (isOut) "-" else "+"}${formatRp(tx.amount)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = color,
                                )
                            }
                            if (idx < minOf(4, cardTransactions.lastIndex)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onEditCard(card) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("card_sheet_edit_btn"),
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Kartu")
                }

                Surface(
                    onClick = { confirmDelete = true },
                    shape = RoundedCornerShape(16.dp),
                    color = NeoRed,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("card_sheet_delete_btn"),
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
                        Text("Hapus", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus Kartu ${card.bankName}?") },
            text = { Text("Kartu ini akan dihapus dari daftar Kartu Saya. Kantong terhubung tidak akan terhapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteCard(card)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardFormSheet(
    initialCard: StudioAccountCard? = null,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudioAccountCard) -> Unit,
) {
    val isEditing = initialCard != null && initialCard.id.isNotBlank()
    var bankName by remember(initialCard) { mutableStateOf(initialCard?.bankName ?: "") }
    var category by remember(initialCard) { mutableStateOf(initialCard?.category ?: "Bank") }
    var cardType by remember(initialCard) { mutableStateOf(initialCard?.cardType ?: "Debit") }
    var maskedNumber by remember(initialCard) { mutableStateOf(initialCard?.maskedNumber ?: "") }
    var cardHolder by remember(initialCard) { mutableStateOf(initialCard?.cardHolder ?: "MADANIAH") }
    var expiry by remember(initialCard) { mutableStateOf(initialCard?.expiry ?: "") }
    var balanceText by remember(initialCard) {
        mutableStateOf((initialCard?.balance ?: 0L).toString())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedBalance = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isEditing) "Edit Kartu ${initialCard?.bankName}" else "Tambah Kartu Bank / Tunai",
                style = MaterialTheme.typography.headlineSmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioCatalogConstants.cardCategories.forEach { cat ->
                    NeoFilterChip(
                        label = cat,
                        selected = category == cat,
                        onClick = {
                            category = cat
                            if (cat == "Tunai" && cardType == "Kredit") cardType = "Debit"
                        },
                        testTag = "card_form_cat_$cat",
                    )
                }
            }

            NeoFormTextField(
                label = if (category == "Tunai") "Nama Kas / Dompet Tunai *" else "Nama Bank / Kartu *",
                value = bankName,
                onValueChange = { bankName = it },
                placeholder = if (category == "Tunai") "Contoh: KAS VENA / TUNAI STUDIO" else "Contoh: BANK JAGO / BCA",
                testTag = "card_form_bank_input",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    NeoDropdownField(
                        label = "Jenis Kartu",
                        selectedValue = cardType,
                        options = StudioCatalogConstants.cardTypes,
                        onSelected = { cardType = it },
                        testTag = "card_form_type_dropdown",
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    NeoFormTextField(
                        label = "Expiry / ID (Opsional)",
                        value = expiry,
                        onValueChange = { expiry = it },
                        placeholder = "10433572",
                        testTag = "card_form_expiry_input",
                    )
                }
            }

            NeoFormTextField(
                label = "Nomor Kartu (Opsional)",
                value = maskedNumber,
                onValueChange = { maskedNumber = it },
                placeholder = "8445 •••• •••• 8445",
                helperText = "Kosongkan untuk membuat format nomor otomatis.",
                testTag = "card_form_number_input",
            )

            NeoFormTextField(
                label = "Card Holder *",
                value = cardHolder,
                onValueChange = { cardHolder = it },
                placeholder = "MADANIAH",
                testTag = "card_form_holder_input",
            )

            NeoFormTextField(
                label = "Saldo Kartu (Rp)",
                value = balanceText,
                onValueChange = { balanceText = it.filter { ch -> ch.isDigit() }.ifEmpty { "0" } },
                helperText = formatRp(parsedBalance),
                keyboardType = KeyboardType.Number,
                testTag = "card_form_balance_input",
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = {
                    if (bankName.isBlank()) {
                        errorMsg = "Nama Bank / Kas wajib diisi."
                    } else if (cardHolder.isBlank()) {
                        errorMsg = "Card Holder wajib diisi."
                    } else {
                        errorMsg = null
                        onSave(
                            StudioAccountCard(
                                id = initialCard?.id ?: "",
                                bankName = bankName.trim().uppercase(),
                                cardType = cardType,
                                category = category,
                                maskedNumber = maskedNumber.trim(),
                                cardHolder = cardHolder.trim().uppercase(),
                                expiry = expiry.trim(),
                                balance = parsedBalance,
                                accentStyle = initialCard?.accentStyle ?: "Obsidian",
                                createdAt = initialCard?.createdAt ?: System.currentTimeMillis(),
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
                    .height(52.dp)
                    .testTag("save_card_button"),
            ) {
                Text(if (isEditing) "Simpan Perubahan Kartu" else "Tambah Kartu")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketDetailSheet(
    pocket: StudioPocket,
    linkedCard: StudioAccountCard?,
    pocketTransactions: List<StudioTransaction>,
    amountsHidden: Boolean,
    onDismiss: () -> Unit,
    onTopUpFromCard: (StudioPocket) -> Unit,
    onWithdrawToCard: (StudioPocket) -> Unit,
    onAddExpenseFromPocket: (StudioPocket) -> Unit,
    onEditPocket: (StudioPocket) -> Unit,
    onDeletePocket: (StudioPocket) -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val (bgColor, tintColor) = pocketColorPair(pocket.colorKey)
    val ratio = if (pocket.targetAmount > 0L) {
        (pocket.balance.toFloat() / pocket.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = pocketIconForKey(pocket.iconKey),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pocket.name,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = linkedCard?.let { "Terhubung ke ${it.bankName} (${it.category})" }
                            ?: "Belum terhubung kartu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = neoSoftMutedColor(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Saldo Kantong",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (amountsHidden) "Rp •••••••" else formatRp(pocket.balance),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (pocket.targetAmount > 0L) {
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = tintColor,
                            trackColor = MaterialTheme.colorScheme.surface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                        )
                        Text(
                            text = "Target: ${if (amountsHidden) "••••" else formatRp(pocket.targetAmount)} (${(ratio * 100f).toInt()}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = tintColor,
                        )
                    }
                    if (pocket.purpose.isNotBlank()) {
                        Text(
                            text = pocket.purpose,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            NeoThreeActionRow(
                actions = listOf(
                    NeoQuickAction(
                        label = "Isi dari Kartu",
                        icon = Icons.Rounded.ArrowDownward,
                        isPrimaryDark = true,
                        testTag = "pocket_sheet_topup_btn",
                        onClick = { onTopUpFromCard(pocket) },
                    ),
                    NeoQuickAction(
                        label = "Tarik ke Kartu",
                        icon = Icons.Rounded.SwapHoriz,
                        testTag = "pocket_sheet_withdraw_btn",
                        onClick = { onWithdrawToCard(pocket) },
                    ),
                    NeoQuickAction(
                        label = "+ Pengeluaran",
                        icon = Icons.Rounded.ArrowUpward,
                        testTag = "pocket_sheet_expense_btn",
                        onClick = { onAddExpenseFromPocket(pocket) },
                    ),
                ),
            )

            Text(
                text = "Riwayat Kantong (${pocketTransactions.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (pocketTransactions.isEmpty()) {
                Text(
                    text = "Belum ada transaksi atau pemindahan dana untuk kantong ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        pocketTransactions.take(5).forEachIndexed { idx, tx ->
                            val isOut = tx.type == "Pengeluaran" || (tx.type == "Transfer" && tx.pocketId == pocket.id)
                            val color = when {
                                tx.type == "Transfer" -> NeoViolet
                                isOut -> NeoRed
                                else -> NeoEmerald
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${tx.date} · ${tx.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (amountsHidden) "Rp •••••" else "${if (isOut) "-" else "+"}${formatRp(tx.amount)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = color,
                                )
                            }
                            if (idx < minOf(4, pocketTransactions.lastIndex)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onEditPocket(pocket) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pocket_sheet_edit_btn"),
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Kantong")
                }

                Surface(
                    onClick = { confirmDelete = true },
                    shape = RoundedCornerShape(16.dp),
                    color = NeoRed,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pocket_sheet_delete_btn"),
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
                        Text("Hapus", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Hapus Kantong ${pocket.name}?") },
            text = { Text("Kantong ini akan dihapus dari daftar Kantong Keuangan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeletePocket(pocket)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketFormSheet(
    initialPocket: StudioPocket? = null,
    cards: List<StudioAccountCard>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudioPocket) -> Unit,
) {
    val isEditing = initialPocket != null && initialPocket.id.isNotBlank()
    var name by remember(initialPocket) { mutableStateOf(initialPocket?.name ?: "") }
    var purpose by remember(initialPocket) { mutableStateOf(initialPocket?.purpose ?: "") }
    var linkedCardId by remember(initialPocket, cards) {
        mutableStateOf(initialPocket?.linkedCardId?.takeIf { id -> cards.any { it.id == id } } ?: cards.firstOrNull()?.id ?: "")
    }
    var balanceText by remember(initialPocket) { mutableStateOf((initialPocket?.balance ?: 0L).toString()) }
    var targetText by remember(initialPocket) { mutableStateOf((initialPocket?.targetAmount ?: 0L).toString()) }
    var colorKey by remember(initialPocket) { mutableStateOf(initialPocket?.colorKey ?: "emerald") }
    var iconKey by remember(initialPocket) { mutableStateOf(initialPocket?.iconKey ?: "wallet") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cardOptions = listOf("Tanpa kartu utama") + cards.map { "${it.bankName} (${it.category})" }
    val selectedCardLabel = cards.firstOrNull { it.id == linkedCardId }
        ?.let { "${it.bankName} (${it.category})" }
        ?: "Tanpa kartu utama"

    val parsedBalance = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val parsedTarget = targetText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isEditing) "Edit Kantong" else "Buat Kantong Baru",
                style = MaterialTheme.typography.headlineSmall,
            )

            NeoFormTextField(
                label = "Nama Kantong *",
                value = name,
                onValueChange = { name = it },
                placeholder = "Contoh: Fee Tim, Dana Darurat, Beli Lensa",
                testTag = "pocket_form_name_input",
            )

            NeoFormTextField(
                label = "Tujuan / Deskripsi",
                value = purpose,
                onValueChange = { purpose = it },
                placeholder = "Contoh: Alokasi honor fotografer & vendor acara",
                testTag = "pocket_form_purpose_input",
            )

            NeoDropdownField(
                label = "Terhubung ke Kartu",
                selectedValue = selectedCardLabel,
                options = cardOptions,
                onSelected = { label ->
                    val idx = cardOptions.indexOf(label) - 1
                    linkedCardId = if (idx in cards.indices) cards[idx].id else ""
                },
                testTag = "pocket_form_card_dropdown",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    NeoFormTextField(
                        label = "Saldo Awal (Rp)",
                        value = balanceText,
                        onValueChange = { balanceText = it.filter { ch -> ch.isDigit() }.ifEmpty { "0" } },
                        helperText = formatRp(parsedBalance),
                        keyboardType = KeyboardType.Number,
                        testTag = "pocket_form_balance_input",
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    NeoFormTextField(
                        label = "Target Saldo (Rp)",
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() }.ifEmpty { "0" } },
                        helperText = if (parsedTarget > 0L) formatRp(parsedTarget) else "Opsional",
                        keyboardType = KeyboardType.Number,
                        testTag = "pocket_form_target_input",
                    )
                }
            }

            Text(
                text = "Ikon & Warna Kantong",
                style = MaterialTheme.typography.labelMedium,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StudioCatalogConstants.pocketIcons.forEach { key ->
                    val selected = iconKey == key
                    val (bg, _) = pocketColorPair(colorKey)
                    Surface(
                        onClick = { iconKey = key },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) bg else neoSoftMutedColor(),
                        border = if (selected) null else neoControlBorder(),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = pocketIconForKey(key),
                                contentDescription = key,
                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioCatalogConstants.pocketColors.forEach { cKey ->
                    val (bg, _) = pocketColorPair(cKey)
                    val selected = colorKey == cKey
                    Surface(
                        onClick = { colorKey = cKey },
                        shape = CircleShape,
                        color = bg,
                        border = if (selected) BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface) else null,
                        modifier = Modifier.size(36.dp),
                    ) {
                        if (selected) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMsg = "Nama kantong wajib diisi."
                    } else {
                        errorMsg = null
                        onSave(
                            StudioPocket(
                                id = initialPocket?.id ?: "",
                                name = name.trim(),
                                purpose = purpose.trim(),
                                linkedCardId = linkedCardId,
                                balance = parsedBalance,
                                targetAmount = parsedTarget,
                                colorKey = colorKey,
                                iconKey = iconKey,
                                createdAt = initialPocket?.createdAt ?: System.currentTimeMillis(),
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
                    .height(52.dp)
                    .testTag("save_pocket_button"),
            ) {
                Text(if (isEditing) "Simpan Perubahan Kantong" else "Buat Kantong")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

data class FundEndpoint(
    val isPocket: Boolean,
    val id: String,
    val label: String,
    val balance: Long,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferFundsSheet(
    cards: List<StudioAccountCard>,
    pockets: List<StudioPocket>,
    initialFromIsPocket: Boolean = false,
    initialFromId: String = "",
    initialToIsPocket: Boolean = true,
    initialToId: String = "",
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirmTransfer: (
        fromIsPocket: Boolean,
        fromId: String,
        toIsPocket: Boolean,
        toId: String,
        amount: Long,
        notes: String,
    ) -> Unit,
) {
    val endpoints = remember(cards, pockets) {
        cards.map { FundEndpoint(false, it.id, "Kartu · ${it.bankName} (${formatRp(it.balance)})", it.balance) } +
            pockets.map { FundEndpoint(true, it.id, "Kantong · ${it.name} (${formatRp(it.balance)})", it.balance) }
    }

    val defaultFrom = remember(endpoints, initialFromIsPocket, initialFromId) {
        endpoints.firstOrNull { it.isPocket == initialFromIsPocket && it.id == initialFromId }
            ?: endpoints.firstOrNull()
    }
    val defaultTo = remember(endpoints, initialToIsPocket, initialToId, defaultFrom) {
        endpoints.firstOrNull { it.isPocket == initialToIsPocket && it.id == initialToId }
            ?: endpoints.firstOrNull { !(it.isPocket == defaultFrom?.isPocket && it.id == defaultFrom?.id) }
            ?: endpoints.firstOrNull()
    }

    var fromKey by remember(defaultFrom) {
        mutableStateOf(defaultFrom?.let { "${it.isPocket}:${it.id}" } ?: "")
    }
    var toKey by remember(defaultTo) {
        mutableStateOf(defaultTo?.let { "${it.isPocket}:${it.id}" } ?: "")
    }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fromEndpoint = endpoints.firstOrNull { "${it.isPocket}:${it.id}" == fromKey }
    val toEndpoint = endpoints.firstOrNull { "${it.isPocket}:${it.id}" == toKey }
    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Pindah / Transfer Dana",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Pindahkan saldo antar Kartu Bank, Kas Tunai, dan Kantong secara real-time.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            NeoDropdownField(
                label = "Dari Sumber Dana",
                selectedValue = fromEndpoint?.label ?: "Pilih sumber",
                options = endpoints.map { it.label },
                onSelected = { label ->
                    endpoints.firstOrNull { it.label == label }?.let { picked ->
                        fromKey = "${picked.isPocket}:${picked.id}"
                    }
                },
                testTag = "transfer_from_dropdown",
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    onClick = {
                        val tmp = fromKey
                        fromKey = toKey
                        toKey = tmp
                    },
                    shape = CircleShape,
                    color = neoSoftMutedColor(),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Tukar sumber dan tujuan",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            NeoDropdownField(
                label = "Ke Tujuan Dana",
                selectedValue = toEndpoint?.label ?: "Pilih tujuan",
                options = endpoints.map { it.label },
                onSelected = { label ->
                    endpoints.firstOrNull { it.label == label }?.let { picked ->
                        toKey = "${picked.isPocket}:${picked.id}"
                    }
                },
                testTag = "transfer_to_dropdown",
            )

            NeoFormTextField(
                label = "Nominal Pemindahan (Rp) *",
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                placeholder = "500000",
                helperText = if (parsedAmount > 0L) formatRp(parsedAmount) else "Saldo sumber: ${formatRp(fromEndpoint?.balance ?: 0L)}",
                keyboardType = KeyboardType.Number,
                testTag = "transfer_amount_input",
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    500_000L to "500 rb",
                    1_000_000L to "1 jt",
                    2_500_000L to "2,5 jt",
                    5_000_000L to "5 jt",
                ).forEach { (presetVal, label) ->
                    NeoFilterChip(
                        label = label,
                        selected = parsedAmount == presetVal,
                        onClick = { amountText = presetVal.toString() },
                        testTag = "transfer_preset_$presetVal",
                    )
                }
            }

            NeoFormTextField(
                label = "Catatan (Opsional)",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Misal: Alokasi fee tim wedding akhir pekan",
                testTag = "transfer_notes_input",
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = {
                    when {
                        fromEndpoint == null || toEndpoint == null -> errorMsg = "Pilih sumber dan tujuan dana."
                        fromEndpoint.isPocket == toEndpoint.isPocket && fromEndpoint.id == toEndpoint.id ->
                            errorMsg = "Sumber dan tujuan dana tidak boleh sama."
                        parsedAmount <= 0L -> errorMsg = "Nominal harus lebih dari Rp 0."
                        parsedAmount > fromEndpoint.balance -> errorMsg = "Saldo ${fromEndpoint.label} tidak mencukupi."
                        else -> {
                            errorMsg = null
                            onConfirmTransfer(
                                fromEndpoint.isPocket,
                                fromEndpoint.id,
                                toEndpoint.isPocket,
                                toEndpoint.id,
                                parsedAmount,
                                notes,
                            )
                        }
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
                    .height(52.dp)
                    .testTag("confirm_transfer_button"),
            ) {
                Text("Konfirmasi Pemindahan Dana")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
