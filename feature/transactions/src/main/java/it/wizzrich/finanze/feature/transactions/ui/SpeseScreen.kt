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
import it.wizzrich.finanze.feature.transactions.viewmodel.SpesaListaItem
import it.wizzrich.finanze.feature.transactions.viewmodel.SpeseUiState
import it.wizzrich.finanze.feature.transactions.viewmodel.SpeseViewModel

@Composable
fun SpeseRoute(
    onAggiungi: () -> Unit,
    viewModel: SpeseViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SpeseScreen(state = state, onAggiungi = onAggiungi)
}

@Composable
fun SpeseScreen(
    state: SpeseUiState,
    onAggiungi: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAggiungi) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi spesa")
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
            Text("Spese", style = MaterialTheme.typography.headlineMedium)
            Text(
                state.cicloLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Totale speso: ${state.totaleSpesoLabel}",
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            if (state.voci.isEmpty()) {
                Text(
                    "Nessuna spesa in questo ciclo. Tocca + per aggiungerne una.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.voci, key = { it.id }) { voce ->
                        SpesaRiga(voce)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpesaRiga(voce: SpesaListaItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(voce.categoriaNome, style = MaterialTheme.typography.titleMedium)
            Text(voce.dataLabel, style = MaterialTheme.typography.bodySmall)
            voce.tipoSpesaLabel?.let {
                Text(it, style = MaterialTheme.typography.labelMedium)
            }
            voce.nota?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(voce.importoLabel, style = MaterialTheme.typography.titleMedium)
    }
}
