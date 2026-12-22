package io.github.ghazalyabiodun.floatpane.ui.permission

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.google.android.material.snackbar.Snackbar
import io.github.ghazalyabiodun.floatpane.R
import io.github.ghazalyabiodun.floatpane.app.FloatPaneApp
import io.github.ghazalyabiodun.floatpane.databinding.ActivityPermissionBinding
import io.github.ghazalyabiodun.floatpane.ui.splash.SplashActivity
import io.github.ghazalyabiodun.floatpane.ui.theme.StatusCardBinder
import io.github.ghazalyabiodun.floatpane.ui.theme.SystemBars
import io.github.ghazalyabiodun.floatpane.utils.PermissionUtils

class PermissionActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityPermissionBinding
    private lateinit var accessibilityRFAR: ActivityResultLauncher<Intent>
    private lateinit var overlayRFAR: ActivityResultLauncher<Intent>
    private lateinit var notificationRFAR: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        binding = ActivityPermissionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SystemBars.applyPadding(binding.root)
        setSupportActionBar(binding.toolbar)
        title = getString(R.string.label_permission)

        accessibilityRFAR = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkKeepAliveService()
        }
        overlayRFAR = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkOverlayPermission()
        }
        notificationRFAR = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            checkNotificationPermission()
        }

        binding.content.materialCardViewOverlayInfo.setOnClickListener(this)
        binding.content.materialCardViewAccessibilityInfo.setOnClickListener(this)
        binding.content.materialCardViewShizukuInfo.setOnClickListener(this)
        binding.content.materialCardViewNotificationInfo.setOnClickListener(this)

        checkPermission()

        binding.fab.setOnClickListener {
            if (checkPermission()) {
                startActivity(Intent(this, SplashActivity::class.java))
                finish()
            } else {
                Snackbar
                    .make(binding.root, getString(R.string.no_permission), Snackbar.LENGTH_SHORT)
                    .setAnchorView(binding.fab)
                    .show()
            }
        }
    }

    private fun checkPermission(): Boolean {
        checkNotificationPermission()
        checkKeepAliveService()

        val r1 = checkShizukuPermission()
        val r3 = checkOverlayPermission()

        return r1 && r3
    }

    private fun checkOverlayPermission(): Boolean {
        val result = PermissionUtils.checkOverlayPermission(this)
        StatusCardBinder.bind(
            card = binding.content.materialCardViewOverlayInfo,
            badge = binding.content.imageViewOverlayService,
            title = binding.content.textViewOverlayServiceInfo,
            summary = binding.content.textViewOverlayServiceSummary,
            chevron = binding.content.imageViewOverlayChevron,
            ready = result,
            iconRes = if (result) R.drawable.ic_check else R.drawable.ic_exclamation,
            titleText = getString(R.string.overlay_title),
            summaryText = getString(if (result) R.string.overlay_ready_summary else R.string.overlay_not_ready_summary)
        )
        return result
    }

    private fun checkKeepAliveService(): Boolean {
        val result = PermissionUtils.isAccessibilitySettingsOn(this)
        StatusCardBinder.bind(
            card = binding.content.materialCardViewAccessibilityInfo,
            badge = binding.content.imageViewAccessibilityService,
            title = binding.content.textViewAccessibilityServiceInfo,
            summary = binding.content.textViewAccessibilityServiceSummary,
            chevron = binding.content.imageViewAccessibilityChevron,
            ready = result,
            iconRes = if (result) R.drawable.ic_check else R.drawable.ic_exclamation,
            titleText = getString(R.string.accessibility_title),
            summaryText = getString(if (result) R.string.accessibility_ready_summary else R.string.accessibility_not_ready_summary)
        )
        return result
    }

    private fun checkShizukuPermission(): Boolean {
        val result = FloatPaneApp.me?.isRunning?.value ?: false
        StatusCardBinder.bind(
            card = binding.content.materialCardViewShizukuInfo,
            badge = binding.content.imageViewShizukuService,
            title = binding.content.textViewShizukuServiceInfo,
            summary = binding.content.textViewShizukuServiceSummary,
            chevron = binding.content.imageViewShizukuChevron,
            ready = result,
            iconRes = if (result) R.drawable.ic_check else R.drawable.ic_exclamation,
            titleText = getString(if (result) R.string.shizuku_start_short else R.string.shizuku_no_start),
            summaryText = getString(if (result) R.string.shizuku_ready_summary else R.string.shizuku_not_ready_summary)
        )
        return result
    }

    private fun checkNotificationPermission() {
        val isActive = PermissionUtils.checkNotificationListenerPermission(this)
        StatusCardBinder.bind(
            card = binding.content.materialCardViewNotificationInfo,
            badge = binding.content.imageViewNotificationService,
            title = binding.content.textViewNotificationServiceInfo,
            summary = binding.content.textViewNotificationServiceSummary,
            chevron = binding.content.imageViewNotificationChevron,
            ready = isActive,
            iconRes = if (isActive) R.drawable.ic_check else R.drawable.ic_exclamation,
            titleText = getString(R.string.notification_title),
            summaryText = getString(if (isActive) R.string.notification_ready_summary else R.string.notification_not_ready_summary)
        )
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.materialCardView_shizuku_info -> {
                FloatPaneApp.me?.initShizuku()
                FloatPaneApp.me?.isRunning?.observe(this) {
                    checkShizukuPermission()
                }
            }
            R.id.materialCardView_accessibility_info -> {
                accessibilityRFAR.launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            R.id.materialCardView_overlay_info -> {
                overlayRFAR.launch(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            }
            R.id.materialCardView_notification_info -> {
                notificationRFAR.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
    }
}
