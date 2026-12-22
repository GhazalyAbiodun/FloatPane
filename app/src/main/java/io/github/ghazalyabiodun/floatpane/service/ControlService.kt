package io.github.ghazalyabiodun.floatpane.service

import android.annotation.SuppressLint
import android.os.SystemClock
import android.view.*
import io.github.ghazalyabiodun.floatpane.IControlService

import io.github.ghazalyabiodun.floatpane.bean.MotionEventBean
import io.github.ghazalyabiodun.floatpane.systemapi.InputManager
import io.github.ghazalyabiodun.floatpane.systemapi.ServiceManager
import io.github.ghazalyabiodun.floatpane.utils.ShellUtils
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper

/**
 * @date 2021/3/17
 */

class ControlService : IControlService.Stub() {
    private var inputManager: InputManager? = null

    /**
     * 初始化服务
     */
    @SuppressLint("PrivateApi")
    override fun init(): Boolean {
        return try {
            val serviceManager = ServiceManager()
            inputManager = serviceManager.getInputManager()
            inputManager != null
        } catch (e: Throwable) {
            inputManager = null
            false
        }
    }

    override fun execShell(command: String): Boolean {
        return try {
            ShellUtils.execCommand(command).result == 0
        } catch (e: Throwable) {
            false
        }
    }

    /**
     * 触摸事件
     */
    override fun touch(motionEventBean: MotionEventBean) {
        var motionEvent: MotionEvent? = null
        try {
            val manager = inputManager ?: return
            val count = motionEventBean.xArray.size
            val pointerProperties: Array<MotionEvent.PointerProperties?> = arrayOfNulls(count)
            val pointerCoords: Array<MotionEvent.PointerCoords?> = arrayOfNulls(count)
            for (i in 0 until count) {
                pointerProperties[i] = MotionEvent.PointerProperties()
                pointerProperties[i]!!.id = i
                pointerProperties[i]!!.toolType = MotionEvent.TOOL_TYPE_FINGER

                pointerCoords[i] = MotionEvent.PointerCoords()
                pointerCoords[i]!!.apply {
                    orientation = 0f
                    pressure = 1f
                    size = 1f
                    x = motionEventBean.xArray[i]
                    y = motionEventBean.yArray[i]
                }
            }

            val event = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                motionEventBean.action,
                count,
                pointerProperties,
                pointerCoords,
                0,
                0,
                1.0f,
                1.0f,
                -1,
                0,
                InputDevice.SOURCE_TOUCHSCREEN,
                0
            )
            motionEvent = event

            manager.injectInputEvent(event, motionEventBean.displayId)
        } catch (e: Throwable) {
        } finally {
            try {
                motionEvent?.recycle()
            } catch (e: Throwable) {}
        }
    }

    /**
     * 移动到全屏
     */
    override fun moveStack(displayId: Int): Boolean {
        return try {
            val stackId: String = ShellUtils.execCommand("am stack list | grep displayId=$displayId").successMsg!!.split(" ".toRegex()).toTypedArray()[1].replace("id=", "")

            val result = ShellUtils.execCommand("am display move-stack $stackId 0").result

            result == 0
        } catch (e: Exception) {
            false
        }

    }

    /**
     * 点击返回
     */
    override fun pressBack(displayId: Int) {
        if (displayId < 0) return
        var injected = false
        try {
            val manager = inputManager
            if (manager != null) {
                val down = KeyEvent(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis(),
                    KeyEvent.ACTION_DOWN,
                    KeyEvent.KEYCODE_BACK,
                    0
                )
                val up = KeyEvent(
                    SystemClock.uptimeMillis(),
                    SystemClock.uptimeMillis(),
                    KeyEvent.ACTION_UP,
                    KeyEvent.KEYCODE_BACK,
                    0
                )
                val setSource = KeyEvent::class.java.getMethod("setSource", Int::class.javaPrimitiveType)
                setSource.invoke(down, InputDevice.SOURCE_KEYBOARD)
                val downOk = manager.injectInputEvent(down, displayId)
                setSource.invoke(up, InputDevice.SOURCE_KEYBOARD)
                val upOk = manager.injectInputEvent(up, displayId)
                injected = downOk && upOk
            }
        } catch (e: Throwable) {
        }

        if (!injected) {
            try {
                ShellUtils.execCommand("input -d $displayId keyevent KEYCODE_BACK")
            } catch (e: Throwable) {
            }
        }
    }
}