package com.takesora.superisland.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.takesora.superisland.R
import com.takesora.superisland.model.CodeType
import com.takesora.superisland.model.DetectedCode

object NotificationPublisher {
    private const val CHANNEL_ID = "takesora_live_notify"

    fun publish(context: Context, detectedCode: DetectedCode, mode: PublishMode) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannelIfNeed(context, manager)

        val title = when (detectedCode.type) {
            CodeType.MILK_TEA_PICKUP -> "奶茶取餐码"
            CodeType.GROUP_BUY_VERIFY -> "团购核销码"
            CodeType.EXPRESS_PICKUP -> "快递取件码"
            CodeType.UNKNOWN -> "识别结果"
        }

        val strategy = when (mode) {
            PublishMode.AUTO -> "自动策略：优先超级岛兼容通知"
            PublishMode.XIAOMI_SUPER_ISLAND -> "手动策略：小米超级岛兼容通知"
            PublishMode.ANDROID_LIVE_NOTIFICATION -> "手动策略：Android 实况通知"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("$title ${detectedCode.code}")
            .setContentText(strategy)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("来源：${detectedCode.sourceApp ?: "未知"}\n原文：${detectedCode.rawText.take(120)}")
            )
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(2002, notification)
    }

    private fun createChannelIfNeed(context: Context, manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = context.getString(R.string.channel_desc)
            manager.createNotificationChannel(channel)
        }
    }
}
