package com.akhilav.nutrilens.ui.component

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel

@Composable
fun FitnessGoalToastHandler(viewModel: FitnessGoalViewModel){
    val toastController = LocalAppToast.current
    LaunchedEffect(viewModel) {
        viewModel.goalMessage.collect { message ->
            Log.d("FitnessGoalDebug","Toast message received: $message")
            toastController.show(message,type= AppToastType.WARNING)
        }
    }
}