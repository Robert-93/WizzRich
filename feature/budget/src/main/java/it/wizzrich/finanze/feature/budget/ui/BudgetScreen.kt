package it.wizzrich.finanze.feature.budget.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.wizzrich.finanze.core.designsystem.theme.AmbraAttenzione
import it.wizzrich.finanze.core.designsystem.theme.RossoAllarme
import it.wizzrich.finanze.core.designsystem.theme.VerdeOk
import it.wizzrich.finanze.domain.budget.LivelloAlertBudget
import it.wizzrich.finanze.feature.budget.viewmodel.BudgetUiState
import it.wizzrich.finanze.feature.budget.viewmodel.BudgetViewModel
import it.wizzrich.finanze.feature.budget.viewmodel.BudgetVoceUi
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BudgetRoute(
    viewModel: BudgetViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventi.collectLatest { msg ->
            snackbar.showSnackbar(msg)
        }
    }

    androidx.compose.material3.Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        BudgetScreen(
            state = state,
            modifier = Modifier.padding(padding),
            onApriLimite = viewModel::apriDialogLimite,
            onApplica503020 = viewModel::applicaSuggerimento503020,
            onAggiornaLimiteTesto = viewModel::aggiornaLimiteTesto,
            onSalvaLimite = viewModel::salvaLimite,
            onChiudiDialog = viewModel::chiudiDialog,
        )
    }
}

@Composable
fun BudgetScreen(
    state: BudgetUiState,
    onApriLimite: (Long, Long?) -> Unit,
    onApplica503020: () -> Unit,
    onAggiornaLimiteTesto: (String) -> Unit,
    onSalvaLimite: () -> Unit,
    onChiudiDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.dialogCategoriaId != null) {
        AlertDialog(
            onDismissRequest = onChiudiDialog,
            title = { Text("Budget: ${state.dialogCategoriaNome}") },
            text = {
                OutlinedTextField(
                    value = state.dialogLimiteTesto,
                    onValueChange = onAggiornaLimiteTesto,
                    label = { Text("Limite ciclo (€)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = onSalvaLimite, enabled = !state.busy) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = onChiudiDialog) { Text("Annulla") }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text("Budget", style = MaterialTheme.typography.headlineMedium)
            Text(
                state.cicloLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
            Text("Disponibile oggi", style = MaterialTheme.typography.titleMedium)
            Text(
                state.disponibileOggiLabel,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Spesa giornaliera sicura · ${state.giorniRimanenti} giorni rimanenti",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                state.previsioneLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = if (state.previsionePositiva) VerdeOk else RossoAllarme,
            )
            Text(
                "Ciclo: ${state.disponibileCicloLabel} · Fisse in arrivo: ${state.speseFisseLabel} · Quota risparmio: ${state.quotaRisparmioLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (state.alert.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("Avvisi", style = MaterialTheme.typography.titleMedium)
            }
            items(state.alert, key = { it.messaggio }) { a ->
                Text(
                    a.messaggio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (a.livello) {
                        LivelloAlertBudget.SUPERATO -> RossoAllarme
                        LivelloAlertBudget.ATTENZIONE -> AmbraAttenzione
                        LivelloAlertBudget.OK -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onApplica503020,
                    enabled = !state.busy,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Suggerisci 50/30/20")
                }
            }
            Text(
                "50% bisogni · 30% desideri · 20% risparmio sulle categorie principali",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
            Text("Per categoria", style = MaterialTheme.typography.titleMedium)
        }

        if (state.voci.isEmpty()) {
            item {
                Text(
                    "Nessuna categoria spesa. Completa l'onboarding o aggiungi categorie.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.voci, key = { it.categoryId }) { voce ->
                BudgetVoceRiga(
                    voce = voce,
                    onClick = { onApriLimite(voce.categoryId, voce.limiteCents) },
                )
            }
        }
    }
}

@Composable
private fun BudgetVoceRiga(
    voce: BudgetVoceUi,
    onClick: () -> Unit,
) {
    val coloreBarra: Color = when {
        voce.limiteCents == null -> MaterialTheme.colorScheme.outline
        voce.livello == LivelloAlertBudget.SUPERATO -> RossoAllarme
        voce.livello == LivelloAlertBudget.ATTENZIONE -> AmbraAttenzione
        else -> VerdeOk
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(voce.nome, style = MaterialTheme.typography.titleMedium)
            Text(
                if (voce.limiteLabel != null) {
                    "${voce.spesoLabel} / ${voce.limiteLabel}"
                } else {
                    "${voce.spesoLabel} · tocca per impostare"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (voce.limiteCents != null) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { voce.progresso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = coloreBarra,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            voce.percentualeLabel?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelMedium,
                    color = coloreBarra,
                )
            }
        }
    }
}
