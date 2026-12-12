package it.wizzrich.finanze.feature.transactions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.domain.model.TipoEntrata
import it.wizzrich.finanze.feature.transactions.viewmodel.AggiungiEntrataUiState
import it.wizzrich.finanze.feature.transactions.viewmodel.AggiungiEntrataViewModel
import it.wizzrich.finanze.feature.transactions.viewmodel.toLabel

@Composable
fun AggiungiEntrataRoute(
    onSalvato: () -> Unit,
    viewModel: AggiungiEntrataViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.salvato) {
        if (state.salvato) onSalvato()
    }
    AggiungiEntrataScreen(
        state = state,
        onImporto = viewModel::aggiornaImporto,
        onTipo = viewModel::selezionaTipo,
        onNota = viewModel::aggiornaNota,
        onSalva = viewModel::salva,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AggiungiEntrataScreen(
    state: AggiungiEntrataUiState,
    onImporto: (String) -> Unit,
    onTipo: (TipoEntrata) -> Unit,
    onNota: (String) -> Unit,
    onSalva: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text("Nuova entrata", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = state.importoTesto,
            onValueChange = onImporto,
            label = { Text("Importo (€)") },
            placeholder = { Text("1800,00") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))
        Text("Tipo", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoEntrata.entries.forEach { tipo ->
                FilterChip(
                    selected = state.tipo == tipo,
                    onClick = { onTipo(tipo) },
                    label = { Text(tipo.toLabel()) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.nota,
            onValueChange = onNota,
            label = { Text("Nota (opzionale)") },
            modifier = Modifier.fillMaxWidth(),
        )

        state.errore?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSalva,
            enabled = !state.inSalvataggio,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.inSalvataggio) "Salvataggio…" else "Salva")
        }
    }
}
