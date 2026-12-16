package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.OrderAdditionalFee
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
import com.example.data.repository.StudioLocalStore
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class StudioViewModel(
    private val repository: StudioRepository = StudioRepository(),
) : ViewModel() {

    val ordersState: StateFlow<UiState<List<StudioOrder>>> =
        repository.observeOrders().toUiState("pesanan")

    val clientsState: StateFlow<UiState<List<StudioClient>>> =
        repository.observeClients().toUiState("klien")

    val packagesState: StateFlow<UiState<List<StudioPackage>>> =
        repository.observePackages().toUiState("paket")

    val promosState: StateFlow<UiState<List<StudioPromo>>> =
        repository.observePromos().toUiState("promo")

    val leadsState: StateFlow<UiState<List<StudioLead>>> =
        repository.observeLeads().toUiState("leads")

    val profileState: StateFlow<StudioProfile> =
        repository.observeProfile().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StudioProfile(),
        )

    val cardsState: StateFlow<UiState<List<StudioAccountCard>>> =
        repository.observeCards().toUiState("kartu bank & tunai")

    val pocketsState: StateFlow<UiState<List<StudioPocket>>> =
        repository.observePockets().toUiState("kantong keuangan")

    val transactionsState: StateFlow<UiState<List<StudioTransaction>>> =
        repository.observeTransactions().toUiState("keuangan")

    val teamMembersState: StateFlow<UiState<List<StudioTeamMember>>> =
        repository.observeTeamMembers().toUiState("tim & vendor")

    val teamPaymentsState: StateFlow<UiState<List<StudioTeamPayment>>> =
        repository.observeTeamPayments().toUiState("pembayaran tim")

    val chatTemplatesState: StateFlow<UiState<List<StudioChatTemplate>>> =
        repository.observeChatTemplates().toUiState("template chat")

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun resetMockData() {
        repository.resetMockData()
        _feedbackMessage.value = "Data contoh lokal berhasil dimuat ulang."
    }

    private fun <T> Flow<List<T>>.toUiState(label: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                emit(UiState.Error(error.message ?: "Gagal memuat data $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    fun saveCard(card: StudioAccountCard, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveCard(card)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (card.id.isBlank()) {
                    "Kartu ${card.bankName.uppercase()} berhasil ditambahkan."
                } else {
                    "Data kartu ${card.bankName.uppercase()} diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan kartu."
            }
        }
    }

    fun deleteCard(cardId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteCard(cardId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Kartu dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus kartu."
            }
        }
    }

    fun savePocket(pocket: StudioPocket, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePocket(pocket)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (pocket.id.isBlank()) {
                    "Kantong ${pocket.name} berhasil dibuat."
                } else {
                    "Kantong ${pocket.name} diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan kantong."
            }
        }
    }

    fun deletePocket(pocketId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deletePocket(pocketId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Kantong dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus kantong."
            }
        }
    }

    fun transferFunds(
        fromIsPocket: Boolean,
        fromId: String,
        toIsPocket: Boolean,
        toId: String,
        amount: Long,
        notes: String = "",
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.transferFunds(
                fromIsPocket = fromIsPocket,
                fromId = fromId,
                toIsPocket = toIsPocket,
                toId = toId,
                amount = amount,
                notes = notes,
            )
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pemindahan dana berhasil tercatat & saldo terbarui."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memindahkan dana."
            }
        }
    }

    fun saveOrder(
        order: StudioOrder,
        syncPaymentCardId: String = "",
        syncPaymentPocketId: String = "",
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveOrder(order, syncPaymentCardId, syncPaymentPocketId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (order.id.isBlank()) {
                    "Pesanan ${order.orderNumber} berhasil disimpan."
                } else {
                    "Perubahan pesanan ${order.orderNumber} disimpan."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan pesanan."
            }
        }
    }

    fun updateOrderPayment(
        orderId: String,
        status: String,
        settlementReceived: Long,
        settlementDate: String,
        settlementProofUri: String,
        cardId: String = "",
        pocketId: String = "",
        syncToFinance: Boolean = false,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateOrderStatusAndPayment(
                orderId = orderId,
                status = status,
                settlementReceived = settlementReceived,
                settlementDate = settlementDate,
                settlementProofUri = settlementProofUri,
                cardId = cardId,
                pocketId = pocketId,
                syncToFinance = syncToFinance,
            )
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (syncToFinance && (cardId.isNotBlank() || pocketId.isNotBlank())) {
                    "Pelunasan diperbarui & saldo kartu/keuangan tersinkron."
                } else {
                    "Status & pelunasan berhasil diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memperbarui pembayaran."
            }
        }
    }

    fun updateOrderAssignedTeam(
        orderId: String,
        teamMemberIds: List<String>,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateOrderAssignedTeam(orderId, teamMemberIds)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Penugasan Tim & Vendor acara diperbarui."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memperbarui tim acara."
            }
        }
    }

    fun updateOrderAdditionalFees(
        orderId: String,
        additionalFees: List<OrderAdditionalFee>,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateOrderAdditionalFees(orderId, additionalFees)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Biaya tambahan / package berhasil diperbarui."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memperbarui biaya tambahan."
            }
        }
    }

    fun deleteOrder(orderId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteOrder(orderId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pesanan dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus pesanan."
            }
        }
    }

    fun saveClient(client: StudioClient, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveClient(client)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Profil klien ${client.name} berhasil disimpan."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan klien."
            }
        }
    }

    fun deleteClient(clientId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteClient(clientId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Data klien dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus klien."
            }
        }
    }

    fun savePackage(pkg: StudioPackage, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePackage(pkg)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Paket ${pkg.name} berhasil disimpan."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan paket."
            }
        }
    }

    fun deletePackage(packageId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deletePackage(packageId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Paket dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus paket."
            }
        }
    }

    fun savePromo(promo: StudioPromo, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePromo(promo)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Kode promo ${promo.code.uppercase()} berhasil disimpan."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan promo."
            }
        }
    }

    fun togglePromo(promoId: String, active: Boolean) {
        viewModelScope.launch {
            val result = repository.togglePromoActive(promoId, active)
            result.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal mengubah status promo."
            }
        }
    }

    fun deletePromo(promoId: String) {
        viewModelScope.launch {
            val result = repository.deletePromo(promoId)
            result.onSuccess {
                _feedbackMessage.value = "Promo dihapus."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus promo."
            }
        }
    }

    fun saveLead(lead: StudioLead, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveLead(lead)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (lead.id.isBlank()) {
                    "Prospek ${lead.name} berhasil ditambahkan."
                } else {
                    "Data prospek ${lead.name} diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan data prospek."
            }
        }
    }

    fun updateLeadStage(leadId: String, stage: String) {
        viewModelScope.launch {
            val result = repository.updateLeadStage(leadId, stage)
            result.onSuccess {
                _feedbackMessage.value = "Tahap prospek diubah ke $stage."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memperbarui tahap prospek."
            }
        }
    }

    fun deleteLead(leadId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteLead(leadId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Prospek dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus prospek."
            }
        }
    }

    fun convertLeadToClientAndOrder(lead: StudioLead, onReadyClient: (StudioClient) -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.convertLeadToClient(lead)
            _isSaving.value = false
            result.onSuccess { createdClient ->
                _feedbackMessage.value = "${lead.name} dikonversi ke Klien & tahap Deal."
                onReadyClient(createdClient)
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal mengonversi prospek."
            }
        }
    }

    fun saveProfile(profile: StudioProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveProfile(profile)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Profil studio berhasil disimpan."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan profil."
            }
        }
    }

    fun saveTransaction(tx: StudioTransaction, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveTransaction(tx)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (tx.id.isBlank()) {
                    "${tx.type} berhasil dicatat."
                } else {
                    "Transaksi diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan transaksi."
            }
        }
    }

    fun deleteTransaction(txId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteTransaction(txId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Transaksi dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus transaksi."
            }
        }
    }

    fun saveTeamMember(member: StudioTeamMember, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveTeamMember(member)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (member.id.isBlank()) {
                    "${member.name} ditambahkan ke Tim & Vendor."
                } else {
                    "Data ${member.name} diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan data Tim / Vendor."
            }
        }
    }

    fun deleteTeamMember(memberId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteTeamMember(memberId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Data Tim / Vendor dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus Tim / Vendor."
            }
        }
    }

    fun saveTeamPayment(
        payment: StudioTeamPayment,
        syncExpenseToFinance: Boolean = false,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveTeamPayment(payment, syncExpenseToFinance)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (payment.status == "Lunas" && syncExpenseToFinance) {
                    "Honor ${payment.memberName} lunas & tercatat di Keuangan."
                } else if (payment.status == "Lunas") {
                    "Pembayaran honor ${payment.memberName} ditandai Lunas."
                } else {
                    "Jadwal pembayaran honor ${payment.memberName} disimpan."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan pembayaran tim."
            }
        }
    }

    fun deleteTeamPayment(paymentId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteTeamPayment(paymentId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Catatan pembayaran tim dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus pembayaran tim."
            }
        }
    }

    fun submitPublicInquiry(lead: StudioLead, onSuccess: (StudioLead) -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val normalizedLead = lead.copy(
                id = "",
                stage = "Baru",
            )
            val result = repository.saveLead(normalizedLead)
            _isSaving.value = false
            result.onSuccess { newId ->
                val saved = normalizedLead.copy(id = newId)
                _feedbackMessage.value = "Inquiry dari ${saved.name} berhasil masuk ke Leads!"
                onSuccess(saved)
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal mengirim inquiry."
            }
        }
    }

    fun saveChatTemplate(template: StudioChatTemplate, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveChatTemplate(template)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (template.id.isBlank()) {
                    "Template chat \"${template.title}\" ditambahkan."
                } else {
                    "Template chat \"${template.title}\" diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan template chat."
            }
        }
    }

    fun deleteChatTemplate(templateId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteChatTemplate(templateId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Template chat dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus template chat."
            }
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudioViewModel(
                        repository = StudioRepository(StudioLocalStore(appContext)),
                    ) as T
                }
            }
        }
    }
}
