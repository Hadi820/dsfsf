package com.example

import com.example.data.model.StudioClient
import com.example.data.model.StudioOrder
import com.example.ui.screens.ClientFilterCriteria
import com.example.ui.screens.ClientSortOption
import com.example.ui.screens.buildClientInitials
import com.example.ui.screens.buildClientMetrics
import com.example.ui.screens.filterAndSortClientMetrics
import com.example.ui.screens.formatCountdownBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ClientsFilterTest {

    private val clientA = StudioClient(
        id = "c1",
        name = "Rina & Budi",
        phone = "081234567890",
        email = "rina@example.com",
        instagram = "@rinabudi",
        role = "Pengantin Wanita",
        primaryEventName = "Resepsi Rina Budi",
        eventType = "Wedding",
        eventDate = "06/15/2026",
        city = "Jakarta Selatan",
        homeAddress = "Jl. Kemang No. 10",
        notes = "Request outdoor",
    )

    private val clientB = StudioClient(
        id = "c2",
        name = "Andi Pratama",
        phone = "085611223344",
        email = "",
        instagram = "",
        role = "Wedding Organizer",
        primaryEventName = "Lamaran Andi",
        eventType = "Lamaran",
        eventDate = "05/10/2026",
        city = "Bandung",
        homeAddress = "",
        notes = "",
    )

    private val clientC = StudioClient(
        id = "c3",
        name = "Zara Putri",
        phone = "08991234567",
        email = "zara@example.com",
        instagram = "@zaraputri",
        role = "Langsung",
        primaryEventName = "Prewed Zara",
        eventType = "Pre-Wedding",
        eventDate = "",
        city = "",
        homeAddress = "Jl. Sudirman No. 5",
        notes = "",
    )

    private val orderA = StudioOrder(
        id = "o1",
        orderNumber = "W1000000001",
        clientId = "c1",
        status = "DP Terbayar",
        subtotal = 10_000_000L,
        settlementReceived = 4_000_000L,
        eventName = "Resepsi Rina Budi",
        eventType = "Wedding",
        eventDate = "06/15/2026",
        city = "Jakarta Selatan",
    )

    private val orderB = StudioOrder(
        id = "o2",
        orderNumber = "W1000000002",
        clientId = "c2",
        status = "Lunas",
        subtotal = 5_000_000L,
        settlementReceived = 5_000_000L,
        eventName = "Lamaran Andi",
        eventType = "Lamaran",
        eventDate = "05/10/2026",
        city = "Bandung",
    )

    private val orderCancelled = StudioOrder(
        id = "o3",
        orderNumber = "W9999999999",
        clientId = "c3",
        status = "Dibatalkan",
        subtotal = 8_000_000L,
        settlementReceived = 0L,
        eventName = "Batal",
        eventType = "Wedding",
        eventDate = "",
        city = "",
    )

    private val metrics = buildClientMetrics(
        clients = listOf(clientA, clientB, clientC),
        ordersByClientId = listOf(orderA, orderB, orderCancelled).groupBy { it.clientId },
    )

    @Test
    fun filtersByOrderAndPaymentStatusesAccurately() {
        val adaTagihan = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(orderStatus = "Ada Tagihan"),
        )
        assertEquals(listOf("c1"), adaTagihan.map { it.client.id })
        assertEquals(6_000_000L, adaTagihan.first().remainingSum)

        val lunas = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(orderStatus = "Lunas"),
        )
        assertEquals(listOf("c2"), lunas.map { it.client.id })

        val punyaPesanan = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(orderStatus = "Punya Pesanan"),
        )
        assertEquals(listOf("c1", "c2", "c3"), punyaPesanan.map { it.client.id })
    }

    @Test
    fun searchesAcrossClientNotesAndLinkedOrderNumber() {
        val byOrderNumber = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(searchQuery = "W1000000002"),
        )
        assertEquals(listOf("c2"), byOrderNumber.map { it.client.id })

        val byNotes = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(searchQuery = "outdoor"),
        )
        assertEquals(listOf("c1"), byNotes.map { it.client.id })
    }

    @Test
    fun filtersByMonthCityAndContactCompleteness() {
        val juneClients = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(eventMonthKey = "2026-06"),
        )
        assertEquals(listOf("c1"), juneClients.map { it.client.id })

        val undatedClients = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(eventMonthKey = "Tanpa Tanggal"),
        )
        assertEquals(listOf("c3"), undatedClients.map { it.client.id })

        val blankCityClients = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(city = "Tanpa Kota"),
        )
        assertEquals(listOf("c3"), blankCityClients.map { it.client.id })

        val completeContact = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(contactFilter = "Kontak Lengkap"),
        )
        assertEquals(listOf("c1", "c3"), completeContact.map { it.client.id })
    }

    @Test
    fun sortsByNameRemainingBalanceAndUpcomingEvent() {
        val nameAsc = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(sortOption = ClientSortOption.NAME_ASC),
        )
        assertEquals(listOf("c2", "c1", "c3"), nameAsc.map { it.client.id })

        val highestRemaining = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(sortOption = ClientSortOption.HIGHEST_REMAINING),
        )
        assertEquals(listOf("c1", "c2", "c3"), highestRemaining.map { it.client.id })

        val upcoming = filterAndSortClientMetrics(
            metrics,
            ClientFilterCriteria(sortOption = ClientSortOption.UPCOMING_EVENT),
        )
        assertEquals(listOf("c2", "c1", "c3"), upcoming.map { it.client.id })
    }

    @Test
    fun criteriaBadgeCountTracksActiveFiltersAndSort() {
        val defaultCriteria = ClientFilterCriteria()
        assertEquals(0, defaultCriteria.activeFilterBadgeCount)
        assertFalse(defaultCriteria.hasAnyFilterOrSearch)

        val searchOnly = ClientFilterCriteria(searchQuery = "Rina")
        assertEquals(0, searchOnly.activeFilterBadgeCount)
        assertTrue(searchOnly.hasAnyFilterOrSearch)

        val multi = ClientFilterCriteria(
            role = "Pengantin Wanita",
            orderStatus = "Ada Tagihan",
            sortOption = ClientSortOption.HIGHEST_VALUE,
        )
        assertEquals(3, multi.activeFilterBadgeCount)
    }

    @Test
    fun buildsInitialsCollectedSumAndUpcomingCountdownCorrectly() {
        assertEquals("RB", buildClientInitials("Rina & Budi"))
        assertEquals("AP", buildClientInitials("Andi Pratama"))
        assertEquals("ZA", buildClientInitials("Zara"))
        assertEquals("KL", buildClientInitials("   "))

        val refCal = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 10, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val datedMetrics = buildClientMetrics(
            clients = listOf(clientA, clientB, clientC),
            ordersByClientId = listOf(orderA, orderB, orderCancelled).groupBy { it.clientId },
            todayCal = refCal,
        )
        val c1Entry = datedMetrics.first { it.client.id == "c1" }
        val c2Entry = datedMetrics.first { it.client.id == "c2" }
        assertEquals(4_000_000L, c1Entry.collectedSum)
        assertEquals(5, c1Entry.upcomingEventDaysLeft)
        assertEquals("H-5", formatCountdownBadge(c1Entry.upcomingEventDaysLeft))
        assertNull(c2Entry.upcomingEventDaysLeft)

        assertEquals("Hari Ini", formatCountdownBadge(0))
        assertEquals("Besok", formatCountdownBadge(1))
        assertNull(formatCountdownBadge(45))

        val upcomingSorted = filterAndSortClientMetrics(
            datedMetrics,
            ClientFilterCriteria(sortOption = ClientSortOption.UPCOMING_EVENT),
        )
        assertEquals(listOf("c1", "c2", "c3"), upcomingSorted.map { it.client.id })
    }
}
