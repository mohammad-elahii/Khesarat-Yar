package com.example.insurance.victimHomeScreen

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.insurance.R
import com.example.insurance.construction.UnderConstructionScreen
import com.example.insurance.navigation.ShopDetail

@SuppressLint("RememberReturnType")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VictimHomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    var searchText by remember { mutableStateOf(TextFieldValue("")) }

    var showMap by remember { mutableStateOf(false) }
    var selectedTag by remember { mutableStateOf<Tag?>(null) }
    var selectedSortOption by remember { mutableStateOf(SortOption.CLOSEST) }
    var showSortSheet by remember { mutableStateOf(false) }
    val query = searchText.text.trim().lowercase()

    val filteredShops = remember(selectedTag, query) {
        shops.filter { shop ->
            // Condition A: Matches the selected category tag (if any)
            val matchesTag = selectedTag == null || shop.tags.contains(selectedTag)

            // Condition B: Matches the typed name or location sequence
            val matchesSearch = query.isEmpty() ||
                    shop.name.lowercase().contains(query) ||
                    shop.location.lowercase().contains(query)

            matchesTag && matchesSearch
        }
    }

    val sortedAndFilteredShops = remember(filteredShops, selectedSortOption) {
        when (selectedSortOption) {
            SortOption.SUGGESTION -> filteredShops.sortedByDescending { it.id }
            SortOption.CLOSEST -> filteredShops.sortedBy { it.distance }
            SortOption.RATING -> filteredShops.sortedByDescending { it.rating }
            SortOption.MOST_JOBS -> filteredShops.sortedByDescending { it.jobs }
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Scaffold(
        containerColor = Color.Transparent,
    ) { padding ->
        Card(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            colors = CardDefaults.cardColors(
                MaterialTheme.colorScheme.primary
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Icon(
                            painter = painterResource(R.drawable.ic_logo_type),
                            contentDescription = null,
                            modifier = Modifier.size(75.dp)
                        )
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                "درخواست تعمیر بدنه و دریافت پیشنهاد",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(8.dp))
                            Divider(Modifier.padding(horizontal = 8.dp), thickness = 1.dp)
                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = searchText,
                                onValueChange = { searchText = it },
                                leadingIcon = {
                                    Icon(
                                        painterResource(R.drawable.ic_search),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                },
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {

                                        if (searchText.text.isNotEmpty()) {
                                            IconButton(onClick = {
                                                searchText = TextFieldValue("")
                                            }) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_x),
                                                    contentDescription = "Clear Search",
                                                    tint = MaterialTheme.colorScheme.onPrimary
                                                )

                                            }
                                        }

                                        IconButton(onClick = { showSortSheet = true }) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_sort),
                                                contentDescription = "Sort Options",
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                },
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                ),
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                    focusedContainerColor = MaterialTheme.colorScheme.primary,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.primary,
                                    cursorColor = MaterialTheme.colorScheme.onPrimary
                                ),
                            )
                        }
                    }

                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    SegmentedButton(
                                        shape = SegmentedButtonDefaults.baseShape,
                                        onClick = { showMap = false },
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = MaterialTheme.colorScheme.onBackground,
                                            inactiveContainerColor = Color.Transparent,
                                            activeBorderColor = MaterialTheme.colorScheme.onPrimary,
                                            inactiveBorderColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        selected = !showMap,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_list),
                                                contentDescription = "لیست",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "لیست",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(4.dp))

                                    SegmentedButton(
                                        shape = SegmentedButtonDefaults.baseShape,
                                        onClick = { showMap = true },
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = MaterialTheme.colorScheme.onBackground,
                                            inactiveContainerColor = Color.Transparent,
                                            activeBorderColor = MaterialTheme.colorScheme.onPrimary,
                                            inactiveBorderColor = MaterialTheme.colorScheme.onBackground
                                        ),
                                        selected = showMap,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_location),
                                                contentDescription = "نقشه",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "نقشه",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedTag == null,
                                        onClick = { selectedTag = null },
                                        label = {
                                            Text("همه", style = MaterialTheme.typography.titleSmall)
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.Transparent,
                                            labelColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }

                                items(Tag.entries.toTypedArray()) { tag ->
                                    FilterChip(
                                        selected = tag == selectedTag,
                                        onClick = {
                                            selectedTag = if (selectedTag == tag) null else tag
                                        },
                                        label = {
                                            Text(
                                                tag.displayName,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.Transparent,
                                            labelColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (!showMap) {
                        items(sortedAndFilteredShops) { shop ->
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ShopItem(shop = shop, navController = navController)
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    } else {
                        item {
                            UnderConstructionScreen()
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedVisibility(
                        visible = isScrolled,
                        enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                        exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_logo_type),
                                contentDescription = null,
                                modifier = Modifier.size(100.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showSortSheet = false
            },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "مرتب سازی",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                SortOption.entries.forEach { sortOption ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedSortOption = sortOption
                                showSortSheet = false
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedSortOption == sortOption,
                            onClick = {
                                selectedSortOption = sortOption
                                showSortSheet = false
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.onPrimary
                            ),
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = sortOption.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopItem(shop: Shops, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth(), onClick = {
            navController.navigate(ShopDetail(shopId = shop.id))
        }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.onBackground)
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center, modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primary, shape = CircleShape
                    )
                    .padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = shop.job.icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                Row(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(30)
                        )
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Column() {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                shop.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            if (shop.validated) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_check_mark),
                                    contentDescription = "تایید شده",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_location),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.Black.copy(0.7f)
                            )
                            Spacer(Modifier.width(4.dp))

                            Text(
                                shop.location,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.Black
                            )
                        }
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
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))

                        Text(
                            shop.rating.toString(),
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
                            "${shop.distance} کیلومتر",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
