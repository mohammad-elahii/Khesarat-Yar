package com.example.insurance.shop.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.insurance.core.ui.R as CoreUiR

enum class ShopJobType(@param:DrawableRes val icon: Int, val label: String) {
    PAINT(CoreUiR.drawable.ic_paint, "نقاشی خودرو"),
    REPAIR(CoreUiR.drawable.ic_repair, "تعمیرات تخصصی"),
    HAMMER(CoreUiR.drawable.ic_hammer, "صافکاری و PDR")
}

@Immutable
data class ShopProfile(
    val id: Int,
    val name: String,
    val ownerName: String,
    val location: String,
    val phoneNumber: String,
    val workingHours: String,
    val specialty: String,
    val rating: Double,
    val completedJobs: Int,
    val responseTimeMinutes: Int,
    val validated: Boolean,
    val jobType: ShopJobType
)

enum class IncomingRequestStatus(val label: String) {
    NEW("جدید"),
    OFFER_SENT("پیشنهاد ارسال‌شده"),
    DECLINED("رد شده")
}

enum class IncomingRequestFilter(val displayName: String) {
    ALL("همه"),
    NEW("جدید"),
    OFFER_SENT("پیشنهاد ارسال‌شده"),
    EMERGENCY("فوری")
}

@Immutable
data class IncomingRequest(
    val id: String,
    val title: String,
    val customerName: String,
    val carType: String,
    val color: String,
    val city: String,
    val date: String,
    val description: String,
    val isEmergency: Boolean,
    val status: IncomingRequestStatus = IncomingRequestStatus.NEW,
    val sentOfferPriceToman: Long? = null,
    val sentOfferDays: Int? = null,
    val sentOfferNote: String? = null
)

enum class ReserveFilter(val displayName: String) {
    ALL("همه"),
    UNPAID("در انتظار تسویه"),
    PAID("تسویه شده")
}

@Immutable
data class ShopReserve(
    val id: String,
    val title: String,
    val customerName: String,
    val carType: String,
    val city: String,
    val scheduledDate: String,
    val costToman: Long,
    val isPaid: Boolean,
    val isCompleted: Boolean = false
)

@Immutable
data class ShopNotification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val timeline: String,
    val isRead: Boolean
)
