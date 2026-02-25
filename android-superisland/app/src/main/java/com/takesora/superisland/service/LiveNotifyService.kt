package com.takesora.superisland.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.takesora.superisland.R
import com.takesora.superisland.model.DetectedCode

class LiveNotifyService : Service() {
    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel()
        startForeground(2001, buildIdleNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    fun publishCode(detectedCode: DetectedCode, mode: PublishMode) {
        // HyperOS 超级岛暂无公开独立 SDK，通常读取高优先级持续通知进行系统级呈现。
        // 这里统一走标准通知管道，AUTO 模式可依据品牌和系统版本切换策略。
        val title = when (detectedCode.type) {
            com.takesora.superisland.model.CodeType.MILK_TEA_PICKUP -> "奶茶取餐码"
            com.takesora.superisland.model.CodeType.GROUP_BUY_VERIFY -> "团购核销码"
            com.takesora.superisland.model.CodeType.EXPRESS_PICKUP -> "快递取件码"
            com.takesora.superisland.model.CodeType.UNKNOWN -> "识别结果"
        }

        val strategy = when (mode) {
            PublishMode.AUTO -> "自动策略：优先超级岛兼容通知"
            PublishMode.XIAOMI_SUPER_ISLAND -> "手动策略：小米超级岛兼容通知"
            PublishMode.ANDROID_LIVE_NOTIFICATION -> "手动策略：Android 实况通知"
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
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

        notificationManager.notify(2002, notification)
    }

    private fun buildIdleNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Takesora SuperIsland 识别中")
            .setContentText("等待捕获页面文字")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "takesora_live_notify"
    }
}
