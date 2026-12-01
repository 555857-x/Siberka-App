package id.ac.ugm.siberka.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.ac.ugm.siberka.domain.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "profil")

/** Menyimpan status onboarding dan jawaban 4 pertanyaan profil (FR-01). */
class ProfileStore(private val context: Context) {
    private val onboardedKey = booleanPreferencesKey("onboarded")
    private val answersKey = stringPreferencesKey("answers")

    val profile: Flow<Profile> = context.dataStore.data.map { p ->
        Profile(
            onboarded = p[onboardedKey] ?: false,
            answers = decode(p[answersKey]),
        )
    }

    suspend fun save(answers: List<Set<Int>>) {
        context.dataStore.edit {
            it[onboardedKey] = true
            it[answersKey] = encode(answers)
        }
    }

    companion object {
        /** Format: "0,2;1;0;3" (per pertanyaan dipisah ';', opsi dipisah ','). */
        fun encode(answers: List<Set<Int>>): String =
            answers.joinToString(";") { set -> set.sorted().joinToString(",") }

        fun decode(raw: String?): List<Set<Int>> {
            val parts = raw?.split(";") ?: emptyList()
            return List(4) { i ->
                parts.getOrNull(i).orEmpty().split(",").mapNotNull { it.toIntOrNull() }.toSet()
            }
        }
    }
}
