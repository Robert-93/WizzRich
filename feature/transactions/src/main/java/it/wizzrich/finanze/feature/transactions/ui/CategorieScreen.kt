package it.wizzrich.finanze.feature.transactions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.feature.transactions.viewmodel.CategorieUiState
import it.wizzrich.finanze.feature.transactions.viewmodel.CategorieViewModel

@Composable
fun CategorieRoute(
    viewModel: CategorieViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategorieScreen(
        state = state,
        onNome = viewModel::aggiornaNome,
        onAggiungi = viewModel::aggiungi,
        onElimina = viewModel::elimina,
    )
}

@Composable
fun CategorieScreen(
    state: CategorieUiState,
    onNome: (String) -> Unit,
    onAggiungi: () -> Unit,
    onElimina: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text("Categorie", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Seed di sistema + categorie personalizzate (solo parent).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.nuovoNome,
            onValueChange = onNome,
            label = { Text("Nuova categoria") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onAggiungi, modifier = Modifier.fillMaxWidth()) {
            Text("Aggiungi")
        }
        state.messaggio?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.categorie, key = { it.id }) { cat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.nome, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (cat.sistema) "Sistema" else "Personalizzata",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!cat.sistema) {
                        OutlinedButton(onClick = { onElimina(cat.id) }) {
                            Text("Elimina")
                        }
                    }
                }
            }
        }
    }
}
