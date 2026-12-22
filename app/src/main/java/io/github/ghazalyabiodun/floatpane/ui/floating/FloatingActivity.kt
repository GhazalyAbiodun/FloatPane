package io.github.ghazalyabiodun.floatpane.ui.floating

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import io.github.ghazalyabiodun.floatpane.R
import io.github.ghazalyabiodun.floatpane.app.FloatPaneApp
import io.github.ghazalyabiodun.floatpane.service.ForegroundService
import io.github.ghazalyabiodun.floatpane.service.KeepAliveService
import io.github.ghazalyabiodun.floatpane.utils.PermissionUtils
import io.github.ghazalyabiodun.floatpane.utils.ServiceUtils

/**
 * 通过活动打开应用选择
 */
class FloatingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_floating)

        val sp = getSharedPreferences(FloatPaneApp.APP_SETTINGS_NAME, Context.MODE_PRIVATE)
        when (sp.getInt("service_type", KeepAliveService.SERVICE_TYPE)) {
            KeepAliveService.SERVICE_TYPE -> {
                if (PermissionUtils.isAccessibilitySettingsOn(this)) {
                    sp.edit().putBoolean("to_show_floating", !sp.getBoolean("to_show_floating", false)).apply()
                } else {
                    Toast.makeText(this, getString(R.string.require_accessibility), Toast.LENGTH_SHORT).show()
                }
            }
            ForegroundService.SERVICE_TYPE -> {
                if (ServiceUtils.isServiceWork(this, "$packageName/io.github.ghazalyabiodun.floatpane.service.ForegroundService")) {
                    sp.edit().putBoolean("to_show_floating", !sp.getBoolean("to_show_floating", false)).apply()
                } else {
                    startForegroundService(Intent(this, ForegroundService::class.java))
                    if (ServiceUtils.isServiceWork(this, "$packageName/io.github.ghazalyabiodun.floatpane.service.ForegroundService")) {
                        sp.edit().putBoolean("to_show_floating", !sp.getBoolean("to_show_floating", false)).apply()
                    } else {
                        Toast.makeText(this, getString(R.string.require_foreground), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        finish()
    }
}