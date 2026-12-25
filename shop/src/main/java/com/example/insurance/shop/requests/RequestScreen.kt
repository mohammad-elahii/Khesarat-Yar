package com.example.insurance.shop.requests

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.insurance.core.ui.R as CoreUiR
import com.example.insurance.shop.R
import com.example.insurance.shop.data.model.IncomingRequest
import com.example.insurance.shop.data.model.IncomingRequestFilter
import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.ui.components.ShopEmptyStateView
import com.example.insurance.shop.ui.components.ShopLabeledTextField
import com.example.insurance.shop.ui.components.formatToman
import com.example.insurance.ui.theme.completedGreen
import com.example.insurance.ui.theme.errorLight
import com.example.insurance.ui.theme.urgentOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestScreen(
    requests: List<IncomingRequest>,
    totalRequestCount: Int,
    searchQuery: String,
    selectedFilter: IncomingRequestFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (IncomingRequestFilter) -> Unit,
    onSendOffer: (requestId: String, priceToman: Long, estimatedDays: Int, note: String) -> Unit,
    onDeclineRequest: (requestId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var offerTarget by remember { mutableStateOf<IncomingRequest?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "requests_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "درخواست‌های دریافتی",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${requests.size} مورد از $totalRequestCount درخواست فعال • برای ارسال پیشنهاد لمس کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "جستجو بر اساس خودرو، مشتری یا عنوان...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "جستجو",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = IncomingRequestFilter.entries,
                            key = { it.name }
                        ) { filter ->
                            val isSelected = selectedFilter == filter
                            FilterChip(
                                selected = isSelected,
                                onClick = { onFilterSelected(filter) },
                                label = {
                                    Text(
                                        text = filter.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )
                        }
                    }
                }
            }

            if (requests.isEmpty()) {
                item(key = "empty_requests") {
                    ShopEmptyStateView(
                        iconRes = CoreUiR.drawable.ic_list,
                        title = "درخواستی یافت نشد",
                        subtitle = "فیلتر یا عبارت جستجو را تغییر دهید"
                    )
                }
            } else {
                items(
                    items = requests,
                    key = { it.id }
                ) { item ->
                    IncomingRequestCard(
                        request = item,
                        onOpenOfferSheet = { offerTarget = item },
                        onDecline = { onDeclineRequest(item.id) }
                    )
                }
            }
        }
    }

    offerTarget?.let { target ->
        SendOfferBottomSheet(
            request = target,
            onDismiss = { offerTarget = null },
            onSubmitOffer = { price, days, note ->
                onSendOffer(target.id, price, days, note)
                offerTarget = null
            }
        )
    }
}

@Composable
private fun IncomingRequestCard(
    request: IncomingRequest,
    onOpenOfferSheet: () -> Unit,
    onDecline: () -> Unit
) {
    var expanded by rememberSaveable(request.id) { mutableStateOf(false) }
    val isOfferSent = request.status == IncomingRequestStatus.OFFER_SENT

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isOfferSent) {
                completedGreen.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = when {
                                isOfferSent -> completedGreen.copy(alpha = 0.12f)
                                request.isEmergency -> errorLight.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.primaryContainer
                            },
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        painter = painterResource(CoreUiR.drawable.ic_hammer),
                        contentDescription = null,
                        tint = when {
                            isOfferSent -> completedGreen
                            request.isEmergency -> errorLight
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = request.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (request.isEmergency) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "فوری",
                                style = MaterialTheme.typography.labelSmall,
                                color = errorLight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(errorLight.copy(alpha = 0.14f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "${request.carType} (${request.color}) • ${request.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(CoreUiR.drawable.ic_location),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${request.city} • ${request.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = request.status.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isOfferSent) completedGreen else urgentOrange,
                            modifier = Modifier
                                .background(
                                    color = (if (isOfferSent) completedGreen else urgentOrange).copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = request.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (isOfferSent && request.sentOfferPriceToman != null) {
                        Spacer(Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = completedGreen.copy(alpha = 0.1f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "پیشنهاد ارسال‌شده: ${formatToman(request.sentOfferPriceToman)} • زمان اجرا: ${request.sentOfferDays ?: 1} روز",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = completedGreen
                                )
                                if (!request.sentOfferNote.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = request.sentOfferNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenOfferSheet,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = "ارسال پیشنهاد",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = onDecline,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, errorLight.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "رد",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = errorLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SendOfferBottomSheet(
    request: IncomingRequest,
    onDismiss: () -> Unit,
    onSubmitOffer: (priceToman: Long, estimatedDays: Int, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var priceText by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("2") }
    var noteText by remember { mutableStateOf("") }
    var priceError by remember { mutableStateOf<String?>(null) }
    var daysError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ارسال پیشنهاد قیمت",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${request.title} • ${request.carType} (${request.customerName})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ShopLabeledTextField(
                label = "مبلغ پیشنهادی (تومان)",
                value = priceText,
                onValueChange = {
                    priceText = it.filter { ch -> ch.isDigit() }
                    priceError = null
                },
                placeholder = "مثلاً 2500000",
                errorMessage = priceError,
                keyboardType = KeyboardType.Number
            )

            ShopLabeledTextField(
                label = "زمان تقریبی انجام (روز)",
                value = daysText,
                onValueChange = {
                    daysText = it.filter { ch -> ch.isDigit() }
                    daysError = null
                },
                placeholder = "مثلاً 2",
                errorMessage = daysError,
                keyboardType = KeyboardType.Number
            )

            ShopLabeledTextField(
                label = "توضیحات برای مشتری (اختیاری)",
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = "ضمانت رنگ، نوع قطعات و زمان تحویل...",
                singleLine = false,
                maxLines = 3,
                imeAction = ImeAction.Done
            )

            Button(
                onClick = {
                    val price = priceText.toLongOrNull()
                    val days = daysText.toIntOrNull()
                    priceError = if (price == null || price <= 0L) "لطفاً مبلغ معتبر وارد کنید" else null
                    daysError = if (days == null || days <= 0) "تعداد روز معتبر وارد کنید" else null
                    if (priceError == null && daysError == null && price != null && days != null) {
                        onSubmitOffer(price, days, noteText)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "ثبت و ارسال پیشنهاد",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
