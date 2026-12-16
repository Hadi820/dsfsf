package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class OrderAdditionalFee(
    val id: String = "",
    val name: String = "",
    val amount: Long = 0L,
    val sourceType: String = "Manual",
)

data class AdditionalFeeTemplate(
    val name: String,
    val defaultAmount: Long,
)

data class StudioOrder(
    val id: String = "",
    val orderNumber: String = "",
    val orderDate: String = "",
    val status: String = "Menunggu",
    val subtotal: Long = 0L,
    val items: List<String> = emptyList(),
    val additionalFees: List<OrderAdditionalFee> = emptyList(),
    val dpProofUri: String = "",
    val clientId: String = "",
    val brideName: String = "",
    val brideType: String = "Langsung",
    val phone: String = "",
    val email: String = "",
    val instagram: String = "",
    val eventName: String = "",
    val eventType: String = "Wedding",
    val eventDate: String = "",
    val city: String = "",
    val venueAddress: String = "",
    val homeAddress: String = "",
    val promoCode: String = "",
    val promoDiscount: Long = 0L,
    val settlementReceived: Long = 0L,
    val settlementDate: String = "",
    val settlementProofUri: String = "",
    val assignedTeamIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val additionalFeeTotal: Long
        get() = additionalFees.sumOf { it.amount.coerceAtLeast(0L) }

    val totalBeforePromo: Long
        get() = subtotal + additionalFeeTotal

    val totalAfterPromo: Long
        get() = (subtotal + additionalFeeTotal - promoDiscount).coerceAtLeast(0L)

    val dp50Percent: Long
        get() = totalAfterPromo / 2L

    val remainingBalance: Long
        get() = (totalAfterPromo - settlementReceived).coerceAtLeast(0L)
}

data class StudioClient(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val instagram: String = "",
    val role: String = "Langsung",
    val primaryEventName: String = "",
    val eventType: String = "Wedding",
    val eventDate: String = "",
    val city: String = "",
    val venueAddress: String = "",
    val homeAddress: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class PackagePriceOption(
    val id: String = "",
    val label: String = "",
    val duration: String = "",
    val price: Long = 0L,
)

data class StudioPackage(
    val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val category: String = "Paket 2026",
    val duration: String = "Max. 6 hours",
    val badgeLabel: String = "Paling diminati",
    val stock: Long = 0L,
    val description: String = "",
    val inclusions: List<String> = emptyList(),
    val price: Long = 0L,
    val priceOptions: List<PackagePriceOption> = emptyList(),
    val isCustom: Boolean = false,
    val imageUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    fun effectiveStartingPrice(): Long {
        val optionMin = priceOptions.filter { it.price > 0L }.minOfOrNull { it.price }
        return when {
            price > 0L && optionMin != null -> minOf(price, optionMin)
            optionMin != null -> optionMin
            else -> price
        }
    }
}

data class StudioPromo(
    val id: String = "",
    val code: String = "",
    val title: String = "",
    val discountAmount: Long = 0L,
    val active: Boolean = true,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioLead(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val instagram: String = "",
    val source: String = "Instagram",
    val stage: String = "Baru",
    val eventType: String = "Wedding",
    val estimatedDate: String = "",
    val city: String = "",
    val estimatedBudget: Long = 0L,
    val interestedPackage: String = "",
    val followUpDate: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioProfile(
    val studioName: String = "Kala Studio",
    val ownerName: String = "Nopian Hadi",
    val tagline: String = "Wedding & Pre-Wedding Editorial",
    val email: String = "nopianhadi2@gmail.com",
    val phone: String = "081288997700",
    val instagram: String = "@kalastudio.id",
    val city: String = "Jakarta Selatan",
    val address: String = "Jl. Kemang Timur No. 28, Jakarta Selatan",
    val bankName: String = "Bank BCA",
    val bankAccountNumber: String = "6840921188",
    val bankAccountHolder: String = "Kala Studio Indonesia",
    val defaultDpPercent: Int = 50,
    val termsAndConditions: String = "Terima kasih telah mempercayai layanan kami. Kepuasan Anda adalah prioritas kami.",
    val darkModeOverride: Boolean? = null,
    val publicFormBrand: String = "VENAPICTURES",
    val publicFormSlug: String = "venapictures",
    val publicPortalBaseUrl: String = "https://kalastudio.id",
)

data class StudioChatTemplate(
    val id: String = "",
    val title: String = "",
    val category: String = "Katalog Paket",
    val body: String = "",
    val includePackageLink: Boolean = true,
    val includeInquiryLink: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class InvoiceLineItem(
    val number: Int,
    val title: String,
    val tag: String = "",
    val bullets: List<String> = emptyList(),
    val amount: Long = 0L,
    val showIncludedLabel: Boolean = false,
)

data class StudioAccountCard(
    val id: String = "",
    val bankName: String = "",
    val cardType: String = "Debit",
    val category: String = "Bank",
    val maskedNumber: String = "",
    val cardHolder: String = "",
    val expiry: String = "",
    val balance: Long = 0L,
    val accentStyle: String = "Obsidian",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioPocket(
    val id: String = "",
    val name: String = "",
    val purpose: String = "",
    val linkedCardId: String = "",
    val balance: Long = 0L,
    val targetAmount: Long = 0L,
    val colorKey: String = "emerald",
    val iconKey: String = "wallet",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioTransaction(
    val id: String = "",
    val type: String = "Pemasukan",
    val title: String = "",
    val category: String = "Pembayaran Pesanan",
    val amount: Long = 0L,
    val date: String = "",
    val paymentMethod: String = "BANK JAGO",
    val cardId: String = "",
    val pocketId: String = "",
    val targetCardId: String = "",
    val targetPocketId: String = "",
    val relatedOrderNumber: String = "",
    val receiptUri: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioTeamMember(
    val id: String = "",
    val photoUri: String = "",
    val name: String = "",
    val role: String = "",
    val email: String = "",
    val phone: String = "",
    val defaultFee: Long = 0L,
    val bankAccount: String = "",
    val category: String = "Tim Internal",
    val notes: String = "",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class StudioTeamPayment(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val memberRole: String = "",
    val memberCategory: String = "Tim Internal",
    val orderId: String = "",
    val orderNumber: String = "",
    val eventName: String = "",
    val eventDate: String = "",
    val amount: Long = 0L,
    val status: String = "Belum Dibayar",
    val paymentMethod: String = "BANK JAGO",
    val sourceCardId: String = "",
    val sourcePocketId: String = "",
    val bankAccount: String = "",
    val paidDate: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

object StudioCatalogConstants {
    val orderStatuses = listOf("Menunggu", "DP Terbayar", "Lunas", "Selesai", "Dibatalkan")
    val brideTypes = listOf("Langsung", "Pengantin Wanita", "Pengantin Pria", "Keluarga", "Wedding Organizer")
    val eventTypes = listOf("Wedding", "Pre-Wedding", "Akad & Resepsi", "Lamaran", "Intimate Wedding")
    val serviceCategories = listOf(
        "Paket 2026",
        "Paket 2027",
        "Paket Intimate",
        "Pre-Wedding Photography",
        "Wedding Photography",
        "Photobooth Unlimited",
        "Paket Custom",
    )
    val badgeLabels = listOf("Paling diminati", "Best Seller", "Eksklusif", "Custom", "Hemat", "Baru")
    val leadStages = listOf("Baru", "Dihubungi", "Survey / Meet", "Penawaran", "Deal", "Batal")
    val leadSources = listOf("Website", "Instagram", "WhatsApp", "TikTok", "Referral", "Wedding Expo")
    val chatTemplateCategories = listOf("Semua", "Katalog Paket", "Follow-Up", "Promo", "Form Inquiry")
    val transactionTypes = listOf("Pemasukan", "Pengeluaran")
    val allTransactionFilterTypes = listOf("Semua", "Pemasukan", "Pengeluaran", "Transfer")
    val cardCategories = listOf("Bank", "Tunai")
    val cardTypes = listOf("Debit", "Tunai", "Kredit")
    val pocketColors = listOf("emerald", "violet", "amber", "obsidian", "blue")
    val pocketIcons = listOf("wallet", "team", "ops", "cash", "savings", "camera")
    val incomeCategories = listOf(
        "Pembayaran Pesanan",
        "DP / Uang Muka",
        "Pelunasan",
        "Add-on & Cetak",
        "Pemasukan Lainnya",
    )
    val expenseCategories = listOf(
        "Fee Tim & Freelance",
        "Cetak Album & Frame",
        "Sewa Alat & Studio",
        "Transport & Akomodasi",
        "Marketing & Ads",
        "Operasional & Listrik",
        "Pengeluaran Lainnya",
    )
    val paymentMethods = listOf(
        "BANK JAGO",
        "KAS VENA",
        "Transfer BCA",
        "Transfer Mandiri",
        "QRIS",
        "Tunai / Cash",
        "Kartu Debit / Kredit",
    )
    val teamCategories = listOf(
        "Tim Internal",
        "Karyawan",
        "Freelance",
        "Vendor",
    )
    val teamPaymentStatuses = listOf(
        "Belum Dibayar",
        "Lunas",
    )
    val additionalFeeTemplates = listOf(
        AdditionalFeeTemplate("Overtime Kru 1 Jam", 500000L),
        AdditionalFeeTemplate("Drone Aerial", 1500000L),
        AdditionalFeeTemplate("Same Day Edit (SDE)", 1250000L),
        AdditionalFeeTemplate("Tambahan 1 Fotografer", 900000L),
        AdditionalFeeTemplate("Cetak Album Tambahan", 850000L),
        AdditionalFeeTemplate("Transport & Akomodasi", 600000L),
        AdditionalFeeTemplate("Bonus / Free Add-on", 0L),
    )
}

fun generateOrderNumber(): String {
    val digits = buildString {
        repeat(10) { append(Random.nextInt(0, 10)) }
    }
    return "W$digits"
}

fun todayFormattedDate(): String {
    val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.US)
    return sdf.format(Date())
}

fun formatIndonesianDate(dateString: String?): String {
    if (dateString.isNullOrBlank()) return "Tanpa Tanggal"
    val localeId = Locale.forLanguageTag("id-ID")
    val outFormat = SimpleDateFormat("d MMMM yyyy", localeId)
    val inputFormats = listOf("MM/dd/yyyy", "yyyy-MM-dd", "dd/MM/yyyy")
    for (pattern in inputFormats) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
            val parsed = parser.parse(dateString.trim())
            if (parsed != null) return outFormat.format(parsed)
        } catch (_: Exception) {
        }
    }
    return dateString
}

data class StudioParsedDate(
    val year: Int,
    val month0: Int,
    val day: Int,
) {
    val monthYearKey: String
        get() = String.format(Locale.US, "%04d-%02d", year, month0 + 1)

    fun monthYearLabel(): String {
        val cal = java.util.Calendar.getInstance().apply {
            set(year, month0, day.coerceIn(1, 28))
        }
        val localeId = Locale.forLanguageTag("id-ID")
        return SimpleDateFormat("MMM yyyy", localeId).format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }
}

fun parseStudioDateParts(rawDate: String?): StudioParsedDate? {
    val trimmed = rawDate?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    val idLocale = Locale.forLanguageTag("id-ID")
    val candidates = listOf(
        "MM/dd/yyyy" to Locale.US,
        "dd/MM/yyyy" to Locale.US,
        "yyyy-MM-dd" to Locale.US,
        "dd-MM-yyyy" to Locale.US,
        "d MMMM yyyy" to idLocale,
        "d MMM yyyy" to idLocale,
        "d MMMM yyyy" to Locale.US,
        "d MMM yyyy" to Locale.US,
    )
    for ((pattern, locale) in candidates) {
        try {
            val fmt = SimpleDateFormat(pattern, locale).apply { isLenient = false }
            val parsed = fmt.parse(trimmed)
            if (parsed != null) {
                val cal = java.util.Calendar.getInstance().apply { time = parsed }
                return StudioParsedDate(
                    year = cal.get(java.util.Calendar.YEAR),
                    month0 = cal.get(java.util.Calendar.MONTH),
                    day = cal.get(java.util.Calendar.DAY_OF_MONTH),
                )
            }
        } catch (_: Exception) {
        }
    }
    return null
}

fun extractMonthYearKeyAndLabel(rawDate: String?): Pair<String, String>? {
    val parts = parseStudioDateParts(rawDate) ?: return null
    return parts.monthYearKey to parts.monthYearLabel()
}

fun buildInvoiceNumber(order: StudioOrder): String {
    val cleaned = order.orderNumber.trim().uppercase()
    return if (cleaned.isNotBlank()) "INV-${cleaned.takeLast(8)}" else "INV-${order.id.takeLast(8).uppercase()}"
}

fun buildInvoiceLineItems(order: StudioOrder, packages: List<StudioPackage>): List<InvoiceLineItem> {
    val baseRows: List<InvoiceLineItem> = if (order.items.isEmpty()) {
        if (order.subtotal == 0L && order.additionalFees.isNotEmpty()) {
            emptyList()
        } else {
            listOf(
                InvoiceLineItem(
                    number = 1,
                    title = order.eventName.ifBlank { "Paket Layanan Studio" },
                    tag = order.eventType,
                    bullets = listOf("Package utama layanan profesional"),
                    amount = order.subtotal,
                )
            )
        }
    } else {
        data class MatchedPackageSelection(
            val pkg: StudioPackage,
            val resolvedPrice: Long,
            val resolvedDuration: String,
        )

        val matchedSelections = order.items.map { itemLabel ->
            val normalized = itemLabel.lowercase()
            val pkg = packages
                .filter { pkg ->
                    val nameLower = pkg.name.lowercase()
                    val taglineLower = pkg.tagline.lowercase()
                    normalized.contains(nameLower) ||
                        (taglineLower.isNotBlank() && normalized.contains(taglineLower))
                }
                .maxByOrNull { it.name.length }
                ?: packages.firstOrNull { pkg ->
                    val nameLower = pkg.name.lowercase()
                    (normalized.contains("pre-wedding") && nameLower.contains("pre-wedding") && !nameLower.contains("2027")) ||
                        (normalized.contains("wedding standard") && nameLower.contains("wedding standard") && !nameLower.contains("2027")) ||
                        (normalized.contains("photobooth") && nameLower.contains("photobooth"))
                }
            pkg?.let { matchedPkg ->
                val matchedOption = matchedPkg.priceOptions
                    .filter { it.label.isNotBlank() && normalized.contains(it.label.lowercase()) }
                    .maxByOrNull { it.label.length }
                MatchedPackageSelection(
                    pkg = matchedPkg,
                    resolvedPrice = matchedOption?.price ?: matchedPkg.price,
                    resolvedDuration = matchedOption?.duration?.ifBlank { matchedPkg.duration } ?: matchedPkg.duration,
                )
            }
        }

        val allMatched = matchedSelections.all { it != null }
        val matchedSum = matchedSelections.sumOf { it?.resolvedPrice ?: 0L }

        if (allMatched && matchedSum == order.subtotal) {
            order.items.mapIndexed { idx, line ->
                val selection = matchedSelections[idx]!!
                InvoiceLineItem(
                    number = idx + 1,
                    title = line,
                    tag = selection.pkg.category,
                    bullets = listOf(selection.resolvedDuration).filter { it.isNotBlank() } + selection.pkg.inclusions,
                    amount = selection.resolvedPrice,
                )
            }
        } else if (order.items.size == 1) {
            val selection = matchedSelections.firstOrNull()
            listOf(
                InvoiceLineItem(
                    number = 1,
                    title = order.items.first(),
                    tag = selection?.pkg?.category ?: order.eventType,
                    bullets = selection?.let {
                        listOf(it.resolvedDuration).filter { d -> d.isNotBlank() } + it.pkg.inclusions
                    } ?: listOf("Package utama layanan profesional"),
                    amount = order.subtotal,
                )
            )
        } else {
            val rows = mutableListOf<InvoiceLineItem>()
            if (matchedSum in 1L until order.subtotal) {
                order.items.forEachIndexed { idx, line ->
                    val selection = matchedSelections[idx]
                    rows.add(
                        InvoiceLineItem(
                            number = idx + 1,
                            title = line,
                            tag = selection?.pkg?.category ?: "Item Paket",
                            bullets = selection?.let {
                                listOf(it.resolvedDuration).filter { d -> d.isNotBlank() } + it.pkg.inclusions
                            }.orEmpty(),
                            amount = selection?.resolvedPrice ?: 0L,
                            showIncludedLabel = selection == null,
                        )
                    )
                }
                val diff = order.subtotal - matchedSum
                if (diff > 0L) {
                    rows.add(
                        InvoiceLineItem(
                            number = rows.size + 1,
                            title = "Penyesuaian & Add-on Layanan",
                            tag = "Tambahan",
                            amount = diff,
                        )
                    )
                }
            } else {
                order.items.forEachIndexed { idx, line ->
                    val selection = matchedSelections[idx]
                    rows.add(
                        InvoiceLineItem(
                            number = idx + 1,
                            title = line,
                            tag = selection?.pkg?.category ?: "Layanan Studio",
                            bullets = selection?.let {
                                listOf(it.resolvedDuration).filter { d -> d.isNotBlank() } + it.pkg.inclusions
                            }.orEmpty(),
                            amount = if (idx == 0) order.subtotal else 0L,
                            showIncludedLabel = idx > 0,
                        )
                    )
                }
            }
            rows
        }
    }

    val feeRows = order.additionalFees.mapIndexed { idx, fee ->
        InvoiceLineItem(
            number = baseRows.size + idx + 1,
            title = fee.name.ifBlank { "Biaya Tambahan" },
            tag = when (fee.sourceType) {
                "Package" -> "Package Tambahan"
                "Template" -> "Biaya Tambahan"
                else -> "Tambahan Manual"
            },
            bullets = if (fee.amount == 0L) listOf("Gratis / Bonus Tambahan (Rp 0)") else emptyList(),
            amount = fee.amount,
            showIncludedLabel = false,
        )
    }

    return baseRows + feeRows
}

fun formatIdr(amount: Long): String {
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
    return "IDR. ${formatter.format(amount)}"
}

fun formatRp(amount: Long): String {
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

fun normalizeWhatsappNumber(rawPhone: String): String {
    val digits = rawPhone.filter { it.isDigit() }
    if (digits.isBlank()) return ""
    return when {
        digits.startsWith("62") -> digits
        digits.startsWith("0") -> "62${digits.drop(1)}"
        else -> "62$digits"
    }
}

fun sanitizeSlug(raw: String, fallback: String = "venapictures"): String {
    val cleaned = raw.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
    return cleaned.ifBlank { fallback }
}

fun buildPublicInquiryLink(profile: StudioProfile): String {
    val base = profile.publicPortalBaseUrl.trim().trimEnd('/').ifBlank { "https://kalastudio.id" }
    val slug = sanitizeSlug(profile.publicFormSlug.ifBlank { profile.publicFormBrand })
    return "$base/inquiry/$slug"
}

fun buildPublicPackagesLink(profile: StudioProfile, selectedPackage: StudioPackage? = null): String {
    val base = profile.publicPortalBaseUrl.trim().trimEnd('/').ifBlank { "https://kalastudio.id" }
    val slug = sanitizeSlug(profile.publicFormSlug.ifBlank { profile.publicFormBrand })
    val baseUrl = "$base/paket/$slug"
    return if (selectedPackage != null && selectedPackage.id.isNotBlank()) {
        val pkgSlug = sanitizeSlug(selectedPackage.name, selectedPackage.id)
        "$baseUrl?paket=$pkgSlug"
    } else {
        baseUrl
    }
}

fun renderChatTemplate(
    template: StudioChatTemplate,
    profile: StudioProfile,
    selectedPackage: StudioPackage? = null,
    selectedLead: StudioLead? = null,
    selectedPromo: StudioPromo? = null,
): String {
    val brand = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()
    val studio = profile.studioName.ifBlank { brand }
    val clientName = selectedLead?.name?.takeIf { it.isNotBlank() } ?: "Kak"
    val packageName = selectedPackage?.name?.takeIf { it.isNotBlank() } ?: "Katalog Paket Wedding & Photo $brand"
    val packagePrice = selectedPackage?.let { formatRp(it.effectiveStartingPrice()) } ?: "mulai Rp 2,5 jutaan"
    val packageDuration = selectedPackage?.duration?.takeIf { it.isNotBlank() } ?: "sesuai paket"
    val promoCode = selectedPromo?.code?.takeIf { it.isNotBlank() } ?: "EARLYBIRD"
    val promoDiscount = selectedPromo?.let { formatRp(it.discountAmount) } ?: "Rp 500.000"
    val packageLink = buildPublicPackagesLink(profile, selectedPackage)
    val inquiryLink = buildPublicInquiryLink(profile)

    return template.body
        .replace("{nama_klien}", clientName)
        .replace("{nama_studio}", studio)
        .replace("{brand}", brand)
        .replace("{nama_paket}", packageName)
        .replace("{harga_paket}", packagePrice)
        .replace("{durasi_paket}", packageDuration)
        .replace("{kode_promo}", promoCode)
        .replace("{diskon_promo}", promoDiscount)
        .replace("{link_paket}", packageLink)
        .replace("{link_form}", inquiryLink)
        .replace("{whatsapp_studio}", profile.phone)
}

