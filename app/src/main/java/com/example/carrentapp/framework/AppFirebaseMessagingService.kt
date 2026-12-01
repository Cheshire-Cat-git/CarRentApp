package com.example.carrentapp.framework

import android.util.Log
import com.example.carrentapp.BuildConfig
import com.example.carrentapp.Notifications
import com.example.carrentapp.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AppFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        if (BuildConfig.DEBUG) Log.d(TAG, "New FCM token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"].orEmpty()

        Notifications.showReminder(this, Notifications.ID_PUSH, title, body)
    }

    private companion object {
        const val TAG = "FCM"
    }
}
