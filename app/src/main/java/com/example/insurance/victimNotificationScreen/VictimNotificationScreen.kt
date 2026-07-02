package com.example.insurance.victimNotificationScreen


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.insurance.ui.theme.gradient

@Composable
fun NotificationsScreen(
    navController: NavController,
) {
    // Convert static list to a mutable state so UI updates when marked as read
    var notificationList by remember { mutableStateOf(initialNotifications) }

    // Grouping the notifications by their timeline property ("امروز", "دیروز")
    val groupedNotifications = remember(notificationList) {
        notificationList.groupBy { it.timeline }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(16.dp))

                // Top Header Row with Title and "Mark all as read" button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "اعلان ها",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "آخرین اطلاعیه ها و پیشنهادها",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(0.8f)
                        )
                    }

                    Text(
                        text = "خواندن همه",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .background(color = MaterialTheme.colorScheme.onBackground, shape = RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                // Map over list and set all 'read' states to true
                                notificationList = notificationList.map { it.copy(read = true) }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(16.dp))

                // Scrollable List displaying headers and item items
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    groupedNotifications.forEach { (timelineSection, messageList) ->
                        // 1. Time Category Header
                        item {
                            TimelineHeader(title = timelineSection)
                        }

                        // 2. Notifications falling under this category
                        items(messageList) { notification ->
                            NotificationItem(notification)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineHeader(title: String) {
    Box(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .background(
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,

        )
    }
}

@Composable
fun NotificationItem(notification: Notification) {
    // Dynamic background changes cleaner from unread to read state
    val cardBackground = if (notification.read) {
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 16.sp
                )

                if (!notification.read) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(50))
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = notification.message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = notification.time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
            )
        }
    }
}