package com.akhilav.nutrilens.ui.component
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.ui.theme.BrandMint
import kotlinx.coroutines.flow.filter
import kotlin.math.abs
@Composable
fun WeightWheelPicker(
    weight:Int, unit:String, onWeightChange:(Int)-> Unit,
    modifier:Modifier = Modifier
){
    val values = if (unit == "lb") {
        (44..550).toList()
    } else {
        (20..250).toList()
    }

    WheelColumn(
        values = values,
        selectedValue = weight.coerceIn(values.first(), values.last()),
        label = unit,
        onValueChange = onWeightChange,
        modifier = modifier
    )
}

@Composable
private fun WheelColumn(
    values: List<Int>,
    selectedValue: Int,
    label: String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialIndex = values.indexOf(selectedValue).coerceAtLeast(0)

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex
    )

    LaunchedEffect(values, selectedValue) {
        val index = values.indexOf(selectedValue)
        if (index >= 0 && !listState.isScrollInProgress) {
            listState.animateScrollToItem(index)
        }
    }

    LaunchedEffect(listState, values) {
        snapshotFlow { listState.isScrollInProgress }
            .filter { !it }
            .collect {
                val layoutInfo = listState.layoutInfo
                val center = (
                        layoutInfo.viewportStartOffset +
                                layoutInfo.viewportEndOffset
                        ) / 2

                val closestItem = layoutInfo.visibleItemsInfo.minByOrNull {
                    abs((it.offset + it.size / 2) - center)
                }

                closestItem?.let { item ->
                    values.getOrNull(item.index)?.let(onValueChange)
                }
            }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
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
                contentPadding = PaddingValues(vertical = 81.dp),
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