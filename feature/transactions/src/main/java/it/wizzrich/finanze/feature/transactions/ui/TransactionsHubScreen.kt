package it.wizzrich.finanze.feature.transactions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TransactionsHubScreen(
    onSpese: () -> Unit,
    onEntrate: () -> Unit,
    onCategorie: () -> Unit,
    onAggiungiSpesa: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text("Spese e entrate", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Gestisci i movimenti del ciclo finanziario corrente.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAggiungiSpesa, modifier = Modifier.fillMaxWidth()) {
            Text("Aggiungi spesa rapida")
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onSpese, modifier = Modifier.weight(1f)) {
                Text("Lista spese")
            }
            OutlinedButton(onClick = onEntrate, modifier = Modifier.weight(1f)) {
                Text("Entrate")
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onCategorie, modifier = Modifier.fillMaxWidth()) {
            Text("Categorie")
        }
    }
}
