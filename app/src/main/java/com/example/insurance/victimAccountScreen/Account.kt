package com.example.insurance.victimAccountScreen

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.example.insurance.R

data class AccountDetail(
    val fNmae: String,
    val lName: String,
    val phoneNumber: String,
    val email: String,
    val pfp: Int
)
val AccountItem = AccountDetail(
    "محمد",
    "الهی",
    "09155776012",
    "mohammad.h.elahii@gmail.com",
    R.drawable.ic_account
)

val avatarOptions = listOf(
    R.drawable.ic_account,
    R.drawable.ic_frown, // Replace with your actual drawable resource files
    R.drawable.ic_smiley,
    R.drawable.ic_wink,
    R.drawable.ic_netural
)