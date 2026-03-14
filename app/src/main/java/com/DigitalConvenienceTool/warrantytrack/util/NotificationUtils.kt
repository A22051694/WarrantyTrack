package com.DigitalConvenienceTool.warrantytrack.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.DigitalConvenienceTool.warrantytrack.R
import com.DigitalConvenienceTool.warrantytrack.data.Product

object NotificationUtils {
    private const val CHANNEL_ID = "warranty_reminders"

    @RequiresApi(Build.VERSION_CODES.O)
    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Warranty Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Daily reminders for upcoming warranty expirations"
            nm.createNotificationChannel(channel)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun sendProductNotification(context: Context, product: Product, daysUntil: Int) {
        ensureChannel(context)

        val title = when (daysUntil) {
            0 -> "Warranty expires today: ${product.name}"
            1 -> "Warranty expires tomorrow: ${product.name}"
            else -> "${product.name} warranty expires in $daysUntil days"
        }

        val content = product.receiptNumber?.let { "Receipt: $it" } ?: "Warranty reminder"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(context)) {
            // Use product id as notification id (fit in Int)
            val id = (product.id % Int.MAX_VALUE).toInt()
            notify(id, builder.build())
        }
    }
}
