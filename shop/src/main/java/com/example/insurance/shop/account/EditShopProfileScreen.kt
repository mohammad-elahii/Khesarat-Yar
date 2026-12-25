package com.example.insurance.shop.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insurance.shop.data.model.ShopProfile
import com.example.insurance.shop.ui.components.ShopLabeledTextField
import com.example.insurance.shop.ui.components.ShopScreenTopBar

@Composable
fun EditShopProfileScreen(
    profile: ShopProfile,
    onBackClick: () -> Unit,
    onSaveProfile: (ShopProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var shopName by remember(profile) { mutableStateOf(profile.name) }
    var ownerName by remember(profile) { mutableStateOf(profile.ownerName) }
    var location by remember(profile) { mutableStateOf(profile.location) }
    var phone by remember(profile) { mutableStateOf(profile.phoneNumber) }
    var workingHours by remember(profile) { mutableStateOf(profile.workingHours) }
    var specialty by remember(profile) { mutableStateOf(profile.specialty) }

    var shopNameError by remember { mutableStateOf<String?>(null) }
    var ownerNameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShopScreenTopBar(
                title = "ویرایش اطلاعات کلینیک",
                onBackClick = onBackClick
            )

            ShopLabeledTextField(
                label = "نام کلینیک / تعمیرگاه",
                value = shopName,
                onValueChange = {
                    shopName = it
                    shopNameError = null
                },
                errorMessage = shopNameError
            )

            ShopLabeledTextField(
                label = "نام مدیر کلینیک",
                value = ownerName,
                onValueChange = {
                    ownerName = it
                    ownerNameError = null
                },
                errorMessage = ownerNameError
            )

            ShopLabeledTextField(
                label = "نشانی",
                value = location,
                onValueChange = { location = it }
            )

            ShopLabeledTextField(
                label = "شماره تماس",
                value = phone,
                onValueChange = {
                    phone = it.filter { ch -> ch.isDigit() }
                    phoneError = null
                },
                errorMessage = phoneError,
                keyboardType = KeyboardType.Phone
            )

            ShopLabeledTextField(
                label = "ساعات کاری",
                value = workingHours,
                onValueChange = { workingHours = it }
            )

            ShopLabeledTextField(
                label = "تخصص‌ها و خدمات",
                value = specialty,
                onValueChange = { specialty = it },
                singleLine = false,
                maxLines = 3,
                imeAction = ImeAction.Done
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    shopNameError = if (shopName.isBlank()) "نام کلینیک الزامی است" else null
                    ownerNameError = if (ownerName.isBlank()) "نام مدیر الزامی است" else null
                    phoneError = if (phone.length < 8) "شماره تماس معتبر نیست" else null
                    if (shopNameError == null && ownerNameError == null && phoneError == null) {
                        onSaveProfile(
                            profile.copy(
                                name = shopName.trim(),
                                ownerName = ownerName.trim(),
                                location = location.trim(),
                                phoneNumber = phone.trim(),
                                workingHours = workingHours.trim(),
                                specialty = specialty.trim()
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "ذخیره تغییرات",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
