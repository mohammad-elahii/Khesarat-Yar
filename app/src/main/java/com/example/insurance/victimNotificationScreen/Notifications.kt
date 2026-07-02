package com.example.insurance.victimNotificationScreen
data class Notification(
    val title: String,
    val message: String,
    val time: String,
    val read: Boolean,
    val timeline: String // Added to categorize: "امروز" (Today), "دیروز" (Yesterday), etc.
)

val initialNotifications = listOf(
    Notification(
        "پیشنهاد جدید",
        "تعمیرگاه آرمان برای درخواست شما پیشنهاد ارسال کرد",
        "2 دقیقه پیش",
        false,
        "امروز"
    ),
    Notification(
        "تایید درخواست",
        "درخواست شما با موفقیت ثبت شد",
        "1 ساعت پیش",
        true,
        "امروز"
    ),
    Notification(
        "تخفیف ویژه",
        "تا ۲۰٪ تخفیف برای تعمیرات تابستانی",
        "روز گذشته",
        true,
        "دیروز"
    ),
    Notification(
        "تجربه خود در کلینیک آرمان را به اشتراک بگذارید",
        "با امتیاز و ثبت نظر به بهبود کیفیت برنامه کمک کنید",
        "1404/12/11",
        true,
        "قدیمی"
    ),
)