package com.akhilav.nutrilens.utils
import android.util.Log
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class NutriLensFirebaseMessagingService: FirebaseMessagingService() {

    @Inject
    lateinit var nutritionPreferences: NutritionPreferences

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "New FCM token received")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Message received")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "NutriLens"

        val body = message.notification?.body
            ?: message.data["body"]
            ?: "You have a new notification"

        Log.v("FCM_TOKEN","${title},${body}")
        val notificationsEnabled = runBlocking {
            nutritionPreferences.notificationsEnabled.first()
        }

        if (notificationsEnabled) {
            NotificationHelper.showNotification(
                context = this,
                title = title,
                message = body
            )
        }
    }
}