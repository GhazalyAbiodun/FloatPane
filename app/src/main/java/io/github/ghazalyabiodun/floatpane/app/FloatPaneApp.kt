package io.github.ghazalyabiodun.floatpane.app

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.lifecycle.*
import com.google.android.material.color.DynamicColors
import io.github.ghazalyabiodun.floatpane.BuildConfig
import io.github.ghazalyabiodun.floatpane.IControlService
import io.github.ghazalyabiodun.floatpane.service.ControlService
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.shizuku.Shizuku

class FloatPaneApp : Application() {
    val isRunning = MutableLiveData(false)
    private var controlService: IControlService? = null
    private var isBinding = false

    private val onRequestPermissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == PERMISSION_REQUEST_CODE && grantResult == PackageManager.PERMISSION_GRANTED) {
                initShizuku()
            }
        }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
            } else {
                initShizuku()
            }
        } catch (e: Throwable) {
        }
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        controlService = null
        isBinding = false
        isRunning.postValue(false)
    }

    private val userServiceArgs =
        Shizuku.UserServiceArgs(
            ComponentName(
                BuildConfig.APPLICATION_ID,
                ControlService::class.java.name
            )
        ).processNameSuffix("service")

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceDisconnected(name: ComponentName?) {
            isBinding = false
            isRunning.value = false
            controlService = null
        }

        override fun onBindingDied(name: ComponentName?) {
            isBinding = false
            isRunning.value = false
            controlService = null
        }

        override fun onNullBinding(name: ComponentName?) {
            isBinding = false
            isRunning.value = false
            controlService = null
        }

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            isBinding = false
            val newService = try {
                if (service == null) null else IControlService.Stub.asInterface(service)
            } catch (e: Throwable) {
                null
            }
            controlService = newService
            val initialized = try {
                newService?.init() == true
            } catch (e: Throwable) {
                false
            }
            if (!initialized) {
                controlService = null
            }
            isRunning.value = initialized
        }
    }

    companion object {
        var me: FloatPaneApp? = null
        const val PACKAGE_NAME = "io.github.ghazalyabiodun.floatpane"
        //软件版本，该版本指需要再次展示介绍界面的版本
        const val VERSION = 1
        //隐私策略版本，用于展示隐私策略
        const val VERSION_PRIVACY = 1
        const val APP_SETTINGS_NAME = "app_settings"
        private const val PERMISSION_REQUEST_CODE = 0
    }

    override fun onCreate() {
        super.onCreate()
        me = this

        DynamicColors.applyToActivitiesIfAvailable(this);

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addRequestPermissionResultListener(onRequestPermissionResultListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions("")
            } catch (e: Throwable) {
            }
        }
    }

    private fun bindShizukuService() {
        if (isBinding || controlService?.asBinder()?.pingBinder() == true) return
        isBinding = true
        try {
            Shizuku.bindUserService(userServiceArgs, userServiceConnection)
        } catch (e: Throwable) {
            isBinding = false
        }
    }

    fun initShizuku() {
        if (controlService?.asBinder()?.pingBinder() == true) return
        try {
            if (!Shizuku.pingBinder()) return
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
                return
            }
        } catch (e: Throwable) {
            return
        }
        bindShizukuService()
    }

    fun initShizuku(callback: ShizukuBindCallback) {
        initShizuku()
    }

    fun getControlService() = controlService

    interface ShizukuBindCallback {
        fun onBind()
    }
}