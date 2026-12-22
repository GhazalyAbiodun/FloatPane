package io.github.ghazalyabiodun.floatpane.ui.splash

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.ghazalyabiodun.floatpane.R
import io.github.ghazalyabiodun.floatpane.app.FloatPaneApp
import io.github.ghazalyabiodun.floatpane.databinding.ActivitySplashBinding
import io.github.ghazalyabiodun.floatpane.service.ForegroundService
import io.github.ghazalyabiodun.floatpane.service.KeepAliveService
import io.github.ghazalyabiodun.floatpane.ui.guide.GuideActivity
import io.github.ghazalyabiodun.floatpane.ui.main.MainActivity
import io.github.ghazalyabiodun.floatpane.ui.permission.PermissionActivity
import io.github.ghazalyabiodun.floatpane.ui.theme.SystemBars
import io.github.ghazalyabiodun.floatpane.utils.PermissionUtils
import io.github.ghazalyabiodun.floatpane.utils.ServiceUtils
import kotlinx.coroutines.*
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.ShizukuSystemProperties
import rikka.shizuku.SystemServiceHelper

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var viewModel: SplashViewModel
    private lateinit var binding: ActivitySplashBinding
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SystemBars.applyPadding(binding.root)
        viewModel = ViewModelProvider(this)[SplashViewModel::class.java]

        if (viewModel.getIntSp("version_privacy", -1) < FloatPaneApp.VERSION_PRIVACY) {
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.privacy_title))
                .setMessage(getString(R.string.privacy_message))
                .setPositiveButton(getString(R.string.agree)) {_, _ ->
                    viewModel.putIntSp("version_privacy", FloatPaneApp.VERSION_PRIVACY)


                    toCheckPermission()
                }
                .setNegativeButton(getString(R.string.reject)) {_, _ ->
                    finish()
                }
                .setCancelable(false)
                .create().show()
        } else {
            toCheckPermission()
        }
    }

    private fun toCheckPermission() {
        if (checkPermission()) {
            // Guide screen is optional; MainActivity remains the default entry.
            showMain()
//            if (viewModel.getIntSp("version", -1) < FloatPaneApp.VERSION) {
//                showGuide()
//            } else {
//                showMain()
//            }
        } else {
            showPermission()
        }
    }

    /**
     * 检查Float Pane所需要的权限
     */
    private fun checkPermission(): Boolean {
        when(viewModel.getIntSp("service_type", KeepAliveService.SERVICE_TYPE)) {
            ForegroundService.SERVICE_TYPE -> {
                if (!ServiceUtils.isServiceWork(this, "$packageName/io.github.ghazalyabiodun.floatpane.service.ForegroundService")) {
                    startForegroundService(Intent(this, ForegroundService::class.java))
                }
            }
        }
        return PermissionUtils.checkOverlayPermission(this)
    }

    private fun showGuide() {
        scope.launch(Dispatchers.IO) {
            Thread.sleep(500)
            withContext(Dispatchers.Main) {
                startActivity(Intent(this@SplashActivity, GuideActivity::class.java))
                finish()
            }
        }
    }

    private fun showMain() {
        scope.launch(Dispatchers.IO) {
            Thread.sleep(500)
            withContext(Dispatchers.Main) {
                if (viewModel.getBooleanSp("hide_from_recent", false)) {
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS))
                } else {
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                finish()
            }
        }
    }

    private fun showPermission() {
        scope.launch(Dispatchers.IO) {
            Thread.sleep(500)
            withContext(Dispatchers.Main) {
                startActivity(Intent(this@SplashActivity, PermissionActivity::class.java))
                finish()
            }
        }
    }
}