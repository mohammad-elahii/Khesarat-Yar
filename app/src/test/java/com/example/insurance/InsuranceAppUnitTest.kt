package com.example.insurance

import com.example.insurance.data.model.AccountDetail
import com.example.insurance.data.model.RepairRequest
import com.example.insurance.data.repository.InMemoryInsuranceRepository
import com.example.insurance.util.InputValidators
import com.example.insurance.util.PersianDateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InsuranceAppUnitTest {

    @Test
    fun gregorianToJalali_convertsKnownDatesAccurately() {
        // Nowruz 1404 = March 21, 2025
        assertEquals("1404/01/01", PersianDateUtil.gregorianToJalali(2025, 3, 21))
        // Nowruz 1405 = March 21, 2026
        assertEquals("1405/01/01", PersianDateUtil.gregorianToJalali(2026, 3, 21))
        // Dec 25, 2026 = Dey 4, 1405
        assertEquals("1405/10/04", PersianDateUtil.gregorianToJalali(2026, 12, 25))
    }

    @Test
    fun inputValidators_validateEmailAndIranianPhone() {
        assertTrue(InputValidators.isValidEmail("user@example.com"))
        assertTrue(InputValidators.isValidEmail(""))
        assertFalse(InputValidators.isValidEmail("not-an-email"))
        assertFalse(InputValidators.isValidEmail("user@domain"))

        assertTrue(InputValidators.isValidPhone("09155776012"))
        assertTrue(InputValidators.isValidPhone(""))
        assertFalse(InputValidators.isValidPhone("9155776012"))
        assertFalse(InputValidators.isValidPhone("091557760"))
        assertFalse(InputValidators.isValidPhone("08155776012"))
    }

    @Test
    fun repository_addRequestPrependsRequestAndNotification() {
        val repo = InMemoryInsuranceRepository()
        val initialRequests = repo.requests.value.size
        val initialNotifications = repo.notifications.value.size

        val newRequest = RepairRequest(
            id = "test-1",
            info = "خط و خش سپر",
            carType = "پژو 207",
            color = "مشکی",
            location = "تهران",
            date = "1405/10/04",
            description = "سپر جلو خط افتاده",
            isCompleted = false,
            isEmergency = true
        )

        repo.addRequest(newRequest)

        assertEquals(initialRequests + 1, repo.requests.value.size)
        assertEquals("test-1", repo.requests.value.first().id)
        assertEquals(initialNotifications + 1, repo.notifications.value.size)
        assertFalse(repo.notifications.value.first().isRead)
    }

    @Test
    fun repository_markNotificationsAsReadUpdatesState() {
        val repo = InMemoryInsuranceRepository()
        val unreadId = repo.notifications.value.first { !it.isRead }.id

        repo.markNotificationAsRead(unreadId)
        assertTrue(repo.notifications.value.first { it.id == unreadId }.isRead)

        repo.markAllNotificationsAsRead()
        assertTrue(repo.notifications.value.all { it.isRead })
    }

    @Test
    fun repository_getShopByIdAndUpdateAccount() {
        val repo = InMemoryInsuranceRepository()

        assertNotNull(repo.getShopById(1))
        assertNull(repo.getShopById(9999))

        val updated = AccountDetail(
            firstName = "علی",
            lastName = "رضایی",
            phoneNumber = "09121234567",
            email = "ali@example.com",
            avatarRes = R.drawable.ic_smiley
        )
        repo.updateAccount(updated)

        assertEquals("علی رضایی", repo.account.value.fullName)
        assertEquals("09121234567", repo.account.value.phoneNumber)
    }

    @Test
    fun repairRequest_timelineStepReflectsProgressAccurately() {
        val submitted = RepairRequest(
            id = "1", info = "تست", carType = "207", color = "سفید",
            location = "تهران", date = "1405/01/01", description = "",
            isCompleted = false, offersCount = 0
        )
        val withOffers = submitted.copy(offersCount = 2)
        val completed = submitted.copy(isCompleted = true)

        assertEquals(0, submitted.timelineStep)
        assertEquals(1, withOffers.timelineStep)
        assertEquals(2, completed.timelineStep)
    }
}
