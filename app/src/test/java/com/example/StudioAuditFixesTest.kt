package com.example

import com.example.data.model.StudioLead
import com.example.data.model.StudioOrder
import com.example.data.model.StudioTeamPayment
import com.example.data.repository.StudioLocalStore
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class StudioAuditFixesTest {

    @Test
    fun seededLeadsIncludeActivePipelineByDefault() = runTest {
        val repo = StudioRepository()
        val leads = repo.observeLeads().first()
        assertTrue(leads.size >= 3)
        assertTrue(leads.any { it.estimatedBudget > 0L })
    }

    @Test
    fun editingAlreadyLunasTeamPaymentDoesNotDoubleDeductOrDuplicateExpense() = runTest {
        val repo = StudioRepository()
        val initialPocketBalance = repo.observePockets().first().first { it.id == "pkt_tim" }.balance
        val initialTxCount = repo.observeTransactions().first().size

        val paymentId = repo.saveTeamPayment(
            payment = StudioTeamPayment(
                memberId = "tm_bima",
                memberName = "Bima Pratama",
                memberRole = "Lead Photographer",
                memberCategory = "Tim Internal",
                orderId = "ord_aisyah",
                orderNumber = "W6974366431",
                eventName = "Akad Aisyah & Dimas",
                amount = 1_500_000L,
                status = "Lunas",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
            ),
            syncExpenseToFinance = true,
        ).getOrThrow()

        assertEquals(
            initialPocketBalance - 1_500_000L,
            repo.observePockets().first().first { it.id == "pkt_tim" }.balance
        )
        assertEquals(initialTxCount + 1, repo.observeTransactions().first().size)

        // Re-save/edit notes on the already-Lunas payment with syncExpenseToFinance = true
        val existingPayment = repo.observeTeamPayments().first().first { it.id == paymentId }
        repo.saveTeamPayment(
            payment = existingPayment.copy(notes = "Catatan honor diperbarui"),
            syncExpenseToFinance = true,
        ).getOrThrow()

        // Balance and transaction count must remain unchanged (no duplicate deduction)
        assertEquals(
            initialPocketBalance - 1_500_000L,
            repo.observePockets().first().first { it.id == "pkt_tim" }.balance
        )
        assertEquals(initialTxCount + 1, repo.observeTransactions().first().size)
    }

    @Test
    fun deletingClientClearsDanglingClientIdOnLinkedOrders() = runTest {
        val repo = StudioRepository()
        val aisyahOrder = repo.observeOrders().first().first { it.id == "ord_aisyah" }
        assertTrue(aisyahOrder.clientId.isNotBlank())

        repo.deleteClient(aisyahOrder.clientId).getOrThrow()

        val updatedOrder = repo.observeOrders().first().first { it.id == "ord_aisyah" }
        assertEquals("", updatedOrder.clientId)
    }

    @Test
    fun convertingLeadWithExistingWhatsappReusesExistingClient() = runTest {
        val repo = StudioRepository()
        val existingClient = repo.observeClients().first().first { it.id == "cli_aisyah" }
        val initialClientCount = repo.observeClients().first().size

        val matchingLead = StudioLead(
            id = "led_duplicate_phone_test",
            name = "Aisyah Duplicate Inquiry",
            phone = "+62 ${existingClient.phone.removePrefix("0")}",
            source = "WhatsApp",
            stage = "Penawaran",
            eventType = "Wedding",
        )
        repo.saveLead(matchingLead).getOrThrow()

        val resolvedClient = repo.convertLeadToClient(matchingLead).getOrThrow()
        assertEquals(existingClient.id, resolvedClient.id)
        assertEquals(initialClientCount, repo.observeClients().first().size)
        val updatedLead = repo.observeLeads().first().first { it.id == matchingLead.id }
        assertEquals("Deal", updatedLead.stage)
    }

    @Test
    fun localStorePersistsMutationsAcrossRepositoryRestartsAndResetsCleanly() = runTest {
        val tempDir = Files.createTempDirectory("kala_store_test").toFile()
        try {
            val storeFile = File(tempDir, "kala_studio_state_v1.json")
            val store = StudioLocalStore(storeFile)
            val repo1 = StudioRepository(store)

            val savedOrderId = repo1.saveOrder(
                StudioOrder(
                    brideName = "Dinda & Bagas",
                    phone = "081233445566",
                    eventName = "Wedding Dinda & Bagas",
                    eventDate = "12/28/2026",
                    city = "Bandung",
                    venueAddress = "Gedung Sate Hall",
                    homeAddress = "Jl. Dago No. 12",
                    status = "DP Terbayar",
                    subtotal = 9_500_000L,
                    settlementReceived = 4_750_000L,
                )
            ).getOrThrow()

            val savedLeadId = repo1.saveLead(
                StudioLead(
                    name = "Salsa & Riko",
                    phone = "081900112233",
                    source = "Instagram",
                    stage = "Baru",
                    eventType = "Pre-Wedding",
                    estimatedBudget = 12_000_000L,
                    city = "Bogor",
                )
            ).getOrThrow()

            // Simulate app restart with a fresh repository reading the same store
            val repo2 = StudioRepository(StudioLocalStore(storeFile))
            val reloadedOrder = repo2.observeOrders().first().firstOrNull { it.id == savedOrderId }
            val reloadedLead = repo2.observeLeads().first().firstOrNull { it.id == savedLeadId }

            assertTrue(reloadedOrder != null)
            assertEquals("Dinda & Bagas", reloadedOrder!!.brideName)
            assertTrue(reloadedOrder.settlementDate.isNotBlank())

            assertTrue(reloadedLead != null)
            assertEquals(12_000_000L, reloadedLead!!.estimatedBudget)

            // Reset mock data and confirm both memory and reloaded store revert to defaults
            repo2.resetMockData()
            val repo3 = StudioRepository(StudioLocalStore(storeFile))
            assertTrue(repo3.observeOrders().first().none { it.id == savedOrderId })
            assertTrue(repo3.observeLeads().first().none { it.id == savedLeadId })
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
