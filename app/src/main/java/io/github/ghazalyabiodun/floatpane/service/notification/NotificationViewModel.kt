package io.github.ghazalyabiodun.floatpane.service.notification

import android.content.Context
import io.github.ghazalyabiodun.floatpane.room.DatabaseRepository
import io.github.ghazalyabiodun.floatpane.room.NotificationAppsEntity
import kotlinx.coroutines.flow.Flow

/**
 * @date 2022/1/6
 */
class NotificationViewModel(context: Context) {
    private val repository = DatabaseRepository(context)

    fun getAllNotificationApps(): Flow<List<NotificationAppsEntity>?> {
        return repository.getAllNotificationByFlow()
    }

}