package com.akhilav.nutrilens.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

@Composable
fun OtpInputField(
    otp: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = otp,
                selection = TextRange(otp.length)
            )
        )
    }

    LaunchedEffect(otp) {
        if (textFieldValue.text != otp) {
            textFieldValue = TextFieldValue(
                text = otp,
                selection = TextRange(otp.length)
            )
        }
    }
    val colorScheme = MaterialTheme.colorScheme
    val boxBackground = colorScheme.surfaceVariant
    val boxBorder = colorScheme.outlineVariant
    val activeBorder = colorScheme.primary
    val dotColor = colorScheme.primary
    val focusRequester = remember { FocusRequester() }

    BasicTextField(
        value = textFieldValue,
        onValueChange = { value ->
            val newOtp = value.text.filter { it.isDigit() }.take(6)

            textFieldValue = value.copy(
                text = newOtp,
                selection = TextRange(
                    value.selection.start.coerceIn(0, newOtp.length)
                )
            )
            onOtpChange(newOtp)
        },
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            ,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword
        ),
        singleLine = true,
        decorationBox = { innerTextField ->

            Box {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(6) { index ->

                        val isActive = index == otp.length && otp.length < 6
                        val hasDigit = index < otp.length

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.82f)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive)
                                        activeBorder
                                    else
                                        boxBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .background(
                                    boxBackground,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    textFieldValue = textFieldValue.copy(
                                        selection = TextRange(
                                            index.coerceAtMost(otp.length)
                                        )
                                    )
                                    focusRequester.requestFocus()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (hasDigit) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            dotColor,
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Hidden input field: keeps keyboard and paste working
                Box(
                    modifier = Modifier
                        .size(1.dp)
                        .alpha(0f)
                ) {
                    innerTextField()
                }
            }
        }
    )
}
