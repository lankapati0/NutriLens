package com.akhilav.nutrilens.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalInfoScreen(onContinue:(String,String)-> Unit){
    var fullName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = null,
        initialDisplayedMonthMillis = System.currentTimeMillis(),
        yearRange = 1920..2026,
        selectableDates = remember {
            val todayMillis = System.currentTimeMillis()

            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayMillis
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F3))
            .padding(24.dp)
    ) {
        Text(
            text = "STEP 1 OF 5",
            color = Color(0xFF249E95),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Let's get to know you",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF126B68),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tell us a little about yourself to personalize your wellness journey.",
            color = Color(0xFF66756F),
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Full name",
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF126B68)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your full name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp), colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color(0xFF249E95),
                focusedBorderColor = Color(0xFF249E95),
                unfocusedBorderColor = Color.LightGray
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Date of birth",
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF126B68)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    showDatePicker = true
                }
        ) {
            OutlinedTextField(
                value = dateOfBirth,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("DD/MM/YYYY")
                },
                readOnly = true,
                enabled = false,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Select date of birth",
                        tint = Color(0xFF249E95)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.Black,
                    disabledPlaceholderColor = Color.Gray,
                    disabledBorderColor = Color.LightGray,
                    disabledTrailingIconColor = Color(0xFF249E95)
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(fullName, dateOfBirth) },
            enabled = fullName.isNotBlank() && dateOfBirth.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF126B68)
            )
        ) {
            Text("Continue", fontWeight = FontWeight.Bold)
        }
    }



    if (showDatePicker) {
        ModalBottomSheet(
            onDismissRequest = {
                showDatePicker = false
            },
            containerColor = Color(0xFFF4F7F3),
            shape = RoundedCornerShape(
                topStart = 28.dp,
                topEnd = 28.dp
            ),
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = Color(0xFFB5C9C0)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Your birthday",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF126B68)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Select your date of birth to personalize your wellness journey.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF66756F)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false,
                        title = null,
                        headline = null,
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.White,

                            titleContentColor = Color(0xFF126B68),
                            headlineContentColor = Color(0xFF126B68),

                            weekdayContentColor = Color(0xFF66756F),
                            subheadContentColor = Color(0xFF66756F),

                            yearContentColor = Color(0xFF126B68),
                            currentYearContentColor = Color(0xFF249E95),
                            selectedYearContainerColor = Color(0xFF126B68),
                            selectedYearContentColor = Color.White,

                            dayContentColor = Color(0xFF263A35),
                            disabledDayContentColor = Color(0xFFB8C2BD),
                            selectedDayContainerColor = Color(0xFF126B68),
                            selectedDayContentColor = Color.White,

                            todayDateBorderColor = Color(0xFF249E95),
                            todayContentColor = Color(0xFF126B68),

                            navigationContentColor = Color(0xFF126B68)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            )
                            dateOfBirth = formatter.format(Date(millis))
                        }

                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF126B68),
                        disabledContainerColor = Color(0xFFB5C9C0)
                    )
                ) {
                    Text(
                        text = "Confirm date",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }


}