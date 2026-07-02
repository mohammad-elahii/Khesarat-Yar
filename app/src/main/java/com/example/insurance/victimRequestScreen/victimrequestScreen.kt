package com.example.insurance.victimRequestScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.insurance.R
import com.example.insurance.components.bottomNavItems
import com.example.insurance.ui.theme.gradient
import io.ktor.util.hex

enum class RequestFilter(val displayName: String) {
    ALL("همه"),
    PENDING("در انتظار"),
    DONE("تکمیل شده")
}

data class Requests(
    val info: String,
    val carType: String,
    val color: String,
    val location: String,
    val date: String,
    val description: String,
    val situation: Boolean, // true = completed, false = pending
    val emergency: Boolean = false
)

val requests = listOf(
    Requests(
        info = "خوردگی گلگیر جلو",
        carType = "پژو پارس TU5",
        color = "سفید",
        location = "مشهد",
        date = "4/1/1405",
        description = "گلگیر جلو سمت راننده ضربه خورده و لقه",
        situation = true,
        emergency = false
    ),

    Requests(
        info = "تو رفتگی در شاگرد",
        carType = "پژو پارس TU5",
        color = "سفید",
        location = "مشهد",
        date = "11/12/1404",
        description = "گلگیر جلو سمت راننده ضربه خورده و لقه",
        situation = true,
        emergency = false
    ),

    Requests(
        info = "تنظیم فرمان",
        carType = "پژو پارس TU5",
        color = "سفید",
        location = "مشهد",
        date = "14/09/1404",
        description = "گلگیر جلو سمت راننده ضربه خورده و لقه",
        situation = false,
        emergency = false
    ),
    Requests(
        info = "تعویض لنت های جلو",
        carType = "پژو پارس TU5",
        color = "سفید",
        location = "مشهد",
        date = "12/10/1404",
        description = "گلگیر جلو سمت راننده ضربه خورده و لقه",
        situation = false,
        emergency = false
    )


)

@Composable
fun VictimRequestScreen(
    modifier: Modifier = Modifier,
    requests: List<Requests> = com.example.insurance.victimRequestScreen.requests,
    navController: NavController,
) {
    var selectedFilter by remember { mutableStateOf(RequestFilter.ALL) }

    val filteredRequests = remember(requests, selectedFilter) {
        when (selectedFilter) {
            RequestFilter.ALL -> requests
            RequestFilter.PENDING -> requests.filter { !it.situation }
            RequestFilter.DONE -> requests.filter { it.situation }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,

        ) { padding ->

        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            colors = CardDefaults.cardColors(
                MaterialTheme.colorScheme.primary
            ),
        ) {
            if (filteredRequests.isEmpty() && requests.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "نتیجه‌ای یافت نشد",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                }
            } else if (requests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_submit),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "هنوز درخواستی ثبت نکرده اید",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "برای ثبت درخواست جدید روی دکمه + کلیک کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxSize()
                ) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "درخواست های من",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${filteredRequests.size} درخواست",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Divider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    item {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(RequestFilter.entries) { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = {
                                        Text(
                                            filter.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(

                                        containerColor = MaterialTheme.colorScheme.onBackground,
                                        labelColor = MaterialTheme.colorScheme.secondary,
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    items(filteredRequests) { request ->
                        RequestItems(request)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }


        }
    }
}


@Composable
fun RequestItems(requests: Requests) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        onClick = {},
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onBackground
        )
    ) {
        Row(
            modifier = Modifier
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                .background(color = MaterialTheme.colorScheme.onBackground)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                    .padding(12.dp)
            ) {
                if (requests.situation) {
                    Icon(
                        painterResource(R.drawable.ic_normal),
                        contentDescription = null,
                        tint = Color(0XFF9EC57F),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        painterResource(R.drawable.ic_urgent),
                        contentDescription = null,
                        tint = Color(0XFFE45826),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(start = 8.dp)) {
                Row(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(30)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp),

                        ) {
                        Text(
                            requests.info,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${requests.carType} - ${requests.color}",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                    }
                }
                Spacer(Modifier.height(8.dp))
                Row() {
                    Row(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(30)
                            )
                            .padding(top = 4.dp, end = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_location),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))

                        Text(
                            requests.location,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(30)
                            )
                            .padding(all = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {

                        Text(
                            requests.date,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

            }
        }
    }
}