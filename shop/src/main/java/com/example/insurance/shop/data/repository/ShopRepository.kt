package com.example.insurance.shop.data.repository

import com.example.insurance.shop.data.model.IncomingRequest
import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.data.model.ShopJobType
import com.example.insurance.shop.data.model.ShopNotification
import com.example.insurance.shop.data.model.ShopProfile
import com.example.insurance.shop.data.model.ShopReserve
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface ShopRepository {
    val profile: StateFlow<ShopProfile>
    val requests: StateFlow<List<IncomingRequest>>
    val reserves: StateFlow<List<ShopReserve>>
    val notifications: StateFlow<List<ShopNotification>>

    fun sendOffer(requestId: String, priceToman: Long, estimatedDays: Int, note: String)
    fun declineRequest(requestId: String)
    fun markReservePaid(reserveId: String)
    fun markReserveCompleted(reserveId: String)
    fun markNotificationAsRead(notificationId: String)
    fun markAllNotificationsAsRead()
    fun updateProfile(updated: ShopProfile)
}

class InMemoryShopRepository : ShopRepository {

    private val _profile = MutableStateFlow(initialProfile())
    override val profile: StateFlow<ShopProfile> = _profile.asStateFlow()

    private val _requests = MutableStateFlow(initialRequests())
    override val requests: StateFlow<List<IncomingRequest>> = _requests.asStateFlow()

    private val _reserves = MutableStateFlow(initialReserves())
    override val reserves: StateFlow<List<ShopReserve>> = _reserves.asStateFlow()

    private val _notifications = MutableStateFlow(initialNotifications())
    override val notifications: StateFlow<List<ShopNotification>> = _notifications.asStateFlow()

    override fun sendOffer(requestId: String, priceToman: Long, estimatedDays: Int, note: String) {
        var matchedTitle: String? = null
        var matchedCustomer: String? = null

        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    matchedTitle = req.title
                    matchedCustomer = req.customerName
                    req.copy(
                        status = IncomingRequestStatus.OFFER_SENT,
                        sentOfferPriceToman = priceToman,
                        sentOfferDays = estimatedDays,
                        sentOfferNote = note.trim().ifBlank { null }
                    )
                } else {
                    req
                }
            }
        }

        val title = matchedTitle ?: return
        val customer = matchedCustomer ?: "کاربر"
        _notifications.update { current ->
            listOf(
                ShopNotification(
                    id = UUID.randomUUID().toString(),
                    title = "ارسال پیشنهاد قیمت",
                    message = "پیشنهاد شما برای درخواست «$title» ($customer) ثبت شد",
                    time = "هم‌اکنون",
                    timeline = "امروز",
                    isRead = false
                )
            ) + current
        }
    }

    override fun declineRequest(requestId: String) {
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(status = IncomingRequestStatus.DECLINED)
                } else {
                    req
                }
            }
        }
    }

    override fun markReservePaid(reserveId: String) {
        _reserves.update { list ->
            list.map { item ->
                if (item.id == reserveId) item.copy(isPaid = true) else item
            }
        }
    }

    override fun markReserveCompleted(reserveId: String) {
        var newlyCompleted = false
        _reserves.update { list ->
            list.map { item ->
                if (item.id == reserveId && !item.isCompleted) {
                    newlyCompleted = true
                    item.copy(isCompleted = true, isPaid = true)
                } else {
                    item
                }
            }
        }
        if (newlyCompleted) {
            _profile.update { it.copy(completedJobs = it.completedJobs + 1) }
        }
    }

    override fun markNotificationAsRead(notificationId: String) {
        _notifications.update { list ->
            list.map { item ->
                if (item.id == notificationId) item.copy(isRead = true) else item
            }
        }
    }

    override fun markAllNotificationsAsRead() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    override fun updateProfile(updated: ShopProfile) {
        _profile.value = updated
    }

    companion object {
        private fun initialProfile(): ShopProfile = ShopProfile(
            id = 1,
            name = "آرمان کلینیک",
            ownerName = "یحیی قوتی",
            location = "مشهد، بلوار وکیل‌آباد",
            phoneNumber = "05138401234",
            workingHours = "شنبه تا پنجشنبه • ۸ تا ۲۰",
            specialty = "صافکاری PDR، نقاشی کوره‌ای و تعمیرات تخصصی بدنه",
            rating = 4.7,
            completedJobs = 1240,
            responseTimeMinutes = 15,
            validated = true,
            jobType = ShopJobType.REPAIR
        )

        private fun initialRequests(): List<IncomingRequest> = listOf(
            IncomingRequest(
                id = "req_1",
                title = "خوردگی گلگیر عقب سمت راننده",
                customerName = "محمد الهی",
                carType = "سمند LX ۹۵",
                color = "سفید",
                city = "مشهد",
                date = "۱۴۰۴/۱۲/۰۴",
                description = "گلگیر عقب سمت راننده در تصادف پارکینگ فرو رفته و بخشی از رنگ آسیب دیده است.",
                isEmergency = true,
                status = IncomingRequestStatus.NEW
            ),
            IncomingRequest(
                id = "req_2",
                title = "صافکاری بدون رنگ درب جلو",
                customerName = "سارا رضایی",
                carType = "پژو ۲۰۷ پانوراما",
                color = "نقره‌ای",
                city = "مشهد",
                date = "۱۴۰۴/۱۲/۰۳",
                description = "فرورفتگی سطحی روی درب جلو شاگرد بدون ریختگی رنگ. نیاز به PDR تمیز.",
                isEmergency = false,
                status = IncomingRequestStatus.NEW
            ),
            IncomingRequest(
                id = "req_3",
                title = "تعویض و رنگ سپر جلو",
                customerName = "امیرحسین کریمی",
                carType = "دنا پلاس توربو",
                color = "مشکی متالیک",
                city = "مشهد",
                date = "۱۴۰۴/۱۲/۰۲",
                description = "سپر جلو شکسته و نیاز به تعویض و رنگ‌آمیزی همرنگ بدنه با ضمانت دارد.",
                isEmergency = true,
                status = IncomingRequestStatus.NEW
            ),
            IncomingRequest(
                id = "req_4",
                title = "لکه‌گیری و پولیش کاپوت",
                customerName = "مهدی ناصری",
                carType = "تارا اتوماتیک",
                color = "خاکستری",
                city = "مشهد",
                date = "۱۴۰۴/۱۱/۲۹",
                description = "چند خط و خش عمیق روی کاپوت و نیاز به احیای رنگ و سرامیک موضعی.",
                isEmergency = false,
                status = IncomingRequestStatus.OFFER_SENT,
                sentOfferPriceToman = 2_400_000L,
                sentOfferDays = 2,
                sentOfferNote = "اجرا با رنگ آلمانی و ضمانت ۶ ماهه"
            )
        )

        private fun initialReserves(): List<ShopReserve> = listOf(
            ShopReserve(
                id = "res_1",
                title = "صافکاری و نقاشی درب شاگرد",
                customerName = "رضا محمدی",
                carType = "پژو ۲۰۶ تیپ ۵",
                city = "مشهد",
                scheduledDate = "۱۴۰۴/۱۲/۰۶ • ساعت ۱۰:۰۰",
                costToman = 3_000_000L,
                isPaid = false,
                isCompleted = false
            ),
            ShopReserve(
                id = "res_2",
                title = "لکه‌گیری درب صندوق عقب",
                customerName = "علی شریفی",
                carType = "سمند سورن پلاس",
                city = "مشهد",
                scheduledDate = "۱۴۰۴/۱۲/۰۵ • ساعت ۱۴:۳۰",
                costToman = 1_500_000L,
                isPaid = true,
                isCompleted = false
            ),
            ShopReserve(
                id = "res_3",
                title = "احیای رنگ و پولیش کامل بدنه",
                customerName = "نگار احمدی",
                carType = "مزدا ۳ نیو",
                city = "مشهد",
                scheduledDate = "۱۴۰۴/۱۱/۲۸ • ساعت ۰۹:۰۰",
                costToman = 4_200_000L,
                isPaid = true,
                isCompleted = true
            )
        )

        private fun initialNotifications(): List<ShopNotification> = listOf(
            ShopNotification(
                id = "notif_1",
                title = "درخواست جدید فوری",
                message = "کاربر محمد الهی یک درخواست فوری برای گلگیر عقب سمند ارسال کرد.",
                time = "۲ دقیقه پیش",
                timeline = "امروز",
                isRead = false
            ),
            ShopNotification(
                id = "notif_2",
                title = "تایید رزرو مشتری",
                message = "رزرو صافکاری درب شاگرد برای رضا محمدی ثبت و زمان‌بندی شد.",
                time = "۱ ساعت پیش",
                timeline = "امروز",
                isRead = false
            ),
            ShopNotification(
                id = "notif_3",
                title = "طرح تشویقی همکاران",
                message = "با پاسخ‌گویی به ۷۰ درخواست در این هفته، پاداش ویژه کلینیک برتر دریافت کنید.",
                time = "دیروز",
                timeline = "دیروز",
                isRead = true
            ),
            ShopNotification(
                id = "notif_4",
                title = "تسویه حساب موفق",
                message = "مبلغ ۴,۲۰۰,۰۰۰ تومان بابت سفارش نگار احمدی به حساب شما واریز شد.",
                time = "۴ روز پیش",
                timeline = "هفته گذشته",
                isRead = true
            )
        )
    }
}
