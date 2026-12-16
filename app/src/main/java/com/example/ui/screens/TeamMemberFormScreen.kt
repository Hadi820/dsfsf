package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioTeamMember
import com.example.data.model.formatIdr
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.theme.NeoIndigo
import com.example.ui.theme.NeoIndigoBg
import com.example.ui.theme.NeoIndigoBorder
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.neoSoftMutedColor

@Composable
fun TeamMemberFormScreen(
    initialMember: StudioTeamMember?,
    isSaving: Boolean,
    onSave: (StudioTeamMember) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var photoUri by remember(initialMember) { mutableStateOf(initialMember?.photoUri ?: "") }
    var name by remember(initialMember) { mutableStateOf(initialMember?.name ?: "") }
    var role by remember(initialMember) { mutableStateOf(initialMember?.role ?: "") }
    var email by remember(initialMember) { mutableStateOf(initialMember?.email ?: "") }
    var phone by remember(initialMember) { mutableStateOf(initialMember?.phone ?: "") }
    var defaultFeeText by remember(initialMember) {
        mutableStateOf(
            if ((initialMember?.defaultFee ?: 0L) > 0L) initialMember!!.defaultFee.toString() else "0",
        )
    }
    var bankAccount by remember(initialMember) { mutableStateOf(initialMember?.bankAccount ?: "") }
    var category by remember(initialMember) {
        mutableStateOf(initialMember?.category?.ifBlank { "Tim Internal" } ?: "Tim Internal")
    }
    var notes by remember(initialMember) { mutableStateOf(initialMember?.notes ?: "") }

    val parsedFee = defaultFeeText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val isValid = name.isNotBlank() && role.isNotBlank() && phone.isNotBlank()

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
                title = if (initialMember == null) "Tambah Tim / Vendor" else "Edit Tim / Vendor",
                subtitle = "Informasi Tim / Vendor",
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = neoSoftMutedColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Informasi Tim / Vendor",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Tambahkan data lengkap Tim / Vendor yang akan bekerja sama dengan Anda. Data ini akan digunakan untuk manajemen Acara Pernikahan dan pembayaran.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Section 1: Data Pribadi
                NeoSectionHeader(title = "Data Pribadi")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        TeamProfilePhotoPickerField(
                            uriString = photoUri,
                            onUriSelected = { photoUri = it },
                            testTag = "team_photo_picker",
                        )

                        NeoFormTextField(
                            label = "Nama Karyawan / Tim / Vendor *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Nama lengkap karyawan, anggota tim, atau vendor",
                            testTag = "team_name_input",
                        )

                        NeoFormTextField(
                            label = "Role/Posisi *",
                            value = role,
                            onValueChange = { role = it },
                            placeholder = "Contoh: Make-Up Artist, Dekorator, Musisi",
                            testTag = "team_role_input",
                        )
                    }
                }

                // Section 2: Kontak
                NeoSectionHeader(title = "Kontak")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Email (Opsional)",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "Email untuk komunikasi dan akses portal",
                            keyboardType = KeyboardType.Email,
                            testTag = "team_email_input",
                        )

                        NeoFormTextField(
                            label = "Nomor Telepon *",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "Nomor WhatsApp/telepon aktif",
                            keyboardType = KeyboardType.Phone,
                            testTag = "team_phone_input",
                        )
                    }
                }

                // Section 3: Informasi Pembayaran
                NeoSectionHeader(title = "Informasi Pembayaran")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Pembayaran Standar (IDR) (Opsional)",
                            value = defaultFeeText,
                            onValueChange = { next ->
                                val digits = next.filter { it.isDigit() }
                                defaultFeeText = digits.ifEmpty { "0" }
                            },
                            placeholder = "0",
                            helperText = if (parsedFee > 0L) {
                                "${formatIdr(parsedFee)} · Nominal default honor per acara dan dapat disesuaikan pada tab Pembayaran."
                            } else {
                                "Nominal default honor per acara dan dapat disesuaikan pada tab Pembayaran."
                            },
                            keyboardType = KeyboardType.Number,
                            testTag = "team_default_fee_input",
                        )

                        NeoFormTextField(
                            label = "Nomor Rekening",
                            value = bankAccount,
                            onValueChange = { bankAccount = it },
                            placeholder = "Untuk transfer pembayaran (opsional)",
                            helperText = "Untuk transfer pembayaran (opsional)",
                            testTag = "team_bank_account_input",
                        )
                    }
                }

                // Section 4: Kategori
                NeoSectionHeader(title = "Kategori")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoDropdownField(
                            label = "Pilih Kategori",
                            selectedValue = category,
                            options = StudioCatalogConstants.teamCategories,
                            onSelected = { category = it },
                            helperText = "Karyawan dan Tim Internal masuk ke pembayaran honor. Vendor untuk pihak ketiga.",
                            testTag = "team_category_dropdown",
                        )

                        NeoFormTextField(
                            label = "Catatan Kerja Sama (Opsional)",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Contoh: Catatan alat, jam stand-by, atau area layanan",
                            singleLine = false,
                            minLines = 2,
                            testTag = "team_notes_input",
                        )
                    }
                }

                Button(
                    onClick = {
                        onSave(
                            StudioTeamMember(
                                id = initialMember?.id ?: "",
                                photoUri = photoUri.trim(),
                                name = name.trim(),
                                role = role.trim(),
                                email = email.trim(),
                                phone = phone.trim(),
                                defaultFee = parsedFee,
                                bankAccount = bankAccount.trim(),
                                category = category,
                                notes = notes.trim(),
                                active = initialMember?.active ?: true,
                                createdAt = initialMember?.createdAt ?: System.currentTimeMillis(),
                            ),
                        )
                    },
                    enabled = !isSaving && isValid,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_team_member_button"),
                ) {
                    Text(
                        text = if (isSaving) {
                            "Menyimpan..."
                        } else if (initialMember == null) {
                            "Simpan Tim / Vendor"
                        } else {
                            "Simpan Perubahan"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TeamProfilePhotoPickerField(
    uriString: String,
    onUriSelected: (String) -> Unit,
    testTag: String,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            onUriSelected(uri.toString())
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Unggah Foto Profil",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            onClick = {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(16.dp),
            color = neoSoftMutedColor(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag(testTag),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (uriString.isNotBlank()) {
                    AsyncImage(
                        model = uriString,
                        contentDescription = "Foto profil tim atau vendor",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(NeoIndigoBg)
                            .border(1.dp, NeoIndigoBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Belum ada foto profil",
                            tint = NeoIndigo,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = NeoIndigo,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uriString.isBlank()) "Unggah Foto Profil" else "Foto Profil Dipilih",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (uriString.isBlank()) "Tidak ada file yang dipilih" else "Ketuk untuk mengganti foto profil",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "JPG, PNG, atau WebP. Maksimal 5 MB.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (uriString.isNotBlank()) {
                    IconButton(onClick = { onUriSelected("") }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus foto profil",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
