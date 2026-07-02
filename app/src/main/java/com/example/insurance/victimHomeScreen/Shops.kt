package com.example.insurance.victimHomeScreen

import com.example.insurance.R


data class Shops(
    val id: Int,
    val name: String,
    val location: String,
    val rating: Double,
    val distance: Int,
    val job: Job,
    val validated: Boolean = false,
    val price: String,
    val jobs: Int,
    val responseTime: Int,
    val images: List<String>? = null,
    val tags: List<Tag>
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


data class Job(
    val icon: Int
)

object Jobs {
    val Paint = Job(R.drawable.ic_paint)
    val Repair = Job(R.drawable.ic_repair)
    val Hammer = Job(R.drawable.ic_hammer)
}

val shops = listOf<Shops>(
    Shops(
        1,
        "آرمان کلینیک",
        "مشهد",
        4.3,
        42,
        Jobs.Repair,
        validated = true,
        price = "متوسط",
        jobs = 1240,
        responseTime = 15,
        images = listOf(
            "https://lirp.cdn-website.com/b6237ede/dms3rep/multi/opt/welcome-430w.png",
            "https://www.bultannews.com/files/fa/news/1398/3/18/1117324_362.jpg",
            "https://etarh.com/wp-content/uploads/2021/02/car-clinic-3.jpg"
        ),
        tags = listOf(Tag.TAMIR, Tag.NAGHASHI, Tag.POLISH, Tag.PDR, Tag.KARSHENASI)
    ),
    Shops(
        2,
        "چشم انداز کلینیک",
        "تهران",
        3.3,
        86,
        Jobs.Hammer,
        validated = false,
        price = "اقتصادی",
        jobs = 856,
        responseTime = 20,
        images = listOf(
            "https://lirp.cdn-website.com/b6237ede/dms3rep/multi/opt/welcome-430w.png",
            "https://www.bultannews.com/files/fa/news/1398/3/18/1117324_362.jpg",
            "https://etarh.com/wp-content/uploads/2021/02/car-clinic-3.jpg"
        ),
        tags = listOf(Tag.POLISH, Tag.SAFKARI, Tag.BADANE)
    ),
    Shops(
        3,
        "تعمیرگاه غزنوی",
        "مشهد",
        3.5,
        43,
        Jobs.Repair,
        validated = true,
        price = "گران",
        jobs = 342,
        responseTime = 25,
        tags = listOf(Tag.TAMIR, Tag.SEPAR)
    ),
    Shops(
        4,
        "نقاشی اعتماد",
        "تبریز",
        5.0,
        12,
        Jobs.Paint,
        validated = true,
        price = "متوسط",
        jobs = 2100,
        responseTime = 10,
        tags = listOf(Tag.NAGHASHI, Tag.POLISH)
    ),
    Shops(
        5,
        "نقاشی و صافکاری نامی",
        "تهران",
        4.7,
        23,
        Jobs.Paint,
        validated = false,
        price = "اقتصادی",
        jobs = 567,
        responseTime = 18,
        images = listOf(
            "https://lirp.cdn-website.com/b6237ede/dms3rep/multi/opt/welcome-430w.png",
            "https://www.bultannews.com/files/fa/news/1398/3/18/1117324_362.jpg",
            "https://etarh.com/wp-content/uploads/2021/02/car-clinic-3.jpg"
        ),
        tags = listOf(Tag.TAMIR, Tag.NAGHASHI, Tag.POLISH, Tag.PDR)
    ),
    Shops(
        6,
        "صافکاری محمود",
        "اصفهان",
        3.8,
        387,
        Jobs.Hammer,
        validated = true,
        price = "متوسط",
        jobs = 432,
        responseTime = 30,
        images = listOf(
            "https://lirp.cdn-website.com/b6237ede/dms3rep/multi/opt/welcome-430w.png",
            "https://www.bultannews.com/files/fa/news/1398/3/18/1117324_362.jpg",
            "https://etarh.com/wp-content/uploads/2021/02/car-clinic-3.jpg"
        ),
        tags = listOf(Tag.POLISH, Tag.SAFKARI, Tag.BADANE)
    )
)



