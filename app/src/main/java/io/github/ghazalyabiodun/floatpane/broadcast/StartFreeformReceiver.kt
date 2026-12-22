package io.github.ghazalyabiodun.floatpane.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.ghazalyabiodun.floatpane.ui.freeform.FreeformConfig
import io.github.ghazalyabiodun.floatpane.ui.freeform.FreeformView

class StartFreeformReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.getStringExtra("packageName")
        val activityName = intent.getStringExtra("activityName")
        val userId = intent.getIntExtra("userId", 0)
        val extras = intent.getStringExtra("extras")

        if (packageName != null && activityName != null) {
            FreeformView(
                FreeformConfig(
                    useCustomConfig = false,
                    packageName = packageName,
                    activityName = activityName,
                    userId = userId
                ),
                context
            )
        }
    }
}