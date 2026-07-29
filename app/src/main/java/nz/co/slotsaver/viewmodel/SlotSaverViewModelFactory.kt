package nz.co.slotsaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import nz.co.slotsaver.AppContainer
import nz.co.slotsaver.SlotSaverApp

/**
 * Single ViewModel factory for the whole app. Each ViewModel takes the
 * AppContainer (or a subset of it) via constructor.
 */
object SlotSaverViewModelFactory {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            GameViewModel(appContainer())
        }
        initializer {
            GoalsViewModel(appContainer())
        }
        initializer {
            HistoryViewModel(appContainer())
        }
        initializer {
            SettingsViewModel(appContainer())
        }
    }

    private fun CreationExtras.appContainer(): AppContainer {
        val app = this[APPLICATION_KEY] as SlotSaverApp
        return app.container
    }
}
