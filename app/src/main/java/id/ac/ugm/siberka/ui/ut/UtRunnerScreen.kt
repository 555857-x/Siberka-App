package id.ac.ugm.siberka.ui.ut

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.ui.MainViewModel
import id.ac.ugm.siberka.ui.Routes
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.components.Tab
import id.ac.ugm.siberka.ui.kawal.BantuanScreen
import id.ac.ugm.siberka.ui.kawal.CekLinkScreen
import id.ac.ugm.siberka.ui.kawal.PeriksaApkScreen
import id.ac.ugm.siberka.ui.kawal.SosScreen
import id.ac.ugm.siberka.ui.main.BerdayaScreen
import id.ac.ugm.siberka.ui.main.KawalScreen
import id.ac.ugm.siberka.ui.main.SiagaScreen
import id.ac.ugm.siberka.ui.onboarding.ProfilSiapScreen
import id.ac.ugm.siberka.ui.onboarding.QuestionFlow
import id.ac.ugm.siberka.ui.onboarding.SplashScreen
import id.ac.ugm.siberka.ui.sim.SimAi
import id.ac.ugm.siberka.ui.sim.SimApk
import id.ac.ugm.siberka.ui.sim.SimBank
import id.ac.ugm.siberka.ui.sim.SimCod
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ut.UtActiveState
import id.ac.ugm.siberka.ut.UtController
import id.ac.ugm.siberka.ut.UtStep

private fun NavHostController.goTabSandbox(route: String) = navigate(route) {
    popUpTo(Tab.SIAGA.route) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/**
 * Orkestrator penuh mode Usability Testing yang terisolasi dari data produksi.
 * Selama misi berjalan, layar Siberka tampil 100% murni tanpa teks mengambang.
 */
@Composable
fun UtRunnerScreen(
    active: UtActiveState,
    controller: UtController,
) {
    val step = active.currentStep ?: return
    // Cegah tombol Back sistem keluar ke Dashboard secara tidak sengaja saat sesi UT aktif
    BackHandler(enabled = step !is UtStep.MissionPlay) {}

    when (step) {
        UtStep.Welcome -> UtWelcomeScreen(onStart = { controller.advanceFromWelcome() })
        UtStep.Screener -> UtScreenerScreen { age, pKey, pLabel, exp ->
            controller.submitScreener(age, pKey, pLabel, exp)
        }
        is UtStep.MissionIntro -> UtMissionIntroScreen(
            spec = step.spec,
            missionIndex = step.missionIndex,
            totalMissions = step.totalMissions,
            onStartMission = { controller.startCurrentMission() },
        )
        is UtStep.MissionPlay -> {
            key(active.missionRunNonce) {
                SandboxSiberkaHost(active = active, step = step, controller = controller)
            }
        }
        is UtStep.MissionPost -> UtMissionPostScreen(
            spec = step.spec,
            missionIndex = step.missionIndex,
            totalMissions = step.totalMissions,
            onSubmit = { seq, f1, f2 -> controller.submitMissionPost(seq, f1, f2) },
        )
        UtStep.Sus -> UtSusScreen { controller.submitSus(it) }
        UtStep.Scales -> UtScalesScreen { e, r, h, t, n -> controller.submitScales(e, r, h, t, n) }
        UtStep.OpenQuestion -> UtOpenQuestionScreen { controller.submitOpenFeedback(it) }
        UtStep.ThankYou -> UtThankYouScreen { controller.finishThankYou() }
    }
}

@Composable
private fun SandboxSiberkaHost(
    active: UtActiveState,
    step: UtStep.MissionPlay,
    controller: UtController,
) {
    val nav = rememberNavController()
    val onTab: (Tab) -> Unit = { nav.goTabSandbox(it.route) }
    val back: () -> Unit = {
        if (active.goalReached && step.spec.simulation == null && step.spec.id != "M1") {
            controller.completeCurrentGoalMission()
        } else if (!nav.popBackStack()) {
            nav.navigate(Tab.SIAGA.route)
        }
    }
    val exitSim: () -> Unit = {
        if (!nav.popBackStack(Tab.SIAGA.route, inclusive = false)) {
            nav.navigate(Tab.SIAGA.route)
        }
    }

    val berdayaState = remember(active.sandboxProfile, active.sandboxRecords) {
        MainViewModel.buildBerdaya(active.sandboxProfile, active.sandboxRecords, System.currentTimeMillis())
    }

    // Footer selesai misi HANYA muncul sesudah tujuan tercapai pada misi eksplorasi non-simulasi (M4-M8)
    val showPostGoalDoneBar = active.goalReached && step.spec.simulation == null && step.spec.id != "M1"

    UtTelemetryHost(
        hooks = controller,
        currentScreenKey = active.currentScreenKey,
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                NavHost(
                    navController = nav,
                    startDestination = step.spec.startRoute,
                    enterTransition = { fadeIn(tween(200)) },
                    exitTransition = { fadeOut(tween(140)) },
                ) {
                    composable(Routes.SPLASH) { SplashScreen(onStart = { nav.navigate(Routes.QUESTIONS) }) }
                    composable(Routes.QUESTIONS) {
                        QuestionFlow(
                            onBackToSplash = { nav.popBackStack() },
                            onFinish = { answers ->
                                controller.onSandboxProfileSaved(answers)
                                nav.navigate(Routes.PROFIL) { popUpTo(Routes.SPLASH) { inclusive = true } }
                            },
                        )
                    }
                    composable(Routes.PROFIL) {
                        ProfilSiapScreen(onOpen = { route ->
                            nav.navigate(Tab.SIAGA.route) { popUpTo(Routes.PROFIL) { inclusive = true } }
                            if (route != Tab.SIAGA.route) nav.goTabSandbox(route)
                        })
                    }
                    composable(Tab.SIAGA.route) { SiagaScreen(onTab, onOpen = { nav.navigate(it) }) }
                    composable(Tab.KAWAL.route) { KawalScreen(onTab, onOpen = { nav.navigate("kawal/$it") }) }
                    composable(Tab.BERDAYA.route) { BerdayaScreen(berdayaState, onTab) }
                    composable("kawal/cek-link") { CekLinkScreen(back) }
                    composable("kawal/periksa-apk") { PeriksaApkScreen(back) }
                    composable("kawal/bantuan") { BantuanScreen(back) }
                    composable("kawal/sos") { SosScreen(back, onChat = { nav.navigate("kawal/bantuan") }) }
                    composable("sim/bank") { SimBank({ controller.onSimOutcome(Scenario.BANK, it) }, exitSim) }
                    composable("sim/ai") { SimAi({ controller.onSimOutcome(Scenario.AI, it) }, exitSim) }
                    composable("sim/apk") { SimApk({ controller.onSimOutcome(Scenario.APK, it) }, exitSim) }
                    composable("sim/cod") { SimCod({ controller.onSimOutcome(Scenario.COD, it) }, exitSim) }
                }
            }

            AnimatedVisibility(
                visible = showPostGoalDoneBar,
                enter = slideInVertically { it } + fadeIn(),
            ) {
                Box(
                    Modifier.fillMaxWidth()
                        .shadow(10.dp)
                        .background(Color(0xFFECFDF5))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(
                            "Halaman tujuan sudah ditemukan. Silakan lihat sejenak lalu tekan tombol di bawah.",
                            style = ts(12f, FontWeight.SemiBold, Color(0xFF065F46), 16f),
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        PrimaryButton(
                            label = "Selesai Misi Ini & Lanjut",
                            onClick = { controller.completeCurrentGoalMission() },
                            modifier = Modifier.fillMaxWidth(),
                            color = C.Green500,
                            height = 46.dp,
                        )
                    }
                }
            }
        }
    }
}
