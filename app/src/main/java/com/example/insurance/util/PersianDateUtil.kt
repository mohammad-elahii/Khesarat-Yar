package com.example.insurance.util

import java.util.Calendar

object PersianDateUtil {

    /**
     * Converts a Gregorian date (year, month 1..12, day 1..31) to a Jalali (Shamsi) formatted string `yyyy/MM/dd`.
     */
    fun gregorianToJalali(gYear: Int, gMonth: Int, gDay: Int): String {
        val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        val gy = gYear - 1600
        val gm = gMonth - 1
        val gd = gDay - 1

        var gDayNo = 365 * gy + (gy + 3) / 4 - (gy + 99) / 100 + (gy + 399) / 400
        for (i in 0 until gm) {
            gDayNo += gDaysInMonth[i]
        }
        if (gm > 1 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) {
            gDayNo++
        }
        gDayNo += gd

        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var i = 0
        while (i < 11 && jDayNo >= jDaysInMonth[i]) {
            jDayNo -= jDaysInMonth[i]
            i++
        }
        val jm = i + 1
        val jd = jDayNo + 1

        return "%04d/%02d/%02d".format(jy, jm, jd)
    }

    fun todayJalali(calendar: Calendar = Calendar.getInstance()): String {
        return gregorianToJalali(
            gYear = calendar.get(Calendar.YEAR),
            gMonth = calendar.get(Calendar.MONTH) + 1,
            gDay = calendar.get(Calendar.DAY_OF_MONTH)
        )
    }
}

object InputValidators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val IRAN_PHONE_REGEX = Regex("^09\\d{9}$")

    fun isValidEmail(email: String): Boolean = email.isBlank() || EMAIL_REGEX.matches(email.trim())

    fun isValidPhone(phone: String): Boolean = phone.isBlank() || IRAN_PHONE_REGEX.matches(phone.trim())
}
