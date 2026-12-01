package id.ac.ugm.siberka.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Scenario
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

object Routes {
    const val SPLASH = "splash"
    const val QUESTIONS = "pertanyaan"
    const val PROFIL = "profil-siap"
}

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo(Tab.SIAGA.route) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun SiberkaApp(vm: MainViewModel = viewModel(factory = MainViewModel.Factory)) {
    val start by vm.start.collectAsStateWithLifecycle()
    val ready = start as? StartState.Ready
    if (ready == null) {
        Box(Modifier.fillMaxSize().background(C.Primary500))
        return
    }
    val nav = rememberNavController()
    val onTab: (Tab) -> Unit = { nav.goTab(it.route) }
    val back: () -> Unit = { if (!nav.popBackStack()) nav.navigate(Tab.SIAGA.route) }
    val exitSim: () -> Unit = { if (!nav.popBackStack(Tab.SIAGA.route, inclusive = false)) nav.navigate(Tab.SIAGA.route) }
    val save = { s: Scenario -> { o: Outcome -> vm.saveResult(s, o); Unit } }

    NavHost(
        navController = nav,
        startDestination = if (ready.onboarded) Tab.SIAGA.route else Routes.SPLASH,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(160)) },
    ) {
        composable(Routes.SPLASH) { SplashScreen(onStart = { nav.navigate(Routes.QUESTIONS) }) }
        composable(Routes.QUESTIONS) {
            QuestionFlow(
                onBackToSplash = { nav.popBackStack() },
                onFinish = { answers ->
                    vm.saveProfile(answers)
                    nav.navigate(Routes.PROFIL) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
            )
        }
        composable(Routes.PROFIL) {
            ProfilSiapScreen(onOpen = { route ->
                nav.navigate(Tab.SIAGA.route) { popUpTo(Routes.PROFIL) { inclusive = true } }
                if (route != Tab.SIAGA.route) nav.goTab(route)
            })
        }
        composable(Tab.SIAGA.route) { SiagaScreen(onTab, onOpen = { nav.navigate(it) }) }
        composable(Tab.KAWAL.route) { KawalScreen(onTab, onOpen = { nav.navigate("kawal/$it") }) }
        composable(Tab.BERDAYA.route) {
            val state by vm.berdaya.collectAsStateWithLifecycle()
            BerdayaScreen(state, onTab)
        }
        composable("kawal/cek-link") { CekLinkScreen(back) }
        composable("kawal/periksa-apk") { PeriksaApkScreen(back) }
        composable("kawal/bantuan") { BantuanScreen(back) }
        composable("kawal/sos") { SosScreen(back, onChat = { nav.navigate("kawal/bantuan") }) }
        composable("sim/bank") { SimBank(save(Scenario.BANK), exitSim) }
        composable("sim/ai") { SimAi(save(Scenario.AI), exitSim) }
        composable("sim/apk") { SimApk(save(Scenario.APK), exitSim) }
        composable("sim/cod") { SimCod(save(Scenario.COD), exitSim) }
    }
}
