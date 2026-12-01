package id.ac.ugm.siberka.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.ugm.siberka.SiberkaApplication
import id.ac.ugm.siberka.data.SiberkaRepository
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Profile
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.domain.ScoreCalculator
import id.ac.ugm.siberka.domain.SimRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class CalendarState(
    val monthLabel: String,
    /** Jumlah sel kosong sebelum tanggal 1 (kolom pertama = Sabtu). */
    val offset: Int,
    val daysInMonth: Int,
    val today: Int,
    val activeDays: Set<Int>,
)

data class BerdayaState(
    val breakdown: ScoreCalculator.Breakdown,
    val baseTotal: Int,
    val simsThisMonth: Int,
    val scenariosThisMonth: Int,
    val streak: Int,
    val calendar: CalendarState,
)

sealed interface StartState {
    data object Loading : StartState
    data class Ready(val onboarded: Boolean) : StartState
}

class MainViewModel(private val repo: SiberkaRepository) : ViewModel() {

    val start: StateFlow<StartState> = repo.profile
        .map<Profile, StartState> { StartState.Ready(it.onboarded) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StartState.Loading)

    val berdaya: StateFlow<BerdayaState> = combine(repo.profile, repo.records) { p, r -> buildBerdaya(p, r, System.currentTimeMillis()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), buildBerdaya(Profile.EMPTY, emptyList(), System.currentTimeMillis()))

    fun saveProfile(answers: List<Set<Int>>) = viewModelScope.launch { repo.saveProfile(answers) }

    fun saveResult(scenario: Scenario, outcome: Outcome) = viewModelScope.launch { repo.saveResult(scenario, outcome) }

    companion object {
        private val MONTHS = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")

        private fun dayIndex(ms: Long, tz: TimeZone): Long = (ms + tz.getOffset(ms)) / 86_400_000L

        fun buildBerdaya(profile: Profile, records: List<SimRecord>, now: Long, tz: TimeZone = TimeZone.getDefault()): BerdayaState {
            val cal = Calendar.getInstance(tz).apply { timeInMillis = now }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH)
            val today = cal.get(Calendar.DAY_OF_MONTH)
            val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val first = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
            val offset = first.get(Calendar.DAY_OF_WEEK) % 7 // SAT(7)->0, SUN(1)->1, ...

            val thisMonth = records.filter {
                val c = Calendar.getInstance(tz).apply { timeInMillis = it.timestamp }
                c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
            }
            val activeDays = thisMonth.map {
                Calendar.getInstance(tz).apply { timeInMillis = it.timestamp }.get(Calendar.DAY_OF_MONTH)
            }.toSet()
            val before = records.filter { it.timestamp < first.apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis }

            return BerdayaState(
                breakdown = ScoreCalculator.compute(profile, records),
                baseTotal = ScoreCalculator.compute(profile, before).total,
                simsThisMonth = thisMonth.size,
                scenariosThisMonth = thisMonth.map { it.scenario }.distinct().size,
                streak = ScoreCalculator.streak(records.map { dayIndex(it.timestamp, tz) }.toSet(), dayIndex(now, tz)),
                calendar = CalendarState("${MONTHS[month]} $year", offset, days, today, activeDays),
            )
        }

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as SiberkaApplication
                MainViewModel(app.container.repository)
            }
        }
    }
}
