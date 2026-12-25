package com.example.insurance.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.insurance.R
import com.example.insurance.core.ui.R as CoreUiR

@Immutable
sealed interface ShopImage {
    @Immutable
    data class Local(@param:DrawableRes val resId: Int) : ShopImage

    @Immutable
    data class Remote(val url: String) : ShopImage
}

@Immutable
data class ShopReview(
    val id: String,
    val authorName: String,
    val rating: Double,
    val date: String,
    val comment: String
)

@Immutable
data class Shop(
    val id: Int,
    val name: String,
    val location: String,
    val rating: Double,
    val distance: Int,
    val job: JobType,
    val validated: Boolean = false,
    val price: String,
    val jobs: Int,
    val responseTime: Int,
    val specialty: String,
    val workingHours: String,
    val reviewCount: Int,
    val description: String,
    val phoneNumber: String = "05138401234",
    val images: List<ShopImage> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val reviews: List<ShopReview> = emptyList()
)

enum class Tag(val displayName: String) {
    TAMIR("تعمیر خودرو"),
    SAFKARI("صافکاری"),
    NAGHASHI("نقاشی"),
    PDR("PDR"),
    RANG("رنگ"),
    BADANE("بدنه"),
    POLISH("پولیش"),
    SEPAR("سپر"),
    KARSHENASI("کارشناسی")
}

enum class SortOption(val displayName: String) {
    SUGGESTION("پیشنهادی"),
    CLOSEST("نزدیک‌ترین"),
    RATING("بالاترین امتیاز"),
    MOST_JOBS("بیشترین کار")
}

enum class JobType(@param:DrawableRes val icon: Int, val label: String) {
    PAINT(CoreUiR.drawable.ic_paint, "نقاشی"),
    REPAIR(CoreUiR.drawable.ic_repair, "تعمیرات"),
    HAMMER(CoreUiR.drawable.ic_hammer, "صافکاری")
}

enum class RequestFilter(val displayName: String) {
    ALL("همه"),
    PENDING("در انتظار"),
    DONE("تکمیل شده")
}

@Immutable
data class RepairRequest(
    val id: String,
    val info: String,
    val carType: String,
    val color: String,
    val location: String,
    val date: String,
    val description: String,
    val isCompleted: Boolean,
    val isEmergency: Boolean = false,
    val offersCount: Int = 0,
    val targetShopName: String? = null,
    val imageUris: List<String> = emptyList()
) {
    /** 0 = ثبت شده, 1 = دریافت پیشنهادها, 2 = تکمیل شده */
    val timelineStep: Int
        get() = when {
            isCompleted -> 2
            offersCount > 0 -> 1
            else -> 0
        }
}

@Immutable
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean,
    val timeline: String
)

@Immutable
data class AccountDetail(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val email: String,
    @param:DrawableRes val avatarRes: Int
) {
    val fullName: String
        get() = "$firstName $lastName".trim()
}

val avatarOptions: List<Int> = listOf(
    CoreUiR.drawable.ic_account,
    R.drawable.ic_frown,
    R.drawable.ic_smiley,
    R.drawable.ic_wink,
    R.drawable.ic_netural
)

val locationOptions: List<String> = listOf(
    "مشهد",
    "تهران",
    "تبریز",
    "اصفهان",
    "شیراز"
)

val urgencyOptions: List<String> = listOf("فوری", "معمولی")

val quickDamageParts: List<String> = listOf(
    "گلگیر جلو",
    "درب راننده",
    "درب شاگرد",
    "سپر جلو",
    "سپر عقب",
    "کاپوت",
    "صندوق عقب"
)
