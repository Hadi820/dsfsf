package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderAdditionalFee
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioPocket
import com.example.data.model.StudioPromo
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.data.model.generateOrderNumber
import com.example.data.model.todayFormattedDate
import java.util.UUID
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoPhotoPickerField
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.theme.CardPlatinumBottom
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftMutedColor

@Composable
fun OrderFormScreen(
    initialOrder: StudioOrder? = null,
    preselectedPackage: StudioPackage? = null,
    preselectedClient: StudioClient? = null,
    clients: List<StudioClient>,
    packages: List<StudioPackage>,
    promos: List<StudioPromo>,
    cards: List<StudioAccountCard> = emptyList(),
    pockets: List<StudioPocket> = emptyList(),
    isSaving: Boolean,
    onSave: (StudioOrder, syncCardId: String, syncPocketId: String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialOrder != null && initialOrder.id.isNotBlank()

    var orderNumber by remember(initialOrder) {
        mutableStateOf(initialOrder?.orderNumber?.ifBlank { generateOrderNumber() } ?: generateOrderNumber())
    }
    var orderDate by remember(initialOrder) {
        mutableStateOf(initialOrder?.orderDate?.ifBlank { todayFormattedDate() } ?: todayFormattedDate())
    }
    var status by remember(initialOrder) {
        mutableStateOf(initialOrder?.status?.ifBlank { "Menunggu" } ?: "Menunggu")
    }
    var subtotalText by remember(initialOrder, preselectedPackage) {
        val startAmount = initialOrder?.subtotal ?: preselectedPackage?.price ?: 0L
        mutableStateOf(startAmount.toString())
    }
    var itemsText by remember(initialOrder, preselectedPackage) {
        val startItems = when {
            initialOrder != null && initialOrder.items.isNotEmpty() -> initialOrder.items.joinToString("\n")
            preselectedPackage != null -> "${preselectedPackage.name.uppercase()} · ${preselectedPackage.duration}"
            else -> ""
        }
        mutableStateOf(startItems)
    }
    var dpProofUri by remember(initialOrder) { mutableStateOf(initialOrder?.dpProofUri ?: "") }

    // Client & Event fields
    var selectedClientId by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.clientId ?: preselectedClient?.id ?: "")
    }
    var brideName by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.brideName ?: preselectedClient?.name ?: "")
    }
    var brideType by remember(initialOrder, preselectedClient) {
        mutableStateOf(
            initialOrder?.brideType?.ifBlank { "Langsung" }
                ?: preselectedClient?.role?.ifBlank { "Langsung" }
                ?: "Langsung"
        )
    }
    var phone by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.phone ?: preselectedClient?.phone ?: "")
    }
    var email by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.email ?: preselectedClient?.email ?: "")
    }
    var instagram by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.instagram ?: preselectedClient?.instagram ?: "")
    }
    var eventName by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.eventName ?: preselectedClient?.primaryEventName ?: "")
    }
    var eventType by remember(initialOrder, preselectedClient) {
        mutableStateOf(
            initialOrder?.eventType?.ifBlank { "Wedding" }
                ?: preselectedClient?.eventType?.ifBlank { "Wedding" }
                ?: "Wedding"
        )
    }
    var eventDate by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.eventDate ?: preselectedClient?.eventDate ?: "")
    }
    var city by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.city ?: preselectedClient?.city ?: "")
    }
    var venueAddress by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.venueAddress ?: preselectedClient?.venueAddress ?: "")
    }
    var homeAddress by remember(initialOrder, preselectedClient) {
        mutableStateOf(initialOrder?.homeAddress ?: preselectedClient?.homeAddress ?: "")
    }

    // Additional Fees / Extra Package fields
    var additionalFeesList by remember(initialOrder) {
        mutableStateOf(initialOrder?.additionalFees ?: emptyList())
    }
    var manualFeeName by remember(initialOrder) { mutableStateOf("") }
    var manualFeeAmountText by remember(initialOrder) { mutableStateOf("0") }
    var manualFeeSourceType by remember(initialOrder) { mutableStateOf("Manual") }

    // Promo & Settlement fields
    var promoCode by remember(initialOrder) { mutableStateOf(initialOrder?.promoCode ?: "") }
    var promoDiscountText by remember(initialOrder) {
        mutableStateOf((initialOrder?.promoDiscount ?: 0L).toString())
    }
    var settlementReceivedText by remember(initialOrder) {
        mutableStateOf((initialOrder?.settlementReceived ?: 0L).toString())
    }
    var settlementDate by remember(initialOrder) { mutableStateOf(initialOrder?.settlementDate ?: "") }
    var settlementProofUri by remember(initialOrder) { mutableStateOf(initialOrder?.settlementProofUri ?: "") }
    var syncPaymentToFinance by remember { mutableStateOf(true) }
    var selectedCardId by remember(cards) { mutableStateOf(cards.firstOrNull()?.id.orEmpty()) }
    var selectedPocketId by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }

    val subtotal = subtotalText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val manualFeeAmount = manualFeeAmountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val effectiveAdditionalFees = remember(additionalFeesList, manualFeeName, manualFeeAmount, manualFeeSourceType) {
        if (manualFeeName.isNotBlank() || manualFeeAmount > 0L) {
            additionalFeesList + OrderAdditionalFee(
                id = "fee_${UUID.randomUUID().toString().take(8)}",
                name = manualFeeName.trim().ifBlank { "Biaya Tambahan Manual" },
                amount = manualFeeAmount,
                sourceType = manualFeeSourceType,
            )
        } else {
            additionalFeesList
        }
    }
    val additionalFeeTotal = effectiveAdditionalFees.sumOf { it.amount.coerceAtLeast(0L) }
    val promoDiscount = promoDiscountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val settlementReceived = settlementReceivedText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val totalAfterPromo = (subtotal + additionalFeeTotal - promoDiscount).coerceAtLeast(0L)
    val dp50 = totalAfterPromo / 2L
    val remaining = (totalAfterPromo - settlementReceived).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
        ) {
            NeoSubScreenTopBar(
                title = if (isEditing) "Edit Pesanan" else "Pesanan Baru",
                subtitle = orderNumber,
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // --- SECTION 1: DATA PESANAN ---
                NeoSectionHeader(title = "Data pesanan")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Order ID row
                        Column {
                            Text(
                                text = "ID pesanan",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text(
                                            text = orderNumber,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Nomor pesanan dibuat otomatis.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (!isEditing) {
                                        IconButton(onClick = { orderNumber = generateOrderNumber() }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Buat nomor baru",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        NeoDateField(
                            label = "Tanggal pesan",
                            value = orderDate,
                            onValueChange = { orderDate = it },
                            testTag = "order_date_input",
                        )

                        NeoDropdownField(
                            label = "Status",
                            selectedValue = status,
                            options = StudioCatalogConstants.orderStatuses,
                            onSelected = { status = it },
                            testTag = "order_status_dropdown",
                        )

                        NeoFormTextField(
                            label = "Subtotal sebelum promo (Rp)",
                            value = subtotalText,
                            onValueChange = { subtotalText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            helperText = "Kode promo pada bagian berikut akan mengurangi subtotal ini.",
                            keyboardType = KeyboardType.Number,
                            testTag = "order_subtotal_input",
                        )

                        if (packages.isNotEmpty()) {
                            val expandedChoices = remember(packages) {
                                packages.flatMap { pkg ->
                                    if (pkg.priceOptions.isEmpty()) {
                                        listOf(
                                            Triple(
                                                "${pkg.category} · ${pkg.name} (${formatIdr(pkg.price)})",
                                                "${pkg.name.uppercase()} · ${pkg.duration}",
                                                pkg.price,
                                            )
                                        )
                                    } else {
                                        pkg.priceOptions.map { opt ->
                                            val dur = opt.duration.ifBlank { pkg.duration }
                                            Triple(
                                                "${pkg.category} · ${pkg.name} — ${opt.label} (${formatIdr(opt.price)})",
                                                "${pkg.name.uppercase()} (${opt.label}) · $dur",
                                                opt.price,
                                            )
                                        }
                                    }
                                }
                            }
                            val pkgOptions = listOf("Pilih paket untuk ditambahkan") + expandedChoices.map { it.first }
                            NeoDropdownField(
                                label = "Tambah dari katalog paket (opsional)",
                                selectedValue = "Pilih paket untuk ditambahkan",
                                options = pkgOptions,
                                onSelected = { chosen ->
                                    val idx = pkgOptions.indexOf(chosen) - 1
                                    if (idx in expandedChoices.indices) {
                                        val (_, line, chosenPrice) = expandedChoices[idx]
                                        itemsText = if (itemsText.isBlank()) line else "$itemsText\n$line"
                                        subtotalText = (subtotal + chosenPrice).toString()
                                    }
                                },
                                helperText = "Memilih paket atau variasi harga otomatis menambahkan item dan menjumlahkan subtotal.",
                                testTag = "order_add_package_dropdown",
                            )
                        }

                        NeoFormTextField(
                            label = "Item (satu per baris)",
                            value = itemsText,
                            onValueChange = { itemsText = it },
                            placeholder = "PRE-WEDDING PHOTO · HALF DAY\nWEDDING STANDARD · Half day",
                            singleLine = false,
                            minLines = 3,
                            testTag = "order_items_input",
                        )

                        NeoPhotoPickerField(
                            label = "Bukti transfer DP",
                            uriString = dpProofUri,
                            emptyText = "Belum ada bukti transfer DP yang diunggah.",
                            onUriSelected = { dpProofUri = it },
                            testTag = "order_dp_proof_picker",
                        )
                    }
                }

                // --- SECTION 1B: TAMBAH BIAYA TAMBAHAN / PACKAGE ---
                NeoSectionHeader(
                    title = "Tambah Biaya Tambahan / Package",
                    trailingText = formatIdr(additionalFeeTotal),
                )
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (packages.isNotEmpty()) {
                            val extraPkgChoices = remember(packages) {
                                packages.flatMap { pkg ->
                                    if (pkg.priceOptions.isEmpty()) {
                                        listOf(
                                            Triple(
                                                "${pkg.category} · ${pkg.name} (${formatIdr(pkg.price)})",
                                                pkg.name,
                                                pkg.price,
                                            )
                                        )
                                    } else {
                                        pkg.priceOptions.map { opt ->
                                            Triple(
                                                "${pkg.category} · ${pkg.name} — ${opt.label} (${formatIdr(opt.price)})",
                                                "${pkg.name} (${opt.label})",
                                                opt.price,
                                            )
                                        }
                                    }
                                }
                            }
                            val extraPkgOptions = listOf("Pilih Package Tambahan...") + extraPkgChoices.map { it.first }
                            NeoDropdownField(
                                label = "Pilih Package Tambahan",
                                selectedValue = "Pilih Package Tambahan...",
                                options = extraPkgOptions,
                                onSelected = { chosen ->
                                    val idx = extraPkgOptions.indexOf(chosen) - 1
                                    if (idx in extraPkgChoices.indices) {
                                        val (_, feeName, feePrice) = extraPkgChoices[idx]
                                        additionalFeesList = additionalFeesList + OrderAdditionalFee(
                                            id = "fee_${UUID.randomUUID().toString().take(8)}",
                                            name = feeName,
                                            amount = feePrice,
                                            sourceType = "Package",
                                        )
                                    }
                                },
                                helperText = "Memilih package tambahan langsung menambahkan biaya tambahan (dapat diatur ke Rp 0).",
                                testTag = "order_extra_package_dropdown",
                            )
                        }

                        val templateOptions = listOf("Pilih dari Template Biaya Tambahan...") +
                            StudioCatalogConstants.additionalFeeTemplates.map {
                                "${it.name} (${formatIdr(it.defaultAmount)})"
                            }
                        NeoDropdownField(
                            label = "Pilih dari Template Biaya Tambahan...",
                            selectedValue = "Pilih dari Template Biaya Tambahan...",
                            options = templateOptions,
                            onSelected = { chosen ->
                                val idx = templateOptions.indexOf(chosen) - 1
                                if (idx in StudioCatalogConstants.additionalFeeTemplates.indices) {
                                    val tpl = StudioCatalogConstants.additionalFeeTemplates[idx]
                                    manualFeeName = tpl.name
                                    manualFeeAmountText = tpl.defaultAmount.toString()
                                    manualFeeSourceType = "Template"
                                }
                            },
                            testTag = "order_fee_template_dropdown",
                        )

                        NeoFormTextField(
                            label = "Nama Biaya Tambahan Manual",
                            value = manualFeeName,
                            onValueChange = {
                                manualFeeName = it
                                if (manualFeeSourceType != "Template") manualFeeSourceType = "Manual"
                            },
                            placeholder = "Contoh: Overtime Kru 1 Jam / Drone Aerial / Bonus",
                            testTag = "order_manual_fee_name_input",
                        )

                        NeoFormTextField(
                            label = "Jumlah Biaya (Rp)",
                            value = manualFeeAmountText,
                            onValueChange = { next ->
                                val digits = next.filter { it.isDigit() }
                                manualFeeAmountText = digits.ifEmpty { "0" }
                            },
                            placeholder = "0",
                            helperText = if (manualFeeAmount > 0L) {
                                "${formatIdr(manualFeeAmount)} · Bisa diisi 0 untuk bonus/gratis."
                            } else {
                                "Rp 0 · Nominal biaya tambahan bisa di-set 0."
                            },
                            keyboardType = KeyboardType.Number,
                            testTag = "order_manual_fee_amount_input",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = { manualFeeAmountText = "0" },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("order_fee_set_zero_button"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Set Rp 0",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val finalName = manualFeeName.trim().ifBlank { "Biaya Tambahan Manual" }
                                    additionalFeesList = additionalFeesList + OrderAdditionalFee(
                                        id = "fee_${UUID.randomUUID().toString().take(8)}",
                                        name = finalName,
                                        amount = manualFeeAmount,
                                        sourceType = manualFeeSourceType,
                                    )
                                    manualFeeName = ""
                                    manualFeeAmountText = "0"
                                    manualFeeSourceType = "Manual"
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("order_add_manual_fee_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Tambah ke Daftar Biaya",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                            }
                        }

                        if (additionalFeesList.isNotEmpty()) {
                            HorizontalDivider(color = neoDividerColor())
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Daftar Biaya Tambahan (${additionalFeesList.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                TextButton(
                                    onClick = {
                                        additionalFeesList = additionalFeesList.map { it.copy(amount = 0L) }
                                    },
                                    modifier = Modifier.testTag("order_all_fees_set_zero_button"),
                                ) {
                                    Text("Set Semua Rp 0")
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                additionalFeesList.forEachIndexed { idx, fee ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = fee.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "${fee.sourceType} · ${formatIdr(fee.amount)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            if (fee.amount > 0L) {
                                                TextButton(
                                                    onClick = {
                                                        additionalFeesList = additionalFeesList.mapIndexed { i, item ->
                                                            if (i == idx) item.copy(amount = 0L) else item
                                                        }
                                                    },
                                                ) {
                                                    Text("Set 0")
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    additionalFeesList = additionalFeesList.filterIndexed { i, _ -> i != idx }
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Hapus biaya tambahan",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SECTION 2: DATA PENGANTIN & ACARA ---
                NeoSectionHeader(title = "Data Pengantin & Acara")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val clientOptions = listOf("Isi manual / klien baru") +
                            clients.map { "${it.name} (${it.phone})" }
                        val selectedClientLabel = clients.firstOrNull { it.id == selectedClientId }
                            ?.let { "${it.name} (${it.phone})" }
                            ?: "Isi manual / klien baru"

                        NeoDropdownField(
                            label = "Pilih klien (opsional)",
                            selectedValue = selectedClientLabel,
                            options = clientOptions,
                            onSelected = { chosen ->
                                val idx = clientOptions.indexOf(chosen) - 1
                                if (idx in clients.indices) {
                                    val c = clients[idx]
                                    selectedClientId = c.id
                                    brideName = c.name
                                    if (c.role.isNotBlank()) brideType = c.role
                                    phone = c.phone
                                    email = c.email
                                    instagram = c.instagram
                                    if (c.primaryEventName.isNotBlank()) eventName = c.primaryEventName
                                    if (c.eventType.isNotBlank()) eventType = c.eventType
                                    eventDate = c.eventDate
                                    city = c.city
                                    venueAddress = c.venueAddress
                                    homeAddress = c.homeAddress
                                } else {
                                    selectedClientId = ""
                                }
                            },
                            helperText = "Memilih klien mengisi nama, telepon, email, dan alamat otomatis.",
                            testTag = "order_select_client_dropdown",
                        )

                        NeoFormTextField(
                            label = "Nama Pengantin *",
                            value = brideName,
                            onValueChange = { brideName = it },
                            placeholder = "Masukkan Nama Pengantin",
                            testTag = "order_bride_name_input",
                        )

                        NeoDropdownField(
                            label = "Jenis Pengantin",
                            selectedValue = brideType,
                            options = StudioCatalogConstants.brideTypes,
                            onSelected = { brideType = it },
                            testTag = "order_bride_type_dropdown",
                        )

                        NeoFormTextField(
                            label = "Nomor Telepon (WhatsApp) *",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "08123456789",
                            keyboardType = KeyboardType.Phone,
                            testTag = "order_phone_input",
                        )

                        NeoFormTextField(
                            label = "Email (Opsional)",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "email@example.com",
                            keyboardType = KeyboardType.Email,
                            testTag = "order_email_input",
                        )

                        NeoFormTextField(
                            label = "Instagram (Opsional)",
                            value = instagram,
                            onValueChange = { instagram = it },
                            placeholder = "@username",
                            testTag = "order_instagram_input",
                        )

                        NeoFormTextField(
                            label = "Nama Acara Pernikahan *",
                            value = eventName,
                            onValueChange = { eventName = it },
                            placeholder = "Masukkan nama Acara Pernikahan",
                            testTag = "order_event_name_input",
                        )

                        NeoDropdownField(
                            label = "Jenis Acara Pernikahan",
                            selectedValue = eventType,
                            options = StudioCatalogConstants.eventTypes,
                            onSelected = { eventType = it },
                            testTag = "order_event_type_dropdown",
                        )

                        NeoDateField(
                            label = "Tanggal Acara (Opsional)",
                            value = eventDate,
                            onValueChange = { eventDate = it },
                            helperText = "Kosongkan jika tanggal acara belum ditentukan.",
                            allowClear = true,
                            testTag = "order_event_date_input",
                        )

                        NeoFormTextField(
                            label = "Lokasi (Kota) *",
                            value = city,
                            onValueChange = { city = it },
                            placeholder = "Contoh: Jakarta",
                            testTag = "order_city_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Lengkap / Gedung *",
                            value = venueAddress,
                            onValueChange = { venueAddress = it },
                            placeholder = "Contoh: Gedung Mulia, Jl. Gatot Subroto No. 1",
                            singleLine = false,
                            minLines = 2,
                            testTag = "order_venue_address_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Rumah Pengantin (Untuk Pengiriman Cetakan) *",
                            value = homeAddress,
                            onValueChange = { homeAddress = it },
                            placeholder = "Contoh: Jl. Mawar No. 5, RT 03/RW 02, Jakarta Pusat 10310",
                            singleLine = false,
                            minLines = 2,
                            testTag = "order_home_address_input",
                        )
                    }
                }

                // --- SECTION 3: KODE PROMO & PELUNASAN ---
                NeoSectionHeader(title = "Kode promo & pelunasan")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val activePromos = promos.filter { it.active }
                        val promoOptions = listOf("Tanpa promo") +
                            activePromos.map { "${it.code} (-${formatIdr(it.discountAmount)})" }
                        val currentPromoLabel = activePromos.firstOrNull { it.code == promoCode }
                            ?.let { "${it.code} (-${formatIdr(it.discountAmount)})" }
                            ?: if (promoCode.isBlank()) "Tanpa promo" else promoCode

                        NeoDropdownField(
                            label = "Kode promo (opsional)",
                            selectedValue = currentPromoLabel,
                            options = promoOptions,
                            onSelected = { chosen ->
                                val idx = promoOptions.indexOf(chosen) - 1
                                if (idx in activePromos.indices) {
                                    val p = activePromos[idx]
                                    promoCode = p.code
                                    promoDiscountText = p.discountAmount.toString()
                                } else {
                                    promoCode = ""
                                    promoDiscountText = "0"
                                }
                            },
                            helperText = "Diambil dari halaman Promo. Potongan terisi otomatis dan masih bisa disesuaikan.",
                            testTag = "order_promo_dropdown",
                        )

                        NeoFormTextField(
                            label = "Potongan promo (Rp)",
                            value = promoDiscountText,
                            onValueChange = { promoDiscountText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            keyboardType = KeyboardType.Number,
                            testTag = "order_promo_discount_input",
                        )

                        NeoFormTextField(
                            label = "Pelunasan diterima (Rp)",
                            value = settlementReceivedText,
                            onValueChange = { settlementReceivedText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            keyboardType = KeyboardType.Number,
                            testTag = "order_settlement_received_input",
                        )

                        NeoDateField(
                            label = "Tanggal pelunasan",
                            value = settlementDate,
                            onValueChange = { settlementDate = it },
                            allowClear = true,
                            testTag = "order_settlement_date_input",
                        )

                        NeoPhotoPickerField(
                            label = "Bukti transfer pelunasan",
                            uriString = settlementProofUri,
                            emptyText = "Belum ada bukti pelunasan yang diunggah.",
                            onUriSelected = { settlementProofUri = it },
                            testTag = "order_settlement_proof_picker",
                        )

                        val previousSettlement = initialOrder?.settlementReceived ?: 0L
                        if (settlementReceived > previousSettlement && (cards.isNotEmpty() || pockets.isNotEmpty())) {
                            Surface(
                                onClick = { syncPaymentToFinance = !syncPaymentToFinance },
                                shape = RoundedCornerShape(14.dp),
                                color = neoSoftMutedColor(),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = syncPaymentToFinance,
                                        onCheckedChange = { syncPaymentToFinance = it },
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sinkronkan pembayaran ini ke Keuangan & Saldo Kartu",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            if (syncPaymentToFinance) {
                                if (cards.isNotEmpty()) {
                                    val cardOptions = cards.map { "${it.bankName} (${it.category} · ${formatRp(it.balance)})" }
                                    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
                                    val selectedCardLabel = selectedCard?.let {
                                        "${it.bankName} (${it.category} · ${formatRp(it.balance)})"
                                    } ?: cardOptions.first()

                                    NeoDropdownField(
                                        label = "Masuk ke Kartu (Bank / Tunai)",
                                        selectedValue = selectedCardLabel,
                                        options = cardOptions,
                                        onSelected = { chosen ->
                                            val idx = cardOptions.indexOf(chosen)
                                            if (idx in cards.indices) selectedCardId = cards[idx].id
                                        },
                                        testTag = "order_payment_card_dropdown",
                                    )
                                }
                                if (pockets.isNotEmpty()) {
                                    val pocketOptions = listOf("Langsung ke Kartu (Tanpa Kantong)") +
                                        pockets.map { "${it.name} (${formatRp(it.balance)})" }
                                    val selectedPocket = pockets.firstOrNull { it.id == selectedPocketId }
                                    val selectedPocketLabel = selectedPocket?.let {
                                        "${it.name} (${formatRp(it.balance)})"
                                    } ?: "Langsung ke Kartu (Tanpa Kantong)"

                                    NeoDropdownField(
                                        label = "Kantong Tujuan (Opsional)",
                                        selectedValue = selectedPocketLabel,
                                        options = pocketOptions,
                                        onSelected = { chosen ->
                                            val idx = pocketOptions.indexOf(chosen) - 1
                                            if (idx in pockets.indices) {
                                                selectedPocketId = pockets[idx].id
                                                if (pockets[idx].linkedCardId.isNotBlank()) {
                                                    selectedCardId = pockets[idx].linkedCardId
                                                }
                                            } else {
                                                selectedPocketId = ""
                                            }
                                        },
                                        testTag = "order_payment_pocket_dropdown",
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Calculation Summary Card (Vibrant Royal Indigo Gradient Card)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NeoIndigo, CardPlatinumBottom),
                                ),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Ringkasan Pembayaran",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            SummaryRow(
                                label = "Subtotal paket",
                                value = formatIdr(subtotal),
                                labelColor = Color.White.copy(alpha = 0.80f),
                                valueColor = Color.White,
                            )
                            SummaryRow(
                                label = "Biaya tambahan / package",
                                value = formatIdr(additionalFeeTotal),
                                labelColor = Color.White.copy(alpha = 0.80f),
                                valueColor = Color.White,
                            )
                            if (promoDiscount > 0L) {
                                SummaryRow(
                                    label = "Potongan promo",
                                    value = "-${formatIdr(promoDiscount)}",
                                    labelColor = Color.White.copy(alpha = 0.80f),
                                    valueColor = Color(0xFF6EE7B7),
                                )
                            }
                            SummaryRow(
                                label = "Total setelah promo",
                                value = formatIdr(totalAfterPromo),
                                labelColor = Color.White,
                                valueColor = Color.White,
                                bold = true,
                            )
                            HorizontalDivider(color = Color.White.copy(alpha = 0.24f))
                            SummaryRow(
                                label = "DP 50%",
                                value = formatIdr(dp50),
                                labelColor = Color.White.copy(alpha = 0.80f),
                                valueColor = Color.White,
                            )
                            SummaryRow(
                                label = "Sisa pelunasan",
                                value = formatIdr(remaining),
                                labelColor = Color.White,
                                valueColor = if (remaining == 0L && totalAfterPromo > 0L) Color(0xFF6EE7B7) else Color(0xFFFDE68A),
                                bold = true,
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                Button(
                    onClick = {
                        validationError = when {
                            brideName.isBlank() -> "Nama Pengantin * wajib diisi."
                            phone.isBlank() -> "Nomor Telepon (WhatsApp) * wajib diisi."
                            eventName.isBlank() -> "Nama Acara Pernikahan * wajib diisi."
                            city.isBlank() -> "Lokasi (Kota) * wajib diisi."
                            venueAddress.isBlank() -> "Alamat Lengkap / Gedung * wajib diisi."
                            homeAddress.isBlank() -> "Alamat Rumah Pengantin * wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            val parsedItems = itemsText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            val order = StudioOrder(
                                id = initialOrder?.id ?: "",
                                orderNumber = orderNumber,
                                orderDate = orderDate.ifBlank { todayFormattedDate() },
                                status = status,
                                subtotal = subtotal,
                                items = parsedItems,
                                additionalFees = effectiveAdditionalFees,
                                dpProofUri = dpProofUri,
                                clientId = selectedClientId,
                                brideName = brideName,
                                brideType = brideType,
                                phone = phone,
                                email = email,
                                instagram = instagram,
                                eventName = eventName,
                                eventType = eventType,
                                eventDate = eventDate,
                                city = city,
                                venueAddress = venueAddress,
                                homeAddress = homeAddress,
                                promoCode = promoCode,
                                promoDiscount = promoDiscount,
                                settlementReceived = settlementReceived,
                                settlementDate = settlementDate,
                                settlementProofUri = settlementProofUri,
                                assignedTeamIds = initialOrder?.assignedTeamIds ?: emptyList(),
                                createdAt = initialOrder?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = initialOrder?.updatedAt ?: System.currentTimeMillis(),
                            )
                            onSave(
                                order,
                                if (syncPaymentToFinance) selectedCardId else "",
                                if (syncPaymentToFinance) selectedPocketId else "",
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
                        .height(54.dp)
                        .testTag("save_order_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Pesanan" else "Simpan Pesanan",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color = Color.White.copy(alpha = 0.80f),
    bold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
        )
        Text(
            text = value,
            style = if (bold) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.titleSmall
            },
            color = valueColor,
        )
    }
}
