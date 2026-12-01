package id.ac.ugm.siberka.data

import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Profile
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.domain.SimRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SiberkaRepository(
    private val profileStore: ProfileStore,
    private val dao: SimResultDao,
) {
    val profile: Flow<Profile> = profileStore.profile

    val records: Flow<List<SimRecord>> = dao.observeAll().map { list ->
        list.mapNotNull { e ->
            val s = Scenario.fromKey(e.scenario) ?: return@mapNotNull null
            SimRecord(s, Outcome.valueOf(e.outcome), e.timestamp)
        }
    }

    suspend fun saveProfile(answers: List<Set<Int>>) = profileStore.save(answers)

    suspend fun saveResult(scenario: Scenario, outcome: Outcome) =
        dao.insert(SimResultEntity(scenario = scenario.key, outcome = outcome.name, timestamp = System.currentTimeMillis()))
}
