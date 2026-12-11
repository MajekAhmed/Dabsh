package com.majek.dabsh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.majek.dabsh.ui.components.AppFrame as Frame
import com.majek.dabsh.ui.GameBoardScreen
import com.majek.dabsh.ui.AdConsent
import com.majek.dabsh.ui.BannerController
import com.majek.dabsh.ui.GameOverlays
import com.majek.dabsh.ui.LocalAdConsent
import com.majek.dabsh.ui.LocalBannerController
import com.majek.dabsh.ui.ModeScreen
import com.majek.dabsh.ui.PlayerNamesScreen
import com.majek.dabsh.ui.PrivacyPolicyScreen
import com.majek.dabsh.ui.Route
import com.majek.dabsh.ui.SplashScreen
import com.majek.dabsh.ui.TargetScreen
import com.majek.dabsh.ui.TeamNamesScreen
import com.majek.dabsh.ui.theme.DabshTheme
import com.majek.dabsh.viewmodel.GameMode
import com.majek.dabsh.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    // The view model belongs to the activity, so a rotation keeps the game. Building a new
    // one inside onCreate is what used to wipe every round on every rotation.
    private val viewModel: GameViewModel by viewModels()

    // One banner for the whole app, and one consent answer: neither belongs to a screen.
    private lateinit var banner: BannerController
    private val consent = AdConsent()

    override fun onResume() {
        super.onResume()
        // The consent form can only be shown once the activity is resumed, and only once.
        consent.request(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 and 16 draw every app edge to edge whether it asks or not, so every screen
        // takes the insets itself: AppFrame keeps the status bar off the content and the
        // navigation bar off the ad strip.
        enableEdgeToEdge()

        banner = BannerController(applicationContext)

        setContent {
            DabshTheme(dark = isSystemInDarkTheme()) {
                CompositionLocalProvider(
                    LocalBannerController provides banner,
                    LocalAdConsent provides consent
                ) {
                    DisposableEffect(Unit) {
                        onDispose { banner.destroy() }
                    }
                // The app is Arabic only, so the whole tree is right to left regardless of the
                // phone's language: the first team is on the right, as the design shows it.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val nav = rememberNavController()
                        Box(Modifier.fillMaxSize()) {
                            DabshNavHost(nav, viewModel)
                            GameOverlays(
                                vm = viewModel,
                                onNewRound = {
                                    nav.navigate(Route.Mode.path) {
                                        popUpTo(Route.Splash.path) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun DabshNavHost(nav: NavHostController, vm: GameViewModel) {
    val forwardEnter = slideInHorizontally(tween(260)) { -it } + fadeIn(tween(260))
    val forwardExit = slideOutHorizontally(tween(260)) { it } + fadeOut(tween(260))
    val backEnter = slideInHorizontally(tween(260)) { it } + fadeIn(tween(260))
    val backExit = slideOutHorizontally(tween(260)) { -it } + fadeOut(tween(260))

    NavHost(
        navController = nav,
        startDestination = Route.Splash.path,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { forwardEnter },
        exitTransition = { forwardExit },
        popEnterTransition = { backEnter },
        popExitTransition = { backExit }
    ) {
        composable(
            route = Route.Splash.path,
            exitTransition = { fadeOut(tween(300)) }
        ) {
            SplashScreen(
                onFinished = {
                    // A game left in progress reopens on its board; anything else starts at the
                    // mode choice.
                    val next = if (vm.hasGameInProgress()) Route.Game.path else Route.Mode.path
                    nav.navigate(next) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Route.Mode.path,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(200)) }
        ) {
            ModeScreen(
                vm = vm,
                onNext = {
                    val next = if (vm.draftMode == GameMode.Teams) Route.TeamNames.path else Route.PlayerNames.path
                    nav.navigate(next)
                },
                onPrivacy = { nav.navigate(Route.Privacy.path) }
            )
        }

        composable(Route.PlayerNames.path) {
            PlayerNamesScreen(vm = vm, onNext = { nav.navigate(Route.Target.path) })
        }

        composable(Route.TeamNames.path) {
            TeamNamesScreen(vm = vm, onNext = { nav.navigate(Route.Target.path) })
        }

        composable(
            route = Route.Target.path,
            exitTransition = { scaleOutToGame() }
        ) {
            TargetScreen(
                vm = vm,
                onStart = {
                    vm.startFromDraft()
                    nav.navigate(Route.Game.path) {
                        // The setup steps are done with; back from the board returns to the
                        // mode choice, not to the target screen.
                        popUpTo(Route.Target.path) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.Game.path,
            enterTransition = { scaleIn(initialScale = 0.92f, animationSpec = tween(320)) + fadeIn(tween(320)) }
        ) {
            GameBoardScreen(
                vm = vm,
                onExit = { nav.popBackStack(Route.Mode.path, inclusive = false) }
            )
        }

        composable(Route.Privacy.path) {
            Frame(banner = false) { PrivacyPolicyScreen() }
        }
    }
}

private fun scaleOutToGame() = fadeOut(tween(200))
