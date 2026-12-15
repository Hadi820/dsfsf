package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.model.InvoiceLineItem
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.buildInvoiceLineItems
import com.example.data.model.formatIdr
import com.example.data.model.formatIndonesianDate
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object InvoicePdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 28f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2f)

    private val COLOR_OBSIDIAN = Color.parseColor("#1E293B")
    private val COLOR_SLATE_900 = Color.parseColor("#0F172A")
    private val COLOR_SLATE_700 = Color.parseColor("#334155")
    private val COLOR_SLATE_600 = Color.parseColor("#475569")
    private val COLOR_SLATE_500 = Color.parseColor("#64748B")
    private val COLOR_SLATE_400 = Color.parseColor("#94A3B8")
    private val COLOR_SLATE_300 = Color.parseColor("#CBD5E1")
    private val COLOR_SLATE_200 = Color.parseColor("#E2E8F0")
    private val COLOR_SLATE_100 = Color.parseColor("#F1F5F9")
    private val COLOR_SLATE_50 = Color.parseColor("#F8FAFC")
    private val COLOR_EMERALD = Color.parseColor("#15803D")
    private val COLOR_EMERALD_BG = Color.parseColor("#F0FDF4")
    private val COLOR_EMERALD_BORDER = Color.parseColor("#BBF7D0")
    private val COLOR_AMBER = Color.parseColor("#C2410C")
    private val COLOR_RED = Color.parseColor("#DC2626")

    fun buildPdfBytes(
        context: Context,
        order: StudioOrder,
        profile: StudioProfile,
        packages: List<StudioPackage>,
        invoiceNumber: String,
        issuedDate: String,
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        writeInvoicePdf(
            context = context,
            outputStream = baos,
            order = order,
            profile = profile,
            packages = packages,
            invoiceNumber = invoiceNumber,
            issuedDate = issuedDate,
        )
        return baos.toByteArray()
    }

    fun createCachedPdfFile(
        context: Context,
        order: StudioOrder,
        profile: StudioProfile,
        packages: List<StudioPackage>,
        invoiceNumber: String,
        issuedDate: String,
    ): File {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeCode = invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "$safeCode.pdf")
        FileOutputStream(file).use { out ->
            writeInvoicePdf(
                context = context,
                outputStream = out,
                order = order,
                profile = profile,
                packages = packages,
                invoiceNumber = invoiceNumber,
                issuedDate = issuedDate,
            )
        }
        return file
    }

    fun shareInvoicePdf(
        context: Context,
        file: File,
        order: StudioOrder,
        invoiceNumber: String,
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Invoice #$invoiceNumber - ${order.eventName}")
            putExtra(
                Intent.EXTRA_TEXT,
                "Berikut dokumen Invoice #$invoiceNumber untuk ${order.brideName} (${order.eventName}).",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Invoice PDF"))
    }

    fun printInvoicePdf(
        context: Context,
        order: StudioOrder,
        profile: StudioProfile,
        packages: List<StudioPackage>,
        invoiceNumber: String,
        issuedDate: String,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${profile.studioName} - Invoice $invoiceNumber"
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$invoiceNumber.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                try {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        writeInvoicePdf(
                            context = context,
                            outputStream = out,
                            order = order,
                            profile = profile,
                            packages = packages,
                            invoiceNumber = invoiceNumber,
                            issuedDate = issuedDate,
                        )
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Gagal mencetak PDF")
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    fun writeInvoicePdf(
        context: Context,
        outputStream: OutputStream,
        order: StudioOrder,
        profile: StudioProfile,
        packages: List<StudioPackage>,
        invoiceNumber: String,
        issuedDate: String,
    ) {
        val document = PdfDocument()
        var pageNumber = 1
        var currentPage = startNewPage(document, pageNumber)
        var canvas = currentPage.canvas
        var y = MARGIN

        val lineItems = buildInvoiceLineItems(order, packages)

        // 1. Header Banner
        y = drawHeaderSection(canvas, profile, order, invoiceNumber, issuedDate, y)
        y += 14f

        // 2. Billing Grid (Penerima Invoice & Detail Layanan)
        y = drawBillingGrid(canvas, order, y)
        y += 14f

        // 3. Item Table with page-break support
        val colNoWidth = 38f
        val colPriceWidth = 128f
        val colDescWidth = CONTENT_WIDTH - colNoWidth - colPriceWidth

        y = drawTableHeader(canvas, y, colNoWidth, colDescWidth, colPriceWidth)

        for (item in lineItems) {
            val rowHeight = measureTableRowHeight(item, colDescWidth)
            if (y + rowHeight > PAGE_HEIGHT - MARGIN - 20f) {
                document.finishPage(currentPage)
                pageNumber += 1
                currentPage = startNewPage(document, pageNumber)
                canvas = currentPage.canvas
                y = MARGIN
                y = drawTableHeader(canvas, y, colNoWidth, colDescWidth, colPriceWidth)
            }
            y = drawTableRow(canvas, item, y, colNoWidth, colDescWidth, colPriceWidth)
        }

        y += 16f

        // 4. Summary & Signature sections (keep together if space permits, else break page)
        val estimatedBottomHeight = measureSummaryHeight(profile) + 115f
        if (y + estimatedBottomHeight > PAGE_HEIGHT - MARGIN) {
            document.finishPage(currentPage)
            pageNumber += 1
            currentPage = startNewPage(document, pageNumber)
            canvas = currentPage.canvas
            y = MARGIN
        }

        y = drawSummarySection(canvas, order, profile, y)
        y += 18f
        drawSignatureSection(canvas, profile, y)

        document.finishPage(currentPage)

        // 5. Proof Appendices (DP & Settlement proofs if uploaded)
        val proofs = buildList {
            if (order.dpProofUri.isNotBlank()) {
                add("Bukti Transfer DP" to order.dpProofUri)
            }
            if (order.settlementProofUri.isNotBlank()) {
                val dateNote = if (order.settlementDate.isNotBlank()) " (${formatIndonesianDate(order.settlementDate)})" else ""
                add("Bukti Pembayaran Pelunasan$dateNote" to order.settlementProofUri)
            }
        }

        for ((label, uriStr) in proofs) {
            val bmp = decodeBitmapFromUri(context, uriStr) ?: continue
            pageNumber += 1
            val appendixPage = startNewPage(document, pageNumber)
            drawProofAppendixPage(appendixPage.canvas, label, order, bmp)
            bmp.recycle()
            document.finishPage(appendixPage)
        }

        document.writeTo(outputStream)
        document.close()
    }

    private fun startNewPage(document: PdfDocument, pageNumber: Int): PdfDocument.Page {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        val page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        return page
    }

    private fun drawHeaderSection(
        canvas: Canvas,
        profile: StudioProfile,
        order: StudioOrder,
        invoiceNumber: String,
        issuedDate: String,
        startY: Float,
    ): Float {
        val companyMeta = buildList {
            if (profile.address.isNotBlank()) add(profile.address)
            val contact = listOf(profile.phone, profile.email).filter { it.isNotBlank() }.joinToString(" • ")
            if (contact.isNotBlank()) add(contact)
        }.joinToString("\n")

        val metaPaint = textPaint(8.5f, COLOR_SLATE_500)
        val metaLayout = createStaticLayout(companyMeta, metaPaint, 270)
        val headerHeight = maxOf(96f, 52f + metaLayout.height + 14f)

        val bgRect = RectF(MARGIN, startY, MARGIN + CONTENT_WIDTH, startY + headerHeight)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SLATE_50 }
        canvas.drawRect(bgRect, bgPaint)

        // Bottom accent rule
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_OBSIDIAN
            strokeWidth = 2.5f
        }
        canvas.drawLine(MARGIN, bgRect.bottom, MARGIN + CONTENT_WIDTH, bgRect.bottom, borderPaint)

        val padX = MARGIN + 14f
        val padY = startY + 14f

        // Left: Monogram circle/rounded square + Studio Name
        val initials = profile.studioName.trim().firstOrNull()?.uppercase() ?: "K"
        val logoBox = RectF(padX, padY, padX + 30f, padY + 30f)
        val logoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_OBSIDIAN }
        canvas.drawRoundRect(logoBox, 6f, 6f, logoBg)

        val logoLetterPaint = textPaint(14f, Color.WHITE, bold = true).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(initials, logoBox.centerX(), logoBox.centerY() + 5f, logoLetterPaint)

        val studioPaint = textPaint(13.5f, COLOR_SLATE_900, bold = true)
        canvas.drawText(profile.studioName, padX + 38f, padY + 13f, studioPaint)

        val taglinePaint = textPaint(8.5f, COLOR_SLATE_500)
        canvas.drawText(profile.tagline, padX + 38f, padY + 25f, taglinePaint)

        canvas.save()
        canvas.translate(padX, padY + 38f)
        metaLayout.draw(canvas)
        canvas.restore()

        // Right: INVOICE title, ID pill, Date & Status
        val rightX = MARGIN + CONTENT_WIDTH - 14f
        val titlePaint = textPaint(21f, COLOR_OBSIDIAN, bold = true).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("INVOICE", rightX, padY + 18f, titlePaint)

        val idLabel = "ID: #$invoiceNumber"
        val idTextPaint = textPaint(8.5f, COLOR_SLATE_700, bold = true)
        val idWidth = idTextPaint.measureText(idLabel) + 14f
        val idBox = RectF(rightX - idWidth, padY + 25f, rightX, padY + 41f)
        val idBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SLATE_200 }
        canvas.drawRoundRect(idBox, 3f, 3f, idBgPaint)
        canvas.drawText(idLabel, idBox.left + 7f, idBox.top + 11.5f, idTextPaint)

        val rightMetaPaint = textPaint(8.5f, COLOR_SLATE_600).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Diterbitkan: ${formatIndonesianDate(issuedDate)}",
            rightX,
            padY + 55f,
            rightMetaPaint,
        )

        val isLunas = order.status.equals("Lunas", ignoreCase = true) ||
            order.status.equals("Selesai", ignoreCase = true) ||
            order.remainingBalance <= 0L
        val statusColor = if (isLunas) COLOR_EMERALD else COLOR_AMBER
        val statusPrefix = "Status: "
        val statusVal = order.status.uppercase()
        val statusValPaint = textPaint(8.5f, statusColor, bold = true).apply {
            textAlign = Paint.Align.RIGHT
        }
        val statusValWidth = statusValPaint.measureText(statusVal)
        canvas.drawText(statusVal, rightX, padY + 68f, statusValPaint)
        canvas.drawText(statusPrefix, rightX - statusValWidth, padY + 68f, rightMetaPaint)

        return bgRect.bottom
    }

    private fun drawBillingGrid(
        canvas: Canvas,
        order: StudioOrder,
        startY: Float,
    ): Float {
        val halfW = (CONTENT_WIDTH - 16f) / 2f
        val leftX = MARGIN
        val rightX = MARGIN + halfW + 16f

        val labelPaint = textPaint(7.5f, COLOR_SLATE_400, bold = true)
        val namePaint = textPaint(11f, COLOR_SLATE_900, bold = true)
        val detailPaint = textPaint(8.5f, COLOR_SLATE_600)

        // Left: Penerima Invoice
        canvas.drawText("PENERIMA INVOICE", leftX, startY + 8f, labelPaint)
        val brideLayout = createStaticLayout(order.brideName.ifBlank { "-" }, namePaint, halfW.toInt())
        canvas.save()
        canvas.translate(leftX, startY + 13f)
        brideLayout.draw(canvas)
        canvas.restore()

        val clientMeta = buildList {
            if (order.phone.isNotBlank()) add(order.phone)
            if (order.email.isNotBlank()) add(order.email)
            if (order.homeAddress.isNotBlank()) add(order.homeAddress)
        }.joinToString("\n")
        val clientMetaLayout = createStaticLayout(clientMeta, detailPaint, halfW.toInt())
        canvas.save()
        canvas.translate(leftX, startY + 15f + brideLayout.height)
        clientMetaLayout.draw(canvas)
        canvas.restore()
        val leftHeight = 15f + brideLayout.height + clientMetaLayout.height

        // Right: Detail Layanan
        canvas.drawText("DETAIL LAYANAN", rightX, startY + 8f, labelPaint)
        val eventLayout = createStaticLayout(order.eventName.ifBlank { "-" }, namePaint, halfW.toInt())
        canvas.save()
        canvas.translate(rightX, startY + 13f)
        eventLayout.draw(canvas)
        canvas.restore()

        val eventMeta = buildList {
            add("Tanggal Acara: ${formatIndonesianDate(order.eventDate)}")
            add("Lokasi: ${order.city.ifBlank { "-" }}  •  Tipe: ${order.eventType}")
            if (order.venueAddress.isNotBlank()) add("Alamat: ${order.venueAddress}")
        }.joinToString("\n")
        val eventMetaLayout = createStaticLayout(eventMeta, detailPaint, halfW.toInt())
        canvas.save()
        canvas.translate(rightX, startY + 15f + eventLayout.height)
        eventMetaLayout.draw(canvas)
        canvas.restore()
        val rightHeight = 15f + eventLayout.height + eventMetaLayout.height

        val bottomY = startY + maxOf(leftHeight, rightHeight) + 10f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_SLATE_100
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, bottomY, MARGIN + CONTENT_WIDTH, bottomY, dividerPaint)
        return bottomY
    }

    private fun drawTableHeader(
        canvas: Canvas,
        startY: Float,
        colNoWidth: Float,
        colDescWidth: Float,
        colPriceWidth: Float,
    ): Float {
        val headerHeight = 24f
        val bgPaint = Paint().apply { color = COLOR_SLATE_50 }
        canvas.drawRect(MARGIN, startY, MARGIN + CONTENT_WIDTH, startY + headerHeight, bgPaint)

        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.15f
        }
        canvas.drawRect(MARGIN, startY, MARGIN + colNoWidth, startY + headerHeight, borderPaint)
        canvas.drawRect(MARGIN + colNoWidth, startY, MARGIN + colNoWidth + colDescWidth, startY + headerHeight, borderPaint)
        canvas.drawRect(MARGIN + colNoWidth + colDescWidth, startY, MARGIN + CONTENT_WIDTH, startY + headerHeight, borderPaint)

        val headerTextPaint = textPaint(7.8f, Color.BLACK, bold = true)
        val noPaint = TextPaint(headerTextPaint).apply { textAlign = Paint.Align.CENTER }
        val pricePaint = TextPaint(headerTextPaint).apply { textAlign = Paint.Align.RIGHT }

        canvas.drawText("NO", MARGIN + colNoWidth / 2f, startY + 15f, noPaint)
        canvas.drawText("DESKRIPSI PRODUK / LAYANAN", MARGIN + colNoWidth + 8f, startY + 15f, headerTextPaint)
        canvas.drawText("TOTAL HARGA", MARGIN + CONTENT_WIDTH - 8f, startY + 15f, pricePaint)

        return startY + headerHeight
    }

    private fun measureTableRowHeight(item: InvoiceLineItem, colDescWidth: Float): Float {
        val innerWidth = (colDescWidth - 16f).toInt().coerceAtLeast(80)
        val titleLayout = createStaticLayout(item.title, textPaint(9.5f, COLOR_SLATE_900, bold = true), innerWidth)
        var height = 14f + titleLayout.height
        if (item.tag.isNotBlank()) {
            height += 12f
        }
        if (item.bullets.isNotEmpty()) {
            val bulletText = item.bullets.joinToString("\n") { "• $it" }
            val bulletLayout = createStaticLayout(bulletText, textPaint(8f, COLOR_SLATE_500), innerWidth)
            height += 4f + bulletLayout.height
        }
        return maxOf(height, 28f)
    }

    private fun drawTableRow(
        canvas: Canvas,
        item: InvoiceLineItem,
        startY: Float,
        colNoWidth: Float,
        colDescWidth: Float,
        colPriceWidth: Float,
    ): Float {
        val rowHeight = measureTableRowHeight(item, colDescWidth)
        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.85f
        }
        canvas.drawRect(MARGIN, startY, MARGIN + colNoWidth, startY + rowHeight, borderPaint)
        canvas.drawRect(MARGIN + colNoWidth, startY, MARGIN + colNoWidth + colDescWidth, startY + rowHeight, borderPaint)
        canvas.drawRect(MARGIN + colNoWidth + colDescWidth, startY, MARGIN + CONTENT_WIDTH, startY + rowHeight, borderPaint)

        val noPaint = textPaint(9f, COLOR_SLATE_900).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText(item.number.toString(), MARGIN + colNoWidth / 2f, startY + 16f, noPaint)

        val innerWidth = (colDescWidth - 16f).toInt().coerceAtLeast(80)
        var curY = startY + 6f
        val titleLayout = createStaticLayout(item.title, textPaint(9.5f, COLOR_SLATE_900, bold = true), innerWidth)
        canvas.save()
        canvas.translate(MARGIN + colNoWidth + 8f, curY)
        titleLayout.draw(canvas)
        canvas.restore()
        curY += titleLayout.height

        if (item.tag.isNotBlank()) {
            val tagPaint = textPaint(7.2f, COLOR_SLATE_500, bold = true)
            canvas.drawText(item.tag.uppercase(), MARGIN + colNoWidth + 8f, curY + 9f, tagPaint)
            curY += 12f
        }

        if (item.bullets.isNotEmpty()) {
            curY += 3f
            val bulletText = item.bullets.joinToString("\n") { "• $it" }
            val bulletLayout = createStaticLayout(bulletText, textPaint(8f, COLOR_SLATE_500), innerWidth)
            canvas.save()
            canvas.translate(MARGIN + colNoWidth + 8f, curY)
            bulletLayout.draw(canvas)
            canvas.restore()
        }

        val priceLabel = if (item.showIncludedLabel && item.amount == 0L) "Termasuk" else formatIdr(item.amount)
        val pricePaint = textPaint(9f, COLOR_SLATE_900, bold = true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(priceLabel, MARGIN + CONTENT_WIDTH - 8f, startY + 16f, pricePaint)

        return startY + rowHeight
    }

    private fun measureSummaryHeight(profile: StudioProfile): Float {
        val termsLayout = createStaticLayout(
            "\"${profile.termsAndConditions.ifBlank { "Terima kasih telah mempercayai layanan kami." }}\"",
            textPaint(7.8f, COLOR_SLATE_500, italic = true),
            275,
        )
        return maxOf(128f, 84f + termsLayout.height)
    }

    private fun drawSummarySection(
        canvas: Canvas,
        order: StudioOrder,
        profile: StudioProfile,
        startY: Float,
    ): Float {
        val leftWidth = 285f
        val rightWidth = CONTENT_WIDTH - leftWidth - 20f
        val rightX = MARGIN + leftWidth + 20f

        // Left: Payment info box + Terms
        val bankText = "${profile.bankName} · ${profile.bankAccountNumber}\na.n. ${profile.bankAccountHolder}"
        val bankLayout = createStaticLayout(bankText, textPaint(8.8f, COLOR_SLATE_900, bold = true), (leftWidth - 20f).toInt())
        val noteLayout = createStaticLayout(
            "Silakan kirimkan bukti transfer melalui WhatsApp setelah melakukan pembayaran.",
            textPaint(7.8f, COLOR_SLATE_500),
            (leftWidth - 20f).toInt(),
        )
        val boxHeight = 24f + bankLayout.height + noteLayout.height + 14f

        val payRect = RectF(MARGIN, startY, MARGIN + leftWidth, startY + boxHeight)
        val payBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SLATE_50 }
        val payStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_SLATE_200
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        canvas.drawRoundRect(payRect, 5f, 5f, payBg)
        canvas.drawRoundRect(payRect, 5f, 5f, payStroke)

        canvas.drawText("INFORMASI PEMBAYARAN", MARGIN + 10f, startY + 14f, textPaint(7.5f, COLOR_SLATE_500, bold = true))
        canvas.save()
        canvas.translate(MARGIN + 10f, startY + 20f)
        bankLayout.draw(canvas)
        canvas.restore()

        canvas.save()
        canvas.translate(MARGIN + 10f, startY + 24f + bankLayout.height)
        noteLayout.draw(canvas)
        canvas.restore()

        val termsText = "\"${profile.termsAndConditions.ifBlank { "Terima kasih telah mempercayai layanan kami. Kepuasan Anda adalah prioritas kami." }}\""
        val termsLayout = createStaticLayout(termsText, textPaint(7.8f, COLOR_SLATE_400, italic = true), leftWidth.toInt())
        canvas.save()
        canvas.translate(MARGIN, payRect.bottom + 8f)
        termsLayout.draw(canvas)
        canvas.restore()
        val leftBottom = payRect.bottom + 8f + termsLayout.height

        // Right: Totals Breakdown
        var ry = startY
        val labelP = textPaint(8.8f, COLOR_SLATE_600)
        val valP = textPaint(8.8f, COLOR_SLATE_900, bold = true).apply { textAlign = Paint.Align.RIGHT }

        canvas.drawText("Subtotal", rightX + 6f, ry + 11f, labelP)
        canvas.drawText(formatIdr(order.subtotal), rightX + rightWidth - 6f, ry + 11f, valP)
        ry += 18f

        if (order.additionalFees.isNotEmpty()) {
            canvas.drawText("Biaya Tambahan", rightX + 6f, ry + 11f, labelP)
            canvas.drawText(formatIdr(order.additionalFeeTotal), rightX + rightWidth - 6f, ry + 11f, valP)
            ry += 18f
        }

        if (order.promoDiscount > 0L) {
            val discLabel = if (order.promoCode.isNotBlank()) "Diskon (${order.promoCode})" else "Diskon"
            val redLabel = textPaint(8.8f, COLOR_RED, bold = true)
            val redVal = textPaint(8.8f, COLOR_RED, bold = true).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(discLabel, rightX + 6f, ry + 11f, redLabel)
            canvas.drawText("-${formatIdr(order.promoDiscount)}", rightX + rightWidth - 6f, ry + 11f, redVal)
            ry += 18f
        }

        val dividerPaint = Paint().apply {
            color = COLOR_SLATE_200
            strokeWidth = 0.8f
        }
        canvas.drawLine(rightX, ry + 2f, rightX + rightWidth, ry + 2f, dividerPaint)
        ry += 8f

        // Grand Total
        val grandBox = RectF(rightX, ry, rightX + rightWidth, ry + 24f)
        canvas.drawRoundRect(grandBox, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SLATE_100 })
        canvas.drawText("GRAND TOTAL", rightX + 8f, ry + 15.5f, textPaint(8f, COLOR_SLATE_700, bold = true))
        val grandValP = textPaint(11f, COLOR_OBSIDIAN, bold = true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(formatIdr(order.totalAfterPromo), rightX + rightWidth - 8f, ry + 16f, grandValP)
        ry += 30f

        // Paid
        val paidLabel = textPaint(8.5f, COLOR_EMERALD, bold = true)
        val paidVal = textPaint(8.5f, COLOR_EMERALD, bold = true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Sudah Dibayar", rightX + 6f, ry + 11f, paidLabel)
        canvas.drawText(formatIdr(order.settlementReceived), rightX + rightWidth - 6f, ry + 11f, paidVal)
        ry += 18f

        // Balance Due / Lunas
        val isFullyPaid = order.remainingBalance <= 0L
        val balBox = RectF(rightX, ry, rightX + rightWidth, ry + 25f)
        val balBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isFullyPaid) COLOR_EMERALD_BG else COLOR_SLATE_50
        }
        val balStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isFullyPaid) COLOR_EMERALD_BORDER else COLOR_OBSIDIAN
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRoundRect(balBox, 5f, 5f, balBg)
        canvas.drawRoundRect(balBox, 5f, 5f, balStroke)

        val balColor = if (isFullyPaid) COLOR_EMERALD else COLOR_OBSIDIAN
        val balLabelText = if (isFullyPaid) "LUNAS" else "SISA PEMBAYARAN"
        canvas.drawText(balLabelText, rightX + 8f, ry + 16f, textPaint(7.8f, balColor, bold = true))
        val balValP = textPaint(10f, balColor, bold = true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(formatIdr(order.remainingBalance), rightX + rightWidth - 8f, ry + 16.5f, balValP)
        ry += 28f

        return maxOf(leftBottom, ry)
    }

    private fun drawSignatureSection(
        canvas: Canvas,
        profile: StudioProfile,
        startY: Float,
    ) {
        val topLinePaint = Paint().apply {
            color = COLOR_SLATE_100
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, startY, MARGIN + CONTENT_WIDTH, startY, topLinePaint)

        val footerNotePaint = textPaint(7.5f, COLOR_SLATE_400, bold = true).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "DICETAK OTOMATIS ${profile.studioName.uppercase()}",
            MARGIN + CONTENT_WIDTH * 0.33f,
            startY + 64f,
            footerNotePaint,
        )

        val sigCenterX = MARGIN + CONTENT_WIDTH * 0.83f
        val hormatPaint = textPaint(8f, COLOR_SLATE_400, bold = true).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HORMAT KAMI,", sigCenterX, startY + 18f, hormatPaint)

        // Signature flourish line
        val linePaint = Paint().apply {
            color = COLOR_SLATE_300
            strokeWidth = 1f
        }
        canvas.drawLine(sigCenterX - 48f, startY + 50f, sigCenterX + 48f, startY + 50f, linePaint)

        val signerPaint = textPaint(9.5f, COLOR_SLATE_900, bold = true).apply {
            textAlign = Paint.Align.CENTER
            isUnderlineText = true
        }
        canvas.drawText(profile.ownerName, sigCenterX, startY + 64f, signerPaint)

        val companyPaint = textPaint(7.5f, COLOR_SLATE_400, bold = true).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(profile.studioName.uppercase(), sigCenterX, startY + 75f, companyPaint)
    }

    private fun drawProofAppendixPage(
        canvas: Canvas,
        title: String,
        order: StudioOrder,
        bitmap: Bitmap,
    ) {
        canvas.drawText(
            title.uppercase(),
            MARGIN,
            MARGIN + 18f,
            textPaint(12f, COLOR_SLATE_900, bold = true),
        )
        canvas.drawText(
            "Pesanan #${order.orderNumber} · ${order.brideName}",
            MARGIN,
            MARGIN + 34f,
            textPaint(9f, COLOR_SLATE_500),
        )

        val dividerPaint = Paint().apply {
            color = COLOR_SLATE_200
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, MARGIN + 44f, MARGIN + CONTENT_WIDTH, MARGIN + 44f, dividerPaint)

        val availW = CONTENT_WIDTH
        val availH = PAGE_HEIGHT - (MARGIN * 2f) - 58f
        val scale = minOf(availW / bitmap.width.toFloat(), availH / bitmap.height.toFloat(), 1.5f)
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val left = MARGIN + (availW - drawW) / 2f
        val top = MARGIN + 58f

        val src = Rect(0, 0, bitmap.width, bitmap.height)
        val dst = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(bitmap, src, dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun decodeBitmapFromUri(context: Context, uriString: String): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeStream(stream, null, options)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun textPaint(
        sizeSp: Float,
        colorInt: Int,
        bold: Boolean = false,
        italic: Boolean = false,
    ): TextPaint {
        val style = when {
            bold && italic -> Typeface.BOLD_ITALIC
            bold -> Typeface.BOLD
            italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            textSize = sizeSp
            typeface = Typeface.create(Typeface.SANS_SERIF, style)
        }
    }

    @Suppress("DEPRECATION")
    private fun createStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
    ): StaticLayout {
        val safeWidth = widthPx.coerceAtLeast(20)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.25f)
                .setIncludePad(false)
                .build()
        } else {
            StaticLayout(text, paint, safeWidth, Layout.Alignment.ALIGN_NORMAL, 1.25f, 0f, false)
        }
    }
}
