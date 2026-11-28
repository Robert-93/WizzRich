package it.wizzrich.finanze.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.feature.home.viewmodel.HomeUiState
import it.wizzrich.finanze.feature.home.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    onCompletaProfilo: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state = state, onCompletaProfilo = onCompletaProfilo)
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onCompletaProfilo: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text("WizzRich", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Benvenuto" + (state.nomeUtente?.let { ", $it" } ?: ""),
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            state.cicloLabel,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "La dashboard completa arriverà nelle prossime fasi. Per ora hai le fondamenta: ciclo finanziario, dati e navigazione.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!state.onboardingCompletato) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onCompletaProfilo, modifier = Modifier.fillMaxWidth()) {
                Text("Completa profilo")
            }
        }
    }
}
