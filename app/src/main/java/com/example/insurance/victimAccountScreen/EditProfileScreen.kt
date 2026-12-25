package com.example.insurance.victimAccountScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insurance.R
import com.example.insurance.data.model.AccountDetail
import com.example.insurance.data.model.avatarOptions
import com.example.insurance.ui.components.AppLabeledTextField
import com.example.insurance.ui.components.ScreenTopBar
import com.example.insurance.util.InputValidators

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    account: AccountDetail,
    onBackClick: () -> Unit,
    onEditSubmit: (AccountDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    var firstName by rememberSaveable { mutableStateOf(account.firstName) }
    var lastName by rememberSaveable { mutableStateOf(account.lastName) }
    var phoneNumber by rememberSaveable { mutableStateOf(account.phoneNumber) }
    var email by rememberSaveable { mutableStateOf(account.email) }
    var selectedAvatarRes by rememberSaveable { mutableIntStateOf(account.avatarRes) }

    var showAvatarSheet by remember { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val firstNameError = if (showErrors && firstName.isBlank()) "نام الزامی است" else null
    val lastNameError = if (showErrors && lastName.isBlank()) "نام خانوادگی الزامی است" else null
    val emailError = if (showErrors && !InputValidators.isValidEmail(email)) "فرمت ایمیل معتبر نیست" else null
    val phoneError = if (showErrors && !InputValidators.isValidPhone(phoneNumber)) "شماره تماس باید ۱۱ رقم و با 09 شروع شود" else null

    fun submitEdit() {
        val isValid = firstName.isNotBlank() &&
            lastName.isNotBlank() &&
            InputValidators.isValidEmail(email) &&
            InputValidators.isValidPhone(phoneNumber)

        if (!isValid) {
            showErrors = true
            return
        }

        onEditSubmit(
            AccountDetail(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phoneNumber = phoneNumber.trim(),
                email = email.trim(),
                avatarRes = selectedAvatarRes
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            ScreenTopBar(
                title = "اطلاعات شخصی",
                onBackClick = onBackClick
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .clickable { showAvatarSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = selectedAvatarRes),
                        contentDescription = "تصویر حساب کاربری",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.BottomStart)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        contentDescription = "ویرایش تصویر",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            AppLabeledTextField(
                label = "نام",
                value = firstName,
                onValueChange = { firstName = it },
                errorMessage = firstNameError
            )

            Spacer(Modifier.height(12.dp))

            AppLabeledTextField(
                label = "نام خانوادگی",
                value = lastName,
                onValueChange = { lastName = it },
                errorMessage = lastNameError
            )

            Spacer(Modifier.height(12.dp))

            AppLabeledTextField(
                label = "ایمیل",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email,
                errorMessage = emailError
            )

            Spacer(Modifier.height(12.dp))

            AppLabeledTextField(
                label = "شماره تماس",
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done,
                errorMessage = phoneError
            )

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = ::submitEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "اعمال تغییرات",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAvatarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "انتخاب تصویر حساب کاربری",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                ) {
                    items(
                        items = avatarOptions,
                        key = { it }
                    ) { avatarRes ->
                        val isSelected = selectedAvatarRes == avatarRes
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable {
                                    selectedAvatarRes = avatarRes
                                    showAvatarSheet = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = avatarRes),
                                contentDescription = "گزینه تصویر پروفایل",
                                modifier = Modifier.size(40.dp),
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
