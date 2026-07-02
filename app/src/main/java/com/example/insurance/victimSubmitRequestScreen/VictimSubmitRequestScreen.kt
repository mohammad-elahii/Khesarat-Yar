package com.example.insurance.victimSubmitRequestScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.insurance.R
import com.example.insurance.navigation.SubmitRequest
import com.example.insurance.ui.theme.confirmLight
import com.example.insurance.ui.theme.gradient
import com.example.insurance.victimRequestScreen.Requests
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val locationOptions = listOf(
    "مشهد",
    "تهران",
    "تبریز",
    "اصفهان",
    "شیراز"
)

val urgencyOptions = listOf("فوری", "معمولی")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VictimSubmitRequestScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    onRequestSubmitted: (Requests) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var carType by remember { mutableStateOf(TextFieldValue("")) }
    var color by remember { mutableStateOf(TextFieldValue("")) }
    var description by remember { mutableStateOf(TextFieldValue("")) }

    var selectedLocation by remember { mutableStateOf<String?>(null) }
    var locationsExpanded by remember { mutableStateOf(false) }
    var selectedUrgency by remember { mutableStateOf<String?>(null) }
    var urgencyExpanded by remember { mutableStateOf(false) }

    // Function to clear all fields
    fun clearAllFields() {
        title = TextFieldValue("")
        carType = TextFieldValue("")
        color = TextFieldValue("")
        description = TextFieldValue("")
        selectedLocation = null
        selectedUrgency = null
        locationsExpanded = false
        urgencyExpanded = false
    }

    // Function to get current date in Persian format
    fun getCurrentDate(): String {
        // This is a simplified version - you might want to use a proper Persian date library
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    // Function to submit the request
    fun submitRequest() {

        if (title.text.isBlank() || carType.text.isBlank() || color.text.isBlank() || selectedLocation == null) {
            return
        }

        val newRequest = Requests(
            info = title.text,
            carType = carType.text,
            color = color.text,
            location = selectedLocation ?: "",
            date = getCurrentDate(),
            description = description.text.ifBlank { "N/A" },
            situation = false, // New requests are pending
            emergency = selectedUrgency == "فوری"
        )

        onRequestSubmitted(newRequest)
        clearAllFields()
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "ثبت درخواست",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "با اطلاعات دقیق تر، پیشنهاد های دقیق تری دریافت می کنید.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(16.dp))
                Divider(thickness = 0.8.dp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(16.dp))

                // Title field
                Text(
                    "عنوان آسیب",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            "ضربه به درب جلو سمت راست",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                        )
                    },
                    shape = RoundedCornerShape(30),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        focusedContainerColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                // Car and color row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            "خودرو",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = carType,
                            onValueChange = { carType = it },
                            placeholder = {
                                Text(
                                    "پژو 207",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                                )
                            },
                            shape = RoundedCornerShape(30),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                focusedContainerColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    ) {
                        Text(
                            "رنگ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = color,
                            onValueChange = { color = it },
                            placeholder = {
                                Text(
                                    "سفید",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                                )
                            },
                            shape = RoundedCornerShape(30),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                focusedContainerColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Location and Urgency row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "انتخاب شهر",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        // Location panel
                        Row() {
                            ExposedDropdownMenuBox(
                                expanded = locationsExpanded,
                                onExpandedChange = { locationsExpanded = !locationsExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = selectedLocation ?: "شهر",
                                    onValueChange = {},
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = locationsExpanded
                                        )
                                    },
                                    shape = RoundedCornerShape(30),
                                    modifier = Modifier.menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                                        focusedContainerColor = MaterialTheme.colorScheme.primary,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                                    ),

                                    )
                                ExposedDropdownMenu(
                                    expanded = locationsExpanded,
                                    onDismissRequest = { locationsExpanded = false },
                                    shape = RoundedCornerShape(12.dp),
                                    //containerColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.background).heightIn(max = 250.dp)

                                ) {
                                    locationOptions.forEach { it ->
                                        DropdownMenuItem(
                                            text = { Text(text = it) },
                                            onClick = {
                                                selectedLocation = it
                                                locationsExpanded = false
                                            },
                                            colors = MenuDefaults.itemColors(
                                                textColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }


                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اولویت درخواست",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 4.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .border(
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground),
                                    RoundedCornerShape(30)
                                )
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            urgencyOptions.forEach { option ->
                                val isSelected = selectedUrgency == option
                                val backgroundColor =
                                    if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent
                                val textColor =
                                    if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Black

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(30))
                                        .background(backgroundColor)
                                        .clickable { selectedUrgency = option },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "توضیحات",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = {
                        Text(
                            "شرح کوتاه : محل ضربه، شدت، قطعه آسیب دیده، رنگ آسیب دیده یا نه...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                        )
                    },
                    shape = RoundedCornerShape(15),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        focusedContainerColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(Modifier.height(32.dp))

                // Submit Button
                Button(
                    onClick = { submitRequest() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(
                        "ارسال درخواست",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        clearAllFields()
                        onCancel() // Navigate back
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimary.copy(0.5f)
                    )
                ) {
                    Text(
                        "انصراف",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.background
                    )
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

