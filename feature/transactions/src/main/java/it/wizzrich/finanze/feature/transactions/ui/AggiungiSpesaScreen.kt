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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import it.wizzrich.finanze.domain.model.TipoSpesa
import it.wizzrich.finanze.feature.transactions.viewmodel.AggiungiSpesaUiState
import it.wizzrich.finanze.feature.transactions.viewmodel.AggiungiSpesaViewModel

@Composable
fun AggiungiSpesaRoute(
    onSalvato: () -> Unit,
    viewModel: AggiungiSpesaViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.form.salvato) {
        if (state.form.salvato) onSalvato()
    }
    AggiungiSpesaScreen(
        state = state,
        onImporto = viewModel::aggiornaImporto,
        onCategoria = viewModel::selezionaCategoria,
        onTipo = viewModel::selezionaTipo,
        onNota = viewModel::aggiornaNota,
        onSalva = viewModel::salva,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AggiungiSpesaScreen(
    state: AggiungiSpesaUiState,
    onImporto: (String) -> Unit,
    onCategoria: (Long) -> Unit,
    onTipo: (TipoSpesa) -> Unit,
    onNota: (String) -> Unit,
    onSalva: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text("Nuova spesa", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Importo → categoria → salva (max 3 tap)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = state.form.importoTesto,
            onValueChange = onImporto,
            label = { Text("Importo (€)") },
            placeholder = { Text("12,50") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(16.dp))
        Text("Categoria", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.categorieUscita.forEach { cat ->
                FilterChip(
                    selected = state.form.categoriaId == cat.id,
                    onClick = { onCategoria(cat.id) },
                    label = { Text(cat.nome) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Tipo", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoSpesa.entries.forEach { tipo ->
                FilterChip(
                    selected = state.form.tipoSpesa == tipo,
                    onClick = { onTipo(tipo) },
                    label = {
                        Text(
                            when (tipo) {
                                TipoSpesa.FISSA -> "Fissa"
                                TipoSpesa.VARIABILE -> "Variabile"
                                TipoSpesa.IMPULSIVA -> "Impulsiva"
                            },
                        )
                    },
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.form.nota,
            onValueChange = onNota,
            label = { Text("Nota (opzionale)") },
            modifier = Modifier.fillMaxWidth(),
        )

        state.form.errore?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSalva,
            enabled = !state.form.inSalvataggio,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.form.inSalvataggio) "Salvataggio…" else "Salva")
        }
    }
}
