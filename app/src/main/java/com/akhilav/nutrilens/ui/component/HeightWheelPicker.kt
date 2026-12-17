package com.akhilav.nutrilens.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.filter
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.ui.theme.BrandMint
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

@Composable
fun HeightWheelPicker(
    heightCm:Int, useFeet:Boolean,
    onHeightChange:(Int)-> Unit,
    modifier: Modifier = Modifier
){
    val totalInches = (heightCm / 2.54).roundToInt()
    val feet = totalInches / 12
    val inches = totalInches % 12

    key(useFeet) {
        if (useFeet) {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelColumn(
                    values = (3..8).toList(),
                    selectedValue = feet,
                    label = "ft",
                    onValueChange = { newFeet ->
                        onHeightChange(
                            ((newFeet * 12 + inches) * 2.54).roundToInt()
                        )
                    }
                )

                WheelColumn(
                    values = (0..11).toList(),
                    selectedValue = inches,
                    label = "in",
                    onValueChange = { newInches ->
                        onHeightChange(
                            ((feet * 12 + newInches) * 2.54).roundToInt()
                        )
                    }
                )
            }
        } else {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelColumn(
                    values = (100..250).toList(),
                    selectedValue = heightCm.coerceIn(100, 250),
                    label = "cm",
                    onValueChange = onHeightChange
                )
            }
        }
    }

}

@Composable
private fun WheelColumn(
    values: List<Int>,
    selectedValue: Int,
    label: String,
    onValueChange: (Int) -> Unit
) {
    val initialIndex = values.indexOf(selectedValue).coerceAtLeast(0)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex
    )

    LaunchedEffect(selectedValue) {
        val index = values.indexOf(selectedValue)
        if (index >= 0 && !listState.isScrollInProgress) {
            listState.animateScrollToItem(index)
        }
    }

    LaunchedEffect(listState) {
        listState.interactionSource.interactions
            .filterIsInstance<DragInteraction.Start>()
            .collect {
                // Wait until the user's drag actually starts
                snapshotFlow { listState.isScrollInProgress }
                    .first { it }

                // Wait until scrolling and flinging finish
                snapshotFlow { listState.isScrollInProgress }
                    .first { !it }

                val layoutInfo = listState.layoutInfo

                val center = (
                        layoutInfo.viewportStartOffset +
                                layoutInfo.viewportEndOffset
                        ) / 2

                val closestItem = layoutInfo.visibleItemsInfo.minByOrNull {
                    kotlin.math.abs(
                        (it.offset + it.size / 2) - center
                    )
                }

                closestItem?.let { item ->
                    values.getOrNull(item.index)?.let(onValueChange)
                }
            }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(105.dp)
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrandMint.copy(alpha = 0.22f))
                    .border(
                        1.dp,
                        BrandOceanTeal,
                        RoundedCornerShape(14.dp)
                    )
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    vertical = 81.dp
                ),
                flingBehavior = rememberSnapFlingBehavior(listState)
            ) {
                items(values) { value ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = value.toString(),
                            fontSize = if (value == selectedValue) 28.sp else 19.sp,
                            color = if (value == selectedValue) {
                                BrandDeepTeal
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = 0.55f)
                            },
                            style = if (value == selectedValue) {
                                MaterialTheme.typography.titleLarge
                            } else {
                                MaterialTheme.typography.bodyLarge
                            }
                        )
                    }
                }
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = BrandOceanTeal
        )
    }
}