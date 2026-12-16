package com.example.data.repository

import com.example.data.model.OrderAdditionalFee
import com.example.data.model.StudioAccountCard
import com.example.data.model.StudioCatalogConstants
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
import com.example.data.model.generateOrderNumber
import com.example.data.model.todayFormattedDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class StudioRepository(
    private val localStore: StudioLocalStore? = null,
) {

    private val initialSnapshot: StudioSnapshot? = localStore?.load()

    private val _clients = MutableStateFlow(initialSnapshot?.clients ?: seedClients())
    private val _packages = MutableStateFlow(initialSnapshot?.packages ?: seedPackages())
    private val _promos = MutableStateFlow(initialSnapshot?.promos ?: seedPromos())
    private val _orders = MutableStateFlow(initialSnapshot?.orders ?: seedOrders())
    private val _leads = MutableStateFlow(initialSnapshot?.leads ?: seedLeads())
    private val _profile = MutableStateFlow(initialSnapshot?.profile ?: seedProfile())
    private val _cards = MutableStateFlow(initialSnapshot?.cards ?: seedCards())
    private val _pockets = MutableStateFlow(initialSnapshot?.pockets ?: seedPockets())
    private val _transactions = MutableStateFlow(initialSnapshot?.transactions ?: seedTransactions())
    private val _teamMembers = MutableStateFlow(initialSnapshot?.teamMembers ?: seedTeamMembers())
    private val _teamPayments = MutableStateFlow(initialSnapshot?.teamPayments ?: seedTeamPayments())
    private val _chatTemplates = MutableStateFlow(initialSnapshot?.chatTemplates ?: seedChatTemplates())

    val isPersistenceActive: Boolean
        get() = localStore != null

    private fun persistSnapshot() {
        val store = localStore ?: return
        store.save(
            StudioSnapshot(
                profile = _profile.value,
                clients = _clients.value,
                packages = _packages.value,
                promos = _promos.value,
                orders = _orders.value,
                leads = _leads.value,
                cards = _cards.value,
                pockets = _pockets.value,
                transactions = _transactions.value,
                teamMembers = _teamMembers.value,
                teamPayments = _teamPayments.value,
                chatTemplates = _chatTemplates.value,
            )
        )
    }

    fun observeOrders(): Flow<List<StudioOrder>> = _orders.asStateFlow()

    fun observeClients(): Flow<List<StudioClient>> = _clients.asStateFlow()

    fun observePackages(): Flow<List<StudioPackage>> = _packages.asStateFlow()

    fun observePromos(): Flow<List<StudioPromo>> = _promos.asStateFlow()

    fun observeLeads(): Flow<List<StudioLead>> = _leads.asStateFlow()

    fun observeProfile(): Flow<StudioProfile> = _profile.asStateFlow()

    fun observeCards(): Flow<List<StudioAccountCard>> = _cards.asStateFlow()

    fun observePockets(): Flow<List<StudioPocket>> = _pockets.asStateFlow()

    fun observeTransactions(): Flow<List<StudioTransaction>> = _transactions.asStateFlow()

    fun observeTeamMembers(): Flow<List<StudioTeamMember>> = _teamMembers.asStateFlow()

    fun observeTeamPayments(): Flow<List<StudioTeamPayment>> = _teamPayments.asStateFlow()

    fun observeChatTemplates(): Flow<List<StudioChatTemplate>> = _chatTemplates.asStateFlow()

    fun resetMockData() {
        _clients.value = seedClients()
        _packages.value = seedPackages()
        _promos.value = seedPromos()
        _orders.value = seedOrders()
        _leads.value = seedLeads()
        _profile.value = seedProfile()
        _cards.value = seedCards()
        _pockets.value = seedPockets()
        _transactions.value = seedTransactions()
        _teamMembers.value = seedTeamMembers()
        _teamPayments.value = seedTeamPayments()
        _chatTemplates.value = seedChatTemplates()
        localStore?.clear()
        persistSnapshot()
    }

    private fun adjustCardBalance(cardId: String, delta: Long) {
        if (cardId.isBlank() || delta == 0L) return
        val now = System.currentTimeMillis()
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    card.copy(balance = (card.balance + delta).coerceAtLeast(0L), updatedAt = now)
                } else {
                    card
                }
            }
        }
    }

    private fun adjustPocketBalance(pocketId: String, delta: Long) {
        if (pocketId.isBlank() || delta == 0L) return
        val now = System.currentTimeMillis()
        _pockets.update { list ->
            list.map { pocket ->
                if (pocket.id == pocketId) {
                    pocket.copy(balance = (pocket.balance + delta).coerceAtLeast(0L), updatedAt = now)
                } else {
                    pocket
                }
            }
        }
    }

    private fun applyTransactionEffect(tx: StudioTransaction, sign: Int) {
        val signedAmount = tx.amount * sign.toLong()
        if (signedAmount == 0L) return
        when (tx.type) {
            "Pemasukan" -> {
                if (tx.pocketId.isNotBlank()) {
                    adjustPocketBalance(tx.pocketId, signedAmount)
                } else if (tx.cardId.isNotBlank()) {
                    adjustCardBalance(tx.cardId, signedAmount)
                }
            }
            "Pengeluaran" -> {
                if (tx.pocketId.isNotBlank()) {
                    adjustPocketBalance(tx.pocketId, -signedAmount)
                } else if (tx.cardId.isNotBlank()) {
                    adjustCardBalance(tx.cardId, -signedAmount)
                }
            }
            "Transfer" -> {
                if (tx.pocketId.isNotBlank()) {
                    adjustPocketBalance(tx.pocketId, -signedAmount)
                } else if (tx.cardId.isNotBlank()) {
                    adjustCardBalance(tx.cardId, -signedAmount)
                }
                if (tx.targetPocketId.isNotBlank()) {
                    adjustPocketBalance(tx.targetPocketId, signedAmount)
                } else if (tx.targetCardId.isNotBlank()) {
                    adjustCardBalance(tx.targetCardId, signedAmount)
                }
            }
        }
    }

    private fun resolveDestinationLabel(cardId: String, pocketId: String): String {
        val pocket = _pockets.value.firstOrNull { it.id == pocketId }
        val card = _cards.value.firstOrNull { it.id == cardId }
        return when {
            pocket != null && card != null -> "${card.bankName} · ${pocket.name}"
            pocket != null -> pocket.name
            card != null -> card.bankName
            else -> "BANK JAGO"
        }
    }

    suspend fun saveCard(card: StudioAccountCard): Result<String> {
        return runCatching {
            require(card.bankName.isNotBlank()) { "Nama Bank / Kas wajib diisi." }
            require(card.cardHolder.isNotBlank()) { "Nama Card Holder wajib diisi." }
            require(card.category in StudioCatalogConstants.cardCategories) { "Kategori kartu tidak valid." }
            val now = System.currentTimeMillis()
            val normalizedNumber = card.maskedNumber.trim().ifBlank {
                val last4 = (1000..9999).random().toString()
                "$last4 •••• •••• $last4"
            }
            if (card.id.isBlank()) {
                val newId = "card_${UUID.randomUUID().toString().take(8)}"
                val created = card.copy(
                    id = newId,
                    bankName = card.bankName.trim().uppercase(),
                    cardHolder = card.cardHolder.trim().uppercase(),
                    maskedNumber = normalizedNumber,
                    createdAt = now,
                    updatedAt = now,
                )
                _cards.update { it + created }
                newId
            } else {
                val updated = card.copy(
                    bankName = card.bankName.trim().uppercase(),
                    cardHolder = card.cardHolder.trim().uppercase(),
                    maskedNumber = normalizedNumber,
                    updatedAt = now,
                )
                _cards.update { list -> list.map { if (it.id == card.id) updated else it } }
                card.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deleteCard(cardId: String): Result<Unit> {
        return runCatching {
            require(cardId.isNotBlank()) { "ID kartu tidak valid." }
            _cards.update { list -> list.filterNot { it.id == cardId } }
            _pockets.update { list ->
                list.map { if (it.linkedCardId == cardId) it.copy(linkedCardId = "") else it }
            }
            persistSnapshot()
        }
    }

    suspend fun savePocket(pocket: StudioPocket): Result<String> {
        return runCatching {
            require(pocket.name.isNotBlank()) { "Nama kantong wajib diisi." }
            val now = System.currentTimeMillis()
            if (pocket.id.isBlank()) {
                val newId = "pkt_${UUID.randomUUID().toString().take(8)}"
                val created = pocket.copy(
                    id = newId,
                    name = pocket.name.trim(),
                    purpose = pocket.purpose.trim(),
                    createdAt = now,
                    updatedAt = now,
                )
                _pockets.update { it + created }
                newId
            } else {
                val updated = pocket.copy(
                    name = pocket.name.trim(),
                    purpose = pocket.purpose.trim(),
                    updatedAt = now,
                )
                _pockets.update { list -> list.map { if (it.id == pocket.id) updated else it } }
                pocket.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deletePocket(pocketId: String): Result<Unit> {
        return runCatching {
            require(pocketId.isNotBlank()) { "ID kantong tidak valid." }
            _pockets.update { list -> list.filterNot { it.id == pocketId } }
            persistSnapshot()
        }
    }

    suspend fun transferFunds(
        fromIsPocket: Boolean,
        fromId: String,
        toIsPocket: Boolean,
        toId: String,
        amount: Long,
        notes: String = "",
    ): Result<String> {
        return runCatching {
            require(fromId.isNotBlank() && toId.isNotBlank()) { "Pilih sumber dan tujuan dana." }
            require(!(fromIsPocket == toIsPocket && fromId == toId)) { "Sumber dan tujuan dana tidak boleh sama." }
            require(amount > 0L) { "Nominal transfer harus lebih dari Rp 0." }

            val sourceBalance = if (fromIsPocket) {
                _pockets.value.firstOrNull { it.id == fromId }?.balance
                    ?: throw IllegalArgumentException("Kantong sumber tidak ditemukan.")
            } else {
                _cards.value.firstOrNull { it.id == fromId }?.balance
                    ?: throw IllegalArgumentException("Kartu sumber tidak ditemukan.")
            }
            require(sourceBalance >= amount) { "Saldo sumber dana tidak mencukupi." }

            val fromName = if (fromIsPocket) {
                _pockets.value.firstOrNull { it.id == fromId }?.name ?: "Kantong"
            } else {
                _cards.value.firstOrNull { it.id == fromId }?.bankName ?: "Kartu"
            }
            val toName = if (toIsPocket) {
                _pockets.value.firstOrNull { it.id == toId }?.name ?: "Kantong"
            } else {
                _cards.value.firstOrNull { it.id == toId }?.bankName ?: "Kartu"
            }

            val now = System.currentTimeMillis()
            val tx = StudioTransaction(
                id = "trx_${UUID.randomUUID().toString().take(8)}",
                type = "Transfer",
                title = "Transfer $fromName → $toName",
                category = "Transfer Internal",
                amount = amount,
                date = todayFormattedDate(),
                paymentMethod = "$fromName → $toName",
                cardId = if (!fromIsPocket) fromId else "",
                pocketId = if (fromIsPocket) fromId else "",
                targetCardId = if (!toIsPocket) toId else "",
                targetPocketId = if (toIsPocket) toId else "",
                notes = notes.trim().ifBlank { "Pemindahan dana internal terintegrasi" },
                createdAt = now,
                updatedAt = now,
            )
            applyTransactionEffect(tx, +1)
            _transactions.update { listOf(tx) + it }
            persistSnapshot()
            tx.id
        }
    }

    suspend fun saveOrder(
        order: StudioOrder,
        syncPaymentCardId: String = "",
        syncPaymentPocketId: String = "",
    ): Result<String> {
        return runCatching {
            require(order.brideName.isNotBlank()) { "Nama Pengantin wajib diisi." }
            require(order.phone.isNotBlank()) { "Nomor Telepon (WhatsApp) wajib diisi." }
            require(order.eventName.isNotBlank()) { "Nama Acara Pernikahan wajib diisi." }
            require(order.city.isNotBlank()) { "Lokasi (Kota) wajib diisi." }
            require(order.venueAddress.isNotBlank()) { "Alamat Lengkap / Gedung wajib diisi." }
            require(order.homeAddress.isNotBlank()) { "Alamat Rumah Pengantin wajib diisi." }
            require(order.status in StudioCatalogConstants.orderStatuses) { "Status pesanan tidak valid." }

            val now = System.currentTimeMillis()
            val resolvedOrderNumber = order.orderNumber.ifBlank { generateOrderNumber() }
            val previousOrder = if (order.id.isNotBlank()) _orders.value.firstOrNull { it.id == order.id } else null
            val previousReceived = previousOrder?.settlementReceived ?: 0L
            val paymentDelta = (order.settlementReceived - previousReceived).coerceAtLeast(0L)
            val effectiveSettlementDate = if (order.settlementReceived > 0L && order.settlementDate.isBlank()) {
                todayFormattedDate()
            } else {
                order.settlementDate.trim()
            }

            val savedId = if (order.id.isBlank()) {
                val newId = "ord_${UUID.randomUUID().toString().take(8)}"
                val created = order.copy(
                    id = newId,
                    orderNumber = resolvedOrderNumber,
                    orderDate = order.orderDate.ifBlank { todayFormattedDate() },
                    settlementDate = effectiveSettlementDate,
                    createdAt = now,
                    updatedAt = now,
                )
                _orders.update { listOf(created) + it }
                newId
            } else {
                val updated = order.copy(
                    settlementDate = effectiveSettlementDate,
                    updatedAt = now,
                )
                _orders.update { list ->
                    list.map { if (it.id == order.id) updated else it }
                }
                order.id
            }

            if (paymentDelta > 0L && (syncPaymentCardId.isNotBlank() || syncPaymentPocketId.isNotBlank())) {
                val effectiveCardId = syncPaymentCardId.ifBlank {
                    _pockets.value.firstOrNull { it.id == syncPaymentPocketId }?.linkedCardId.orEmpty()
                }
                val isFull = order.status == "Lunas" || order.status == "Selesai"
                val tx = StudioTransaction(
                    id = "trx_${UUID.randomUUID().toString().take(8)}",
                    type = "Pemasukan",
                    title = "${if (isFull) "Pelunasan" else "Pembayaran"} ${order.eventName}",
                    category = if (isFull) "Pelunasan" else "DP / Uang Muka",
                    amount = paymentDelta,
                    date = effectiveSettlementDate.ifBlank { todayFormattedDate() },
                    paymentMethod = resolveDestinationLabel(effectiveCardId, syncPaymentPocketId),
                    cardId = effectiveCardId,
                    pocketId = syncPaymentPocketId,
                    relatedOrderNumber = resolvedOrderNumber,
                    receiptUri = order.settlementProofUri.ifBlank { order.dpProofUri },
                    notes = "Otomatis dari pesanan ${order.brideName}.",
                    createdAt = now,
                    updatedAt = now,
                )
                applyTransactionEffect(tx, +1)
                _transactions.update { listOf(tx) + it }
            }

            persistSnapshot()
            savedId
        }
    }

    suspend fun updateOrderStatusAndPayment(
        orderId: String,
        status: String,
        settlementReceived: Long,
        settlementDate: String,
        settlementProofUri: String,
        cardId: String = "",
        pocketId: String = "",
        syncToFinance: Boolean = false,
    ): Result<Unit> {
        return runCatching {
            require(orderId.isNotBlank()) { "ID pesanan tidak valid." }
            require(status in StudioCatalogConstants.orderStatuses) { "Status tidak valid." }
            val existing = _orders.value.firstOrNull { it.id == orderId }
            val previousReceived = existing?.settlementReceived ?: 0L
            val nextReceived = settlementReceived.coerceAtLeast(0L)
            val delta = (nextReceived - previousReceived).coerceAtLeast(0L)
            val now = System.currentTimeMillis()
            _orders.update { list ->
                list.map { order ->
                    if (order.id == orderId) {
                        order.copy(
                            status = status,
                            settlementReceived = nextReceived,
                            settlementDate = settlementDate.trim(),
                            settlementProofUri = settlementProofUri.trim(),
                            updatedAt = now,
                        )
                    } else {
                        order
                    }
                }
            }
            if (syncToFinance && delta > 0L && existing != null && (cardId.isNotBlank() || pocketId.isNotBlank())) {
                val effectiveCardId = cardId.ifBlank {
                    _pockets.value.firstOrNull { it.id == pocketId }?.linkedCardId.orEmpty()
                }
                val isFull = status == "Lunas" || status == "Selesai"
                val tx = StudioTransaction(
                    id = "trx_${UUID.randomUUID().toString().take(8)}",
                    type = "Pemasukan",
                    title = "${if (isFull) "Pelunasan" else "Pembayaran"} ${existing.eventName}",
                    category = if (isFull) "Pelunasan" else "DP / Uang Muka",
                    amount = delta,
                    date = settlementDate.trim().ifBlank { todayFormattedDate() },
                    paymentMethod = resolveDestinationLabel(effectiveCardId, pocketId),
                    cardId = effectiveCardId,
                    pocketId = pocketId,
                    relatedOrderNumber = existing.orderNumber,
                    receiptUri = settlementProofUri.trim(),
                    notes = "Otomatis dari pelunasan pesanan ${existing.brideName}.",
                    createdAt = now,
                    updatedAt = now,
                )
                applyTransactionEffect(tx, +1)
                _transactions.update { listOf(tx) + it }
            }
            persistSnapshot()
        }
    }

    suspend fun updateOrderAssignedTeam(orderId: String, teamMemberIds: List<String>): Result<Unit> {
        return runCatching {
            require(orderId.isNotBlank()) { "ID pesanan tidak valid." }
            val now = System.currentTimeMillis()
            _orders.update { list ->
                list.map { order ->
                    if (order.id == orderId) {
                        order.copy(assignedTeamIds = teamMemberIds.distinct(), updatedAt = now)
                    } else {
                        order
                    }
                }
            }
            persistSnapshot()
        }
    }

    suspend fun updateOrderAdditionalFees(
        orderId: String,
        additionalFees: List<OrderAdditionalFee>,
    ): Result<Unit> {
        return runCatching {
            require(orderId.isNotBlank()) { "ID pesanan tidak valid." }
            val existing = _orders.value.firstOrNull { it.id == orderId }
                ?: throw IllegalArgumentException("Pesanan tidak ditemukan.")
            val sanitizedFees = additionalFees
                .filter { it.name.isNotBlank() }
                .map { fee ->
                    fee.copy(
                        id = fee.id.ifBlank { "fee_${UUID.randomUUID().toString().take(8)}" },
                        name = fee.name.trim(),
                        amount = fee.amount.coerceAtLeast(0L),
                        sourceType = fee.sourceType.ifBlank { "Manual" },
                    )
                }
            val now = System.currentTimeMillis()
            val updatedOrder = existing.copy(
                additionalFees = sanitizedFees,
                updatedAt = now,
            )
            _orders.update { list ->
                list.map { if (it.id == orderId) updatedOrder else it }
            }
            persistSnapshot()
        }
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> {
        return runCatching {
            _orders.update { list -> list.filterNot { it.id == orderId } }
            persistSnapshot()
        }
    }

    suspend fun saveClient(client: StudioClient): Result<String> {
        return runCatching {
            require(client.name.isNotBlank()) { "Nama Klien / Pengantin wajib diisi." }
            require(client.phone.isNotBlank()) { "WhatsApp / Telepon wajib diisi." }
            val now = System.currentTimeMillis()
            if (client.id.isBlank()) {
                val newId = "cli_${UUID.randomUUID().toString().take(8)}"
                val created = client.copy(id = newId, createdAt = now, updatedAt = now)
                _clients.update { (listOf(created) + it).sortedBy { c -> c.name.lowercase() } }
                newId
            } else {
                val updated = client.copy(updatedAt = now)
                _clients.update { list ->
                    list.map { if (it.id == client.id) updated else it }.sortedBy { c -> c.name.lowercase() }
                }
                client.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deleteClient(clientId: String): Result<Unit> {
        return runCatching {
            _clients.update { list -> list.filterNot { it.id == clientId } }
            _orders.update { list ->
                list.map { order ->
                    if (order.clientId == clientId) order.copy(clientId = "") else order
                }
            }
            persistSnapshot()
        }
    }

    suspend fun savePackage(pkg: StudioPackage): Result<String> {
        return runCatching {
            require(pkg.name.isNotBlank()) { "Nama paket wajib diisi." }
            require(pkg.category.isNotBlank()) { "Kategori wajib dipilih." }
            require(pkg.duration.isNotBlank()) { "Durasi wajib diisi." }
            val now = System.currentTimeMillis()
            if (pkg.id.isBlank()) {
                val newId = "pkg_${UUID.randomUUID().toString().take(8)}"
                val created = pkg.copy(id = newId, createdAt = now, updatedAt = now)
                _packages.update { listOf(created) + it }
                newId
            } else {
                val updated = pkg.copy(updatedAt = now)
                _packages.update { list ->
                    list.map { if (it.id == pkg.id) updated else it }
                }
                pkg.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deletePackage(packageId: String): Result<Unit> {
        return runCatching {
            _packages.update { list -> list.filterNot { it.id == packageId } }
            persistSnapshot()
        }
    }

    suspend fun savePromo(promo: StudioPromo): Result<String> {
        return runCatching {
            require(promo.code.isNotBlank()) { "Kode promo wajib diisi." }
            require(promo.title.isNotBlank()) { "Judul promo wajib diisi." }
            val now = System.currentTimeMillis()
            if (promo.id.isBlank()) {
                val newId = "prm_${UUID.randomUUID().toString().take(8)}"
                val created = promo.copy(
                    id = newId,
                    code = promo.code.trim().uppercase(),
                    createdAt = now,
                    updatedAt = now,
                )
                _promos.update { listOf(created) + it }
                newId
            } else {
                val updated = promo.copy(
                    code = promo.code.trim().uppercase(),
                    updatedAt = now,
                )
                _promos.update { list ->
                    list.map { if (it.id == promo.id) updated else it }
                }
                promo.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun togglePromoActive(promoId: String, active: Boolean): Result<Unit> {
        return runCatching {
            val now = System.currentTimeMillis()
            _promos.update { list ->
                list.map { if (it.id == promoId) it.copy(active = active, updatedAt = now) else it }
            }
            persistSnapshot()
        }
    }

    suspend fun deletePromo(promoId: String): Result<Unit> {
        return runCatching {
            _promos.update { list -> list.filterNot { it.id == promoId } }
            persistSnapshot()
        }
    }

    suspend fun saveLead(lead: StudioLead): Result<String> {
        return runCatching {
            require(lead.name.isNotBlank()) { "Nama calon klien wajib diisi." }
            require(lead.phone.isNotBlank()) { "Nomor WhatsApp wajib diisi." }
            require(lead.stage in StudioCatalogConstants.leadStages) { "Tahap lead tidak valid." }
            val now = System.currentTimeMillis()
            if (lead.id.isBlank()) {
                val newId = "led_${UUID.randomUUID().toString().take(8)}"
                val created = lead.copy(id = newId, createdAt = now, updatedAt = now)
                _leads.update { listOf(created) + it }
                newId
            } else {
                val updated = lead.copy(updatedAt = now)
                _leads.update { list ->
                    if (list.any { it.id == lead.id }) {
                        list.map { if (it.id == lead.id) updated else it }
                    } else {
                        listOf(updated) + list
                    }
                }
                lead.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun updateLeadStage(leadId: String, stage: String): Result<Unit> {
        return runCatching {
            require(stage in StudioCatalogConstants.leadStages) { "Tahap lead tidak valid." }
            val now = System.currentTimeMillis()
            _leads.update { list ->
                list.map { if (it.id == leadId) it.copy(stage = stage, updatedAt = now) else it }
            }
            persistSnapshot()
        }
    }

    suspend fun deleteLead(leadId: String): Result<Unit> {
        return runCatching {
            _leads.update { list -> list.filterNot { it.id == leadId } }
            persistSnapshot()
        }
    }

    suspend fun convertLeadToClient(lead: StudioLead): Result<StudioClient> {
        return runCatching {
            val now = System.currentTimeMillis()
            val normalizedPhone = com.example.data.model.normalizeWhatsappNumber(lead.phone)
            val existingClient = _clients.value.firstOrNull { client ->
                val clientWa = com.example.data.model.normalizeWhatsappNumber(client.phone)
                (normalizedPhone.isNotBlank() && clientWa == normalizedPhone) ||
                    client.name.trim().equals(lead.name.trim(), ignoreCase = true)
            }
            val resolvedClient = existingClient ?: StudioClient(
                id = "cli_${UUID.randomUUID().toString().take(8)}",
                name = lead.name,
                phone = lead.phone,
                instagram = lead.instagram,
                role = "Langsung",
                primaryEventName = "${lead.eventType} ${lead.name}",
                eventType = lead.eventType,
                eventDate = lead.estimatedDate,
                city = lead.city,
                notes = lead.notes,
                createdAt = now,
                updatedAt = now,
            ).also { created ->
                _clients.update { (listOf(created) + it).sortedBy { c -> c.name.lowercase() } }
            }
            _leads.update { list ->
                list.map { if (it.id == lead.id) it.copy(stage = "Deal", updatedAt = now) else it }
            }
            persistSnapshot()
            resolvedClient
        }
    }

    suspend fun saveProfile(profile: StudioProfile): Result<Unit> {
        return runCatching {
            require(profile.studioName.isNotBlank()) { "Nama studio wajib diisi." }
            require(profile.ownerName.isNotBlank()) { "Nama pemilik wajib diisi." }
            _profile.value = profile
            persistSnapshot()
        }
    }

    suspend fun saveTransaction(tx: StudioTransaction): Result<String> {
        return runCatching {
            require(tx.title.isNotBlank()) { "Judul transaksi wajib diisi." }
            require(tx.amount > 0L) { "Nominal transaksi harus lebih dari Rp 0." }
            require(tx.type in (StudioCatalogConstants.transactionTypes + "Transfer")) {
                "Jenis transaksi tidak valid."
            }
            val now = System.currentTimeMillis()
            if (tx.id.isBlank()) {
                val newId = "trx_${UUID.randomUUID().toString().take(8)}"
                val effectiveCardId = tx.cardId.ifBlank {
                    _pockets.value.firstOrNull { it.id == tx.pocketId }?.linkedCardId
                        ?: _cards.value.firstOrNull()?.id.orEmpty()
                }
                val created = tx.copy(
                    id = newId,
                    cardId = effectiveCardId,
                    date = tx.date.ifBlank { todayFormattedDate() },
                    paymentMethod = tx.paymentMethod.ifBlank {
                        resolveDestinationLabel(effectiveCardId, tx.pocketId)
                    },
                    createdAt = now,
                    updatedAt = now,
                )
                applyTransactionEffect(created, +1)
                _transactions.update { listOf(created) + it }
                newId
            } else {
                val existing = _transactions.value.firstOrNull { it.id == tx.id }
                if (existing != null) {
                    applyTransactionEffect(existing, -1)
                }
                val effectiveCardId = tx.cardId.ifBlank {
                    _pockets.value.firstOrNull { it.id == tx.pocketId }?.linkedCardId.orEmpty()
                }
                val updated = tx.copy(
                    cardId = effectiveCardId,
                    updatedAt = now,
                )
                applyTransactionEffect(updated, +1)
                _transactions.update { list ->
                    list.map { if (it.id == tx.id) updated else it }
                }
                tx.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deleteTransaction(txId: String): Result<Unit> {
        return runCatching {
            val existing = _transactions.value.firstOrNull { it.id == txId }
            if (existing != null) {
                applyTransactionEffect(existing, -1)
            }
            _transactions.update { list -> list.filterNot { it.id == txId } }
            persistSnapshot()
        }
    }

    suspend fun saveTeamMember(member: StudioTeamMember): Result<String> {
        return runCatching {
            require(member.name.isNotBlank()) { "Nama Karyawan / Tim / Vendor wajib diisi." }
            require(member.role.isNotBlank()) { "Role / Posisi wajib diisi." }
            require(member.phone.isNotBlank()) { "Nomor Telepon wajib diisi." }
            require(member.category in StudioCatalogConstants.teamCategories) { "Kategori tidak valid." }
            val now = System.currentTimeMillis()
            if (member.id.isBlank()) {
                val newId = "tm_${UUID.randomUUID().toString().take(8)}"
                val created = member.copy(id = newId, createdAt = now, updatedAt = now)
                _teamMembers.update { (listOf(created) + it).sortedBy { m -> m.name.lowercase() } }
                newId
            } else {
                val updated = member.copy(updatedAt = now)
                _teamMembers.update { list ->
                    list.map { if (it.id == member.id) updated else it }.sortedBy { m -> m.name.lowercase() }
                }
                member.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deleteTeamMember(memberId: String): Result<Unit> {
        return runCatching {
            _teamMembers.update { list -> list.filterNot { it.id == memberId } }
            _teamPayments.update { list -> list.filterNot { it.memberId == memberId } }
            _orders.update { list ->
                list.map { order ->
                    if (memberId in order.assignedTeamIds) {
                        order.copy(assignedTeamIds = order.assignedTeamIds.filterNot { it == memberId })
                    } else {
                        order
                    }
                }
            }
            persistSnapshot()
        }
    }

    suspend fun saveTeamPayment(
        payment: StudioTeamPayment,
        syncExpenseToFinance: Boolean = false,
    ): Result<String> {
        return runCatching {
            require(payment.memberName.isNotBlank()) { "Pilih anggota tim atau vendor terlebih dahulu." }
            require(payment.amount > 0L) { "Nominal pembayaran harus lebih dari Rp 0." }
            val now = System.currentTimeMillis()
            val existing = if (payment.id.isNotBlank()) {
                _teamPayments.value.firstOrNull { it.id == payment.id }
            } else {
                null
            }
            val normalizedStatus = if (payment.status in StudioCatalogConstants.teamPaymentStatuses) {
                payment.status
            } else {
                "Belum Dibayar"
            }
            val effectivePaidDate = if (normalizedStatus == "Lunas" && payment.paidDate.isBlank()) {
                todayFormattedDate()
            } else {
                payment.paidDate
            }
            val savedId = if (payment.id.isBlank()) {
                val newId = "tp_${UUID.randomUUID().toString().take(8)}"
                val created = payment.copy(
                    id = newId,
                    status = normalizedStatus,
                    paidDate = effectivePaidDate,
                    createdAt = now,
                    updatedAt = now,
                )
                _teamPayments.update { listOf(created) + it }
                newId
            } else {
                val updated = payment.copy(
                    status = normalizedStatus,
                    paidDate = effectivePaidDate,
                    updatedAt = now,
                )
                _teamPayments.update { list ->
                    list.map { if (it.id == payment.id) updated else it }
                }
                payment.id
            }

            // Guard against duplicate finance deductions when editing an already-Lunas payment
            val shouldSyncExpense = syncExpenseToFinance &&
                normalizedStatus == "Lunas" &&
                (existing == null || existing.status != "Lunas")
            if (shouldSyncExpense) {
                val expenseCategory = if (payment.memberCategory == "Vendor") {
                    "Sewa Alat & Studio"
                } else {
                    "Fee Tim & Freelance"
                }
                val title = buildString {
                    append("Honor ")
                    append(payment.memberName)
                    if (payment.eventName.isNotBlank()) {
                        append(" · ")
                        append(payment.eventName)
                    }
                }
                val resolvedPocketId = payment.sourcePocketId
                val resolvedCardId = payment.sourceCardId.ifBlank {
                    _pockets.value.firstOrNull { it.id == resolvedPocketId }?.linkedCardId
                        ?: _cards.value.firstOrNull()?.id.orEmpty()
                }
                val newTx = StudioTransaction(
                    id = "trx_${UUID.randomUUID().toString().take(8)}",
                    type = "Pengeluaran",
                    title = title,
                    category = expenseCategory,
                    amount = payment.amount,
                    date = effectivePaidDate.ifBlank { todayFormattedDate() },
                    paymentMethod = payment.paymentMethod.ifBlank {
                        resolveDestinationLabel(resolvedCardId, resolvedPocketId)
                    },
                    cardId = resolvedCardId,
                    pocketId = resolvedPocketId,
                    relatedOrderNumber = payment.orderNumber,
                    notes = payment.notes.ifBlank { "Pembayaran ${payment.memberCategory} (${payment.memberRole})" },
                    createdAt = now,
                    updatedAt = now,
                )
                applyTransactionEffect(newTx, +1)
                _transactions.update { listOf(newTx) + it }
            }

            persistSnapshot()
            savedId
        }
    }

    suspend fun deleteTeamPayment(paymentId: String): Result<Unit> {
        return runCatching {
            _teamPayments.update { list -> list.filterNot { it.id == paymentId } }
            persistSnapshot()
        }
    }

    suspend fun saveChatTemplate(template: StudioChatTemplate): Result<String> {
        return runCatching {
            require(template.title.isNotBlank()) { "Judul template chat wajib diisi." }
            require(template.body.isNotBlank()) { "Isi pesan template wajib diisi." }
            val now = System.currentTimeMillis()
            if (template.id.isBlank()) {
                val newId = "tpl_${UUID.randomUUID().toString().take(8)}"
                val created = template.copy(
                    id = newId,
                    title = template.title.trim(),
                    body = template.body.trim(),
                    createdAt = now,
                    updatedAt = now,
                )
                _chatTemplates.update { listOf(created) + it }
                newId
            } else {
                val updated = template.copy(
                    title = template.title.trim(),
                    body = template.body.trim(),
                    updatedAt = now,
                )
                _chatTemplates.update { list ->
                    list.map { if (it.id == template.id) updated else it }
                }
                template.id
            }.also { persistSnapshot() }
        }
    }

    suspend fun deleteChatTemplate(templateId: String): Result<Unit> {
        return runCatching {
            _chatTemplates.update { list -> list.filterNot { it.id == templateId } }
            persistSnapshot()
        }
    }

    companion object {
        private fun seedProfile(): StudioProfile = StudioProfile()

        private fun seedCards(): List<StudioAccountCard> = listOf(
            StudioAccountCard(
                id = "card_jago",
                bankName = "BANK JAGO",
                cardType = "Debit",
                category = "Bank",
                maskedNumber = "8445 •••• •••• 8445",
                cardHolder = "MADANIAH",
                expiry = "10433572",
                balance = 206_630_493L,
                accentStyle = "Obsidian",
            ),
            StudioAccountCard(
                id = "card_kas_vena",
                bankName = "KAS VENA",
                cardType = "Debit",
                category = "Tunai",
                maskedNumber = "3134 •••• •••• 3134",
                cardHolder = "MADANIAH",
                expiry = "",
                balance = 0L,
                accentStyle = "Charcoal",
            ),
        )

        private fun seedPockets(): List<StudioPocket> = listOf(
            StudioPocket(
                id = "pkt_tim",
                name = "Fee Tim & Vendor",
                purpose = "Alokasi honor fotografer, MUA, videografer & vendor",
                linkedCardId = "card_jago",
                balance = 12_500_000L,
                targetAmount = 20_000_000L,
                colorKey = "violet",
                iconKey = "team",
            ),
            StudioPocket(
                id = "pkt_ops",
                name = "Operasional & Cetak",
                purpose = "Cetak album, frame, sewa alat, & iklan studio",
                linkedCardId = "card_jago",
                balance = 6_000_000L,
                targetAmount = 10_000_000L,
                colorKey = "amber",
                iconKey = "ops",
            ),
            StudioPocket(
                id = "pkt_kas",
                name = "Kas Harian Tunai",
                purpose = "Dana tunai lapangan, transport kru & kebutuhan mendadak",
                linkedCardId = "card_kas_vena",
                balance = 0L,
                targetAmount = 5_000_000L,
                colorKey = "emerald",
                iconKey = "cash",
            ),
            StudioPocket(
                id = "pkt_pajak",
                name = "Tabungan & Pajak Studio",
                purpose = "Cadangan laba bersih, upgrade kamera & pajak",
                linkedCardId = "card_jago",
                balance = 25_000_000L,
                targetAmount = 50_000_000L,
                colorKey = "obsidian",
                iconKey = "savings",
            ),
        )

        private fun seedTransactions(): List<StudioTransaction> = listOf(
            StudioTransaction(
                id = "trx_dp_aisyah",
                type = "Pemasukan",
                title = "DP 50% Akad & Resepsi Aisyah & Dimas",
                category = "DP / Uang Muka",
                amount = 5000000L,
                date = "12/15/2026",
                paymentMethod = "BANK JAGO",
                cardId = "card_jago",
                relatedOrderNumber = "W6974366431",
                notes = "Pembayaran termin pertama untuk mengunci tanggal 14 Feb 2027.",
            ),
            StudioTransaction(
                id = "trx_lunas_clarissa",
                type = "Pemasukan",
                title = "Pelunasan Intimate Wedding Clarissa & Kevin",
                category = "Pelunasan",
                amount = 9000000L,
                date = "12/12/2026",
                paymentMethod = "BANK JAGO",
                cardId = "card_jago",
                relatedOrderNumber = "W7105532890",
                notes = "Pelunasan penuh setelah potongan promo BUNDLING1JT.",
            ),
            StudioTransaction(
                id = "trx_fee_tim",
                type = "Pengeluaran",
                title = "Fee 2 Fotografer & Asisten",
                category = "Fee Tim & Freelance",
                amount = 2400000L,
                date = "12/12/2026",
                paymentMethod = "BANK JAGO · Fee Tim & Vendor",
                cardId = "card_jago",
                pocketId = "pkt_tim",
                relatedOrderNumber = "W7105532890",
                notes = "Honor tim liputan wedding & operator photobooth Surabaya.",
            ),
            StudioTransaction(
                id = "trx_cetak_album",
                type = "Pengeluaran",
                title = "Cetak Album Hardcover 30x30 & Kanvas",
                category = "Cetak Album & Frame",
                amount = 850000L,
                date = "12/13/2026",
                paymentMethod = "BANK JAGO · Operasional & Cetak",
                cardId = "card_jago",
                pocketId = "pkt_ops",
                relatedOrderNumber = "W7105532890",
                notes = "Vendor cetak lab foto + packaging kayu.",
            ),
            StudioTransaction(
                id = "trx_ads_des",
                type = "Pengeluaran",
                title = "Iklan Instagram & TikTok Ads Desember",
                category = "Marketing & Ads",
                amount = 600000L,
                date = "12/10/2026",
                paymentMethod = "BANK JAGO · Operasional & Cetak",
                cardId = "card_jago",
                pocketId = "pkt_ops",
                notes = "Kampanye promo early bird akhir tahun.",
            ),
            StudioTransaction(
                id = "trx_ops_studio",
                type = "Pengeluaran",
                title = "Perawatan Lensa & Listrik Studio",
                category = "Operasional & Listrik",
                amount = 450000L,
                date = "12/08/2026",
                paymentMethod = "KAS VENA",
                cardId = "card_kas_vena",
                notes = "Dry cabinet maintenance & token listrik bulanan.",
            ),
        )

        private fun seedLeads(): List<StudioLead> = listOf(
            StudioLead(
                id = "led_hana_fajar",
                name = "Hana & Fajar",
                phone = "081277665544",
                instagram = "@hanafajar",
                source = "Instagram",
                stage = "Penawaran",
                eventType = "Wedding",
                estimatedDate = "22/05/2027",
                city = "Jakarta Selatan",
                estimatedBudget = 12_500_000L,
                interestedPackage = "Wedding Standard 2027",
                followUpDate = "12/20/2026",
                notes = "Minta penawaran paket akad + resepsi + photobooth 3 jam.",
            ),
            StudioLead(
                id = "led_rania_bima",
                name = "Rania & Bima",
                phone = "081344556677",
                instagram = "@raniabima",
                source = "Website",
                stage = "Survey / Meet",
                eventType = "Pre-Wedding",
                estimatedDate = "10/03/2027",
                city = "Bandung",
                estimatedBudget = 6_000_000L,
                interestedPackage = "Pre-Wedding 2026",
                followUpDate = "12/18/2026",
                notes = "Survey lokasi outdoor Lembang minggu ini.",
            ),
            StudioLead(
                id = "led_farah_ilham",
                name = "Farah & Ilham",
                phone = "085611223344",
                instagram = "@farahilham",
                source = "WhatsApp",
                stage = "Baru",
                eventType = "Lamaran",
                estimatedDate = "18/02/2027",
                city = "Tangerang",
                estimatedBudget = 4_500_000L,
                interestedPackage = "Intimate Session",
                followUpDate = "12/16/2026",
                notes = "Tanya ketersediaan tanggal lamaran pagi & cetak album.",
            ),
        )
        private fun seedClients(): List<StudioClient> = listOf(
            StudioClient(
                id = "cli_aisyah",
                name = "Aisyah & Dimas",
                phone = "081234567890",
                email = "aisyah.dimas@example.com",
                instagram = "@aisyahdimas",
                role = "Pengantin Wanita",
                primaryEventName = "Akad & Resepsi Aisyah & Dimas",
                eventType = "Wedding",
                eventDate = "02/14/2027",
                city = "Jakarta",
                venueAddress = "Gedung Mulia, Jl. Gatot Subroto No. 1",
                homeAddress = "Jl. Mawar No. 5, RT 03/RW 02, Jakarta Pusat 10310",
                notes = "Tone warna hangat, fokus foto candid keluarga dan akad pagi.",
            ),
            StudioClient(
                id = "cli_nadia",
                name = "Nadia & Rizky",
                phone = "081398765432",
                email = "nadia.rizky@example.com",
                instagram = "@nadiarizky",
                role = "Langsung",
                primaryEventName = "Pre-Wedding Outdoor Nadia & Rizky",
                eventType = "Pre-Wedding",
                eventDate = "01/20/2027",
                city = "Bandung",
                venueAddress = "Lembang Pine Forest & Studio Kala",
                homeAddress = "Jl. Setiabudi No. 48, Bandung 40141",
                notes = "Membawa 2 gaun outdoor, butuh asisten tambahan.",
            ),
            StudioClient(
                id = "cli_clarissa",
                name = "Clarissa & Kevin",
                phone = "081122334455",
                email = "clarissa.k@example.com",
                instagram = "@clarissakevin",
                role = "Wedding Organizer",
                primaryEventName = "Intimate Wedding Clarissa & Kevin",
                eventType = "Intimate Wedding",
                eventDate = "03/08/2027",
                city = "Surabaya",
                venueAddress = "Glasshouse Pavilion, Surabaya Barat",
                homeAddress = "Perumahan Graha Famili Blok C-12, Surabaya",
                notes = "Request album cetak hardcover 30x30cm dikirim ke rumah.",
            ),
        )

        private fun seedPackages(): List<StudioPackage> = listOf(
            // --- KATEGORI: PAKET 2026 ---
            StudioPackage(
                id = "pkg_2026_prewed",
                name = "Pre-Wedding Gold 2026",
                tagline = "PAKET 2026 · PRE-WEDDING GOLD",
                category = "Paket 2026",
                duration = "Max. 6 hours",
                badgeLabel = "Paling diminati",
                stock = 8L,
                description = "Sesi foto pre-wedding outdoor & studio harga rilis 2026 dengan arahan gaya profesional dan cetak kanvas.",
                inclusions = listOf(
                    "1 Fotografer Utama",
                    "1 Asisten & Lighting",
                    "80 Foto Edit Tone Premium",
                    "2 Cetak Kanvas 40x60cm",
                ),
                price = 4500000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_26_pw_half", "Half Day (4 Jam)", "4 hours", 3800000L),
                    com.example.data.model.PackagePriceOption("opt_26_pw_full", "Gold Standard (6 Jam)", "Max. 6 hours", 4500000L),
                ),
                imageUri = "preset:studio",
            ),
            StudioPackage(
                id = "pkg_2026_wedding",
                name = "Wedding Standard 2026",
                tagline = "PAKET 2026 · HALF DAY",
                category = "Paket 2026",
                duration = "Max. 6 hours",
                badgeLabel = "Best Seller",
                stock = 5L,
                description = "Dokumentasi akad atau pemberkatan hingga resepsi setengah hari dengan tarif standar 2026.",
                inclusions = listOf(
                    "2 Fotografer",
                    "1 Operator & 1 Asisten",
                    "1 Album Kolase Eksklusif",
                    "Semua File Resolusi Tinggi",
                ),
                price = 6500000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_26_wd_std", "Half Day (6 Jam)", "Max. 6 hours", 6500000L),
                    com.example.data.model.PackagePriceOption("opt_26_wd_full", "Full Day (10 Jam)", "Max. 10 hours", 9200000L),
                ),
                imageUri = "preset:wedding",
            ),
            StudioPackage(
                id = "pkg_2026_platinum",
                name = "Platinum Full Day 2026",
                tagline = "PAKET 2026 · PLATINUM",
                category = "Paket 2026",
                duration = "Max. 12 hours",
                badgeLabel = "Eksklusif",
                stock = 3L,
                description = "Liputan menyeluruh dari persiapan pagi hingga resepsi malam lengkap dengan tim sinematik.",
                inclusions = listOf(
                    "2 Fotografer + 2 Videografer",
                    "Same Day Edit & Teaser Reel",
                    "2 Album Hardcover 30x30cm",
                    "Galeri Online & Flashdisk Kayu",
                ),
                price = 12500000L,
                imageUri = "preset:metallic",
            ),

            // --- KATEGORI: PAKET 2027 ---
            StudioPackage(
                id = "pkg_2027_prewed",
                name = "Pre-Wedding Gold 2027",
                tagline = "PAKET 2027 · PRE-WEDDING EDITORIAL",
                category = "Paket 2027",
                duration = "Max. 7 hours",
                badgeLabel = "Baru",
                stock = 10L,
                description = "Paket Pre-Wedding 2027 dengan tambahan durasi sesi, 100 foto edit editorial, dan frame kayu premium.",
                inclusions = listOf(
                    "1 Fotografer Editorial + 1 Director",
                    "100 Foto Edit Color Grading 2027",
                    "2 Cetak Frame Kayu 50x70cm",
                    "Video Teaser Vertikal 45 Detik",
                ),
                price = 5400000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_27_pw_studio", "Studio Only (4 Jam)", "4 hours", 4400000L),
                    com.example.data.model.PackagePriceOption("opt_27_pw_gold", "Editorial Outdoor (7 Jam)", "Max. 7 hours", 5400000L),
                ),
                imageUri = "preset:studio",
            ),
            StudioPackage(
                id = "pkg_2027_wedding",
                name = "Wedding Signature 2027",
                tagline = "PAKET 2027 · SIGNATURE",
                category = "Paket 2027",
                duration = "Max. 8 hours",
                badgeLabel = "Best Seller",
                stock = 6L,
                description = "Tarif resmi musim 2027 dengan durasi lebih panjang, 2 fotografer + 1 videografer, serta album custom linen.",
                inclusions = listOf(
                    "2 Fotografer + 1 Videografer",
                    "1 Asisten Lighting",
                    "1 Album Linen 30x30cm (40 Hal)",
                    "Highlight Video 3 Menit",
                ),
                price = 8200000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_27_wd_sig", "Signature (8 Jam)", "Max. 8 hours", 8200000L),
                    com.example.data.model.PackagePriceOption("opt_27_wd_roy", "Royal Full Day (12 Jam)", "Max. 12 hours", 14500000L),
                ),
                imageUri = "preset:wedding",
            ),

            // --- KATEGORI: PAKET INTIMATE ---
            StudioPackage(
                id = "pkg_intimate_akad",
                name = "Intimate Akad & Garden",
                tagline = "PAKET INTIMATE · AKAD / PEMBERKATAN",
                category = "Paket Intimate",
                duration = "Max. 4 hours",
                badgeLabel = "Hemat",
                stock = 9L,
                description = "Dirancang khusus untuk acara intim bersama keluarga inti dengan liputan candid natural dan pengiriman cepat.",
                inclusions = listOf(
                    "1 Fotografer Senior",
                    "1 Asisten Teknis",
                    "60 Foto Edit (Kirim H+3)",
                    "Galeri Online Privat",
                ),
                price = 3200000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_int_akad", "Akad 3 Jam", "Max. 3 hours", 2800000L),
                    com.example.data.model.PackagePriceOption("opt_int_garden", "Akad + Ramah Tamah 4 Jam", "Max. 4 hours", 3200000L),
                ),
                imageUri = "preset:wedding",
            ),
            StudioPackage(
                id = "pkg_intimate_dinner",
                name = "Intimate Dinner & Micro Wedding",
                tagline = "PAKET INTIMATE · MICRO WEDDING",
                category = "Paket Intimate",
                duration = "Max. 5 hours",
                badgeLabel = "Paling diminati",
                stock = 7L,
                description = "Paket lengkap untuk intimate dinner 30–80 tamu, sudah termasuk foto, video pendek, dan cetak album mini.",
                inclusions = listOf(
                    "2 Fotografer + 1 Content Creator",
                    "150 Foto Edit Tone Hangat",
                    "1 Mini Hardcover Album 20x20cm",
                    "1 Reel Cinematic 60 Detik",
                ),
                price = 4900000L,
                imageUri = "preset:studio",
            ),
            StudioPackage(
                id = "pkg_intimate_photobooth",
                name = "Photobooth Unlimited",
                tagline = "PAKET INTIMATE · EVENT BOOTH",
                category = "Paket Intimate",
                duration = "Max. 4 hours",
                badgeLabel = "Eksklusif",
                stock = 12L,
                description = "Booth foto instan untuk intimate reception dengan cetakan 4R tanpa batas dan desain frame kustom.",
                inclusions = listOf(
                    "1 Operator",
                    "1 Asisten",
                    "Unlimited Print 4R",
                    "Softcopy QR Instan",
                ),
                price = 3500000L,
                priceOptions = listOf(
                    com.example.data.model.PackagePriceOption("opt_pb_2h", "Express 2 Jam", "Max. 2 hours", 2500000L),
                    com.example.data.model.PackagePriceOption("opt_pb_4h", "Unlimited 4 Jam", "Max. 4 hours", 3500000L),
                ),
                imageUri = "preset:photobooth",
            ),
        )

        private fun seedPromos(): List<StudioPromo> = listOf(
            StudioPromo(
                id = "prm_earlybird",
                code = "EARLYBIRD",
                title = "Promo Booking Awal H-90",
                discountAmount = 500000L,
                active = true,
                description = "Potongan langsung Rp 500.000 untuk pemesanan minimal 3 bulan sebelum hari acara.",
            ),
            StudioPromo(
                id = "prm_bundling",
                code = "BUNDLING1JT",
                title = "Bundling Pre-Wedding + Wedding",
                discountAmount = 1000000L,
                active = true,
                description = "Hemat Rp 1.000.000 saat mengambil paket Pre-Wedding dan Wedding bersamaan.",
            ),
            StudioPromo(
                id = "prm_akad",
                code = "AKADHEMAT",
                title = "Promo Akad Intimate",
                discountAmount = 300000L,
                active = false,
                description = "Diskon khusus sesi akad pagi hari kerja (Senin–Kamis).",
            ),
        )

        private fun seedOrders(): List<StudioOrder> = listOf(
            StudioOrder(
                id = "ord_aisyah",
                orderNumber = "W6974366431",
                orderDate = "12/15/2026",
                status = "DP Terbayar",
                subtotal = 11000000L,
                items = listOf(
                    "PRE-WEDDING PHOTO · HALF DAY",
                    "WEDDING STANDARD · Half day",
                ),
                assignedTeamIds = listOf("tm_bima", "tm_nadine"),
                clientId = "cli_aisyah",
                brideName = "Aisyah & Dimas",
                brideType = "Pengantin Wanita",
                phone = "081234567890",
                email = "aisyah.dimas@example.com",
                instagram = "@aisyahdimas",
                eventName = "Akad & Resepsi Aisyah & Dimas",
                eventType = "Wedding",
                eventDate = "02/14/2027",
                city = "Jakarta",
                venueAddress = "Gedung Mulia, Jl. Gatot Subroto No. 1",
                homeAddress = "Jl. Mawar No. 5, RT 03/RW 02, Jakarta Pusat 10310",
                promoCode = "BUNDLING1JT",
                promoDiscount = 1000000L,
                settlementReceived = 5000000L,
                settlementDate = "12/15/2026",
            ),
            StudioOrder(
                id = "ord_nadia",
                orderNumber = "W4829104472",
                orderDate = "12/14/2026",
                status = "Menunggu",
                subtotal = 4500000L,
                items = listOf(
                    "Pre-Wedding Gold · Max. 6 hours",
                ),
                assignedTeamIds = listOf("tm_bima"),
                clientId = "cli_nadia",
                brideName = "Nadia & Rizky",
                brideType = "Langsung",
                phone = "081398765432",
                email = "nadia.rizky@example.com",
                instagram = "@nadiarizky",
                eventName = "Pre-Wedding Outdoor Nadia & Rizky",
                eventType = "Pre-Wedding",
                eventDate = "01/20/2027",
                city = "Bandung",
                venueAddress = "Lembang Pine Forest & Studio Kala",
                homeAddress = "Jl. Setiabudi No. 48, Bandung 40141",
                promoCode = "EARLYBIRD",
                promoDiscount = 500000L,
                settlementReceived = 0L,
                settlementDate = "",
            ),
            StudioOrder(
                id = "ord_clarissa",
                orderNumber = "W7105532890",
                orderDate = "12/10/2026",
                status = "Lunas",
                subtotal = 10000000L,
                items = listOf(
                    "Wedding Standard · Max. 6 hours",
                    "Photobooth Unlimited · Max. 4 hours",
                ),
                assignedTeamIds = listOf("tm_bima", "tm_rafi", "tm_flora"),
                clientId = "cli_clarissa",
                brideName = "Clarissa & Kevin",
                brideType = "Wedding Organizer",
                phone = "081122334455",
                email = "clarissa.k@example.com",
                instagram = "@clarissakevin",
                eventName = "Intimate Wedding Clarissa & Kevin",
                eventType = "Intimate Wedding",
                eventDate = "03/08/2027",
                city = "Surabaya",
                venueAddress = "Glasshouse Pavilion, Surabaya Barat",
                homeAddress = "Perumahan Graha Famili Blok C-12, Surabaya",
                promoCode = "BUNDLING1JT",
                promoDiscount = 1000000L,
                settlementReceived = 9000000L,
                settlementDate = "12/12/2026",
            ),
        )

        private fun seedTeamMembers(): List<StudioTeamMember> = listOf(
            StudioTeamMember(
                id = "tm_bima",
                name = "Bima Pratama",
                role = "Lead Photographer",
                email = "bima@kalastudio.id",
                phone = "081277001122",
                defaultFee = 1200000L,
                bankAccount = "BCA 6840112233",
                category = "Tim Internal",
                notes = "Fotografer utama untuk akad, resepsi, dan pre-wedding editorial.",
            ),
            StudioTeamMember(
                id = "tm_nadine",
                name = "Nadine Putri",
                role = "Make-Up Artist",
                email = "nadine.mua@gmail.com",
                phone = "081388119922",
                defaultFee = 1800000L,
                bankAccount = "Mandiri 12400998877",
                category = "Freelance",
                notes = "Spesialis look natural glowing & hijab do akad.",
            ),
            StudioTeamMember(
                id = "tm_rafi",
                name = "Rafi Alamsyah",
                role = "Videographer & Editor",
                email = "rafi@kalastudio.id",
                phone = "081566778899",
                defaultFee = 1100000L,
                bankAccount = "BCA 6840554433",
                category = "Karyawan",
                notes = "Liputan sinematik + same day edit teaser 60 detik.",
            ),
            StudioTeamMember(
                id = "tm_flora",
                name = "Flora & Co Decor",
                role = "Dekorator",
                email = "hello@floradecor.id",
                phone = "081122993344",
                defaultFee = 3500000L,
                bankAccount = "BCA 8820114455 a.n. CV Flora",
                category = "Vendor",
                notes = "Vendor dekorasi intimate garden & backdrop pelaminan.",
            ),
            StudioTeamMember(
                id = "tm_svara",
                name = "Svara Acoustic",
                role = "Musisi",
                email = "booking@svaramusic.id",
                phone = "081744556677",
                defaultFee = 2200000L,
                bankAccount = "Mandiri 13300445566",
                category = "Vendor",
                notes = "Trio akustik (vokal, gitar, saksofon) untuk resepsi & intimate dinner.",
            ),
        )

        private fun seedTeamPayments(): List<StudioTeamPayment> = listOf(
            StudioTeamPayment(
                id = "tp_01",
                memberId = "tm_bima",
                memberName = "Bima Pratama",
                memberRole = "Lead Photographer",
                memberCategory = "Tim Internal",
                orderId = "ord_clarissa",
                orderNumber = "W7105532890",
                eventName = "Intimate Wedding Clarissa & Kevin",
                eventDate = "03/08/2027",
                amount = 1200000L,
                status = "Lunas",
                paymentMethod = "BANK JAGO · Fee Tim & Vendor",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
                bankAccount = "BCA 6840112233",
                paidDate = "12/12/2026",
                notes = "Honor fotografer liputan intimate wedding Surabaya.",
            ),
            StudioTeamPayment(
                id = "tp_02",
                memberId = "tm_rafi",
                memberName = "Rafi Alamsyah",
                memberRole = "Videographer & Editor",
                memberCategory = "Karyawan",
                orderId = "ord_clarissa",
                orderNumber = "W7105532890",
                eventName = "Intimate Wedding Clarissa & Kevin",
                eventDate = "03/08/2027",
                amount = 1200000L,
                status = "Lunas",
                paymentMethod = "BANK JAGO · Fee Tim & Vendor",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
                bankAccount = "BCA 6840554433",
                paidDate = "12/12/2026",
                notes = "Disesuaikan +Rp 100rb untuk bonus Same Day Edit.",
            ),
            StudioTeamPayment(
                id = "tp_03",
                memberId = "tm_bima",
                memberName = "Bima Pratama",
                memberRole = "Lead Photographer",
                memberCategory = "Tim Internal",
                orderId = "ord_aisyah",
                orderNumber = "W6974366431",
                eventName = "Akad & Resepsi Aisyah & Dimas",
                eventDate = "02/14/2027",
                amount = 1200000L,
                status = "Belum Dibayar",
                paymentMethod = "BANK JAGO · Fee Tim & Vendor",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
                bankAccount = "BCA 6840112233",
                notes = "Jadwal honor untuk akad & resepsi Gedung Mulia.",
            ),
            StudioTeamPayment(
                id = "tp_04",
                memberId = "tm_nadine",
                memberName = "Nadine Putri",
                memberRole = "Make-Up Artist",
                memberCategory = "Freelance",
                orderId = "ord_aisyah",
                orderNumber = "W6974366431",
                eventName = "Akad & Resepsi Aisyah & Dimas",
                eventDate = "02/14/2027",
                amount = 1950000L,
                status = "Belum Dibayar",
                paymentMethod = "BANK JAGO · Fee Tim & Vendor",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
                bankAccount = "Mandiri 12400998877",
                notes = "Honor MUA pengantin + 1 retouch resepsi.",
            ),
        )

        private fun seedChatTemplates(): List<StudioChatTemplate> = listOf(
            StudioChatTemplate(
                id = "tpl_katalog_awal",
                title = "Sapaan Awal & Share Link Paket Publik",
                category = "Katalog Paket",
                includePackageLink = true,
                includeInquiryLink = true,
                body = """Halo Kak {nama_klien}! 👋
Terima kasih sudah menghubungi *{brand}*.

Berikut link katalog paket foto & wedding terbaru kami lengkap dengan rincian durasi, hasil cetak, dan variasi harga:
🔗 {link_paket}

Untuk cek ketersediaan tanggal acara Kakak, silakan isi singkat form inquiry kami di sini ya:
📝 {link_form}

Kalau ada konsep khusus atau mau tanya paket yang paling pas, langsung balas chat ini saja ya Kak ✨""",
            ),
            StudioChatTemplate(
                id = "tpl_paket_spesifik",
                title = "Penawaran Paket Spesifik + Harga",
                category = "Katalog Paket",
                includePackageLink = true,
                includeInquiryLink = false,
                body = """Halo Kak {nama_klien}, sesuai diskusi kita sebelumnya, ini detail paket *{nama_paket}* dari *{brand}* 📸

• Estimasi investasi: *{harga_paket}*
• Durasi liputan: {durasi_paket}

Detail lengkap benefit & hasil cetak bisa langsung Kakak lihat di halaman paket publik kami:
🔗 {link_paket}

Tanggal favorit cepat terisi—kabari kami ya kalau mau kami hold tanggalnya dulu 🙏""",
            ),
            StudioChatTemplate(
                id = "tpl_followup_hangat",
                title = "Follow-Up Ramah Cek Tanggal",
                category = "Follow-Up",
                includePackageLink = true,
                includeInquiryLink = false,
                body = """Halo Kak {nama_klien}, apa kabar? 😊
Kami dari *{brand}* mau izin follow-up terkait rencana acara Kakak.

Apakah sudah sempat lihat katalog paket terbaru kami di link berikut?
🔗 {link_paket}

Jika tanggal acaranya sudah fix, kabari kami ya agar tim bisa cek slot fotografer dan siapkan penawaran terbaiknya ✨""",
            ),
            StudioChatTemplate(
                id = "tpl_promo_bundling",
                title = "Share Promo & Bundling Aktif",
                category = "Promo",
                includePackageLink = true,
                includeInquiryLink = true,
                body = """Halo Kak {nama_klien}! ✨
Kabar baik dari *{brand}* — saat ini masih tersedia promo *{kode_promo}* dengan potongan *{diskon_promo}* untuk booking minggu ini!

Cek semua pilihan paketnya di katalog publik kami:
🔗 {link_paket}

Atau langsung amankan jadwal Kakak lewat form inquiry ini:
📝 {link_form}""",
            ),
            StudioChatTemplate(
                id = "tpl_form_inquiry",
                title = "Kirim Link Form Inquiry Publik",
                category = "Form Inquiry",
                includePackageLink = false,
                includeInquiryLink = true,
                body = """Halo Kak {nama_klien} 👋
Supaya kami bisa bantu cek jadwal tim *{brand}* dan rekomendasikan paket yang tepat, mohon bantuannya untuk mengisi form inquiry singkat berikut ya:

📝 {link_form}

Isinya cepat kok (Nama, WhatsApp, Kategori Acara, Lokasi & Tanggal Acara). Setelah terisi, tim kami akan segera kirimkan penawaran lengkapnya 😊""",
            ),
            StudioChatTemplate(
                id = "tpl_katalog_meet",
                title = "Undangan Konsultasi / Meeting Konsep",
                category = "Follow-Up",
                includePackageLink = true,
                includeInquiryLink = false,
                body = """Halo Kak {nama_klien} ✨
Biar makin yakin dengan konsep dokumentasi acaranya nanti, yuk ngobrol santai bareng tim *{brand}* (bisa via Zoom / ketemu di studio).

Sambil pilih-pilih jadwal, Kakak bisa lihat referensi paket lengkap kami di sini:
🔗 {link_paket}

Kira-kira Kakak longgar hari apa untuk diskusi singkat 15 menit? 😊""",
            ),
        )
    }
}
