package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioChatTemplate
import com.example.data.model.StudioLead
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.StudioPromo
import com.example.data.model.buildPublicInquiryLink
import com.example.data.model.buildPublicPackagesLink
import com.example.data.model.formatRp
import com.example.data.model.normalizeWhatsappNumber
import com.example.data.model.renderChatTemplate
import com.example.ui.components.NeoDropdownField
import com.example.ui.components.NeoEmptyStateCard
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoFullWidthSoftButton
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoSectionHeader
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoSoftButtonColor
import com.example.ui.theme.neoSoftMutedColor
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareTemplatesScreen(
    templatesState: UiState<List<StudioChatTemplate>>,
    profile: StudioProfile,
    packages: List<StudioPackage>,
    leads: List<StudioLead>,
    promos: List<StudioPromo>,
    initialPackageId: String? = null,
    initialLeadId: String? = null,
    isSaving: Boolean,
    onSaveTemplate: (StudioChatTemplate, onDone: () -> Unit) -> Unit,
    onDeleteTemplate: (StudioChatTemplate) -> Unit,
    onOpenPublicPackages: () -> Unit,
    onOpenPublicInquiry: () -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val templates = (templatesState as? UiState.Success)?.data.orEmpty()
    val activePromos = remember(promos) { promos.filter { it.active } }

    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedPackageId by remember(initialPackageId) { mutableStateOf(initialPackageId.orEmpty()) }
    var selectedLeadId by remember(initialLeadId) { mutableStateOf(initialLeadId.orEmpty()) }
    var selectedPromoId by remember(activePromos) { mutableStateOf(activePromos.firstOrNull()?.id.orEmpty()) }

    var editingTemplate by remember { mutableStateOf<StudioChatTemplate?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var templateToDelete by remember { mutableStateOf<StudioChatTemplate?>(null) }
    var showPersonalization by remember(initialPackageId, initialLeadId) {
        mutableStateOf(initialPackageId != null || initialLeadId != null)
    }

    val selectedPackage = remember(packages, selectedPackageId) {
        packages.firstOrNull { it.id == selectedPackageId }
    }
    val selectedLead = remember(leads, selectedLeadId) {
        leads.firstOrNull { it.id == selectedLeadId }
    }
    val selectedPromo = remember(promos, selectedPromoId) {
        promos.firstOrNull { it.id == selectedPromoId }
    }

    val publicPackagesUrl = remember(profile, selectedPackage) {
        buildPublicPackagesLink(profile, selectedPackage)
    }
    val publicInquiryUrl = remember(profile) {
        buildPublicInquiryLink(profile)
    }
    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()

    val filteredTemplates = remember(templates, selectedCategory) {
        if (selectedCategory == "Semua") templates
        else templates.filter { it.category.equals(selectedCategory, ignoreCase = true) }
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
                title = "Chat Template & Link Publik",
                subtitle = brandTitle,
                onBack = onBack,
                trailingActionIcon = Icons.Rounded.Add,
                trailingActionContentDescription = "Tambah template chat",
                onTrailingAction = {
                    editingTemplate = null
                    showEditorSheet = true
                },
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Compact Public Links Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CompactPublicLinkPill(
                            label = if (selectedPackage != null) "Link Paket" else "Katalog Paket",
                            onCopy = {
                                clipboard.setText(AnnotatedString(publicPackagesUrl))
                                onFeedback("Link katalog paket disalin.")
                            },
                            onPreview = onOpenPublicPackages,
                            testTag = "share_templates_copy_pkg_link",
                            modifier = Modifier.weight(1f),
                        )
                        CompactPublicLinkPill(
                            label = "Form Inquiry",
                            onCopy = {
                                clipboard.setText(AnnotatedString(publicInquiryUrl))
                                onFeedback("Link form inquiry disalin.")
                            },
                            onPreview = onOpenPublicInquiry,
                            testTag = "share_templates_copy_inquiry_link",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Collapsible Personalization Bar
                item {
                    val summaryText = listOfNotNull(
                        selectedLead?.name ?: "Klien: Umum",
                        selectedPackage?.name ?: "Semua Paket",
                        selectedPromo?.code,
                    ).joinToString(" · ")

                    NeoGroupedCard {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showPersonalization = !showPersonalization }
                                    .defaultMinSize(minHeight = 40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = null,
                                        tint = NeoViolet,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Personalisasi Chat",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                        Text(
                                            text = summaryText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showPersonalization) {
                                        Icons.Outlined.KeyboardArrowUp
                                    } else {
                                        Icons.Outlined.KeyboardArrowDown
                                    },
                                    contentDescription = "Buka personalisasi",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AnimatedVisibility(visible = showPersonalization) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    val leadOptions = listOf("Umum (Sapaan: Kak)") + leads.map { "${it.name} (${it.phone})" }
                                    val selectedLeadLabel = selectedLead?.let { "${it.name} (${it.phone})" } ?: "Umum (Sapaan: Kak)"
                                    NeoDropdownField(
                                        label = "Target Prospek / Klien",
                                        selectedValue = selectedLeadLabel,
                                        options = leadOptions,
                                        onSelected = { chosen ->
                                            val idx = leadOptions.indexOf(chosen) - 1
                                            selectedLeadId = if (idx in leads.indices) leads[idx].id else ""
                                        },
                                        testTag = "share_template_lead_dropdown",
                                    )

                                    val pkgOptions = listOf("Semua Katalog Paket") + packages.map { "${it.name} (${formatRp(it.effectiveStartingPrice())})" }
                                    val selectedPkgLabel = selectedPackage?.let {
                                        "${it.name} (${formatRp(it.effectiveStartingPrice())})"
                                    } ?: "Semua Katalog Paket"
                                    NeoDropdownField(
                                        label = "Paket yang Dibagikan",
                                        selectedValue = selectedPkgLabel,
                                        options = pkgOptions,
                                        onSelected = { chosen ->
                                            val idx = pkgOptions.indexOf(chosen) - 1
                                            selectedPackageId = if (idx in packages.indices) packages[idx].id else ""
                                        },
                                        testTag = "share_template_package_dropdown",
                                    )

                                    if (promos.isNotEmpty()) {
                                        val promoOptions = listOf("Default (EARLYBIRD)") + promos.map { "${it.code} (-${formatRp(it.discountAmount)})" }
                                        val selectedPromoLabel = selectedPromo?.let {
                                            "${it.code} (-${formatRp(it.discountAmount)})"
                                        } ?: "Default (EARLYBIRD)"
                                        NeoDropdownField(
                                            label = "Promo",
                                            selectedValue = selectedPromoLabel,
                                            options = promoOptions,
                                            onSelected = { chosen ->
                                                val idx = promoOptions.indexOf(chosen) - 1
                                                selectedPromoId = if (idx in promos.indices) promos[idx].id else ""
                                            },
                                            testTag = "share_template_promo_dropdown",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Filter
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StudioCatalogConstants.chatTemplateCategories.forEach { cat ->
                            NeoFilterChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                testTag = "chat_template_cat_${cat.lowercase().replace(" ", "_")}",
                            )
                        }
                    }
                }

                item {
                    NeoSectionHeader(
                        title = "Daftar Chat Template",
                        trailingText = "${filteredTemplates.size} template",
                    )
                }

                when (templatesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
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
                                    text = templatesState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (filteredTemplates.isEmpty()) {
                            item {
                                NeoEmptyStateCard(
                                    icon = Icons.AutoMirrored.Rounded.Chat,
                                    title = "Belum ada template di kategori ini",
                                    message = "Tambahkan template chat custom untuk share link paket publik ke calon klien.",
                                    actionLabel = "Buat Template Chat",
                                    onAction = {
                                        editingTemplate = null
                                        showEditorSheet = true
                                    },
                                    testTag = "empty_add_chat_template_button",
                                )
                            }
                        } else {
                            items(filteredTemplates, key = { it.id }) { tpl ->
                                val renderedMessage = remember(tpl, profile, selectedPackage, selectedLead, selectedPromo) {
                                    renderChatTemplate(
                                        template = tpl,
                                        profile = profile,
                                        selectedPackage = selectedPackage,
                                        selectedLead = selectedLead,
                                        selectedPromo = selectedPromo,
                                    )
                                }

                                ChatTemplateCard(
                                    template = tpl,
                                    renderedPreview = renderedMessage,
                                    targetLead = selectedLead,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(renderedMessage))
                                        onFeedback("Template \"${tpl.title}\" disalin!")
                                    },
                                    onSendWhatsapp = {
                                        val waPhone = selectedLead?.phone?.let { normalizeWhatsappNumber(it) }.orEmpty()
                                        if (waPhone.isNotBlank()) {
                                            val url = "https://wa.me/$waPhone?text=${Uri.encode(renderedMessage)}"
                                            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            runCatching { context.startActivity(waIntent) }
                                                .onFailure {
                                                    val fallback = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, renderedMessage)
                                                    }
                                                    context.startActivity(Intent.createChooser(fallback, "Kirim Chat Template"))
                                                }
                                        } else {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, renderedMessage)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Kirim Chat Template"))
                                        }
                                    },
                                    onEdit = {
                                        editingTemplate = tpl
                                        showEditorSheet = true
                                    },
                                    onDelete = { templateToDelete = tpl },
                                )
                            }
                        }

                        item {
                            NeoFullWidthSoftButton(
                                text = "Buat Chat Template Baru",
                                icon = Icons.Rounded.Add,
                                onClick = {
                                    editingTemplate = null
                                    showEditorSheet = true
                                },
                                testTag = "add_chat_template_button",
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        var title by remember(editingTemplate) { mutableStateOf(editingTemplate?.title ?: "") }
        var category by remember(editingTemplate) {
            mutableStateOf(editingTemplate?.category?.ifBlank { "Katalog Paket" } ?: "Katalog Paket")
        }
        var body by remember(editingTemplate) {
            mutableStateOf(
                editingTemplate?.body ?: """Halo Kak {nama_klien}! 👋
Berikut link katalog paket *{brand}*:
🔗 {link_paket}

Isi form inquiry kami di sini ya untuk cek jadwal:
📝 {link_form}"""
            )
        }
        val editableCategories = StudioCatalogConstants.chatTemplateCategories.filter { it != "Semua" }
        val variableChips = listOf(
            "{nama_klien}",
            "{brand}",
            "{nama_paket}",
            "{harga_paket}",
            "{link_paket}",
            "{link_form}",
            "{kode_promo}",
        )

        ModalBottomSheet(
            onDismissRequest = { showEditorSheet = false },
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
                    text = if (editingTemplate == null) "Buat Chat Template Baru" else "Edit Chat Template",
                    style = MaterialTheme.typography.headlineSmall,
                )

                NeoFormTextField(
                    label = "Judul Template *",
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "Contoh: Follow-Up Paket Intimate",
                    testTag = "template_title_input",
                )

                NeoDropdownField(
                    label = "Kategori Template",
                    selectedValue = category,
                    options = editableCategories,
                    onSelected = { category = it },
                    testTag = "template_category_dropdown",
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sisipkan Variabel Otomatis (Ketuk untuk tambah)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        variableChips.forEach { token ->
                            Surface(
                                onClick = { body = if (body.isBlank()) token else "$body $token" },
                                shape = CircleShape,
                                color = NeoVioletBg,
                                modifier = Modifier.defaultMinSize(minHeight = 34.dp),
                            ) {
                                Text(
                                    text = token,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = NeoViolet,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                NeoFormTextField(
                    label = "Isi Pesan Template *",
                    value = body,
                    onValueChange = { body = it },
                    placeholder = "Tulis template pesan WhatsApp...",
                    singleLine = false,
                    minLines = 6,
                    testTag = "template_body_input",
                )

                Button(
                    onClick = {
                        onSaveTemplate(
                            StudioChatTemplate(
                                id = editingTemplate?.id ?: "",
                                title = title,
                                category = category,
                                body = body,
                                includePackageLink = body.contains("{link_paket}"),
                                includeInquiryLink = body.contains("{link_form}"),
                                createdAt = editingTemplate?.createdAt ?: System.currentTimeMillis(),
                            )
                        ) {
                            showEditorSheet = false
                        }
                    },
                    enabled = !isSaving && title.isNotBlank() && body.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_chat_template_button"),
                ) {
                    Text(if (editingTemplate == null) "Simpan Template" else "Simpan Perubahan")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (templateToDelete != null) {
        val target = templateToDelete!!
        AlertDialog(
            onDismissRequest = { templateToDelete = null },
            title = { Text("Hapus Chat Template?") },
            text = { Text("Template \"${target.title}\" akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        templateToDelete = null
                        onDeleteTemplate(target)
                    },
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { templateToDelete = null }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun CompactPublicLinkPill(
    label: String,
    onCopy: () -> Unit,
    onPreview: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = neoControlBorder(),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onCopy,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(testTag),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Salin $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(
                onClick = onPreview,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "Buka $label",
                    tint = NeoViolet,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatTemplateCard(
    template: StudioChatTemplate,
    renderedPreview: String,
    targetLead: StudioLead?,
    onCopy: () -> Unit,
    onSendWhatsapp: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    NeoGroupedCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = NeoVioletBg,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = template.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeoViolet,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit template",
                            tint = NeoViolet,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus template",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = neoSoftMutedColor(),
                border = neoControlBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = renderedPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("copy_chat_template_${template.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Chat", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = onSendWhatsapp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeoEmerald,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1.1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("send_chat_template_${template.id}"),
                ) {
                    Icon(
                        imageVector = if (targetLead != null) Icons.AutoMirrored.Rounded.Send else Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (targetLead != null) "Kirim ke WA" else "Bagikan Chat",
                        maxLines = 1,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}
