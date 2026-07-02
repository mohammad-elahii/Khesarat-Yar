package com.example.insurance.victimAccountScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.insurance.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfilescreen(
    navController: NavController,
    account: AccountDetail,
    onEditsubmit: (AccountDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    var fnameField by remember { mutableStateOf(TextFieldValue(account.fNmae)) }
    var lnameField by remember { mutableStateOf(TextFieldValue(account.lName)) }
    var phoneNumberField by remember { mutableStateOf(TextFieldValue(account.phoneNumber)) }
    var emailField by remember { mutableStateOf(TextFieldValue(account.email)) }

    var selectedPfpRes by remember { mutableStateOf(account.pfp) }
    var showAvatarSheet by remember { mutableStateOf(false) }

    fun submitEdit() {
        if (fnameField.text.isBlank() || lnameField.text.isBlank()) return

        val newAccount = AccountDetail(
            fNmae = fnameField.text,
            lName = lnameField.text,
            phoneNumber = phoneNumberField.text,
            email = emailField.text,
            pfp = selectedPfpRes // Saves the newly selected avatar ID
        )

        onEditsubmit(newAccount)
        navController.popBackStack()
    }

    Scaffold(
        containerColor = Color.Transparent,
    ) { padding ->
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clickable { showAvatarSheet = true }, // Opens sheet on tap
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = MaterialTheme.colorScheme.background,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = selectedPfpRes),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.size(60.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.BottomStart)
                            .background(MaterialTheme.colorScheme.onPrimary, CircleShape)
                            .clickable { showAvatarSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_edit), // Replace with your pencil/edit icon asset if available
                            contentDescription = "Edit Avatar",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    Text("نام", style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fnameField,
                        onValueChange = { fnameField = it },
                        shape = RoundedCornerShape(30),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    Text(
                        "نام خانوادگی",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = lnameField,
                        onValueChange = { lnameField = it },
                        shape = RoundedCornerShape(30),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    Text("ایمیل", style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = emailField,
                        onValueChange = { emailField = it },
                        shape = RoundedCornerShape(30),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    Text(
                        "شماره تماس",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phoneNumberField,
                        onValueChange = { phoneNumberField = it },
                        shape = RoundedCornerShape(30),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                    )
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = { submitEdit() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "اعمال تغییرات",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // --- BOTTOM SHEET MODAL SELECTOR ---
    if (showAvatarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.primary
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
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Displays avatars in an elegant grid format
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                ) {
                    items(avatarOptions) { avatarRes ->
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedPfpRes == avatarRes) MaterialTheme.colorScheme.onBackground.copy(
                                        0.2f
                                    )
                                    else MaterialTheme.colorScheme.onBackground
                                )
                                .clickable {
                                    selectedPfpRes = avatarRes
                                    showAvatarSheet = false // Automatically dismisses on pick
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = avatarRes),
                                contentDescription = "Avatar Option",
                                modifier = Modifier.size(40.dp),
                                tint = if (selectedPfpRes == avatarRes) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}