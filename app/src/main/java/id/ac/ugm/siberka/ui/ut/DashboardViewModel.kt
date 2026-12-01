package id.ac.ugm.siberka.ui.ut

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.ugm.siberka.SiberkaApplication
import id.ac.ugm.siberka.data.UtRepository
import id.ac.ugm.siberka.domain.UtEventRecord
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtTestConfig
import id.ac.ugm.siberka.ut.UtController
import id.ac.ugm.siberka.ut.UtNotificationManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class DashboardData(
    val config: UtTestConfig = UtTestConfig(),
    val sessions: List<UtSessionRecord> = emptyList(),
    val missions: List<UtMissionRecord> = emptyList(),
    val events: List<UtEventRecord> = emptyList(),
)

class DashboardViewModel(
    private val repo: UtRepository,
    val controller: UtController,
    val notif: UtNotificationManager,
) : ViewModel() {

    val data: StateFlow<DashboardData> = combine(
        repo.utConfig,
        repo.sessions,
        repo.missions,
        repo.events,
    ) { cfg, sessions, missions, events ->
        DashboardData(cfg, sessions, missions, events)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardData())

    fun saveConfig(config: UtTestConfig) {
        viewModelScope.launch { repo.saveUtConfig(config) }
    }

    fun startTesting(respondentId: String, iterationTag: String, notes: String) {
        controller.startSession(respondentId, iterationTag, notes, data.value.config)
    }

    fun exportJson(context: Context) {
        viewModelScope.launch {
            runCatching { repo.exportJsonFile() }
                .onSuccess { shareFile(context, it, "application/json", "Ekspor Data UT Siberka (JSON)") }
                .onFailure { Toast.makeText(context, "Gagal ekspor JSON: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            runCatching { repo.exportCsvFile() }
                .onSuccess { shareFile(context, it, "text/csv", "Ekspor Ringkasan UT Siberka (CSV)") }
                .onFailure { Toast.makeText(context, "Gagal ekspor CSV: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }

    private fun shareFile(context: Context, file: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Toast.makeText(context, "Tersimpan: ${file.name}", Toast.LENGTH_SHORT).show()
        context.startActivity(Intent.createChooser(share, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SiberkaApplication
                DashboardViewModel(
                    repo = app.container.utRepository,
                    controller = app.container.utController,
                    notif = app.container.utNotificationManager,
                )
            }
        }
    }
}
