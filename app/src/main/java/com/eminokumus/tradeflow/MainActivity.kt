package com.eminokumus.tradeflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.eminokumus.tradeflow.presentation.navigation.TradeFlowNavHost
import com.eminokumus.tradeflow.ui.theme.TradeFlowTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single Activity for the whole app.
 *
 * [@AndroidEntryPoint] lets Hilt inject Hilt-provided ViewModels (`hiltViewModel()`) into every
 * Composable hosted by [TradeFlowNavHost].
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeFlowTheme {
                TradeFlowNavHost()
            }
        }
    }
}
