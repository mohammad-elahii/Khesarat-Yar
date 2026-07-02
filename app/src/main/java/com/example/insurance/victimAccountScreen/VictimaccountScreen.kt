package com.example.insurance.victimAccountScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.insurance.R
import com.example.insurance.navigation.EditProfile
import com.example.insurance.navigation.UnderConstruction
import com.example.insurance.ui.theme.errorLight

@Composable
fun AccountScreen(
    navController: NavController,
    account: AccountDetail,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
    ) { padding ->
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(32.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = MaterialTheme.colorScheme.background,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = account.pfp),
                        contentDescription = "Profile",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "${account.fNmae} ${account.lName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp
                )

                Spacer(Modifier.height(16.dp))

                // Menu Items with navigation
                AccountMenuItem(
                    title = "اطلاعات شخصی",
                    icon = R.drawable.ic_account,
                    onClick = { navController.navigate(EditProfile) }
                )

                AccountMenuItem(
                    title = "تنظیمات",
                    icon = R.drawable.ic_setting,
                    onClick = { navController.navigate(UnderConstruction(title = "تنظیمات")) }
                )

                AccountMenuItem(
                    title = "راهنما",
                    icon = R.drawable.ic_help,
                    onClick = { navController.navigate(UnderConstruction(title = "راهنما")) }
                )

                AccountMenuItem(
                    title = "شرایط و مقررات",
                    icon = R.drawable.ic_term,
                    onClick = { navController.navigate(UnderConstruction(title = "شرایط و مقررات")) }
                )

                AccountMenuItem(
                    title = "خروج از حساب",
                    icon = R.drawable.ic_log_out,
                    onClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = MaterialTheme.colorScheme.background,
            title = {
                Text(
                    text = "خروج از حساب کاربری",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Text(
                    text = "آیا مطمئن هستید که می‌خواهید از حساب خود خارج شوید؟",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        navController.navigate(UnderConstruction(title = "خروج از حساب"))
                    }
                ) {
                    Text(
                        text = "خروج",
                        color = errorLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text(text = "انصراف", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            shape = RoundedCornerShape(15)
        )
    }
}

@Composable
fun AccountMenuItem(
    title: String,
    icon: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.onBackground,
                        shape = CircleShape
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = title,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(Modifier.width(8.dp))

            Row(
                modifier = Modifier.weight(1f), // ✅ Improvement: Uses weight instead of fillMaxWidth to layout cleanly next to the icon
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black
                )

                Icon(
                    painter = painterResource(R.drawable.ic_arrow),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}