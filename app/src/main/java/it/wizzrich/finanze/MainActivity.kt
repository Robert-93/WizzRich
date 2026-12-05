package it.wizzrich.finanze

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import it.wizzrich.finanze.core.designsystem.theme.FinanzeTheme
import it.wizzrich.finanze.core.designsystem.theme.TemaApp
import it.wizzrich.finanze.domain.model.TemaPreferenza
import it.wizzrich.finanze.ui.AppViewModel
import it.wizzrich.finanze.ui.WizzRichNavHost

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = hiltViewModel()
            val temaPreferenza by viewModel.tema.collectAsStateWithLifecycle()
            val temaApp = when (temaPreferenza) {
                TemaPreferenza.SISTEMA -> TemaApp.SISTEMA
                TemaPreferenza.CHIARO -> TemaApp.CHIARO
                TemaPreferenza.SCURO -> TemaApp.SCURO
            }
            FinanzeTheme(tema = temaApp) {
                WizzRichNavHost(viewModel = viewModel)
            }
        }
    }
}
