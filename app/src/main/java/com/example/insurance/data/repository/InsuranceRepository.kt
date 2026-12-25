package com.example.insurance.data.repository

import com.example.insurance.R
import com.example.insurance.core.ui.R as CoreUiR
import com.example.insurance.data.model.AccountDetail
import com.example.insurance.data.model.JobType
import com.example.insurance.data.model.NotificationItem
import com.example.insurance.data.model.RepairRequest
import com.example.insurance.data.model.Shop
import com.example.insurance.data.model.ShopImage
import com.example.insurance.data.model.ShopReview
import com.example.insurance.data.model.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface InsuranceRepository {
    val shops: StateFlow<List<Shop>>
    val requests: StateFlow<List<RepairRequest>>
    val notifications: StateFlow<List<NotificationItem>>
    val account: StateFlow<AccountDetail>

    fun getShopById(shopId: Int): Shop?
    fun addRequest(request: RepairRequest)
    fun markNotificationAsRead(notificationId: String)
    fun markAllNotificationsAsRead()
    fun updateAccount(account: AccountDetail)
}

class InMemoryInsuranceRepository : InsuranceRepository {

    private val _shops = MutableStateFlow(defaultShops)
    override val shops: StateFlow<List<Shop>> = _shops.asStateFlow()

    private val _requests = MutableStateFlow(defaultRequests)
    override val requests: StateFlow<List<RepairRequest>> = _requests.asStateFlow()

    private val _notifications = MutableStateFlow(defaultNotifications)
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _account = MutableStateFlow(defaultAccount)
    override val account: StateFlow<AccountDetail> = _account.asStateFlow()

    override fun getShopById(shopId: Int): Shop? = _shops.value.find { it.id == shopId }

    override fun addRequest(request: RepairRequest) {
        _requests.update { current -> listOf(request) + current }
        val targetSuffix = request.targetShopName?.let { " به $it" }.orEmpty()
        val confirmation = NotificationItem(
            id = UUID.randomUUID().toString(),
            title = "ثبت درخواست جدید",
            message = "درخواست «${request.info}» برای ${request.carType}$targetSuffix با موفقیت ثبت شد.",
            time = "هم‌اکنون",
            isRead = false,
            timeline = "امروز"
        )
        _notifications.update { current -> listOf(confirmation) + current }
    }

    override fun markNotificationAsRead(notificationId: String) {
        _notifications.update { list ->
            list.map { item ->
                if (item.id == notificationId && !item.isRead) item.copy(isRead = true) else item
            }
        }
    }

    override fun markAllNotificationsAsRead() {
        _notifications.update { list ->
            list.map { item -> if (!item.isRead) item.copy(isRead = true) else item }
        }
    }

    override fun updateAccount(account: AccountDetail) {
        _account.value = account
    }

    companion object {
        private val IMG_REPAIR_CLINIC = ShopImage.Local(R.drawable.mock_shop_repair_clinic)
        private val IMG_PAINT_BOOTH = ShopImage.Local(R.drawable.mock_shop_paint_booth)
        private val IMG_PDR_WORKSHOP = ShopImage.Local(R.drawable.mock_shop_pdr_workshop)
        private val IMG_GARAGE_EXTERIOR = ShopImage.Local(R.drawable.mock_shop_garage_exterior)

        val defaultShops = listOf(
            Shop(
                id = 1,
                name = "آرمان کلینیک",
                location = "مشهد",
                rating = 4.3,
                distance = 42,
                job = JobType.REPAIR,
                validated = true,
                price = "متوسط",
                jobs = 1240,
                responseTime = 15,
                specialty = "تخصص: تعمیرات موتور، گیربکس اتوماتیک، صافکاری PDR و عیب‌یابی کامپیوتری خودرو.",
                workingHours = "شنبه-پنجشنبه 8:30 تا 19",
                reviewCount = 43,
                phoneNumber = "05138401201",
                description = "کلینیک تخصصی آرمان با بیش از 1240 خدمت موفق و میانگین پاسخگویی 15 دقیقه، دارای کارشناسان مجرب و تجهیزات پیشرفته عیب‌یابی به همراه گارانتی معتبر قطعات.",
                images = listOf(IMG_REPAIR_CLINIC, IMG_PDR_WORKSHOP, IMG_GARAGE_EXTERIOR),
                tags = listOf(Tag.TAMIR, Tag.NAGHASHI, Tag.POLISH, Tag.PDR, Tag.KARSHENASI),
                reviews = listOf(
                    ShopReview(
                        id = "rev-1",
                        authorName = "حسین کریمی",
                        rating = 5.0,
                        date = "1404/12/08",
                        comment = "صافکاری بدون رنگ گلگیر جلو عالی انجام شد، تحویل دقیقاً سر موعد بود."
                    ),
                    ShopReview(
                        id = "rev-2",
                        authorName = "سارا محمدی",
                        rating = 4.5,
                        date = "1404/11/24",
                        comment = "برخورد پرسنل بسیار حرفه‌ای و قیمت‌گذاری شفاف نسبت به بقیه جاها."
                    ),
                    ShopReview(
                        id = "rev-3",
                        authorName = "مهدی رضایی",
                        rating = 4.0,
                        date = "1404/11/10",
                        comment = "کار نقاشی تمیز بود، فقط شلوغ بودند و یک روز دیرتر تحویل دادند."
                    )
                )
            ),
            Shop(
                id = 2,
                name = "چشم انداز کلینیک",
                location = "تهران",
                rating = 3.3,
                distance = 86,
                job = JobType.HAMMER,
                validated = false,
                price = "اقتصادی",
                jobs = 856,
                responseTime = 20,
                specialty = "تخصص: صافکاری بی‌رنگ بدنه، شاسی‌کشی تخصصی و پولیش سرامیکی.",
                workingHours = "شنبه-پنجشنبه 9 تا 18:30",
                reviewCount = 29,
                phoneNumber = "02188702210",
                description = "چشم‌انداز کلینیک ارائه‌دهنده خدمات صافکاری و احیای بدنه با تعرفه‌های اقتصادی و تحویل سریع در تهران.",
                images = listOf(IMG_PDR_WORKSHOP, IMG_GARAGE_EXTERIOR, IMG_REPAIR_CLINIC),
                tags = listOf(Tag.POLISH, Tag.SAFKARI, Tag.BADANE),
                reviews = listOf(
                    ShopReview(
                        id = "rev-4",
                        authorName = "امیرحسین نادری",
                        rating = 4.0,
                        date = "1404/12/02",
                        comment = "نسبت به قیمت خیلی منصفانه کار می‌کنند، پولیش بدنه راضی‌کننده بود."
                    ),
                    ShopReview(
                        id = "rev-5",
                        authorName = "رضا اکبری",
                        rating = 3.5,
                        date = "1404/11/19",
                        comment = "سرعت کار خوب است ولی بهتر بود هماهنگی تحویل دقیق‌تر باشد."
                    )
                )
            ),
            Shop(
                id = 3,
                name = "تعمیرگاه غزنوی",
                location = "مشهد",
                rating = 3.5,
                distance = 43,
                job = JobType.REPAIR,
                validated = true,
                price = "گران",
                jobs = 342,
                responseTime = 25,
                specialty = "تخصص: تعمیرات تخصصی جلوبندی، سپرسازی و بازسازی قطعات خودروهای داخلی و وارداتی.",
                workingHours = "شنبه-چهارشنبه 8 تا 18",
                reviewCount = 18,
                phoneNumber = "05136054412",
                description = "تعمیرگاه غزنوی با استفاده از قطعات اصلی و کارشناسان تایید شده، خدمات کامل تعمیر و سپرسازی را با ضمانت ارائه می‌دهد.",
                images = emptyList(),
                tags = listOf(Tag.TAMIR, Tag.SEPAR),
                reviews = listOf(
                    ShopReview(
                        id = "rev-6",
                        authorName = "فرهاد حسینی",
                        rating = 4.5,
                        date = "1404/12/01",
                        comment = "قطعات کاملاً اصلی استفاده کردند و ضمانت کتبی دادند."
                    )
                )
            ),
            Shop(
                id = 4,
                name = "نقاشی اعتماد",
                location = "تبریز",
                rating = 5.0,
                distance = 12,
                job = JobType.PAINT,
                validated = true,
                price = "متوسط",
                jobs = 2100,
                responseTime = 10,
                specialty = "تخصص: نقاشی کوره‌ای استاندارد، ترکیب رنگ کامپیوتری و پولیش چندمرحله‌ای.",
                workingHours = "شنبه-پنجشنبه 8 تا 20",
                reviewCount = 112,
                phoneNumber = "04133329088",
                description = "نقاشی اعتماد با اتاق رنگ تمام‌اتوماتیک و بیش از 2100 پروژه موفق، بالاترین رضایت مشتریان را در تبریز دارد.",
                images = emptyList(),
                tags = listOf(Tag.NAGHASHI, Tag.POLISH, Tag.RANG),
                reviews = listOf(
                    ShopReview(
                        id = "rev-7",
                        authorName = "بهرام علیزاده",
                        rating = 5.0,
                        date = "1404/12/14",
                        comment = "ترکیب رنگ فوق‌العاده دقیق بود، اصلاً تفاوت رنگ مشخص نیست!"
                    ),
                    ShopReview(
                        id = "rev-8",
                        authorName = "نیلوفر قاسمی",
                        rating = 5.0,
                        date = "1404/12/04",
                        comment = "پاسخگویی سریع و کیفیت بی‌نظیر اتاق رنگ."
                    )
                )
            ),
            Shop(
                id = 5,
                name = "نقاشی و صافکاری نامی",
                location = "تهران",
                rating = 4.7,
                distance = 23,
                job = JobType.PAINT,
                validated = false,
                price = "اقتصادی",
                jobs = 567,
                responseTime = 18,
                specialty = "تخصص: صافکاری PDR، لیسه‌گیری حرفه‌ای و نقاشی موضعی بدنه.",
                workingHours = "شنبه-پنجشنبه 9 تا 19",
                reviewCount = 51,
                phoneNumber = "02144219833",
                description = "مرکز نامی متخصص در رفع فرورفتگی‌های بدون رنگ و نقاشی موضعی با حفظ رنگ فابریک کارخانه.",
                images = listOf(IMG_PAINT_BOOTH, IMG_PDR_WORKSHOP, IMG_GARAGE_EXTERIOR),
                tags = listOf(Tag.TAMIR, Tag.NAGHASHI, Tag.POLISH, Tag.PDR),
                reviews = listOf(
                    ShopReview(
                        id = "rev-9",
                        authorName = "کیوان شریفی",
                        rating = 4.8,
                        date = "1404/12/09",
                        comment = "لیسه‌گیری درب شاگرد خیلی تمیز درآمد، عالی بود."
                    )
                )
            ),
            Shop(
                id = 6,
                name = "صافکاری محمود",
                location = "اصفهان",
                rating = 3.8,
                distance = 387,
                job = JobType.HAMMER,
                validated = true,
                price = "متوسط",
                jobs = 432,
                responseTime = 30,
                specialty = "تخصص: صافکاری سنتی و مدرن، بازسازی تصادفات سنگین و پولیش بدنه.",
                workingHours = "شنبه-پنجشنبه 8:30 تا 18",
                reviewCount = 34,
                phoneNumber = "03132245510",
                description = "صافکاری محمود در اصفهان با سابقه طولانی در بازسازی بدنه خودروهای تصادفی با دقت بالا.",
                images = listOf(IMG_GARAGE_EXTERIOR, IMG_REPAIR_CLINIC, IMG_PAINT_BOOTH),
                tags = listOf(Tag.POLISH, Tag.SAFKARI, Tag.BADANE),
                reviews = listOf(
                    ShopReview(
                        id = "rev-10",
                        authorName = "مسعود جعفری",
                        rating = 4.0,
                        date = "1404/11/28",
                        comment = "استادکار باتجربه و خوش‌قول، کار شاسی‌کشی بی‌نقص انجام شد."
                    )
                )
            )
        )

        val defaultRequests = listOf(
            RepairRequest(
                id = "req-1",
                info = "خوردگی گلگیر جلو",
                carType = "پژو پارس TU5",
                color = "سفید",
                location = "مشهد",
                date = "1405/01/04",
                description = "گلگیر جلو سمت راننده ضربه خورده و نیاز به صافکاری و رنگ‌آمیزی دارد.",
                isCompleted = true,
                isEmergency = false,
                offersCount = 3,
                targetShopName = "آرمان کلینیک"
            ),
            RepairRequest(
                id = "req-2",
                info = "تو رفتگی در شاگرد",
                carType = "پژو پارس TU5",
                color = "سفید",
                location = "مشهد",
                date = "1404/12/11",
                description = "درب جلو سمت شاگرد دچار فرورفتگی سطحی بدون رنگ‌ریختگی شده است (مناسب PDR).",
                isCompleted = true,
                isEmergency = false,
                offersCount = 2
            ),
            RepairRequest(
                id = "req-3",
                info = "تنظیم فرمان",
                carType = "پژو پارس TU5",
                color = "سفید",
                location = "مشهد",
                date = "1404/09/14",
                description = "خودرو در سرعت‌های بالا به سمت راست کشیده می‌شود و نیاز به میزان فرمان دارد.",
                isCompleted = false,
                isEmergency = true,
                offersCount = 2
            ),
            RepairRequest(
                id = "req-4",
                info = "تعویض لنت‌های جلو",
                carType = "پژو پارس TU5",
                color = "سفید",
                location = "مشهد",
                date = "1404/10/12",
                description = "هنگام ترمزگیری صدای سایش از چرخ‌های جلو شنیده می‌شود.",
                isCompleted = false,
                isEmergency = false,
                offersCount = 0
            )
        )

        val defaultNotifications = listOf(
            NotificationItem(
                id = "notif-1",
                title = "پیشنهاد جدید",
                message = "تعمیرگاه آرمان برای درخواست شما پیشنهاد ارسال کرد",
                time = "2 دقیقه پیش",
                isRead = false,
                timeline = "امروز"
            ),
            NotificationItem(
                id = "notif-2",
                title = "تایید درخواست",
                message = "درخواست شما با موفقیت ثبت شد",
                time = "1 ساعت پیش",
                isRead = true,
                timeline = "امروز"
            ),
            NotificationItem(
                id = "notif-3",
                title = "تخفیف ویژه",
                message = "تا ۲۰٪ تخفیف برای تعمیرات تابستانی",
                time = "روز گذشته",
                isRead = true,
                timeline = "دیروز"
            ),
            NotificationItem(
                id = "notif-4",
                title = "تجربه خود در کلینیک آرمان را به اشتراک بگذارید",
                message = "با امتیاز و ثبت نظر به بهبود کیفیت برنامه کمک کنید",
                time = "1404/12/11",
                isRead = true,
                timeline = "قدیمی"
            )
        )

        val defaultAccount = AccountDetail(
            firstName = "محمد",
            lastName = "الهی",
            phoneNumber = "09155776012",
            email = "mohammad.h.elahii@gmail.com",
            avatarRes = CoreUiR.drawable.ic_account
        )
    }
}
