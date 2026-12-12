package it.wizzrich.finanze.feature.transactions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.feature.transactions.viewmodel.EntrataListaItem
import it.wizzrich.finanze.feature.transactions.viewmodel.EntrateUiState
import it.wizzrich.finanze.feature.transactions.viewmodel.EntrateViewModel

@Composable
fun EntrateRoute(
    onAggiungi: () -> Unit,
    viewModel: EntrateViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    EntrateScreen(state = state, onAggiungi = onAggiungi)
}

@Composable
fun EntrateScreen(
    state: EntrateUiState,
    onAggiungi: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAggiungi) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi entrata")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Text("Entrate", style = MaterialTheme.typography.headlineMedium)
            Text(
                state.cicloLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Totale: ${state.totaleLabel}",
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            if (state.voci.isEmpty()) {
                Text(
                    "Nessuna entrata in questo ciclo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.voci, key = { it.id }) { voce ->
                        EntrataRiga(voce)
                    }
                }
            }
        }
    }
}

@Composable
private fun EntrataRiga(voce: EntrataListaItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(voce.tipoLabel, style = MaterialTheme.typography.titleMedium)
            Text(voce.dataLabel, style = MaterialTheme.typography.bodySmall)
            voce.nota?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(voce.importoLabel, style = MaterialTheme.typography.titleMedium)
    }
}
