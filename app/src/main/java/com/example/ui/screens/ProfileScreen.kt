package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudioProfile
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoAmber
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoEmeraldBorder
import com.example.ui.theme.NeoEmeraldInk
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.NeoMetallicInkPrimary
import com.example.ui.theme.NeoMetallicInkSecondary
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoDividerColor
import com.example.ui.theme.neoSoftBorderColorFor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.theme.neoSoftTintFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: StudioProfile,
    ordersCount: Int,
    leadsCount: Int,
    clientsCount: Int,
    packagesCount: Int,
    teamCount: Int = 0,
    amountsHidden: Boolean,
    isSaving: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onSaveProfile: (StudioProfile) -> Unit,
    onOpenPromos: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenTeam: () -> Unit = {},
    onOpenPublicForm: () -> Unit = {},
    onOpenShareTemplates: () -> Unit = {},
    onResetMockData: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showEditBankSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val initials = remember(profile.studioName) {
        profile.studioName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "KS" }
    }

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
                title = "Profil Studio",
                subtitle = "Akun & Pengaturan",
                onBack = onBack,
                trailingActionIcon = Icons.Outlined.Edit,
                trailingActionContentDescription = "Edit profil",
                onTrailingAction = { showEditProfileSheet = true },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
            ) {
                // Peeking metallic studio header card (Screenshot 2 pattern)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_metallic),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = profile.studioName.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = NeoMetallicInkPrimary,
                            )
                            Text(
                                text = profile.city.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeoMetallicInkSecondary,
                            )
                        }
                    }
                }

                // Seamless White Identity Sheet
                Surface(
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = neoCardBorder(),
                    shadowElevation = neoCardShadow(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(NeoIndigoBg)
                                    .border(1.dp, NeoIndigoBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeoIndigo,
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.studioName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${profile.ownerName} · ${profile.email}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = NeoEmeraldBg,
                                    border = BorderStroke(1.dp, NeoEmeraldBorder),
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        text = "Mode Data Mock Lokal",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeoEmeraldInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }

                        // 4-Stat Studio Summary Strip
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = neoSoftMutedColor(),
                            border = neoControlBorder(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ProfileStatCell("Pesanan", "$ordersCount", Modifier.weight(1f))
                                ProfileStatCell("Leads", "$leadsCount", Modifier.weight(1f))
                                ProfileStatCell("Klien", "$clientsCount", Modifier.weight(1f))
                                ProfileStatCell("Paket", "$packagesCount", Modifier.weight(1f))
                            }
                        }

                        // 3 Quick Actions
                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Edit Profil",
                                    icon = Icons.Outlined.Edit,
                                    isPrimaryDark = true,
                                    testTag = "profile_edit_action",
                                    onClick = { showEditProfileSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Rekening",
                                    icon = Icons.Outlined.AccountBalance,
                                    accentColor = NeoBlue,
                                    testTag = "profile_bank_action",
                                    onClick = { showEditBankSheet = true },
                                ),
                                NeoQuickAction(
                                    label = "Kelola Promo",
                                    icon = Icons.Outlined.LocalOffer,
                                    accentColor = NeoViolet,
                                    testTag = "profile_promos_action",
                                    onClick = onOpenPromos,
                                ),
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NeoSectionHeader(title = "Informasi Bisnis Studio")
                    NeoGroupedCard {
                        ProfileSettingRow(
                            icon = Icons.Outlined.Business,
                            iconBg = NeoViolet,
                            title = profile.studioName,
                            subtitle = profile.tagline,
                            onClick = { showEditProfileSheet = true },
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.Person,
                            iconBg = NeoBlue,
                            title = "Pemilik / Penanggung Jawab",
                            subtitle = profile.ownerName,
                            onClick = { showEditProfileSheet = true },
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.Phone,
                            iconBg = NeoEmerald,
                            title = "WhatsApp & Instagram",
                            subtitle = "${profile.phone} · ${profile.instagram}",
                            onClick = { showEditProfileSheet = true },
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.LocationOn,
                            iconBg = NeoAmber,
                            title = "Alamat Studio (${profile.city})",
                            subtitle = profile.address,
                            onClick = { showEditProfileSheet = true },
                        )
                    }

                    NeoSectionHeader(title = "Pembayaran & Preferensi")
                    NeoGroupedCard {
                        ProfileSettingRow(
                            icon = Icons.Outlined.AccountBalance,
                            iconBg = NeoBlue,
                            title = "${profile.bankName} · ${profile.bankAccountNumber}",
                            subtitle = "a.n. ${profile.bankAccountHolder} (DP Default ${profile.defaultDpPercent}%)",
                            onClick = { showEditBankSheet = true },
                        )
                        ProfileDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(NeoIndigoBg)
                                    .border(1.dp, NeoIndigoBorder, RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VisibilityOff,
                                    contentDescription = null,
                                    tint = NeoIndigo,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sembunyikan Nominal",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Samarkan nominal uang di seluruh layar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = amountsHidden,
                                onCheckedChange = { onToggleAmountsHidden() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                    }

                    NeoSectionHeader(title = "Manajemen & Data Lokal")
                    NeoGroupedCard {
                        ProfileSettingRow(
                            icon = Icons.Outlined.Link,
                            iconBg = NeoIndigo,
                            title = "Halaman Form Inquiry Publik",
                            subtitle = "Buka & bagikan link form INQUIRY (${profile.publicFormBrand})",
                            onClick = onOpenPublicForm,
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.AutoMirrored.Rounded.Chat,
                            iconBg = NeoViolet,
                            title = "Chat Template & Link Paket Publik",
                            subtitle = "Template WhatsApp siap kirim beserta link katalog paket",
                            onClick = onOpenShareTemplates,
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.Groups,
                            iconBg = NeoBlue,
                            title = "Tim, Freelance & Vendor ($teamCount)",
                            subtitle = "Kelola karyawan, MUA, dekorator, musisi & pembayaran honor",
                            onClick = onOpenTeam,
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            iconBg = NeoEmerald,
                            title = "Keuangan & Arus Kas",
                            subtitle = "Catat pemasukan, pengeluaran, dan riwayat transaksi studio",
                            onClick = onOpenFinance,
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Outlined.LocalOffer,
                            iconBg = NeoViolet,
                            title = "Daftar Kode Promo",
                            subtitle = "Kelola diskon aktif untuk form pesanan",
                            onClick = onOpenPromos,
                        )
                        ProfileDivider()
                        ProfileSettingRow(
                            icon = Icons.Rounded.Refresh,
                            iconBg = NeoAmber,
                            title = "Reset Data Mock Awal",
                            subtitle = "Muat ulang pesanan, leads, klien, paket, transaksi, dan promo contoh",
                            onClick = { showResetDialog = true },
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showEditProfileSheet) {
        var studioName by remember(profile) { mutableStateOf(profile.studioName) }
        var ownerName by remember(profile) { mutableStateOf(profile.ownerName) }
        var tagline by remember(profile) { mutableStateOf(profile.tagline) }
        var publicFormBrand by remember(profile) { mutableStateOf(profile.publicFormBrand) }
        var publicFormSlug by remember(profile) { mutableStateOf(profile.publicFormSlug) }
        var email by remember(profile) { mutableStateOf(profile.email) }
        var phone by remember(profile) { mutableStateOf(profile.phone) }
        var instagram by remember(profile) { mutableStateOf(profile.instagram) }
        var city by remember(profile) { mutableStateOf(profile.city) }
        var address by remember(profile) { mutableStateOf(profile.address) }
        var termsAndConditions by remember(profile) { mutableStateOf(profile.termsAndConditions) }

        ModalBottomSheet(
            onDismissRequest = { showEditProfileSheet = false },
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
                Text("Edit Profil Studio", style = MaterialTheme.typography.headlineSmall)
                NeoFormTextField(
                    label = "Nama Studio *",
                    value = studioName,
                    onValueChange = { studioName = it },
                    testTag = "profile_studio_name_input",
                )
                NeoFormTextField(
                    label = "Nama Pemilik *",
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    testTag = "profile_owner_name_input",
                )
                NeoFormTextField(
                    label = "Tagline Studio",
                    value = tagline,
                    onValueChange = { tagline = it },
                    testTag = "profile_tagline_input",
                )
                NeoFormTextField(
                    label = "Email Bisnis",
                    value = email,
                    onValueChange = { email = it },
                    keyboardType = KeyboardType.Email,
                    testTag = "profile_email_input",
                )
                NeoFormTextField(
                    label = "WhatsApp Bisnis",
                    value = phone,
                    onValueChange = { phone = it },
                    keyboardType = KeyboardType.Phone,
                    testTag = "profile_phone_input",
                )
                NeoFormTextField(
                    label = "Instagram",
                    value = instagram,
                    onValueChange = { instagram = it },
                    testTag = "profile_instagram_input",
                )
                NeoFormTextField(
                    label = "Kota",
                    value = city,
                    onValueChange = { city = it },
                    testTag = "profile_city_input",
                )
                NeoFormTextField(
                    label = "Alamat Studio",
                    value = address,
                    onValueChange = { address = it },
                    singleLine = false,
                    minLines = 2,
                    testTag = "profile_address_input",
                )
                NeoFormTextField(
                    label = "Brand Header Form Publik",
                    value = publicFormBrand,
                    onValueChange = { publicFormBrand = it },
                    placeholder = "VENAPICTURES",
                    testTag = "profile_public_brand_input",
                )
                NeoFormTextField(
                    label = "Slug Link Form & Paket Publik",
                    value = publicFormSlug,
                    onValueChange = { publicFormSlug = it.lowercase().replace(" ", "-") },
                    placeholder = "venapictures",
                    testTag = "profile_public_slug_input",
                )
                NeoFormTextField(
                    label = "Catatan / Syarat Invoice",
                    value = termsAndConditions,
                    onValueChange = { termsAndConditions = it },
                    singleLine = false,
                    minLines = 2,
                    testTag = "profile_terms_input",
                )

                Button(
                    onClick = {
                        onSaveProfile(
                            profile.copy(
                                studioName = studioName,
                                ownerName = ownerName,
                                tagline = tagline,
                                publicFormBrand = publicFormBrand.ifBlank { studioName },
                                publicFormSlug = publicFormSlug.ifBlank { "venapictures" },
                                email = email,
                                phone = phone,
                                instagram = instagram,
                                city = city,
                                address = address,
                                termsAndConditions = termsAndConditions,
                            )
                        )
                        showEditProfileSheet = false
                    },
                    enabled = !isSaving && studioName.isNotBlank() && ownerName.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_button"),
                ) {
                    Text("Simpan Profil")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showEditBankSheet) {
        var bankName by remember(profile) { mutableStateOf(profile.bankName) }
        var bankAccountNumber by remember(profile) { mutableStateOf(profile.bankAccountNumber) }
        var bankAccountHolder by remember(profile) { mutableStateOf(profile.bankAccountHolder) }
        var dpPercentText by remember(profile) { mutableStateOf(profile.defaultDpPercent.toString()) }

        ModalBottomSheet(
            onDismissRequest = { showEditBankSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Pengaturan Rekening & DP", style = MaterialTheme.typography.headlineSmall)
                NeoFormTextField(
                    label = "Nama Bank",
                    value = bankName,
                    onValueChange = { bankName = it },
                    testTag = "profile_bank_name_input",
                )
                NeoFormTextField(
                    label = "Nomor Rekening",
                    value = bankAccountNumber,
                    onValueChange = { bankAccountNumber = it },
                    keyboardType = KeyboardType.Number,
                    testTag = "profile_bank_number_input",
                )
                NeoFormTextField(
                    label = "Nama Pemilik Rekening",
                    value = bankAccountHolder,
                    onValueChange = { bankAccountHolder = it },
                    testTag = "profile_bank_holder_input",
                )
                NeoFormTextField(
                    label = "Persentase DP Default (%)",
                    value = dpPercentText,
                    onValueChange = { dpPercentText = it.filter { ch -> ch.isDigit() } },
                    keyboardType = KeyboardType.Number,
                    testTag = "profile_dp_percent_input",
                )

                Button(
                    onClick = {
                        val dpPct = (dpPercentText.toIntOrNull() ?: 50).coerceIn(10, 100)
                        onSaveProfile(
                            profile.copy(
                                bankName = bankName,
                                bankAccountNumber = bankAccountNumber,
                                bankAccountHolder = bankAccountHolder,
                                defaultDpPercent = dpPct,
                            )
                        )
                        showEditBankSheet = false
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
                        .testTag("save_bank_button"),
                ) {
                    Text("Simpan Pengaturan")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Data Mock?") },
            text = { Text("Semua data pesanan, leads, klien, paket, transaksi, dan promo akan dikembalikan ke contoh awal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetMockData()
                    },
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun ProfileStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProfileSettingRow(
    icon: ImageVector,
    iconBg: Color = NeoViolet,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(neoSoftTintFor(iconBg))
                .border(1.dp, neoSoftBorderColorFor(iconBg), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconBg,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        color = neoDividerColor(),
    )
}
