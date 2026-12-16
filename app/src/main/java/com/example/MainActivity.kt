package com.example

import android.content.Intent
import android.net.Uri
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.StudioClient
import com.example.data.model.StudioLead
import com.example.data.model.StudioOrder
import com.example.data.model.StudioPackage
import com.example.data.model.StudioPromo
import com.example.data.model.StudioTeamMember
import com.example.data.model.StudioTransaction
import com.example.ui.components.NeoBottomNavBar
import com.example.ui.components.NeoNotificationSnackbar
import com.example.ui.components.NeoSidebarNavigation
import com.example.ui.components.StudioTab
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ClientDetailScreen
import com.example.ui.screens.ClientFormScreen
import com.example.ui.screens.ClientsListScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.InvoiceDocumentScreen
import com.example.ui.screens.LeadDetailScreen
import com.example.ui.screens.LeadFormScreen
import com.example.ui.screens.LeadsListScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrderFormScreen
import com.example.ui.screens.OrdersDashboardScreen
import com.example.ui.screens.PackageDetailScreen
import com.example.ui.screens.PackageFormScreen
import com.example.ui.screens.PackagesCatalogScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PromoFormScreen
import com.example.ui.screens.PromosScreen
import com.example.ui.screens.PublicInquiryFormScreen
import com.example.ui.screens.PublicPackagesCatalogScreen
import com.example.ui.screens.ShareTemplatesScreen
import com.example.ui.screens.TeamDashboardScreen
import com.example.ui.screens.TeamMemberDetailScreen
import com.example.ui.screens.TeamMemberFormScreen
import com.example.ui.screens.TransactionFormScreen
import com.example.ui.theme.KalaStudioTheme
import com.example.ui.viewmodel.StudioViewModel
import com.example.ui.viewmodel.UiState

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        pendingDeepLinkUri = intent?.data
        setContent {
            val viewModel: StudioViewModel = viewModel(
                factory = StudioViewModel.factory(applicationContext)
            )

            KalaStudioTheme(darkTheme = false) {
                StudioAppShell(
                    viewModel = viewModel,
                    deepLinkUri = pendingDeepLinkUri,
                    onDeepLinkConsumed = { pendingDeepLinkUri = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLinkUri = intent.data
    }
}

private sealed interface StudioRoute {
    data object MainTabs : StudioRoute
    data object Profile : StudioRoute
    data object Promos : StudioRoute
    data object Finance : StudioRoute
    data object Team : StudioRoute
    data class TeamMemberDetail(val memberId: String) : StudioRoute
    data class TeamMemberForm(val editingMember: StudioTeamMember? = null) : StudioRoute
    data class TransactionForm(
        val editingTransaction: StudioTransaction? = null,
        val defaultType: String = "Pemasukan",
        val defaultCardId: String = "",
        val defaultPocketId: String = "",
    ) : StudioRoute
    data class OrderDetail(val orderId: String) : StudioRoute
    data class InvoicePreview(val orderId: String) : StudioRoute
    data class OrderForm(
        val editingOrder: StudioOrder? = null,
        val preselectedPackage: StudioPackage? = null,
        val preselectedClient: StudioClient? = null,
        val preselectedEventDate: String? = null,
    ) : StudioRoute

    data class LeadDetail(val leadId: String) : StudioRoute
    data class LeadForm(val editingLead: StudioLead? = null) : StudioRoute
    data class ClientDetail(val clientId: String) : StudioRoute
    data class ClientForm(val editingClient: StudioClient? = null) : StudioRoute
    data class PackageDetail(val packageId: String) : StudioRoute
    data class PackageForm(
        val editingPackage: StudioPackage? = null,
        val isCustomMode: Boolean = false,
    ) : StudioRoute
    data class PromoForm(val editingPromo: StudioPromo? = null) : StudioRoute
    data class PublicInquiryForm(val initialDraft: StudioLead? = null) : StudioRoute
    data object PublicPackagesCatalog : StudioRoute
    data class ShareTemplates(
        val initialPackageId: String? = null,
        val initialLeadId: String? = null,
    ) : StudioRoute
}

@Composable
fun StudioAppShell(
    viewModel: StudioViewModel = viewModel(),
    deepLinkUri: Uri? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val clientsState by viewModel.clientsState.collectAsStateWithLifecycle()
    val packagesState by viewModel.packagesState.collectAsStateWithLifecycle()
    val promosState by viewModel.promosState.collectAsStateWithLifecycle()
    val leadsState by viewModel.leadsState.collectAsStateWithLifecycle()
    val cardsState by viewModel.cardsState.collectAsStateWithLifecycle()
    val pocketsState by viewModel.pocketsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val teamMembersState by viewModel.teamMembersState.collectAsStateWithLifecycle()
    val teamPaymentsState by viewModel.teamPaymentsState.collectAsStateWithLifecycle()
    val chatTemplatesState by viewModel.chatTemplatesState.collectAsStateWithLifecycle()
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()
    val packages = (packagesState as? UiState.Success)?.data.orEmpty()
    val promos = (promosState as? UiState.Success)?.data.orEmpty()
    val leads = (leadsState as? UiState.Success)?.data.orEmpty()
    val cards = (cardsState as? UiState.Success)?.data.orEmpty()
    val pockets = (pocketsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val teamMembers = (teamMembersState as? UiState.Success)?.data.orEmpty()
    val teamPayments = (teamPaymentsState as? UiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(StudioTab.DASHBOARD) }
    var route by remember { mutableStateOf<StudioRoute>(StudioRoute.MainTabs) }
    var amountsHidden by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(deepLinkUri) {
        val uri = deepLinkUri ?: return@LaunchedEffect
        val isInquiryLink = (uri.scheme == "kalastudio" && uri.host == "inquiry") ||
            uri.path?.contains("inquiry", ignoreCase = true) == true
        val isPackagesLink = (uri.scheme == "kalastudio" && uri.host == "paket") ||
            uri.path?.contains("paket", ignoreCase = true) == true
        when {
            isInquiryLink -> {
                val hasPrefill = listOf("name", "phone", "eventType", "source", "city", "date", "pkg", "notes")
                    .any { !uri.getQueryParameter(it).isNullOrBlank() }
                val draft = if (hasPrefill) {
                    StudioLead(
                        name = uri.getQueryParameter("name").orEmpty(),
                        phone = uri.getQueryParameter("phone").orEmpty(),
                        eventType = uri.getQueryParameter("eventType")?.ifBlank { "Wedding" } ?: "Wedding",
                        source = uri.getQueryParameter("source")?.ifBlank { "Website" } ?: "Website",
                        city = uri.getQueryParameter("city").orEmpty(),
                        estimatedDate = uri.getQueryParameter("date").orEmpty(),
                        interestedPackage = uri.getQueryParameter("pkg").orEmpty(),
                        notes = uri.getQueryParameter("notes").orEmpty(),
                    )
                } else {
                    null
                }
                route = StudioRoute.PublicInquiryForm(initialDraft = draft)
            }

            isPackagesLink -> {
                route = StudioRoute.PublicPackagesCatalog
            }
        }
        onDeepLinkConsumed()
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val activeRoute = route) {
            StudioRoute.Profile -> {
                ProfileScreen(
                    profile = profile,
                    ordersCount = orders.size,
                    leadsCount = leads.size,
                    clientsCount = clients.size,
                    packagesCount = packages.size,
                    teamCount = teamMembers.size,
                    amountsHidden = amountsHidden,
                    isSaving = isSaving,
                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                    onSaveProfile = { updated -> viewModel.saveProfile(updated) },
                    onOpenPromos = { route = StudioRoute.Promos },
                    onOpenFinance = { route = StudioRoute.Finance },
                    onOpenTeam = { route = StudioRoute.Team },
                    onOpenPublicForm = { route = StudioRoute.PublicInquiryForm() },
                    onOpenShareTemplates = { route = StudioRoute.ShareTemplates() },
                    onResetMockData = { viewModel.resetMockData() },
                    onBack = { route = StudioRoute.MainTabs },
                )
            }

        StudioRoute.Team -> {
            TeamDashboardScreen(
                profile = profile,
                teamMembersState = teamMembersState,
                teamPaymentsState = teamPaymentsState,
                orders = orders,
                cards = cards,
                pockets = pockets,
                amountsHidden = amountsHidden,
                isSaving = isSaving,
                onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                onBack = { route = StudioRoute.MainTabs },
                onAddMemberClick = { route = StudioRoute.TeamMemberForm() },
                onOpenMemberDetail = { member -> route = StudioRoute.TeamMemberDetail(member.id) },
                onSaveTeamPayment = { payment, syncToFinance ->
                    viewModel.saveTeamPayment(payment, syncToFinance)
                },
                onDeleteTeamPayment = { payment ->
                    viewModel.deleteTeamPayment(payment.id)
                },
                onOpenFinance = { route = StudioRoute.Finance },
            )
        }

        is StudioRoute.TeamMemberDetail -> {
            val liveMember = teamMembers.firstOrNull { it.id == activeRoute.memberId }
            if (liveMember == null) {
                route = StudioRoute.Team
            } else {
                val assignedOrders = orders.filter { liveMember.id in it.assignedTeamIds }
                val memberPayments = teamPayments.filter { it.memberId == liveMember.id }
                TeamMemberDetailScreen(
                    member = liveMember,
                    assignedOrders = assignedOrders,
                    memberPayments = memberPayments,
                    allMembers = teamMembers,
                    allOrders = orders,
                    cards = cards,
                    pockets = pockets,
                    amountsHidden = amountsHidden,
                    isSaving = isSaving,
                    onBack = { route = StudioRoute.Team },
                    onEditMember = { target -> route = StudioRoute.TeamMemberForm(editingMember = target) },
                    onDeleteMember = { target ->
                        viewModel.deleteTeamMember(target.id) {
                            route = StudioRoute.Team
                        }
                    },
                    onOpenOrder = { order -> route = StudioRoute.OrderDetail(order.id) },
                    onSaveTeamPayment = { payment, syncToFinance ->
                        viewModel.saveTeamPayment(payment, syncToFinance)
                    },
                    onDeleteTeamPayment = { payment ->
                        viewModel.deleteTeamPayment(payment.id)
                    },
                )
            }
        }

        is StudioRoute.TeamMemberForm -> {
            TeamMemberFormScreen(
                initialMember = activeRoute.editingMember,
                isSaving = isSaving,
                onSave = { member ->
                    viewModel.saveTeamMember(member) {
                        route = StudioRoute.Team
                    }
                },
                onBack = { route = StudioRoute.Team },
            )
        }

        StudioRoute.Finance -> {
            FinanceScreen(
                profile = profile,
                cardsState = cardsState,
                pocketsState = pocketsState,
                transactionsState = transactionsState,
                amountsHidden = amountsHidden,
                isSaving = isSaving,
                onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                onBack = { route = StudioRoute.MainTabs },
                onAddTransaction = { defaultType, defaultCardId, defaultPocketId ->
                    route = StudioRoute.TransactionForm(
                        defaultType = defaultType,
                        defaultCardId = defaultCardId,
                        defaultPocketId = defaultPocketId,
                    )
                },
                onEditTransaction = { tx ->
                    route = StudioRoute.TransactionForm(editingTransaction = tx)
                },
                onDeleteTransaction = { tx ->
                    viewModel.deleteTransaction(tx.id)
                },
                onSaveCard = { card, onDone ->
                    viewModel.saveCard(card, onDone)
                },
                onDeleteCard = { card, onDone ->
                    viewModel.deleteCard(card.id, onDone)
                },
                onSavePocket = { pocket, onDone ->
                    viewModel.savePocket(pocket, onDone)
                },
                onDeletePocket = { pocket, onDone ->
                    viewModel.deletePocket(pocket.id, onDone)
                },
                onTransferFunds = { fromIsPocket, fromId, toIsPocket, toId, amount, notes, onDone ->
                    viewModel.transferFunds(
                        fromIsPocket = fromIsPocket,
                        fromId = fromId,
                        toIsPocket = toIsPocket,
                        toId = toId,
                        amount = amount,
                        notes = notes,
                        onSuccess = onDone,
                    )
                },
            )
        }

        is StudioRoute.TransactionForm -> {
            TransactionFormScreen(
                initialTransaction = activeRoute.editingTransaction,
                defaultType = activeRoute.defaultType,
                defaultCardId = activeRoute.defaultCardId,
                defaultPocketId = activeRoute.defaultPocketId,
                orders = orders,
                cards = cards,
                pockets = pockets,
                isSaving = isSaving,
                onSave = { tx ->
                    viewModel.saveTransaction(tx) {
                        route = StudioRoute.Finance
                    }
                },
                onBack = { route = StudioRoute.Finance },
            )
        }

        StudioRoute.Promos -> {
            PromosScreen(
                promosState = promosState,
                amountsHidden = amountsHidden,
                onBack = { route = StudioRoute.MainTabs },
                onAddPromoClick = { route = StudioRoute.PromoForm() },
                onEditPromo = { promo -> route = StudioRoute.PromoForm(editingPromo = promo) },
                onTogglePromoActive = { promo, next -> viewModel.togglePromo(promo.id, next) },
                onDeletePromo = { promo -> viewModel.deletePromo(promo.id) },
                onQuickNewOrder = { route = StudioRoute.OrderForm() },
            )
        }

        is StudioRoute.OrderDetail -> {
            val liveOrder = orders.firstOrNull { it.id == activeRoute.orderId }
            if (liveOrder == null) {
                route = StudioRoute.MainTabs
            } else {
                OrderDetailScreen(
                    order = liveOrder,
                    packages = packages,
                    teamMembers = teamMembers,
                    cards = cards,
                    pockets = pockets,
                    isSaving = isSaving,
                    onBack = { route = StudioRoute.MainTabs },
                    onEditOrder = { route = StudioRoute.OrderForm(editingOrder = it) },
                    onOpenInvoice = { route = StudioRoute.InvoicePreview(it.id) },
                    onUpdatePayment = { status, received, date, proof, cardId, pocketId, syncToFinance ->
                        viewModel.updateOrderPayment(
                            orderId = liveOrder.id,
                            status = status,
                            settlementReceived = received,
                            settlementDate = date,
                            settlementProofUri = proof,
                            cardId = cardId,
                            pocketId = pocketId,
                            syncToFinance = syncToFinance,
                        )
                    },
                    onUpdateAdditionalFees = { updatedFees ->
                        viewModel.updateOrderAdditionalFees(
                            orderId = liveOrder.id,
                            additionalFees = updatedFees,
                        )
                    },
                    onUpdateAssignedTeam = { teamIds ->
                        viewModel.updateOrderAssignedTeam(liveOrder.id, teamIds)
                    },
                    onOpenTeamMember = { member ->
                        route = StudioRoute.TeamMemberDetail(member.id)
                    },
                    onDeleteOrder = { target ->
                        viewModel.deleteOrder(target.id) {
                            route = StudioRoute.MainTabs
                        }
                    },
                )
            }
        }

        is StudioRoute.InvoicePreview -> {
            val liveOrder = orders.firstOrNull { it.id == activeRoute.orderId }
            if (liveOrder == null) {
                route = StudioRoute.MainTabs
            } else {
                InvoiceDocumentScreen(
                    order = liveOrder,
                    profile = profile,
                    packages = packages,
                    onBack = { route = StudioRoute.OrderDetail(liveOrder.id) },
                    onFeedback = { msg -> viewModel.showFeedback(msg) },
                )
            }
        }

        is StudioRoute.OrderForm -> {
            OrderFormScreen(
                initialOrder = activeRoute.editingOrder,
                preselectedPackage = activeRoute.preselectedPackage,
                preselectedClient = activeRoute.preselectedClient,
                preselectedEventDate = activeRoute.preselectedEventDate,
                clients = clients,
                packages = packages,
                promos = promos,
                cards = cards,
                pockets = pockets,
                isSaving = isSaving,
                onSave = { order, syncCardId, syncPocketId ->
                    viewModel.saveOrder(
                        order = order,
                        syncPaymentCardId = syncCardId,
                        syncPaymentPocketId = syncPocketId,
                    ) {
                        currentTab = StudioTab.ORDERS
                        route = StudioRoute.MainTabs
                    }
                },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        is StudioRoute.LeadDetail -> {
            val liveLead = leads.firstOrNull { it.id == activeRoute.leadId }
            if (liveLead == null) {
                route = StudioRoute.MainTabs
            } else {
                LeadDetailScreen(
                    lead = liveLead,
                    profile = profile,
                    onBack = { route = StudioRoute.MainTabs },
                    onConvertToOrder = { targetLead ->
                        viewModel.convertLeadToClientAndOrder(targetLead) { createdClient ->
                            route = StudioRoute.OrderForm(
                                preselectedClient = createdClient,
                            )
                        }
                    },
                    onChangeStage = { nextStage ->
                        viewModel.updateLeadStage(liveLead.id, nextStage)
                    },
                    onEditLead = { target ->
                        route = StudioRoute.LeadForm(editingLead = target)
                    },
                    onDeleteLead = { target ->
                        viewModel.deleteLead(target.id) {
                            route = StudioRoute.MainTabs
                        }
                    },
                    onOpenShareTemplate = { target ->
                        route = StudioRoute.ShareTemplates(initialLeadId = target.id)
                    },
                )
            }
        }

        is StudioRoute.LeadForm -> {
            LeadFormScreen(
                initialLead = activeRoute.editingLead,
                profile = profile,
                isSaving = isSaving,
                onSave = { lead ->
                    viewModel.saveLead(lead) {
                        currentTab = StudioTab.LEADS
                        route = StudioRoute.MainTabs
                    }
                },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        is StudioRoute.ClientDetail -> {
            val liveClient = clients.firstOrNull { it.id == activeRoute.clientId }
            if (liveClient == null) {
                route = StudioRoute.MainTabs
            } else {
                val linkedOrders = orders.filter { it.clientId == liveClient.id }
                ClientDetailScreen(
                    client = liveClient,
                    linkedOrders = linkedOrders,
                    onBack = { route = StudioRoute.MainTabs },
                    onCreateOrderForClient = { c ->
                        route = StudioRoute.OrderForm(preselectedClient = c)
                    },
                    onEditClient = { c ->
                        route = StudioRoute.ClientForm(editingClient = c)
                    },
                    onDeleteClient = { c ->
                        viewModel.deleteClient(c.id) {
                            route = StudioRoute.MainTabs
                        }
                    },
                    onOpenOrder = { order ->
                        route = StudioRoute.OrderDetail(order.id)
                    },
                )
            }
        }

        is StudioRoute.ClientForm -> {
            ClientFormScreen(
                initialClient = activeRoute.editingClient,
                isSaving = isSaving,
                onSave = { client ->
                    viewModel.saveClient(client) {
                        currentTab = StudioTab.CLIENTS
                        route = StudioRoute.MainTabs
                    }
                },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        is StudioRoute.PackageDetail -> {
            val livePkg = packages.firstOrNull { it.id == activeRoute.packageId }
            if (livePkg == null) {
                route = StudioRoute.MainTabs
            } else {
                PackageDetailScreen(
                    pkg = livePkg,
                    amountsHidden = amountsHidden,
                    onBack = { route = StudioRoute.MainTabs },
                    onCheckout = { pkg -> route = StudioRoute.OrderForm(preselectedPackage = pkg) },
                    onEditPackage = { pkg -> route = StudioRoute.PackageForm(editingPackage = pkg) },
                    onDeletePackage = { pkg ->
                        viewModel.deletePackage(pkg.id)
                        route = StudioRoute.MainTabs
                    },
                    onSharePackage = { pkg ->
                        route = StudioRoute.ShareTemplates(initialPackageId = pkg.id)
                    },
                )
            }
        }

        is StudioRoute.PackageForm -> {
            PackageFormScreen(
                initialPackage = activeRoute.editingPackage,
                isCustomMode = activeRoute.isCustomMode,
                existingCategories = packages.map { it.category },
                isSaving = isSaving,
                onSave = { pkg ->
                    viewModel.savePackage(pkg) {
                        currentTab = StudioTab.PACKAGES
                        route = StudioRoute.MainTabs
                    }
                },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        is StudioRoute.PromoForm -> {
            PromoFormScreen(
                initialPromo = activeRoute.editingPromo,
                isSaving = isSaving,
                onSave = { promo ->
                    viewModel.savePromo(promo) {
                        route = StudioRoute.Promos
                    }
                },
                onBack = { route = StudioRoute.Promos },
            )
        }

        is StudioRoute.PublicInquiryForm -> {
            PublicInquiryFormScreen(
                profile = profile,
                packages = packages,
                initialDraft = activeRoute.initialDraft,
                isSaving = isSaving,
                onSubmitInquiry = { lead, onDone ->
                    viewModel.submitPublicInquiry(lead, onDone)
                },
                onViewLeads = {
                    currentTab = StudioTab.LEADS
                    route = StudioRoute.MainTabs
                },
                onOpenPublicPackages = {
                    route = StudioRoute.PublicPackagesCatalog
                },
                onFeedback = { msg -> viewModel.showFeedback(msg) },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        StudioRoute.PublicPackagesCatalog -> {
            PublicPackagesCatalogScreen(
                profile = profile,
                packages = packages,
                promos = promos,
                onBack = { route = StudioRoute.MainTabs },
                onInquirePackage = { pkg ->
                    route = StudioRoute.PublicInquiryForm(
                        initialDraft = StudioLead(
                            eventType = if (pkg.category.contains("Wedding", ignoreCase = true)) "Wedding" else "Lainnya",
                            notes = "Tertarik dengan paket: ${pkg.name}",
                        )
                    )
                },
                onOpenShareTemplates = { pkg ->
                    route = StudioRoute.ShareTemplates(initialPackageId = pkg?.id)
                },
                onFeedback = { msg -> viewModel.showFeedback(msg) },
            )
        }

        is StudioRoute.ShareTemplates -> {
            ShareTemplatesScreen(
                templatesState = chatTemplatesState,
                profile = profile,
                packages = packages,
                leads = leads,
                promos = promos,
                initialPackageId = activeRoute.initialPackageId,
                initialLeadId = activeRoute.initialLeadId,
                isSaving = isSaving,
                onSaveTemplate = { tpl, onDone ->
                    viewModel.saveChatTemplate(tpl, onDone)
                },
                onDeleteTemplate = { tpl ->
                    viewModel.deleteChatTemplate(tpl.id)
                },
                onOpenPublicPackages = {
                    route = StudioRoute.PublicPackagesCatalog
                },
                onOpenPublicInquiry = {
                    route = StudioRoute.PublicInquiryForm()
                },
                onFeedback = { msg -> viewModel.showFeedback(msg) },
                onBack = { route = StudioRoute.MainTabs },
            )
        }

        StudioRoute.MainTabs -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useSidebar = maxWidth >= 720.dp
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            NeoNotificationSnackbar(snackbarData = data)
                        }
                    },
                    bottomBar = {
                        if (!useSidebar) {
                            NeoBottomNavBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                            )
                        }
                    },
                ) { innerPadding ->
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useSidebar) {
                            NeoSidebarNavigation(
                                studioName = profile.studioName,
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it },
                                onProfileClick = { route = StudioRoute.Profile },
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(innerPadding)
                                .statusBarsPadding(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = if (useSidebar) 960.dp else 600.dp)
                                    .fillMaxSize(),
                            ) {
                                Crossfade(
                                    targetState = currentTab,
                                    animationSpec = tween(durationMillis = 200),
                                    label = "main_tab_crossfade",
                                ) { activeTab ->
                            when (activeTab) {
                                StudioTab.DASHBOARD -> DashboardScreen(
                                    profile = profile,
                                    orders = orders,
                                    leads = leads,
                                    clients = clients,
                                    packages = packages,
                                    promos = promos,
                                    transactions = transactions,
                                    cards = cards,
                                    pockets = pockets,
                                    teamMembers = teamMembers,
                                    teamPayments = teamPayments,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onAddOrder = { route = StudioRoute.OrderForm() },
                                    onAddLead = { route = StudioRoute.LeadForm() },
                                    onOpenPromos = { route = StudioRoute.Promos },
                                    onOpenFinance = { route = StudioRoute.Finance },
                                    onOpenTeam = { route = StudioRoute.Team },
                                    onAddTeamMember = { route = StudioRoute.TeamMemberForm() },
                                    onOpenOrdersTab = { currentTab = StudioTab.ORDERS },
                                    onOpenLeadsTab = { currentTab = StudioTab.LEADS },
                                    onOpenClientsTab = { currentTab = StudioTab.CLIENTS },
                                    onOpenPackagesTab = { currentTab = StudioTab.PACKAGES },
                                    onOpenOrderDetail = { order -> route = StudioRoute.OrderDetail(order.id) },
                                )

                                StudioTab.ORDERS -> OrdersDashboardScreen(
                                    ownerDisplayName = profile.studioName,
                                    ordersState = ordersState,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onAddOrderClick = { route = StudioRoute.OrderForm() },
                                    onOpenOrderDetail = { order -> route = StudioRoute.OrderDetail(order.id) },
                                    onNavigateToPackages = { currentTab = StudioTab.PACKAGES },
                                    onOpenFinance = { route = StudioRoute.Finance },
                                )

                                StudioTab.CALENDAR -> CalendarScreen(
                                    profile = profile,
                                    orders = orders,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onOpenOrderDetail = { order -> route = StudioRoute.OrderDetail(order.id) },
                                    onCreateOrderOnDate = { dateStr ->
                                        route = StudioRoute.OrderForm(preselectedEventDate = dateStr)
                                    },
                                )

                                StudioTab.LEADS -> LeadsListScreen(
                                    leadsState = leadsState,
                                    profile = profile,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onAddLeadClick = { route = StudioRoute.LeadForm() },
                                    onOpenLeadDetail = { lead -> route = StudioRoute.LeadDetail(lead.id) },
                                    onQuickNewOrder = { route = StudioRoute.OrderForm() },
                                    onOpenPublicForm = { route = StudioRoute.PublicInquiryForm() },
                                    onOpenShareTemplates = { lead -> route = StudioRoute.ShareTemplates(initialLeadId = lead?.id) },
                                    onFeedback = { msg -> viewModel.showFeedback(msg) },
                                )

                                StudioTab.CLIENTS -> ClientsListScreen(
                                    clientsState = clientsState,
                                    orders = orders,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onAddClientClick = { route = StudioRoute.ClientForm() },
                                    onOpenClientDetail = { client -> route = StudioRoute.ClientDetail(client.id) },
                                    onQuickNewOrder = { route = StudioRoute.OrderForm() },
                                    onCreateOrderForClient = { client ->
                                        route = StudioRoute.OrderForm(preselectedClient = client)
                                    },
                                )

                                StudioTab.PACKAGES -> PackagesCatalogScreen(
                                    packagesState = packagesState,
                                    profile = profile,
                                    amountsHidden = amountsHidden,
                                    onToggleAmountsHidden = { amountsHidden = !amountsHidden },
                                    onProfileClick = { route = StudioRoute.Profile },
                                    onAddPackageClick = { route = StudioRoute.PackageForm(isCustomMode = false) },
                                    onAddCustomPackageClick = { route = StudioRoute.PackageForm(isCustomMode = true) },
                                    onOpenPackageDetail = { pkg -> route = StudioRoute.PackageDetail(pkg.id) },
                                    onEditPackage = { pkg -> route = StudioRoute.PackageForm(editingPackage = pkg) },
                                    onCheckoutPackage = { pkg -> route = StudioRoute.OrderForm(preselectedPackage = pkg) },
                                    onDeletePackage = { pkg -> viewModel.deletePackage(pkg.id) },
                                    onOpenShareTemplates = { pkg -> route = StudioRoute.ShareTemplates(initialPackageId = pkg?.id) },
                                    onOpenPublicCatalog = { route = StudioRoute.PublicPackagesCatalog },
                                    onFeedback = { msg -> viewModel.showFeedback(msg) },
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

        if (route !is StudioRoute.MainTabs) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
            ) { data ->
                NeoNotificationSnackbar(snackbarData = data)
            }
        }
    }
}
