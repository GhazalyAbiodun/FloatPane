package io.github.ghazalyabiodun.floatpane.ui.floating

import android.content.Context
import io.github.ghazalyabiodun.floatpane.room.DatabaseRepository
import io.github.ghazalyabiodun.floatpane.room.FreeFormAppsEntity
import kotlinx.coroutines.flow.Flow

/**
 * @date 2022/1/6
 */
class ChooseAppFloatingViewModel(context: Context) {
    private val repository = DatabaseRepository(context)

    fun getAllFreeFormApps(): Flow<List<FreeFormAppsEntity>?> {
        return repository.getAllFreeFormAppsByFlow()
    }

    fun deleteNotInstall(notInstallList: List<FreeFormAppsEntity>) {
        repository.deleteMore(notInstallList)
    }
}