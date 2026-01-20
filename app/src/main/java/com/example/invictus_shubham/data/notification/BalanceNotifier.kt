package com.example.invictus_shubham.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.invictus_shubham.R

class BalanceNotifier(private val context: Context) {
    fun notifyBalanceChanged(userId: String, deltaCents: Long, balanceCents: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
            if (granted != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "余额变动", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }
        val deltaText = formatAmount(deltaCents)
        val balanceText = formatAmount(balanceCents)
        val contentText = "账户余额变动 $deltaText，当前余额 $balanceText"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_baseline_message_24)
            .setContentTitle("余额变动提醒")
            .setContentText(contentText)
            .setAutoCancel(true)
            .build()
        manager.notify(userId.hashCode(), notification)
    }

    private fun formatAmount(amountCents: Long): String {
        val sign = if (amountCents >= 0) "+" else "-"
        val absCents = kotlin.math.abs(amountCents)
        val value = absCents / 100.0
        return "$sign¥%.2f".format(value)
    }

    companion object {
        private const val CHANNEL_ID = "balance_change"
    }
}
