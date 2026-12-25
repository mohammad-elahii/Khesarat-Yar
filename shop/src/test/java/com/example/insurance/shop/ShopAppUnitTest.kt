package com.example.insurance.shop

import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.data.repository.InMemoryShopRepository
import com.example.insurance.shop.viewmodel.ShopViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopAppUnitTest {

    @Test
    fun sendOffer_updatesRequestStatusCreatesNotificationAndShowsSnackbar() {
        val repository = InMemoryShopRepository()
        val viewModel = ShopViewModel(repository)

        val target = viewModel.allRequests.value.first { it.status == IncomingRequestStatus.NEW }
        val initialNotifCount = viewModel.notifications.value.size

        viewModel.sendOffer(
            requestId = target.id,
            priceToman = 2_800_000L,
            estimatedDays = 3,
            note = "تضمین کیفیت رنگ"
        )

        val updated = viewModel.allRequests.value.first { it.id == target.id }
        assertEquals(IncomingRequestStatus.OFFER_SENT, updated.status)
        assertEquals(2_800_000L, updated.sentOfferPriceToman)
        assertEquals(3, updated.sentOfferDays)
        assertEquals("تضمین کیفیت رنگ", updated.sentOfferNote)
        assertEquals(initialNotifCount + 1, viewModel.notifications.value.size)
        assertNotNull(viewModel.snackbarMessage.value)

        viewModel.consumeSnackbarMessage()
        assertNull(viewModel.snackbarMessage.value)
    }

    @Test
    fun declineRequest_marksStatusDeclined() {
        val viewModel = ShopViewModel(InMemoryShopRepository())
        val target = viewModel.allRequests.value.first()

        viewModel.declineRequest(target.id)

        val updated = viewModel.allRequests.value.first { it.id == target.id }
        assertEquals(IncomingRequestStatus.DECLINED, updated.status)
    }

    @Test
    fun markReservePaidAndCompleted_updatesReserveAndIncrementsCompletedJobs() {
        val viewModel = ShopViewModel(InMemoryShopRepository())
        val unpaidReserve = viewModel.allReserves.value.first { !it.isPaid }
        val initialCompletedJobs = viewModel.profile.value.completedJobs

        viewModel.markReservePaid(unpaidReserve.id)
        assertTrue(viewModel.allReserves.value.first { it.id == unpaidReserve.id }.isPaid)

        viewModel.markReserveCompleted(unpaidReserve.id)
        val completed = viewModel.allReserves.value.first { it.id == unpaidReserve.id }
        assertTrue(completed.isCompleted)
        assertEquals(initialCompletedJobs + 1, viewModel.profile.value.completedJobs)
    }

    @Test
    fun notifications_markSingleAndAllRead() {
        val viewModel = ShopViewModel(InMemoryShopRepository())
        val unread = viewModel.notifications.value.first { !it.isRead }

        viewModel.markNotificationRead(unread.id)
        assertTrue(viewModel.notifications.value.first { it.id == unread.id }.isRead)

        viewModel.markAllNotificationsRead()
        assertTrue(viewModel.notifications.value.all { it.isRead })
    }

    @Test
    fun updateProfileAndToggleDarkMode_updatesState() {
        val viewModel = ShopViewModel(InMemoryShopRepository())
        assertFalse(viewModel.isDarkMode.value)

        viewModel.toggleDarkMode(true)
        assertTrue(viewModel.isDarkMode.value)

        val updated = viewModel.profile.value.copy(name = "کلینیک برتر شرق")
        viewModel.updateProfile(updated)
        assertEquals("کلینیک برتر شرق", viewModel.profile.value.name)
    }
}
