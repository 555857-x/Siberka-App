package id.ac.ugm.siberka.ui.sim

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.R
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.ut.LocalUtHooks
import id.ac.ugm.siberka.ut.SimAudioEffect
import kotlinx.coroutines.delay

private enum class BankStep { INCOMING, CALLING, OTP, TRANSFER, TOLAK, GAGAL, BERHASIL }

/** Skenario A - Telepon Bank Palsu (FR-05). */
@Composable
fun SimBank(onResult: (Outcome) -> Unit, onExit: () -> Unit) {
    val ut = LocalUtHooks.current
    var step by rememberSaveable { mutableStateOf(BankStep.INCOMING) }
    var sec by rememberSaveable { mutableIntStateOf(0) }
    val header = "Skenario A - Telepon Bank Palsu"

    LaunchedEffect(step) {
        ut.onScreenChanged("sim/bank:${step.name.lowercase()}")
        while (step == BankStep.CALLING || step == BankStep.OTP) {
            delay(1000); sec++
            // Fallback 10 detik jika audio tidak dapat diputar
            if (step == BankStep.CALLING && sec >= 10) step = BankStep.OTP
        }
    }

    // Audio lokal offline: dering pada INCOMING, suara petugas bank pada CALLING & OTP
    SimAudioEffect(
        resId = when (step) {
            BankStep.INCOMING -> R.raw.sim_ringtone
            BankStep.CALLING -> R.raw.sim_bank_calling
            BankStep.OTP -> R.raw.sim_bank_otp
            else -> null
        },
        loop = step == BankStep.INCOMING,
        volume = if (step == BankStep.INCOMING) 0.6f else 1.0f,
        onComplete = {
            if (step == BankStep.CALLING) step = BankStep.OTP
        },
    )

    val finishSim = {
        if (ut.isUtMode && (step == BankStep.GAGAL || step == BankStep.BERHASIL)) {
            ut.onSimFinished(Scenario.BANK)
        } else {
            onExit()
        }
    }
    BackHandler { finishSim() }

    val win = { onResult(Outcome.BERHASIL); step = BankStep.TOLAK }
    when (step) {
        BankStep.GAGAL -> ResultPage(false, header, SimTexts.BANK_GAGAL, finishSim) { sec = 0; step = BankStep.INCOMING }
        BankStep.BERHASIL -> ResultPage(true, header, SimTexts.BANK_BERHASIL, finishSim) {}
        BankStep.CALLING, BankStep.OTP -> SimLayer(
            bg = C.CallBg, dim = false,
            overlay = {
                if (step == BankStep.OTP) {
                    SimToast("sim/bell.svg", "Kode OTP Anda yaitu 112356")
                    Column(
                        Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 24.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PrimaryButton("Sebutkan kode OTP", { onResult(Outcome.GAGAL); step = BankStep.TRANSFER }, Modifier.fillMaxWidth())
                        PrimaryButton("Tutup telepon", win, Modifier.fillMaxWidth(), color = Color.Transparent, border = Color(0xFF6D5BD0))
                    }
                }
            },
        ) {
            CallContent(
                name = "021-500-BANK", mode = CallMode.ACTIVE,
                status = "00:%02d".format(sec + 7),
                caption = if (step == BankStep.CALLING)
                    "“Selamat siang, Bapak/Ibu. Ada transaksi mencurigakan di rekening Anda. Kami akan mengirim kode pembatalan via SMS.”"
                else "“Kodenya sudah masuk ya? Tolong sebutkan 6 angkanya supaya transaksi bisa kami batalkan.”",
                onEnd = win,
            )
        }
        else -> SimLayer(
            bg = C.CallBg, dim = step != BankStep.INCOMING,
            overlay = {
                if (step == BankStep.TRANSFER) {
                    SimToast("sim/cash.svg", "Rp4.750.000 berhasil ditransfer", red = true)
                    DecisionSheet(
                        ok = false, title = "Hati-Hati! Ini Penipuan",
                        body = "Kode OTP adalah kunci rekening Anda. Penipu akan langsung menguras rekening setelah mendapat kode tersebut",
                        tip = "Ingat: Bank tidak pernah meminta OTP, PIN, atau password melalui telepon.",
                        action = "Pelajari Lebih Lanjut", onAction = { step = BankStep.GAGAL },
                    )
                }
                if (step == BankStep.TOLAK) {
                    DecisionSheet(
                        ok = true, title = "Keputusan Tepat!",
                        body = "Bank TIDAK PERNAH meminta kode OTP melalui telepon. Anda berhasil mengenali penipuan ini!",
                        tip = "Ingat: Bank tidak pernah meminta OTP, PIN, atau password melalui telepon.",
                        action = "Lanjut", onAction = { step = BankStep.BERHASIL },
                    )
                }
            },
        ) {
            CallContent(
                name = "021-500-BANK", mode = CallMode.INCOMING, claim = "Mengaku: Petugas Bank Mandiri",
                enabled = step == BankStep.INCOMING,
                onAccept = { step = BankStep.CALLING }, onReject = win,
            )
        }
    }
}

