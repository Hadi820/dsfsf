package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioLead
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.StudioPromo
import com.example.data.model.buildPublicInquiryLink
import com.example.data.model.buildPublicPackagesLink
import com.example.data.model.formatIdr
import com.example.data.model.formatRp
import com.example.ui.components.NeoFilterChip
import com.example.ui.components.NeoGroupedCard
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.PackageCoverImage
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NeoEmerald
import com.example.ui.theme.NeoEmeraldBg
import com.example.ui.theme.NeoViolet
import com.example.ui.theme.NeoVioletBg
import com.example.ui.theme.neoCardBorder
import com.example.ui.theme.neoCardShadow
import com.example.ui.theme.neoControlBorder
import com.example.ui.theme.neoSoftMutedColor
import com.example.util.PublicFormHtmlGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PublicInquiryFormScreen(
    profile: StudioProfile,
    packages: List<StudioPackage>,
    initialDraft: StudioLead? = null,
    isSaving: Boolean,
    onSubmitInquiry: (StudioLead, onDone: (StudioLead) -> Unit) -> Unit,
    onViewLeads: () -> Unit,
    onOpenPublicPackages: () -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()
    val publicUrl = remember(profile) { buildPublicInquiryLink(profile) }

    var isClientOnlyMode by remember { mutableStateOf(false) }
    var submittedLead by remember { mutableStateOf<StudioLead?>(null) }

    var name by remember(initialDraft) { mutableStateOf(initialDraft?.name ?: "") }
    var phone by remember(initialDraft) {
        val raw = initialDraft?.phone.orEmpty()
        val displayPhone = when {
            raw.startsWith("+62") -> raw.removePrefix("+62").trim()
            raw.startsWith("62") && raw.length > 4 -> raw.removePrefix("62").trim()
            raw.startsWith("0") -> raw.removePrefix("0").trim()
            else -> raw
        }
        mutableStateOf(displayPhone)
    }
    var eventType by remember(initialDraft) { mutableStateOf(initialDraft?.eventType?.ifBlank { "Wedding" } ?: "Wedding") }
    var source by remember(initialDraft) { mutableStateOf(initialDraft?.source?.ifBlank { "Website" } ?: "Website") }
    var location by remember(initialDraft) { mutableStateOf(initialDraft?.city ?: "") }
    var eventDate by remember(initialDraft) { mutableStateOf(initialDraft?.estimatedDate ?: "") }
    var notes by remember(initialDraft) { mutableStateOf(initialDraft?.notes ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val saveHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html"),
    ) { targetUri: Uri? ->
        if (targetUri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    runCatching {
                        val html = PublicFormHtmlGenerator.buildInquiryHtml(profile, packages)
                        context.contentResolver.openOutputStream(targetUri)?.use { out ->
                            out.write(html.toByteArray(Charsets.UTF_8))
                            out.flush()
                        } ?: error("Tidak dapat menyimpan file HTML.")
                    }
                }
                res.onSuccess {
                    onFeedback("File Form HTML berhasil disimpan.")
                }.onFailure { err ->
                    onFeedback(err.localizedMessage ?: "Gagal menyimpan file HTML.")
                }
            }
        }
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
                title = if (isClientOnlyMode) "INQUIRY" else "Form Publik",
                subtitle = brandTitle,
                onBack = onBack,
                secondaryActionIcon = if (isClientOnlyMode) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                secondaryActionContentDescription = if (isClientOnlyMode) "Mode Admin" else "Mode Klien",
                onSecondaryAction = { isClientOnlyMode = !isClientOnlyMode },
                trailingActionIcon = if (isClientOnlyMode) null else Icons.Outlined.Share,
                trailingActionContentDescription = "Bagikan link form publik",
                onTrailingAction = if (isClientOnlyMode) null else {
                    {
                        val shareText = "Halo Kak! Silakan isi form inquiry $brandTitle:\n$publicUrl"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Bagikan Link Form Inquiry"))
                    }
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Sleek 1-line Admin Link Strip (hidden in Client Mode)
                if (!isClientOnlyMode) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = neoControlBorder(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = NeoViolet,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = publicUrl.removePrefix("https://"),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(publicUrl))
                                    onFeedback("Link form publik disalin.")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("public_form_copy_link"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin link",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val slug = profile.publicFormSlug.ifBlank { "venapictures" }
                                    saveHtmlLauncher.launch("inquiry-$slug.html")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("public_form_export_html"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = "Ekspor HTML",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }

                if (submittedLead != null) {
                    val saved = submittedLead!!
                    NeoGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(NeoEmeraldBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = NeoEmerald,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Text(
                                text = "Inquiry Terkirim",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "${saved.name} · ${saved.eventType}${if (saved.estimatedDate.isNotBlank()) " · ${saved.estimatedDate}" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    submittedLead = null
                                    name = ""
                                    phone = ""
                                    location = ""
                                    eventDate = ""
                                    notes = ""
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("public_form_submit_another"),
                            ) {
                                Text("Isi Inquiry Baru")
                            }

                            if (!isClientOnlyMode) {
                                TextButton(
                                    onClick = onViewLeads,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .testTag("public_form_view_leads"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.OpenInBrowser,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lihat di Daftar Leads")
                                }
                            }
                        }
                    }
                } else {
                    InquiryFormFieldsCard(
                        brandName = brandTitle,
                        name = name,
                        onNameChange = { name = it },
                        phone = phone,
                        onPhoneChange = { phone = it },
                        eventType = eventType,
                        onEventTypeChange = { eventType = it },
                        source = source,
                        onSourceChange = { source = it },
                        location = location,
                        onLocationChange = { location = it },
                        eventDate = eventDate,
                        onEventDateChange = { eventDate = it },
                        notes = notes,
                        onNotesChange = { notes = it },
                    )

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
                                name.isBlank() -> "Nama wajib diisi."
                                phone.isBlank() -> "Nomor WhatsApp wajib diisi."
                                else -> null
                            }
                            if (validationError == null) {
                                val cleanDigits = phone.filter { it.isDigit() }
                                val formattedPhone = when {
                                    cleanDigits.startsWith("0") -> cleanDigits
                                    cleanDigits.startsWith("62") -> "0${cleanDigits.drop(2)}"
                                    cleanDigits.isNotBlank() -> "0$cleanDigits"
                                    else -> phone.trim()
                                }
                                val newLead = StudioLead(
                                    name = name.trim(),
                                    phone = formattedPhone,
                                    source = source,
                                    stage = "Baru",
                                    eventType = eventType,
                                    estimatedDate = eventDate.trim(),
                                    city = location.trim(),
                                    notes = notes.trim(),
                                )
                                onSubmitInquiry(newLead) { saved ->
                                    submittedLead = saved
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
                            .testTag("submit_public_inquiry_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kirim Inquiry",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    if (!isClientOnlyMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            TextButton(
                                onClick = onOpenPublicPackages,
                                modifier = Modifier.testTag("public_form_open_packages"),
                            ) {
                                Text(
                                    text = "Lihat Katalog Paket Publik",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeoViolet,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun PublicPackagesCatalogScreen(
    profile: StudioProfile,
    packages: List<StudioPackage>,
    promos: List<StudioPromo>,
    onBack: () -> Unit,
    onInquirePackage: (StudioPackage) -> Unit,
    onOpenShareTemplates: (StudioPackage?) -> Unit,
    onFeedback: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val brandTitle = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()
    val publicCatalogUrl = remember(profile) { buildPublicPackagesLink(profile) }
    val activePromos = remember(promos) { promos.filter { it.active } }

    var selectedCategory by remember { mutableStateOf("Semua") }
    val categories = remember(packages) {
        listOf("Semua") + packages.map { it.category.trim() }.filter { it.isNotBlank() }.distinct()
    }
    val filteredPackages = remember(packages, selectedCategory) {
        if (selectedCategory == "Semua") packages
        else packages.filter { it.category.equals(selectedCategory, ignoreCase = true) }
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
                title = "Katalog Paket Publik",
                subtitle = brandTitle,
                onBack = onBack,
                secondaryActionIcon = Icons.AutoMirrored.Rounded.Chat,
                secondaryActionContentDescription = "Chat Template Share",
                onSecondaryAction = { onOpenShareTemplates(null) },
                trailingActionIcon = Icons.Outlined.Share,
                trailingActionContentDescription = "Bagikan link katalog paket",
                onTrailingAction = {
                    val shareText = "Lihat katalog lengkap paket foto $brandTitle:\n$publicCatalogUrl"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Bagikan Link Katalog Paket"))
                },
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Sleek Link & Promo Strip
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = neoControlBorder(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = null,
                                    tint = NeoViolet,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = publicCatalogUrl.removePrefix("https://"),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(publicCatalogUrl))
                                        onFeedback("Link katalog paket disalin.")
                                    },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Salin link katalog",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            if (activePromos.isNotEmpty()) {
                                val topPromo = activePromos.first()
                                Text(
                                    text = "Promo ${topPromo.code} · Potongan ${formatRp(topPromo.discountAmount)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NeoViolet,
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        categories.forEach { cat ->
                            NeoFilterChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                testTag = "public_catalog_cat_${cat.lowercase().replace(" ", "_")}",
                            )
                        }
                    }
                }

                items(filteredPackages, key = { it.id }) { pkg ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = neoCardBorder(),
                        shadowElevation = neoCardShadow(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(144.dp),
                            ) {
                                PackageCoverImage(
                                    imageUri = pkg.imageUri,
                                    contentDescription = pkg.name,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xFF1E293B).copy(alpha = 0.45f)),
                                            )
                                        ),
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pkg.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                        Text(
                                            text = pkg.name,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                        )
                                    }
                                    Text(
                                        text = formatIdr(pkg.effectiveStartingPrice()),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (pkg.description.isNotBlank()) {
                                    Text(
                                        text = pkg.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                pkg.inclusions.take(4).forEach { inc ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = NeoEmerald,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = inc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenShareTemplates(pkg) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.defaultMinSize(minHeight = 46.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = "Share template chat",
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Chat", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = { onInquirePackage(pkg) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 46.dp),
                                    ) {
                                        Text(
                                            text = "Isi Inquiry",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
