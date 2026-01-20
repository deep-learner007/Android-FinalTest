package com.example.invictus_shubham.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.invictus_shubham.R
import com.example.invictus_shubham.domain.model.OrderStatus
import com.example.invictus_shubham.util.OrderStatusTextUtils

class OrderStatusNotifier(private val context: Context) {
    /**
     * 订单状态变更通知
     */
    fun notifyStatusChanged(orderId: String, userId: String, status: OrderStatus) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
            if (granted != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "订单状态", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }
        val contentText = "订单 $orderId 状态更新为" + OrderStatusTextUtils.text(status)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_baseline_message_24)
            .setContentTitle("订单状态更新")
            .setContentText(contentText)
            .setAutoCancel(true)
            .build()
        manager.notify((userId + orderId).hashCode(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "order_status"
    }
}
