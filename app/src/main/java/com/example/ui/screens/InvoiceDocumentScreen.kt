package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.InvoiceLineItem
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.buildInvoiceLineItems
import com.example.data.model.buildInvoiceNumber
import com.example.data.model.formatIdr
import com.example.data.model.formatIndonesianDate
import com.example.data.model.todayFormattedDate
import com.example.ui.components.NeoDateField
import com.example.ui.components.NeoFormTextField
import com.example.ui.components.NeoSubScreenTopBar
import com.example.ui.components.StatusDotText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.neoSoftMutedColor
import com.example.util.InvoicePdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PaperAccent = Color(0xFF1E293B)
private val PaperSlate900 = Color(0xFF0F172A)
private val PaperSlate700 = Color(0xFF334155)
private val PaperSlate600 = Color(0xFF475569)
private val PaperSlate500 = Color(0xFF64748B)
private val PaperSlate400 = Color(0xFF94A3B8)
private val PaperSlate300 = Color(0xFFCBD5E1)
private val PaperSlate200 = Color(0xFFE2E8F0)
private val PaperSlate100 = Color(0xFFF1F5F9)
private val PaperSlate50 = Color(0xFFF8FAFC)
private val PaperEmerald = Color(0xFF15803D)
private val PaperEmeraldBg = Color(0xFFF0FDF4)
private val PaperEmeraldBorder = Color(0xFFBBF7D0)
private val PaperAmber = Color(0xFFC2410C)
private val PaperRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDocumentScreen(
    order: StudioOrder,
    profile: StudioProfile,
    packages: List<StudioPackage>,
    onBack: () -> Unit,
    onFeedback: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var invoiceNumber by remember(order.id) { mutableStateOf(buildInvoiceNumber(order)) }
    var issuedDate by remember(order.id) { mutableStateOf(todayFormattedDate()) }
    var termsText by remember(profile.termsAndConditions) { mutableStateOf(profile.termsAndConditions) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val lineItems = remember(order, packages) {
        buildInvoiceLineItems(order, packages)
    }

    val effectiveProfile = remember(profile, termsText) {
        profile.copy(termsAndConditions = termsText)
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { targetUri: Uri? ->
        if (targetUri != null) {
            scope.launch {
                isExporting = true
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val bytes = InvoicePdfGenerator.buildPdfBytes(
                            context = context,
                            order = order,
                            profile = effectiveProfile,
                            packages = packages,
                            invoiceNumber = invoiceNumber,
                            issuedDate = issuedDate,
                        )
                        context.contentResolver.openOutputStream(targetUri)?.use { out ->
                            out.write(bytes)
                            out.flush()
                        } ?: error("Tidak dapat membuka file tujuan.")
                    }
                }
                isExporting = false
                result.onSuccess {
                    val msg = "Dokumen PDF #$invoiceNumber berhasil disimpan."
                    snackbarHostState.showSnackbar(msg)
                    onFeedback(msg)
                }.onFailure { err ->
                    val msg = err.localizedMessage ?: "Gagal menyimpan PDF invoice."
                    snackbarHostState.showSnackbar(msg)
                    onFeedback(msg)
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
                .widthIn(max = 760.dp)
                .fillMaxSize(),
        ) {
            NeoSubScreenTopBar(
                title = "Dokumen Invoice",
                subtitle = "#$invoiceNumber · Siap Cetak A4",
                onBack = onBack,
                secondaryActionIcon = Icons.Outlined.Edit,
                secondaryActionContentDescription = "Sesuaikan nomor & tanggal invoice",
                onSecondaryAction = { showCustomizeSheet = true },
                trailingActionIcon = Icons.Outlined.Print,
                trailingActionContentDescription = "Cetak atau simpan PDF sistem",
                onTrailingAction = {
                    InvoicePdfGenerator.printInvoicePdf(
                        context = context,
                        order = order,
                        profile = effectiveProfile,
                        packages = packages,
                        invoiceNumber = invoiceNumber,
                        issuedDate = issuedDate,
                    )
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Sleek document controls strip above the paper sheet
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(neoSoftMutedColor()),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PictureAsPdf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Pratinjau A4",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    StatusDotText(status = order.status)
                                }
                                Text(
                                    text = "Terbit ${formatIndonesianDate(issuedDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            onClick = { showCustomizeSheet = true },
                            shape = CircleShape,
                            color = neoSoftMutedColor(),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 34.dp)
                                .testTag("invoice_customize_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Ubah Info",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                // Crisp White A4-Styled Invoice Document matching InvoiceDocument_46d44204.tsx
                InvoicePaperDocument(
                    order = order,
                    profile = effectiveProfile,
                    lineItems = lineItems,
                    invoiceNumber = invoiceNumber,
                    issuedDate = issuedDate,
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            SnackbarHost(hostState = snackbarHostState)

            // Sticky PDF Action Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isExporting = true
                                    val result = withContext(Dispatchers.IO) {
                                        runCatching {
                                            InvoicePdfGenerator.createCachedPdfFile(
                                                context = context,
                                                order = order,
                                                profile = effectiveProfile,
                                                packages = packages,
                                                invoiceNumber = invoiceNumber,
                                                issuedDate = issuedDate,
                                            )
                                        }
                                    }
                                    isExporting = false
                                    result.onSuccess { file ->
                                        InvoicePdfGenerator.shareInvoicePdf(
                                            context = context,
                                            file = file,
                                            order = order,
                                            invoiceNumber = invoiceNumber,
                                        )
                                    }.onFailure { err ->
                                        val msg = err.localizedMessage ?: "Gagal menyiapkan PDF untuk dibagikan."
                                        snackbarHostState.showSnackbar(msg)
                                        onFeedback(msg)
                                    }
                                }
                            },
                            enabled = !isExporting,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("invoice_share_pdf_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Bagikan PDF",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }

                        Button(
                            onClick = {
                                val safeName = "Invoice_${invoiceNumber.replace(" ", "_")}.pdf"
                                savePdfLauncher.launch(safeName)
                            },
                            enabled = !isExporting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("invoice_save_pdf_button"),
                        ) {
                            if (isExporting) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isExporting) "Memproses..." else "Simpan PDF",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCustomizeSheet) {
        var draftInvNo by remember(invoiceNumber) { mutableStateOf(invoiceNumber) }
        var draftDate by remember(issuedDate) { mutableStateOf(issuedDate) }
        var draftTerms by remember(termsText) { mutableStateOf(termsText) }

        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Sesuaikan Info Invoice", style = MaterialTheme.typography.headlineSmall)
                NeoFormTextField(
                    label = "Nomor Invoice",
                    value = draftInvNo,
                    onValueChange = { draftInvNo = it },
                    placeholder = "INV-6974366431",
                    testTag = "invoice_number_input",
                )
                NeoDateField(
                    label = "Tanggal Diterbitkan",
                    value = draftDate,
                    onValueChange = { draftDate = it },
                    testTag = "invoice_issued_date_input",
                )
                NeoFormTextField(
                    label = "Catatan / Syarat & Ketentuan",
                    value = draftTerms,
                    onValueChange = { draftTerms = it },
                    singleLine = false,
                    minLines = 2,
                    testTag = "invoice_terms_input",
                )
                Button(
                    onClick = {
                        if (draftInvNo.isNotBlank()) invoiceNumber = draftInvNo.trim()
                        if (draftDate.isNotBlank()) issuedDate = draftDate.trim()
                        termsText = draftTerms.trim()
                        showCustomizeSheet = false
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("invoice_apply_customize_button"),
                ) {
                    Text("Terapkan ke Dokumen")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun InvoicePaperDocument(
    order: StudioOrder,
    profile: StudioProfile,
    lineItems: List<InvoiceLineItem>,
    invoiceNumber: String,
    issuedDate: String,
) {
    val isFullyPaid = order.remainingBalance <= 0L
    val isStatusPaid = order.status.equals("Lunas", ignoreCase = true) ||
        order.status.equals("Selesai", ignoreCase = true) ||
        isFullyPaid
    val initialChar = profile.studioName.trim().firstOrNull()?.uppercase() ?: "K"
    val tabularStyle = TextStyle(fontFeatureSettings = "tnum")

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, PaperSlate200),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invoice_paper_document"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Professional Header Section (matches TSX .invoice-header bg-slate-50 + border-b-4)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperSlate50)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    // Left: Brand Panel (~56% width)
                    Column(
                        modifier = Modifier
                            .weight(1.25f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(PaperAccent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initialChar,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = profile.studioName,
                                    fontSize = 12.5.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PaperSlate900,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (profile.tagline.isNotBlank()) {
                                    Text(
                                        text = profile.tagline,
                                        fontSize = 8.sp,
                                        lineHeight = 10.sp,
                                        color = PaperSlate500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            if (profile.address.isNotBlank()) {
                                Text(
                                    text = profile.address,
                                    fontSize = 8.sp,
                                    lineHeight = 11.sp,
                                    color = PaperSlate500,
                                )
                            }
                            val contactLine = listOf(profile.phone, profile.email)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            if (contactLine.isNotBlank()) {
                                Text(
                                    text = contactLine,
                                    fontSize = 8.sp,
                                    lineHeight = 11.sp,
                                    color = PaperSlate500,
                                )
                            }
                        }
                    }

                    // Right: Meta Panel (INVOICE title, ID pill, Date, Status)
                    Column(
                        modifier = Modifier.weight(0.95f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = "INVOICE",
                            fontSize = 17.5.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            color = PaperAccent,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(PaperSlate200)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "ID: #$invoiceNumber",
                                fontSize = 8.sp,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = PaperSlate700,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("Diterbitkan: ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PaperSlate700)) {
                                    append(formatIndonesianDate(issuedDate))
                                }
                            },
                            fontSize = 8.sp,
                            lineHeight = 11.sp,
                            color = PaperSlate500,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("Status: ")
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isStatusPaid) PaperEmerald else PaperAmber,
                                    ),
                                ) {
                                    append(order.status.uppercase())
                                }
                            },
                            fontSize = 8.sp,
                            lineHeight = 11.sp,
                            color = PaperSlate500,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(PaperAccent),
            )

            // 2. Document Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Billing Grid (2 columns matching TSX)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "PENERIMA INVOICE",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = PaperSlate400,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = order.brideName.ifBlank { "-" },
                            fontSize = 10.5.sp,
                            lineHeight = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaperSlate900,
                        )
                        if (order.phone.isNotBlank()) {
                            Text(text = order.phone, fontSize = 8.5.sp, lineHeight = 11.5.sp, color = PaperSlate600)
                        }
                        if (order.email.isNotBlank()) {
                            Text(text = order.email, fontSize = 8.5.sp, lineHeight = 11.5.sp, color = PaperSlate600)
                        }
                        if (order.homeAddress.isNotBlank()) {
                            Text(
                                text = order.homeAddress,
                                fontSize = 8.sp,
                                lineHeight = 11.sp,
                                color = PaperSlate500,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1.1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "DETAIL LAYANAN",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = PaperSlate400,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = order.eventName.ifBlank { "-" },
                            fontSize = 10.5.sp,
                            lineHeight = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaperSlate900,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        InvoiceInlineMeta("Tanggal Acara: ", formatIndonesianDate(order.eventDate))
                        InvoiceInlineMeta("Lokasi: ", order.city.ifBlank { "-" })
                        InvoiceInlineMeta("Tipe: ", order.eventType)
                        if (order.venueAddress.isNotBlank()) {
                            InvoiceInlineMeta("Alamat: ", order.venueAddress)
                        }
                    }
                }

                HorizontalDivider(color = PaperSlate100)

                // 3. Bordered Item Table (crisp 1.25dp outer black frame + 0.85dp inner gridlines matching TSX)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.25.dp, PaperSlate900),
                ) {
                    // Table Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .background(PaperSlate50),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.09f)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "NO",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                                color = PaperSlate900,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(0.85.dp)
                                .fillMaxHeight()
                                .background(PaperSlate900),
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.61f)
                                .fillMaxHeight()
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = "DESKRIPSI PRODUK / LAYANAN",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                                color = PaperSlate900,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(0.85.dp)
                                .fillMaxHeight()
                                .background(PaperSlate900),
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.30f)
                                .fillMaxHeight()
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = "TOTAL HARGA",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                                color = PaperSlate900,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    // Table Rows
                    lineItems.forEachIndexed { idx, item ->
                        HorizontalDivider(
                            thickness = if (idx == 0) 1.25.dp else 0.85.dp,
                            color = PaperSlate900,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(Color.White),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.09f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 4.dp, vertical = 7.dp),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                Text(
                                    text = item.number.toString(),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PaperSlate900,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(0.85.dp)
                                    .fillMaxHeight()
                                    .background(PaperSlate900),
                            )
                            Column(
                                modifier = Modifier
                                    .weight(0.61f)
                                    .padding(horizontal = 7.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    fontSize = 9.5.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PaperSlate900,
                                )
                                if (item.tag.isNotBlank()) {
                                    Text(
                                        text = item.tag.uppercase(),
                                        fontSize = 7.sp,
                                        lineHeight = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PaperSlate500,
                                    )
                                }
                                if (item.bullets.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                    item.bullets.forEach { bullet ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Text(
                                                text = "•",
                                                fontSize = 8.sp,
                                                lineHeight = 11.sp,
                                                color = PaperSlate500,
                                            )
                                            Text(
                                                text = bullet,
                                                fontSize = 8.sp,
                                                lineHeight = 11.sp,
                                                color = PaperSlate500,
                                            )
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(0.85.dp)
                                    .fillMaxHeight()
                                    .background(PaperSlate900),
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.30f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                contentAlignment = Alignment.TopEnd,
                            ) {
                                val priceText = if (item.showIncludedLabel && item.amount == 0L) {
                                    "Termasuk"
                                } else {
                                    formatIdr(item.amount)
                                }
                                Text(
                                    text = priceText,
                                    style = tabularStyle,
                                    fontSize = 8.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PaperSlate900,
                                    maxLines = 1,
                                    softWrap = false,
                                    textAlign = TextAlign.End,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = PaperSlate100)

                // 4. Summary Section (Left: Payment Info & Terms, Right: Totals)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // Left: Payment Box + Terms
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(PaperSlate50)
                                .border(1.dp, PaperSlate200, RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.5.dp),
                        ) {
                            Text(
                                text = "INFORMASI PEMBAYARAN",
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp,
                                color = PaperSlate500,
                            )
                            Text(
                                text = "${profile.bankName} · ${profile.bankAccountNumber}",
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaperSlate900,
                            )
                            Text(
                                text = "a.n. ${profile.bankAccountHolder}",
                                fontSize = 8.sp,
                                lineHeight = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PaperSlate700,
                            )
                            Text(
                                text = "Silakan kirimkan bukti transfer melalui WhatsApp setelah melakukan pembayaran.",
                                fontSize = 7.5.sp,
                                lineHeight = 10.5.sp,
                                color = PaperSlate500,
                            )
                        }

                        Text(
                            text = "\"${profile.termsAndConditions.ifBlank { "Terima kasih telah mempercayai layanan kami. Kepuasan Anda adalah prioritas kami." }}\"",
                            fontSize = 7.5.sp,
                            lineHeight = 10.5.sp,
                            fontStyle = FontStyle.Italic,
                            color = PaperSlate400,
                        )
                    }

                    // Right: Totals Breakdown (wider share so long IDR numbers never crowd labels)
                    Column(
                        modifier = Modifier.weight(1.08f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        InvoiceSummaryRow(
                            label = "Subtotal",
                            value = formatIdr(order.subtotal),
                            labelColor = PaperSlate600,
                            valueColor = PaperSlate900,
                            tabularStyle = tabularStyle,
                        )
                        if (order.additionalFees.isNotEmpty()) {
                            InvoiceSummaryRow(
                                label = "Biaya Tambahan",
                                value = formatIdr(order.additionalFeeTotal),
                                labelColor = PaperSlate600,
                                valueColor = PaperSlate900,
                                tabularStyle = tabularStyle,
                            )
                        }
                        if (order.promoDiscount > 0L) {
                            InvoiceSummaryRow(
                                label = "Diskon",
                                value = "-${formatIdr(order.promoDiscount)}",
                                labelColor = PaperRed,
                                valueColor = PaperRed,
                                tabularStyle = tabularStyle,
                            )
                        }
                        HorizontalDivider(color = PaperSlate200)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(PaperSlate100)
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "GRAND TOTAL",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                color = PaperSlate700,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatIdr(order.totalAfterPromo),
                                style = tabularStyle,
                                fontSize = 9.8.sp,
                                fontWeight = FontWeight.Black,
                                color = PaperAccent,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        InvoiceSummaryRow(
                            label = "Sudah Dibayar",
                            value = formatIdr(order.settlementReceived),
                            labelColor = PaperEmerald,
                            valueColor = PaperEmerald,
                            bold = true,
                            tabularStyle = tabularStyle,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (isFullyPaid) PaperEmeraldBg else PaperSlate50)
                                .border(
                                    1.2.dp,
                                    if (isFullyPaid) PaperEmeraldBorder else PaperAccent.copy(alpha = 0.45f),
                                    RoundedCornerShape(5.dp),
                                )
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isFullyPaid) "LUNAS" else "SISA BAYAR",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isFullyPaid) PaperEmerald else PaperAccent,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatIdr(order.remainingBalance),
                                style = tabularStyle,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isFullyPaid) PaperEmerald else PaperAccent,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }

                HorizontalDivider(color = PaperSlate100)

                // 5. Footer / Signature Section (matches TSX 2/3 watermark + 1/3 signature block)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.75f)
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Text(
                            text = "DICETAK OTOMATIS ${profile.studioName.uppercase()}",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = PaperSlate400,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "HORMAT KAMI,",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = PaperSlate400,
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(1.dp)
                                .background(PaperSlate300),
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = profile.ownerName,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaperSlate900,
                            textDecoration = TextDecoration.Underline,
                        )
                        Text(
                            text = profile.studioName.uppercase(),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Black,
                            color = PaperSlate400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // 6. Optional Payment Proof Appendix
                val proofs = buildList {
                    if (order.dpProofUri.isNotBlank()) {
                        add("BUKTI TRANSFER DP" to order.dpProofUri)
                    }
                    if (order.settlementProofUri.isNotBlank()) {
                        val suffix = if (order.settlementDate.isNotBlank()) " · ${formatIndonesianDate(order.settlementDate)}" else ""
                        add("BUKTI PEMBAYARAN PELUNASAN$suffix" to order.settlementProofUri)
                    }
                }

                proofs.forEach { (proofLabel, proofUri) ->
                    HorizontalDivider(color = PaperSlate200)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = proofLabel,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaperSlate700,
                        )
                        AsyncImage(
                            model = proofUri,
                            contentDescription = proofLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, PaperSlate200, RoundedCornerShape(6.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceInlineMeta(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = PaperSlate400, fontWeight = FontWeight.Medium)) {
                append(label)
            }
            withStyle(SpanStyle(color = PaperSlate600)) {
                append(value)
            }
        },
        fontSize = 8.sp,
        lineHeight = 11.sp,
    )
}

@Composable
private fun InvoiceSummaryRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    bold: Boolean = false,
    tabularStyle: TextStyle,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 8.2.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            style = tabularStyle,
            fontSize = 8.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}
