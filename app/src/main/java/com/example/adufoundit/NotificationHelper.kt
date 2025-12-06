package com.example.adufoundit

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationHelper(private val context: Context) {

    companion object {
        private const val CHANNEL_ID_CLAIMS = "claim_notifications"
        private const val CHANNEL_ID_FOUND = "found_notifications"
        private const val CHANNEL_NAME_CLAIMS = "Item Claims"
        private const val CHANNEL_NAME_FOUND = "Found Items"
        private const val CHANNEL_DESCRIPTION_CLAIMS = "Notifications when someone claims your found item"
        private const val CHANNEL_DESCRIPTION_FOUND = "Notifications when someone found your lost item"

        private const val NOTIFICATION_ID_CLAIM = 1001
        private const val NOTIFICATION_ID_FOUND = 2001
    }

    init {
        createNotificationChannels()
    }

    /**
     * Create notification channels for Android 8.0 (API 26) and above
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Channel for claim notifications
            val claimChannel = NotificationChannel(
                CHANNEL_ID_CLAIMS,
                CHANNEL_NAME_CLAIMS,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION_CLAIMS
                enableLights(true)
                enableVibration(true)
            }

            // Channel for found item notifications
            val foundChannel = NotificationChannel(
                CHANNEL_ID_FOUND,
                CHANNEL_NAME_FOUND,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION_FOUND
                enableLights(true)
                enableVibration(true)
            }

            // Register channels with the system
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(claimChannel)
            notificationManager.createNotificationChannel(foundChannel)
        }
    }

    /**
     * Send notification when someone claims a found item
     * This will be triggered when a user clicks "Claim It"
     *
     * @param post The post that was claimed
     * @param claimerContact Optional contact info provided by the claimer
     */
    fun sendClaimNotification(post: Post, claimerContact: String? = null) {
        val intent = Intent(context, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_type", "claim")
            putExtra("post_item_name", post.itemName)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificationText = if (claimerContact != null) {
            "Someone wants to claim your ${post.itemName}. Contact: $claimerContact"
        } else {
            "Someone wants to claim your ${post.itemName}"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_CLAIMS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Item Claim Request")
            .setContentText(notificationText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Check for notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CLAIM, notification)
            }
        } else {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CLAIM, notification)
        }
    }

    /**
     * Send notification when someone found a lost item
     * This will be triggered when a user clicks "Found It" and submits the form
     *
     * @param post The lost item post
     * @param finderContact Contact number provided by the finder
     * @param dropOffPoint Drop-off location provided by the finder
     */
    fun sendFoundItemNotification(post: Post, finderContact: String, dropOffPoint: String) {
        val intent = Intent(context, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_type", "found")
            putExtra("post_item_name", post.itemName)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificationText = "Good news! Someone found your ${post.itemName}. " +
                "Contact: $finderContact, Drop-off: $dropOffPoint"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_FOUND)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Your Item Was Found!")
            .setContentText(notificationText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Check for notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_FOUND, notification)
            }
        } else {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_FOUND, notification)
        }
    }

    /**
     * Cancel all notifications
     */
    fun cancelAllNotifications() {
        NotificationManagerCompat.from(context).cancelAll()
    }

    /**
     * Cancel specific notification by ID
     */
    fun cancelNotification(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}