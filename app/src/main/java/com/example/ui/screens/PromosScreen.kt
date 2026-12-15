package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudioPromo
import com.example.data.model.formatIdr
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoShowcaseCard
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.StatusPillChip
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalAppDarkTheme
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.viewmodel.UiState

@Composable
fun PromosScreen(
    promosState: UiState<List<StudioPromo>>,
    amountsHidden: Boolean,
    onBack: () -> Unit,
    onAddPromoClick: () -> Unit,
    onEditPromo: (StudioPromo) -> Unit,
    onTogglePromoActive: (StudioPromo, Boolean) -> Unit,
    onDeletePromo: (StudioPromo) -> Unit,
    onQuickNewOrder: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val promos = (promosState as? UiState.Success)?.data.orEmpty()
    val isDark = LocalAppDarkTheme.current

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
                title = "Promo & Diskon",
                subtitle = "${promos.count { it.active }} kode aktif",
                onBack = onBack,
                trailingActionIcon = Icons.Rounded.Add,
                trailingActionContentDescription = "Tambah promo",
                onTrailingAction = onAddPromoClick,
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {

                when (promosState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            NeoGroupedCard {
                                Text(
                                    text = promosState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        item {
                            NeoSectionHeader(
                                title = "Daftar Kode Promo",
                                trailingText = "${promos.size} kode",
                            )
                        }

                        if (promos.isEmpty()) {
                            item {
                                NeoEmptyStateCard(
                                    icon = Icons.Outlined.LocalOffer,
                                    title = "Belum ada kode promo",
                                    message = "Buat kode promo agar otomatis muncul di form Kode promo & pelunasan pesanan.",
                                    actionLabel = "Tambah Promo Baru",
                                    onAction = onAddPromoClick,
                                    testTag = "empty_add_promo_button",
                                )
                            }
                        } else {
                            items(promos, key = { it.id }) { promo ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("promo_card_${promo.code}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                color = neoSoftMutedColor(),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Text(
                                                    text = promo.code,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = JetBrainsMono,
                                                        fontWeight = FontWeight.SemiBold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                )
                                            }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusPillChip(status = if (promo.active) "Aktif" else "Nonaktif")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = promo.active,
                                            onCheckedChange = { onTogglePromoActive(promo, it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = NeoEmerald,
                                            ),
                                        )
                                    }
                                }

                                Text(
                                    text = promo.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )

                                if (promo.description.isNotBlank()) {
                                    Text(
                                        text = promo.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (amountsHidden) "Potongan: •••••" else "Potongan: ${formatIdr(promo.discountAmount)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NeoEmerald,
                                    )

                                    Row {
                                        IconButton(onClick = { onEditPromo(promo) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Edit promo",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { onDeletePromo(promo) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Hapus promo",
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    NeoFullWidthSoftButton(
                        text = "Tambah Promo Baru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddPromoClick,
                        testTag = "add_promo_button",
                    )
                }

                        item {
                            NeoShowcaseCard(
                                title = "Terapkan Promo Otomatis",
                                subtitle = "Semua promo aktif muncul otomatis pada form Kode promo & pelunasan pesanan.",
                                buttonLabel = "Buat Pesanan",
                                onAction = onQuickNewOrder,
                                imageResId = R.drawable.img_pkg_photobooth,
                                imageContentDescription = "Ilustrasi photobooth studio",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoFormScreen(
    initialPromo: StudioPromo? = null,
    isSaving: Boolean,
    onSave: (StudioPromo) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialPromo != null && initialPromo.id.isNotBlank()

    var code by remember(initialPromo) { mutableStateOf(initialPromo?.code ?: "") }
    var title by remember(initialPromo) { mutableStateOf(initialPromo?.title ?: "") }
    var discountText by remember(initialPromo) {
        mutableStateOf((initialPromo?.discountAmount ?: 0L).toString())
    }
    var description by remember(initialPromo) { mutableStateOf(initialPromo?.description ?: "") }
    var active by remember(initialPromo) { mutableStateOf(initialPromo?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                title = if (isEditing) "Edit Promo" else "Tambah Promo Baru",
                subtitle = "Halaman Promo",
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Kode promo *",
                            value = code,
                            onValueChange = { code = it.uppercase().replace(" ", "") },
                            placeholder = "Contoh: EARLYBIRD500",
                            testTag = "promo_code_input",
                        )

                        NeoFormTextField(
                            label = "Judul promo *",
                            value = title,
                            onValueChange = { title = it },
                            placeholder = "Contoh: Diskon Booking Awal",
                            testTag = "promo_title_input",
                        )

                        NeoFormTextField(
                            label = "Potongan promo (Rp)",
                            value = discountText,
                            onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                            placeholder = "500000",
                            keyboardType = KeyboardType.Number,
                            testTag = "promo_discount_input",
                        )

                        NeoFormTextField(
                            label = "Deskripsi",
                            value = description,
                            onValueChange = { description = it },
                            placeholder = "Syarat & ketentuan singkat promo",
                            singleLine = false,
                            minLines = 2,
                            testTag = "promo_description_input",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Status Promo Aktif",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Promo aktif muncul di form Pesanan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = active,
                                onCheckedChange = { active = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = NeoEmerald,
                                ),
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
                            code.isBlank() -> "Kode promo wajib diisi."
                            title.isBlank() -> "Judul promo wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            onSave(
                                StudioPromo(
                                    id = initialPromo?.id ?: "",
                                    code = code,
                                    title = title,
                                    discountAmount = discountText.toLongOrNull() ?: 0L,
                                    active = active,
                                    description = description,
                                    createdAt = initialPromo?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialPromo?.updatedAt ?: System.currentTimeMillis(),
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
                        .height(54.dp)
                        .testTag("save_promo_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Promo" else "Simpan Promo",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }
    }
}
