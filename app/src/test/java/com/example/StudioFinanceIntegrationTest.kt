package com.example

import com.example.data.model.OrderAdditionalFee
import com.example.data.model.StudioOrder
import com.example.data.model.StudioTeamPayment
import com.example.data.model.StudioTransaction
import com.example.data.repository.StudioRepository
import com.example.ui.components.ChartGrouping
import com.example.ui.components.buildCashflowChartPoints
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioFinanceIntegrationTest {

    @Test
    fun initialSeededCardsAndPocketsMatchSpecification() = runTest {
        val repo = StudioRepository()
        val cards = repo.observeCards().first()
        val pockets = repo.observePockets().first()

        val jago = cards.firstOrNull { it.id == "card_jago" }
        val kasVena = cards.firstOrNull { it.id == "card_kas_vena" }

        assertTrue(jago != null)
        assertEquals("BANK JAGO", jago!!.bankName)
        assertEquals("Bank", jago.category)
        assertEquals("Debit", jago.cardType)
        assertEquals("8445 •••• •••• 8445", jago.maskedNumber)
        assertEquals(206_630_493L, jago.balance)
        assertEquals("MADANIAH", jago.cardHolder)
        assertEquals("10433572", jago.expiry)

        assertTrue(kasVena != null)
        assertEquals("KAS VENA", kasVena!!.bankName)
        assertEquals("Tunai", kasVena.category)
        assertEquals("Debit", kasVena.cardType)
        assertEquals("3134 •••• •••• 3134", kasVena.maskedNumber)
        assertEquals(0L, kasVena.balance)
        assertEquals("MADANIAH", kasVena.cardHolder)
        assertEquals("", kasVena.expiry)

        assertEquals(4, pockets.size)
        assertTrue(pockets.any { it.id == "pkt_tim" && it.linkedCardId == "card_jago" })
        assertTrue(pockets.any { it.id == "pkt_kas" && it.linkedCardId == "card_kas_vena" })
    }

    @Test
    fun transferFundsUpdatesCardAndPocketBalancesAndLogsTransferTransaction() = runTest {
        val repo = StudioRepository()

        val transferToCashResult = repo.transferFunds(
            fromIsPocket = false,
            fromId = "card_jago",
            toIsPocket = false,
            toId = "card_kas_vena",
            amount = 5_000_000L,
            notes = "Isi kas tunai operasional",
        )
        assertTrue(transferToCashResult.isSuccess)

        var cards = repo.observeCards().first()
        assertEquals(201_630_493L, cards.first { it.id == "card_jago" }.balance)
        assertEquals(5_000_000L, cards.first { it.id == "card_kas_vena" }.balance)

        val transferToPocketResult = repo.transferFunds(
            fromIsPocket = false,
            fromId = "card_kas_vena",
            toIsPocket = true,
            toId = "pkt_kas",
            amount = 2_000_000L,
        )
        assertTrue(transferToPocketResult.isSuccess)

        cards = repo.observeCards().first()
        val pockets = repo.observePockets().first()
        assertEquals(3_000_000L, cards.first { it.id == "card_kas_vena" }.balance)
        assertEquals(2_000_000L, pockets.first { it.id == "pkt_kas" }.balance)

        val txs = repo.observeTransactions().first()
        val latest = txs.first()
        assertEquals("Transfer", latest.type)
        assertEquals(2_000_000L, latest.amount)
        assertEquals("card_kas_vena", latest.cardId)
        assertEquals("pkt_kas", latest.targetPocketId)
    }

    @Test
    fun saveEditAndDeleteTransactionAdjustBalancesSymmetrically() = runTest {
        val repo = StudioRepository()

        val savedId = repo.saveTransaction(
            StudioTransaction(
                type = "Pemasukan",
                title = "Pembayaran Cetak Album",
                category = "Add-on & Cetak",
                amount = 1_500_000L,
                cardId = "card_kas_vena",
            )
        ).getOrThrow()

        assertEquals(1_500_000L, repo.observeCards().first().first { it.id == "card_kas_vena" }.balance)

        // Edit amount from 1.5M -> 2.5M and redirect to pocket pkt_kas
        val existing = repo.observeTransactions().first().first { it.id == savedId }
        repo.saveTransaction(
            existing.copy(
                amount = 2_500_000L,
                cardId = "card_kas_vena",
                pocketId = "pkt_kas",
            )
        ).getOrThrow()

        assertEquals(0L, repo.observeCards().first().first { it.id == "card_kas_vena" }.balance)
        assertEquals(2_500_000L, repo.observePockets().first().first { it.id == "pkt_kas" }.balance)

        // Delete transaction and verify rollback
        repo.deleteTransaction(savedId).getOrThrow()
        assertEquals(0L, repo.observeCards().first().first { it.id == "card_kas_vena" }.balance)
        assertEquals(0L, repo.observePockets().first().first { it.id == "pkt_kas" }.balance)
    }

    @Test
    fun orderPaymentsSyncIncomeAndCardOrPocketBalances() = runTest {
        val repo = StudioRepository()

        // 1. Update payment on existing order ord_nadia (received 0 -> 2,000,000) into BANK JAGO
        repo.updateOrderStatusAndPayment(
            orderId = "ord_nadia",
            status = "DP Terbayar",
            settlementReceived = 2_000_000L,
            settlementDate = "12/16/2026",
            settlementProofUri = "",
            cardId = "card_jago",
            pocketId = "",
            syncToFinance = true,
        ).getOrThrow()

        assertEquals(208_630_493L, repo.observeCards().first().first { it.id == "card_jago" }.balance)
        val orderTx = repo.observeTransactions().first().first()
        assertEquals("Pemasukan", orderTx.type)
        assertEquals(2_000_000L, orderTx.amount)
        assertEquals("card_jago", orderTx.cardId)

        // 2. Create a new order with initial DP directly synced to KAS VENA
        repo.saveOrder(
            order = StudioOrder(
                brideName = "Tania & Kevin",
                phone = "081200009999",
                eventName = "Akad Tania & Kevin",
                city = "Jakarta",
                venueAddress = "Hotel Dharmawangsa",
                homeAddress = "Jl. Senopati No. 10",
                status = "DP Terbayar",
                subtotal = 8_000_000L,
                settlementReceived = 4_000_000L,
            ),
            syncPaymentCardId = "card_kas_vena",
            syncPaymentPocketId = "",
        ).getOrThrow()

        assertEquals(4_000_000L, repo.observeCards().first().first { it.id == "card_kas_vena" }.balance)
    }

    @Test
    fun teamPaymentSyncDeductsSourcePocketAndRecordsExpense() = runTest {
        val repo = StudioRepository()

        val initialTimPocket = repo.observePockets().first().first { it.id == "pkt_tim" }.balance
        assertEquals(12_500_000L, initialTimPocket)

        repo.saveTeamPayment(
            payment = StudioTeamPayment(
                memberId = "tm_bima",
                memberName = "Bima Pratama",
                memberRole = "Lead Photographer",
                memberCategory = "Tim Internal",
                orderId = "ord_aisyah",
                orderNumber = "W6974366431",
                eventName = "Akad & Resepsi Aisyah & Dimas",
                amount = 1_200_000L,
                status = "Lunas",
                sourceCardId = "card_jago",
                sourcePocketId = "pkt_tim",
            ),
            syncExpenseToFinance = true,
        ).getOrThrow()

        assertEquals(11_300_000L, repo.observePockets().first().first { it.id == "pkt_tim" }.balance)
        val latestTx = repo.observeTransactions().first().first()
        assertEquals("Pengeluaran", latestTx.type)
        assertEquals(1_200_000L, latestTx.amount)
        assertEquals("pkt_tim", latestTx.pocketId)
        assertEquals("card_jago", latestTx.cardId)
    }

    @Test
    fun cashflowChartAggregationBucketsByDateMonthAndCategory() = runTest {
        val sampleTxs = listOf(
            StudioTransaction(
                id = "t1",
                type = "Pemasukan",
                title = "DP Wedding",
                category = "DP / Uang Muka",
                amount = 5_000_000L,
                date = "12/15/2026",
            ),
            StudioTransaction(
                id = "t2",
                type = "Pemasukan",
                title = "Pelunasan",
                category = "Pelunasan",
                amount = 9_000_000L,
                date = "12/12/2026",
            ),
            StudioTransaction(
                id = "t3",
                type = "Pengeluaran",
                title = "Fee Tim",
                category = "Fee Tim & Freelance",
                amount = 2_400_000L,
                date = "12/12/2026",
            ),
            StudioTransaction(
                id = "t4",
                type = "Transfer",
                title = "Pindah Saldo",
                category = "Transfer Saldo",
                amount = 10_000_000L,
                date = "12/12/2026",
            ),
            StudioTransaction(
                id = "t5",
                type = "Pengeluaran",
                title = "Ads Jan",
                category = "Marketing & Ads",
                amount = 750_000L,
                date = "01/05/2027",
            ),
        )

        val byDate = buildCashflowChartPoints(sampleTxs, ChartGrouping.DATE)
        assertEquals(3, byDate.size)
        // Chronological order: 12/12/2026 -> 12/15/2026 -> 01/05/2027
        assertEquals("2026-12-12", byDate[0].key)
        assertEquals(9_000_000L, byDate[0].income)
        assertEquals(2_400_000L, byDate[0].expense) // Transfer 10M ignored
        assertEquals(6_600_000L, byDate[0].net)
        assertEquals("2026-12-15", byDate[1].key)
        assertEquals("2027-01-05", byDate[2].key)

        val byMonth = buildCashflowChartPoints(sampleTxs, ChartGrouping.MONTH)
        assertEquals(2, byMonth.size)
        assertEquals("2026-12", byMonth[0].key)
        assertEquals(14_000_000L, byMonth[0].income)
        assertEquals(2_400_000L, byMonth[0].expense)
        assertEquals("2027-01", byMonth[1].key)
        assertEquals(750_000L, byMonth[1].expense)

        val byCategory = buildCashflowChartPoints(sampleTxs, ChartGrouping.CATEGORY)
        assertEquals(4, byCategory.size)
        assertEquals("Pelunasan", byCategory[0].fullLabel)
        assertEquals(9_000_000L, byCategory[0].income)
    }

    @Test
    fun updateOrderAdditionalFeesRecalculatesTotalsAndPreservesOrderDetails() = runTest {
        val repo = StudioRepository()
        val before = repo.observeOrders().first().first { it.id == "ord_nadia" }

        val updatedFees = listOf(
            OrderAdditionalFee(
                id = "fee_drone",
                name = "Drone Aerial",
                amount = 1_500_000L,
                sourceType = "Manual",
            ),
            OrderAdditionalFee(
                id = "fee_bonus",
                name = "Bonus Cetak Frame",
                amount = 0L,
                sourceType = "Package",
            ),
        )

        val result = repo.updateOrderAdditionalFees("ord_nadia", updatedFees)
        assertTrue(result.isSuccess)

        val after = repo.observeOrders().first().first { it.id == "ord_nadia" }
        assertEquals(before.brideName, after.brideName)
        assertEquals(before.status, after.status)
        assertEquals(before.subtotal, after.subtotal)
        assertEquals(before.promoDiscount, after.promoDiscount)
        assertEquals(before.settlementReceived, after.settlementReceived)

        assertEquals(2, after.additionalFees.size)
        assertEquals(1_500_000L, after.additionalFeeTotal)
        val expectedBeforePromo = before.subtotal + 1_500_000L
        val expectedAfterPromo = (expectedBeforePromo - before.promoDiscount).coerceAtLeast(0L)
        val expectedRemaining = (expectedAfterPromo - before.settlementReceived).coerceAtLeast(0L)
        assertEquals(expectedBeforePromo, after.totalBeforePromo)
        assertEquals(expectedAfterPromo, after.totalAfterPromo)
        assertEquals(expectedAfterPromo / 2L, after.dp50Percent)
        assertEquals(expectedRemaining, after.remainingBalance)
    }

    @Test
    fun extractMonthYearKeyAndLabelParsesMultipleDateFormats() {
        val usDate = com.example.data.model.extractMonthYearKeyAndLabel("12/15/2026")
        assertTrue(usDate != null)
        assertEquals("2026-12", usDate!!.first)

        val isoDate = com.example.data.model.extractMonthYearKeyAndLabel("2027-01-05")
        assertTrue(isoDate != null)
        assertEquals("2027-01", isoDate!!.first)

        val idParts = com.example.data.model.parseStudioDateParts("14 Februari 2027")
        assertTrue(idParts != null)
        assertEquals(2027, idParts!!.year)
        assertEquals(1, idParts.month0) // February = 1
        assertEquals(14, idParts.day)
    }
}
