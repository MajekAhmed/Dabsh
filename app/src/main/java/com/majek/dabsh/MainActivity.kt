package com.majek.dabsh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.majek.dabsh.ui.GameScreen
import com.majek.dabsh.ui.HomeScreen
import com.majek.dabsh.ui.PrivacyPolicyScreen
import com.majek.dabsh.ui.ResultScreen
import com.majek.dabsh.ui.theme.DabshTheme
import com.majek.dabsh.viewmodel.GameViewModel
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {

    // The view model belongs to the activity, so a rotation keeps the game. Building a new
    // one inside onCreate is what used to wipe every round on every rotation.
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 and 16 draw every app edge to edge whether it asks or not, so the app
        // takes the inset itself: safeDrawingPadding keeps the status and navigation bars
        // clear on every screen, and imePadding keeps the keyboard off the fields.
        enableEdgeToEdge()

        // One initialisation for the whole process; the SDK does nothing until a banner asks.
        MobileAds.initialize(this) {}

        setContent {
            DabshTheme(dark = isSystemInDarkTheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .imePadding()
                    ) {
                        composable("home") { HomeScreen(navController, viewModel) }
                        composable("game") { GameScreen(navController, viewModel) }
                        composable("result") { ResultScreen(navController, viewModel) }
                        composable("privacy") { PrivacyPolicyScreen() }
                    }
                }
            }
        }
    }
}
