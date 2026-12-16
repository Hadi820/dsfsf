package com.example.data.repository

import android.content.Context
import com.example.data.model.OrderAdditionalFee
import com.example.data.model.PackagePriceOption
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioChatTemplate
import com.example.data.model.StudioClient
import com.example.data.model.StudioLead
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioPocket
import com.example.data.model.StudioProfile
import com.example.data.model.StudioPromo
import com.example.data.model.StudioTeamMember
import com.example.data.model.StudioTeamPayment
import com.example.data.model.StudioTransaction
import java.io.File

data class StudioSnapshot(
    val profile: StudioProfile,
    val clients: List<StudioClient>,
    val packages: List<StudioPackage>,
    val promos: List<StudioPromo>,
    val orders: List<StudioOrder>,
    val leads: List<StudioLead>,
    val cards: List<StudioAccountCard>,
    val pockets: List<StudioPocket>,
    val transactions: List<StudioTransaction>,
    val teamMembers: List<StudioTeamMember>,
    val teamPayments: List<StudioTeamPayment>,
    val chatTemplates: List<StudioChatTemplate>,
)

class StudioLocalStore(
    private val storageFile: File,
) {
    constructor(context: Context) : this(File(context.filesDir, FILE_NAME))

    @Synchronized
    fun load(): StudioSnapshot? {
        if (!storageFile.exists() || storageFile.length() <= 0L) return null
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            decodeSnapshot(raw)
        }.getOrNull()
    }

    @Synchronized
    fun save(snapshot: StudioSnapshot) {
        runCatching {
            storageFile.parentFile?.mkdirs()
            val encoded = encodeSnapshot(snapshot)
            val tmp = File(storageFile.parentFile, "${storageFile.name}.tmp")
            tmp.writeText(encoded, Charsets.UTF_8)
            if (!tmp.renameTo(storageFile)) {
                storageFile.writeText(encoded, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    @Synchronized
    fun clear() {
        runCatching {
            if (storageFile.exists()) storageFile.delete()
        }
    }

    companion object {
        private const val FILE_NAME = "kala_studio_state_v1.json"
        private const val SCHEMA_VERSION = 1

        fun encodeSnapshot(snapshot: StudioSnapshot): String {
            return JsonObj().apply {
                put("version", SCHEMA_VERSION)
                put("savedAt", System.currentTimeMillis())
                put("profile", encodeProfile(snapshot.profile))
                put("clients", JsonArr().apply { snapshot.clients.forEach { put(encodeClient(it)) } })
                put("packages", JsonArr().apply { snapshot.packages.forEach { put(encodePackage(it)) } })
                put("promos", JsonArr().apply { snapshot.promos.forEach { put(encodePromo(it)) } })
                put("orders", JsonArr().apply { snapshot.orders.forEach { put(encodeOrder(it)) } })
                put("leads", JsonArr().apply { snapshot.leads.forEach { put(encodeLead(it)) } })
                put("cards", JsonArr().apply { snapshot.cards.forEach { put(encodeCard(it)) } })
                put("pockets", JsonArr().apply { snapshot.pockets.forEach { put(encodePocket(it)) } })
                put("transactions", JsonArr().apply { snapshot.transactions.forEach { put(encodeTransaction(it)) } })
                put("teamMembers", JsonArr().apply { snapshot.teamMembers.forEach { put(encodeTeamMember(it)) } })
                put("teamPayments", JsonArr().apply { snapshot.teamPayments.forEach { put(encodeTeamPayment(it)) } })
                put("chatTemplates", JsonArr().apply { snapshot.chatTemplates.forEach { put(encodeChatTemplate(it)) } })
            }.toJsonString()
        }

        fun decodeSnapshot(rawJson: String): StudioSnapshot {
            val root = parseJsonObject(rawJson)
            return StudioSnapshot(
                profile = decodeProfile(root.optJsonObject("profile")),
                clients = mapJsonArray(root.optJsonArray("clients")) { decodeClient(it) },
                packages = mapJsonArray(root.optJsonArray("packages")) { decodePackage(it) },
                promos = mapJsonArray(root.optJsonArray("promos")) { decodePromo(it) },
                orders = mapJsonArray(root.optJsonArray("orders")) { decodeOrder(it) },
                leads = mapJsonArray(root.optJsonArray("leads")) { decodeLead(it) },
                cards = mapJsonArray(root.optJsonArray("cards")) { decodeCard(it) },
                pockets = mapJsonArray(root.optJsonArray("pockets")) { decodePocket(it) },
                transactions = mapJsonArray(root.optJsonArray("transactions")) { decodeTransaction(it) },
                teamMembers = mapJsonArray(root.optJsonArray("teamMembers")) { decodeTeamMember(it) },
                teamPayments = mapJsonArray(root.optJsonArray("teamPayments")) { decodeTeamPayment(it) },
                chatTemplates = mapJsonArray(root.optJsonArray("chatTemplates")) { decodeChatTemplate(it) },
            )
        }

        private inline fun <T> mapJsonArray(array: JsonArr?, mapper: (JsonObj) -> T): List<T> {
            if (array == null) return emptyList()
            val list = ArrayList<T>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJsonObject(i) ?: continue
                list.add(mapper(obj))
            }
            return list
        }

        private fun encodeStringList(items: List<String>): JsonArr =
            JsonArr().apply { items.forEach { put(it) } }

        private fun decodeStringList(array: JsonArr?): List<String> {
            if (array == null) return emptyList()
            val list = ArrayList<String>(array.length())
            for (i in 0 until array.length()) {
                val v = array.optString(i, "")
                if (v.isNotBlank()) list.add(v)
            }
            return list
        }

        private fun encodeProfile(p: StudioProfile) = JsonObj().apply {
            put("studioName", p.studioName)
            put("ownerName", p.ownerName)
            put("tagline", p.tagline)
            put("email", p.email)
            put("phone", p.phone)
            put("instagram", p.instagram)
            put("city", p.city)
            put("address", p.address)
            put("bankName", p.bankName)
            put("bankAccountNumber", p.bankAccountNumber)
            put("bankAccountHolder", p.bankAccountHolder)
            put("defaultDpPercent", p.defaultDpPercent)
            put("termsAndConditions", p.termsAndConditions)
            if (p.darkModeOverride != null) put("darkModeOverride", p.darkModeOverride)
            put("publicFormBrand", p.publicFormBrand)
            put("publicFormSlug", p.publicFormSlug)
            put("publicPortalBaseUrl", p.publicPortalBaseUrl)
        }

        private fun decodeProfile(o: JsonObj?): StudioProfile {
            if (o == null) return StudioProfile()
            val def = StudioProfile()
            return StudioProfile(
                studioName = o.optString("studioName", def.studioName),
                ownerName = o.optString("ownerName", def.ownerName),
                tagline = o.optString("tagline", def.tagline),
                email = o.optString("email", def.email),
                phone = o.optString("phone", def.phone),
                instagram = o.optString("instagram", def.instagram),
                city = o.optString("city", def.city),
                address = o.optString("address", def.address),
                bankName = o.optString("bankName", def.bankName),
                bankAccountNumber = o.optString("bankAccountNumber", def.bankAccountNumber),
                bankAccountHolder = o.optString("bankAccountHolder", def.bankAccountHolder),
                defaultDpPercent = o.optInt("defaultDpPercent", def.defaultDpPercent),
                termsAndConditions = o.optString("termsAndConditions", def.termsAndConditions),
                darkModeOverride = if (o.hasNonNull("darkModeOverride")) {
                    o.optBoolean("darkModeOverride")
                } else {
                    null
                },
                publicFormBrand = o.optString("publicFormBrand", def.publicFormBrand),
                publicFormSlug = o.optString("publicFormSlug", def.publicFormSlug),
                publicPortalBaseUrl = o.optString("publicPortalBaseUrl", def.publicPortalBaseUrl),
            )
        }

        private fun encodeClient(c: StudioClient) = JsonObj().apply {
            put("id", c.id)
            put("name", c.name)
            put("phone", c.phone)
            put("email", c.email)
            put("instagram", c.instagram)
            put("role", c.role)
            put("primaryEventName", c.primaryEventName)
            put("eventType", c.eventType)
            put("eventDate", c.eventDate)
            put("city", c.city)
            put("venueAddress", c.venueAddress)
            put("homeAddress", c.homeAddress)
            put("notes", c.notes)
            put("createdAt", c.createdAt)
            put("updatedAt", c.updatedAt)
        }

        private fun decodeClient(o: JsonObj) = StudioClient(
            id = o.optString("id"),
            name = o.optString("name"),
            phone = o.optString("phone"),
            email = o.optString("email"),
            instagram = o.optString("instagram"),
            role = o.optString("role", "Langsung"),
            primaryEventName = o.optString("primaryEventName"),
            eventType = o.optString("eventType", "Wedding"),
            eventDate = o.optString("eventDate"),
            city = o.optString("city"),
            venueAddress = o.optString("venueAddress"),
            homeAddress = o.optString("homeAddress"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodePackage(p: StudioPackage) = JsonObj().apply {
            put("id", p.id)
            put("name", p.name)
            put("tagline", p.tagline)
            put("category", p.category)
            put("duration", p.duration)
            put("badgeLabel", p.badgeLabel)
            put("stock", p.stock)
            put("description", p.description)
            put("inclusions", encodeStringList(p.inclusions))
            put("price", p.price)
            put(
                "priceOptions",
                JsonArr().apply {
                    p.priceOptions.forEach { opt ->
                        put(
                            JsonObj().apply {
                                put("id", opt.id)
                                put("label", opt.label)
                                put("duration", opt.duration)
                                put("price", opt.price)
                            }
                        )
                    }
                },
            )
            put("isCustom", p.isCustom)
            put("imageUri", p.imageUri)
            put("createdAt", p.createdAt)
            put("updatedAt", p.updatedAt)
        }

        private fun decodePackage(o: JsonObj) = StudioPackage(
            id = o.optString("id"),
            name = o.optString("name"),
            tagline = o.optString("tagline"),
            category = o.optString("category", "Paket 2026"),
            duration = o.optString("duration", "Max. 6 hours"),
            badgeLabel = o.optString("badgeLabel", "Paling diminati"),
            stock = o.optLong("stock", 0L),
            description = o.optString("description"),
            inclusions = decodeStringList(o.optJsonArray("inclusions")),
            price = o.optLong("price", 0L),
            priceOptions = mapJsonArray(o.optJsonArray("priceOptions")) { opt ->
                PackagePriceOption(
                    id = opt.optString("id"),
                    label = opt.optString("label"),
                    duration = opt.optString("duration"),
                    price = opt.optLong("price", 0L),
                )
            },
            isCustom = o.optBoolean("isCustom", false),
            imageUri = o.optString("imageUri"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodePromo(p: StudioPromo) = JsonObj().apply {
            put("id", p.id)
            put("code", p.code)
            put("title", p.title)
            put("discountAmount", p.discountAmount)
            put("active", p.active)
            put("description", p.description)
            put("createdAt", p.createdAt)
            put("updatedAt", p.updatedAt)
        }

        private fun decodePromo(o: JsonObj) = StudioPromo(
            id = o.optString("id"),
            code = o.optString("code"),
            title = o.optString("title"),
            discountAmount = o.optLong("discountAmount", 0L),
            active = o.optBoolean("active", true),
            description = o.optString("description"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeOrder(order: StudioOrder) = JsonObj().apply {
            put("id", order.id)
            put("orderNumber", order.orderNumber)
            put("orderDate", order.orderDate)
            put("status", order.status)
            put("subtotal", order.subtotal)
            put("items", encodeStringList(order.items))
            put(
                "additionalFees",
                JsonArr().apply {
                    order.additionalFees.forEach { fee ->
                        put(
                            JsonObj().apply {
                                put("id", fee.id)
                                put("name", fee.name)
                                put("amount", fee.amount)
                                put("sourceType", fee.sourceType)
                            }
                        )
                    }
                },
            )
            put("dpProofUri", order.dpProofUri)
            put("clientId", order.clientId)
            put("brideName", order.brideName)
            put("brideType", order.brideType)
            put("phone", order.phone)
            put("email", order.email)
            put("instagram", order.instagram)
            put("eventName", order.eventName)
            put("eventType", order.eventType)
            put("eventDate", order.eventDate)
            put("city", order.city)
            put("venueAddress", order.venueAddress)
            put("homeAddress", order.homeAddress)
            put("promoCode", order.promoCode)
            put("promoDiscount", order.promoDiscount)
            put("settlementReceived", order.settlementReceived)
            put("settlementDate", order.settlementDate)
            put("settlementProofUri", order.settlementProofUri)
            put("assignedTeamIds", encodeStringList(order.assignedTeamIds))
            put("createdAt", order.createdAt)
            put("updatedAt", order.updatedAt)
        }

        private fun decodeOrder(o: JsonObj) = StudioOrder(
            id = o.optString("id"),
            orderNumber = o.optString("orderNumber"),
            orderDate = o.optString("orderDate"),
            status = o.optString("status", "Menunggu"),
            subtotal = o.optLong("subtotal", 0L),
            items = decodeStringList(o.optJsonArray("items")),
            additionalFees = mapJsonArray(o.optJsonArray("additionalFees")) { fee ->
                OrderAdditionalFee(
                    id = fee.optString("id"),
                    name = fee.optString("name"),
                    amount = fee.optLong("amount", 0L),
                    sourceType = fee.optString("sourceType", "Manual"),
                )
            },
            dpProofUri = o.optString("dpProofUri"),
            clientId = o.optString("clientId"),
            brideName = o.optString("brideName"),
            brideType = o.optString("brideType", "Langsung"),
            phone = o.optString("phone"),
            email = o.optString("email"),
            instagram = o.optString("instagram"),
            eventName = o.optString("eventName"),
            eventType = o.optString("eventType", "Wedding"),
            eventDate = o.optString("eventDate"),
            city = o.optString("city"),
            venueAddress = o.optString("venueAddress"),
            homeAddress = o.optString("homeAddress"),
            promoCode = o.optString("promoCode"),
            promoDiscount = o.optLong("promoDiscount", 0L),
            settlementReceived = o.optLong("settlementReceived", 0L),
            settlementDate = o.optString("settlementDate"),
            settlementProofUri = o.optString("settlementProofUri"),
            assignedTeamIds = decodeStringList(o.optJsonArray("assignedTeamIds")),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeLead(l: StudioLead) = JsonObj().apply {
            put("id", l.id)
            put("name", l.name)
            put("phone", l.phone)
            put("instagram", l.instagram)
            put("source", l.source)
            put("stage", l.stage)
            put("eventType", l.eventType)
            put("estimatedDate", l.estimatedDate)
            put("city", l.city)
            put("estimatedBudget", l.estimatedBudget)
            put("interestedPackage", l.interestedPackage)
            put("followUpDate", l.followUpDate)
            put("notes", l.notes)
            put("createdAt", l.createdAt)
            put("updatedAt", l.updatedAt)
        }

        private fun decodeLead(o: JsonObj) = StudioLead(
            id = o.optString("id"),
            name = o.optString("name"),
            phone = o.optString("phone"),
            instagram = o.optString("instagram"),
            source = o.optString("source", "Instagram"),
            stage = o.optString("stage", "Baru"),
            eventType = o.optString("eventType", "Wedding"),
            estimatedDate = o.optString("estimatedDate"),
            city = o.optString("city"),
            estimatedBudget = o.optLong("estimatedBudget", 0L),
            interestedPackage = o.optString("interestedPackage"),
            followUpDate = o.optString("followUpDate"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeCard(c: StudioAccountCard) = JsonObj().apply {
            put("id", c.id)
            put("bankName", c.bankName)
            put("cardType", c.cardType)
            put("category", c.category)
            put("maskedNumber", c.maskedNumber)
            put("cardHolder", c.cardHolder)
            put("expiry", c.expiry)
            put("balance", c.balance)
            put("accentStyle", c.accentStyle)
            put("createdAt", c.createdAt)
            put("updatedAt", c.updatedAt)
        }

        private fun decodeCard(o: JsonObj) = StudioAccountCard(
            id = o.optString("id"),
            bankName = o.optString("bankName"),
            cardType = o.optString("cardType", "Debit"),
            category = o.optString("category", "Bank"),
            maskedNumber = o.optString("maskedNumber"),
            cardHolder = o.optString("cardHolder"),
            expiry = o.optString("expiry"),
            balance = o.optLong("balance", 0L),
            accentStyle = o.optString("accentStyle", "Obsidian"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodePocket(p: StudioPocket) = JsonObj().apply {
            put("id", p.id)
            put("name", p.name)
            put("purpose", p.purpose)
            put("linkedCardId", p.linkedCardId)
            put("balance", p.balance)
            put("targetAmount", p.targetAmount)
            put("colorKey", p.colorKey)
            put("iconKey", p.iconKey)
            put("createdAt", p.createdAt)
            put("updatedAt", p.updatedAt)
        }

        private fun decodePocket(o: JsonObj) = StudioPocket(
            id = o.optString("id"),
            name = o.optString("name"),
            purpose = o.optString("purpose"),
            linkedCardId = o.optString("linkedCardId"),
            balance = o.optLong("balance", 0L),
            targetAmount = o.optLong("targetAmount", 0L),
            colorKey = o.optString("colorKey", "emerald"),
            iconKey = o.optString("iconKey", "wallet"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeTransaction(t: StudioTransaction) = JsonObj().apply {
            put("id", t.id)
            put("type", t.type)
            put("title", t.title)
            put("category", t.category)
            put("amount", t.amount)
            put("date", t.date)
            put("paymentMethod", t.paymentMethod)
            put("cardId", t.cardId)
            put("pocketId", t.pocketId)
            put("targetCardId", t.targetCardId)
            put("targetPocketId", t.targetPocketId)
            put("relatedOrderNumber", t.relatedOrderNumber)
            put("receiptUri", t.receiptUri)
            put("notes", t.notes)
            put("createdAt", t.createdAt)
            put("updatedAt", t.updatedAt)
        }

        private fun decodeTransaction(o: JsonObj) = StudioTransaction(
            id = o.optString("id"),
            type = o.optString("type", "Pemasukan"),
            title = o.optString("title"),
            category = o.optString("category"),
            amount = o.optLong("amount", 0L),
            date = o.optString("date"),
            paymentMethod = o.optString("paymentMethod", "BANK JAGO"),
            cardId = o.optString("cardId"),
            pocketId = o.optString("pocketId"),
            targetCardId = o.optString("targetCardId"),
            targetPocketId = o.optString("targetPocketId"),
            relatedOrderNumber = o.optString("relatedOrderNumber"),
            receiptUri = o.optString("receiptUri"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeTeamMember(m: StudioTeamMember) = JsonObj().apply {
            put("id", m.id)
            put("photoUri", m.photoUri)
            put("name", m.name)
            put("role", m.role)
            put("email", m.email)
            put("phone", m.phone)
            put("defaultFee", m.defaultFee)
            put("bankAccount", m.bankAccount)
            put("category", m.category)
            put("notes", m.notes)
            put("active", m.active)
            put("createdAt", m.createdAt)
            put("updatedAt", m.updatedAt)
        }

        private fun decodeTeamMember(o: JsonObj) = StudioTeamMember(
            id = o.optString("id"),
            photoUri = o.optString("photoUri"),
            name = o.optString("name"),
            role = o.optString("role"),
            email = o.optString("email"),
            phone = o.optString("phone"),
            defaultFee = o.optLong("defaultFee", 0L),
            bankAccount = o.optString("bankAccount"),
            category = o.optString("category", "Tim Internal"),
            notes = o.optString("notes"),
            active = o.optBoolean("active", true),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeTeamPayment(p: StudioTeamPayment) = JsonObj().apply {
            put("id", p.id)
            put("memberId", p.memberId)
            put("memberName", p.memberName)
            put("memberRole", p.memberRole)
            put("memberCategory", p.memberCategory)
            put("orderId", p.orderId)
            put("orderNumber", p.orderNumber)
            put("eventName", p.eventName)
            put("eventDate", p.eventDate)
            put("amount", p.amount)
            put("status", p.status)
            put("paymentMethod", p.paymentMethod)
            put("sourceCardId", p.sourceCardId)
            put("sourcePocketId", p.sourcePocketId)
            put("bankAccount", p.bankAccount)
            put("paidDate", p.paidDate)
            put("notes", p.notes)
            put("createdAt", p.createdAt)
            put("updatedAt", p.updatedAt)
        }

        private fun decodeTeamPayment(o: JsonObj) = StudioTeamPayment(
            id = o.optString("id"),
            memberId = o.optString("memberId"),
            memberName = o.optString("memberName"),
            memberRole = o.optString("memberRole"),
            memberCategory = o.optString("memberCategory", "Tim Internal"),
            orderId = o.optString("orderId"),
            orderNumber = o.optString("orderNumber"),
            eventName = o.optString("eventName"),
            eventDate = o.optString("eventDate"),
            amount = o.optLong("amount", 0L),
            status = o.optString("status", "Belum Dibayar"),
            paymentMethod = o.optString("paymentMethod", "BANK JAGO"),
            sourceCardId = o.optString("sourceCardId"),
            sourcePocketId = o.optString("sourcePocketId"),
            bankAccount = o.optString("bankAccount"),
            paidDate = o.optString("paidDate"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private fun encodeChatTemplate(t: StudioChatTemplate) = JsonObj().apply {
            put("id", t.id)
            put("title", t.title)
            put("category", t.category)
            put("body", t.body)
            put("includePackageLink", t.includePackageLink)
            put("includeInquiryLink", t.includeInquiryLink)
            put("createdAt", t.createdAt)
            put("updatedAt", t.updatedAt)
        }

        private fun decodeChatTemplate(o: JsonObj) = StudioChatTemplate(
            id = o.optString("id"),
            title = o.optString("title"),
            category = o.optString("category", "Katalog Paket"),
            body = o.optString("body"),
            includePackageLink = o.optBoolean("includePackageLink", true),
            includeInquiryLink = o.optBoolean("includeInquiryLink", false),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )

        private class JsonObj(
            private val entries: LinkedHashMap<String, Any?> = LinkedHashMap(),
        ) {
            fun put(key: String, value: Any?) {
                entries[key] = value
            }

            fun hasNonNull(key: String): Boolean = entries.containsKey(key) && entries[key] != null

            fun optString(key: String, default: String = ""): String {
                val value = entries[key] ?: return default
                return value.toString()
            }

            fun optLong(key: String, default: Long = 0L): Long {
                val value = entries[key] ?: return default
                return when (value) {
                    is Number -> value.toLong()
                    is String -> value.toLongOrNull() ?: default
                    else -> default
                }
            }

            fun optInt(key: String, default: Int = 0): Int {
                val value = entries[key] ?: return default
                return when (value) {
                    is Number -> value.toInt()
                    is String -> value.toIntOrNull() ?: default
                    else -> default
                }
            }

            fun optBoolean(key: String, default: Boolean = false): Boolean {
                val value = entries[key] ?: return default
                return when (value) {
                    is Boolean -> value
                    is String -> value.equals("true", ignoreCase = true)
                    else -> default
                }
            }

            fun optJsonObject(key: String): JsonObj? = entries[key] as? JsonObj

            fun optJsonArray(key: String): JsonArr? = entries[key] as? JsonArr

            fun entriesMap(): Map<String, Any?> = entries

            fun toJsonString(): String = buildString {
                appendJsonValue(this, this@JsonObj)
            }
        }

        private class JsonArr(
            private val items: ArrayList<Any?> = ArrayList(),
        ) {
            fun put(value: Any?) {
                items.add(value)
            }

            fun length(): Int = items.size

            fun optJsonObject(index: Int): JsonObj? = items.getOrNull(index) as? JsonObj

            fun optString(index: Int, default: String = ""): String {
                val value = items.getOrNull(index) ?: return default
                return value.toString()
            }

            fun asList(): List<Any?> = items
        }

        private fun appendJsonValue(sb: StringBuilder, value: Any?) {
            when (value) {
                null -> sb.append("null")
                is Boolean, is Int, is Long, is Double, is Float -> sb.append(value.toString())
                is String -> appendEscapedJsonString(sb, value)
                is JsonObj -> {
                    sb.append('{')
                    var first = true
                    // Access via reflection-free helper
                    appendJsonObjectBody(sb, value) { first = it }
                    sb.append('}')
                }
                is JsonArr -> {
                    sb.append('[')
                    value.asList().forEachIndexed { idx, item ->
                        if (idx > 0) sb.append(',')
                        appendJsonValue(sb, item)
                    }
                    sb.append(']')
                }
                else -> appendEscapedJsonString(sb, value.toString())
            }
        }

        private fun appendJsonObjectBody(
            sb: StringBuilder,
            obj: JsonObj,
            @Suppress("UNUSED_PARAMETER") onFirst: (Boolean) -> Unit,
        ) {
            var first = true
            for ((k, v) in obj.entriesMap()) {
                if (!first) sb.append(',')
                first = false
                appendEscapedJsonString(sb, k)
                sb.append(':')
                appendJsonValue(sb, v)
            }
        }

        private fun appendEscapedJsonString(sb: StringBuilder, text: String) {
            sb.append('"')
            for (ch in text) {
                when (ch) {
                    '"' -> sb.append("\\\"")
                    '\\' -> sb.append("\\\\")
                    '\b' -> sb.append("\\b")
                    '\u000C' -> sb.append("\\f")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> if (ch.code < 0x20) {
                        sb.append(String.format(java.util.Locale.US, "\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
            sb.append('"')
        }

        private fun parseJsonObject(raw: String): JsonObj {
            val parser = JsonTextParser(raw)
            val root = parser.parseValue()
            return root as? JsonObj ?: throw IllegalArgumentException("Root JSON bukan object.")
        }

        private class JsonTextParser(private val src: String) {
            private var pos = 0

            fun parseValue(): Any? {
                skipWhitespace()
                if (pos >= src.length) throw IllegalArgumentException("JSON berakhir tiba-tiba.")
                return when (val ch = src[pos]) {
                    '{' -> parseObject()
                    '[' -> parseArray()
                    '"' -> parseString()
                    't', 'f' -> parseBoolean()
                    'n' -> parseNull()
                    '-', in '0'..'9' -> parseNumber()
                    else -> throw IllegalArgumentException("Token JSON tidak valid: $ch")
                }
            }

            private fun parseObject(): JsonObj {
                pos++ // '{'
                val obj = JsonObj()
                skipWhitespace()
                if (pos < src.length && src[pos] == '}') {
                    pos++
                    return obj
                }
                while (true) {
                    skipWhitespace()
                    val key = parseString()
                    skipWhitespace()
                    if (pos >= src.length || src[pos] != ':') {
                        throw IllegalArgumentException("Expected ':' in JSON object.")
                    }
                    pos++
                    val value = parseValue()
                    obj.put(key, value)
                    skipWhitespace()
                    if (pos >= src.length) throw IllegalArgumentException("Unterminated JSON object.")
                    when (src[pos]) {
                        ',' -> pos++
                        '}' -> {
                            pos++
                            return obj
                        }
                        else -> throw IllegalArgumentException("Expected ',' or '}' in JSON object.")
                    }
                }
            }

            private fun parseArray(): JsonArr {
                pos++ // '['
                val arr = JsonArr()
                skipWhitespace()
                if (pos < src.length && src[pos] == ']') {
                    pos++
                    return arr
                }
                while (true) {
                    val value = parseValue()
                    arr.put(value)
                    skipWhitespace()
                    if (pos >= src.length) throw IllegalArgumentException("Unterminated JSON array.")
                    when (src[pos]) {
                        ',' -> pos++
                        ']' -> {
                            pos++
                            return arr
                        }
                        else -> throw IllegalArgumentException("Expected ',' or ']' in JSON array.")
                    }
                }
            }

            private fun parseString(): String {
                if (src[pos] != '"') throw IllegalArgumentException("Expected '\"'.")
                pos++
                val sb = StringBuilder()
                while (pos < src.length) {
                    val ch = src[pos++]
                    when (ch) {
                        '"' -> return sb.toString()
                        '\\' -> {
                            if (pos >= src.length) throw IllegalArgumentException("Unterminated escape.")
                            when (val esc = src[pos++]) {
                                '"', '\\', '/' -> sb.append(esc)
                                'b' -> sb.append('\b')
                                'f' -> sb.append('\u000C')
                                'n' -> sb.append('\n')
                                'r' -> sb.append('\r')
                                't' -> sb.append('\t')
                                'u' -> {
                                    val hex = src.substring(pos, pos + 4)
                                    pos += 4
                                    sb.append(hex.toInt(16).toChar())
                                }
                                else -> sb.append(esc)
                            }
                        }
                        else -> sb.append(ch)
                    }
                }
                throw IllegalArgumentException("Unterminated string.")
            }

            private fun parseBoolean(): Boolean {
                return if (src.startsWith("true", pos)) {
                    pos += 4
                    true
                } else if (src.startsWith("false", pos)) {
                    pos += 5
                    false
                } else {
                    throw IllegalArgumentException("Invalid boolean.")
                }
            }

            private fun parseNull(): Any? {
                if (src.startsWith("null", pos)) {
                    pos += 4
                    return null
                }
                throw IllegalArgumentException("Invalid null.")
            }

            private fun parseNumber(): Number {
                val start = pos
                if (src[pos] == '-') pos++
                while (pos < src.length && src[pos].isDigit()) pos++
                var isFloat = false
                if (pos < src.length && src[pos] == '.') {
                    isFloat = true
                    pos++
                    while (pos < src.length && src[pos].isDigit()) pos++
                }
                if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
                    isFloat = true
                    pos++
                    if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
                    while (pos < src.length && src[pos].isDigit()) pos++
                }
                val numStr = src.substring(start, pos)
                return if (isFloat) numStr.toDouble() else numStr.toLong()
            }

            private fun skipWhitespace() {
                while (pos < src.length && src[pos].isWhitespace()) {
                    pos++
                }
            }
        }
    }
}
