package com.takesora.superisland.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import com.takesora.superisland.databinding.ActivityMainBinding
import com.takesora.superisland.service.CaptureAccessibilityService
import com.takesora.superisland.service.LiveNotifyService
import com.takesora.superisland.service.PublishMode

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(CaptureAccessibilityService.PREFS_NAME, MODE_PRIVATE)

        binding.openAccessibilityButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.startDetectButton.setOnClickListener {
            val serviceIntent = Intent(this, LiveNotifyService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        }

        binding.autoModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) PublishMode.AUTO else PublishMode.ANDROID_LIVE_NOTIFICATION
            prefs.edit().putString(CaptureAccessibilityService.KEY_MODE, mode.name).apply()
        }

        binding.modeXiaomiButton.setOnClickListener {
            prefs.edit().putString(CaptureAccessibilityService.KEY_MODE, PublishMode.XIAOMI_SUPER_ISLAND.name).apply()
            binding.autoModeSwitch.isChecked = false
        }

        binding.modeAndroidButton.setOnClickListener {
            prefs.edit().putString(CaptureAccessibilityService.KEY_MODE, PublishMode.ANDROID_LIVE_NOTIFICATION.name).apply()
            binding.autoModeSwitch.isChecked = false
        }
    }
}
