package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.data.model.formatIdr
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoListRowItem
import com.example.ui.components.NeoQuickAction
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoShowcaseCard
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.NeoThreeActionRow
import com.example.ui.components.NeoTopGreetingHeader
import com.example.ui.theme.NeoBlue
import com.example.ui.theme.NeoRed
import com.example.ui.theme.NeoViolet
import com.example.ui.viewmodel.UiState

@Composable
fun ClientsListScreen(
    clientsState: UiState<List<StudioClient>>,
    orders: List<StudioOrder>,
    amountsHidden: Boolean,
    onToggleAmountsHidden: () -> Unit,
    onProfileClick: () -> Unit,
    onAddClientClick: () -> Unit,
    onOpenClientDetail: (StudioClient) -> Unit,
    onQuickNewOrder: () -> Unit,
) {
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredClients = remember(clients, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) clients
        else clients.filter {
            it.name.lowercase().contains(q) ||
                it.phone.lowercase().contains(q) ||
                it.city.lowercase().contains(q) ||
                it.primaryEventName.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            NeoTopGreetingHeader(
                badgeText = "${clients.size} Klien",
                greetingTitle = "Daftar Klien",
                amountsHidden = amountsHidden,
                onToggleAmountsHidden = onToggleAmountsHidden,
                onProfileClick = onProfileClick,
                onSearchClick = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                isSearchActive = showSearchBar,
            )
        }

        item {
            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari nama pengantin, WhatsApp, kota...",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clients_search_input"),
                )
            }
        }

        when (clientsState) {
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
                            text = clientsState.message,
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
                        title = "Profil & Kontak Klien",
                        trailingText = "${filteredClients.size} tersimpan",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (filteredClients.isEmpty()) {
                        NeoEmptyStateCard(
                            icon = Icons.Outlined.People,
                            title = if (clients.isEmpty()) "Belum ada data klien" else "Klien tidak ditemukan",
                            message = if (clients.isEmpty()) {
                                "Simpan profil kontak dan alamat utama klien agar mudah terhubung dengan banyak pesanan."
                            } else {
                                "Coba kata kunci lain atau tampilkan semua klien."
                            },
                            actionLabel = if (clients.isEmpty()) "Tambah Klien Baru" else "Tampilkan Semua Klien",
                            onAction = {
                                if (clients.isEmpty()) onAddClientClick() else searchQuery = ""
                            },
                            testTag = "empty_add_client_button",
                        )
                    } else {
                        NeoGroupedCard {
                            filteredClients.forEachIndexed { idx, client ->
                                val linkedCount = orders.count { it.clientId == client.id }
                                NeoListRowItem(
                                    icon = Icons.Rounded.Person,
                                    iconTint = Color.White,
                                    iconBg = NeoViolet,
                                    title = client.name,
                                    subtitle = listOf(client.phone, client.city.ifBlank { client.eventType })
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    trailingAmount = if (linkedCount > 0) "$linkedCount pesanan" else client.eventType,
                                    onClick = { onOpenClientDetail(client) },
                                    testTag = "client_row_${idx}",
                                )
                                if (idx < filteredClients.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    NeoFullWidthSoftButton(
                        text = "Tambah Klien Baru",
                        icon = Icons.Rounded.Add,
                        onClick = onAddClientClick,
                        testTag = "add_client_button",
                    )
                }

                item {
                    NeoShowcaseCard(
                        title = "Otomatis Isi Data Pengantin",
                        subtitle = "Pilih profil klien saat membuat pesanan agar kontak, venue, dan alamat kirim terisi instan.",
                        buttonLabel = "Buat Pesanan",
                        onAction = onQuickNewOrder,
                        imageResId = R.drawable.img_pkg_wedding,
                        imageContentDescription = "Ilustrasi acara pernikahan",
                    )
                }
            }
        }
    }
}

@Composable
fun ClientDetailScreen(
    client: StudioClient,
    linkedOrders: List<StudioOrder>,
    onBack: () -> Unit,
    onCreateOrderForClient: (StudioClient) -> Unit,
    onEditClient: (StudioClient) -> Unit,
    onDeleteClient: (StudioClient) -> Unit,
    onOpenOrder: (StudioOrder) -> Unit,
) {
    BackHandler(onBack = onBack)
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                title = client.name,
                subtitle = client.role.ifBlank { client.eventType },
                onBack = onBack,
                trailingActionIcon = Icons.Outlined.Edit,
                trailingActionContentDescription = "Edit klien",
                onTrailingAction = { onEditClient(client) },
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
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = client.primaryEventName.ifBlank { client.name },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = listOf(client.phone, client.email, client.instagram)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        NeoThreeActionRow(
                            actions = listOf(
                                NeoQuickAction(
                                    label = "Buat Pesanan",
                                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    isPrimaryDark = true,
                                    testTag = "client_create_order_action",
                                    onClick = { onCreateOrderForClient(client) },
                                ),
                                NeoQuickAction(
                                    label = "Edit Profil",
                                    icon = Icons.Outlined.Edit,
                                    accentColor = NeoViolet,
                                    testTag = "client_edit_action",
                                    onClick = { onEditClient(client) },
                                ),
                                NeoQuickAction(
                                    label = "Hapus",
                                    icon = Icons.Outlined.DeleteOutline,
                                    accentColor = NeoRed,
                                    testTag = "client_delete_action",
                                    onClick = { showDeleteDialog = true },
                                ),
                            ),
                        )
                    }
                }

                NeoSectionHeader(title = "Detail Alamat & Acara")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ClientInfoPair("Jenis Pengantin / Peran", client.role)
                        ClientInfoPair("Jenis & Tanggal Acara", "${client.eventType} · ${client.eventDate.ifBlank { "-" }}")
                        ClientInfoPair("Kota / Wilayah", client.city)
                        ClientInfoPair("Alamat Venue / Lokasi Acara", client.venueAddress)
                        ClientInfoPair("Alamat Rumah (Pengiriman Album/Cetak)", client.homeAddress)
                        ClientInfoPair("Catatan Klien", client.notes)
                    }
                }

                NeoSectionHeader(
                    title = "Pesanan Terhubung",
                    trailingText = "${linkedOrders.size} pesanan",
                )
                if (linkedOrders.isEmpty()) {
                    NeoGroupedCard {
                        Text(
                            text = "Belum ada pesanan yang terhubung ke klien ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    NeoGroupedCard {
                        linkedOrders.forEachIndexed { idx, order ->
                            NeoListRowItem(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                iconTint = Color.White,
                                iconBg = NeoBlue,
                                title = order.eventName,
                                subtitle = "${order.orderNumber} · ${order.orderDate}",
                                trailingAmount = formatIdr(order.totalAfterPromo),
                                statusBadge = order.status,
                                onClick = { onOpenOrder(order) },
                                testTag = "client_linked_order_${order.orderNumber}",
                            )
                            if (idx < linkedOrders.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Klien?") },
            text = { Text("Profil ${client.name} akan dihapus dari daftar klien.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClient(client)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
fun ClientFormScreen(
    initialClient: StudioClient? = null,
    isSaving: Boolean,
    onSave: (StudioClient) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val isEditing = initialClient != null && initialClient.id.isNotBlank()

    var name by remember(initialClient) { mutableStateOf(initialClient?.name ?: "") }
    var phone by remember(initialClient) { mutableStateOf(initialClient?.phone ?: "") }
    var email by remember(initialClient) { mutableStateOf(initialClient?.email ?: "") }
    var instagram by remember(initialClient) { mutableStateOf(initialClient?.instagram ?: "") }
    var role by remember(initialClient) { mutableStateOf(initialClient?.role ?: "") }
    var primaryEventName by remember(initialClient) { mutableStateOf(initialClient?.primaryEventName ?: "") }
    var eventType by remember(initialClient) { mutableStateOf(initialClient?.eventType?.ifBlank { "Wedding" } ?: "Wedding") }
    var eventDate by remember(initialClient) { mutableStateOf(initialClient?.eventDate ?: "") }
    var city by remember(initialClient) { mutableStateOf(initialClient?.city ?: "") }
    var venueAddress by remember(initialClient) { mutableStateOf(initialClient?.venueAddress ?: "") }
    var homeAddress by remember(initialClient) { mutableStateOf(initialClient?.homeAddress ?: "") }
    var notes by remember(initialClient) { mutableStateOf(initialClient?.notes ?: "") }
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
                title = if (isEditing) "Edit Klien" else "Tambah Klien Baru",
                subtitle = "Profil & Kontak Klien",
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
                Text(
                    text = "Simpan profil kontak dan alamat utama klien agar mudah terhubung dengan banyak pesanan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                NeoSectionHeader(title = "Profil & Kontak Klien")
                NeoGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoFormTextField(
                            label = "Nama Klien / Pengantin *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Masukkan nama klien / pengantin",
                            testTag = "client_name_input",
                        )

                        NeoFormTextField(
                            label = "WhatsApp / Telepon *",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "08123456789",
                            keyboardType = KeyboardType.Phone,
                            testTag = "client_phone_input",
                        )

                        NeoFormTextField(
                            label = "Email",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "email@example.com",
                            keyboardType = KeyboardType.Email,
                            testTag = "client_email_input",
                        )

                        NeoFormTextField(
                            label = "Instagram",
                            value = instagram,
                            onValueChange = { instagram = it },
                            placeholder = "@username",
                            testTag = "client_instagram_input",
                        )

                        NeoFormTextField(
                            label = "Jenis Pengantin / Peran",
                            value = role,
                            onValueChange = { role = it },
                            placeholder = "Contoh: Pengantin Wanita / Keluarga",
                            testTag = "client_role_input",
                        )

                        NeoFormTextField(
                            label = "Nama Acara Utama",
                            value = primaryEventName,
                            onValueChange = { primaryEventName = it },
                            placeholder = "Contoh: Akad & Resepsi Aisyah & Dimas",
                            testTag = "client_event_name_input",
                        )

                        NeoDropdownField(
                            label = "Jenis Acara",
                            selectedValue = eventType,
                            options = StudioCatalogConstants.eventTypes,
                            onSelected = { eventType = it },
                            testTag = "client_event_type_dropdown",
                        )

                        NeoDateField(
                            label = "Tanggal Acara",
                            value = eventDate,
                            onValueChange = { eventDate = it },
                            allowClear = true,
                            testTag = "client_event_date_input",
                        )

                        NeoFormTextField(
                            label = "Kota / Wilayah",
                            value = city,
                            onValueChange = { city = it },
                            placeholder = "Contoh: Jakarta",
                            testTag = "client_city_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Venue / Lokasi Acara",
                            value = venueAddress,
                            onValueChange = { venueAddress = it },
                            placeholder = "Gedung / lokasi acara",
                            singleLine = false,
                            minLines = 2,
                            testTag = "client_venue_input",
                        )

                        NeoFormTextField(
                            label = "Alamat Rumah (Pengiriman Album/Cetak)",
                            value = homeAddress,
                            onValueChange = { homeAddress = it },
                            placeholder = "Alamat pengiriman album dan cetakan",
                            singleLine = false,
                            minLines = 2,
                            testTag = "client_home_input",
                        )

                        NeoFormTextField(
                            label = "Catatan Klien",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Catatan preferensi konsep, warna, atau jadwal",
                            singleLine = false,
                            minLines = 3,
                            testTag = "client_notes_input",
                        )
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
                            name.isBlank() -> "Nama Klien / Pengantin wajib diisi."
                            phone.isBlank() -> "WhatsApp / Telepon wajib diisi."
                            else -> null
                        }
                        if (validationError == null) {
                            onSave(
                                StudioClient(
                                    id = initialClient?.id ?: "",
                                    name = name,
                                    phone = phone,
                                    email = email,
                                    instagram = instagram,
                                    role = role,
                                    primaryEventName = primaryEventName,
                                    eventType = eventType,
                                    eventDate = eventDate,
                                    city = city,
                                    venueAddress = venueAddress,
                                    homeAddress = homeAddress,
                                    notes = notes,
                                    createdAt = initialClient?.createdAt ?: System.currentTimeMillis(),
                                    updatedAt = initialClient?.updatedAt ?: System.currentTimeMillis(),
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
                        .testTag("save_client_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan Klien" else "Simpan Klien Baru",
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
private fun ClientInfoPair(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
